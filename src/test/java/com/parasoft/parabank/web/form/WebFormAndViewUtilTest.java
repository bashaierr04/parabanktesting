package com.parasoft.parabank.web.form;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;
import org.springframework.web.servlet.ModelAndView;

import com.parasoft.parabank.domain.Account.AccountType;
import com.parasoft.parabank.domain.logic.AdminParameters;
import com.parasoft.parabank.web.ViewUtil;

public class WebFormAndViewUtilTest {

    // ---------- AdminForm ----------

    @Test
    public void testAdminFormSetParametersWithValues() {
        final Map<String, String> params = new HashMap<>();
        params.put(AdminParameters.ACCESSMODE, "jdbc");
        params.put(AdminParameters.ENDPOINT, "http://localhost/ws");
        params.put(AdminParameters.SOAP_ENDPOINT, "http://localhost/soap");
        params.put(AdminParameters.REST_ENDPOINT, "http://localhost/rest");
        params.put(AdminParameters.INITIAL_BALANCE, "250.00");
        params.put(AdminParameters.MINIMUM_BALANCE, "50.00");
        params.put(AdminParameters.LOAN_PROVIDER, "local");
        params.put(AdminParameters.LOAN_PROCESSOR, "funds");
        params.put(AdminParameters.LOAN_PROCESSOR_THRESHOLD, "35");

        final AdminForm form = new AdminForm();
        form.setParameters(params);

        assertEquals("jdbc", form.getAccessMode());
        assertEquals("http://localhost/ws", form.getEndpoint());
        assertEquals("http://localhost/soap", form.getSoapEndpoint());
        assertEquals("http://localhost/rest", form.getRestEndpoint());
        assertEquals(new BigDecimal("250.00"), form.getInitialBalance());
        assertEquals(new BigDecimal("50.00"), form.getMinimumBalance());
        assertEquals("local", form.getLoanProvider());
        assertEquals("funds", form.getLoanProcessor());
        assertEquals(Integer.valueOf(35), form.getLoanProcessorThreshold());
    }

    @Test
    public void testAdminFormSetParametersDefaultsWhenMissing() {
        final AdminForm form = new AdminForm();
        form.setParameters(new HashMap<String, String>());

        assertNull(form.getAccessMode());
        assertEquals(new BigDecimal("515.55"), form.getInitialBalance());
        assertEquals(new BigDecimal("100.00"), form.getMinimumBalance());
        assertEquals(Integer.valueOf(20), form.getLoanProcessorThreshold());
    }

    @Test
    public void testAdminFormSetParametersDefaultsWhenEmpty() {
        final Map<String, String> params = new HashMap<>();
        params.put(AdminParameters.INITIAL_BALANCE, "");
        params.put(AdminParameters.MINIMUM_BALANCE, "");
        params.put(AdminParameters.LOAN_PROCESSOR_THRESHOLD, "");

        final AdminForm form = new AdminForm();
        form.setParameters(params);

        assertEquals(new BigDecimal("515.55"), form.getInitialBalance());
        assertEquals(new BigDecimal("100.00"), form.getMinimumBalance());
        assertEquals(Integer.valueOf(20), form.getLoanProcessorThreshold());
    }

    @Test
    public void testAdminFormGetParameters() {
        final AdminForm form = new AdminForm();
        form.setAccessMode("soap");
        form.setEndpoint("e1");
        form.setSoapEndpoint("e2");
        form.setRestEndpoint("e3");
        form.setInitialBalance(new BigDecimal("10.50"));
        form.setMinimumBalance(new BigDecimal("5.25"));
        form.setLoanProvider("provider");
        form.setLoanProcessor("processor");
        form.setLoanProcessorThreshold(30);

        final Map<String, String> params = form.getParameters();

        assertEquals("soap", params.get(AdminParameters.ACCESSMODE));
        assertEquals("e1", params.get(AdminParameters.ENDPOINT));
        assertEquals("e2", params.get(AdminParameters.SOAP_ENDPOINT));
        assertEquals("e3", params.get(AdminParameters.REST_ENDPOINT));
        assertEquals("10.50", params.get(AdminParameters.INITIAL_BALANCE));
        assertEquals("5.25", params.get(AdminParameters.MINIMUM_BALANCE));
        assertEquals("provider", params.get(AdminParameters.LOAN_PROVIDER));
        assertEquals("processor", params.get(AdminParameters.LOAN_PROCESSOR));
        assertEquals("30", params.get(AdminParameters.LOAN_PROCESSOR_THRESHOLD));
    }

    // ---------- TransferForm ----------

    @Test
    public void testTransferFormAccessors() {
        final TransferForm form = new TransferForm();
        assertNull(form.getAmount());
        assertEquals(0, form.getFromAccountId());
        assertEquals(0, form.getToAccountId());

        form.setAmount(new BigDecimal("75.00"));
        form.setFromAccountId(12345);
        form.setToAccountId(54321);

        assertEquals(new BigDecimal("75.00"), form.getAmount());
        assertEquals(12345, form.getFromAccountId());
        assertEquals(54321, form.getToAccountId());
    }

    // ---------- OpenAccountForm ----------

    @Test
    public void testOpenAccountFormAccessors() {
        final OpenAccountForm form = new OpenAccountForm();
        assertNull(form.getType());
        assertEquals(0, form.getFromAccountId());

        final AccountType type = AccountType.values()[0];
        form.setType(type);
        form.setFromAccountId(777);

        assertEquals(type, form.getType());
        assertEquals(777, form.getFromAccountId());
    }

    // ---------- ViewUtil ----------

    @SuppressWarnings("unchecked")
    private Map<String, Object> modelOf(final ModelAndView mav) {
        return (Map<String, Object>) mav.getModel().get("model");
    }

    @Test
    public void testCreateErrorViewWithoutParameters() {
        final ModelAndView mav = ViewUtil.createErrorView("error.some.key");
        assertEquals("error", mav.getViewName());
        assertEquals("error.some.key", modelOf(mav).get("message"));
        assertFalse(modelOf(mav).containsKey("parameters"));
    }

    @Test
    public void testCreateErrorViewWithParameters() {
        final Object[] params = new Object[] { "a", "b" };
        final ModelAndView mav = ViewUtil.createErrorView("error.some.key", params);
        assertEquals("error", mav.getViewName());
        assertTrue(modelOf(mav).containsKey("parameters"));
        assertSame(params, modelOf(mav).get("parameters"));
    }

    @Test
    public void testCreateErrorViewWithEmptyParameters() {
        final ModelAndView mav = ViewUtil.createErrorView("error.some.key", new Object[0]);
        assertEquals("error.some.key", modelOf(mav).get("message"));
        assertFalse(modelOf(mav).containsKey("parameters"));
    }
}