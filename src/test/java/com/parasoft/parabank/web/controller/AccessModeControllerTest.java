package com.parasoft.parabank.web.controller;
import com.parasoft.parabank.util.AccessModeController;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.io.UnsupportedEncodingException;

import org.junit.Before;
import org.junit.Test;

public class AccessModeControllerTest {

    private AccessModeController controller;

    @Before
    public void setUp() {
        controller = new AccessModeController();
    }

    // Test 1: Verify that a normal parameter is appended with &
    @Test
    public void testAppendQueryParamAddsAmpersand()
            throws UnsupportedEncodingException {

        StringBuilder sb = new StringBuilder();

        controller.appendQueryParam(sb, "name", "John");

        assertEquals("name=John&", sb.toString());
    }

    // Test 2: Verify that the last parameter does not end with &
    @Test
    public void testAppendQueryParamLastParameter()
            throws UnsupportedEncodingException {

        StringBuilder sb = new StringBuilder();

        controller.appendQueryParam(sb, "name", "John", true);

        assertEquals("name=John", sb.toString());
    }

    // Test 3: Verify that special characters are URL encoded
    @Test
    public void testAppendQueryParamEncodesSpecialCharacters()
            throws UnsupportedEncodingException {

        StringBuilder sb = new StringBuilder();

        controller.appendQueryParam(sb, "city", "New York & Co");

        assertEquals("city=New+York+%26+Co&", sb.toString());
    }

    // Test 4: Verify that an empty value is handled correctly
    @Test
    public void testAppendQueryParamWithEmptyValue()
            throws UnsupportedEncodingException {

        StringBuilder sb = new StringBuilder();

        controller.appendQueryParam(sb, "name", "");

        assertEquals("name=&", sb.toString());
    }

    // Test 5: Verify that the method appends to existing parameters
    @Test
    public void testAppendQueryParamToExistingQuery()
            throws UnsupportedEncodingException {

        StringBuilder sb = new StringBuilder("name=John&");

        controller.appendQueryParam(sb, "city", "Amman", true);

        assertEquals("name=John&city=Amman", sb.toString());
    }

    // Test 6: Verify that the method returns the same StringBuilder
    @Test
    public void testAppendQueryParamReturnsSameStringBuilder()
            throws UnsupportedEncodingException {

        StringBuilder sb = new StringBuilder();

        StringBuilder result =
                controller.appendQueryParam(sb, "name", "John");

        assertSame(sb, result);
    }
}
