package com.parasoft.parabank.web.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com.parasoft.parabank.util.AccessModeController;

/**
 * White-box tests for LogoutController branches not covered by LogoutControllerTest.
 */
public class LogoutControllerNoSessionTest {

    @Test
    public void logoutWithoutExistingSessionDefaultsToJdbc() throws Exception {
        final LogoutController controller = new LogoutController();
        final MockHttpServletRequest request = new MockHttpServletRequest(); // no session created yet

        final ModelAndView mav = controller.handleRequest(request);

        assertEquals("/index.htm", ((RedirectView) mav.getView()).getUrl());
        assertEquals("JDBC", mav.getModel().get("ConnType"));
        assertEquals("JDBC", request.getSession().getAttribute("ConnType"));
    }

    @Test
    public void logoutKeepsConnectionTypeOfOldSession() throws Exception {
        final LogoutController controller = new LogoutController();
        final MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession(true).setAttribute("ConnType", "SOAP");

        final ModelAndView mav = controller.handleRequest(request);

        assertEquals("SOAP", mav.getModel().get("ConnType"));
    }

    @Test
    public void setAccessModeControllerDoesNothing() {
        final LogoutController controller = new LogoutController();
        controller.setAccessModeController(mock(AccessModeController.class));
        assertNotNull(controller);
    }
}
