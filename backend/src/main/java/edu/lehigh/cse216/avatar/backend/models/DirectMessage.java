package xxxx.xxxx.xxxx.backend.models;

import java.util.Date;

public class DirectMessage {
    public int chatid;

    public String sender;

    public String message;

    public String original;

    public String link;

    public String timestamp;

    public DirectMessage(int chatID, String sender, String message, String timestamp, String link) {
        this.chatid = chatID;
        this.sender = sender;
        this.message = message;
        this.timestamp = timestamp;
        this.link = link;
    }

    public DirectMessage(int chatID, String sender, String message, String timestamp, String original, String link) {
        this.chatid = chatID;
        this.sender = sender;
        this.message = message;
        this.timestamp = timestamp;
        this.original = original;
        this.link = link;
    }
}
