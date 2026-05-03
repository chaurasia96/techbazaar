package com.myproject.TechBazaar.API;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;

@Service
public class RazorpayService {
	
	private RazorpayClient razorpayClient;

    public RazorpayService() throws Exception {
        this.razorpayClient = new RazorpayClient(
            
            "rzp_live_Io1s9ctQtD0G1b",  // Key ID
            "HO60ThPu65xyvH7ewH5eVcWp"    // Key Secret
        );
    }

    public Order createRazorpayOrder(int amount, String receiptId) throws Exception {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", String.valueOf(amount * 100)); // ₹1 = 100 paise, and passed as string
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", receiptId);
        
        return razorpayClient.orders.create(orderRequest);
    }
    
    
    public Refund refundPayment(String paymentId) throws RazorpayException {
        JSONObject refundRequest = new JSONObject();
        refundRequest.put("payment_id", paymentId);
        // Optional: You can also refund partially with amount
        // refundRequest.put("amount", 5000); // Amount in paise
        System.err.println("Error : "+paymentId);
        return razorpayClient.payments.refund(refundRequest);
    }
}
