package com.kodnest.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kodnest.entity.CartItem;
import com.kodnest.entity.OrderStatus;
import com.kodnest.entity.Order_items;
import com.kodnest.entity.Orders;
import com.kodnest.repository.CartRepositroy;
import com.kodnest.repository.OrderRepository;
import com.kodnest.repository.Order_itemRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class PaymentServiceImplementation implements PaymentService {

    @Value("${razorpay.key_id}")
    private String razorpayKeyId;

    @Value("${razorpay.key_secret}")
    private String razorpayKeySecret;

    private final Order_itemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final CartRepositroy cartRepository;

    public PaymentServiceImplementation(
            Order_itemRepository itemRepository,
            OrderRepository orderRepository,
            CartRepositroy cartRepository) {

        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
    }

    
    @Override
	public String createOrder(int userid, BigDecimal totalamount) throws RazorpayException{
    
    	RazorpayClient client =  new RazorpayClient(razorpayKeyId, razorpayKeySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount",
                totalamount.multiply(BigDecimal.valueOf(100)).intValue());
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "txn_" + System.currentTimeMillis());

        com.razorpay.Order razorpayOrder =
                client.orders.create(orderRequest);

        Orders order = new Orders();
        order.setOrderid(razorpayOrder.get("id"));
        order.setUserid(userid);
        order.setTotalamount(totalamount);
        order.setStatus(OrderStatus.PENDING);
        order.setCreated_at(LocalDateTime.now());

        orderRepository.save(order);

        return razorpayOrder.get("id");
	}
    
    // ✅ Verify payment + create order items + clear cart (ATOMIC)
    @Override
    @Transactional
    public boolean verifyPayment(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature,
            int userId) {

        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", razorpayOrderId);
            attributes.put("razorpay_payment_id", razorpayPaymentId);
            attributes.put("razorpay_signature", razorpaySignature);

            boolean isValid =
                    com.razorpay.Utils.verifyPaymentSignature(
                            attributes, razorpayKeySecret);

            if (!isValid) {
                return false;
            }

            Orders order = orderRepository.findById(razorpayOrderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            order.setStatus(OrderStatus.SUCCESS);
            order.setUpdated_at(LocalDateTime.now());
            orderRepository.save(order);

            List<CartItem> cartItems =
                    cartRepository.findCartItemsWithProductDetails(userId);

            for (CartItem item : cartItems) {
                Order_items orderItem = new Order_items();
                orderItem.setOrder(order);
                orderItem.setProductid(
                        item.getProduct().getProductid());
                orderItem.setQuantity(item.getQuantity());
                orderItem.setPriceperunit(
                        item.getProduct().getPrice());
                orderItem.setTotalPrice(
                        item.getProduct().getPrice()
                                .multiply(BigDecimal.valueOf(
                                        item.getQuantity()))
                );
                itemRepository.save(orderItem);
            }

            // ✅ CLEAR CART AFTER SUCCESS
            cartRepository.deleteAllCartItemsByUserId(userId);

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

	
}
