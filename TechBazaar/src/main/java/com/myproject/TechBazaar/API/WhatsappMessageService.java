package com.myproject.TechBazaar.API;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.myproject.TechBazaar.Model.Orders;


@Service
public class WhatsappMessageService {
	
	private final String INSTANCE_ID = "instance142700";
	private final String TOKEN = "hsu25gxzpttpvkrz";
	
	private final String URL = "https://api.ultramsg.com/" + INSTANCE_ID + "/messages/chat";
	
	public String OrderConfirmation(Orders order) {
	    String message = 
	        "🛍️ *Order Confirmation*\n\n" +
	        "Hello *" + order.getUsers().getName() + "*,\n" +
	        "Thank you for your purchase! Your order has been confirmed.\n\n" +

	        "📦 *Order Details*\n" +
	        "• Order ID: " + order.getOrderId() + "\n" +
	        "• Product: " + order.getProductName() + "\n" +
	        "• Quantity: " + order.getQuantity() + "\n" +
	        "• Price per Unit: ₹" + order.getPricePerUnit() + "\n" +
	        "• Discount: " + order.getDiscount() + "%\n" +
	        "• Total Paid: ₹" + order.getFinalPrice() + "\n" +
	        "• Order Date: " + order.getOrderDate() + "\n" +
	        "• Expected Delivery: " + "within 4-5 business days" + "\n\n" +

	        "🏪 *Seller Details*\n" +
	        "• Name: " + order.getSeller().getName() + "\n" +
	        "• Contact: " + order.getSeller().getContactNumber() + "\n" +
	        "• Email: " + order.getSeller().getEmail() + "\n\n" +

	        "📝 *Status*: " + order.getStatus() + "\n\n" +
	        "Thank you for shopping with us! 💚\n" +
	        "TechBazaar";

	    RestTemplate restTemplate = new RestTemplate();
	    HttpHeaders headers = new HttpHeaders();
	    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

	    MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
	    map.add("token", TOKEN);
	    map.add("to", order.getUsers().getContactNumber());
	    map.add("body", message);

	    HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);

	    ResponseEntity<String> responseEntity = restTemplate.postForEntity(URL, request, String.class);

	    System.err.println("Message Sent to " + order.getUsers().getContactNumber());
	    return responseEntity.getBody();
	}
	

}
