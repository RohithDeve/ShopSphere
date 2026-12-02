
package com.shopsphere.payment.service;

import com.shopsphere.payment.dto.PaymentRequest;
import com.shopsphere.payment.dto.PaymentResponse;
import com.shopsphere.payment.entity.Payment;
import com.shopsphere.payment.entity.PaymentStatus;
import com.shopsphere.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }



    public PaymentResponse processPayment(PaymentRequest request) {

        // Step 1: Check for an existing payment
        Payment existingPayment = paymentRepository
                .findByOrderId(request.orderId())
                .orElse(null);

        if (existingPayment != null) {
            return mapToResponse(existingPayment);
        }

        // Step 2: Prepare payment
        Payment payment = new Payment();

        payment.setOrderId(request.orderId());
        payment.setUserId(request.userId());
        payment.setAmount(request.amount());

        if (request.simulateFailure()) {
            payment.setStatus(PaymentStatus.FAILED);
        } else {
            payment.setStatus(PaymentStatus.SUCCESS);
        }

        // Step 3: Insert payment
        try {
            Payment savedPayment = paymentRepository.saveAndFlush(payment);
            return mapToResponse(savedPayment);

        } catch (org.springframework.dao.DataIntegrityViolationException ex) {

            // Another concurrent request may have inserted it first
            Payment duplicatePayment = paymentRepository
                    .findByOrderId(request.orderId())
                    .orElseThrow(() -> ex);

            return mapToResponse(duplicatePayment);
        }
    }


    private PaymentResponse mapToResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }
}
