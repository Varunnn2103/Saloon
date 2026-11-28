package com.varun.saloon.payment.controller;

import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.varun.saloon.booking.dto.BookingDTO;
import com.varun.saloon.payment.dto.PaymentLinkResponse;
import com.varun.saloon.payment.model.PaymentMethod;
import com.varun.saloon.payment.model.PaymentOrder;
import com.varun.saloon.payment.service.PaymentService;
import com.varun.saloon.user.dto.UserDTO;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<PaymentLinkResponse> createPaymentLink(
            @RequestBody BookingDTO booking,
            @RequestParam PaymentMethod paymentMethod,
            Authentication authentication
    ) throws StripeException, RazorpayException {
        UserDTO user = new UserDTO();
        Claims claims = (Claims) authentication.getDetails();
        user.setFullName(claims.get("fullName", String.class));
        user.setEmail(claims.get("email", String.class));
        user.setId(Long.valueOf(authentication.getName()));
        booking.setCustomerId(user.getId());

        PaymentLinkResponse res = paymentService.createOrder(user, booking, paymentMethod);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{paymentOrderId}")
    public ResponseEntity<PaymentOrder> getPaymentOrderById(
            @PathVariable Long paymentOrderId,
            Authentication authentication
    ) throws Exception {
        PaymentOrder res = paymentService.getPaymentOrderById(paymentOrderId);
        ensureOwnerOrAdmin(res, authentication);
        return ResponseEntity.ok(res);
    }

    @PatchMapping("/{proceed}")
    public ResponseEntity<Boolean> proceedPayment(
            @PathVariable String proceed,
            @RequestParam String paymentId,
            @RequestParam String paymentLinkId,
            Authentication authentication
    ) throws Exception {
        PaymentOrder paymentOrder = paymentService.getPaymentOrderByPaymentId(paymentLinkId);
        ensureOwnerOrAdmin(paymentOrder, authentication);

        if (paymentOrder.getPaymentMethod() != PaymentMethod.RAZORPAY) {
            throw new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED,
                    "Stripe payments are completed only through the signed Stripe webhook");
        }
        Boolean res = paymentService.proceedPayment(paymentOrder, paymentId, paymentLinkId);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/webhooks/stripe")
    public ResponseEntity<Void> stripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature
    ) {
        paymentService.completeStripeSession(payload, signature);
        return ResponseEntity.ok().build();
    }

    private void ensureOwnerOrAdmin(PaymentOrder order, Authentication authentication) {
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment order not found");
        }
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !order.getUserId().equals(Long.valueOf(authentication.getName()))) {
            throw new AccessDeniedException("You can only access your own payment orders");
        }
    }
}
