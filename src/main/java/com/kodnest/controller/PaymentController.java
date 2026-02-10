package com.kodnest.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kodnest.entity.User;
import com.kodnest.service.PaymentService;
import com.razorpay.RazorpayException;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createPaymentOrder(
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {

        try {
            User user =
                    (User) request.getAttribute("authenticatedUser");

            BigDecimal totalAmount =
                    new BigDecimal(
                            requestBody.get("totalAmount").toString());

            String razorpayOrderId =
                    paymentService.createOrder(
                            user.getUserid(), totalAmount);

            return ResponseEntity.ok(razorpayOrderId);

        } catch (RazorpayException e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating Razorpay order");
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {

        try {
            User user =
                    (User) request.getAttribute("authenticatedUser");

            boolean isVerified =
                    paymentService.verifyPayment(
                            (String) requestBody.get("razorpayOrderId"),
                            (String) requestBody.get("razorpayPaymentId"),
                            (String) requestBody.get("razorpaySignature"),
                            user.getUserid()
                    );

            if (isVerified) {
                return ResponseEntity.ok(
                        "Payment verified and cart cleared");
            } else {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Payment verification failed");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error verifying payment");
        }
    }
}
