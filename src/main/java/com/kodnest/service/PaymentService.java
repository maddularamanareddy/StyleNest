package com.kodnest.service;

import java.math.BigDecimal;

import com.razorpay.RazorpayException;

public interface PaymentService {

    String createOrder(int userid, BigDecimal totalamount)
            throws RazorpayException;

    boolean verifyPayment(String razorpayOrderId,String razorpayPaymentId,String razorpaySignature,int userid);
}
