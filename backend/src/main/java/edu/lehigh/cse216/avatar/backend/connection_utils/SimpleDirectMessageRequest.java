package xxxx.xxxx.xxxx.backend.connection_utils;//

import java.util.Date;

/**
 * SimpleDirectMessageRequest provides a format for clients to present messages in a direct message
 * requests. This class will be used with Gson hence all attributes must be
 * public
 */
public class SimpleDirectMessageRequest {

    public int chatid;

    public String sender;

    public String message;

    public Date timestamp;

    public String original;

    public String link;

    public String fileName;

    public String fileType;

}
