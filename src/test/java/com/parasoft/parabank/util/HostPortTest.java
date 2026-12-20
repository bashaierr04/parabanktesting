
package com.parasoft.parabank.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HostPortTest {

    @Test
    public void testConstructorWithHostAndPort() {
        HostPort hostPort = new HostPort("localhost", 8080);

        assertEquals("localhost", hostPort.getHost());
        assertEquals(8080, hostPort.getPort());
    }

    @Test
    public void testDefaultConstructor() {
        HostPort hostPort = new HostPort();

        assertEquals(null, hostPort.getHost());
        assertEquals(0, hostPort.getPort());
    }

    @Test
    public void testIsHostSetWhenHostExists() {
        HostPort hostPort = new HostPort("localhost", 8080);

        assertTrue(hostPort.isHostSet());
    }

    @Test
    public void testIsHostSetWhenHostIsNull() {
        HostPort hostPort = new HostPort();

        assertFalse(hostPort.isHostSet());
    }

    @Test
    public void testIsHostSetWhenHostIsEmpty() {
        HostPort hostPort = new HostPort("", 8080);

        assertFalse(hostPort.isHostSet());
    }

    @Test
    public void testIsPortSetWhenPortIsValid() {
        HostPort hostPort = new HostPort("localhost", 8080);

        assertTrue(hostPort.isPortSet());
    }

    @Test
    public void testIsPortSetWhenPortIsZero() {
        HostPort hostPort = new HostPort("localhost", 0);

        assertFalse(hostPort.isPortSet());
    }

    @Test
    public void testIsPortSetWhenPortIsOne() {
        HostPort hostPort = new HostPort("localhost", 1);

        assertFalse(hostPort.isPortSet());
    }

    @Test
    public void testToStringWithHostAndPort() {
        HostPort hostPort = new HostPort("localhost", 8080);

        assertEquals("localhost:8080", hostPort.toString());
    }

    @Test
    public void testToStringUsesDefaultHostAndPort() {
        HostPort hostPort = new HostPort();

        assertEquals("localhost:8080", hostPort.toString());
    }

    @Test
    public void testToStringWithHostAndDefaultPort() {
        HostPort hostPort = new HostPort("example.com", 0);

        assertEquals("example.com:8080", hostPort.toString());
    }

    @Test
    public void testToStringWithDefaultHostAndValidPort() {
        HostPort hostPort = new HostPort(null, 9090);

        assertEquals("localhost:9090", hostPort.toString());
    }
}

