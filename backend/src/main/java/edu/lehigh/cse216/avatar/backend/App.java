package xxxx.xxxx.xxxx.backend;

import java.util.Map;

import com.google.gson.Gson;

import xxxx.xxxx.xxxx.backend.utils.DatabaseUtils;
import xxxx.xxxx.xxxx.backend.utils.EnvironmentalStringUtils;
import spark.Spark;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleIdeaRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleOAuthRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.StructuredResponse;
import xxxx.xxxx.xxxx.backend.table_handlers.OAuthHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.GoogleDriveHandler;

//MEMCACHIER
import net.rubyeye.xmemcached.MemcachedClient;
import net.rubyeye.xmemcached.MemcachedClientBuilder;
import net.rubyeye.xmemcached.XMemcachedClientBuilder;
import net.rubyeye.xmemcached.auth.AuthInfo;
import net.rubyeye.xmemcached.command.BinaryCommandFactory;
import net.rubyeye.xmemcached.exception.MemcachedException;
import net.rubyeye.xmemcached.utils.AddrUtil;

import java.lang.InterruptedException;
import java.net.InetSocketAddress;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeoutException;

/**
 * Main class to manage endpoints for server
 */
public class App {

    /**
     * Set up CORS headers for the OPTIONS verb, and for every response that the
     * server sends. This only needs to be called once.
     * 
     * @param origin  The server that is allowed to send requests to this server
     * @param methods The allowed HTTP verbs from the above origin
     * @param headers The headers that can be sent with a request from the above
     *                origin
     */
    private static void enableCORS(String origin, String methods, String headers) {
        // C reate an OPTIONS route that reports the allowed CORS headers and methods
        Spark.options("/*", (request, response) -> {
            String accessControlRequestHeaders = request.headers("Access-Control-Request-Headers");
            if (accessControlRequestHeaders != null) {
                response.header("Access-Control-Allow-Headers", accessControlRequestHeaders);
            }
            String accessControlRequestMethod = request.headers("Access-Control-Request-Method");
            if (accessControlRequestMethod != null) {
                response.header("Access-Control-Allow-Methods", accessControlRequestMethod);
            }
            return "OK";
        });

        // 'before' is a decorator, which will run before any
        // get/post/put/delete. In our case, it will put three extra CORS
        // headers into the response
        Spark.before((request, response) -> {
            response.header("Access-Control-Allow-Origin", origin);
            response.header("Access-Control-Request-Method", methods);
            response.header("Access-Control-Allow-Headers", headers);
        });
    }

    public static void main(String[] args) {
        // Get the port on which to listen for requests
        Spark.port(getIntFromEnv(EnvironmentalStringUtils.ENV_SERVER_PORT,
                EnvironmentalStringUtils.ENV_DEFAULT_SERVER_PORT));

        // Set up the location for serving static files. If the STATIC_LOCATION
        // environment variable is set, we will serve from it. Otherwise, serve
        // from "/web"
        String static_location_override = System.getenv(EnvironmentalStringUtils.ENV_STATIC_FILES_DIR);
        if (static_location_override == null) {
            Spark.staticFileLocation(EnvironmentalStringUtils.ENV_DEFAULT_STATIC_FILES_DIR);
        } else {
            Spark.staticFiles.externalLocation(static_location_override);
        }

        // get the Postgres configuration from the environment
        Map<String, String> env = System.getenv();
        String databaseUrl = env.get(EnvironmentalStringUtils.ENV_DATABASE_URL);

        Database mDatabase = Database.getDatabase(databaseUrl);

        String cors_enabled = System.getenv(EnvironmentalStringUtils.ENV_CORS_ENABLED);

        if ("True".equalsIgnoreCase(cors_enabled)) {
            final String acceptCrossOriginRequestsFrom = "*";
            final String acceptedCrossOriginRoutes = "GET,PUT,POST,DELETE,OPTIONS";
            final String supportedRequestHeaders = "Content-Type,Authorization,X-Requested-With,Content-Length,Accept,Origin";
            enableCORS(acceptCrossOriginRequestsFrom, acceptedCrossOriginRoutes, supportedRequestHeaders);
        }

        // Set up a route for serving the main page
        Spark.get("/", (req, res) -> {
            res.redirect("/index.html");
            return "";
        });

        //
        final Gson gson = new Gson();

        // MEMCACHIER

        // user posts idea or comment --> store it to drive and memcachier
        // on GET check if it's on memcachier if so, then grab from there
        // expiration time: 2 days maybe --> not needed for the rubric
        //
        List<InetSocketAddress> servers = AddrUtil.getAddresses(System.getenv("MEMCACHIER_SERVERS").replace(",", " "));
        AuthInfo authInfo = AuthInfo.plain(System.getenv("MEMCACHIER_USERNAME"),
                System.getenv("MEMCACHIER_PASSWORD"));

        MemcachedClientBuilder builder = new XMemcachedClientBuilder(servers);

        // Configure SASL auth for each server
        for (InetSocketAddress server : servers) {
            builder.addAuthInfo(server, authInfo);
        }

        // Use binary protocol
        builder.setCommandFactory(new BinaryCommandFactory());
        // Connection timeout in milliseconds (default: )
        builder.setConnectTimeout(1000);
        // Reconnect to servers (default: true)
        builder.setEnableHealSession(true);
        // Delay until reconnect attempt in milliseconds (default: 2000)
        builder.setHealSessionInterval(2000);

        try {
            MemcachedClient mc = builder.build();

            // Create endpoints that handle CRUD operations for Ideas
            DatabaseUtils.setupIdeasEnpoints(mDatabase, mc); // pass in memcachier object to ideas routes

            // Create endpoints that handle CRUD operations for BuzzUsers
            DatabaseUtils.setupBuzzUsersEnpoints(mDatabase, mc);

            // Create endpoints that handle CRUD operations for Likes
            DatabaseUtils.setupLikesEnpoints(mDatabase, mc);

            DatabaseUtils.setupDislikesEnpoints(mDatabase, mc);

            DatabaseUtils.setupCommentsEnpoints(mDatabase, mc); // pass in memcachier object to comments routes
            
            DatabaseUtils.setupDirectedMessageEnpoints(mDatabase, mc);

            DatabaseUtils.setupDMUsersEnpoints(mDatabase, mc);


            // Set up a route for Oauth
            Spark.post("/oauth/:token", (request, response) -> {
                // NB: if gson.Json fails, Spark will reply with status 500 Internal
                // Server Error
                // ensure status 200 OK, with a MIME type of JSON
                response.status(200);
                response.type("application/json");
                String reqi = request.params("token");
                // OAuthHandler.OAuthNow(reqi);
                String[] userInfo = OAuthHandler.OAuthNow(reqi);
                if(userInfo[1].contains("@lehigh.edu")){
                    String sessionkey = userInfo[8];
                    mc.set(sessionkey, 0, userInfo[3]); // MEMCACHE: STORE SESSION AS KEY AND USERNAME AS VALUE
                    // "username":"sam23@lehigh.edu","sub":"123abc!","email":"alexis
                    // soulias","name":"alex
                    // soul","pictureUrl":"adsf","locale":"adf","familyName":"soulias","givenName":"soulias","sessionkey":"lehigh.edu@sha322"
                    // username ==> userInfo[3]
                    mDatabase.mBuzzUserTableHandler.insertBuzzUser(userInfo[0], userInfo[1], userInfo[2], userInfo[3],
                            userInfo[4], userInfo[5], userInfo[6], userInfo[7], userInfo[8]);
    
                    return gson.toJson(sessionkey);
                }else{
                    return gson.toJson("User is not part of Lehigh University");
                }
            });

        } catch (IOException ioe) {
            System.err.println("Couldn't create a connection to MemCachier: " +
                    ioe.getMessage());
        }

    }

    /**
     * Get an integer environment varible if it exists, and otherwise return the
     * default value.
     * 
     * @envar The name of the environment variable to get.
     * @defaultVal The integer value to use as the default if envar isn't found
     * 
     * @returns The best answer we could come up with for a value for envar
     */
    static int getIntFromEnv(String envar, int defaultVal) {
        ProcessBuilder processBuilder = new ProcessBuilder();
        if (processBuilder.environment().get(envar) != null) {
            return Integer.parseInt(processBuilder.environment().get(envar));
        }
        return defaultVal;
    }
}