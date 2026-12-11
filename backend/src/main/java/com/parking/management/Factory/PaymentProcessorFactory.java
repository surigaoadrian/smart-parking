package com.parking.management.Factory;

import com.parking.management.Enums.PaymentMethod;
import com.parking.management.Exceptions.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Factory pattern: gives PaymentService the processor for a payment method, so the
 * service never needs an if/switch on the method. Spring passes in every
 * PaymentProcessor class; adding a new method means adding one new processor class.
 */
@Component
public class PaymentProcessorFactory {
    private final Map<PaymentMethod, PaymentProcessor> processors = new EnumMap<>(PaymentMethod.class);

    public PaymentProcessorFactory(List<PaymentProcessor> processorList) {
        for (PaymentProcessor processor : processorList) {
            processors.put(processor.getMethod(), processor);
        }
    }

    public PaymentProcessor getProcessor(PaymentMethod method) {
        PaymentProcessor processor = processors.get(method);
        if (processor == null) {
            throw new BadRequestException("Payment method " + method + " is not supported");
        }
        return processor;
    }
}
