package com.parasoft.parabank.domain.logic.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import com.parasoft.parabank.dao.AccountDao;
import com.parasoft.parabank.domain.Account;
import com.parasoft.parabank.domain.Account.AccountType;
import com.parasoft.parabank.domain.LoanRequest;
import com.parasoft.parabank.domain.LoanResponse;
import com.parasoft.parabank.domain.logic.LoanProvider;

/**
 * White-box tests for the branches of BankManagerImpl.requestLoan:
 * LOAN accounts are excluded from available funds, and a denied loan creates no loan account.
 */
public class BankManagerImplRequestLoanTest {

    private BankManagerImpl manager;
    private AccountDao accountDao;
    private LoanProvider loanProvider;

    @Before
    public void setUp() {
        manager = new BankManagerImpl();
        accountDao = mock(AccountDao.class);
        loanProvider = mock(LoanProvider.class);
        manager.setAccountDao(accountDao);
        manager.setLoanProvider(loanProvider);
    }

    private Account account(final AccountType type, final String balance) {
        final Account a = new Account();
        a.setType(type);
        a.setBalance(new BigDecimal(balance));
        return a;
    }

    @Test
    public void loanAccountsAreNotCountedInAvailableFunds() {
        when(accountDao.getAccountsForCustomerId(5)).thenReturn(List.of(
            account(AccountType.CHECKING, "300.00"),
            account(AccountType.LOAN, "5000.00"),
            account(AccountType.SAVINGS, "200.00")));
        final LoanResponse denied = new LoanResponse();
        denied.setApproved(false);
        when(loanProvider.requestLoan(any(LoanRequest.class))).thenReturn(denied);

        manager.requestLoan(5, new BigDecimal("1000.00"), new BigDecimal("100.00"), 1);

        final ArgumentCaptor<LoanRequest> captor = ArgumentCaptor.forClass(LoanRequest.class);
        verify(loanProvider).requestLoan(captor.capture());
        // 300 + 200 only; the 5000 LOAN account must be skipped
        assertEquals(0, new BigDecimal("500.00").compareTo(captor.getValue().getAvailableFunds()));
    }

    @Test
    public void deniedLoanDoesNotCreateLoanAccount() {
        when(accountDao.getAccountsForCustomerId(5)).thenReturn(List.of(account(AccountType.CHECKING, "100.00")));
        final LoanResponse denied = new LoanResponse();
        denied.setApproved(false);
        when(loanProvider.requestLoan(any(LoanRequest.class))).thenReturn(denied);

        final LoanResponse result = manager.requestLoan(5, new BigDecimal("1000.00"), new BigDecimal("50.00"), 1);

        assertSame(denied, result);
        assertFalse(result.isApproved());
        verify(accountDao, never()).createAccount(any(Account.class));
    }
}