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
         // Phase 1: Insert records into your tables
         // Example:
         // String query = "INSERT INTO manager (managerID, name, email, manager_type) VALUES (...);";
         // esql.executeUpdate(query);
         System.out.println("InsertRecord not implemented yet.");
      } catch (Exception e) {
         System.err.println (e.getMessage());
      }
   }//end InsertRecord

   public static void SearchRecords(ProjectExplorer esql){
      try {
         // Phase 2: Search / SELECT records from your tables
         // Example:
         // String query = "SELECT * FROM manager;";
         // int rowCount = esql.executeQuery(query);
         // System.out.println ("total row(s): " + rowCount);
         System.out.println("SearchRecords not implemented yet.");
      } catch (Exception e) {
         System.err.println (e.getMessage());
      }
   }//end SearchRecords

   public static void UpdateRecord(ProjectExplorer esql){
      try {
         // Phase 3: Update records in your tables
         // Example:
         // String query = "UPDATE employee SET job_title = '...' WHERE employeeID = ...;";
         // esql.executeUpdate(query);
         System.out.println("UpdateRecord not implemented yet.");
      } catch (Exception e) {
         System.err.println (e.getMessage());
      }
   }//end UpdateRecord

   public static void DeleteRecord(ProjectExplorer esql){
      try {
         // Phase 4: Delete records from your tables
         // Example:
         // String query = "DELETE FROM room WHERE roomID = ...;";
         // esql.executeUpdate(query);
         System.out.println("DeleteRecord not implemented yet.");
      } catch (Exception e) {
         System.err.println (e.getMessage());
      }
   }//end DeleteRecord

   public static void MeaningfulQueries(ProjectExplorer esql){
      try {
         // Phase 5: Complex / join / aggregate SQL queries
         // Example:
         // String query = "SELECT ...;";
         // int rowCount = esql.executeQuery(query);
         // System.out.println ("total row(s): " + rowCount);
         System.out.println("MeaningfulQueries not implemented yet.");
      } catch (Exception e) {
         System.err.println (e.getMessage());
      }
   }//end MeaningfulQueries

}//end ProjectExplorer