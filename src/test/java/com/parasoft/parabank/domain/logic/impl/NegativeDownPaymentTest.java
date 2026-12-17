package com.parasoft.parabank.domain.logic.impl;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import com.parasoft.parabank.domain.LoanRequest;
import com.parasoft.parabank.domain.LoanResponse;
import com.parasoft.parabank.domain.logic.AdminManager;
import com.parasoft.parabank.domain.util.LoanRequestFactory;

/**
 * DEF-06: a negative down payment must never be approved.
 */
public class NegativeDownPaymentTest {

    private AvailableFundsLoanProcessor processor;

    @Before
    public void setUp() {
        final AdminManager adminManager = mock(AdminManager.class);
        when(adminManager.getParameter("loanProcessorThreshold")).thenReturn("20");
        processor = new AvailableFundsLoanProcessor();
        processor.setAdminManager(adminManager);
    }

    @Test
    public void negativeDownPaymentIsDenied() {
        // available funds 1000, down payment -100, loan 1000
        final LoanRequest request = LoanRequestFactory.create(1000, -100, 1000);
        final LoanResponse response = processor.requestLoan(request);
        assertFalse("A negative down payment must not be approved (DEF-06)", response.isApproved());
    }
}