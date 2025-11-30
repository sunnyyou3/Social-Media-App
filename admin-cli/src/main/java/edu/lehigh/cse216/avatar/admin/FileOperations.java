package xxxx.xxxx.xxxx.admin;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import com.google.api.client.http.AbstractInputStreamContent;
import com.google.api.client.http.ByteArrayContent;
import com.google.api.client.http.FileContent;
import com.google.api.client.http.InputStreamContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.About;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;


//Reference https://o7planning.org/11889/manipulating-files-and-folders-on-google-drive-using-java#a20686322

public class FileOperations {

    // PRIVATE!
    private static File _createGoogleFile(String googleFolderIdParent, String contentType, //
            String customFileName, AbstractInputStreamContent uploadStreamContent) throws IOException {

        File fileMetadata = new File();
        fileMetadata.setName(customFileName);

        List<String> parents = Arrays.asList(googleFolderIdParent);
        fileMetadata.setParents(parents);
        //
        Drive driveService = GoogleDriveUtils.getDriveService();

        File file = driveService.files().create(fileMetadata, uploadStreamContent)
                .setFields("id, webContentLink, webViewLink, parents").execute();

        return file;
    }

    // Create Google File from byte[]
    public static File createGoogleFile(String googleFolderIdParent, String contentType, //
            String customFileName, byte[] uploadData) throws IOException {
        //
        AbstractInputStreamContent uploadStreamContent = new ByteArrayContent(contentType, uploadData);
        //
        return _createGoogleFile(googleFolderIdParent, contentType, customFileName, uploadStreamContent);
    }

    // Create Google File from java.io.File
    public static File createGoogleFile(String googleFolderIdParent, String contentType, //
            String customFileName, java.io.File uploadFile) throws IOException {

        //
        AbstractInputStreamContent uploadStreamContent = new FileContent(contentType, uploadFile);
        //
        return _createGoogleFile(googleFolderIdParent, contentType, customFileName, uploadStreamContent);
    }

    // Create Google File from InputStream
    public static File createGoogleFile(String googleFolderIdParent, String contentType, //
            String customFileName, InputStream inputStream) throws IOException {

        //
        AbstractInputStreamContent uploadStreamContent = new InputStreamContent(contentType, inputStream);
        //
        return _createGoogleFile(googleFolderIdParent, contentType, customFileName, uploadStreamContent);
    }

    public static void Create_File() throws IOException {

        java.io.File uploadFile = new java.io.File("C:\\Users\\xxx\\Downloads\\message.txt");


        // Create Google File:
        File googleFile = createGoogleFile(null, "text/plain", "Admin_Test2", uploadFile);

        System.out.println("Created Google file!");
        System.out.println("WebContentLink: " + googleFile.getWebContentLink() );
        System.out.println("WebViewLink: " + googleFile.getWebViewLink() );

        System.out.println("Done!");
    }

    public static int Show_files() throws IOException, GeneralSecurityException {
        int size = 0;
        Drive driveService = GoogleDriveUtils.getDriveService();

        String query = " name contains '"  + "' " //
        + " and mimeType != 'application/vnd.google-apps.folder' ";

        // Print the names and IDs for up to 10 files.
        FileList result = driveService.files().list().setQ(query).setPageSize(100).setFields("nextPageToken, files( id, name, owners, modifiedTime, createdTime)").execute();
        List<File> files = result.getFiles();
        if (files == null || files.isEmpty()) {
            System.out.println("No files found.");
        } else {
            System.out.println("Files:");
            System.out.printf("%-5s\t%-20s\t%-17s\t%-30s\t%-30s\t%s\n", "Index","File Name" ,"Username/Owner", "Last Modified", "Date Created", "File ID");
            System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------");
            size = files.size();
            Collections.sort(files, new Comparator<File>() {
                public int compare(File o1, File o2) {
                    return (new Date(o1.getModifiedTime().getValue())).compareTo((new Date(o2.getModifiedTime().getValue())));
                }
              });

              
              int index = 0;
            for (File file : files) {
                Date LastModifieDate = new Date(file.getModifiedTime().getValue());
                Date CreatedDate = new Date(file.getCreatedTime().getValue()); 
                System.out.printf("[%-5s]\t%-20s\t%17.17s\t%-30s\t%-30s\t%s\n", index,file.getName(),file.getOwners().get(0).getDisplayName(), LastModifieDate,  CreatedDate, file.getId());
                index++;
            }
            try {
                About about = driveService.about().get().setFields("user, storageQuota").execute();
                System.out.println("\nUsed quota : " + about.getStorageQuota().getUsage()/1073741824 + "(gb) of " + about.getStorageQuota().getLimit()/1073741824.0 + "(gb)\n");
              } catch (IOException e) {
                System.out.println("Get quota error: " + e);
              }
        }
        return size;
    }


    public static void Delete_LeastUsed() throws IOException, GeneralSecurityException {

        Drive driveService = GoogleDriveUtils.getDriveService();


        String query = " name contains '"  + "' " //
        + " and mimeType != 'application/vnd.google-apps.folder' ";

        // Print the names and IDs for up to 10 files.
        FileList result = driveService.files().list().setQ(query).setPageSize(100).setFields("nextPageToken, files( id, name, owners, modifiedTime, createdTime)").execute();
        List<File> files = result.getFiles();
        if (files == null || files.isEmpty()) {
            System.out.println("No files found.");
        } else {
            Collections.sort(files, new Comparator<File>() {
                public int compare(File o1, File o2) {
                    return (new Date(o1.getModifiedTime().getValue())).compareTo((new Date(o2.getModifiedTime().getValue())));
                }
              });

              System.out.println("Attempting to Delete:\n");
              System.out.printf("%-20s\t%17.17s\t%s\n", "File Name" ,"Username/Owner", "File ID");
              System.out.printf("%-20s\t%17.17s\t%s\n\n", files.get(0).getName(),files.get(0).getOwners().get(0).getDisplayName(), files.get(0).getId());


              driveService.files().delete(files.get(0).getId()).execute();
              System.out.println("File has been Deleted! \n");


        }
    }

    public static void Delete_FileBySelection(int index) throws IOException, GeneralSecurityException {

        Drive driveService = GoogleDriveUtils.getDriveService();


        String query = " name contains '"  + "' " //
        + " and mimeType != 'application/vnd.google-apps.folder' ";

        // Print the names and IDs for up to 10 files.
        FileList result = driveService.files().list().setQ(query).setPageSize(100).setFields("nextPageToken, files( id, name, owners, modifiedTime, createdTime)").execute();
        List<File> files = result.getFiles();
        if (files == null || files.isEmpty()) {
            System.out.println("No files found.");
        } else {
            Collections.sort(files, new Comparator<File>() {
                public int compare(File o1, File o2) {
                    return (new Date(o1.getModifiedTime().getValue())).compareTo((new Date(o2.getModifiedTime().getValue())));
                }
              });

              System.out.println("Attempting to Delete:\n");
              System.out.printf("%-20s\t%17.17s\t%s\n", "File Name" ,"Username/Owner", "File ID");
              System.out.printf("%-20s\t%17.17s\t%s\n\n", files.get(index).getName(),files.get(index).getOwners().get(0).getDisplayName(),files.get(index).getId());


              driveService.files().delete(files.get(index).getId()).execute();
              System.out.println("File has been Deleted! \n");


        }
    }


    
}