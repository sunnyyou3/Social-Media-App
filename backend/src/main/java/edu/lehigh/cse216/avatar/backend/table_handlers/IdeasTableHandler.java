package xxxx.xxxx.xxxx.backend.table_handlers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import xxxx.xxxx.xxxx.backend.models.Idea;
import xxxx.xxxx.xxxx.backend.utils.DatabaseStringUtils;

/**
 * Wrapper around the ideas table
 */
public class IdeasTableHandler {

    /**
     * A prepared statement for getting all Ideas in the database
     */
    private static PreparedStatement mSelectAll;

    /**
     * A prepared statement for getting one Idea from the database
     */
    private static PreparedStatement mSelectOne;

    /**
     * A prepared statement for deleting an Idea from the database
     */
    private static PreparedStatement mDeleteOne;

    /**
     * A prepared statement for inserting into the database
     */
    private static PreparedStatement mInsertOne;

    /**
     * A prepared statement for inserting into the database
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
    public IdeasTableHandler(Connection conn) throws SQLException {
        // Standard CRUD operations
        mSelectAll = conn.prepareStatement(DatabaseStringUtils.IDEAS_SELECT_ALL);
        mSelectOne = conn.prepareStatement(DatabaseStringUtils.IDEAS_SELECT_ONE);
        mDeleteOne = conn.prepareStatement(DatabaseStringUtils.IDEAS_DELETE_ONE);
        // We need to set the RETURN_GENERATED_KEYS flag so we are able
        // to get the new ID of the Idea
        mInsertOne = conn.prepareStatement(DatabaseStringUtils.IDEAS_INSERT_ONE, Statement.RETURN_GENERATED_KEYS);
        mInsertLink = conn.prepareStatement(DatabaseStringUtils.IDEAS_INSERT_LINK, Statement.RETURN_GENERATED_KEYS);
        mUpdateOne = conn.prepareStatement(DatabaseStringUtils.IDEAS_UPDATE_ONE);
    }

    /**
     * Retrieve list of Ideas from ideas table
     * 
     * @return All rows from ideas table
     */
    public List<Idea> getAllIdeas() {
        // TODO: Will probably need to implement pagination and/or limits
        // to prevent having to retrieve enormous amounts of Ideas
        List<Idea> res = new ArrayList<Idea>();
        try {
            ResultSet rs = mSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new Idea(
                        rs.getInt(DatabaseStringUtils.IDEAS_ID),
                        rs.getString(DatabaseStringUtils.IDEAS_USERNAME),
                        rs.getString(DatabaseStringUtils.IDEAS_DESCRIPTION),
                        rs.getString(DatabaseStringUtils.IDEAS_LINK)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieve a specific Idea from table
     * 
     * @return Idea requested
     */
    public Idea getIdea(int id) {
        try {
            mSelectOne.setInt(1, id);
            ResultSet rs = mSelectOne.executeQuery();
            if (rs.next()) {
                return new Idea(
                        rs.getInt(DatabaseStringUtils.IDEAS_ID),
                        rs.getString(DatabaseStringUtils.IDEAS_USERNAME),
                        rs.getString(DatabaseStringUtils.IDEAS_DESCRIPTION),
                        rs.getString(DatabaseStringUtils.IDEAS_LINK));
            }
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
    public boolean deleteIdea(int id) {
        try {
            int count = 0;
            mDeleteOne.setInt(1, id);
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
     * Insert an Idea to table without a link
     * 
     * @return The id of the new idea, -1
     */
    public int insertIdea(String username, String description) {
        try {
            mInsertOne.setString(1, username);
            mInsertOne.setString(2, description);

            mInsertOne.executeUpdate();

            ResultSet rs = mInsertOne.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    /**
     * Insert an Idea to table with a link
     * 
     * @return The id of the new idea, -1
     */
    public int insertIdeaLink(String username, String description, String link) {
        try {
            mInsertLink.setString(1, username);
            mInsertLink.setString(2, description);
            mInsertLink.setString(3, link);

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

    /**
     * Update a specific Idea from table
     * 
     * @return True if successful
     */
    public boolean updateIdea(int id, String description) {
        try {
            int count = 0;
            mUpdateOne.setString(1, description);
            mUpdateOne.setInt(2, id);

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
