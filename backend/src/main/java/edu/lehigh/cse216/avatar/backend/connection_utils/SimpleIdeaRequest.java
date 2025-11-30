package xxxx.xxxx.xxxx.backend.connection_utils;

import org.apache.commons.codec.binary.Base64;


/**
 * SimpleIdeaRequest provides a format for clients to present Idea
 * requests. This class will be used with Gson hence all attributes must be
 * public
 */
public class SimpleIdeaRequest {

    public String id;
    /**
     * The title being provided by the client.
     */

    /**
     * The message being provided by the client.
     */
    public String description;

    /**
     * A possible link being provided by the client
     */
    // public byte[] link; //attachment

    public String link;
 
    public String fileName;

    public String fileType;
 
   // public String link;
}