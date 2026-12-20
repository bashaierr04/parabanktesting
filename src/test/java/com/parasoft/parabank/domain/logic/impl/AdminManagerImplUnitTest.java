package com.parasoft.parabank.domain.logic.impl;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jms.listener.AbstractJmsListeningContainer;

import com.parasoft.parabank.dao.AdminDao;

public class AdminManagerImplUnitTest {

    private AdminManagerImpl adminManager;
    private AdminDao adminDao;
    private AbstractJmsListeningContainer jmsListener;

    @Before
    public void setUp() {
        adminDao = mock(AdminDao.class);
        jmsListener = mock(AbstractJmsListeningContainer.class);

        adminManager = new AdminManagerImpl();
        adminManager.setAdminDao(adminDao);
        adminManager.setJmsListener(jmsListener);
    }

    @Test
    public void testGetParameterReturnsNullWhenDaoThrowsException() {
        when(adminDao.getParameter("invalid"))
                .thenThrow(new DataAccessResourceFailureException("Database error"));

        String result = adminManager.getParameter("invalid");

        assertNull(result);
        verify(adminDao).getParameter("invalid");
    }

    @Test
    public void testIsJmsListenerRunningReturnsTrue() {
        when(jmsListener.isRunning()).thenReturn(true);

        assertTrue(adminManager.isJmsListenerRunning());

        verify(jmsListener).isRunning();
    }

    @Test
    public void testIsJmsListenerRunningReturnsFalse() {
        when(jmsListener.isRunning()).thenReturn(false);

        assertFalse(adminManager.isJmsListenerRunning());

        verify(jmsListener).isRunning();
    }
}
