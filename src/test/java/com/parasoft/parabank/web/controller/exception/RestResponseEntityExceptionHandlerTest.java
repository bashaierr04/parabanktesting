package com.parasoft.parabank.web.controller.exception;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import org.junit.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

public class RestResponseEntityExceptionHandlerTest {

    @Test
    public void authenticationError_returns401WithJsonAndAuthHeaders() {
        RestResponseEntityExceptionHandler handler = new RestResponseEntityExceptionHandler();
        AuthenticationException ex = new AuthenticationException("Please log in first");
        WebRequest request = mock(WebRequest.class);

        ResponseEntity<Object> response = handler.handleAuthenticationError(ex, request);

        assertEquals(401, response.getStatusCode().value());
        assertEquals("Basic", response.getHeaders().getFirst("WWW-Authenticate"));
        assertEquals("-1", response.getHeaders().getFirst("Expires"));
        assertEquals("application/json; charset=utf-8", response.getHeaders().getFirst("Content-Type"));
        assertNotNull(response.getBody());
    }
}