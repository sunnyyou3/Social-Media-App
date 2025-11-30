package xxxx.xxxx.xxxx.backend.table_handlers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import xxxx.xxxx.xxxx.backend.models.Comments;
import xxxx.xxxx.xxxx.backend.utils.DatabaseStringUtils;

/**
 * Wrapper around the ideas table
 */
public class CommentsTableHandler {

    /**
     * A prepared statement for getting all comments in the database
     */
    private static PreparedStatement mSelectAll;

    /**
     * A prepared statement for getting one comments from the database
     */
    private static PreparedStatement mSelectOne;

    /**
     * A prepared statement for getting comments of idea from the database
     */
    private static PreparedStatement mSelectIdea;

    /**
     * A prepared statement for deleting an comments from the database
     */
    private static PreparedStatement mDeleteOne;

    /**
     * A prepared statement for inserting into the database
     */
    private static PreparedStatement mInsertOne;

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
    public CommentsTableHandler(Connection conn) throws SQLException {
        // Standard CRUD operations
        mSelectAll = conn.prepareStatement(DatabaseStringUtils.COMMENTS_SELECT_ALL);
        mSelectOne = conn.prepareStatement(DatabaseStringUtils.COMMENTS_SELECT_ONE);
        mSelectIdea = conn.prepareStatement(DatabaseStringUtils.COMMENTS_SELECT_IDEA);
        mDeleteOne = conn.prepareStatement(DatabaseStringUtils.COMMENTS_DELETE_ONE);
        // We need to set the RETURN_GENERATED_KEYS flag so we are able
        // to get the new ID of the Comment
        mInsertOne = conn.prepareStatement(DatabaseStringUtils.COMMENTS_INSERT_ONE, Statement.RETURN_GENERATED_KEYS);
        mInsertLink = conn.prepareStatement(DatabaseStringUtils.COMMENTS_INSERT_LINK, Statement.RETURN_GENERATED_KEYS);
        mUpdateOne = conn.prepareStatement(DatabaseStringUtils.COMMENTS_UPDATE_ONE);
    }

    /**
     * Retrieve list of Ideas from ideas table
     * 
     * @return All rows from ideas table
     */
    public List<Comments> getAllComments() {
        // TODO: Will probably need to implement pagination and/or limits
        // to prevent having to retrieve enormous amounts of Ideas
        List<Comments> res = new ArrayList<Comments>();
        try {
            ResultSet rs = mSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new Comments(
                        rs.getInt(DatabaseStringUtils.COMMENTS_ID),
                        rs.getInt(DatabaseStringUtils.COMMENTS_IDEA),
                        rs.getString(DatabaseStringUtils.COMMENTS_USERNAME),
                        rs.getString(DatabaseStringUtils.COMMENTS_DESCRIPTION),
                        rs.getString(DatabaseStringUtils.COMMENTS_LINK)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieve a specific comments from table
     * 
     * @return Comments requested
     */
    public Comments getComments(int id) {
        try {
            mSelectOne.setInt(1, id);
            ResultSet rs = mSelectOne.executeQuery();
            if (rs.next()) {
                return new Comments(
                        rs.getInt(DatabaseStringUtils.COMMENTS_ID),
                        rs.getInt(DatabaseStringUtils.COMMENTS_IDEA),
                        rs.getString(DatabaseStringUtils.COMMENTS_USERNAME),
                        rs.getString(DatabaseStringUtils.COMMENTS_DESCRIPTION),
                        rs.getString(DatabaseStringUtils.COMMENTS_LINK));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Retrieve all comments for idea from table
     * 
     * @return Comments requested
     */
    public List<Comments> getCommentOfIdea(int idea) {
        List<Comments> res = new ArrayList<Comments>();
        try {
            mSelectIdea.setInt(1, idea);
            ResultSet rs = mSelectIdea.executeQuery();
            while (rs.next()) {
                res.add(new Comments(
                        rs.getInt(DatabaseStringUtils.COMMENTS_ID),
                        rs.getInt(DatabaseStringUtils.COMMENTS_IDEA),
                        rs.getString(DatabaseStringUtils.COMMENTS_USERNAME),
                        rs.getString(DatabaseStringUtils.COMMENTS_DESCRIPTION),
                        rs.getString(DatabaseStringUtils.COMMENTS_LINK)));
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
    public boolean deleteComments(int id) {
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
     * Insert an comments to table
     * 
     * @return The id of the new comments, -1
     */
    public int insertComments(int ideaId, String username, String description) {
        try {
            mInsertOne.setInt(1, ideaId);
            mInsertOne.setString(2, username);
            mInsertOne.setString(3, description);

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
     * Insert an comments to table with a link
     * 
     * @return The id of the new comments, -1
     */
    public int insertCommentsLink(int ideaId, String username, String description, String link) {
        try {
            mInsertLink.setInt(1, ideaId);
            mInsertLink.setString(2, username);
            mInsertLink.setString(3, description);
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

    /**
     * Update a specific comments from table
     * 
     * @return True if successful
     */
    public boolean updateComments(int id, String description) {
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
