
package com.parasoft.parabank.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;

import javax.management.MBeanServer;
import javax.management.MBeanServerFactory;
import javax.management.ObjectName;

import jakarta.servlet.http.HttpSession;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;

import com.parasoft.parabank.domain.Customer;
import com.parasoft.parabank.test.util.AbstractParaBankTest;
import com.parasoft.parabank.web.UserSession;

public class UtilTest extends AbstractParaBankTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void testEmpty() {
        assertTrue(Util.isEmpty(null));
        assertTrue(Util.isEmpty(""));
        assertFalse(Util.isEmpty("s"));
    }

    @Test
    public void testEquals() {
        assertTrue(Util.equals(null, null));
        assertFalse(Util.equals("foo", null));
        assertFalse(Util.equals(null, "bar"));
        assertFalse(Util.equals("foo", "bar"));
        assertTrue(Util.equals("foo", "foo"));
    }

    @Test
    public void testIsLoggedInWhenUserSessionIsNull() {
        HttpSession session = Mockito.mock(HttpSession.class);
        assertFalse(Util.isLoggedIn(session, "john", "1234"));
    }

    @Test
    public void testIsLoggedInWhenCustomerIsNull() {
        HttpSession session = Mockito.mock(HttpSession.class);
        UserSession userSession = new UserSession(null);

        Mockito.when(session.getAttribute(Constants.USERSESSION))
                .thenReturn(userSession);

        assertFalse(Util.isLoggedIn(session, "john", "1234"));
    }

    @Test
    public void testIsLoggedInWhenCustomerIdIsInvalid() {
        HttpSession session = Mockito.mock(HttpSession.class);
        Customer customer = Mockito.mock(Customer.class);

        Mockito.when(customer.getId()).thenReturn(0);

        UserSession userSession = new UserSession(customer);
        Mockito.when(session.getAttribute(Constants.USERSESSION))
                .thenReturn(userSession);

        assertFalse(Util.isLoggedIn(session, "john", "1234"));
    }

    @Test
    public void testIsLoggedInWithCorrectCredentials() {
        HttpSession session = Mockito.mock(HttpSession.class);
        Customer customer = Mockito.mock(Customer.class);

        Mockito.when(customer.getId()).thenReturn(1);
        Mockito.when(customer.getUsername()).thenReturn("john");
        Mockito.when(customer.getPassword()).thenReturn("1234");

        UserSession userSession = new UserSession(customer);
        Mockito.when(session.getAttribute(Constants.USERSESSION))
                .thenReturn(userSession);

        assertTrue(Util.isLoggedIn(session, "john", "1234"));
    }

    @Test
    public void testIsLoggedInWithIncorrectPassword() {
        HttpSession session = Mockito.mock(HttpSession.class);
        Customer customer = Mockito.mock(Customer.class);

        Mockito.when(customer.getId()).thenReturn(1);
        Mockito.when(customer.getUsername()).thenReturn("john");
        Mockito.when(customer.getPassword()).thenReturn("1234");

        UserSession userSession = new UserSession(customer);
        Mockito.when(session.getAttribute(Constants.USERSESSION))
                .thenReturn(userSession);

        assertFalse(Util.isLoggedIn(session, "john", "wrong"));
    }

    @Test
    public void testIsLoggedInWithIncorrectUsername() {
        HttpSession session = Mockito.mock(HttpSession.class);
        Customer customer = Mockito.mock(Customer.class);

        Mockito.when(customer.getId()).thenReturn(1);
        Mockito.when(customer.getUsername()).thenReturn("john");
        Mockito.when(customer.getPassword()).thenReturn("1234");

        UserSession userSession = new UserSession(customer);
        Mockito.when(session.getAttribute(Constants.USERSESSION))
                .thenReturn(userSession);

        assertFalse(Util.isLoggedIn(session, "wrong", "1234"));
    }

    @Test
    public void testPrepareFolderCreatesDirectory() throws IOException {
        File folder = temporaryFolder.newFolder("testFolder");
        folder.delete();

        Util.prepareFolder(folder.getAbsolutePath());

        assertTrue(folder.exists());
        assertTrue(folder.isDirectory());
    }

    @Test
    public void testPrepareFolderWhenFileExists() throws IOException {
        File file = temporaryFolder.newFile("testFile");

        Util.prepareFolder(file.getAbsolutePath());

        assertTrue(file.exists());
        assertTrue(file.isDirectory());
    }

    @Test
    public void testPrepareFolderWhenDirectoryAlreadyExists() throws IOException {
        File folder = temporaryFolder.newFolder("existingFolder");

        Util.prepareFolder(folder.getAbsolutePath());

        assertTrue(folder.exists());
        assertTrue(folder.isDirectory());
    }

    @Test
    public void testGetCurrentPathWhenResourceIsAvailable() throws IOException {
        ApplicationContext context = Mockito.mock(ApplicationContext.class);
        Resource resource = Mockito.mock(Resource.class);

        File expectedDirectory = temporaryFolder.getRoot();

        Mockito.when(context.getResource(".")).thenReturn(resource);
        Mockito.when(resource.getFile()).thenReturn(expectedDirectory);

        String result = Util.getCurrentPath(context);

        assertEquals(expectedDirectory.getCanonicalPath(), result);
    }

    @Test
    public void testGetCurrentPathWhenResourceThrowsIOException() throws IOException {
        ApplicationContext context = Mockito.mock(ApplicationContext.class);
        Resource resource = Mockito.mock(Resource.class);

        Mockito.when(context.getResource(".")).thenReturn(resource);
        Mockito.when(resource.getFile())
                .thenThrow(new IOException("Test exception"));

        String result = Util.getCurrentPath(context);

        assertEquals(new File(".").getCanonicalPath(), result);
    }

    @Test
    public void testGetPortReturnsMinusOneWhenTomcatIsNotAvailable() {
        assertEquals(-1, Util.getPort());
    }

    @Test
    public void testIsEmptyObjectWithNull() {
        assertTrue(Util.isEmpty((Object) null));
    }

    @Test
    public void testIsEmptyObjectWithEmptyString() {
        assertTrue(Util.isEmpty((Object) ""));
    }

    @Test
    public void testIsEmptyObjectWithNonEmptyString() {
        assertFalse(Util.isEmpty((Object) "ParaBank"));
    }

    @Test
    public void testIsEmptyObjectWithNonStringObject() {
        assertFalse(Util.isEmpty(new Object()));
    }

    @Test
    public void testGetHostPortReturnsHostPortObject() {
        HostPort result = Util.getHostPort();

        assertNotNull(result);
        assertNotNull(result.getHost());
        assertFalse(result.getHost().isEmpty());
    }

    @Test
    public void testGetHostPortStringReturnsValidString() {
        String result = Util.getHostPortString();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.contains(":"));
    }

    @Test
    public void testGetPortWhenNoMBeanServersExist() {
        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(null);

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetPortWhenMBeanServerListIsEmpty() {
        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(new ArrayList<>());

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetPortWhenObjectIsNotMBeanServer() {
        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            ArrayList<Object> servers = new ArrayList<>();
            servers.add(new Object());

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(servers);

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetPortWhenManagedResourceIsNull() throws Exception {
        MBeanServer server = Mockito.mock(MBeanServer.class);

        Mockito.when(server.getAttribute(
                Mockito.any(ObjectName.class),
                Mockito.eq("managedResource")))
                .thenReturn(null);

        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(singleServer(server));

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetPortWhenServerHasNoServices() throws Exception {
        MBeanServer server = mockServer(new FakeServer());

        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(singleServer(server));

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetPortWhenServiceHasNoConnectors() throws Exception {
        FakeServer fakeServer = new FakeServer(new FakeService());
        MBeanServer server = mockServer(fakeServer);

        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(singleServer(server));

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetPortWhenProtocolIsNotSupported() throws Exception {
        FakeServer fakeServer = new FakeServer(
                new FakeService(
                        new FakeConnector(new UnsupportedProtocol(), 8081)));

        MBeanServer server = mockServer(fakeServer);

        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(singleServer(server));

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetPortReturnsHttpConnectorPort() throws Exception {
        FakeServer fakeServer = new FakeServer(
                new FakeService(
                        new FakeConnector(new Http11NioProtocol(), 8081)));

        MBeanServer server = mockServer(fakeServer);

        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(singleServer(server));

            assertEquals(8081, Util.getPort());
        }
    }

    @Test
    public void testGetPortWhenConnectorPortIsNotInteger() throws Exception {
        FakeServer fakeServer = new FakeServer(
                new FakeService(
                        new FakeConnector(new Http11NioProtocol(), "8081")));

        MBeanServer server = mockServer(fakeServer);

        try (MockedStatic<MBeanServerFactory> mocked =
                Mockito.mockStatic(MBeanServerFactory.class)) {

            mocked.when(() -> MBeanServerFactory.findMBeanServer(null))
                    .thenReturn(singleServer(server));

            assertEquals(-1, Util.getPort());
        }
    }

    @Test
    public void testGetHostPortUsesLoopbackWhenLocalHostFails()
            throws Exception {

        InetAddress loopback = InetAddress.getLoopbackAddress();
        String expectedHost = loopback.getHostName();

        try (MockedStatic<InetAddress> mocked =
                Mockito.mockStatic(InetAddress.class)) {

            mocked.when(InetAddress::getLocalHost)
                    .thenThrow(new UnknownHostException("Test exception"));

            mocked.when(InetAddress::getLoopbackAddress)
                    .thenReturn(loopback);

            HostPort result = Util.getHostPort();

            assertNotNull(result);
            assertEquals(expectedHost, result.getHost());
        }
    }

    private MBeanServer mockServer(Object managedResource)
            throws Exception {

        MBeanServer server = Mockito.mock(MBeanServer.class);

        Mockito.when(server.getAttribute(
                Mockito.any(ObjectName.class),
                Mockito.eq("managedResource")))
                .thenReturn(managedResource);

        return server;
    }

    private ArrayList<Object> singleServer(MBeanServer server) {
        ArrayList<Object> servers = new ArrayList<>();
        servers.add(server);
        return servers;
    }

    public static class FakeServer {
        private final Object[] services;

        public FakeServer(Object... services) {
            this.services = services;
        }

        public Object[] findServices() {
            return services;
        }
    }

    public static class FakeService {
        private final Object[] connectors;

        public FakeService(Object... connectors) {
            this.connectors = connectors;
        }

        public Object[] findConnectors() {
            return connectors;
        }
    }

    public static class FakeConnector {
        private final Object protocolHandler;
        private final Object port;

        public FakeConnector(Object protocolHandler, Object port) {
            this.protocolHandler = protocolHandler;
            this.port = port;
        }

        public Object getProtocolHandler() {
            return protocolHandler;
        }

        public Object getPort() {
            return port;
        }
    }

    public static class Http11NioProtocol {
    }

    public static class UnsupportedProtocol {
    }
}
