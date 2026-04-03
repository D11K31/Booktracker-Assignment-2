import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Main {
  //  Keep the URL here so all methods can use it later if needed
  static final String DB_URL = "jdbc:sqlite:booktracker.db";

  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    boolean running = true;

    System.out.println("Welcome to the Booktracker Database Manager!");
    try (Connection conn = DriverManager.getConnection(DB_URL);
         Statement stmt = conn.createStatement()) {
      stmt.execute("CREATE TABLE IF NOT EXISTS User (userID INTEGER PRIMARY KEY, age INTEGER, gender TEXT)");
      stmt.execute("CREATE TABLE IF NOT EXISTS ReadingHabit (habitID INTEGER PRIMARY KEY, book TEXT, pagesRead INTEGER, submissionMoment DATETIME, user INTEGER, FOREIGN KEY(user) REFERENCES User(userID))");
    } catch (SQLException e) {
      System.out.println("! Setup error: " + e.getMessage());
    }

    while (running) {
      System.out.println("\n--- Main Menu ---");
      System.out.println("1. Add a user to the database");
      System.out.println("2. View reading habit data for a user");
      System.out.println("3. Change the title of a book");
      System.out.println("4. Delete a record from the Reading Habit table");
      System.out.println("5. View the mean age of users");
      System.out.println("6. View total users that read a specific book");
      System.out.println("7. View total pages read by all users");
      System.out.println("8. View total users that have read more than one book");
      System.out.println("9. Add 'Name' column to User table");
      System.out.println("0. Exit");
      System.out.print("Enter your choice: ");

      String choice = scanner.nextLine();

      switch (choice) {
        case "1":
          System.out.println("\n--- Add a New User ---");
          try {
            System.out.print("Enter age: ");
            int age = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter gender: ");
            String gender = scanner.nextLine();

            // The '?' is for the data we want to insert
            String insertSQL = "INSERT INTO User (age, gender) VALUES (?, ?)";

            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {

              pstmt.setInt(1, age);
              pstmt.setString(2, gender);
              pstmt.executeUpdate();

              System.out.println("User added successfully!");
            }
          } catch (NumberFormatException e) {
            System.out.println("! Invalid input. Age must be a number.");
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
            break;
          }
        case "2":
          System.out.println("\n--- View Reading Habits for a User ---");
          try {
            System.out.print("Enter the userID you want to search for: ");
            int searchUserId = Integer.parseInt(scanner.nextLine());

            // This query ask for all columns (*) from ReadingHabit where the user column matches our input
            String selectSQL = "SELECT * FROM ReadingHabit WHERE user = ?";

            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {

              pstmt.setInt(1, searchUserId);

              // Execute the query and store the results in 'rs'
              ResultSet rs = pstmt.executeQuery();

              boolean foundData = false;
              System.out.println("\n--- Results ---");

              // The while loop goes through each row returned by the database
              while (rs.next()) {
                foundData = true;
                int habitId = rs.getInt("habitID");
                String book = rs.getString("book");
                int pages = rs.getInt("pagesRead");
                String date = rs.getString("submissionMoment");

                System.out.println("Habit ID: " + habitId + " | Book: " + book + " | Pages Read: " + pages + " | Date: " + date);
              }

              if (!foundData) {
                System.out.println("! No reading habits found for user ID " + searchUserId + ".");
              }
            }
          } catch (NumberFormatException e) {
            System.out.println("! Invalid input. User ID must be a number.");
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;
        case "3":
          System.out.println("\n--- Change Book Title ---");
          System.out.print("Enter the CURRENT title of the book: ");
          String oldTitle = scanner.nextLine();

          System.out.print("Enter the NEW title for the book: ");
          String newTitle = scanner.nextLine();

          String updateSQL = "UPDATE ReadingHabit SET book = ? WHERE book = ?";

          try (Connection conn = DriverManager.getConnection(DB_URL);
               PreparedStatement pstmt = conn.prepareStatement(updateSQL)) {

            pstmt.setString(1, newTitle);
            pstmt.setString(2, oldTitle);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
              System.out.println("Successfully updated " + rowsAffected + " record(s) from '" + oldTitle + "' to '" + newTitle + "'.");
            } else {
              System.out.println("! No records found with the title '" + oldTitle + "'.");
            }
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;
        case "4":
          System.out.println("\n--- Delete a Reading Habit Record ---");
          System.out.print("Enter the habitID you want to delete: ");
          try {
            int deleteId = Integer.parseInt(scanner.nextLine());
            String deleteSQL = "DELETE FROM ReadingHabit WHERE habitID = ?";

            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(deleteSQL)) {
              pstmt.setInt(1, deleteId);
              int rows = pstmt.executeUpdate();
              if (rows > 0) System.out.println(" Record deleted successfully.");
              else System.out.println("No record found with that ID.");
            }
          } catch (NumberFormatException e) {
            System.out.println("! Invalid input. ID must be a number.");
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;

        case "5":
          System.out.println("\n--- Mean Age of Users ---");
          String meanAgeSQL = "SELECT AVG(age) AS meanAge FROM User";
          try (Connection conn = DriverManager.getConnection(DB_URL);
               Statement stmt = conn.createStatement();
               ResultSet rs = stmt.executeQuery(meanAgeSQL)) {
            if (rs.next()) {
              System.out.println("The mean age of all users is: " + rs.getDouble("meanAge"));
            }
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;

        case "6":
          System.out.println("\n--- Users That Read a Specific Book ---");
          System.out.print("Enter the title of the book: ");
          String searchBook = scanner.nextLine();
          // DISTINCT is used so if a user submitted multiple records for the same book, they are only counted once
          String countUsersSQL = "SELECT COUNT(DISTINCT user) AS userCount FROM ReadingHabit WHERE book = ?";
          try (Connection conn = DriverManager.getConnection(DB_URL);
               PreparedStatement pstmt = conn.prepareStatement(countUsersSQL)) {
            pstmt.setString(1, searchBook);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
              System.out.println("Total users who read '" + searchBook + "': " + rs.getInt("userCount"));
            }
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;

        case "7":
          System.out.println("\n--- Total Pages Read by All Users ---");
          String totalPagesSQL = "SELECT SUM(pagesRead) AS totalPages FROM ReadingHabit";
          try (Connection conn = DriverManager.getConnection(DB_URL);
               Statement stmt = conn.createStatement();
               ResultSet rs = stmt.executeQuery(totalPagesSQL)) {
            if (rs.next()) {
              System.out.println("Total pages read across all users: " + rs.getInt("totalPages"));
            }
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;

        case "8":
          System.out.println("\n--- Users Who Read More Than One Book ---");
          String multiReadersSQL = "SELECT COUNT(*) AS multiReaders FROM (SELECT user FROM ReadingHabit GROUP BY user HAVING COUNT(habitID) > 1)";
          try (Connection conn = DriverManager.getConnection(DB_URL);
               Statement stmt = conn.createStatement();
               ResultSet rs = stmt.executeQuery(multiReadersSQL)) {
            if (rs.next()) {
              System.out.println("Total users who have read more than one book: " + rs.getInt("multiReaders"));
            }
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;

        case "9":
          System.out.println("\n--- Add 'Name' Column to User Table ---");
          String alterTableSQL = "ALTER TABLE User ADD COLUMN Name TEXT";
          try (Connection conn = DriverManager.getConnection(DB_URL);
               Statement stmt = conn.createStatement()) {
            stmt.execute(alterTableSQL);
            System.out.println("'Name' column successfully added to the User table.");
          } catch (SQLException e) {
            // SQLite throws an error if you try to add a column that already exists
            if (e.getMessage().contains("duplicate column name")) {
              System.out.println("! The 'Name' column already exists in the User table.");
            } else {
              System.out.println(" ! Database error: " + e.getMessage());
            }
          }
          break;

        case "99":
          System.out.println("\n--- Importing Real Dataset ---");
          String csvFile = "dataset.csv";
          boolean isReadingUser = false;

          String insertUserSQL = "INSERT OR IGNORE INTO User (userID, age, gender) VALUES (?, ?, ?)";
          String insertHabitSQL = "INSERT OR IGNORE INTO ReadingHabit (habitID, user, pagesRead, book, submissionMoment) VALUES (?, ?, ?, ?, ?)";

          try (Connection conn = DriverManager.getConnection(DB_URL);
               PreparedStatement userStmt = conn.prepareStatement(insertUserSQL);
               PreparedStatement habitStmt = conn.prepareStatement(insertHabitSQL);
               BufferedReader br = new BufferedReader(new FileReader(csvFile))) {

            String line;
            int userCount = 0;
            int habitCount = 0;

            while ((line = br.readLine()) != null) {
              line = line.trim();
              if (line.isEmpty()) continue;

              // Detect which table's data we are currently reading
              if (line.startsWith("habitID,userID")) {
                isReadingUser = false;
                continue;
              } else if (line.startsWith("userID,age,gender")) {
                isReadingUser = true;
                continue;
              }

              if (isReadingUser) {
                String[] data = line.split(",");

                // --- SAFETY CHECK: Skip broken/empty lines at the bottom of the file ---
                if (data.length < 3) continue;

                userStmt.setInt(1, Integer.parseInt(data[0]));
                userStmt.setInt(2, Integer.parseInt(data[1]));
                userStmt.setString(3, data[2]);
                userStmt.executeUpdate();
                userCount++;
              } else {
                // This regex splits by comma, but ignores commas that are inside quotation marks
                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                // --- SAFETY CHECK: Skip broken/empty lines ---
                if (data.length < 5) continue;

                habitStmt.setInt(1, Integer.parseInt(data[0]));
                habitStmt.setInt(2, Integer.parseInt(data[1]));
                habitStmt.setInt(3, Integer.parseInt(data[2]));

                // Remove the quotation marks from the book title if they exist
                String bookTitle = data[3].replaceAll("^\"|\"$", "");
                habitStmt.setString(4, bookTitle);
                habitStmt.setString(5, data[4]);
                habitStmt.executeUpdate();
                habitCount++;
              }
            }
            System.out.println("Successfully imported " + userCount + " Users and " + habitCount + " Reading Habits!");

          } catch (IOException e) {
            System.out.println("! Error: Could not find or read 'dataset.csv'. Make sure it is in your main project folder.");
          } catch (SQLException e) {
            System.out.println("! Database error: " + e.getMessage());
          }
          break;
        case "0":
          running = false;
          System.out.println("Exiting Booktracker. Goodbye!");
          break;
        default:
          System.out.println("Invalid choice. Please enter a number between 0 and 9.");
      }
    }
    scanner.close();
  }
}