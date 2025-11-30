package xxxx.xxxx.xxxx.backend.models;

/**
 * Model of an Like, used with Gson hence all attributes must be public
 */
public class Like {

    // id of Idea
    public int idea;

    // Username of BuzzUser who liked this idea
    public String username;

    public Like(int idea, String username) {
        this.idea = idea;
        this.username = username;
    }
}