package com.parasoft.parabank.web.controller;

import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.ui.ExtendedModelMap; 

import com.parasoft.parabank.domain.TransactionCriteria;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.parasoft.parabank.domain.logic.BankManager;
import org.springframework.dao.DataAccessResourceFailureException;


import com.parasoft.parabank.domain.logic.BankManager;
import org.springframework.dao.DataAccessResourceFailureException;
import static org.mockito.Mockito.when;

import com.parasoft.parabank.domain.logic.AdminManager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

/**
 * @req PAR-8
 * @req PAR-9
 * @req PAR-10
 */
public class AccountActivityControllerTest extends AbstractBankControllerTest<AccountActivityController> {

    @Override
    public void onSetUp() throws Exception {
        super.onSetUp();
        setPath("/activity.htm");
        setFormName("none");
        registerSession(request);
    }

    /**
     * Accounts details and its transactions are loaded on the frontend side by calling directly parabank api.
     * Controller returns only accountId.
     */
    @Test
    public void returnAccountId() throws Exception {
        final String id = "12345";
        request.setParameter("id", id);

        final ModelAndView mav = processGetRequest(request, new MockHttpServletResponse());
        Integer accountId = (Integer) getModelValue(mav, "accountId");

        assertEquals(Integer.valueOf(id), accountId);
    }

    @Test
    public void rejectRequestWhenAccountIdIsMissing() throws Exception {
        request.setParameter("id", "");

        final ModelAndView mav = processGetRequest(request, new MockHttpServletResponse());

        assertEquals("error", mav.getViewName());
        assertNotNull("An error message should be provided", getModelValue(mav, "message"));
    }

    @Test
    public void rejectRequestWhenAccountIdIsNotNumeric() throws Exception {
        request.setParameter("id", "not-a-number");

        final ModelAndView mav = processGetRequest(request, new MockHttpServletResponse());

        assertEquals("error", mav.getViewName());
        assertNotNull("An error message should be provided", getModelValue(mav, "message"));
    }
@Test
public void shouldReturnAllMonths() throws Exception {
    java.util.List<String> months = controller.getMonths(java.util.Locale.ENGLISH);

    assertEquals(13, months.size());
    assertEquals("All", months.get(0));
    assertEquals("January", months.get(1));
    assertEquals("December", months.get(12));
}

@Test
public void shouldReturnAllTransactionTypes() throws Exception {
    java.util.List<String> types = controller.getTypes();

    assertNotNull(types);
    assertEquals("All", types.get(0));
    assertEquals(
        com.parasoft.parabank.domain.Transaction.TransactionType.values().length + 1,
        types.size()
    );
}
@Test
public void shouldReturnFormViewWhenBindingErrorsExist() throws Exception {
    com.parasoft.parabank.domain.TransactionCriteria criteria =
        new com.parasoft.parabank.domain.TransactionCriteria();

    BeanPropertyBindingResult errors =
        new BeanPropertyBindingResult(criteria, "criteria");

    errors.reject("invalid");

    controller.setFormView("activity");

    ModelAndView mav = controller.onSubmit(
        criteria,
        errors,
        "12345",
        new ExtendedModelMap()
    );

    assertEquals("activity", mav.getViewName());
    assertNotNull(mav.getModel());
}
@Test
public void shouldSubmitSearchWhenThereAreNoValidationErrors() throws Exception {
    TransactionCriteria criteria = new TransactionCriteria();

    BeanPropertyBindingResult errors =
        new BeanPropertyBindingResult(criteria, "criteria");

    ExtendedModelMap model = new ExtendedModelMap();

    ModelAndView mav =
        controller.onSubmit(criteria, errors, "12345", model);

    assertNotNull(mav);
    assertEquals(
        TransactionCriteria.SearchType.ACTIVITY,
        criteria.getSearchType()
    );
}
@Test
public void shouldSetAccessModeController() {
    controller.setAccessModeController(null);
}

@Test
public void shouldSetAdminManager() {
    controller.setAdminManager(null);
}

@Test
public void shouldLoadTransactionsWhenAccessModeIsJdbc() throws Exception {
    AdminManager adminManager = mock(AdminManager.class);

    when(adminManager.getParameter("accessmode")).thenReturn("jdbc");

    controller.setAdminManager(adminManager);

    request.setParameter("id", "12345");

    ModelAndView mav = processGetRequest(
        request,
        new MockHttpServletResponse()
    );

    assertNotNull(mav);
    assertEquals(Integer.valueOf(12345), getModelValue(mav, "accountId"));
}

}
