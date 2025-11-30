package xxxx.xxxx.xxxx.backend.table_handlers;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

import xxxx.xxxx.xxxx.backend.models.DirectMessage;
import xxxx.xxxx.xxxx.backend.models.SimplifiedDirectMessage;
import xxxx.xxxx.xxxx.backend.utils.DatabaseStringUtils;

public class DirectMessageHandler {
     /**
     * A prepared statement for getting all DirectMessage in the database
     */
    private static PreparedStatement mSelectAllBySender;

    private static PreparedStatement mSelectAllByChatID;


    /**
     * A prepared statement for getting one DirectMessage from the database
     */
    private static PreparedStatement mSelectOne;

    /**
     * A prepared statement for getting DirectMessage of idea from the database
     */
    private static PreparedStatement mSelectChatID;

    /**
     * A prepared statement for deleting an DirectMessage from the database
     */
    private static PreparedStatement mDeleteOne;

    /**
     * A prepared statement for inserting into the database
     */
    private static PreparedStatement mInsertOne;
    private static PreparedStatement mInsertOneZero;


    /**
     * A prepared statement for inserting into the database with link
     */
    private static PreparedStatement mInsertLink;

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
    public DirectMessageHandler(Connection conn) throws SQLException {
        // Standard CRUD operations
        mSelectAllBySender = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_SELECT_ALLBYSENDER);
        mSelectAllByChatID = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_SELECT_ALLBYCHATID);
        mSelectOne = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_SELECT_ONE);
        mSelectChatID = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_SELECT_CHATID);
        mDeleteOne = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_DELETE_ONE);
        // We need to set the RETURN_GENERATED_KEYS flag so we are able
        // to get the new ID of the Comment
        mInsertOne = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_INSERT_ONE, Statement.RETURN_GENERATED_KEYS);
        mInsertOneZero = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_INSERT_ONEZERO, Statement.RETURN_GENERATED_KEYS);
        mInsertLink = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_INSERT_LINK, Statement.RETURN_GENERATED_KEYS);
        mUpdateOne = conn.prepareStatement(DatabaseStringUtils.DIRECTMESSAGE_UPDATE_ONE);
    }

    /**
     * Retrieve list of Ideas from ideas table
     * 
     * @return All rows from ideas table
     */
    public List<DirectMessage> getAllDirectMessageBySender(String sender) {
        // TODO: Will probably need to implement pagination and/or limits
        // to prevent having to retrieve enormous amounts of Ideas
        List<DirectMessage> res = new ArrayList<DirectMessage>();
        try {
            mSelectAllBySender.setString(1, sender);
            ResultSet rs = mSelectAllBySender.executeQuery();
            while (rs.next()) {
                res.add(new DirectMessage(
                        rs.getInt(DatabaseStringUtils.DIRECTMESSAGE_CHATID),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_SENDER),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_MESSAGE),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_TIMESTAMP),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_LINK)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

     /**
     * Retrieve list of Ideas from ideas table
     * 
     * @return All rows from ideas table
     */
    public List<DirectMessage> getAllDirectMessageByChatID(int chatID) {
        // TODO: Will probably need to implement pagination and/or limits
        // to prevent having to retrieve enormous amounts of Ideas
        List<DirectMessage> res = new ArrayList<DirectMessage>();
        try {
            mSelectAllByChatID.setInt(1, chatID);
            ResultSet rs = mSelectAllByChatID.executeQuery();
            while (rs.next()) {
                res.add(new DirectMessage(
                        rs.getInt(DatabaseStringUtils.DIRECTMESSAGE_CHATID),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_SENDER),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_MESSAGE),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_TIMESTAMP),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_LINK)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieve a specific DirectMessage from table
     * 
     * @return DirectMessage requested
     */
    public DirectMessage getDirectMessage(String sender) {
        try {
            mSelectOne.setString(1, sender);
            ResultSet rs = mSelectOne.executeQuery();
            if (rs.next()) {
                return new DirectMessage(
                        rs.getInt(DatabaseStringUtils.DIRECTMESSAGE_CHATID),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_SENDER),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_MESSAGE),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_TIMESTAMP),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_LINK));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Retrieve all DirectMessage for idea from table
     * 
     * @return DirectMessage requested
     */
    public List<SimplifiedDirectMessage> getDirectMessageOfchatID(int chatID) {
        List<SimplifiedDirectMessage> res = new ArrayList<SimplifiedDirectMessage>();
        try {
            mSelectChatID.setInt(1, chatID);
            ResultSet rs = mSelectChatID.executeQuery();
            while (rs.next()) {
                res.add(new SimplifiedDirectMessage(
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_SENDER),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_MESSAGE),
                        rs.getString(DatabaseStringUtils.DIRECTMESSAGE_LINK)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Delete a specific Idea from table
     * 
     * @return True if successful
     */
    public boolean deleteDirectMessage(int chatID) {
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
     * Insert an DirectMessage to table
     * 
     * @return The id of the new DirectMessage, -1
     */
    public int insertDirectMessage(int chatID, String sender, String message, Date timestamp, String link) {
        if(link == null){
            try {
                mInsertOne.setInt(1, chatID);
                mInsertOne.setString(2, sender);
                mInsertOne.setString(3, message);
                mInsertOne.setString(4, timestamp.toString());
                mInsertOne.executeUpdate();
                ResultSet rs = mInsertOne.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }}
        else{
            try {
                mInsertLink.setInt(1, chatID);
                mInsertLink.setString(2, sender);
                mInsertLink.setString(3, message);
                mInsertLink.setString(4, timestamp.toString());
                mInsertLink.setString(5, link);
                mInsertLink.executeUpdate();

                ResultSet rs = mInsertLink.getGeneratedKeys();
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
     * Insert an DirectMessage to table with a link
     * 
     * @return The id of the new DirectMessage, -1
     
    public int insertDirectMessageLink(int chatID, String sender, String message, String link) {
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
     * Update a specific DirectMessage from table
     * 
     * @return True if successful
     */
    public boolean updateDirectMessage(int chatID, String sender, String message, String original) {
        try {
            int count = 0;
            mUpdateOne.setString(1, message);
            mUpdateOne.setInt(2, chatID);
            mUpdateOne.setString(3, sender);
            mUpdateOne.setString(4, original);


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
