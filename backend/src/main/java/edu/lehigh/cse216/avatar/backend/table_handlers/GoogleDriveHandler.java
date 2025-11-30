package xxxx.xxxx.xxxx.backend.table_handlers;


import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.FileContent; //fileconent
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
// import com.google.api.services.drive.model.FileList;
import com.google.api.services.drive.model.FileList;

import org.apache.commons.io.FileUtils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/* class to demonstarte use of Drive files list API */
public class GoogleDriveHandler {
    /** Application name. */
    private static final String APPLICATION_NAME = "xxxx-xxxx13";
    /** Global instance of the JSON factory. */
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    /** Directory to store authorization tokens for this application. */
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    /**
     * Global instance of the scopes required by this quickstart.
     * If modifying these scopes, delete your previously saved tokens/ folder.
     */
    
    private static final List<String> SCOPES = Arrays.asList(new String[] {DriveScopes.DRIVE_FILE}); //DriveScopes.DRIVE_METADATA_READONLY, 
    private static final String CREDENTIALS_FILE_PATH = "/credentials.json";
    //private static final String CREDENTIALS_FILE_PATH = "src\\main\\resources\\credentials.json";
    //  private static final String CREDENTIALS_FILE_PATH = System.getProperty("user.dir") + "\\credentials";
   
    
    
    /**
     * Creates an authorized Credential object.
     * @param HTTP_TRANSPORT The network HTTP Transport.
     * @return An authorized Credential object.
     * @throws IOException If the credentials.json file cannot be found.
     */
    private static Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
        // // Load client secrets.
        InputStream in = GoogleDriveHandler.class.getClass().getResourceAsStream(CREDENTIALS_FILE_PATH);
        if (in == null) {
            System.out.println("");
            throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
        }
        System.out.println("216 sucks");
        GoogleCredential credential = GoogleCredential.fromStream(in)
            .createScoped(SCOPES);
        System.out.println(credential);
        return credential;

    }

    public static Drive GetService() throws GeneralSecurityException, IOException{
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        Drive service = new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
                .setApplicationName(APPLICATION_NAME)
                .build();
        return service;
    }

    public static String FileUpload(String name, byte[] rawfile, String type) throws GeneralSecurityException, IOException{
        Drive service = GetService();
        File fileMetadata = new File();
  
        // fileMetadata.setName("My Report"); 
        fileMetadata.setName(name);
        fileMetadata.setParents(Collections.singletonList("1FhKclk86PNnfrVww8L-a9BIeukR9_eSe"));
      
        // fileMetadata.setParents(Collections.singletonList("1truhYO5PC3Ny4GH-i0gzr-X6o0gUMVbL"));
       // java.io.File filePath = new java.io.File("files/report.csv");
        java.io.File fileData = new java.io.File(name); //putting in the file 
        //Write file to data on the file 
        // Byte[] fileContent = Base64.decodeBase64(rawfile);
        //FileContent mediaContent = new FileContent("text.cvs", fileData);
        FileContent mediaContent = new FileContent(name+"/"+type, fileData);
        //File utils to convert 
        //FilesUtils.write(pick one the things) 
        FileUtils.writeByteArrayToFile(fileData, rawfile);
        File file = service.files().create(fileMetadata, mediaContent)
        .setFields("id")
        .execute();
        System.out.println("File ID: " + file.getId());
        System.out.println(file);
        return ("https://drive.google.com/open?id="+file.getId());
    }

}