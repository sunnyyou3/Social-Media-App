package xxxx.xxxx.xxxx.backend.utils;

import java.util.List;

import com.google.gson.Gson;

import xxxx.xxxx.xxxx.backend.Database;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleBuzzUserRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleIdeaRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleLikeRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleDislikesRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleCommentsRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleDMUsersRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleDirectMessageRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.StructuredResponse;
import xxxx.xxxx.xxxx.backend.models.BuzzUser;
import xxxx.xxxx.xxxx.backend.models.Dislikes;
import xxxx.xxxx.xxxx.backend.models.Idea;
import xxxx.xxxx.xxxx.backend.models.Like;
import xxxx.xxxx.xxxx.backend.models.SimplifiedDirectMessage;
import xxxx.xxxx.xxxx.backend.models.Comments;
import xxxx.xxxx.xxxx.backend.models.DMUsers;
import xxxx.xxxx.xxxx.backend.models.DirectMessage;

import java.util.ArrayList;

// import org.apache.commons.codec.binary.Base64; //converting binary raw data into byte array

import java.util.Base64;
import java.util.Date;

import xxxx.xxxx.xxxx.backend.table_handlers.GoogleDriveHandler;
import net.rubyeye.xmemcached.MemcachedClient;

import com.google.api.services.drive.Drive;

import spark.Spark;

/**
 * Given a Database object containing handlers of the tables,
 * set up the needed endpoints
 */
public class DatabaseUtils {

    public static void setupIdeasEnpoints(Database mDatabase, MemcachedClient mc) {
        // gson provides us with a way to turn JSON into objects, and objects
        // into JSON.
        //
        // NB: it must be final, so that it can be accessed from our lambdas
        //
        // NB: Gson is thread-safe. See
        // https://stackoverflow.com/questions/10380835/is-it-ok-to-use-gson-instance-as-a-static-field-in-a-model-bean-reuse
        final Gson gson = new Gson();

        // GET route that returns all ideas stored in our database
        Spark.get("/ideas", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey); // GET FROM CACHE
            if (username == null) { // CHECK IF CACHE HAD IT
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try{
                List<Idea> res = mDatabase.mIdeasTableHandler.getAllIdeas();
                return gson.toJson(new StructuredResponse("ok", null, res));
                }catch(Exception e){
                    System.out.println(e);
                    List<Idea> res = new ArrayList<Idea>();
                    return gson.toJson(new StructuredResponse("ok", "Ideas Table does not exist", res));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // GET route that returns the information of a specific row of
        // the ideas table
        Spark.get("/ideas/:" + DatabaseStringUtils.IDEAS_ID, (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                // does memcachier have idx if so, get it from memcachier
                int idx = Integer.parseInt(request.params(DatabaseStringUtils.IDEAS_ID));
                String idMemcache = request.params(DatabaseStringUtils.IDEAS_ID);
                response.status(200);
                response.type("application/json");
                try {
                    String cachedLink = mc.get(idMemcache);
                    System.out.println("MEMCACHE GET PASSED");
                    System.out.println(cachedLink);
                    if (cachedLink == null) {
                        Idea res = mDatabase.mIdeasTableHandler.getIdea(idx); // grab data from the database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    } else {
                        System.out.println("DATA IS IN MEMCACHE");
                        Idea res = mDatabase.mIdeasTableHandler.getIdea(idx); // grab data from the database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    }
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "memcache fail", false));
                }
                // ensure status 200 OK, with a MIME type of JSON

                // Idea res = mDatabase.mIdeasTableHandler.getIdea(idx);
                // return gson.toJson(new StructuredResponse("ok", null, res));
            } else {
                return gson.toJson(new StructuredResponse("ok", "missing valid session key", false));
                // throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // DELETE route that removes a specific row from the ideas table
        Spark.delete("/ideas/:" + DatabaseStringUtils.IDEAS_ID, (request, response) -> {
            int idx = Integer.parseInt(request.params(DatabaseStringUtils.IDEAS_ID));
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            String ideaUsername = mDatabase.mIdeasTableHandler.getIdea(idx).username;
            if (username.equals(ideaUsername)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to delete
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mIdeasTableHandler.deleteIdea(idx);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "Idea does not exist in the Table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // POST route that creates a new row in the ideas table
        Spark.post("/ideas", (request, response) -> {
            int res;
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleIdeaRequest req = gson.fromJson(request.body(), SimpleIdeaRequest.class);
            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");
            // verify
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            // System.out.println("REQ LINK\n");
            // System.out.println(req.link);
            try {
                if (req.link == null) {
                    res = mDatabase.mIdeasTableHandler.insertIdea(username, req.description);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } else {
                    // byte[] link = Base64.decodeBase64(); //converting base64 byte[] to octet
                    // byte[]
                    byte[] link = Base64.getDecoder().decode(req.link);
                    System.out.println("decoding passeed\n");
                    System.out.println(link);
                    System.out.println("table handler passed\n");
                    // GoogleDriveHandler.get_token();
                    // GoogleDriveHandler.test();
                    String finalLink = GoogleDriveHandler.FileUpload(req.fileName, link, req.fileType);
                    res = mDatabase.mIdeasTableHandler.insertIdeaLink(username, req.description, finalLink);
                    String idMemcache = Integer.toString(res);
                    mc.set(idMemcache, 0, req.link); // store base64 in the memcache
                    System.out.println("SET MEMCACHE\n");
                    return gson.toJson(new StructuredResponse("ok", finalLink, res));
                }
            } catch (Exception e) {
                return gson.toJson(new StructuredResponse("ok", e.getMessage(), false));
            }
        });

        // PUT route that updates a specific row of the ideas table
        Spark.put("/ideas/:" + DatabaseStringUtils.IDEAS_ID, (request, response) -> {
            int idx = Integer.parseInt(request.params(DatabaseStringUtils.IDEAS_ID));
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleIdeaRequest req = gson.fromJson(request.body(), SimpleIdeaRequest.class);
            // verify username to make sure user only allow to delete their own ideas
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            String ideaUsername = mDatabase.mIdeasTableHandler.getIdea(idx).username;
            if (username.equals(ideaUsername)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to update
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mIdeasTableHandler.updateIdea(idx, req.description);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }

        });
    }

    public static void setupBuzzUsersEnpoints(Database mDatabase, MemcachedClient mc) {

        final Gson gson = new Gson();

        // GET route that returns all buzzusers stored in our database
        Spark.get("/buzzusers", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try{
                    List<BuzzUser> res = mDatabase.mBuzzUserTableHandler.getAllBuzzUsers();
                    return gson.toJson(new StructuredResponse("ok", null, res));
                }catch(Exception e){
                    System.out.println(e);
                    List<BuzzUser> res = new ArrayList<BuzzUser>();
                    return gson.toJson(new StructuredResponse("ok", "Buzzusers table does not exist", res));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // GET route that returns the information of a specific row of
        // the buzzusers table
        Spark.get("/buzzusers/:" + DatabaseStringUtils.BUZZUSERS_USERNAME, (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                String usernameToSearch = request.params(DatabaseStringUtils.BUZZUSERS_USERNAME);
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                BuzzUser res = mDatabase.mBuzzUserTableHandler.getBuzzUser(usernameToSearch);
                return gson.toJson(new StructuredResponse("ok", null, res));
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // DELETE route that removes a specific row from the buzzusers table
        Spark.delete("/buzzusers/:" + DatabaseStringUtils.BUZZUSERS_USERNAME, (request, response) -> {
            String usernameToDelete = request.params(DatabaseStringUtils.BUZZUSERS_USERNAME);
            // verify username to make sure user only allow to delete their own ideas
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username.equals(usernameToDelete)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mBuzzUserTableHandler.deleteBuzzUser(username);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "Buzzuser does not exist", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // PUT route that updates a specific row of the buzzusers table
        Spark.put("/buzzusers", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleBuzzUserRequest req = gson.fromJson(request.body(), SimpleBuzzUserRequest.class);
            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");
            try {// using try catch to check if the table is empty or not
                boolean res = mDatabase.mBuzzUserTableHandler.updateBuzzUser(username, req.email, req.name,
                        req.pictureUrl, req.locale, req.familyName, req.givenName);
                return gson.toJson(new StructuredResponse("ok", null, res));
            } catch (Exception e) {
                return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
            }
        });
    }

    public static void setupLikesEnpoints(Database mDatabase, MemcachedClient mc) {

        final Gson gson = new Gson();

        // GET route that returns all likes stored in our database
        Spark.get("/likes", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try{
                    List<Like> res = mDatabase.mLikesTableHandler.getAllLikes();
                    return gson.toJson(new StructuredResponse("ok", null, res));
                }catch(Exception e){
                    System.out.println(e);
                    List<Like> res = new ArrayList<Like>();
                    return gson.toJson(new StructuredResponse("ok", "Likes table does not exist", res));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // GET route that returns all likes for a given Idea
        Spark.get("/likes/:" + DatabaseStringUtils.LIKES_IDEA, (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                int idea = Integer.parseInt(request.params(DatabaseStringUtils.LIKES_IDEA));
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try{
                    List<Like> res = mDatabase.mLikesTableHandler.getAllLikesOfIdea(idea);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                }catch(Exception e){
                    System.out.println(e);
                    List<Like> res = new ArrayList<Like>();
                    return gson.toJson(new StructuredResponse("ok", "Likes table does not exist", res));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // DELETE route that removes a specific row from the likes table
        Spark.delete("/likes", (request, response) -> {
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleLikeRequest req = gson.fromJson(request.body(), SimpleLikeRequest.class);
            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            try {// using try catch to check if the table is empty or not
                boolean res = mDatabase.mLikesTableHandler.deleteLike(req.idea, username);
                return gson.toJson(new StructuredResponse("ok", null, res));
            } catch (Exception e) {
                return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
            }
        });

        // POST route that creates a new row in the likes table
        Spark.post("/likes", (request, response) -> {
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleLikeRequest req = gson.fromJson(request.body(), SimpleLikeRequest.class);
            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            try {
                
                boolean res = mDatabase.mLikesTableHandler.insertLike(req.idea, username);
                return gson.toJson(new StructuredResponse("ok", null, res));
            } catch (Exception e) {
                return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
            }
        });
    }

    public static void setupDislikesEnpoints(Database mDatabase, MemcachedClient mc) {

        final Gson gson = new Gson();

        // GET route that returns all dislikes stored in our database
        Spark.get("/Dislikes", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try{
                    List<Dislikes> res = mDatabase.mDislikesTableHandler.getAllDislikes();
                    return gson.toJson(new StructuredResponse("ok", null, res));
                }catch(Exception e){
                    System.out.println(e);
                    List<Dislikes> res = new ArrayList<Dislikes>();
                    return gson.toJson(new StructuredResponse("ok", "Dislikes table does not exist", res));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // GET route that returns all dislikes for a given Idea
        Spark.get("/Dislikes/:" + DatabaseStringUtils.DISLIKES_IDEA, (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                int idea = Integer.parseInt(request.params(DatabaseStringUtils.DISLIKES_IDEA));
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try{
                    List<Dislikes> res = mDatabase.mDislikesTableHandler.getAllDislikesOfIdea(idea);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                }
                catch(Exception e){
                    System.out.println(e);
                    List<Dislikes> res = new ArrayList<Dislikes>();
                    return gson.toJson(new StructuredResponse("ok", "Dislikes table does not exist", res));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // DELETE route that removes a specific row from the dislikes table
        Spark.delete("/Dislikes", (request, response) -> {
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleDislikesRequest req = gson.fromJson(request.body(), SimpleDislikesRequest.class);
            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            try {// using try catch to check if the table is empty or not
                boolean res = mDatabase.mDislikesTableHandler.deleteDislike(req.idea, username);
                return gson.toJson(new StructuredResponse("ok", null, res));
            } catch (Exception e) {
                return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
            }
        });

        // POST route that creates a new row in the Dislikes table
        Spark.post("/Dislikes", (request, response) -> {
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleDislikesRequest req = gson.fromJson(request.body(), SimpleDislikesRequest.class);
            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");
            // verify
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            boolean res = mDatabase.mDislikesTableHandler.insertDislike(req.idea, username);
            return gson.toJson(new StructuredResponse("ok", null, res));
        });
    }

    public static void setupCommentsEnpoints(Database mDatabase, MemcachedClient mc) {
        // gson provides us with a way to turn JSON into objects, and objects
        // into JSON.
        //
        // NB: it must be final, so that it can be accessed from our lambdas
        //
        // NB: Gson is thread-safe. See
        // https://stackoverflow.com/questions/10380835/is-it-ok-to-use-gson-instance-as-a-static-field-in-a-model-bean-reuse
        final Gson gson = new Gson();

        // GET route that returns all comments stored in our database
        Spark.get("/comments", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            String specificIdea = request.queryParams(DatabaseStringUtils.COMMENTS_IDEA);
            if (username != null) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                if (specificIdea != null) {
                    int idea = Integer.parseInt(specificIdea);
                    List<Comments> res = mDatabase.mCommentsTableHandler.getCommentOfIdea(idea);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                }
                List<Comments> res = mDatabase.mCommentsTableHandler.getAllComments();
                return gson.toJson(new StructuredResponse("ok", null, res));
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // GET route that returns the information of a specific row of
        // the Comments table
        Spark.get("/comments/:" + DatabaseStringUtils.COMMENTS_ID, (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                int commentsid = Integer.parseInt(request.params(DatabaseStringUtils.COMMENTS_ID));
                String commentsMemcacheid = request.params(DatabaseStringUtils.COMMENTS_ID);
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try {
                    String cachedLink = mc.get(commentsMemcacheid);
                    System.out.println("MEMCACHE GET PASSED");
                    if (cachedLink == null) {
                        Comments res = mDatabase.mCommentsTableHandler.getComments(commentsid); // if not found in
                                                                                                // cache, grab from
                                                                                                // database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    } else {
                        System.out.println("DATA IS IN MEMCACHE: here is the base64 link");
                        System.out.println(cachedLink);
                        Comments res = mDatabase.mCommentsTableHandler.getComments(commentsid); // if not found in
                                                                                                // cache, grab from
                                                                                                // database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    }

                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "memcache fail", false));
                }
            } else {
                return gson.toJson(new StructuredResponse("ok", "missing a valid session key", false));
                // throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // DELETE route that removes a specific row from the Comments table
        Spark.delete("/comments/:" + DatabaseStringUtils.COMMENTS_ID, (request, response) -> {
            int commentsid = Integer.parseInt(request.params(DatabaseStringUtils.COMMENTS_ID));
            // String commentsid = request.params(DatabaseStringUtils.COMMENTS_ID);
            // verify username to make sure user only allow to delete their own comments
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            String commentsUsername = mDatabase.mCommentsTableHandler.getComments(commentsid).username;
            //
            if (username.equals(commentsUsername)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to delete
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mCommentsTableHandler.deleteComments(commentsid);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // POST route that creates a new row in the Comments table
        Spark.post("/comments", (request, response) -> {
            int res;
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleCommentsRequest req = gson.fromJson(request.body(), SimpleCommentsRequest.class);

            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");

            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            try {
                if (req.link == null) {
                    res = mDatabase.mCommentsTableHandler.insertComments(req.idea, username, req.description);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } else {
                    // byte[] link = Base64.decodeBase64(req.link);
                    byte[] link = Base64.getDecoder().decode(req.link);
                    String finalLink = GoogleDriveHandler.FileUpload(req.fileName, link, req.fileType);
                    res = mDatabase.mCommentsTableHandler.insertCommentsLink(req.idea, username, req.description,
                            finalLink);
                    String idMemcache = Integer.toString(res);
                    mc.set(idMemcache, 0, req.link); // store base64 in the memcache
                    System.out.println("COMMENT'S LINK NOW STORED IN MEMCACHE");
                    return gson.toJson(new StructuredResponse("ok", finalLink, res));
                }
            } catch (Exception e) {
                return gson.toJson(new StructuredResponse("ok", "MEMCACHE FAIL", false));
            }
        });

        // PUT route that updates a specific row of the ideas table
        Spark.put("/comments/:" + DatabaseStringUtils.COMMENTS_ID, (request, response) -> {
            int commentsid = Integer.parseInt(request.params(DatabaseStringUtils.COMMENTS_ID));
            // String commentsid = request.params(DatabaseStringUtils.COMMENTS_ID);
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleCommentsRequest req = gson.fromJson(request.body(), SimpleCommentsRequest.class);
            // verify username to make sure user only allow to delete their own comments
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            String commentsUsername = mDatabase.mCommentsTableHandler.getComments(commentsid).username;
            if (username.equals(commentsUsername)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to delete
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mCommentsTableHandler.updateComments(commentsid, req.description);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });
    }

    public static void setupDirectedMessageEnpoints(Database mDatabase, MemcachedClient mc) {
        // gson provides us with a way to turn JSON into objects, and objects
        // into JSON.
        //
        // NB: it must be final, so that it can be accessed from our lambdas
        //
        // NB: Gson is thread-safe. See
        // https://stackoverflow.com/questions/10380835/is-it-ok-to-use-gson-instance-as-a-static-field-in-a-model-bean-reuse
        final Gson gson = new Gson();

        // GET route that returns all directmessage stored in our database
        Spark.get("/directmessage", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            List<Integer> chatIDs = new ArrayList<Integer>();
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                List<DirectMessage> tmp = mDatabase.mDirectMessageHandler.getAllDirectMessageBySender(username);
                if(!tmp.isEmpty()){
                    chatIDs.add(tmp.get(0).chatid);
                    for(int i = 0; i < tmp.size(); i++){
                        for(int j = 0; j < chatIDs.size(); j++){
                            if(tmp.get(i).chatid != chatIDs.get(j)){
                                chatIDs.add(tmp.get(i).chatid);  
                            }
                        }
                    }
                }
                List<DirectMessage> res = new ArrayList<DirectMessage>();

                for(int i = 0; i < chatIDs.size(); i++){
                    res.addAll(mDatabase.mDirectMessageHandler.getAllDirectMessageByChatID(chatIDs.get(i)));
                }                
                return gson.toJson(new StructuredResponse("ok", null, res));
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // GET route that returns the information of a specific row of
        // the directmessage table
        Spark.get("/directmessage/:" + DatabaseStringUtils.DIRECTMESSAGE_CHATID, (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                int chatID = Integer.parseInt(request.params(DatabaseStringUtils.DIRECTMESSAGE_CHATID));
                String chatMemcacheid = request.params(DatabaseStringUtils.DIRECTMESSAGE_CHATID);
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try {
                    String cachedLink = mc.get(chatMemcacheid);
                    System.out.println("MEMCACHE GET PASSED");
                    if (cachedLink == null) {
                        List<SimplifiedDirectMessage> res = mDatabase.mDirectMessageHandler.getDirectMessageOfchatID(chatID); // if not found in
                                                                                                // cache, grab from
                                                                                                // database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    } else {
                        System.out.println("DATA IS IN MEMCACHE: here is the base64 link");
                        System.out.println(cachedLink);
                        List<SimplifiedDirectMessage> res = mDatabase.mDirectMessageHandler.getDirectMessageOfchatID(chatID);  // if not found in
                                                                                                // cache, grab from
                                                                                                // database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    }

                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "memcache fail", false));
                }
            } else {
                return gson.toJson(new StructuredResponse("ok", "missing a valid session key", false));
                // throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });



        // DELETE route that removes a specific row from the directmessage table
        Spark.delete("/directmessage/:" + DatabaseStringUtils.DIRECTMESSAGE_CHATID, (request, response) -> {
            int chatID = Integer.parseInt(request.params(DatabaseStringUtils.DIRECTMESSAGE_CHATID));
            // String commentsid = request.params(DatabaseStringUtils.COMMENTS_ID);
            // verify username to make sure user only allow to delete their own comments
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            //Only admin should delete a message so this shouldn't be used
            if (username.equals(username)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to delete
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mDirectMessageHandler.deleteDirectMessage(chatID);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // POST route that creates a new row in the Comments table
        Spark.post("/directmessage/:" + DatabaseStringUtils.DIRECTMESSAGE_CHATID, (request, response) -> {
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleDirectMessageRequest req = gson.fromJson(request.body(), SimpleDirectMessageRequest.class);
            int chatID = Integer.parseInt(request.params(DatabaseStringUtils.DIRECTMESSAGE_CHATID));

            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            try {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                //If chatID is 0, create a new one
                Date timestamp = new Date();
                if(req.link == null){
                    int res = mDatabase.mDirectMessageHandler.insertDirectMessage(chatID, username, req.message, timestamp, null);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                }else{
                    byte[] link = Base64.getDecoder().decode(req.link);
                    String finalLink = GoogleDriveHandler.FileUpload(req.fileName, link, req.fileType);
                    int res = mDatabase.mDirectMessageHandler.insertDirectMessage(chatID, username, req.message, timestamp, finalLink);
                    String idMemcache = Integer.toString(res);
                    mc.set(idMemcache, 0, req.link);
                    return gson.toJson(new StructuredResponse("ok", finalLink, res));
                }
            } catch (Exception e) {
                e.printStackTrace();
                return gson.toJson(new StructuredResponse("ok", "INSERT DIRECTMESSAGE FAILED", false));
            }
        });

        // PUT route that updates a specific row of the ideas table
        Spark.put("/directmessage/:" + DatabaseStringUtils.DIRECTMESSAGE_CHATID, (request, response) -> {
            int chatID = Integer.parseInt(request.params(DatabaseStringUtils.DIRECTMESSAGE_CHATID));
            // String commentsid = request.params(DatabaseStringUtils.COMMENTS_ID);
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleDirectMessageRequest req = gson.fromJson(request.body(), SimpleDirectMessageRequest.class);
            // verify username to make sure user only allow to delete their own comments
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username.equals(req.sender)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to delete
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mDirectMessageHandler.updateDirectMessage(chatID, req.sender, req.message, req.original);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });
    }

    public static void setupDMUsersEnpoints(Database mDatabase, MemcachedClient mc) {
        // gson provides us with a way to turn JSON into objects, and objects
        // into JSON.
        //
        // NB: it must be final, so that it can be accessed from our lambdas
        //
        // NB: Gson is thread-safe. See
        // https://stackoverflow.com/questions/10380835/is-it-ok-to-use-gson-instance-as-a-static-field-in-a-model-bean-reuse
        final Gson gson = new Gson();

        // GET route that returns all dmuser stored in our database
        Spark.get("/dmuser", (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            List<Integer> chatIDs = new ArrayList<Integer>();
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                List<DMUsers> tmp = mDatabase.mDMUsersHandler.getAllDMUsers();
                int tmpsize = tmp.size();
                if(!tmp.isEmpty()){
                    for(int i = 0; i < tmpsize; i++){
                        if(tmp.get(i).username.equals(username)){
                            chatIDs.add(tmp.get(i).chatid);
                        }
                    }
                }

                List<DMUsers> res = new ArrayList<DMUsers>();
                int chatIDSize = chatIDs.size();
                for(int i = 0; i < tmpsize; i++){
                    for(int j = 0; j < chatIDSize; j++){
                        if(tmp.get(i).chatid == chatIDs.get(j) && tmp.get(i).username.equals(username)){
                            res.add(tmp.get(i));
                            j = chatIDSize;
                        }
                        
                    }  
                }

                

                return gson.toJson(new StructuredResponse("ok", null, res));
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // GET route that returns the information of a specific row of
        // the dmuser table
        Spark.get("/dmuser/:" + DatabaseStringUtils.DIRECTMESSAGE_CHATID, (request, response) -> {
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username != null) {
                int chatID = Integer.parseInt(request.params(DatabaseStringUtils.DMUSER_CHATID));
                String chatMemcacheid = request.params(DatabaseStringUtils.DMUSER_CHATID);
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                try {
                    String cachedLink = mc.get(chatMemcacheid);
                    System.out.println("MEMCACHE GET PASSED");
                    if (cachedLink == null) {


                        List<DMUsers> res = mDatabase.mDMUsersHandler.getDMUsers(chatID, username); // if not found in
                                                                                                // cache, grab from
                                                                                                // database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    } else {
                        System.out.println("DATA IS IN MEMCACHE: here is the base64 link");
                        System.out.println(cachedLink);
                        List<DMUsers> res = mDatabase.mDMUsersHandler.getDMUsers(chatID, username); // if not found in
                                                                                                // cache, grab from
                                                                                                // database
                        return gson.toJson(new StructuredResponse("ok", null, res));
                    }

                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "memcache fail", false));
                }
            } else {
                return gson.toJson(new StructuredResponse("ok", "missing a valid session key", false));
                // throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });



        // DELETE route that removes a specific row from the directmessage table
        Spark.delete("/dmuser/:" + DatabaseStringUtils.DIRECTMESSAGE_CHATID, (request, response) -> {
            int chatID = Integer.parseInt(request.params(DatabaseStringUtils.DMUSER_CHATID));
            // String commentsid = request.params(DatabaseStringUtils.COMMENTS_ID);
            // verify username to make sure user only allow to delete their own comments
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            //Only admin should delete a message so this shouldn't be used
            if (username.equals(username)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to delete
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mDMUsersHandler.deleteDMUsers(chatID);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });

        // POST route that creates a new row in the Comments table
        Spark.post("/dmuser", (request, response) -> {
            int res;
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleDMUsersRequest req = gson.fromJson(request.body(), SimpleDMUsersRequest.class);

            // ensure status 200 OK, with a MIME type of JSON
            response.status(200);
            response.type("application/json");

            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            try {
                //If chatID is 0, create a new one
                if(req.username.contains("@lehigh.edu")){
                    List<BuzzUser> userCheck = mDatabase.mBuzzUserTableHandler.getAllBuzzUsers();
                    int length = userCheck.size();

                    for(int i = 0; i < length; i++){
                        if(userCheck.get(i).username.equals(req.username)){
                            res = mDatabase.mDMUsersHandler.insertDMUsers(req.chatID, username, req.chatname);
                            res = mDatabase.mDMUsersHandler.insertDMUsers(res, req.username, req.chatname);
                            Date timestamp = new Date();
                            mDatabase.mDirectMessageHandler.insertDirectMessage(res, username, username + " has started a new chat!", timestamp, null);
                            return gson.toJson(new StructuredResponse("ok", null, res));
                        }
                    }
                    return gson.toJson(new StructuredResponse("ok", "User does not exists", -1));
                }
                    return gson.toJson(new StructuredResponse("ok", "Invalid Username. Must be abc123@lehigh.edu", -1));
            } catch (Exception e) {
                return gson.toJson(new StructuredResponse("ok", "INSERT DMUSERS FAILED", false));
            }
        });

        // PUT route that updates a specific row of the ideas table
        Spark.put("/dmuser/:" + DatabaseStringUtils.DIRECTMESSAGE_CHATID, (request, response) -> {
            int chatID = Integer.parseInt(request.params(DatabaseStringUtils.DMUSER_CHATID));
            // String commentsid = request.params(DatabaseStringUtils.COMMENTS_ID);
            // NB: if gson.Json fails, Spark will reply with status 500 Internal
            // Server Error
            SimpleDMUsersRequest req = gson.fromJson(request.body(), SimpleDMUsersRequest.class);
            // verify username to make sure user only allow to delete their own comments
            String userSessionkey = request.queryParams(DatabaseStringUtils.BUZZUSERS_SESSIONKEY);
            String username = mc.get(userSessionkey);
            if (username == null) {
                username = mDatabase.mBuzzUserTableHandler.pullUsernameFromSessionkey(userSessionkey);
                mc.set(userSessionkey, 0, username);
            } else {
                System.out.println("username pulled from cache: " + username);
            }
            if (username.equals(username)) {
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                // otherwise User may not be able to delete
                try {// using try catch to check if the table is empty or not
                    boolean res = mDatabase.mDMUsersHandler.updateDMUsers(chatID, req.username, req.original);
                    return gson.toJson(new StructuredResponse("ok", null, res));
                } catch (Exception e) {
                    return gson.toJson(new StructuredResponse("ok", "no data in the table", false));
                }
            } else {
                throw new Exception("Error: User did not provide a valid sessionkey!");
            }
        });
    }

}