package com.parasoft.parabank.domain.logic.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.Test;

import com.parasoft.parabank.domain.LoanRequest;
import com.parasoft.parabank.domain.LoanResponse;
import com.parasoft.parabank.domain.logic.AdminManager;
import com.parasoft.parabank.domain.logic.LoanProvider;

public class ConfigurableLoanProviderTest {

    @Test
    public void accessorsReturnWhatWasSet() {
        final ConfigurableLoanProvider provider = new ConfigurableLoanProvider();
        final AdminManager admin = mock(AdminManager.class);
        final Map<String, LoanProvider> map = Map.of("jms", mock(LoanProvider.class));

        provider.setAdminManager(admin);
        provider.setLoanProviders(map);
        provider.setParameter("loanProvider");

        assertSame(admin, provider.getAdminManager());
        assertSame(map, provider.getLoanProviders());
        assertEquals("loanProvider", provider.getParameter());
        assertEquals(map.keySet(), provider.getProviderNames());
    }

    @Test
    public void requestLoanDelegatesToProviderChosenByParameter() {
        final ConfigurableLoanProvider provider = new ConfigurableLoanProvider();
        final AdminManager admin = mock(AdminManager.class);
        final LoanProvider jms = mock(LoanProvider.class);
        final LoanProvider ws = mock(LoanProvider.class);
        final LoanRequest request = new LoanRequest();
        final LoanResponse response = new LoanResponse();

        provider.setAdminManager(admin);
        provider.setLoanProviders(Map.of("jms", jms, "ws", ws));
        provider.setParameter("loanProvider");
        when(admin.getParameter("loanProvider")).thenReturn("ws");
        when(ws.requestLoan(request)).thenReturn(response);

        assertSame(response, provider.requestLoan(request));
    }
}