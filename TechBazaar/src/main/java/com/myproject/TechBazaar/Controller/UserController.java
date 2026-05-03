package com.myproject.TechBazaar.Controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.TechBazaar.API.RazorpayService;
import com.myproject.TechBazaar.API.WhatsappMessageService;
import com.myproject.TechBazaar.Model.AddToCart;
import com.myproject.TechBazaar.Model.AddToCart.CartStatus;
import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.Categories;
import com.myproject.TechBazaar.Model.Orders;
import com.myproject.TechBazaar.Model.Orders.OrderStatus;
import com.myproject.TechBazaar.Model.Products;
import com.myproject.TechBazaar.Repository.AddToCartRepository;
import com.myproject.TechBazaar.Repository.CategoryRepository;
import com.myproject.TechBazaar.Repository.OrdersRepository;
import com.myproject.TechBazaar.Repository.ProductRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private CategoryRepository categoryRepo;
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private AddToCartRepository addToCartRepo;
	
	@Autowired
	private OrdersRepository ordersRepo;
	
	@Autowired
	private RazorpayService razorpayService;
	
	@Autowired
	private WhatsappMessageService whatsappMessageService;
	
	@GetMapping("/Home")
	public String ShowHomePage(Model model)
	{
		if(session.getAttribute("loggedInUser")==null) {
		return "redirect:/";
		}
		return "index";
	}
	
	@GetMapping("/BrowseProducts")
	public String ShowBrowseProducts(Model model, @RequestParam(value = "category", required = false) String selectedCategory)
	{
		if(session.getAttribute("loggedInUser")==null) {
			return "redirect:/UserLogin";
			
		}
		List<Categories> categories = categoryRepo.findAll();
		model.addAttribute("categories", categories);
		
		if( selectedCategory == null) {
			List<Products> productList = productRepo.findAll();
			model.addAttribute("productList", productList);
		}
		else {
			List<Products> productList = productRepo.findAllByCategory(selectedCategory);
			model.addAttribute("productList", productList);
		}
		model.addAttribute("selectedCategory", selectedCategory);
		
		return "User/BrowseProducts";
	}
	
	@GetMapping("/ViewProduct")
	public String ShowViewProduct(@RequestParam("product") long id, Model model)
	{
		if(session.getAttribute("loggedInUser")==null)
		{
			return "redirect:/UserLogin";
		}
		Products product = productRepo.findById(id).get();
		model.addAttribute("product", product);
		
		AllUsers user = (AllUsers) session.getAttribute("loggedInUser");
		
		if (addToCartRepo.existsByUserAndProductAndStatus(user, product, CartStatus.Active)) {
			model.addAttribute("existIntoCart", true);
		}
		else
		{
			model.addAttribute("existIntoCart", false);
		}
		return "User/ViewProduct";
	}
	
	@PostMapping("/AddToCart")
	public String AddIntoCart(@RequestParam("quantity") long quantity, @RequestParam("productId") long productId, RedirectAttributes attributes)
	{
		try {
			AllUsers user = (AllUsers) session.getAttribute("loggedInUser");
			Products product = productRepo.findById(productId).get();
			
			AddToCart cart = new AddToCart();
			cart.setPricePerUnit(product.getPricePerUnit());
			cart.setQuantity(quantity);
			
			double totalSellingPrice = (product.getPricePerUnit() - product.getPricePerUnit()*product.getDiscount()/100)*quantity;
			cart.setTotalPrice(totalSellingPrice);
			cart.setProduct(product);
			cart.setUser(user);
			cart.setAddedDate(LocalDateTime.now());
			cart.setStatus(CartStatus.Active);
			
			addToCartRepo.save(cart);
			attributes.addFlashAttribute("msg", "Product successfully added !!");
			
			return "redirect:/ViewProduct?product="+productId;
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			System.err.println("error : "+e.getMessage());
			return "redirect:/ViewProduct?product="+productId;
		}
	}
	
	// Show MyCart + Checkout button
		@GetMapping("/MyCart")
		public String myCart(Model model) {

			if (session.getAttribute("loggedInUser") == null) {
				return "redirect:/UserLogin";
			}
			AllUsers user = (AllUsers) session.getAttribute("loggedInUser"); // write logic from Spring Security / session
			List<AddToCart> cartItems = addToCartRepo.findByUserAndStatus(user, AddToCart.CartStatus.Active);

			double totalAmount = cartItems.stream().mapToDouble(AddToCart::getTotalPrice).sum();

			model.addAttribute("cartItems", cartItems);
			model.addAttribute("totalAmount", Math.round(totalAmount));

			double subTotal = 0, discountSaved = 0, grandTotal = 0;
			for (AddToCart i : cartItems) {
				double original = i.getProduct().getPricePerUnit() * i.getQuantity();
				double finalAmt = i.getTotalPrice();
				subTotal += original;
				discountSaved += (original - finalAmt);
				grandTotal += finalAmt;
			}
			model.addAttribute("subTotal", subTotal);
			model.addAttribute("discountSaved", Math.round(discountSaved));
			model.addAttribute("grandTotal", Math.round(grandTotal));

			return "User/MyCart"; // Thymeleaf page
		}

		@PostMapping("/UpdateQuantityAjax")
		@ResponseBody
		public Map<String, Object> updateQuantityAjax(@RequestParam long cartId, @RequestParam int quantity, Model model) {

			AddToCart cartItem = addToCartRepo.findById(cartId).orElseThrow();
			Products product = cartItem.getProduct();
			AllUsers user = (AllUsers) session.getAttribute("loggedInUser");

			// final price after discount
			double finalPrice = product.getPricePerUnit() * (1 - (product.getDiscount() / 100.0));
			double itemTotal = finalPrice * quantity;

			cartItem.setQuantity(quantity);
			cartItem.setPricePerUnit(finalPrice);
			cartItem.setTotalPrice(itemTotal);
			addToCartRepo.save(cartItem);

			// all active cart items
			List<AddToCart> items = addToCartRepo.findByUserAndStatus(user, AddToCart.CartStatus.Active);

			double subTotal = 0, discountSaved = 0, grandTotal = 0;
			for (AddToCart i : items) {
				double original = i.getProduct().getPricePerUnit() * i.getQuantity();
				double finalAmt = i.getTotalPrice();
				subTotal += original;
				discountSaved += (original - finalAmt);
				grandTotal += finalAmt;
			}

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("itemTotal", itemTotal);
			response.put("subTotal", subTotal);
			response.put("discountSaved", Math.round(discountSaved));
			response.put("grandTotal", Math.round(grandTotal));
			System.err.println("Discount Saved = " + discountSaved);
			return response;
		}

		@PostMapping("/RemoveItem")
		public String removeItem(Long cartId) {
			AddToCart cartItem = addToCartRepo.findById(cartId).orElse(null);
			if (cartItem != null) {
				cartItem.setStatus(AddToCart.CartStatus.Removed);
				addToCartRepo.save(cartItem);
			}
			return "redirect:/MyCart";
		}

		@PostMapping("/CreateOrder")
		@ResponseBody
		public Map<String, Object> createOrder() throws Exception {
			AllUsers user = (AllUsers) session.getAttribute("loggedInUser");
			List<AddToCart> cartItems = addToCartRepo.findByUserAndStatus(user, AddToCart.CartStatus.Active);

			double amount = cartItems.stream().mapToDouble(AddToCart::getTotalPrice).sum();
			System.err.print(amount);
			// Generate unique receipt ID (e.g., userId + timestamp)
			String receiptId = "txn_" + user.getId() + "_" + System.currentTimeMillis();

			// ✅ Call your RazorpayService
			com.razorpay.Order order = razorpayService.createRazorpayOrder((int) Math.round(amount), receiptId);

			Map<String, Object> response = new HashMap<>();
			response.put("orderId", order.get("id"));
			response.put("amount", order.get("amount")); // paise
			response.put("currency", order.get("currency"));
			response.put("key", "rzp_live_Io1s9ctQtD0G1b"); // ⚠️ frontend needs this
			response.put("userEmail", user.getEmail());
			response.put("userName", user.getName());
			response.put("userPhone", user.getContactNumber());
			return response;
		}

		@PostMapping("/VerifyPayment")
		@ResponseBody
		public Map<String, Object> verifyPayment(
		        @RequestParam String razorpayPaymentId,
		        @RequestParam String razorpayOrderId,
		        @RequestParam String razorpaySignature) throws Exception {

		    Map<String, Object> response = new HashMap<>();

		    // ✅ Prepare Razorpay attributes
		    JSONObject options = new JSONObject();
		    options.put("razorpay_order_id", razorpayOrderId);
		    options.put("razorpay_payment_id", razorpayPaymentId);
		    options.put("razorpay_signature", razorpaySignature);

		    try {
		        // ✅ Verify Razorpay Signature
		        boolean isValid = com.razorpay.Utils.verifyPaymentSignature(options, "HO60ThPu65xyvH7ewH5eVcWp");

		        if (isValid) {
		            AllUsers user = (AllUsers) session.getAttribute("loggedInUser");
		            List<AddToCart> cartItems = addToCartRepo.findByUserAndStatus(user, AddToCart.CartStatus.Active);

		            for (AddToCart cart : cartItems) {
		                cart.setStatus(AddToCart.CartStatus.Ordered);

		                Products p = cart.getProduct();
		                long newQty = p.getQuantity() - cart.getQuantity();
		                p.setQuantity((int) Math.max(newQty, 0)); // prevent negative stock
		                productRepo.save(p);   // update stock

		                // ✅ Create new Order
		                Orders order = new Orders();
		                order.setUsers(user);
		                order.setSeller(p.getSeller());  // assuming Products has `seller`
		                order.setProductName(p.getProductName());
		                order.setImages(new ArrayList<String>(p.getImages()));
		                order.setCategory(p.getCategory());
		                order.setDescription(p.getProductDescription());
		                order.setQuantity((int) cart.getQuantity());
		                order.setPricePerUnit(cart.getPricePerUnit());
		                order.setDiscount(p.getDiscount());
		                order.setFinalPrice(cart.getTotalPrice());
		                order.setPaymentId(razorpayPaymentId);
		                order.setOrderId(System.currentTimeMillis()+"");
		                order.setStatus(Orders.OrderStatus.CONFIRMED);
		                order.setOrderDate(LocalDateTime.now());

		                ordersRepo.save(order); // ✅ save the new order
		                addToCartRepo.save(cart); // ✅ mark cart as ordered
		                whatsappMessageService.OrderConfirmation(order);
		            }
                     
		            response.put("success", true);
		            response.put("message", "✅ Payment Verified & Orders Created!");
		        } else {
		        	System.err.println("Error");
		            response.put("success", false);
		            response.put("message", "❌ Payment verification failed!");
		        }

		    } catch (Exception e) {
		        response.put("success", false);
		        System.err.println("Error : "+e.getMessage());
		        response.put("message", "Error verifying payment: " + e.getMessage());
		    }

		    return response;
		}

	@GetMapping("/MyOrders")	
	public String ShowMyOrders(Model model)
	{
		if(session.getAttribute("loggedInUser")==null) {
			return "redirect:/UserLogin";
		}
		    AllUsers users = (AllUsers) session.getAttribute("loggedInUser");
		    
		    List<Orders> orders = ordersRepo.findAllByUsers(users);
		    model.addAttribute("orders", orders);
		    
			return "User/MyOrders";
	}
	
	@GetMapping("/CancelOrder")
	public String CancelOrder(@RequestParam("id") long orderId, RedirectAttributes attributes)
	{
		try {
			Orders order = ordersRepo.findById(orderId).get();
			if(order.getStatus().equals(OrderStatus.CONFIRMED)) {
				order.setStatus(OrderStatus.CANCELLED);
				ordersRepo.save(order);
			}
			return "redirect:/MyOrders";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/MyOrders";
		}
	}
		
		
	@GetMapping("/Logout")
	public String Logout()
	{
		session.removeAttribute("loggedInUser");
		return "redirect:/UserLogin";
	}

}
