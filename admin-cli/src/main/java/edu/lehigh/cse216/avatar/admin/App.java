package xxxx.xxxx.xxxx.admin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.io.IOException;

import java.util.ArrayList;
import java.util.Map;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * App is our basic admin app. For now, it is a demonstration of the six key
 * operations on a database: connect, insert, update, query, delete, disconnect
 */
public class App {

    /**
     * Print the menu for our program
     */
    static void menu() {
        System.out.println("MAIN MENU FOR ADMIN USE (>n<.)  ¯\\_(ツ)_/¯ \n");
        // CREATE/DROP ONE OF THE FOUR TABLES
        System.out.printf("%-65s\t%s\n", "Create 1 of the 4 tables with the following: ", "Drop 1 of the 4 tables with the following: ");
        System.out.printf("%-65s\t%s\n", "  [v] Create buzzusers", "  [r] Drop buzzusers");
        System.out.printf("%-65s\t%s\n", "  [c] Create idea", "  [e] Drop idea");
        System.out.printf("%-65s\t%s\n", "  [x] Create like", "  [w] Drop like");
        System.out.printf("%-65s\t%s\n", "  [z] Create dislike", "  [q] Drop dislike");
        System.out.printf("%-65s\t%s\n", "  [C] Create comments", "  [W] Drop comments");
        System.out.printf("%-65s\t%s\n", "  [Z] Create messages", "  [Y] Drop messages");
        System.out.printf("%-65s\t%s\n\n", "  [U] Create dmusers", "  [V] Drop dmusers");


        // QUERY FOR SPECIFIC/ALL ITEM ON ANY TABLE
        System.out.printf("%-65s\t%s\n", "Query for one specific item with the following: ", "Query for all the information in a table with the following: ");
        System.out.printf("%-65s\t%s\n", "  [1] Query for a specific row in buzzuser", "  [6] Query for buzzuser table all rows");
        System.out.printf("%-65s\t%s\n", "  [2] Query for a specific row in idea", "  [7] Query for like table all rows");
        System.out.printf("%-65s\t%s\n", "  [3] Query for a specific row in like", "  [8] Query for idea table all rows");
        System.out.printf("%-65s\t%s\n", "  [4] Query for a specific row in dislike", "  [9] Query for dislike table all rows");
        System.out.printf("%-65s\t%s\n", "  [5] Query for a specific row in comments", "  [0] Query for comments table all rows");
        System.out.printf("%-65s\t%s\n", "  [A] Query for a specific row in messages", "  [B] Query for messages table all rows");
        System.out.printf("%-65s\t%s\n\n", "  [E] Query for a specific row in dmusers", "  [G] Query for dmusers table all rows");


        // DELETE/INSERT A ROW IN ONE OF THE FOUR TABLES
        System.out.printf("%-65s\t%s\n", "Delete a row in a specfic table with the following: ", "Insert a row in a specific table with the following: ");
        System.out.printf("%-65s\t%s\n", "  [p] Delete a row in buzzuser", "  [l] Insert a new row in buzzuser");
        System.out.printf("%-65s\t%s\n", "  [o] Delete a row in idea", "  [k] Insert a new row in idea");
        System.out.printf("%-65s\t%s\n", "  [i] Delete a row in likes", "  [j] Insert a new row in likes");
        System.out.printf("%-65s\t%s\n", "  [u] Delete a row in dislikes", "  [h] Insert a new row in dislikes");
        System.out.printf("%-65s\t%s\n", "  [y] Delete a row in comments", "  [g] Insert a new row in comments");
        System.out.printf("%-65s\t%s\n", "  [t] Delete a row in messages", "  [f] Insert a new row in messages");
        System.out.printf("%-65s\t%s\n\n", "  [s] Delete a row in dmusers", "  [d] Insert a new row in dmusers");


        // UPDATE A ROW IN ONE OF THE FOUR TABLES
        System.out.printf("%-65s\t%s\n", "Update a row in a specific table with the following: ", "Access Drive API");
        System.out.printf("%-65s\t%s\n", "  [m] Update a row in buzzuser", "   [D] Display All Files");
        System.out.printf("%-65s\t%s\n", "  [n] Update a row in idea", "   [L] Delete Least Recently Used File");
        System.out.printf("%-65s\t%s\n\n", "  [b] Update a row in commments", "   [F] Delete a File By Index");
        // UPDATING OF A LIKE AND DISLIKE HAPPEN WITHIN THE INSERTING
        // System.out.println(" [b] Update a row in like");
        // System.out.println(" [g] Update a row in dislike");
        // EXTRAS
        System.out.println("Extra Commands");
        System.out.println("  [Q] Quit Program");
        System.out.println("  [?] Help (this message)");
    }

    /**
     * Ask the user to enter a menu option; repeat until we get a valid option
     * 
     * @param in A BufferedReader, for reading from the keyboard
     * 
     * @return The character corresponding to the chosen menu option
     */
    static char prompt(BufferedReader in) {
        // The valid actions:
        String actions = "ABCDEFGLQUVWYZbcdefghijklmnopqrstuvwxyz1234567890?";// change the valid action to above
        // We repeat until a valid single-character option is selected
        while (true) {
            System.out.print("[" + actions + "] :> ");
            String action;
            try {
                action = in.readLine();
            } catch (IOException e) {
                e.printStackTrace();
                continue;
            }
            if (action.length() != 1)
                continue;
            if (actions.contains(action)) {
                return action.charAt(0);
            }
    
            System.out.println(">>>>>>>>>>>>>>>>INVALID COMMAND<<<<<<<<<<<<<<<\n ");
        }
    }

    /**
     * Ask the user to enter a String message
     * 
     * @param in      A BufferedReader, for reading from the keyboard
     * @param message A message to display when asking for input
     * 
     * @return The string that the user provided. May be "".
     */
    static String getString(BufferedReader in, String message) {
        String s;
        try {
            System.out.print(message + " :> ");
            s = in.readLine();
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
        return s;
    }

    /**
     * Ask the user to enter an integer
     * 
     * @param in      A BufferedReader, for reading from the keyboard
     * @param message A message to display when asking for input
     * 
     * @return The integer that the user provided. On error, it will be -1
     */
    static int getInt(BufferedReader in, String message) {
        int i = -1;
        try {
            System.out.print(message + " :> ");
            i = Integer.parseInt(in.readLine());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return i;
    }

    /**
     * The main routine runs a loop that gets a request from the user and
     * processes it
     * 
     * @param argv Command-line options. Ignored by this program.
     * @throws GeneralSecurityException
     * @throws IOException
     */
    public static void main(String[] argv) throws IOException, GeneralSecurityException {
        // get the Postgres configuration from the environment
        Map<String, String> env = System.getenv();
        String db_url = env.get("DATABASE_URL");
        // Get a fully-configured connection to the database, or exit
        // immediately
        Database db = Database.getDatabase(db_url);

        if (db == null)
            return;

        // Start our basic command-line interpreter:
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        menu();
        while (true) {
            // Get the user's request, and do it
            //
            // NB: for better testability, each action should be a separate
            // function call
            char action = prompt(in);
            if(action == '?'){
                menu();
            }
            else if(action == 'D'){
                FileOperations.Show_files();
            }
            else if(action == 'L'){
                FileOperations.Delete_LeastUsed();
            }
            else if(action == 'F'){
                FileOperations.Show_files();
                int index = getInt(in, "Enter the index of the file to delete: ");
                FileOperations.Delete_FileBySelection(index);
            }
            else if (action == 'Q') {// ad more else if statement for "likes"
                break;
            } else if (action == 'v') { // create buzzusers table   
                db.createTable();
            } else if (action == 'c') { // create idea table
                db.createTablei();
            } else if (action == 'x') { // create like table
                db.createTablel();
            } else if (action == 'z') { // create dislike table
                db.createTabled();
            } else if (action == 'C') { // create comments table
                db.createTablec();
            } else if (action == 'Z') { // create messages table
                db.createTabler();
            } else if (action == 'U') { // create dmusers table
                db.createTableu();
            } else if (action == 'r') { // drop buzzusers table
                db.dropTable();
            } else if (action == 'e') { // drop ideas table
                db.dropTablei();
            } else if (action == 'w') { // drop likes table
                db.dropTablel();
            } else if (action == 'q') { // drop dislike table
                db.dropTabled();
            } else if (action == 'W') { // drop comments table
                db.dropTablec();
            } else if (action == 'Y') { // drop messages table
                db.dropTabler();
            } else if (action == 'V') { // drop dmusers table
                db.dropTableu();
            } else if (action == '1') { // query for a specific user in buzzusers
                String username = getString(in, "\n Enter the username");
                Database.RowData res = db.selectOne(username);
                if (res != null) {
                    System.out.println("\n<----------------------------------------->\n");
                    System.out.println("  sub: [" + res.msub + "] " + " email: [" + res.memail + "] " + " name: [" + res.mname + "] "
                            + " username: [" + res.musername + "] " + " pictureURL: [" + res.mpictureURL + "] " + " locale: [" + res.mlocale + "] "
                            + " famileName: [" + res.mfamilyName + "] " + " givenName: [" + res.mgivenName + "] \n");
                    System.out.println("<----------------------------------------->\n");
                }
            } else if (action == '2') { // query for a specific idea
                int id = getInt(in, "\nEnter the row id");
                Database.RowDatai res = db.selectOnei(id);
                if (res != null) {
                    System.out.println("\n<----------------------------------------->\n");
                    System.out.println(
                            "  Id: [" + res.lId + "] " + " username: [" + res.lusername + "] " + " description [" + res.ldescription + "] ");
                     System.out.println("<----------------------------------------->\n");
                }
            } else if (action == '3') { // query for a specific like
                int idea = getInt(in, "Enter the idea of the like");
                String username = getString(in, "Enter the username associated with the like");
                Database.RowDatal res = db.selectOnel(idea, username);
                if (res != null) {
                    System.out.println(" idea: [" + res.lidea + "] " + " username: [" + res.lusername + "] \n");
                }
            } else if (action == '4') { // query for a specific dislike
                int idea = getInt(in, "Enter the idea of the dislike");
                String username = getString(in, "Enter the username associated with the dislike");
                Database.RowDatad res = db.selectOned(idea, username);
                if (res != null) {
                    System.out.println(" idea: [" + res.didea + "] " + " username: [" + res.dusername + "] \n");
                }
            } else if (action == '5') { // query for a specific comment
                int id = getInt(in, "Enter the id of the comment you're making");
                // int idea = getInt(in, "Enter the id of the idea the comment is for");
                // String username = getString(in, "Enter the username to associate with the
                // comment");
                // String description = getString(in, "Enter the description of the comment you
                // want to make");
                Database.RowDatac res = db.selectOnec(id);
                if (res != null) {
                    System.out.println(" id: [" + res.cid + "] " + " idea: [" + res.cidea + "] " + " username: [" + res.cusername + "] "
                            + " description: [" + res.cdescription + "] \n");
                }
            } else if (action == 'A') { // query for a specific message
                int chatid = getInt(in, "Enter the chatid of the message you're making");
                String sender = getString(in, "Enter the sender associated with the message");
                String timestamp = getString(in, "Enter the timestamp");
                Database.RowDatar res = db.selectOner(chatid, sender, timestamp);
                if (res != null) {
                    System.out.println(" chatid: [" + res.rchatid + "] " + " sender: [" + res.rsender + "] " + " message: [" + res.rmessage + "] " + " timestamp: [" + res.rtimestamp + "] " + " link: [" + res.rlink + "] \n");
                }

            } else if (action == 'E') { // query for a specific dmuser
                int chatid = getInt(in, "Enter the chatid of the DM User you're making");
                String username = getString(in, "Enter the username associated with the chat user");
                Database.RowDatau res = db.selectOneu(chatid, username);
                if (res != null) {
                    System.out.println(" chatid: [" + res.uchatid + "] " + " username: [" + res.uusername + "] " + " chatName: [" + res.uchatName + "] \n");
                }

            } else if (action == '6') { // query for all the buzzusers
                ArrayList<Database.RowData> res = db.selectAll();
                if (res == null)
                    continue;
                System.out.println("  Current buzzuser Contents");
                System.out.printf("%-20s\t%-20s\t%-20s\t%-20s\t%-20s\t%-20s\t%-20s\t%-20s\n", "Sub", "Email", "Name", "Username", "PictureURL", "Locale", "FamilyName", "GivenName");
                System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
                for (Database.RowData rd : res) {
                    System.out.printf("%-20s\t%-20s\t%-20s\t%1.17s..]\t%15.17s..]\t%-20s\t%-20s\t%-20s\n", "[" + rd.msub + "]", 
                    "[" + rd.memail + "]", "[" + rd.mname + "]", "[" + rd.musername + "]", 
                    "[" + rd.mpictureURL + "]", "[" + rd.mlocale + "]", "[" + rd.mfamilyName + "]", "[" + rd.mgivenName + "]");

                }
                System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");

            } else if (action == '7') {// query for all the likes in like table
                ArrayList<Database.RowDatal> res = db.selectAlll();
                if (res == null)
                    continue;
                System.out.println("  Current like Contents\n");
                System.out.printf("  %-5s\t%s\n", "Idea", "Username");
                System.out.println("  -------------------------");
                for (Database.RowDatal rd : res) {
                    System.out.println("  [" + rd.lidea + "] " + "  [" + rd.lusername + "] ");
                }
                System.out.println("  -------------------------\n");

            } else if (action == '8') {// query for all the ideas table
                ArrayList<Database.RowDatai> res = db.selectAlli();
                if (res == null)
                    continue;
                System.out.println("  Current idea Contents\n");
                System.out.printf("  %-5s\t%-17s\t%s\n", "Idea", "Username", "Description");
                System.out.println("  -------------------------------------------------------");
                for (Database.RowDatai rd : res) {
                    System.out.printf("  %-5s\t%-17s\t%s\n", "[" + rd.lId+ "] ", "[" + rd.lusername + "]", "[" + rd.ldescription + "]");
                    
                }
                System.out.println("  -------------------------------------------------------\n");

            } else if (action == '9') { // query for all dislikes
                ArrayList<Database.RowDatad> res = db.selectAlld();
                if (res == null)
                    continue;
                System.out.println("  Current dislike Contents\n");
                System.out.printf("  %-5s\t%s\n", "Idea", "Username");
                System.out.println("  -------------------------");
                for (Database.RowDatad rd : res) {
                    System.out.println("  [" + rd.didea + "] " + " [" + rd.dusername + "] ");
                }
                System.out.println("  -------------------------\n");

            } else if (action == '0') {// query for all the comments table
                ArrayList<Database.RowDatac> res = db.selectAllc();
                if (res == null)
                    continue;
                System.out.println("  Current comments Contents\n");
                System.out.printf("  %-5s\t%-5s\t%-17s\t%s\n", "Id", "Idea", "Username", "Description");
                System.out.println("  -----------------------------------------------------------------------------");
                for (Database.RowDatac rd : res) {
                    System.out.printf("  %-5s\t%-5s\t%-17s\t%s\n", "[" + rd.cid + "] " , "[" + rd.cidea + "]" , "[" + rd.cusername + "]"
                    , "[" + rd.cdescription + "]");

                }
                System.out.println("  -----------------------------------------------------------------------------\n");

            } else if (action == 'B') {// query for all the messages table -- NEW
                ArrayList<Database.RowDatar> res = db.selectAllr();
                if (res == null)
                    continue;
                System.out.println("  Current messages Contents\n");
                System.out.printf("  %-5s\t%s\t\t%s\t%s\t%s\n", "ChatID", "Sender", "Message", "Timestamp", "Link");
                System.out.println("  -----------------------------------------------------------------------------");
                for (Database.RowDatar rd : res) {
                    System.out.printf("  %-5s\t%s\t%s\t%s\n", "[" + rd.rchatid + "] " , "[" + rd.rsender + "]" , "[" + rd.rmessage + "]" , "[" + rd.rtimestamp + "]" , "[" + rd.rlink + "]");

                }
                System.out.println("  -----------------------------------------------------------------------------\n");
            
            } else if (action == 'G') {// query for all the dmusers table -- NEW
                ArrayList<Database.RowDatau> res = db.selectAllu();
                if (res == null)
                    continue;
                System.out.println("  Current dmusers Contents\n");
                System.out.printf("  %-5s\t%s\t%s\n", "ChatID", "Username", "chatName");
                System.out.println("  -----------------------------------------------------------------------------");
                for (Database.RowDatau rd : res) {
                    System.out.printf("  %-5s\t%s\t%s\n", "[" + rd.uchatid + "] " , "[" + rd.uusername + "]" , "[" + rd.uchatName + "]");

                }
                System.out.println("  -----------------------------------------------------------------------------\n");

            } else if (action == 'p') { // delete row in buzzuser
                String sub = getString(in, "Enter the user's sub");
                int res = db.deleteRow(sub);
                System.out.println("  " + res + " rows deleted\n");
            } else if (action == 'o') { // delete row in idea
                int id = getInt(in, "Enter the row ID");
                if (id == -1)
                    continue;
                int res = db.deleteRowi(id);
                if (res == -1)
                    continue;
                System.out.println("  " + res + " rows deleted\n");
            } else if (action == 'i') { // delete row in likes
                int idea = getInt(in, "Enter the id of the idea you want to remove like from");
                String username = getString(in, "Enter your username");
                if (idea == -1) {
                    System.out.println("The indicated idea id not found, please check and try again\n");
                    continue;
                }
                int res = db.deleteRowl(idea, username);
                System.out.println("  " + res + " rows deleted\n");

            } else if (action == 'u') { // delete row in dislikes
                int idea = getInt(in, "Enter the id of the idea you want to remove a dislike from"); // get user input
                String username = getString(in, "Enter your username");
                if (idea == -1) {
                    System.out.println("The indicated idea was not found, please check and try again\n");
                }
                int res = db.deleteRowd(idea, username);
                System.out.println(" " + res + " rows deleted\n");

            } else if (action == 'y') { // delete row in comments
                int id = getInt(in, "Enter the id of the comment you want to remove");
                if (id == -1) {
                    System.out.println("The indicated comment was not found, please check and try again\n");
                }
                int res = db.deleteRowc(id);
                System.out.println(" " + res + " rows deleted\n");

            } else if (action == 't') { // delete row in messages
                int chatid = getInt(in, "Enter the id of the message you want to remove");
                String sender = getString(in, "Enter the sender");
                String timestamp = getString(in, "Enter the timestamp");
                if (chatid == -1) {
                    System.out.println("The indicated message was not found, please check and try again\n");
                }
                int res = db.deleteRowr(chatid, sender, timestamp);
                System.out.println(" " + res + " rows deleted\n");

            } else if (action == 's') { // delete row in dmusers
                int chatid = getInt(in, "Enter the chatID of the DM user you want to remove");
                String username = getString(in, "Enter the username of the DM user you want to remove");
                if (chatid == -1) {
                    System.out.println("The indicated dmuser was not found, please check and try again\n");
                }
                int res = db.deleteRowu(chatid, username);
                System.out.println(" " + res + " rows deleted\n");

            } else if (action == 'l') { // insert new row in buzzusers
                String sub = getString(in, "Enter your unique sub ");
                String email = getString(in, "Enter your email");
                String name = getString(in, "Enter your name");
                String username = getString(in, "Enter the username");
                String pictureURL = getString(in, "Enter the url of your photo");
                String locale = getString(in, "Enter where your are from");
                String familyName = getString(in, "Enter your family name");
                String givenName = getString(in, "Enter your given name");
                String sessionKey = getString(in, "Enter your session key");
                if (sub.equals("") || email.equals("") || name.equals("") || username.equals("")
                        || pictureURL.equals("") || locale.equals("") || familyName.equals("") || givenName.equals("")
                        || sessionKey.equals("")) {
                    System.out.println(
                            "You are missing one of the required fields to create an account, please try again. \n");
                    continue;
                }
                int res = db.insertRow(sub, email, name, username, pictureURL, locale, familyName, givenName,
                        sessionKey);
                System.out.println(res + " rows added\n");

            } else if (action == 'k') { // insert new row in idea
                int id = getInt(in, "Enter the id");
                String username = getString(in, "Enter the username");
                String description = getString(in, "Enter the description");
                String link = getString(in, "Enter the link");
                if (id == -1 || username.equals("") || description.equals(""))
                    continue;
                int res = db.insertRowi(id, username, description, link);
                System.out.println(res + " rows added\n");

            } else if (action == 'j') { // insert new row in likes
                int idea = 0;
                idea = getInt(in, "Enter the id of an idea to like");
                String username = getString(in, "Enter username associated with the like");
                if (idea == 0 || username.equals("")) {
                    System.out.println("Please fill in both an idea id and a username\n");
                    continue;
                }
                // CHECK THAT THE USER HASN'T ALREADY DISLIKED THE POST.
                Database.RowDatad res = db.selectOned(idea, username);
                if (res == null) { // if the user hasn't disliked the post, proceed to insert row normally
                    int result = db.insertRowl(idea, username);
                    System.out.println(result + " rows added\n");
                } else { // then user disliked the post first, so have to remove the dislike and add the
                         // like after
                    int resultDislike = db.deleteRowd(idea, username);
                    System.out.println("  " + resultDislike + " rows deleted from the dislike table\n");
                    int result = db.insertRowl(idea, username);
                    System.out.println("  " + result + " rows added to the like table\n");
                }

            } else if (action == 'h') { // insert new row in dislikes
                int idea = getInt(in, "Enter the id of an idea to dislike");
                String username = getString(in, "Enter username associated with the like");
                if (idea == -1 || username.equals("")) {
                    System.out.println("Please fill in both an idea id and a username\n");
                }
                // CHECK THAT THE USER HASN'T ALREADY LIKED THAT POST
                Database.RowDatal res = db.selectOnel(idea, username); // try to select the idea from the liked table
                if (res == null) { // if the user hasn't liked the post, proceed to insert row normally
                    int result = db.insertRowd(idea, username);
                    System.out.println(result + " rows added");
                } else { // then user liked post, so have to remove like as well as add the dislike
                    int resultLike = db.deleteRowl(idea, username);
                    System.out.println("  " + resultLike + " rows deleted from the like table.\n");
                    int result = db.insertRowd(idea, username);
                    System.out.println("  " + result + " rows added to the dislike table\n");
                }
            } else if (action == 'g') { // insert new row in comments
                int id = getInt(in, "Enter the id of the comment");
                if (id == -1)
                    continue;
                int idea = getInt(in, "Enter the id of the idea you want to leave a comment on");
                if (idea == -1)
                    continue;
                String username = getString(in, "Enter the username");
                if (username.equals(""))
                    continue;
                String description = getString(in, "Enter the description");
                if (description.equals(""))
                    continue;
                String link = getString(in, "Enter the link");
                if (description.equals(""))
                    continue;
                int res = db.insertRowc(id, idea, username, description, link);
                System.out.println(res + " rows added\n");
                
            } else if (action == 'f') { // insert new row in messages
                int chatid = getInt(in, "Enter the chatId of the message");
                if (chatid == -1)
                    continue;
                String sender = getString(in, "Enter the sender");
                if (sender.equals(""))
                    continue;
                String message = getString(in, "Enter the message");
                if (message.equals(""))
                    continue;
                String timestamp = getString(in, "Enter the timestamp");
                if (timestamp.equals(""))
                    continue;
                String link = getString(in, "Enter the link");
                if (link.equals(""))
                    continue;
                int res = db.insertRowr(chatid, sender, message, timestamp, link);
                System.out.println(res + " rows added\n");
            
            } else if (action == 'd') { // insert new row in dmusers
                int chatid = getInt(in, "Enter the chatId of the dmuser");
                if (chatid == -1)
                    continue;
                String username = getString(in, "Enter the username");
                if (username.equals(""))
                    continue;
                String chatName = getString(in, "Enter the chatName");
                if (chatName.equals(""))
                    continue;
                int res = db.insertRowu(chatid, username, chatName);
                System.out.println(res + " rows added\n");

            } else if (action == 'm') { // update row buzzusers
                String username = getString(in, "Enter the username of the user you want to update");
                String email = getString(in, "Enter a new email ");
                String pictureURL = getString(in, "Enter a new pictureURL");
                String locale = getString(in, "Enter a new locale ");
                int res = db.updateOne(email, pictureURL, locale, username);
                System.out.println("  " + res + " rows updated\n");
            } else if (action == 'n') { // update row in idea
                int id = getInt(in, "Enter the idea id you want to update ");
                if (id == -1)
                    continue;
                String newDescription = getString(in, "Enter the new description");
                if (newDescription.equals(""))
                    continue;
                int res = db.updateOnei(id, newDescription);
                if (res == -1)
                    continue;
                System.out.println("  " + res + " rows updated\n");
            } else if (action == 'b') { // update row in idea
                int id = getInt(in, "Enter the id of the comment you want to change ");
                if (id == -1)
                    continue;
                String newDescription = getString(in, "Enter the new description");
                if (newDescription.equals(""))
                    continue;
                int res = db.updateOnec(id, newDescription);
                if (res == -1)
                    continue;
                System.out.println("  " + res + " rows updated\n");
            }
            // DON'T THINK WE NEED AN UPDATE FOR LIKES OR DISLIKES BC UPDATING ONE WOULD BE
            // ESSENTIALLY DELETING/REMOVING THE LIKE OR DISLIKE
            // } else if (action == 'n') {
            // System.out.println("IN THE WORKS");
            // } else if (action == 'b') { //update row in likes
            // System.out.println("IN THE WORKS");
            // } else if (action == 'g') { //update row in dislikes
            // System.out.println("IN THE WORKS");
            // }
        }
        // Always remember to disconnect from the database when the program
        // exits
        db.disconnect();
    }
}
