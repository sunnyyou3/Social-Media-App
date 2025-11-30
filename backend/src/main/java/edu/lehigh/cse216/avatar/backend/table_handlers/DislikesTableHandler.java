package xxxx.xxxx.xxxx.backend.table_handlers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import xxxx.xxxx.xxxx.backend.models.Dislikes;
import xxxx.xxxx.xxxx.backend.utils.DatabaseStringUtils;

/**
 * Wrapper around the likes table
 * 
 * TODO: This class shares a lot of code with IdeasTableHandler,
 * so it is possible to reduce code
 */
public class DislikesTableHandler {

    /**
     * A prepared statement for getting all Dislikes in the database
     */
    private static PreparedStatement mSelectAll;

    /**
     * A prepared statement for getting all Dislikes of an Idea
     */
    private static PreparedStatement mSelectIdea;

    /**
     * A prepared statement for deleting a Dislike from the database
     */
    private static PreparedStatement mDeleteOne;

    /**
     * A prepared statement for deleting all Dislikes of an Idea from the database
     */
    private static PreparedStatement mDeleteIdea;

    /**
     * A prepared statement for inserting into the database
     */
    private static PreparedStatement mInsertOne;

    /**
     * Sets up required PreparedStatements for dealing with the likes table
     * 
     * @param conn connection established with Database
     * 
     * @throws SQLException Something went wrong with querying
     */
    public DislikesTableHandler(Connection conn) throws SQLException {
        mSelectAll = conn.prepareStatement(DatabaseStringUtils.DISLIKES_SELECT_ALL);
        mSelectIdea = conn.prepareStatement(DatabaseStringUtils.DISLIKES_SELECT_IDEA);
        mDeleteOne = conn.prepareStatement(DatabaseStringUtils.DISLIKES_DELETE_ONE);
        mDeleteIdea = conn.prepareStatement(DatabaseStringUtils.DISLIKES_DELETE_IDEA);
        mInsertOne = conn.prepareStatement(DatabaseStringUtils.DISLIKES_INSERT_ONE);
    }

    /**
     * Retrieve list of Likes from likes table
     * 
     * @return All rows from likes table
     */
    public List<Dislikes> getAllDislikes() {
        List<Dislikes> res = new ArrayList<Dislikes>();
        try {
            ResultSet rs = mSelectAll.executeQuery();
            while (rs.next()) {
                res.add(new Dislikes(
                        rs.getInt(DatabaseStringUtils.DISLIKES_IDEA),
                        rs.getString(DatabaseStringUtils.DISLIKES_USERNAME)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieve list of Likes for a specific idea
     * 
     * @return Likes matching the post
     */
    public List<Dislikes> getAllDislikesOfIdea(int idea) {
        List<Dislikes> res = new ArrayList<Dislikes>();
        try {
            mSelectIdea.setInt(1, idea);
            ResultSet rs = mSelectIdea.executeQuery();
            while (rs.next()) {
                res.add(new Dislikes(
                        rs.getInt(DatabaseStringUtils.DISLIKES_IDEA),
                        rs.getString(DatabaseStringUtils.DISLIKES_USERNAME)));
            }
            rs.close();
            return res;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Delete a specific Like from table
     * 
     * @return True if successful
     */
    public boolean deleteDislike(int idea, String username) {
        try {
            int count = 0;
            mDeleteOne.setInt(1, idea);
            mDeleteOne.setString(2, username);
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
     * Delete all likes of a specific Idea from table
     * 
     * @return True if successful
     */
    public boolean deleteDislikesOfIdea(int idea) {
        try {
            int count = 0;
            mDeleteIdea.setInt(1, idea);
            count += mDeleteIdea.executeUpdate();

            // TODO: I am returning true here assuming that
            // something was deleted in case a post didn't
            // have any likes to begin with
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Insert an Like to table
     * 
     * @return True if successful
     */
    public boolean insertDislike(int idea, String username) {
        try {
            int count = 0;
            mInsertOne.setInt(1, idea);
            mInsertOne.setString(2, username);

            count += mInsertOne.executeUpdate();
            if (count == 1) {
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
