package xxxx.xxxx.xxxx.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.net.URI;

import java.net.URISyntaxException;

import xxxx.xxxx.xxxx.backend.table_handlers.BuzzUserTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.IdeasTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.LikesTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.DislikesTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.CommentsTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.DMUsersHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.DirectMessageHandler;

public class Database {
    /**
     * The connection to the database. When there is no connection, it should
     * be null. Otherwise, there is a valid open connection
     */
    public Connection mConnection;

    /**
     * Save handler for ideas table
     */
    public IdeasTableHandler mIdeasTableHandler;

    /**
     * Save handler for buzzusers table
     */
    public BuzzUserTableHandler mBuzzUserTableHandler;

    /**
     * Save handler for likes table
     */
    public LikesTableHandler mLikesTableHandler;

    public DislikesTableHandler mDislikesTableHandler;

    public CommentsTableHandler mCommentsTableHandler;

    public DirectMessageHandler mDirectMessageHandler;

    public DMUsersHandler mDMUsersHandler;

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
        mDatabase = new Database();

        try {
            // Extract from the given database URL
            Class.forName("org.postgresql.Driver");
            URI dbUri = new URI(databaseUrl);
            String username = dbUri.getUserInfo().split(":")[0];
            String password = dbUri.getUserInfo().split(":")[1];
            String dbUrl = "jdbc:postgresql://" + dbUri.getHost() + ':' + dbUri.getPort() + dbUri.getPath()
                    + "?sslmode=require";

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
        } catch (ClassNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        // Attempt to set up handlers for tables of interest
        try {
            mDatabase.mIdeasTableHandler = new IdeasTableHandler(mDatabase.mConnection);
            mDatabase.mBuzzUserTableHandler = new BuzzUserTableHandler(mDatabase.mConnection);
            mDatabase.mLikesTableHandler = new LikesTableHandler(mDatabase.mConnection);
            mDatabase.mDislikesTableHandler = new DislikesTableHandler(mDatabase.mConnection);
            mDatabase.mCommentsTableHandler = new CommentsTableHandler(mDatabase.mConnection);
            mDatabase.mDirectMessageHandler = new DirectMessageHandler(mDatabase.mConnection);
            mDatabase.mDMUsersHandler = new DMUsersHandler(mDatabase.mConnection);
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
    protected boolean disconnect() {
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
}
