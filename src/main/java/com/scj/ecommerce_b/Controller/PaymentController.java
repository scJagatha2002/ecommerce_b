package com.scj.ecommerce_b.Controller;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.scj.ecommerce_b.Exceptions.OrderException;
import com.scj.ecommerce_b.Exceptions.UserException;
import com.scj.ecommerce_b.Model.Order;
import com.scj.ecommerce_b.Model.OrderItems;
import com.scj.ecommerce_b.Model.PaymentDetails;
import com.scj.ecommerce_b.Model.user;
import com.scj.ecommerce_b.Repository.OrderRepo;
import com.scj.ecommerce_b.Response.PaymentLinkResponse;
import com.scj.ecommerce_b.Service.CartService;
import com.scj.ecommerce_b.Service.OrderService;
import com.scj.ecommerce_b.Service.UserService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private OrderService order_service;

    @Autowired
    private OrderRepo order_rep;

    @Autowired
    private UserService user_service;

    @Autowired
    private CartService cart_service;

    @Value("${stripe.secret-key:}")
    private String stripe_secret_key;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontend_url;

    @PostMapping("/{OrderId}")
    public ResponseEntity<PaymentLinkResponse> createCheckoutSession(@PathVariable Long OrderId,
            @RequestHeader("Authorization") String jwt) throws OrderException, UserException, StripeException {
        Order order = order_service.find_by_id(OrderId);
        user currentUser = user_service.findUserByJwt(jwt);
        verifyOrderOwner(order, currentUser);
        if (!"PENDING".equals(order.getOrderStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This order is not awaiting payment");
        }

        Stripe.apiKey = requireTestSecretKey();
        long amountInPaise = calculateAmountInPaise(order);
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontend_url.replaceAll("/+$", "") + "/payments/" + OrderId
                        + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(frontend_url.replaceAll("/+$", "") + "/summary?payment=cancelled")
                .setClientReferenceId(OrderId.toString())
                .putMetadata("orderId", OrderId.toString())
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("inr")
                                .setUnitAmount(amountInPaise)
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("Order #" + OrderId)
                                        .build())
                                .build())
                        .build())
                .build();

        Session session = Session.create(params);
        PaymentDetails paymentDetails = order.getPayment_details();
        if (paymentDetails == null) {
            paymentDetails = new PaymentDetails();
            order.setPayment_details(paymentDetails);
        }
        paymentDetails.setPaymentMethod("STRIPE");
        paymentDetails.setPaymentId(session.getId());
        paymentDetails.setStatus("PENDING");
        order_rep.save(order);

        PaymentLinkResponse response = new PaymentLinkResponse(session.getId(), session.getUrl());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/verify/{OrderId}")
    public ResponseEntity<Order> verifyCheckoutSession(@PathVariable Long OrderId,
            @RequestParam("session_id") String sessionId,
            @RequestHeader("Authorization") String jwt) throws OrderException, UserException, StripeException {
        Order order = order_service.find_by_id(OrderId);
        user currentUser = user_service.findUserByJwt(jwt);
        verifyOrderOwner(order, currentUser);

        PaymentDetails paymentDetails = order.getPayment_details();
        if (paymentDetails == null || !sessionId.equals(paymentDetails.getPaymentId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Checkout session does not match this order");
        }

        Stripe.apiKey = requireTestSecretKey();
        Session session = Session.retrieve(sessionId);
        String sessionOrderId = session.getMetadata() == null ? null : session.getMetadata().get("orderId");
        if (!OrderId.toString().equals(sessionOrderId)
                || !Objects.equals(session.getAmountTotal(), calculateAmountInPaise(order))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Checkout session does not match this order");
        }
        if (!"paid".equals(session.getPaymentStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stripe has not confirmed this payment");
        }

        paymentDetails.setPaymentMethod("STRIPE");
        paymentDetails.setStatus("COMPLETED");
        order.setOrderStatus("PLACED");
        Order placedOrder = order_rep.save(order);
        cart_service.clearCart(currentUser.getId());
        return new ResponseEntity<>(placedOrder, HttpStatus.OK);
    }

    private void verifyOrderOwner(Order order, user currentUser) {
        if (order.getUser() == null || !Objects.equals(order.getUser().getId(), currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot pay for this order");
        }
    }

    private String requireTestSecretKey() {
        if (stripe_secret_key == null || !stripe_secret_key.startsWith("sk_test_")) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Stripe test mode is not configured. Set STRIPE_SECRET_KEY to a Stripe test secret key.");
        }
        return stripe_secret_key;
    }

    private long calculateAmountInPaise(Order order) {
        int deliveryCharge = 0;
        if (order.getDiscounted_price() <= 1000) {
            int quantity = 0;
            for (OrderItems orderItem : order.getOrderList()) {
                quantity += orderItem.getQuantity();
            }
            deliveryCharge = 15 * quantity;
        }
        return ((long) order.getDiscounted_price() + deliveryCharge) * 100;
    }
}
