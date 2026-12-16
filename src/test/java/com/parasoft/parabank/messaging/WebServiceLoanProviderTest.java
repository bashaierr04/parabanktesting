package com.parasoft.parabank.messaging;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import org.junit.Test;

import com.parasoft.parabank.domain.util.LoanRequestFactory;

public class WebServiceLoanProviderTest {

    @Test
    public void requestLoan_malformedWsdlUrl_returnsNull() {
        WebServiceLoanProvider provider = new WebServiceLoanProvider();
        provider.setWsdlUrl("not a url");
        assertNull(provider.requestLoan(LoanRequestFactory.create(1000, 100, 500)));
    }

    // تجريبي: بيمر على فرع "localhost". لو ما اشتغل ابعتيلي النتيجة.
    @Test
    public void requestLoan_localhostUnreachable_failsToCreateService() {
        WebServiceLoanProvider provider = new WebServiceLoanProvider();
        provider.setWsdlUrl("http://localhost:1/parabank/services/LoanProcessor?wsdl");
        try {
            provider.requestLoan(LoanRequestFactory.create(1000, 100, 500));
            fail("expected service creation to fail: nothing listens on port 1");
        } catch (RuntimeException expected) {
            // OK
        }
    }
}