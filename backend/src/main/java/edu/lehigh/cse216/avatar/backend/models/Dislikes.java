package xxxx.xxxx.xxxx.backend.models;//

public class Dislikes {
    // id for Idea
    public int idea;

    // Username of BuzzUser who Disliked this idea
    public String username;

    public Dislikes(int idea, String username) {
        this.idea = idea;
        this.username = username;
    }
}
