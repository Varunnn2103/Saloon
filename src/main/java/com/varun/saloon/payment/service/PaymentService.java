package com.varun.saloon.payment.service;

import com.razorpay.PaymentLink;
import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.varun.saloon.booking.dto.BookingDTO;
import com.varun.saloon.payment.dto.PaymentLinkResponse;
import com.varun.saloon.payment.model.PaymentMethod;
import com.varun.saloon.payment.model.PaymentOrder;
import com.varun.saloon.user.dto.UserDTO;

public interface PaymentService {

    PaymentLinkResponse createOrder(UserDTO user, BookingDTO booking, PaymentMethod paymentMethod)
            throws RazorpayException, StripeException;

    PaymentOrder getPaymentOrderById(Long id) throws Exception;

    PaymentOrder getPaymentOrderByPaymentId(String paymentId);

    PaymentLink createRazorpayPaymentLink(UserDTO user, Long amount, Long orderId)
            throws RazorpayException;

    Session createStripePaymentLink(UserDTO user, Long amount, Long orderId)
            throws StripeException;

    Boolean proceedPayment(PaymentOrder paymentOrder, String paymentId, String paymentLinkId)
            throws RazorpayException;

    void completeStripeSession(String payload, String signature);
}
