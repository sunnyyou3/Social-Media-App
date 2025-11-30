package xxxx.xxxx.xxxx.backend.connection_utils;//

/**
 * SimpleDMUsersRequest provides a format for clients to present users in a direct message chat
 * requests. This class will be used with Gson hence all attributes must be
 * public
 */
public class SimpleDMUsersRequest {

    public int chatID;

    public String username;

    public String chatname;

    public String original;
}
