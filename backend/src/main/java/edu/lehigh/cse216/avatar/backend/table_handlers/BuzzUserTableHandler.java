package xxxx.xxxx.xxxx.backend.table_handlers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import xxxx.xxxx.xxxx.backend.utils.DatabaseStringUtils;
import xxxx.xxxx.xxxx.backend.models.BuzzUser;

/**
 * Wrapper around the buzzusers table
 * 
 * TODO: This class shares a lot of code with IdeasTableHandler,
 * so it is possible to reduce code
 */
public class BuzzUserTableHandler {

    /**
     * A prepared statement for getting all BuzzUsers in the database
     */
    private static PreparedStatement mSelectAll;

    /**
     * A prepared statement for getting one BuzzUser from the database
     */
    private static PreparedStatement mSelectOne;

    /**
     * A prepared statement for deleting a BuzzUser from the database
     */
    private static PreparedStatement mDeleteOne;

    /**
     * A prepared statement for inserting into the database
     */
    private static PreparedStatement mInsertOne;

    /**
     * A prepared statement for updating a single row in the database
     */
    private static PreparedStatement mUpdateOne;

    private static PreparedStatement mPullSessionKey;

    /**
     * Sets up required PreparedStatements for dealing with the buzzusers table
     * 
     * @param conn connection established with Database
     * 
     * @throws SQLException Something went wrong with querying
     */
    public BuzzUserTableHandler(Connection conn) throws SQLException {
        // Standard CRUD operations
        mSelectAll = conn.prepareStatement(DatabaseStringUtils.BUZZUSERS_SELECT_ALL);
        mSelectOne = conn.prepareStatement(DatabaseStringUtils.BUZZUSERS_SELECT_ONE);
        mDeleteOne = conn.prepareStatement(DatabaseStringUtils.BUZZUSERS_DELETE_ONE);
        mInsertOne = conn.prepareStatement(DatabaseStringUtils.BUZZUSERS_INSERT_ONE);
        mUpdateOne = conn.prepareStatement(DatabaseStringUtils.BUZZUSERS_UPDATE_ONE);
        mPullSessionKey = conn.prepareStatement(DatabaseStringUtils.BUZZUSERS_PULLSESSIONKEY);
    }

    /**
     * Retrieve list of BuzzUsers from buzzusers table
     * 
     * @return All rows from buzzusers table
     */
    public List<BuzzUser> getAllBuzzUsers() {
        List<BuzzUser> res = new ArrayList<BuzzUser>();
        try {
            ResultSet rs = mSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new BuzzUser(
                        rs.getString(DatabaseStringUtils.BUZZUSERS_EMAIL),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_NAME),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_USERNAME),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_PICTUREURL),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_LOCALE),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_FAMILYNAME),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_GIVENNAME)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieve a specific BuzzUser from table
     * 
     * @return BuzzUser requested
     */
    public BuzzUser getBuzzUser(String username) {
        try {
            mSelectOne.setString(1, username);
            ResultSet rs = mSelectOne.executeQuery();
            if (rs.next()) {
                return new BuzzUser(
                        rs.getString(DatabaseStringUtils.BUZZUSERS_USERNAME),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_EMAIL),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_NAME),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_PICTUREURL),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_LOCALE),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_FAMILYNAME),
                        rs.getString(DatabaseStringUtils.BUZZUSERS_GIVENNAME));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Delete a specific BuzzUser from table
     * 
     * @return True if successful
     */
    public boolean deleteBuzzUser(String sub) {
        try {
            int count = 0;
            mDeleteOne.setString(1, sub);
            count += mDeleteOne.executeUpdate();
            if (count == 1) {
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Insert an BuzzUser to table
     * 
     * @return True if successful
     */
    public boolean insertBuzzUser(String sub, String email, String name, String username, String pictureUrl,
            String locale, String familyName, String givenName, String sessionkey) {
        try {
            int count = 0;
            mInsertOne.setString(1, sub);
            mInsertOne.setString(2, email);
            mInsertOne.setString(3, name);
            mInsertOne.setString(4, username);
            mInsertOne.setString(5, pictureUrl);
            mInsertOne.setString(6, locale);
            mInsertOne.setString(7, familyName);
            mInsertOne.setString(8, givenName);
            mInsertOne.setString(9, sessionkey);
            count += mInsertOne.executeUpdate();
            if (count == 1) {
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Update a specific BuzzUser from table
     * 
     * @return True if successful
     */
    public boolean updateBuzzUser(String email, String name, String username, String pictureUrl,
            String locale, String familyName, String givenName) {
        try {
            int count = 0;
            mUpdateOne.setString(1, email);
            mUpdateOne.setString(2, name);
            mUpdateOne.setString(3, pictureUrl);
            mUpdateOne.setString(4, locale);
            mUpdateOne.setString(5, familyName);
            mUpdateOne.setString(6, givenName);
            mUpdateOne.setString(7, username);

            count += mUpdateOne.executeUpdate();
            if (count == 1) {
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String pullUsernameFromSessionkey(String sessionkey) {
        try {
            mPullSessionKey.setString(1, sessionkey);
            ResultSet rs = mPullSessionKey.executeQuery();
            if (rs.next()) {
                return rs.getString(DatabaseStringUtils.BUZZUSERS_USERNAME);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
