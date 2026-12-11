package com.ywshuttle.transport.dto;

import com.ywshuttle.transport.domain.Payment;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentResponse(
        Integer paymentId,
        LocalDate paymentDate,
        BigDecimal amount,
        String method,
        String reference,
        String status,
        Integer parentId
) {
    public static PaymentResponse from(Payment e) {
        return new PaymentResponse(
                e.getPaymentId(),
                e.getPaymentDate(),
                e.getAmount(),
                e.getMethod(),
                e.getReference(),
                e.getStatus(),
                e.getParent() == null ? null : e.getParent().getParentId()
        );
    }
}
