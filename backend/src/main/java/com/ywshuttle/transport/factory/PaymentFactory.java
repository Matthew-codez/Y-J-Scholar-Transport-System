package com.ywshuttle.transport.factory;

import java.math.BigDecimal;

import com.ywshuttle.transport.domain.Parent;
import com.ywshuttle.transport.domain.Payment;

import java.time.LocalDate;

public class PaymentFactory {
    public static Payment createPayment(LocalDate paymentDate, BigDecimal amount, String method, String reference, String status, Parent parent) {
        return new Payment(paymentDate, amount, method, reference, status, parent);
    }
}
