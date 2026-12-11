/*
 * Template JAVA User Interface
 * =============================
 *
 * Database Management Systems
 * Department of Computer Science & Engineering
 * University of California - Riverside
 *
 * Target DBMS: 'Postgres'
 *
 */


import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.sql.PreparedStatement;

/**
 * This class defines a simple embedded SQL utility class that is designed to
 * work with PostgreSQL JDBC drivers.
 *
 */
public class ProjectExplorer {

   // reference to physical database connection.
   private Connection _connection = null;

   // handling the keyboard inputs through a BufferedReader
   // This variable can be global for convenience.
   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));

   /**
    * Creates a new instance of ProjectExplorer
    *
    * @param hostname the MySQL or PostgreSQL server hostname
    * @param database the name of the database
    * @param username the user name used to login to the database
    * @param password the user login password
    * @throws java.sql.SQLException when failed to make a connection.
    */
   public ProjectExplorer (String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         // constructs the connection URL
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");

         // obtain a physical connection
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }//end catch
   }//end ProjectExplorer

   /**
    * Method to execute an update SQL statement.  Update SQL instructions
    * includes CREATE, INSERT, UPDATE, DELETE, and DROP.
    *
    * @param sql the input SQL string
    * @throws java.sql.SQLException when update failed
    */
   public void executeUpdate (String sql) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the update instruction
      stmt.executeUpdate (sql);

      // close the instruction
      stmt.close ();
   }//end executeUpdate

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and outputs the results to
    * standard out.
    *
    * @param query the input query string
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */
public int executeQuery(String query, int... values) throws SQLException {
    try (PreparedStatement stmt = this._connection.prepareStatement(query)) {
        for (int i = 0; i < values.length; i++) {
            stmt.setInt(i + 1, values[i]);
        }

        try (ResultSet rs = stmt.executeQuery()) {
            ResultSetMetaData columns = rs.getMetaData();
            int columnCount = columns.getColumnCount();
            int rowCount = 0;

            while (rs.next()) {
                if (rowCount == 0) {
                    for (int i = 1; i <= columnCount; i++) {
                        System.out.print(columns.getColumnName(i) + "\t");
                    }
                    System.out.println();
                }

                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
                rowCount++;
            }

            return rowCount;
        }
    }
}//end executeQuery

   /**
    * Method to close the physical connection if it is open.
    */
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }//end if
      }catch (SQLException e){
         // ignored.
      }//end try
   }//end cleanup

   /**
    * The main execution method
    *
    * @param args the command line arguments this inclues the <mysql|pgsql> <login file>
    */
   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            ProjectExplorer.class.getName () +
            " <dbname> <port> <user>");
         return;
      }//end if
      
      Greeting();
      ProjectExplorer esql = null;
      try{
         // use postgres JDBC driver.
         Class.forName ("org.postgresql.Driver").newInstance ();
         // instantiate the ProjectExplorer object and creates a physical
         // connection.
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new ProjectExplorer (dbname, dbport, user, "");

         boolean keepon = true;
         while(keepon) {
            // These are sample SQL statements
            System.out.println("MAIN MENU");
            System.out.println("---------");
            System.out.println("0. Query Example");
            System.out.println("1. Insert record");
            System.out.println("2. Search records");
            System.out.println("3. Update record");
            System.out.println("4. Delete record");
            System.out.println("5. Meangingful SQL queries");
            System.out.println("9. < EXIT");

            switch (readChoice(0, 1, 2, 3, 4, 5, 9)){
               case 0: QueryExample(esql); break;
               case 1: InsertRecord(esql); break;
               case 2: SearchRecords(esql); break;
               case 3: UpdateRecord(esql); break;
               case 4: DeleteRecord(esql); break;
               case 5: MeaningfulQueries(esql); break;
               case 9: keepon = false; break;
               default : System.out.println("Unrecognized choice!"); break;
            }//end switch
         }//end while
      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         // make sure to cleanup the created table and close the connection.
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }//end if
         }catch (Exception e) {
            // ignored.
         }//end try
      }//end try
   }//end main
   
   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "              User Interface      	               \n" +
         "*******************************************************\n");
   }//end Greeting

   /*
    * Reads the users choice given from the keyboard
    * @int
    **/
   public static int readChoice(int... validChoices) {
      while (true) {
         System.out.print("Please make your choice: ");

         try {
            int input = Integer.parseInt(in.readLine().trim());
            for (int choice : validChoices) {
               if (input == choice) {
                  return input;
               }
            }

            System.out.println(
               "Unrecognized choice! Please try again."
            );

         } catch (Exception e) {
            System.out.println(
               "Your input is invalid! Please try again."
            );
         }
      }
   }

   // help functions to ensure input validatoins
   public static int readInt(String prompt) throws IOException {
      while (true) {
         System.out.print(prompt);

         try {
            int input = Integer.parseInt(in.readLine().trim());
            return input;
         } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter an integer.");
         }
      }
   }

   public static int readIntMin(String prompt, int min) throws IOException {
      while (true) {
         int input = readInt(prompt);

         if (input >= min) {
            return input;
         }

         System.out.println("Invalid input! Value must be at least " + min + ".");
      }
   }

   public static String readString(String prompt) throws IOException {
      while (true) {
         System.out.print(prompt);
         String input = in.readLine().trim();

         if (!input.isEmpty()) {
            return input;
         }

        System.out.println("Invalid input! Please enter a non-empty value.");
      }
   }

   public static String readEmail(String prompt) throws IOException {
      while (true) {
         String input = readString(prompt);

         if (input.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return input;
         }

         System.out.println("Invalid email! Please enter a valid email address.");
      }
   }

   public static String readContact(String prompt) throws IOException {
      while (true) {
         String input = readString(prompt);

         if (input.matches("\\d{3}-\\d{4}")) {
            return input;
         }

         System.out.println("Invalid input! Please enter a valid contact number.");

      }
   }

   public static String readOption(String prompt, String... options) throws IOException {
      while (true) {
         String input = readString(prompt);

         for (String option : options) {
            if (input.equalsIgnoreCase(option)) {
               return option;
            }
         }

         System.out.println("Invalid input! Please enter one of the listed options.");
      }
   }

   public static String readDate(String prompt) throws IOException {
      while (true) {
         String input = readString(prompt);

         try {
            if (input.matches("\\d{4}-\\d{2}-\\d{2}")) {
               LocalDate.parse(input);
               return input;
            }
         } catch (DateTimeParseException e) {
            // Invalid calendar date
         }

         System.out.println("Invalid date! Please enter a valid date (YYYY-MM-DD).");
      }
   }

   public static String readEndDate(String prompt, String startDate) throws IOException {
      while (true) {
         String endDate = readDate(prompt);

         if (LocalDate.parse(endDate).isAfter(LocalDate.parse(startDate))) {
            return endDate;
         }

         System.out.println("Invalid date! End date must be after start date.");
      }
   }

   public static String readTimestamp(String prompt) throws IOException {
      DateTimeFormatter formatter = DateTimeFormatter
         .ofPattern("uuuu-MM-dd HH:mm:ss")
         .withResolverStyle(ResolverStyle.STRICT);
      while (true) {
         String input = readString(prompt);
         try {
            LocalDateTime.parse(input, formatter);
            return input;
         } catch (DateTimeParseException e) {
            System.out.println("Invalid timestamp! Please enter a valid timestamp (YYYY-MM-DD HH:MM:SS).");
         }
      }
   }

   public static String readEndTimestamp(String prompt, String startTime) throws IOException {
      DateTimeFormatter formatter = DateTimeFormatter
         .ofPattern("uuuu-MM-dd HH:mm:ss")
         .withResolverStyle(ResolverStyle.STRICT);

      while (true) {
         String endTime = readTimestamp(prompt);

         if (LocalDateTime.parse(endTime, formatter)
            .isAfter(LocalDateTime.parse(startTime, formatter))) {
            return endTime;
         }
         System.out.println("Invalid timestamp! End time must be after start time.");
      }
   }

   public static void QueryExample(ProjectExplorer esql){
      try {
         String query = "SELECT * FROM manager;";

         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end QueryExample
   
   public static void InsertRecord(ProjectExplorer esql){
      try {
         System.out.println("\n--- Insert Record ---");
         System.out.println("1. Insert Employee");
         System.out.println("2. Insert Project");
         System.out.println("3. Insert Meeting");
         int choice = readChoice(1, 2, 3);

         if (choice == 1) {
            int empID = readInt("\tEnter employeeID: ");
            String name = readString("\tEnter name: ");
            String email = readEmail("\tEnter email: ").replace("'", "''");
            String title = readOption(
               "\tEnter job_title (Engineer/Technician/Analyst/Operator): ",
               "Engineer", "Technician", "Analyst", "Operator"
            );
            int deptID = readInt("\tEnter departmentID: ");
            int mgrID = readInt("\tEnter managerID: ");

            // String query = "INSERT INTO employee VALUES (" + empID + ", '" + name + "', '" + email + "', '" + title + "', " + deptID + ", " + mgrID + ");";
            // esql.executeUpdate(query);
            // System.out.println("Employee inserted!");
            String query = "INSERT INTO employee "
              + "(employeeID, name, email, job_title, departmentID, managerID) "
              + "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement stmt = esql._connection.prepareStatement(query)) {
               stmt.setInt(1, empID);
               stmt.setString(2, name);
               stmt.setString(3, email);
               stmt.setString(4, title);
               stmt.setInt(5, deptID);
               stmt.setInt(6, mgrID);
               stmt.executeUpdate();
           }

           System.out.println("Employee inserted!");
   

         } else if (choice == 2) {
            int projID = readInt("\tEnter projectID: ");
            String name = readString("\tEnter project name: ");
            String startDate = readDate("\tEnter start_date (YYYY-MM-DD): ");
            String endDate = readEndDate("\tEnter end_date (YYYY-MM-DD): ", startDate);
            String status = readOption(
               "\tEnter status (Planned/Active/Completed): ",
               "Planned", "Active", "Completed"
            );
            int deptID = readInt("\tEnter departmentID: ");
            int mgrID = readInt("\tEnter managerID: ");

            
            String query = "INSERT INTO project "
   + "(projectID, name, start_date, end_date, status, departmentID, managerID) "
   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

try (PreparedStatement stmt = esql._connection.prepareStatement(query)) {
   stmt.setInt(1, projID);
   stmt.setString(2, name);
   stmt.setDate(3, java.sql.Date.valueOf(startDate));
   stmt.setDate(4, java.sql.Date.valueOf(endDate));
   stmt.setString(5, status);
   stmt.setInt(6, deptID);
   stmt.setInt(7, mgrID);
   stmt.executeUpdate();
}
            System.out.println("Project inserted!");

         } else if (choice == 3) {
            int meetingID = readInt("\tEnter meetingID: ");
            String startTime = readTimestamp("\tEnter start_time (YYYY-MM-DD HH:MM:SS): ");
            String endTime = readEndTimestamp("\tEnter end_time (YYYY-MM-DD HH:MM:SS): ", startTime);
            String topic = readString("\tEnter topic: ");
            int projID = readInt("\tEnter projectID: ");
            int roomID = readInt("\tEnter roomID: ");

            
            String query = "INSERT INTO meeting "
   + "(meetingID, start_time, end_time, topic, projectID, roomID) "
   + "VALUES (?, ?, ?, ?, ?, ?)";

   try (PreparedStatement stmt = esql._connection.prepareStatement(query)) {
      stmt.setInt(1, meetingID);
      stmt.setTimestamp(2, java.sql.Timestamp.valueOf(startTime));
      stmt.setTimestamp(3, java.sql.Timestamp.valueOf(endTime));
      stmt.setString(4, topic);
      stmt.setInt(5, projID);
      stmt.setInt(6, roomID);
      stmt.executeUpdate();
   }
            System.out.println("Meeting inserted!");

         } else {
            System.out.println("Unrecognized choice!");
         }
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }//end InsertRecord

   public static void SearchRecords(ProjectExplorer esql){
      try {
         System.out.println("\nChoose a table to search:");
         System.out.println("  1. manager        2. department      3. employee");
         System.out.println("  4. project        5. machinery       6. inventory_item");
         System.out.println("  7. supplier       8. room            9. meeting");
         int choice = readChoice(1, 2, 3, 4, 5, 6, 7, 8, 9);

         String table = "";
         String idCol = "";

         if (choice == 1) {
            table = "manager"; idCol = "managerID";
         } else if (choice == 2) {
            table = "department"; idCol = "departmentID";
         } else if (choice == 3) {
            table = "employee"; idCol = "employeeID";
         } else if (choice == 4) {
            table = "project"; idCol = "projectID";
         } else if (choice == 5) {
            table = "machinery"; idCol = "machineID";
         } else if (choice == 6) {
            table = "inventory_item"; idCol = "itemID";
         } else if (choice == 7) {
            table = "supplier"; idCol = "supplierID";
         } else if (choice == 8) {
            table = "room"; idCol = "roomID";
         } else if (choice == 9) {
            table = "meeting"; idCol = "meetingID";
         } else {
            System.out.println("Unrecognized choice!");
            return;
         }

         int id = readInt("\tEnter " + idCol + " value: ");

         String query = "SELECT * FROM " + table + " WHERE " + idCol + " = ?";
         int rowCount = esql.executeQuery(query, id);
         System.out.println("total row(s): " + rowCount);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }//end SearchRecords

   public static void UpdateRecord(ProjectExplorer esql){
      try {
         System.out.println("\nChoose a table to update:");
         System.out.println("  1. manager        2. department      3. employee");
         System.out.println("  4. project        5. machinery       6. inventory_item");
         System.out.println("  7. supplier       8. room            9. meeting");
         int choice = readChoice(1, 2, 3, 4, 5, 6, 7, 8, 9);

         String table = "";
         String idCol = "";
         String attrs = "";

         if (choice == 1) {
            table = "manager"; idCol = "managerID";
            attrs = "name, email, manager_type (Department/Project)";
         } else if (choice == 2) {
            table = "department"; idCol = "departmentID";
            attrs = "name, location, managerID";
         } else if (choice == 3) {
            table = "employee"; idCol = "employeeID";
            attrs = "name, email, job_title (Engineer/Technician/Analyst/Operator), departmentID, managerID";
         } else if (choice == 4) {
            table = "project"; idCol = "projectID";
            attrs = "name, start_date (YYYY-MM-DD), end_date (YYYY-MM-DD), status (Planned/Active/Completed), departmentID, managerID";
         } else if (choice == 5) {
            table = "machinery"; idCol = "machineID";
            attrs = "name, status (Operational/Maintenance/Idle), next_maintenance_date (YYYY-MM-DD), departmentID";
         } else if (choice == 6) {
            table = "inventory_item"; idCol = "itemID";
            attrs = "name, unit, price, quantity_in_stock";
         } else if (choice == 7) {
            table = "supplier"; idCol = "supplierID";
            attrs = "name, contact_info";
         } else if (choice == 8) {
            table = "room"; idCol = "roomID";
            attrs = "name, capacity";
         } else if (choice == 9) {
            table = "meeting"; idCol = "meetingID";
            attrs = "start_time (YYYY-MM-DD HH:MM:SS), end_time (YYYY-MM-DD HH:MM:SS), topic, projectID, roomID";
         } else {
            System.out.println("Unrecognized choice!");
            return;
         }

         int id = readInt("\tEnter " + idCol + " value: ");

         String checkQuery = "SELECT * FROM " + table + " WHERE " + idCol + " = ?";
         if (esql.executeQuery(checkQuery,id) > 0) {
            System.out.println("\tColumns: " + attrs);
            String[] validColumns = attrs.replaceAll("\\s*\\([^)]*\\)", "").split(",\\s*");
            String col = readOption("\tEnter column name to update: ", validColumns);
            String colLower = col.toLowerCase();

            boolean isInt = colLower.endsWith("id")
                           || colLower.equals("price")
                           || colLower.equals("quantity_in_stock")
                           || colLower.equals("capacity");
            String val;
            if (colLower.equals("price") || colLower.equals("quantity_in_stock")) {
               val = String.valueOf(readIntMin("\tEnter new value: ", 0));
            } else if (colLower.equals("capacity")) {
               val = String.valueOf(readIntMin("\tEnter new value: ", 1));
            } else if (isInt) {
               val = String.valueOf(readInt("\tEnter new value: "));
            } else if (colLower.equals("email")) {
               val = readEmail("\tEnter new email: ").replace("'", "''");
            } else if (colLower.equals("contact_info")) {
               val = readContact("\tEnter new contact number: ");
            }
            else if (colLower.equals("job_title")) {
               val = readOption(
                  "\tEnter job_title (Engineer/Technician/Analyst/Operator): ",
                  "Engineer", "Technician", "Analyst", "Operator"
               );
            } else if (colLower.equals("manager_type")) {
               val = readOption(
                  "\tEnter manager_type (Department/Project): ",
                  "Department", "Project"
               );
            } else if (table.equals("project") && colLower.equals("status")) {
               val = readOption(
                  "\tEnter status (Planned/Active/Completed): ",
                  "Planned", "Active", "Completed"
               );
            } else if (table.equals("machinery") && colLower.equals("status")) {
               val = readOption(
                  "\tEnter status (Operational/Maintenance/Idle): ",
                  "Operational", "Maintenance", "Idle"
               );
            } else if (colLower.equals("start_date") || colLower.equals("end_date") || colLower.equals("next_maintenance_date")) {
               // for project and maintenance data
               val = readDate("\tEnter new date (YYYY-MM-DD): ");
            } else if (colLower.equals("start_time") || colLower.equals("end_time")) {
               // for meeting timestamp (date and time)
               val = readTimestamp("\tEnter new timestamp (YYYY-MM-DD HH:MM:SS): ");
            } else {
               val = readString("\tEnter new value: ");
            }

            // String formattedVal = isInt ? val : "'" + val + "'";
            
           String query = "UPDATE " + table + " SET " + col + " = ? WHERE " + idCol + " = ?";

try (PreparedStatement stmt = esql._connection.prepareStatement(query)) {
    if (isInt) {
        stmt.setInt(1, Integer.parseInt(val));
    } else if (colLower.equals("start_date")
            || colLower.equals("end_date")
            || colLower.equals("next_maintenance_date")) {
        stmt.setDate(1, java.sql.Date.valueOf(val));
    } else if (colLower.equals("start_time") || colLower.equals("end_time")) {
        stmt.setTimestamp(1, java.sql.Timestamp.valueOf(val));
    } else {
        stmt.setString(1, val);
    }

    stmt.setInt(2, id);
    stmt.executeUpdate();
}
            System.out.println("Record updated!");
         } else {
            System.out.println("No matching " + idCol + " found.");
         }
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }//end UpdateRecord

   public static void DeleteRecord(ProjectExplorer esql){
      try {
         System.out.println("\nChoose a table to delete from:");
         System.out.println("  1. manager        2. department      3. employee");
         System.out.println("  4. project        5. machinery       6. inventory_item");
         System.out.println("  7. supplier       8. room            9. meeting");
         int choice = readChoice(1, 2, 3, 4, 5, 6, 7, 8, 9);

         String table = "";
         String idCol = "";

         if (choice == 1) {
            table = "manager"; idCol = "managerID";
         } else if (choice == 2) {
            table = "department"; idCol = "departmentID";
         } else if (choice == 3) {
            table = "employee"; idCol = "employeeID";
         } else if (choice == 4) {
            table = "project"; idCol = "projectID";
         } else if (choice == 5) {
            table = "machinery"; idCol = "machineID";
         } else if (choice == 6) {
            table = "inventory_item"; idCol = "itemID";
         } else if (choice == 7) {
            table = "supplier"; idCol = "supplierID";
         } else if (choice == 8) {
            table = "room"; idCol = "roomID";
         } else if (choice == 9) {
            table = "meeting"; idCol = "meetingID";
         } else {
            System.out.println("Unrecognized choice!");
            return;
         }

         // int id = readInt("\tEnter " + idCol + " value: ");

         // String checkQuery = "SELECT * FROM " + table + " WHERE " + idCol + " = " + id + ";";
         // if (esql.executeQuery(checkQuery) > 0) {
         //    String query = "DELETE FROM " + table + " WHERE " + idCol + " = " + id + ";";
         //    esql.executeUpdate(query);
         //    System.out.println("Record deleted!");
         // } else {
         //    System.out.println("No matching " + idCol + " found.");
         // }
         int id = readInt("\tEnter " + idCol + " value: ");

String checkQuery = "SELECT * FROM " + table + " WHERE " + idCol + " = ?";
try (PreparedStatement checkStmt = esql._connection.prepareStatement(checkQuery)) {
    checkStmt.setInt(1, id);

    try (ResultSet row = checkStmt.executeQuery()) {
        if (!row.next()) {
            System.out.println("No matching " + idCol + " found.");
            return;
        }

        ResultSetMetaData columns = row.getMetaData();
        for (int i = 1; i <= columns.getColumnCount(); i++) {
            System.out.print(columns.getColumnName(i) + "\t");
        }
        System.out.println();

        for (int i = 1; i <= columns.getColumnCount(); i++) {
            System.out.print(row.getString(i) + "\t");
        }
        System.out.println();
    }
}

String query = "DELETE FROM " + table + " WHERE " + idCol + " = ?";
try (PreparedStatement stmt = esql._connection.prepareStatement(query)) {
    stmt.setInt(1, id);

    if (stmt.executeUpdate() == 1) {
        System.out.println("Record deleted!");
    } else {
        System.out.println("No matching " + idCol + " found.");
    }
}
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }//end DeleteRecord

   public static void MeaningfulQueries(ProjectExplorer esql){
      try {
         System.out.println("\n--- Meaningful Queries ---");
         System.out.println("1. Show employees, department, and machinery assigned to a project");
         System.out.println("2. Find employees not assigned to any active project");
         System.out.println("3. List machines by next maintenance date (earliest first)");
         System.out.println("4. Find projects with enough inventory for all required materials");
         System.out.println("5. List inventory items with stock below total active project demand");
         System.out.println("6. List suppliers for a selected inventory item");
         System.out.println("7. List meetings scheduled for a selected project");
         int choice = readChoice(1, 2, 3, 4, 5, 6, 7);

         String query = "";
         int[] values = new int[0];

         if (choice == 1) {
            int projID = readInt("\tEnter projectID (1-1000): ");
            values = new int[] {projID};
            query = "SELECT P.projectID, P.name AS project_name, D.name AS department_name, " +
                    "E.name AS employee_name, M.name AS machine_name " +
                    "FROM project P " +
                    "INNER JOIN department D ON P.departmentID = D.departmentID " +
                    "INNER JOIN worked_on_by W ON P.projectID = W.projectID " +
                    "INNER JOIN employee E ON W.employeeID = E.employeeID " +
                    "INNER JOIN used_by U ON P.projectID = U.projectID " +
                    "INNER JOIN machinery M ON U.machineID = M.machineID " +
                    "WHERE P.projectID = ?";

         } else if (choice == 2) {
            query = "SELECT E.employeeID, E.name, E.email, E.job_title " +
                    "FROM employee E " +
                    "WHERE E.employeeID NOT IN (" +
                    "    SELECT W.employeeID " +
                    "    FROM worked_on_by W " +
                    "    INNER JOIN project P ON W.projectID = P.projectID " +
                    "    WHERE W.employeeID = E.employeeID AND P.status = 'Active');";

         } else if (choice == 3) {
            query = "SELECT M.machineID, M.name, M.status, M.next_maintenance_date " +
                    "FROM machinery M " +
                    "ORDER BY M.next_maintenance_date ASC;";

         } else if (choice == 4) {
            query = "SELECT P.projectID, P.name, P.status " +
                    "FROM project P " +
                    "WHERE P.projectID NOT IN (" +
                    "    SELECT R.projectID " +
                    "    FROM required_by R " +
                    "    INNER JOIN inventory_item I ON R.itemID = I.itemID " +
                    "    WHERE R.quantity_required > I.quantity_in_stock);";

         } else if (choice == 5) {
            query = "SELECT I.itemID, I.name, I.quantity_in_stock, SUM(R.quantity_required) AS total_required " +
                    "FROM inventory_item I " +
                    "INNER JOIN required_by R ON I.itemID = R.itemID " +
                    "INNER JOIN project P ON R.projectID = P.projectID " +
                    "WHERE P.status = 'Active' " +
                    "GROUP BY I.itemID " +
                    "HAVING I.quantity_in_stock < SUM(R.quantity_required);";

         } else if (choice == 6) {
            int itemID = readInt("\tEnter itemID (1-50000): ");
            values = new int[] {itemID};
            query = "SELECT S.supplierID, S.name, S.contact_info " +
                    "FROM supplier S " +
                    "INNER JOIN supplied_by SB ON S.supplierID = SB.supplierID " +
                    "WHERE SB.itemID = ?";

         } else if (choice == 7) {
            int projID = readInt("\tEnter projectID (1-1000): ");
            values = new int[] {projID};
            query = "SELECT M.meetingID, M.topic, M.start_time, M.end_time, R.name AS room_name " +
                    "FROM meeting M " +
                    "INNER JOIN room R ON M.roomID = R.roomID " +
                    "WHERE M.projectID = ? " +
                    "ORDER BY M.start_time ASC;";

         } else {
            System.out.println("Unrecognized choice!");
            return;
         }

         int rowCount = esql.executeQuery(query,values);
         System.out.println("total row(s): " + rowCount);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }//end MeaningfulQueries

}//end ProjectExplorer