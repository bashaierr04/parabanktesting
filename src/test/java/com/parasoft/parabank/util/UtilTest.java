package com.parasoft.parabank.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import com.parasoft.parabank.test.util.AbstractParaBankTest;
import org.mockito.Mockito;

import jakarta.servlet.http.HttpSession;

import com.parasoft.parabank.domain.Customer;
import com.parasoft.parabank.web.UserSession;
import java.io.File;
import java.io.IOException;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
/**
 * @req PAR-44
 *
 */
public class UtilTest extends AbstractParaBankTest {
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

@Rule
public TemporaryFolder temporaryFolder = new TemporaryFolder();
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
    Mockito.when(resource.getFile()).thenThrow(new IOException("Test exception"));

    String result = Util.getCurrentPath(context);

    assertEquals(new File(".").getCanonicalPath(), result);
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
public void testGetPortReturnsMinusOneWhenTomcatIsNotAvailable() {
    int result = Util.getPort();

    assertEquals(-1, result);
}
@Test
public void testIsEmptyObjectWithNull() {
    Object value = null;
    assertTrue(Util.isEmpty(value));
}

@Test
public void testIsEmptyObjectWithEmptyString() {
    Object value = "";
    assertTrue(Util.isEmpty(value));
}

@Test
public void testIsEmptyObjectWithNonEmptyString() {
    Object value = "ParaBank";
    assertFalse(Util.isEmpty(value));
}

@Test
public void testIsEmptyObjectWithNonStringObject() {
    Object value = new Object();
    assertFalse(Util.isEmpty(value));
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
}
