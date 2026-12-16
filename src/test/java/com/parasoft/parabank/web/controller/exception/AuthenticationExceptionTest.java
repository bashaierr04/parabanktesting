package com.parasoft.parabank.web.controller.exception;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AuthenticationExceptionTest {

    @Test
    public void messageBody_containsMessageAnd401Status() {
        AuthenticationException ex = new AuthenticationException("Please log in first");
        Object body = ex.getMessageBody();
        assertTrue(body instanceof AuthenticationException.MessageBody);
        AuthenticationException.MessageBody messageBody = (AuthenticationException.MessageBody) body;
        assertEquals("Please log in first", messageBody.getMessage());
        assertEquals(401, messageBody.getStatus());
    }
}
