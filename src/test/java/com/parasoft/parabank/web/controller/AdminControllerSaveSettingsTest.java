package com.parasoft.parabank.web.controller;

import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import com.parasoft.parabank.domain.logic.AdminManager;
import com.parasoft.parabank.domain.logic.AdminParameters;
import com.parasoft.parabank.web.form.AdminForm;

@RunWith(MockitoJUnitRunner.class)
public class AdminControllerSaveSettingsTest {

    @Mock
    private AdminManager adminManager;

    private AdminController controller;

    @Before
    public void setUp() {
        controller = new AdminController();
        controller.setAdminManager(adminManager);
    }

    private AdminForm createValidForm() {
        AdminForm form = new AdminForm();

        form.setEndpoint("http://localhost:8080");
        form.setAccessMode("jdbc");
        form.setSoapEndpoint("http://localhost/soap");
        form.setRestEndpoint("http://localhost/rest");
        form.setInitialBalance(new BigDecimal("1000.00"));
        form.setMinimumBalance(new BigDecimal("100.00"));
        form.setLoanProvider("ws");
        form.setLoanProcessor("default");
        form.setLoanProcessorThreshold(20);

        return form;
    }
    @Test
public void testSaveAdminSettingsSavesAllParameters() {

    AdminForm form = createValidForm();

    controller.saveAdminSettings(form);

    verify(adminManager).setParameter(
            AdminParameters.ENDPOINT, "http://localhost:8080");

    verify(adminManager).setParameter(
            AdminParameters.ACCESSMODE, "jdbc");

    verify(adminManager).setParameter(
            AdminParameters.SOAP_ENDPOINT, "http://localhost/soap");

    verify(adminManager).setParameter(
            AdminParameters.REST_ENDPOINT, "http://localhost/rest");

    verify(adminManager).setParameter(
            AdminParameters.INITIAL_BALANCE, "1000.00");

    verify(adminManager).setParameter(
            AdminParameters.MINIMUM_BALANCE, "100.00");

    verify(adminManager).setParameter(
            AdminParameters.LOAN_PROVIDER, "ws");

    verify(adminManager).setParameter(
            AdminParameters.LOAN_PROCESSOR, "default");

    verify(adminManager).setParameter(
            AdminParameters.LOAN_PROCESSOR_THRESHOLD, "20");
}
}
