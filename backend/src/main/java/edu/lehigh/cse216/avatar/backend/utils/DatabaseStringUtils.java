package xxxx.xxxx.xxxx.backend.utils;

/**
 * String constants for the database
 */
public class DatabaseStringUtils {

        // static byte [] link;

        // ideas Table
        public static final String IDEAS_SELECT_ALL = "SELECT * FROM ideas ORDER BY id DESC LIMIT 100";

        public static final String IDEAS_SELECT_ONE = "SELECT * from ideas WHERE id = ? ";

        public static final String IDEAS_DELETE_ONE = "DELETE FROM ideas WHERE id = ?";

        public static final String IDEAS_INSERT_ONE = "INSERT INTO ideas VALUES(default, ?, ?)";

        public static final String IDEAS_INSERT_LINK = "INSERT INTO ideas VALUES(default, ?, ?, ?)"; // added parameter
                                                                                                     // for possible
                                                                                                     // link

        public static final String IDEAS_UPDATE_ONE = "UPDATE ideas SET description = ? WHERE id = ?";

        public static final String IDEAS_ID = "id";

        public static final String IDEAS_USERNAME = "username";

        public static final String IDEAS_DESCRIPTION = "description";

        public static final String IDEAS_LINK = "link";

        // buzzusers Table
        public static final String BUZZUSERS_SELECT_ALL = "SELECT * FROM buzzusers";

        public static final String BUZZUSERS_SELECT_ONE = "SELECT * from buzzusers WHERE username = ?";

        public static final String BUZZUSERS_DELETE_ONE = "DELETE FROM buzzusers WHERE sub = ?";

        public static final String BUZZUSERS_INSERT_ONE = "INSERT INTO buzzusers VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";

        public static final String BUZZUSERS_UPDATE_ONE = "UPDATE buzzusers SET email = ?, name = ?, pictureUrl = ?, locale = ?, familyName = ?, givenName = ? WHERE username = ?";

        public static final String BUZZUSERS_USERNAME = "username";

        public static final String BUZZUSERS_SUB = "sub";

        public static final String BUZZUSERS_EMAIL = "email";

        public static final String BUZZUSERS_NAME = "name";

        public static final String BUZZUSERS_PICTUREURL = "pictureUrl";

        public static final String BUZZUSERS_LOCALE = "locale";

        public static final String BUZZUSERS_FAMILYNAME = "familyName";

        public static final String BUZZUSERS_GIVENNAME = "givenName";

        public static final String BUZZUSERS_SESSIONKEY = "sessionkey";

        public static final String BUZZUSERS_PULLSESSIONKEY = "SELECT username FROM buzzusers WHERE sessionkey = ? ";

        // likes Table
        public static final String LIKES_SELECT_ALL = "SELECT * FROM likes";

        public static final String LIKES_SELECT_IDEA = "SELECT * from likes WHERE idea = ?";

        public static final String LIKES_DELETE_ONE = "DELETE FROM likes WHERE idea = ? AND username = ?";

        public static final String LIKES_DELETE_IDEA = "DELETE FROM likes WHERE idea = ?";

        public static final String LIKES_INSERT_ONE = "INSERT INTO likes VALUES(?, ?)";

        public static final String LIKES_IDEA = "idea";

        public static final String LIKES_USERNAME = "username";

        // dislikes Table
        public static final String DISLIKES_SELECT_ALL = "SELECT * FROM dislikes";

        public static final String DISLIKES_SELECT_IDEA = "SELECT * from dislikes WHERE idea = ?";

        public static final String DISLIKES_DELETE_ONE = "DELETE FROM dislikes WHERE idea = ? AND username = ?";

        public static final String DISLIKES_DELETE_IDEA = "DELETE FROM dislikes WHERE idea = ?";

        public static final String DISLIKES_INSERT_ONE = "INSERT INTO dislikes VALUES(?, ?)";

        public static final String DISLIKES_IDEA = "idea";

        public static final String DISLIKES_USERNAME = "username";

        // comments Table
        public static final String COMMENTS_SELECT_ALL = "SELECT * from comments WHERE idea = ? ORDER BY id DESC LIMIT 100";

        public static final String COMMENTS_SELECT_ONE = "SELECT * from comments WHERE id = ? ";

        public static final String COMMENTS_SELECT_IDEA = "SELECT * from comments WHERE idea = ? ";

        public static final String COMMENTS_DELETE_ONE = "DELETE FROM comments WHERE id = ?";

        public static final String COMMENTS_INSERT_ONE = "INSERT INTO comments VALUES(default, ?, ?, ?)";

        public static final String COMMENTS_INSERT_LINK = "INSERT INTO comments VALUES(default, ?, ?, ?, ?)"; 

        public static final String COMMENTS_UPDATE_ONE = "UPDATE comments SET description = ? WHERE id = ?";

        public static final String COMMENTS_IDEA = "idea";

        public static final String COMMENTS_ID = "id";

        public static final String COMMENTS_USERNAME = "username";

        public static final String COMMENTS_DESCRIPTION = "description";

        public static final String COMMENTS_LINK = "link";




       //Direct Messagee
        public static final String DIRECTMESSAGE_SELECT_ALLBYSENDER = "SELECT * from messages WHERE sender = ? ORDER BY timestamp DESC";

        public static final String DIRECTMESSAGE_SELECT_ALLBYCHATID = "SELECT * from messages WHERE chatid = ? ORDER BY timestamp DESC";

        public static final String DIRECTMESSAGE_SELECT_ONE = "SELECT * from messages WHERE sender = ? ORDER BY timestamp DESC";

        public static final String DIRECTMESSAGE_SELECT_CHATID = "SELECT * from messages WHERE chatid = ? ORDER BY timestamp DESC";

        public static final String DIRECTMESSAGE_DELETE_ONE = "DELETE FROM messages WHERE chatid = ?";

        public static final String DIRECTMESSAGE_INSERT_ONEZERO = "INSERT INTO messages VALUES(default, ?, ?, ?)";

        public static final String DIRECTMESSAGE_INSERT_ONE = "INSERT INTO messages VALUES(?, ?, ?, ?)";

        public static final String DIRECTMESSAGE_INSERT_LINK = "INSERT INTO messages VALUES(?, ?, ?, ?, ?)";


        public static final String DIRECTMESSAGE_UPDATE_ONE = "UPDATE messages SET message = ? WHERE chatid = ? AND sender = ? AND message = ?";

        public static final String DIRECTMESSAGE_CHATID = "chatid";

        public static final String DIRECTMESSAGE_SENDER = "sender";

        public static final String DIRECTMESSAGE_MESSAGE = "message";

        public static final String DIRECTMESSAGE_TIMESTAMP = "timestamp";

        public static final String DIRECTMESSAGE_LINK = "link";

        //DM USERS
        public static final String DMUSER_SELECT_ALL = "SELECT * from dmusers ORDER BY chatid DESC";

        public static final String DMUSER_SELECT_CHATID = "SELECT * from dmusers WHERE chatid = ? AND username = ?";

        public static final String DMUSER_DELETE_ONE = "DELETE FROM dmusers WHERE chatid = ?";

        public static final String DMUSER_INSERT_ONEZERO = "INSERT INTO dmusers VALUES(default, ?, ?)";

        public static final String DMUSER_INSERT_ONE = "INSERT INTO dmusers VALUES(?, ?, ?)";


        public static final String DMUSER_UPDATE_ONE = "UPDATE dmusers SET username = ? WHERE chatid = ? AND username = ?";

        public static final String DMUSER_CHATID = "chatid";

        public static final String DMUSER_CHATNAME = "chatname";

        public static final String DMUSER_USERNAME = "username";



}
