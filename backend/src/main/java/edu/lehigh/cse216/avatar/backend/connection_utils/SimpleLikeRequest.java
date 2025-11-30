package xxxx.xxxx.xxxx.backend.connection_utils;

/**
 * SimpleLikeRequest provides a format for clients to present Like
 * requests. This class will be used with Gson hence all attributes must be
 * public
 */
public class SimpleLikeRequest {
    /**
     * The Idea being liked
     */
    public int idea;
}