package com.example.employeeai.payment;

import com.example.employeeai.order.CustomerOrder;
import com.example.employeeai.order.PaymentMethod;
import com.example.employeeai.order.dto.PaymentRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentSimulationService {

    public PaymentResult simulate(CustomerOrder order, PaymentRequest request) {
        boolean approved = request.paymentMethod() != PaymentMethod.FAIL_TEST;
        String reference = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String message = approved
                ? "Payment approved for " + order.getOrderNumber()
                : "Payment declined by simulation rule";
        return new PaymentResult(approved, reference, message);
    }

    public record PaymentResult(boolean approved, String reference, String message) {
    }
}
