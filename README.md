# Booktracker Database Manager

## Description
This is a command-line Java application created for the Booktracker assignment. It connects to a SQLite database (`booktracker.db`) using JDBC to manage users and their reading habits.

## Prerequisites
- Java (JDK 8 or higher)
- SQLite JDBC Driver (sqlite-jdbc)
- An IDE like IntelliJ IDEA or Eclipse

## How to Run
1. Open the project in your Java IDE.
2. Ensure the SQLite JDBC driver (`sqlite-jdbc-[version].jar`) is added to your project's build path/dependencies.
3. Run the `Main.java` file.
4. The application will automatically connect to the `booktracker.db` file included in this repository.

## Functionalities
When you run the program, you will be presented with a menu. Type the number corresponding to the action you want to take and press Enter:

*   **1:** Add a user to the database (requires age and gender).
*   **2:** Provide all reading habit data for a specific user ID.
*   **3:** Change the title of a book in the database.
*   **4:** Delete a record/row from the Reading Habit table using its habit ID.
*   **5:** Calculate and display the mean age of the users.
*   **6:** Calculate the total number of users that have read pages from a specific book.
*   **7:** Calculate the total number of pages read by all users.
*   **8:** Calculate the total number of users that have read more than one book.
*   **9:** Add a "Name" column to the User table.
*   **99:** (Testing) Auto-generates dummy data so you can test the calculations.
*   **0:** Exit the application.