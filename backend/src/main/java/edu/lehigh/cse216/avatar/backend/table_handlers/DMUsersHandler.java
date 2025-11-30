package xxxx.xxxx.xxxx.backend.table_handlers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import xxxx.xxxx.xxxx.backend.models.DMUsers;
import xxxx.xxxx.xxxx.backend.utils.DatabaseStringUtils;

public class DMUsersHandler {
      /**
     * A prepared statement for getting all DMUsers in the database
     */
    private static PreparedStatement mSelectAll;

    /**
     * A prepared statement for getting DMUsers of idea from the database
     */
    private static PreparedStatement mSelectChatID;

    /**
     * A prepared statement for deleting an DMUsers from the database
     */
    private static PreparedStatement mDeleteOne;

    /**
     * A prepared statement for inserting into the database
     */
    private static PreparedStatement mInsertOne;
    private static PreparedStatement mInsertOneZero;

    /**
     * A prepared statement for updating a single row in the database
     */
    private static PreparedStatement mUpdateOne;

    /**
     * Sets up the prepared statements needed for the Ideas table
     * 
     * @param conn Connection to db
     * @throws SQLException
     */
    public DMUsersHandler(Connection conn) throws SQLException {
        // Standard CRUD operations
        mSelectAll = conn.prepareStatement(DatabaseStringUtils.DMUSER_SELECT_ALL);
        mSelectChatID = conn.prepareStatement(DatabaseStringUtils.DMUSER_SELECT_CHATID);
        mDeleteOne = conn.prepareStatement(DatabaseStringUtils.DMUSER_DELETE_ONE);
        // We need to set the RETURN_GENERATED_KEYS flag so we are able
        // to get the new ID of the Comment
        mInsertOne = conn.prepareStatement(DatabaseStringUtils.DMUSER_INSERT_ONE, Statement.RETURN_GENERATED_KEYS);
        mInsertOneZero = conn.prepareStatement(DatabaseStringUtils.DMUSER_INSERT_ONEZERO, Statement.RETURN_GENERATED_KEYS);
        mUpdateOne = conn.prepareStatement(DatabaseStringUtils.DMUSER_UPDATE_ONE);
    }

     /**
     * Retrieve list of chats from chatIDs table
     * 
     * @return All rows from chatIDs table
     */
    public List<DMUsers> getAllDMUsers() {
        // TODO: Will probably need to implement pagination and/or limits
        // to prevent having to retrieve enormous amounts of Ideas
        List<DMUsers> res = new ArrayList<DMUsers>();
        try {
            ResultSet rs = mSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new DMUsers(
                        rs.getInt(DatabaseStringUtils.DMUSER_CHATID),
                        rs.getString(DatabaseStringUtils.DMUSER_USERNAME),
                        rs.getString(DatabaseStringUtils.DMUSER_CHATNAME)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieve a specific chat from table
     * 
     * @return chat requested
     */
    public List<DMUsers> getDMUsers(int chatID, String username) {
        List<DMUsers> res = new ArrayList<DMUsers>();
        try {
            mSelectChatID.setInt(1, chatID);
            mSelectChatID.setString(2, username);
            ResultSet rs = mSelectChatID.executeQuery();
            if (rs.next()) {
                res.add(0, new DMUsers(
                    rs.getInt(DatabaseStringUtils.DMUSER_CHATID),
                    rs.getString(DatabaseStringUtils.DMUSER_USERNAME),
                    rs.getString(DatabaseStringUtils.DMUSER_CHATNAME)));
            }
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Delete a specific chat from table
     * 
     * @return True if successful
     */
    public boolean deleteDMUsers(int chatID) {
        try {
            int count = 0;
            mDeleteOne.setInt(1, chatID);
            count += mDeleteOne.executeUpdate();
            if (count != 0) {
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Insert a new chat into table
     * 
     * @return The id of the new chat for a new chat, -1
     */
    public int insertDMUsers(int chatID, String username, String chatname) {
        if(chatID == 0){
            try {
            mInsertOneZero.setString(1, username);
            mInsertOneZero.setString(2, chatname);
            mInsertOneZero.executeUpdate();
            ResultSet rs = mInsertOneZero.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }}
        else{
            try {
                mInsertOne.setInt(1, chatID);
                mInsertOne.setString(2, username);
                mInsertOne.setString(3, chatname);
                mInsertOne.executeUpdate();
                ResultSet rs = mInsertOne.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            } catch (SQLException e) {
                e.printStackTrace();
        }}
        return -1;
    }


    /*
    /**
     * Insert an DMUsers to table with a link
     * 
     * @return The id of the new DMUsers, -1
     
    public int insertDMUsersLink(int chatID, String sender, String message, String link) {
        try {
            mInsertLink.setInt(1, chatID);
            mInsertLink.setString(2, sender);
            mInsertLink.setString(3, message);
            mInsertLink.setString(4, link);

            mInsertLink.executeUpdate();

            ResultSet rs = mInsertLink.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }
*/
    /**
     * Update a specific DMUsers from table
     * 
     * @return True if successful
     */
    public boolean updateDMUsers(int chatID, String username, String original) {
        try {
            int count = 0;
            mUpdateOne.setString(1, username);
            mUpdateOne.setInt(2, chatID);
            mUpdateOne.setString(3, original);

            count += mUpdateOne.executeUpdate();
            if (count == 1) {
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
