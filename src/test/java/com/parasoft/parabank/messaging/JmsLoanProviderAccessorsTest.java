package com.parasoft.parabank.messaging;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

import org.junit.Test;
import org.springframework.oxm.Marshaller;
import org.springframework.oxm.Unmarshaller;

public class JmsLoanProviderAccessorsTest {

    @Test
    public void requestDestinationName_setAndGet() {
        JmsLoanProvider provider = new JmsLoanProvider();
        provider.setRequestDestinationName("queue.request");
        assertEquals("queue.request", provider.getRequestDesinationName());
    }

    @Test
    public void requestDestinationName_misspelledSetter_setAndGet() {
        JmsLoanProvider provider = new JmsLoanProvider();
        provider.setRequestDesinationName("queue.request.2");
        assertEquals("queue.request.2", provider.getRequestDesinationName());
    }

    @Test
    public void responseDestinationName_setAndGet() {
        JmsLoanProvider provider = new JmsLoanProvider();
        provider.setResponseDestinationName("queue.response");
        assertEquals("queue.response", provider.getResponseDestinationName());
    }

    @Test
    public void marshaller_setAndGet() {
        JmsLoanProvider provider = new JmsLoanProvider();
        Marshaller marshaller = mock(Marshaller.class);
        provider.setMarshaller(marshaller);
        assertSame(marshaller, provider.getMarshaller());
    }

    @Test
    public void unmarshaller_setAndGet() {
        JmsLoanProvider provider = new JmsLoanProvider();
        Unmarshaller unmarshaller = mock(Unmarshaller.class);
        provider.setUnmarshaller(unmarshaller);
        assertSame(unmarshaller, provider.getUnmarshaller());
    }
}