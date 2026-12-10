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
   public int executeQuery (String query) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the query instruction
      ResultSet rs = stmt.executeQuery (query);

      /*
       ** obtains the metadata object for the returned result set.  The metadata
       ** contains row and column info.
       */
      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

      // iterates through the result set and output them to standard out.
      boolean outputHeader = true;
      while (rs.next()){
	 if(outputHeader){
	    for(int i = 1; i <= numCol; i++){
		System.out.print(rsmd.getColumnName(i) + "\t");
	    }
	    System.out.println();
	    outputHeader = false;
	 }
         for (int i=1; i<=numCol; ++i)
            System.out.print (rs.getString (i) + "\t");
         System.out.println ();
         ++rowCount;
      }//end while
      stmt.close ();
      return rowCount;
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

            switch (readChoice()){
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
   public static int readChoice() {
      int input;
      // returns only if a correct value is given.
      do {
         System.out.print("Please make your choice: ");
         try { // read the integer, parse it and break.
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
            continue;
         }//end try
      }while (true);
      return input;
   }//end readChoice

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
         int choice = readChoice();

         if (choice == 1) {
            System.out.print("\tEnter employeeID: ");
            String empID = in.readLine().trim();
            System.out.print("\tEnter name: ");
            String name = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter email: ");
            String email = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter job_title (Engineer/Technician/Analyst/Operator): ");
            String title = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter departmentID: ");
            String deptID = in.readLine().trim();
            System.out.print("\tEnter managerID: ");
            String mgrID = in.readLine().trim();

            String query = "INSERT INTO employee VALUES (" + empID + ", '" + name + "', '" + email + "', '" + title + "', " + deptID + ", " + mgrID + ");";
            esql.executeUpdate(query);
            System.out.println("Employee inserted!");

         } else if (choice == 2) {
            System.out.print("\tEnter projectID: ");
            String projID = in.readLine().trim();
            System.out.print("\tEnter project name: ");
            String name = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter start_date (YYYY-MM-DD): ");
            String startDate = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter end_date (YYYY-MM-DD): ");
            String endDate = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter status (Planned/Active/Completed): ");
            String status = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter departmentID: ");
            String deptID = in.readLine().trim();
            System.out.print("\tEnter managerID: ");
            String mgrID = in.readLine().trim();

            String query = "INSERT INTO project VALUES (" + projID + ", '" + name + "', '" + startDate + "', '" + endDate + "', '" + status + "', " + deptID + ", " + mgrID + ");";
            esql.executeUpdate(query);
            System.out.println("Project inserted!");

         } else if (choice == 3) {
            System.out.print("\tEnter meetingID: ");
            String meetingID = in.readLine().trim();
            System.out.print("\tEnter start_time (HH:MM:SS): ");
            String startTime = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter end_time (HH:MM:SS): ");
            String endTime = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter topic: ");
            String topic = in.readLine().trim().replace("'", "''");
            System.out.print("\tEnter projectID: ");
            String projID = in.readLine().trim();
            System.out.print("\tEnter roomID: ");
            String roomID = in.readLine().trim();

            String query = "INSERT INTO meeting VALUES (" + meetingID + ", '" + startTime + "', '" + endTime + "', '" + topic + "', " + projID + ", " + roomID + ");";
            esql.executeUpdate(query);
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
         int choice = readChoice();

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

         System.out.print("\tEnter " + idCol + " value: ");
         String id = in.readLine().trim();

         String query = "SELECT * FROM " + table + " WHERE " + idCol + " = " + id + ";";
         int rowCount = esql.executeQuery(query);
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
         int choice = readChoice();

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
            attrs = "start_time (HH:MM:SS), end_time (HH:MM:SS), topic, projectID, roomID";
         } else {
            System.out.println("Unrecognized choice!");
            return;
         }

         System.out.print("\tEnter " + idCol + " value: ");
         String id = in.readLine().trim();

         String checkQuery = "SELECT * FROM " + table + " WHERE " + idCol + " = " + id + ";";
         if (esql.executeQuery(checkQuery) > 0) {
            System.out.println("\tColumns: " + attrs);
            System.out.print("\tEnter column name to update: ");
            String col = in.readLine().trim();
            System.out.print("\tEnter new value: ");
            String val = in.readLine().trim().replace("'", "''");

            // Integer columns do not get single quotes; all text/date/time columns do
            String colLower = col.toLowerCase();
            boolean isInt = colLower.endsWith("id") || colLower.equals("price")
                         || colLower.equals("quantity_in_stock") || colLower.equals("contact_info")
                         || colLower.equals("capacity");

            String formattedVal = isInt ? val : "'" + val + "'";
            String query = "UPDATE " + table + " SET " + col + " = " + formattedVal + " WHERE " + idCol + " = " + id + ";";

            esql.executeUpdate(query);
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
         int choice = readChoice();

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

         System.out.print("\tEnter " + idCol + " value: ");
         String id = in.readLine().trim();

         String checkQuery = "SELECT * FROM " + table + " WHERE " + idCol + " = " + id + ";";
         if (esql.executeQuery(checkQuery) > 0) {
            String query = "DELETE FROM " + table + " WHERE " + idCol + " = " + id + ";";
            esql.executeUpdate(query);
            System.out.println("Record deleted!");
         } else {
            System.out.println("No matching " + idCol + " found.");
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
         int choice = readChoice();

         String query = "";

         if (choice == 1) {
            System.out.print("\tEnter projectID (1-1000): ");
            String projID = in.readLine().trim();
            query = "SELECT P.projectID, P.name AS project_name, D.name AS department_name, " +
                    "E.name AS employee_name, M.name AS machine_name " +
                    "FROM project P " +
                    "INNER JOIN department D ON P.departmentID = D.departmentID " +
                    "INNER JOIN worked_on_by W ON P.projectID = W.projectID " +
                    "INNER JOIN employee E ON W.employeeID = E.employeeID " +
                    "INNER JOIN used_by U ON P.projectID = U.projectID " +
                    "INNER JOIN machinery M ON U.machineID = M.machineID " +
                    "WHERE P.projectID = " + projID + ";";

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
            System.out.print("\tEnter itemID (1-50000): ");
            String itemID = in.readLine().trim();
            query = "SELECT S.supplierID, S.name, S.contact_info " +
                    "FROM supplier S " +
                    "INNER JOIN supplied_by SB ON S.supplierID = SB.supplierID " +
                    "WHERE SB.itemID = " + itemID + ";";

         } else if (choice == 7) {
            System.out.print("\tEnter projectID (1-1000): ");
            String projID = in.readLine().trim();
            query = "SELECT M.meetingID, M.topic, M.start_time, M.end_time, R.name AS room_name " +
                    "FROM meeting M " +
                    "INNER JOIN room R ON M.roomID = R.roomID " +
                    "WHERE M.projectID = " + projID + " " +
                    "ORDER BY M.start_time ASC;";

         } else {
            System.out.println("Unrecognized choice!");
            return;
         }

         int rowCount = esql.executeQuery(query);
         System.out.println("total row(s): " + rowCount);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }//end MeaningfulQueries

}//end ProjectExplorer