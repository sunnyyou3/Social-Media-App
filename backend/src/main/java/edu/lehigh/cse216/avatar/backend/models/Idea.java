package xxxx.xxxx.xxxx.backend.models;

/**
 * Model of an Idea, used with Gson hence all attributes must be public
 */
public class Idea {

    // id(Primary key) of Idea
    public int id;

    // Username of BuzzUser who wrote this idea
    public String username;

    // Description of Idea
    public String description;

    //Possible link for file
    // public String link;

    public String link;

    public Idea(int id, String username, String description, String link) {
        this.id = id;
        this.username = username;
        this.description = description;
        this.link = link;
    }
}