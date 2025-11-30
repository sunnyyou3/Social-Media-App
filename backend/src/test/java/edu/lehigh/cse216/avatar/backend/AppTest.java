package xxxx.xxxx.xxxx.backend;

import java.io.IOException;
import java.sql.SQLException;

import xxxx.xxxx.xxxx.backend.connection_utils.SimpleIdeaRequest;
import xxxx.xxxx.xxxx.backend.connection_utils.SimpleOAuthRequest;
import xxxx.xxxx.xxxx.backend.table_handlers.BuzzUserTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.DMUsersHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.DirectMessageHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.IdeasTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.LikesTableHandler;
import xxxx.xxxx.xxxx.backend.table_handlers.OAuthHandler;
import xxxx.xxxx.xxxx.backend.utils.DatabaseUtils;
import xxxx.xxxx.xxxx.backend.utils.TestingStringUtils;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

//MEMCACHIER
import net.rubyeye.xmemcached.MemcachedClient;
import net.rubyeye.xmemcached.MemcachedClientBuilder;
import net.rubyeye.xmemcached.XMemcachedClientBuilder;
import net.rubyeye.xmemcached.auth.AuthInfo;
import net.rubyeye.xmemcached.command.BinaryCommandFactory;
import net.rubyeye.xmemcached.exception.MemcachedException;
import net.rubyeye.xmemcached.utils.AddrUtil;

import java.lang.InterruptedException;
import java.net.InetSocketAddress;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.concurrent.TimeoutException;

/**
 * Unit test for xxxx backend
 */
public class AppTest
        extends TestCase {
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public AppTest(String testName) {
        super(testName);
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite() {
        return new TestSuite(AppTest.class);
    }

    /**
     * Rigourous Test :-)
     */
    public void testRouteSetup() {
        String databaseUrl = TestingStringUtils.DATABASE_URL;

        Database mDatabase = Database.getDatabase(databaseUrl);
        assert (mDatabase != null);

        // Attempt to set up handlers for tables of interest
        try {
            mDatabase.mIdeasTableHandler = new IdeasTableHandler(mDatabase.mConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            mDatabase.disconnect();
            fail("Unable to set up routes for ideas table!");
        }

        try {
            mDatabase.mBuzzUserTableHandler = new BuzzUserTableHandler(mDatabase.mConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            mDatabase.disconnect();
            fail("Unable to set up routes for buzzusers table!");
        }

        try {
            mDatabase.mLikesTableHandler = new LikesTableHandler(mDatabase.mConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            mDatabase.disconnect();
            fail("Unable to set up routes for likes table!");
        }

        try {
            mDatabase.mDMUsersHandler = new DMUsersHandler(mDatabase.mConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            mDatabase.disconnect();
            fail("Unable to set up routes for DMUSER table!");
        }

        try {
            mDatabase.mDirectMessageHandler = new DirectMessageHandler(mDatabase.mConnection);
        } catch (SQLException e) {
            e.printStackTrace();
            mDatabase.disconnect();
            fail("Unable to set up routes for DirectMessage table!");
        }

        // TODO: It would be awesome if we added some tests that mimic requests
        // to each route and verified the responses
    }

    public void testCaching() {
        String databaseUrl = TestingStringUtils.DATABASE_URL;

        Database mDatabase = Database.getDatabase(databaseUrl);
        assert (mDatabase != null);

        List<InetSocketAddress> servers = AddrUtil.getAddresses(TestingStringUtils.MEMCACHIER_SERVERS);
        AuthInfo authInfo = AuthInfo.plain(TestingStringUtils.MEMCACHIER_USERNAME,
                TestingStringUtils.MEMCACHIER_PASSWORD);

        MemcachedClientBuilder builder = new XMemcachedClientBuilder(servers);

        // Configure SASL auth for each server
        for (InetSocketAddress server : servers) {
            builder.addAuthInfo(server, authInfo);
        }

        // Use binary protocol
        builder.setCommandFactory(new BinaryCommandFactory());
        // Connection timeout in milliseconds (default: )
        builder.setConnectTimeout(1000);
        // Reconnect to servers (default: true)
        builder.setEnableHealSession(true);
        // Delay until reconnect attempt in milliseconds (default: 2000)
        builder.setHealSessionInterval(2000);

        try {
            MemcachedClient mc = builder.build();
            String sessionkey = "yeknoissesekaf";
            String username = "test user";
            try {
                mc.set(sessionkey, 0, username);
                String cachedUsername = mc.get(sessionkey);
                assertTrue(cachedUsername != null);
            } catch (TimeoutException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (MemcachedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } catch (IOException ioe) {
            System.err.println("Couldn't create a connection to MemCachier: " +
                    ioe.getMessage());
        }

    }

}
