package com.ywshuttle.transport.mapper;

import com.ywshuttle.transport.domain.Payment;
import com.ywshuttle.transport.dto.PaymentRequest;
import com.ywshuttle.transport.exception.ResourceNotFoundException;
import com.ywshuttle.transport.repository.ParentRepository;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    private final ParentRepository parentRepository;

    public PaymentMapper(ParentRepository parentRepository) {
        this.parentRepository = parentRepository;
    }

    public Payment toEntity(PaymentRequest r) {
        Payment e = new Payment();
        e.setPaymentDate(r.paymentDate());
        e.setAmount(r.amount());
        e.setMethod(r.method());
        e.setReference(r.reference());
        e.setStatus(r.status());
        e.setParent(r.parentId() == null ? null : parentRepository.findById(r.parentId())
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found with id: " + r.parentId())));
        return e;
    }
}
