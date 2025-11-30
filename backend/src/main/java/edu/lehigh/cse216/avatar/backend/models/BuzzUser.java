package xxxx.xxxx.xxxx.backend.models;

/**
 * Model of a BuzzUser, used with Gson hence all attributes must be public
 */
public class BuzzUser {

    /**
     * The username for this BuzzUser
     */
    public String username;

    /**
     * The hashedPassword for this BuzzUser
     */
    // public String hashedPassword;

    /**
     * The salt for this BuzzUser
     */
    // public String salt;

    public String email;

    public String name;

    public String pictureUrl;

    public String locale;

    public String familyName;

    public String givenName;

    public BuzzUser(String username, String email, String name, String pictureUrl, String locale,
            String familyName, String givenName) {
        this.username = username;
        this.email = email;
        this.name = name;
        this.pictureUrl = pictureUrl;
        this.locale = locale;
        this.familyName = familyName;
        this.givenName = givenName;
    }
}
