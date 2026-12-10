package com.ywshuttle.transport.factory;

import com.ywshuttle.transport.domain.Parent;
import com.ywshuttle.transport.domain.Payment;

import java.time.LocalDate;

public class PaymentFactory {
    public static Payment createPayment(LocalDate paymentDate, Double amount, String method, String reference, String status, Parent parent) {
        return new Payment(paymentDate, amount, method, reference, status, parent);
    }
}
