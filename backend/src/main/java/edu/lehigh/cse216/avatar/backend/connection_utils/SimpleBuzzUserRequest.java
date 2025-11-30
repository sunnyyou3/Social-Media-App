package xxxx.xxxx.xxxx.backend.connection_utils;

/**
 * SimpleBuzzUserRequest provides a format for clients to present BuzzUser
 * requests. This class will be used with Gson hence all attributes must be
 * public
 */
public class SimpleBuzzUserRequest {
    /**
     * The title being provided by the client.
     */

    // public String username;

    public String sub;
    /**
     * The message being provided by the client.
     */

    // public String hashedPassword;
    public String username;

    /**
     * The message being provided by the client.
     */
    public String email;

    public String name;

    public String pictureUrl;

    public String locale;

    public String familyName;

    public String givenName;
}