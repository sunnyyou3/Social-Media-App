package xxxx.xxxx.xxxx.backend.models;//

public class Comments {
    public int id;

    public int idea;

    public String username;

    public String description;

   public String link;

    public Comments(int id, int idea, String username, String description, String link) {
        this.id = id;
        this.idea = idea;
        this.username = username;
        this.description = description;
        this.link = link;
    }
}
