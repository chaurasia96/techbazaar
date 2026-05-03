package com.myproject.TechBazaar.Controller;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.Categories;
import com.myproject.TechBazaar.Model.Orders;
import com.myproject.TechBazaar.Model.Orders.OrderStatus;
import com.myproject.TechBazaar.Model.Products;
import com.myproject.TechBazaar.Model.Products.ProductStatus;
import com.myproject.TechBazaar.Repository.AllUsersrepository;
import com.myproject.TechBazaar.Repository.CategoryRepository;
import com.myproject.TechBazaar.Repository.OrdersRepository;
import com.myproject.TechBazaar.Repository.ProductRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Seller")
public class SellerController {
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private CategoryRepository categoryRepo;
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private AllUsersrepository usersrepo;
	
	@Autowired
	private OrdersRepository ordersRepo;
	
	@GetMapping("/Dashboard")
	public String ShowDashboard(Model model)
	{
		if(session.getAttribute("loggedInSeller")==null) 
		{
			return "redirect:/SellerLogin";
		}
AllUsers seller = (AllUsers) session.getAttribute("loggedInSeller");
		
		model.addAttribute("totalProducts", productRepo.countBySeller(seller));
		model.addAttribute("totalOrders", ordersRepo.countBySeller(seller));
		model.addAttribute("completedOrders", ordersRepo.countBySellerAndStatus(seller, OrderStatus.DELIVERED));
		model.addAttribute("cancelledOrders", ordersRepo.countBySellerAndStatus(seller, OrderStatus.CANCELLED));
		
		List<Orders> recentOrders = ordersRepo.findTop5BySellerOrderByOrderDateDesc(seller);
		model.addAttribute("recentOrders", recentOrders);
		
		model.addAttribute("totalRevenue", ordersRepo.getTotalRevenueBySellerId(seller.getId()));
		model.addAttribute("monthlyRevenue", ordersRepo.getCurrentMonthRevenue(seller.getId()));
		model.addAttribute("topProduct", ordersRepo.getMostOrderedProduct(seller.getId()));
		
		BigDecimal inStockRevenue = productRepo.calculateInStockRevenue(seller.getId());
		model.addAttribute("inStockRevenue", inStockRevenue != null ? inStockRevenue : BigDecimal.ZERO);
		    return "Seller/Dashboard";
	}
	
	@GetMapping("/AddProduct")
	public String ShowAddProduct(Model model)
	{
		if(session.getAttribute("loggedInSeller")==null) {
			return "redirect:/SellerLogin";
			
		}
		Products product = new Products();
		model.addAttribute("product", product);
		
		List<Categories> categories = categoryRepo.findAll();
		model.addAttribute("categories", categories);
		return "Seller/AddProduct";
	}
	
	@PostMapping("/AddProduct")
	public String AddProduct(@ModelAttribute("product") Products product, @RequestParam("productImages") MultipartFile[] productImages, RedirectAttributes attributes)
	{
		try {
			if(productImages.length == 0) {
				attributes.addFlashAttribute("msg", "Please select atleast one image!!!");
				return "redirect:/Seller/AddProduct";
			}
			if(productImages.length > 3) {
				attributes.addFlashAttribute("msg", "Select maximum three images!!!");
				return "redirect:/Seller/AddProduct";
			}
			
			String uploadDir = "Public/ProductImages/";
			File folder = new File(uploadDir);
			if(!folder.exists()) {
				folder.mkdir();
			}
			
			List<String> fileNames = new ArrayList<>();
			
			for(MultipartFile file : productImages)
			{
				String storageFileName = System.currentTimeMillis()+"_"+file.getOriginalFilename();
				Path uploadPath = Paths.get(uploadDir, storageFileName);
				
				Files.copy(file.getInputStream(), uploadPath, StandardCopyOption.REPLACE_EXISTING);
				
				fileNames.add(storageFileName);
				
			}
			
			
			AllUsers seller = (AllUsers) session.getAttribute("loggedInSeller");
			
			product.setImages(fileNames);
			product.setSeller(seller);
			product.setStatus(ProductStatus.AVAILABLE);
			
			productRepo.save(product);
			attributes.addFlashAttribute("msg", "Product Successfully Added☑️");
			
			return "redirect:/Seller/AddProduct";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Seller/AddProduct";
		}
	}
	
	@GetMapping("/ManageProduct")
	public String ShowManageProduct(Model model)
	{
		if(session.getAttribute("loggedInSeller")== null) {
		    return "redirect:/SellerLogin";
			
		}
		AllUsers seller = (AllUsers) session.getAttribute("loggedInSeller");
		
		List<Products> productList = productRepo.findAllBySeller(seller);
		model.addAttribute("productList", productList);
		return "Seller/ManageProduct";
	}
	 
	@GetMapping("/UpdateProduct")
	public String ShowUpdateProduct(@RequestParam("id") long id, Model model)
	{
		if(session.getAttribute("loggedInSeller")==null) {
			return "redirect:/SellerLogin";
			
		}
		Products product = productRepo.findById(id).get();
		model.addAttribute("product", product);
		return "Seller/UpdateProduct";
	}
	
	@PostMapping("/UpdateProduct")
	public String UpdateProduct(@ModelAttribute("product") Products product, @RequestParam("productId") long productId, RedirectAttributes attributes)
	{
		try {
			
			Products existingProduct = productRepo.findById(productId).get();
			
			existingProduct.setQuantity(product.getQuantity());
			existingProduct.setDiscount(product.getDiscount());
			existingProduct.setPricePerUnit(product.getPricePerUnit());
			existingProduct.setProductDescription(product.getProductDescription());
			existingProduct.setStatus(ProductStatus.AVAILABLE);
			
			productRepo.save(existingProduct);
			attributes.addFlashAttribute("msg", "Product Successfully Updated!!");
			
			return "redirect:/Seller/ManageProduct";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Seller/UpdateProduct?id="+productId;
		}
	}
	
	//Manage Profile
	 
	@GetMapping("/ManageProfile")
	public String ShowManageProfile(Model model)
	{
		if(session.getAttribute("loggedInSeller")==null) {
			return "redirect:/SellerLogin";
		}
		AllUsers seller = (AllUsers) session.getAttribute("loggedInSeller");
		model.addAttribute("seller", seller);
		
		return "Seller/ManageProfile";
	 
	}
	
	@GetMapping("/ManageOrders")
	public String ShowManageOrders(Model model)
	{
		if(session.getAttribute("loggedInSeller")==null) {
			return "redirect:/SellerLogin";
		}
		
		AllUsers seller = (AllUsers) session.getAttribute("loggedInSeller");
		
		List<Orders> orders = ordersRepo.findAllBySeller(seller);
		model.addAttribute("orders", orders);
		
		return "Seller/ManageOrders";
	}
	
	@GetMapping("/CancelOrder")
	public String CancelOrder(@RequestParam("id")long orderId, RedirectAttributes attributes)
	{
		try {
			Orders order = ordersRepo.findById(orderId).get();
			order.setStatus(OrderStatus.CANCELLED);
			ordersRepo.save(order);
			return "redirect:/Seller/ManagerOrders";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Seller/ManageOrders";
		}
	}
	
	@GetMapping("/UpdateOrder")
	public String UpdateOrder(@RequestParam("id")long orderId, RedirectAttributes attributes)
	{
		try {
			Orders order = ordersRepo.findById(orderId).get();
			if(order.getStatus().equals(OrderStatus.CONFIRMED)) {
				order.setStatus(OrderStatus.DISPATCHED);
			}
			else if(order.getStatus().equals(OrderStatus.DISPATCHED)){
				order.setStatus(OrderStatus.OUT_FOR_DELIVERED);
			}
			else if(order.getStatus().equals(OrderStatus.OUT_FOR_DELIVERED)) {
				order.setStatus(OrderStatus.DELIVERED);
				order.setDeliveryDate(LocalDateTime.now());
			}
			ordersRepo.save(order);
			attributes.addFlashAttribute("msg", "Order Status Successfully Updated");
			return "redirect:/Seller/ManageOrders";
			
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Seller/ManageOrders";
		}
	}
	
	//Change Password
	
		@GetMapping("/ChangePassword")
		public String ShowChangePassword()
		{
			if(session.getAttribute("loggedInSeller")==null) {
				return "redirect:/SellerLogin";
			}
			return "Seller/ChangePassword";
		}
		@PostMapping("/ChangePassword")
		public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes)
		{
			try {
				String oldPassword = request.getParameter("oldPassword");
				String newPassword = request.getParameter("newPassword");
				String confirmPassword = request.getParameter("confirmPassword");
				
				AllUsers seller= (AllUsers) session.getAttribute("loggedInSeller");
				
				if(!newPassword.equals(confirmPassword)) {
					attributes.addFlashAttribute("msg", "New Password and Confirm Password didn't match");
					return "redirect:/Seller/ChangePassword";
				}
				
				if(confirmPassword.equals(seller.getPassword()))
				{
		 			attributes.addFlashAttribute("msg", "Can't Change, Old Password and New Password are same!!");
					return "redirect:/Seller/ChangePassword";
				}
				
				if(oldPassword.equals(seller.getPassword())) {
					seller.setPassword(confirmPassword);
					usersrepo.save(seller);
					session.removeAttribute("loggedInSeller");
					attributes.addFlashAttribute("msg", "Password Successfully Changed!!");
					return "redirect:/SellerLogin";
					
				}
				else {
					attributes.addFlashAttribute("msg", "Invalid Old Password!!");
					return "redirect:/Seller/ChangePassword";
				}
				
				
			} catch (Exception e) {
				attributes.addFlashAttribute("msg", e.getMessage());
				return "redirect:/Seller/ChangePassword";
			}
		}
		
	
	
	
	
	
	
	
	
	
	
	
	
	//Seller logout
	
		@GetMapping("/Logout")
		public String Logout(RedirectAttributes attributes)
		{
			session.removeAttribute("loggedInSeller");
			attributes.addFlashAttribute("msg", "Successfully Logged Out!");
			return "redirect:/SellerLogin";
		} 


}
