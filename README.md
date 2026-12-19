# Smart Campus Lost & Found System

A Java Swing + JDBC + MySQL desktop application built for managing lost and found items on a college campus.

## Technologies Used
- **Programming Language:** Java (JDK 8+)
- **Frontend (GUI):** Java Swing
- **Backend:** Java (OOP + DAO/Service Architecture)
- **Database:** MySQL (via XAMPP)
- **Connectivity:** JDBC (`mysql-connector-j`)
- **IDE:** Visual Studio Code

## Java Concepts Demonstrated
| Concept | Where Used |
|---|---|
| Classes & Objects | `User`, `Student`, `Admin`, `Item`, `LostItem`, `FoundItem`, `Claim`, `MatchResult` |
| Encapsulation | Private fields with getters/setters in all `model/` classes |
| Inheritance | `Student` & `Admin` extend `User`; `LostItem` & `FoundItem` extend `Item` |
| Polymorphism | Overridden `getRole()`, `getDashboardTitle()`, `getItemType()`; overloaded `searchItems(...)` in `ItemService` |
| Abstraction | Abstract classes `User` & `Item`; DAO interfaces `UserDAO`, `ItemDAO`, `ClaimDAO` |
| Constructors | Parameterized & default constructors with `super(...)` chaining |
| Exception Handling | Custom `AuthenticationException`, `DatabaseException`, `ValidationException` + `try-with-resources` |
| Collections (`ArrayList`) | `ArrayList<Item>`, `ArrayList<Claim>`, `ArrayList<User>`, `ArrayList<MatchResult>` |
| JDBC | `DatabaseConnection` + `PreparedStatement` + `ResultSet` in `dao/impl/*` |
| Java Swing | `LoginFrame`, `RegisterDialog`, `StudentDashboard`, `AdminDashboard`, and `ui/panels/*` |

## Setup Instructions (Windows + XAMPP + VS Code)

1. **Install JDK & VS Code Java Extension**
   - Ensure JDK (Java 8, 11, 17, or 21) is installed and `javac` is in your PATH.
   - In VS Code, install **Extension Pack for Java**.

2. **Add MySQL JDBC Driver**
   - Download `mysql-connector-j-*.jar` from https://dev.mysql.com/downloads/connector/j/ (Platform Independent).
   - Copy the `.jar` file into the `lib/` folder.

3. **Create the MySQL Database**
   - Start **Apache** and **MySQL** in XAMPP Control Panel.
   - Open `http://localhost/phpmyadmin` in your browser.
   - Import or run `database/schema.sql`.
   - (Default DB credentials in `DatabaseConfig.java`: user `root`, empty password `""`.)

4. **Run the Application**
   - **In VS Code:** Open `src/com/campus/lostfound/Main.java` and click **Run**.
   - **Via Command Prompt / Batch Scripts:** Double-click `compile.bat` and then `run.bat`.

## Demo Login Accounts (from `schema.sql`)
- **Admin:** `admin` / `admin123`
- **Student 1:** `arun` / `student123`
- **Student 2:** `priya` / `student123`
