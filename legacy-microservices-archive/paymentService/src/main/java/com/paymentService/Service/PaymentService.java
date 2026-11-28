package com.paymentService.Service;

import com.paymentService.Model.PaymentOrder;
import com.paymentService.Payment.Response.DTO.BookingDTO;
import com.paymentService.Payment.Response.DTO.UserDTO;
import com.paymentService.Domain.PaymentMethod;
import com.paymentService.Payment.Response.PaymentLinkResponse;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;

public interface PaymentService {

PaymentLinkResponse createOrder(UserDTO user,
                                BookingDTO booking,
                                PaymentMethod paymentMethod) throws RazorpayException, StripeException;

        PaymentOrder getPaymentOrderById(Long id) throws Exception;

        PaymentOrder getPaymentOrderByPaymentId(String paymentId);

        PaymentLink createRazorpayPaymentLink(UserDTO user,
                                              Long amount,
                                              Long orderId) throws RazorpayException;

        Session createStripePaymentLink(UserDTO user,
                                       Long amount,
                                       Long orderId) throws StripeException;

        Boolean proceedPayment(PaymentOrder paymentOrder, String paymentId, String paymentLinkId) throws RazorpayException;

        void completeStripeSession(String payload, String signature);
}
