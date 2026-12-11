package se.iths.lucas.laboration;

import se.iths.lucas.laboration.model.Person;
import se.sprinto.hakan.dbconnection.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static void main() {
        // -- Anropar metoden med nya värden --
        //savePerson("Anna", "Andersson", 35000d, LocalDate.of(1990, 3, 15));
        //savePerson("Lucas", "Vingren", 20000d, LocalDate.of(2000, 7, 10));
        //  -- Hämtar listan --
        List<Person> personList = getAllPersons();
        // Skriver ut varje person i en loop
        for (Person person : personList) {
            IO.println(person);
        }
        // Meny val
        boolean exit = false;
        while (!exit) {
            switch (IO.readln("""
                    
                    Please enter one of the following options:
                    1: Create a new person in the database
                    2: Show all persons in the database
                    0: Exit application
                    """)) {
                case "1" -> addPersonToDatabase();
                case "2" -> showAllPersonsInDatabase();
                case "0" -> exit = true;
                default -> IO.println("Wrong Input, try again!");
            }
        }
    }

    private static void addPersonToDatabase() {
        String firstName = IO.readln("Please fill in firstname\n");
        String lastName = IO.readln("Please fill in lastname\n");
        Double income = Double.valueOf(IO.readln("Please fill in income\n"));
        LocalDate dob = LocalDate.parse(IO.readln("Please fill in date of birth\n"));
        savePerson(firstName, lastName, income, dob);
    }

    private static void showAllPersonsInDatabase() {
        for (Person allPerson : getAllPersons()) {
            IO.println(allPerson);
        }
    }

    private static List<Person> getAllPersons() {
        // En tom lista som ska fyllas med Person-objekt
        List<Person> persons = new ArrayList<>();
        String sql = "SELECT person_id, first_name, last_name, dob, income FROM person";

        // Hämta alla rader från tabellen person
        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            // Skapa ett Person-objekt för varje rad
            // ResultSet.next returnerar rad för rad. alltså 1,2,3,4 osv
            // Vi vet alltså inte hur många rader vi kommer få, därmed har vi en while loop
            while (resultSet.next()) {
                Person person = new Person(
                        resultSet.getInt("person_id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getObject("dob", LocalDate.class),
                        resultSet.getObject("income", Double.class)
                );
                //lägger till personen i listan
                persons.add(person);
            }

        } catch (SQLException e) {
            System.out.println("Kunde inte hämta personer: " + e.getMessage());
        }
        // Returnerar listan
        return persons;
    }

    private static void savePerson(String firstName, String lastName,
                                   Double income, LocalDate dob) {
        // Mallen för SQL
        String sql = "INSERT INTO person (first_name, last_name, dob, income) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            //Sparar en rad och ersätter ? i sql
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setObject(3, dob);
            statement.setObject(4, income);
            // Kör den
            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Kunde inte spara personen: " + e.getMessage());
        }
    }

}
