package com.parasoft.parabank.web.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.ModelAndView;

import com.parasoft.parabank.domain.Account;
import com.parasoft.parabank.domain.Customer;
import com.parasoft.parabank.domain.LoanResponse;
import com.parasoft.parabank.domain.logic.AdminManager;
import com.parasoft.parabank.domain.logic.BankManager;
import com.parasoft.parabank.util.AccessModeController;
import com.parasoft.parabank.web.UserSession;
import com.parasoft.parabank.web.form.RequestLoanForm;

/**
 * White-box (branch coverage) tests for RequestLoanController.
 * Plain unit tests: all collaborators are Mockito mocks.
 */
public class RequestLoanControllerBranchTest {

    private RequestLoanController controller;
    private BankManager bankManager;
    private AdminManager adminManager;
    private AccessModeController accessModeController;
    private UserSession userSession;
    private RequestLoanForm form;
    private LoanResponse loanResponse;

    @Before
    public void setUp() {
        controller = new RequestLoanController();
        bankManager = mock(BankManager.class);
        adminManager = mock(AdminManager.class);
        accessModeController = mock(AccessModeController.class);

        controller.setBankManager(bankManager);
        controller.setAdminManager(adminManager);
        controller.setAccessModeController(accessModeController);
        controller.setFormView("requestloan");

        final Customer customer = new Customer();
        customer.setId(7);
        userSession = new UserSession(customer);

        form = new RequestLoanForm();
        form.setAmount(new BigDecimal("1000.00"));
        form.setDownPayment(new BigDecimal("100.00"));
        form.setFromAccountId(12345);

        loanResponse = new LoanResponse();
    }

    // ---------- onSubmit ----------

    @Test
    public void onSubmitJdbcModeUsesBankManager() throws Exception {
        when(adminManager.getParameter("accessmode")).thenReturn("jdbc");
        when(bankManager.requestLoan(7, form.getAmount(), form.getDownPayment(), 12345))
            .thenReturn(loanResponse);

        final ModelAndView mav = controller.onSubmit(form, new BeanPropertyBindingResult(form, "form"), userSession);

        assertEquals("requestloanConfirm", mav.getViewName());
        assertSame(loanResponse, mav.getModel().get("loanResponse"));
        verify(accessModeController, never()).doRequestLoan(anyInt(), org.mockito.ArgumentMatchers.any(),
            org.mockito.ArgumentMatchers.any(), anyInt());
    }

    @Test
    public void onSubmitNonJdbcModeUsesAccessModeController() throws Exception {
        when(adminManager.getParameter("accessmode")).thenReturn("soap");
        when(accessModeController.doRequestLoan(7, form.getAmount(), form.getDownPayment(), 12345))
            .thenReturn(loanResponse);

        final ModelAndView mav = controller.onSubmit(form, new BeanPropertyBindingResult(form, "form"), userSession);

        assertEquals("requestloanConfirm", mav.getViewName());
        assertSame(loanResponse, mav.getModel().get("loanResponse"));
        verify(bankManager, never()).requestLoan(anyInt(), org.mockito.ArgumentMatchers.any(),
            org.mockito.ArgumentMatchers.any(), anyInt());
    }

    @Test
    public void onSubmitWithoutAdminManagerFallsBackToBankManager() throws Exception {
        controller.setAdminManager(null);
        when(bankManager.requestLoan(7, form.getAmount(), form.getDownPayment(), 12345))
            .thenReturn(loanResponse);

        final ModelAndView mav = controller.onSubmit(form, new BeanPropertyBindingResult(form, "form"), userSession);

        assertSame(loanResponse, mav.getModel().get("loanResponse"));
    }

    @Test
    public void onSubmitWithValidationErrorsReturnsFormView() throws Exception {
        final BeanPropertyBindingResult errors = new BeanPropertyBindingResult(form, "form");
        errors.rejectValue("amount", "error.loan.amount.empty");

        final ModelAndView mav = controller.onSubmit(form, errors, userSession);

        assertEquals("requestloan", mav.getViewName());
        verify(bankManager, never()).requestLoan(anyInt(), org.mockito.ArgumentMatchers.any(),
            org.mockito.ArgumentMatchers.any(), anyInt());
    }

    // ---------- getAccountIds ----------

    private List<Account> accountsWithIds(final int... ids) {
        final List<Account> list = new ArrayList<>();
        for (final int id : ids) {
            final Account a = new Account();
            a.setId(id);
            list.add(a);
        }
        return list;
    }

    @Test
    public void getAccountIdsJdbcModeUsesBankManager() throws Exception {
        when(adminManager.getParameter("accessmode")).thenReturn("jdbc");
        when(bankManager.getAccountsForCustomer(userSession.getCustomer())).thenReturn(accountsWithIds(1, 2));

        final List<Integer> ids = controller.getAccountIds(userSession);

        assertEquals(List.of(1, 2), ids);
    }

    @Test
    public void getAccountIdsNonJdbcModeUsesAccessModeController() throws Exception {
        when(adminManager.getParameter("accessmode")).thenReturn("rest");
        when(accessModeController.doGetAccounts(userSession.getCustomer())).thenReturn(accountsWithIds(3));

        final List<Integer> ids = controller.getAccountIds(userSession);

        assertEquals(List.of(3), ids);
    }

    @Test
    public void getAccountIdsWithoutAdminManagerUsesBankManager() throws Exception {
        controller.setAdminManager(null);
        when(bankManager.getAccountsForCustomer(userSession.getCustomer())).thenReturn(accountsWithIds(9));

        assertEquals(List.of(9), controller.getAccountIds(userSession));
    }

    @Test
    public void getCustomerIdReturnsCustomerId() {
        assertEquals(7, controller.getCustomerId(userSession));
    }
}