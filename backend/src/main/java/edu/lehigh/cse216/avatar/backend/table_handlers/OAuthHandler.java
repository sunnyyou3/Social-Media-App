package xxxx.xxxx.xxxx.backend.table_handlers;

import java.io.IOException;
//hash
import java.lang.Object;
import java.nio.charset.StandardCharsets;

import java.security.GeneralSecurityException;
import java.util.Arrays;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.common.hash.Hashing;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;

import xxxx.xxxx.xxxx.backend.utils.OAuthUtils;

public class OAuthHandler {
    public static String[] OAuthNow(String OAutKey) throws GeneralSecurityException, IOException {
        JsonFactory jsonFactory = new GsonFactory();
        NetHttpTransport transport = GoogleNetHttpTransport.newTrustedTransport();
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(transport, jsonFactory)
                // Specify the CLIENT_ID of the app that accesses the backend:
                .setAudience(Arrays.asList(OAuthUtils.CLIENT_ID_3, OAuthUtils.CLIENT_ID_4, OAuthUtils.CLIENT_ID_5, OAuthUtils.CLIENT_ID_6,
                        OAuthUtils.CLIENT_ID_WEB))
                // Or, if multiple clients access the backend:
                // .setAudience(Arrays.asList(CLIENT_ID_1, CLIENT_ID_2, CLIENT_ID_3))
                .build();

        // (Receive idTokenString by HTTPS POST)

        GoogleIdToken idToken = verifier.verify(OAutKey);
        System.out.println(OAutKey);
        if (idToken != null) {
            Payload payload = idToken.getPayload();

            // Print user identifier
            String sub = payload.getSubject();
            System.out.println("User ID: " + sub);

            // Get profile information from payload
            String email = payload.getEmail();
            boolean emailVerified = Boolean.valueOf(payload.getEmailVerified());
            String name = (String) payload.get("name");
            String pictureUrl = (String) payload.get("picture");
            String locale = (String) payload.get("locale");
            String familyName = (String) payload.get("family_name");
            String givenName = (String) payload.get("given_name");
            String username = email;
            // test
            String hashedSessionkey = Hashing.sha256().hashString(email, StandardCharsets.UTF_8).toString();
            String[] userInformation = { sub, email, name, username, pictureUrl, locale, familyName, givenName,
                    hashedSessionkey };
            return userInformation;
            // Use or store profile information
            // ...
        } else {
            System.out.println("Invalid ID token.");
            return null;
        }
    }
}