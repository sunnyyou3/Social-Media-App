package xxxx.xxxx.xxxx.admin;

import xxxx.xxxx.xxxx.admin.Database.RowDatad;
import xxxx.xxxx.xxxx.admin.Database.RowDatai;
import xxxx.xxxx.xxxx.admin.Database.RowDatal;
import xxxx.xxxx.xxxx.admin.Database.RowDatac;
import xxxx.xxxx.xxxx.admin.Database.RowDatar;
import xxxx.xxxx.xxxx.admin.Database.RowDatau;


import java.io.IOException;
import java.security.GeneralSecurityException;

import com.google.api.services.drive.model.File;

import xxxx.xxxx.xxxx.admin.Database.RowData;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

/**
 * Unit test for simple App.
 */
public class AppTest 
    extends TestCase
{
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public AppTest( String testName )
    {
        super( testName );
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite()
    {
        return new TestSuite( AppTest.class );
    }
    
    //Test RowDatai for idea table
    public void testRowDatai(){
        int id = 17;
        String username = "Test username";
        String description = "Test description";
        String link = "google.com";
        RowDatai i = new RowDatai(id,username,description, link);
        assertTrue(i.lusername.equals(username));
        assertTrue(i.ldescription.equals(description));
        assertTrue(i.lId == id);
    }
 
    //Test RowDatal for like table --changed in phase2 to use integer id from idea
    public void testRowDatal(){
        int idea = 17;
        String username = "Test username";
        RowDatal l = new RowDatal(idea,username);
        assertTrue(l.lidea == idea);
        assertTrue(l.lusername.equals(username));
    }

    //TEST RowDatad for the dislikes table 
    public void testRowDatad(){
        int idea = 17;
        String username = "Test username";
        RowDatad d = new RowDatad(idea,username);
        assertTrue(d.didea == idea);
        assertTrue(d.dusername.equals(username));
    }

    //Test RowDatac for comments table
    public void testRowDatac(){
        int id = 1;
        int ideaID = 17;
        String username = "Test username";
        String description = "Test comment on a post";
        String link = "google.com";
        RowDatac c = new RowDatac(id,ideaID,username,description, link);
        assertTrue(c.cid == id);
        assertTrue(c.cidea == ideaID);
        assertTrue(c.cusername.equals(username));
        assertTrue(c.cdescription.equals(description));
    }

    //Test RowDatar for messages table
    public void testRowDatar(){
        int chatid = 1;
        String sender = "Test sender";
        String message = "Test message in a DM";
        String timestamp = "Test timestamp on a message";
        String link = "google.com";
        RowDatar r = new RowDatar(chatid,sender,message,timestamp, link);
        assertTrue(r.rchatid == chatid);
        assertTrue(r.rsender.equals(sender));
        assertTrue(r.rmessage.equals(message));
        assertTrue(r.rtimestamp.equals(timestamp));
        assertTrue(r.rlink.equals(link));
    }

    //Test RowDatau for dmusers table
    public void testRowDatau(){
        int chatid = 1;
        String username = "Test username";
        String chatName = "Test chatName on a DM";
        RowDatau u = new RowDatau(chatid,username,chatName);
        assertTrue(u.uchatid == chatid);
        assertTrue(u.uusername.equals(username));
        assertTrue(u.uchatName.equals(chatName));
    }

    //Test RowData for changes to the buzzusers table
    public void testRowData(){
        String sub = "supercooluniquesubthatno1wouldeverhave";
        String email = "superc00luniqueemail@lehigh.edu";
        String name = "test name";
        String username = "uniqueUsernAme";
        String pictureURL = "www.sickcoolgnarlyphotoofme";
        String locale = "super secret location";
        String familyName = "superc00l";
        String givenName = "c00lest";
        String sessionKey = "@superc00llehigh.eduuniqueemail";
        RowData b = new RowData(sub,email,name,username,pictureURL,locale,familyName,givenName,sessionKey);
        assertTrue(b.msub.equals(sub));
        assertTrue(b.memail.equals(email));
        assertTrue(b.mname.equals(name));
        assertTrue(b.musername.equals(username));
        assertTrue(b.mpictureURL.equals(pictureURL));
        assertTrue(b.mlocale.equals(locale));
        assertTrue(b.mfamilyName.equals(familyName));
        assertTrue(b.mgivenName.equals(givenName));
    }

    
    public void testDriveAPI() throws IOException, GeneralSecurityException{
        FileOperations.Create_File();
        int size = FileOperations.Show_files();
        FileOperations.Delete_FileBySelection(size-1);

        
    }

}
