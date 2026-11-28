package com.paymentService.Service.Impl;

import com.paymentService.Domain.PaymentMethod;
import com.paymentService.Domain.PaymentOrderStatus;
import com.paymentService.Model.PaymentOrder;
import com.paymentService.Payment.Response.DTO.BookingDTO;
import com.paymentService.Payment.Response.DTO.UserDTO;
import com.paymentService.Payment.Response.PaymentLinkResponse;
import com.paymentService.Repository.PaymentOrderReposiory;
import com.paymentService.Service.PaymentService;
import com.razorpay.Payment;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.model.Event;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentOrderReposiory paymentOrderReposiory;

    @Value("${stripe.api.key}")
    private String stripeSecretKey;

    @Value("${razorpay.api.key}")
    private String razorpayApiKey;

    @Value("${razorpay.api.secret}")
    private String razorpayApiSecret;

    @Override
    public PaymentLinkResponse createOrder(UserDTO user,
                                           BookingDTO booking,
                                           PaymentMethod paymentMethod) throws RazorpayException, StripeException {
        Long amount = (long)booking.getTotalPrice();

        PaymentOrder order = new PaymentOrder();

        order.setAmount(amount);
        order.setPaymentMethod(paymentMethod);
        order.setBookingId(booking.getId());
        order.setSaloonId(booking.getSaloonId());
        order.setUserId(user.getId());
        PaymentOrder savedOrder = paymentOrderReposiory.save(order);

        PaymentLinkResponse paymentLinkResponse = new PaymentLinkResponse();

        if (paymentMethod.equals(PaymentMethod.RAZORPAY)){
            PaymentLink payment=createRazorpayPaymentLink(user,
                    savedOrder.getAmount(),
                    savedOrder.getId());

            String paymentUrl = payment.get("short_url");
            String paymentUrlId = payment.get("id");
            paymentLinkResponse.setPayment_link_url(paymentUrl);
            paymentLinkResponse.setGetPayment_link_id(paymentUrlId);


            savedOrder.setPaymentLinkId(paymentUrlId);

            paymentOrderReposiory.save(savedOrder);
        }
        else{
            Session session = createStripePaymentLink(user,
                    savedOrder.getAmount(),
                    savedOrder.getId());
            paymentLinkResponse.setPayment_link_url(session.getUrl());
            savedOrder.setPaymentLinkId(session.getId());
            paymentOrderReposiory.save(savedOrder);

        }
        return paymentLinkResponse;

    }

    @Override
    public PaymentOrder getPaymentOrderById(Long id) throws Exception {
        PaymentOrder paymentOrder = paymentOrderReposiory.findById(id).orElse(null);
        if (paymentOrder==null){
            throw new Exception("payment order not found");
        }
        return paymentOrder;
    }

    @Override
    public PaymentOrder getPaymentOrderByPaymentId(String paymentId) {
        return paymentOrderReposiory.findByPaymentLinkId(paymentId);
    }

    @Override
    public PaymentLink createRazorpayPaymentLink(UserDTO user,
                                                 Long Amount,
                                                 Long orderId) throws RazorpayException {
        Long amount = Amount *100;

        RazorpayClient razorpay = new RazorpayClient(razorpayApiKey,razorpayApiSecret);

        JSONObject paymentlinkRequest = new JSONObject();
        paymentlinkRequest.put("amount",amount);
        paymentlinkRequest.put("currency","INR");

        JSONObject customer = new JSONObject();
        customer.put("name",user.getFullname());
        customer.put("email",user.getEmail());

        JSONObject notify = new JSONObject();
        notify.put("email",true);

        paymentlinkRequest.put("notify",notify);
        paymentlinkRequest.put("reminder_enable",true);

        paymentlinkRequest.put("callback_url","http://localhost300/payment-success"+orderId);

        paymentlinkRequest.put("callback_method","get");

        return razorpay.paymentLink.create(paymentlinkRequest);
    }

    @Override
    public Session createStripePaymentLink(UserDTO user, Long amount, Long orderId) throws StripeException {
        Stripe.apiKey=stripeSecretKey;

        SessionCreateParams params = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:3000/payment-succes/"+orderId)
                .setCancelUrl("http://localhost:3000/payment-cancel/")
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency("inr")
                        .setUnitAmount(amount * 100)
                        .setProductData(SessionCreateParams.
                                LineItem
                                .PriceData
                                .ProductData.builder()
                                .setName("Saloon Booking Appointment").build())
                        .build())
                .build())
                .putMetadata("paymentOrderId", orderId.toString())
                .build();

        return Session.create(params);
    }

    @Override
    public Boolean proceedPayment(PaymentOrder paymentOrder, String paymentId, String paymentLinkId) throws RazorpayException {
        if(paymentOrder.getStatus().equals(PaymentOrderStatus.PENDING)){
            if(paymentOrder.getPaymentMethod().equals(PaymentMethod.RAZORPAY)){
                if (!paymentLinkId.equals(paymentOrder.getPaymentLinkId())) {
                    return false;
                }
                RazorpayClient razorpay = new RazorpayClient(razorpayApiKey,razorpayApiSecret);

                Payment payment = razorpay.payments.fetch(paymentId);
                Integer amount = payment.get("amount");
                String status = payment.get("status");
                if(status.equals("captured") && amount != null
                        && amount.longValue() == paymentOrder.getAmount() * 100) {

                    //produce kafka event
                    paymentOrder.setStatus(PaymentOrderStatus.SUCCESS);
                    paymentOrderReposiory.save(paymentOrder);
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    @Override
    public void completeStripeSession(String payload, String signature) {
        final Event event;
        try {
            event = Webhook.constructEvent(payload, signature, stripeWebhookSecret);
        } catch (Exception exception) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid Stripe webhook signature", exception);
        }

        if (!"checkout.session.completed".equals(event.getType())) {
            return;
        }
        Session session = event.getDataObjectDeserializer().getObject()
                .filter(Session.class::isInstance)
                .map(Session.class::cast)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid Stripe session event"));
        String orderId = session.getMetadata() == null ? null : session.getMetadata().get("paymentOrderId");
        if (orderId == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Stripe session is missing its payment order");
        }
        PaymentOrder paymentOrder = paymentOrderReposiory.findById(Long.valueOf(orderId))
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Payment order not found"));
        if (paymentOrder.getPaymentMethod() != PaymentMethod.STRIPE
                || !session.getId().equals(paymentOrder.getPaymentLinkId())
                || !"paid".equals(session.getPaymentStatus())
                || session.getAmountTotal() == null
                || session.getAmountTotal() != paymentOrder.getAmount() * 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "Stripe session does not match the payment order");
        }
        if (paymentOrder.getStatus() == PaymentOrderStatus.PENDING) {
            paymentOrder.setStatus(PaymentOrderStatus.SUCCESS);
            paymentOrderReposiory.save(paymentOrder);
        }
    }

    @Value("${stripe.webhook.secret}")
    private String stripeWebhookSecret;
}
