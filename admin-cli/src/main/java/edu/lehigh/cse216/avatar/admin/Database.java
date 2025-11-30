package xxxx.xxxx.xxxx.admin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
//new import
import java.net.URI;
import java.net.URISyntaxException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import java.util.ArrayList;

public class Database {

    private Connection mConnection;

    /**
     * Save the Database object
     */
    private static Database mDatabase;

    /**
     * The Database constructor is private: we only create Database objects
     * through the getDatabase() method.
     */
    private Database() {
    }

    /**
     * The connection to the database. When there is no connection, it should
     * be null. Otherwise, there is a valid open connection
     */
    // private Connection mConnection;

    /**
     * A prepared statement for getting all data in the database
     */
    private PreparedStatement mSelectAll;

    /**
     * A prepared statement for getting one row from the database
     */
    private PreparedStatement mSelectOne;

    /**
     * A prepared statement for deleting a row from the database
     */
    private PreparedStatement mDeleteOne;

    /**
     * A prepared statement for inserting into the database
     */
    private PreparedStatement mInsertOne;

    /**
     * A prepared statement for updating a single row in the database
     */
    private PreparedStatement mUpdateOne;

    /**
     * A prepared statement for creating the table in our database
     */
    private PreparedStatement mCreateTable;

    /**
     * A prepared statement for dropping the table in our database
     */
    private PreparedStatement mDropTable;

    // prepared statements for like and idea table
    private PreparedStatement lSelectAll;
    private PreparedStatement lSelectOne;
    private PreparedStatement lDeleteOne;
    private PreparedStatement lInsertOne;
    // private PreparedStatement lUpdateOne;
    private PreparedStatement lCreateTable;
    private PreparedStatement lDropTable;

    private PreparedStatement iSelectAll;
    private PreparedStatement iSelectOne;
    private PreparedStatement iDeleteOne;
    private PreparedStatement iInsertOne;
    private PreparedStatement iUpdateOne;
    private PreparedStatement iCreateTable;
    private PreparedStatement iDropTable;

    // prepared statements for dislike table
    private PreparedStatement dSelectAll;
    private PreparedStatement dSelectOne;
    private PreparedStatement dDeleteOne;
    private PreparedStatement dInsertOne;
    private PreparedStatement dCreateTable;
    private PreparedStatement dDropTable;

    // prepared statements for comments table
    private PreparedStatement cSelectAll;
    private PreparedStatement cSelectOne;
    private PreparedStatement cDeleteOne;
    private PreparedStatement cInsertOne;
    private PreparedStatement cUpdateOne;
    private PreparedStatement cCreateTable;
    private PreparedStatement cDropTable;

    // prepared statements for direct messaging table
    private PreparedStatement rSelectAll;
    private PreparedStatement rSelectOne;
    private PreparedStatement rDeleteOne;
    private PreparedStatement rInsertOne;
    //private PreparedStatement rUpdateOne;
    private PreparedStatement rCreateTable;
    private PreparedStatement rDropTable;

    // prepared statements for DM Users table
    private PreparedStatement uSelectAll;
    private PreparedStatement uSelectOne;
    private PreparedStatement uDeleteOne;
    private PreparedStatement uInsertOne;
    //private PreparedStatement rUpdateOne;
    private PreparedStatement uCreateTable;
    private PreparedStatement uDropTable;
    
    /**
     * RowData is like a struct in C: we use it to hold data, and we allow
     * direct access to its fields. In the context of this Database, RowData
     * represents the data we'd see in a row.
     * 
     * We make RowData a static class of Database because we don't really want
     * to encourage users to think of RowData as being anything other than an
     * abstract representation of a row of the database. RowData and the
     * Database are tightly coupled: if one changes, the other should too.
     */

    public static class RowData {
        /**
         * The ID of this row of the database
         */
        String msub;
        String memail;
        String mname;
        String musername;
        String mpictureURL;
        String mlocale;
        String mfamilyName;
        String mgivenName;
        String msessionKey;
        /**
         * The subject stored in this row
         */
        String mSubject;
        /**
         * The message stored in this row
         */
        String mMessage;

        /**
         * Construct a RowData object by providing values for its fields
         */
        public RowData(String sub, String email, String name, String username, String pictureURL, String locale,
                String familyName, String givenName, String sessionKey) {
            msub = sub;
            memail = email;
            mname = name;
            musername = username;
            mpictureURL = pictureURL;
            mlocale = locale;
            mfamilyName = familyName;
            mgivenName = givenName;
            msessionKey = sessionKey;
        }
    }

    // row data like
    public static class RowDatal {
        int lidea;
        String lusername;

        public RowDatal(int idea, String username) {
            lidea = idea;
            lusername = username;
        }
    }

    // row data dislike
    public static class RowDatad {
        int didea;
        String dusername;

        public RowDatad(int idea, String username) {
            didea = idea;
            dusername = username;
        }
    }

    // row data idea
    public static class RowDatai {
        int lId;
        String lusername;
        String ldescription;
        String lLink;

        public RowDatai(int id, String username, String description, String link) {
            lId = id;
            lusername = username;
            ldescription = description;
            lLink = link;
        }
    }

    // row data comments
    public static class RowDatac {
        int cid;
        int cidea;
        String cusername;
        String cdescription;
        String cLink;

        public RowDatac(int id, int idea, String username, String description, String link) {
            cid = id;
            cidea = idea;
            cusername = username;
            cdescription = description;
            cLink = link;
        }
    }

    // row data messages
    public static class RowDatar {
        int rchatid;
        String rsender;
        String rmessage;
        String rtimestamp;
        String rlink;

        public RowDatar(int chatid, String sender, String message, String timestamp, String link) {
            rchatid = chatid;
            rsender = sender;
            rmessage = message;
            rtimestamp = timestamp;
            rlink = link;
        }
    }

    // row data DM Users
    public static class RowDatau {
        int uchatid;
        String uusername;
        String uchatName;

        public RowDatau(int chatid, String username, String chatName) {
            uchatid = chatid;
            uusername = username;
            uchatName = chatName;
        }
    }

    /**
     * The Database constructor is private: we only create Database objects
     * through the getDatabase() method.
     */
    /*
     * private Database() {
     * }
     */

    /**
     * Get a fully-configured connection to the database
     * 
     * @param ip   The IP address of the database server
     * @param port The port on the database server to which connection requests
     *             should be sent
     * @param user The user ID to use when connecting
     * @param pass The password to use when connecting
     * 
     * @return A Database object, or null if we cannot connect properly
     */

    protected static Database getDatabase(String databaseUrl) {
        // If we have previously created an instante, return it
        if (mDatabase != null) {
            return mDatabase;
        }

        // Create an un-configured Database object
        Database mDatabase = new Database();

        try {
            // Extract from the given database URL
            URI dbUri = new URI(databaseUrl);
            String username = dbUri.getUserInfo().split(":")[0];
            String password = dbUri.getUserInfo().split(":")[1];
            String dbUrl = "jdbc:postgresql://" + dbUri.getHost() + ':' + dbUri.getPort() + dbUri.getPath();

            // Give the Database object a connection, fail if we cannot get one
            mDatabase.mConnection = DriverManager.getConnection(dbUrl,
                    username,
                    password);
            if (mDatabase.mConnection == null) {
                System.err.println("Error: DriverManager.getConnection() returned a null object");
                return null;
            }
        } catch (URISyntaxException e) {
            System.err.println("Error: Could not parse databaseUrl with java.net.URI");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("Error: DriverManager.getConnection() threw a SQLException");
            e.printStackTrace();
            return null;
        }

        try {
            // NB: we can easily get ourselves in trouble here by typing the
            // SQL incorrectly. We really should have things like "tblData"
            // as constants, and then build the strings for the statements
            // from those constants.

            // Note: no "IF NOT EXISTS" or "IF EXISTS" checks on table
            // creation/deletion, so multiple executions will cause an exception
            mDatabase.mCreateTable = mDatabase.mConnection.prepareStatement(
                    "CREATE TABLE buzzusers (sub VARCHAR(255) PRIMARY KEY, "
                            + "email VARCHAR(50) NOT NULL UNIQUE, name VARCHAR(100) NOT NULL, username VARCHAR(100) NOT NULL UNIQUE, pictureURL VARCHAR(200) NOT NULL, "
                            + "locale VARCHAR(50) NOT NULL, familyName VARCHAR(100) NOT NULL, givenName VARCHAR(100) NOT NULL, sessionKey VARCHAR(255) NOT NULL)");
            // + " CONSTRAINT UC_buzzusers UNIQUE (email, username))");
            mDatabase.mDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE buzzusers");

            // UNIQUE(username);
            // create/deletion like table

            // mDatabase.mCreateTable = mDatabase.mConnection.prepareStatement(
            // "CREATE TABLE buzzusers (sub VARCHAR(255) PRIMARY KEY, "
            // +
            // "username VARCHAR(16) NOT NULL, UNIQUE(username))");
            // mDatabase.mDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE
            // buzzusers");

            mDatabase.lCreateTable = mDatabase.mConnection.prepareStatement(
                    "CREATE TABLE likes (idea SERIAL NOT NULL, " +
                            "username VARCHAR(100) NOT NULL, PRIMARY KEY (idea, username), FOREIGN KEY (idea) REFERENCES ideas(id) ON DELETE CASCADE, "
                            +
                            "FOREIGN KEY (username) REFERENCES buzzusers(username) ON DELETE CASCADE)");
            mDatabase.lDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE likes");

            // creation/deletion idea table
            mDatabase.iCreateTable = mDatabase.mConnection.prepareStatement(
                    "CREATE TABLE ideas (id SERIAL PRIMARY KEY, " +
                            "username VARCHAR(100) NOT NULL, description VARCHAR(500) NOT NULL, link TEXT," +
                            "FOREIGN KEY (username) REFERENCES buzzusers(username) ON DELETE SET NULL)");
            mDatabase.iDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE ideas");

            // create/deletion dislike table
            mDatabase.dCreateTable = mDatabase.mConnection.prepareStatement(
                    "CREATE TABLE dislikes (idea SERIAL NOT NULL, " +
                            "username VARCHAR(100) NOT NULL, PRIMARY KEY (idea, username), FOREIGN KEY (idea) REFERENCES ideas(id) ON DELETE CASCADE, "
                            +
                            "FOREIGN KEY (username) REFERENCES buzzusers(username) ON DELETE CASCADE)");
            mDatabase.dDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE dislikes");

            // create/deletion comments table --> IS THERE A PRIMARY KEY? CAN'T ALL THINGS
            // BE REPEATED HERE?
            mDatabase.cCreateTable = mDatabase.mConnection.prepareStatement(
                    "CREATE TABLE comments (id SERIAL NOT NULL, idea SERIAL NOT NULL, " +
                            "username VARCHAR(100) NOT NULL, description VARCHAR(500), link TEXT, PRIMARY KEY (id), FOREIGN KEY (idea) REFERENCES ideas(id) ON DELETE CASCADE, "
                            +
                            "FOREIGN KEY (username) REFERENCES buzzusers(username) ON DELETE SET NULL)");
            mDatabase.cDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE comments");

            //NEW LINE -- DIRECT MESSAGING (table called messages)
            // create/delete messages table
            mDatabase.rCreateTable = mDatabase.mConnection.prepareStatement("CREATE TABLE messages (chatid SERIAL NOT NULL, sender VARCHAR(100) NOT NULL, message VARCHAR(500), timestamp VARCHAR(100) NOT NULL, link TEXT)");
            /*mDatabase.rCreateTable = mDatabase.mConnection.prepareStatement(
                "CREATE TABLE messages (chatid SERIAL NOT NULL, sender VARCHAR(100) NOT NULL, message VARCHAR(500) NOT NULL, " + 
                "FOREIGN KEY (chatid) REFERENCES dmusers(chatid) ON DELETE CASCADE)");*/
                            
            mDatabase.rDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE messages");

            // create/delete DM users table
            mDatabase.uCreateTable = mDatabase.mConnection.prepareStatement(
                    "CREATE TABLE dmusers (chatid SERIAL UNIQUE, username VARCHAR(100) NOT NULL, chatName VARCHAR (100), " +
                            "PRIMARY KEY (chatid, username), FOREIGN KEY (username) REFERENCES buzzusers(username) ON DELETE CASCADE)");
                            
            mDatabase.uDropTable = mDatabase.mConnection.prepareStatement("DROP TABLE dmusers");

            // Standard buzzusers operations
            mDatabase.mDeleteOne = mDatabase.mConnection.prepareStatement("DELETE FROM buzzusers WHERE sub = ?");
            mDatabase.mInsertOne = mDatabase.mConnection
                    .prepareStatement("INSERT INTO buzzusers VALUES(?, ?, ?, ?, ?, ?, ?, ?,?)");
            mDatabase.mSelectAll = mDatabase.mConnection.prepareStatement("SELECT * from buzzusers");
            mDatabase.mSelectOne = mDatabase.mConnection.prepareStatement("SELECT * from buzzusers WHERE username = ?");
            mDatabase.mUpdateOne = mDatabase.mConnection
                    .prepareStatement("UPDATE buzzusers SET email = ?, pictureURL = ?, locale = ? WHERE username = ?");

            // standard operation for likes table
            mDatabase.lDeleteOne = mDatabase.mConnection
                    .prepareStatement("DELETE FROM likes WHERE idea = ? and username = ?");
            mDatabase.lInsertOne = mDatabase.mConnection.prepareStatement("INSERT INTO likes VALUES(?, ?)");
            mDatabase.lSelectAll = mDatabase.mConnection.prepareStatement("SELECT * FROM likes");
            mDatabase.lSelectOne = mDatabase.mConnection
                    .prepareStatement("SELECT * FROM likes WHERE idea = ? and username = ?");
            // mDatabase.lUpdateOne = mDatabase.mConnection.prepareStatement("UPDATE likes
            // SET username = ? WHERE idea = ?"); //UPDATING A LIKE IS REALLY JUST REMOVING
            // OR DELETING IT

            // standard operation for dislikes table
            mDatabase.dDeleteOne = mDatabase.mConnection
                    .prepareStatement("DELETE FROM dislikes WHERE idea = ? and username = ?");
            mDatabase.dInsertOne = mDatabase.mConnection.prepareStatement("INSERT INTO dislikes VALUES(?, ?)");
            mDatabase.dSelectAll = mDatabase.mConnection.prepareStatement("SELECT * FROM dislikes");
            mDatabase.dSelectOne = mDatabase.mConnection
                    .prepareStatement("SELECT * FROM dislikes WHERE idea = ? and username = ?");
            // mDatabase.lUpdateOne = mDatabase.mConnection.prepareStatement("UPDATE likes
            // SET username = ? WHERE idea = ?"); //UPDATING A LIKE IS REALLY JUST REMOVING
            // OR DELETING IT
            // standard operation for idea table
            mDatabase.iDeleteOne = mDatabase.mConnection.prepareStatement("DELETE FROM ideas WHERE id = ?");
            mDatabase.iInsertOne = mDatabase.mConnection.prepareStatement("INSERT INTO ideas VALUES(?, ?, ?, ?)");
            mDatabase.iSelectAll = mDatabase.mConnection.prepareStatement("SELECT * FROM ideas");
            mDatabase.iSelectOne = mDatabase.mConnection.prepareStatement("SELECT * FROM ideas WHERE id = ?");
            mDatabase.iUpdateOne = mDatabase.mConnection
                    .prepareStatement("UPDATE ideas SET description = ? WHERE id = ?");

            // standard operation for comments table
            mDatabase.cDeleteOne = mDatabase.mConnection.prepareStatement("DELETE FROM comments WHERE id = ?");
            mDatabase.cInsertOne = mDatabase.mConnection.prepareStatement("INSERT INTO comments VALUES(?, ?, ?, ?, ?)");
            mDatabase.cSelectAll = mDatabase.mConnection.prepareStatement("SELECT * FROM comments");
            mDatabase.cSelectOne = mDatabase.mConnection.prepareStatement("SELECT * FROM comments WHERE id = ?");
            mDatabase.cUpdateOne = mDatabase.mConnection
                    .prepareStatement("UPDATE comments SET description = ? WHERE id = ?");

            //NEW SECTION -- DIRECT MESSAGING
            //standard operation for messages table
            mDatabase.rDeleteOne = mDatabase.mConnection.prepareStatement("DELETE FROM messages WHERE chatid = ? and sender = ? and timestamp = ?");
            mDatabase.rInsertOne = mDatabase.mConnection.prepareStatement("INSERT INTO messages VALUES(?, ?, ?, ?, ?)");
            mDatabase.rSelectAll = mDatabase.mConnection.prepareStatement("SELECT * FROM messages");
            mDatabase.rSelectOne = mDatabase.mConnection.prepareStatement("SELECT * FROM messages WHERE chatid = ? and sender = ? and timestamp = ?");

            //standard operation for dmusers table
            mDatabase.uDeleteOne = mDatabase.mConnection.prepareStatement("DELETE FROM dmusers WHERE chatid = ? and username = ?");
            mDatabase.uInsertOne = mDatabase.mConnection.prepareStatement("INSERT INTO dmusers VALUES(?, ?, ?)");
            mDatabase.uSelectAll = mDatabase.mConnection.prepareStatement("SELECT * FROM dmusers");
            mDatabase.uSelectOne = mDatabase.mConnection.prepareStatement("SELECT * FROM dmusers WHERE chatid = ? and username = ?");
            

        } catch (SQLException e) {
            System.err.println("Error creating prepared statement");
            e.printStackTrace();
            mDatabase.disconnect();
            return null;
        }
        return mDatabase;
    }

    /**
     * Close the current connection to the database, if one exists.
     * 
     * NB: The connection will always be null after this call, even if an
     * error occurred during the closing operation.
     * 
     * @return True if the connection was cleanly closed, false otherwise
     */
    boolean disconnect() {
        if (mConnection == null) {
            System.err.println("Unable to close connection: Connection was null");
            return false;
        }
        try {
            mConnection.close();
        } catch (SQLException e) {
            System.err.println("Error: Connection.close() threw a SQLException");
            e.printStackTrace();
            mConnection = null;
            return false;
        }
        mConnection = null;
        return true;
    }

    /**
     * Insert a row into the database
     * 
     * @param subject The subject for this new row
     * @param message The message body for this new row
     * 
     * @return The number of rows that were inserted
     */
    int insertRow(String sub, String email, String name, String username, String pictureURL, String locale,
            String familyName, String givenName, String sessionKey) {
        int count = 0;
        try {
            mInsertOne.setString(1, sub);
            mInsertOne.setString(2, email);
            mInsertOne.setString(3, name);
            mInsertOne.setString(4, username);
            mInsertOne.setString(5, pictureURL);
            mInsertOne.setString(6, locale);
            mInsertOne.setString(7, familyName);
            mInsertOne.setString(8, givenName);
            mInsertOne.setString(9, sessionKey);
            count += mInsertOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    // insert row for idea table
    int insertRowi(int id, String username, String description, String link) {
        int count = 0;
        try {
            iInsertOne.setInt(1, id);
            iInsertOne.setString(2, username);
            iInsertOne.setString(3, description);
            iInsertOne.setString(4, link);
            count += iInsertOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    // insert row for like table
    int insertRowl(int idea, String username) {
        int count = 0;
        try {
            lInsertOne.setInt(1, idea);
            lInsertOne.setString(2, username);
            count += lInsertOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    // insert row for dislike table
    int insertRowd(int idea, String username) {
        int count = 0;
        try {
            dInsertOne.setInt(1, idea);
            dInsertOne.setString(2, username);
            count += dInsertOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    // insert row for comments table
    int insertRowc(int id, int idea, String username, String description, String link) {
        int count = 0;
        try {
            cInsertOne.setInt(1, id);
            cInsertOne.setInt(2, idea);
            cInsertOne.setString(3, username);
            cInsertOne.setString(4, description);
            cInsertOne.setString(5, link);
            count += cInsertOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    // insert row for messages table
    int insertRowr(int chatid, String sender, String message, String timestamp, String link) {
        int count = 0;
        try {
            rInsertOne.setInt(1, chatid);
            rInsertOne.setString(2, sender);
            rInsertOne.setString(3, message);
            rInsertOne.setString(4, timestamp);
            rInsertOne.setString(5, link);
            count += rInsertOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    // insert row for dmusers table
    int insertRowu(int chatid, String username, String chatName) {
        int count = 0;
        try {
            uInsertOne.setInt(1, chatid);
            uInsertOne.setString(2, username);
            uInsertOne.setString(3, chatName);
            count += uInsertOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    /**
     * Query the database for a list of all subjects and their IDs
     * 
     * @return All rows, as an ArrayList
     */
    ArrayList<RowData> selectAll() {
        ArrayList<RowData> res = new ArrayList<RowData>();
        try {
            ResultSet rs = mSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new RowData(rs.getString("sub"), rs.getString("email"), rs.getString("name"),
                        rs.getString("username"), rs.getString("pictureURL"), rs.getString("locale"),
                        rs.getString("familyName"), rs.getString("givenName"), rs.getString("sessionKey")));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // selectAll for like
    ArrayList<RowDatal> selectAlll() {
        ArrayList<RowDatal> res = new ArrayList<RowDatal>();
        try {
            ResultSet rs = lSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new RowDatal(rs.getInt("idea"), rs.getString("username")));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // selectAll for dislike
    ArrayList<RowDatad> selectAlld() {
        ArrayList<RowDatad> res = new ArrayList<RowDatad>();
        try {
            ResultSet rs = dSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new RowDatad(rs.getInt("idea"), rs.getString("username")));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // selectAll for idea
    ArrayList<RowDatai> selectAlli() {
        ArrayList<RowDatai> res = new ArrayList<RowDatai>();
        try {
            ResultSet rs = iSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new RowDatai(rs.getInt("id"), rs.getString("username"), rs.getString("description"), rs.getString("link")));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // selectAll for comments
    ArrayList<RowDatac> selectAllc() {
        ArrayList<RowDatac> res = new ArrayList<RowDatac>();
        try {
            ResultSet rs = cSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new RowDatac(rs.getInt("id"), rs.getInt("idea"), rs.getString("username"),
                        rs.getString("description"), rs.getString("link")));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // selectAll for messages
    ArrayList<RowDatar> selectAllr() {
        ArrayList<RowDatar> res = new ArrayList<RowDatar>();
        try {
            ResultSet rs = rSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new RowDatar(rs.getInt("chatid"), rs.getString("sender"), rs.getString("message"), rs.getString("timestamp"), rs.getString("link")));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // selectAll for dmusers
    ArrayList<RowDatau> selectAllu() {
        ArrayList<RowDatau> res = new ArrayList<RowDatau>();
        try {
            ResultSet rs = uSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new RowDatau(rs.getInt("chatid"), rs.getString("username"), rs.getString("chatName")));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get all data for a specific row, by ID
     * 
     * @param id The id of the row being requested
     * 
     * @return The data for the requested row, or null if the ID was invalid
     */
    RowData selectOne(String username) {
        RowData res = null;
        try {
            mSelectOne.setString(1, username);
            ResultSet rs = mSelectOne.executeQuery();
            if (rs.next()) {
                res = new RowData(rs.getString("sub"), rs.getString("email"), rs.getString("name"),
                        rs.getString("username"), rs.getString("pictureURL"), rs.getString("locale"),
                        rs.getString("familyName"), rs.getString("givenName"), rs.getString("sessionKey"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    // selectone for ideas
    RowDatai selectOnei(int id) {
        RowDatai res = null;
        try {
            iSelectOne.setInt(1, id);
            ResultSet rs = iSelectOne.executeQuery();
            if (rs.next()) {
                res = new RowDatai(rs.getInt("id"), rs.getString("username"), rs.getString("description"), rs.getString("link"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    // select one row for likes table
    RowDatal selectOnel(int idea, String username) {
        RowDatal res = null;
        try {
            lSelectOne.setInt(1, idea);
            lSelectOne.setString(2, username);
            ResultSet rs = lSelectOne.executeQuery();
            if (rs.next()) {
                res = new RowDatal(rs.getInt("idea"), rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    // select one row for dislike table
    RowDatad selectOned(int idea, String username) {
        RowDatad res = null; // return variable
        try {
            dSelectOne.setInt(1, idea); // creating SQL statement
            dSelectOne.setString(2, username);
            ResultSet rs = dSelectOne.executeQuery(); // executing SQL statement
            if (rs.next()) {
                res = new RowDatad(rs.getInt("idea"), rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace(); // general error message
        }
        return res; // return statement
    }

    // selectone for comments
    RowDatac selectOnec(int id) {
        RowDatac res = null;
        try {
            cSelectOne.setInt(1, id);
            // cSelectOne.setInt(2, idea);
            // cSelectOne.setString(3,username);
            ResultSet rs = cSelectOne.executeQuery();
            if (rs.next()) {
                res = new RowDatac(rs.getInt("id"), rs.getInt("idea"), rs.getString("username"),
                        rs.getString("description"), rs.getString("link"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    // selectone for messages
    RowDatar selectOner(int chatid, String sender, String timestamp) {
        RowDatar res = null;
        try {
            rSelectOne.setInt(1, chatid);
            rSelectOne.setString(2, sender);
            rSelectOne.setString(3, timestamp);
            ResultSet rs = rSelectOne.executeQuery();
            if (rs.next()) {
                res = new RowDatar(rs.getInt("chatid"), rs.getString("sender"), rs.getString("message"), rs.getString("timestamp"), rs.getString("link"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    // selectone for dmusers
    RowDatau selectOneu(int chatid, String username) {
        RowDatau res = null;
        try {
            uSelectOne.setInt(1, chatid);
            uSelectOne.setString(2, username);
            ResultSet rs = uSelectOne.executeQuery();
            if (rs.next()) {
                res = new RowDatau(rs.getInt("chatid"), rs.getString("username"), rs.getString("chatName"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    /**
     * Delete a row by ID
     * 
     * @param id The id of the row to delete
     * 
     * @return The number of rows that were deleted. -1 indicates an error.
     */
    int deleteRow(String sub) {
        int res = -1;
        try {
            mDeleteOne.setString(1, sub);
            res = mDeleteOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    //
    int deleteRowi(int id) {
        int res = -1;
        try {
            iDeleteOne.setInt(1, id);
            res = iDeleteOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    int deleteRowl(int idea, String username) {
        int res = -1;
        try {
            lDeleteOne.setInt(1, idea);
            lDeleteOne.setString(2, username);
            // mDeleteOne.setString(1, idea);
            res = lDeleteOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    int deleteRowd(int idea, String username) {
        int res = -1;
        try {
            dDeleteOne.setInt(1, idea);
            dDeleteOne.setString(2, username);
            res = dDeleteOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    int deleteRowc(int id) {
        int res = -1;
        try {
            cDeleteOne.setInt(1, id);
            res = cDeleteOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    //delete a row in messages table
    int deleteRowr(int chatid, String sender, String timestamp) {
        int res = -1;
        try {
            rDeleteOne.setInt(1, chatid);
            rDeleteOne.setString(2, sender);
            rDeleteOne.setString(3, timestamp);
            res = rDeleteOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    //delete a row in dmusers table
    int deleteRowu(int chatid, String username) {
        int res = -1;
        try {
            uDeleteOne.setInt(1, chatid);
            uDeleteOne.setString(2, username);
            res = uDeleteOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    /**
     * Update the message for a row in the database
     * 
     * @param id      The id of the row to update
     * @param message The new message contents
     * 
     * @return The number of rows that were updated. -1 indicates an error.
     */
    int updateOne(String email, String pictureURL, String locale, String username) {
        int res = -1;
        try {
            mUpdateOne.setString(1, email);
            mUpdateOne.setString(2, pictureURL);
            mUpdateOne.setString(3, locale);
            mUpdateOne.setString(4, username);
            res = mUpdateOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    // update an idea
    int updateOnei(int id, String description) {
        int res = -1;
        try {
            iUpdateOne.setString(1, description);
            iUpdateOne.setInt(2, id);
            res = iUpdateOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    //update a comment
    int updateOnec(int id, String description) {
        int res = -1;
        try {
            cUpdateOne.setString(1, description);
            cUpdateOne.setInt(2, id);
            res = cUpdateOne.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    /**
     * Create tblData. If it already exists, this will print an error
     */
    void createTable() {
        try {
            mCreateTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //
    void createTablei() {
        try {
            iCreateTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //
    void createTablel() {
        try {
            lCreateTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // create dislike table
    void createTabled() {
        try {
            dCreateTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // create comments table
    void createTablec() {
        try {
            cCreateTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // create messages table
    void createTabler() {
        try {
            rCreateTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // create dmusers table
    void createTableu() {
        try {
            uCreateTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Remove tblData from the database. If it does not exist, this will print
     * an error.
     */
    void dropTable() {
        try {
            mDropTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void dropTablei() {
        try {
            iDropTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void dropTablel() {
        try {
            lDropTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void dropTabled() {
        try {
            dDropTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void dropTablec() {
        try {
            cDropTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void dropTabler() {
        try {
            rDropTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void dropTableu() {
        try {
            uDropTable.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
