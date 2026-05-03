package com.myproject.TechBazaar.Controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.AllUsers.UserRole;
import com.myproject.TechBazaar.Model.AllUsers.UserStatus;
import com.myproject.TechBazaar.Model.Categories;
import com.myproject.TechBazaar.Model.Enquiry;
import com.myproject.TechBazaar.Model.Orders.OrderStatus;
import com.myproject.TechBazaar.Repository.AllUsersrepository;
import com.myproject.TechBazaar.Repository.CategoryRepository;
import com.myproject.TechBazaar.Repository.EnquiryRepository;
import com.myproject.TechBazaar.Repository.OrdersRepository;
import com.myproject.TechBazaar.Repository.ProductRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Admin")
public class AdminController {
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private AllUsersrepository usersRepo;
	
	@Autowired
	private CategoryRepository categoryRepo;
	
	@Autowired
	private EnquiryRepository enquiryRepo;
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private OrdersRepository ordersRepo;
	
	@GetMapping("/Dashboard")
	public String ShowDashboard(Model model)
	{
		if(session.getAttribute("loggedInAdmin")==null)
		{
			return "redirect:/AdminLogin";
		}
		// ✅ Counts
        model.addAttribute("sellerCount", usersRepo.countByRole(UserRole.SELLER));
        model.addAttribute("buyerCount", usersRepo.countByRole(UserRole.USER));
        model.addAttribute("productCount", productRepo.count());
        model.addAttribute("orderCount", ordersRepo.count());
        model.addAttribute("categoryCount", categoryRepo.count());
        model.addAttribute("enquiryCount", enquiryRepo.count());

        // ✅ Recent Enquiries (last 5)
        List<Enquiry> recentEnquiries = enquiryRepo.findTop5ByOrderByEnquiryDateDesc();
        model.addAttribute("recentEnquiries", recentEnquiries);

        // Orders by status
        long cancelledOrders = ordersRepo.countByStatus(OrderStatus.CANCELLED);
        long confirmedOrders = ordersRepo.countByStatus(OrderStatus.CONFIRMED);
        long deliveredOrders = ordersRepo.countByStatus(OrderStatus.DELIVERED);
        
        model.addAttribute("cancelledOrders", cancelledOrders);
        model.addAttribute("confirmedOrders", confirmedOrders);
        model.addAttribute("deliveredOrders", deliveredOrders);
        
        
     // ✅ Orders data for Chart (monthly orders)
        List<Object[]> stats = ordersRepo.getMonthlyOrderStats();

        Map<Integer, Long> monthCountMap = new HashMap<>();
        for (Object[] row : stats) {
            int monthNumber = ((Number) row[0]).intValue();  // 1-12
            long count = ((Number) row[1]).longValue();
            monthCountMap.put(monthNumber, count);
        }

        List<String> orderMonths = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();

        String[] monthNames = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};

        for (int i = 1; i <= 12; i++) {
            orderMonths.add(monthNames[i - 1]);
            orderCounts.add(monthCountMap.getOrDefault(i, 0L)); // agar nahi mila to 0
        }        
        model.addAttribute("orderMonths", orderMonths);
        model.addAttribute("orderCounts", orderCounts);
		
		return "Admin/Dashboard";
	}
	
	//Manage Buyers
	
	@GetMapping("/ManageBuyers")
	public String ShowManageBuyers(Model model)
	{
		if(session.getAttribute("loggedInAdmin")==null) {
			return "redirect:/AdminLogin";
		}
		    
		    List<AllUsers> buyerList = usersRepo.findAllByRole(UserRole.USER);
		    model.addAttribute("buyerList", buyerList);
		    return "Admin/ManageBuyers";
	}
	
	@GetMapping("/BuyerStatus")
	public String UpdateBuyerStatus(@RequestParam("id")long id, RedirectAttributes attributes)
	{
		AllUsers buyer = usersRepo.findById(id).get();
		
		if (buyer.getStatus().equals(UserStatus.PENDING)) {
			buyer.setStatus(UserStatus.APPROVED);
		}
			else if(buyer.getStatus().equals(UserStatus.APPROVED))	{
				buyer.setStatus(UserStatus.DISABLED);
		}
			else {
				buyer.setStatus(UserStatus.APPROVED);
			}
		usersRepo.save(buyer);
		attributes.addFlashAttribute("msg", "User Status Successfully Updated !!");
		
		return "redirect:/Admin/ManageBuyers";
	}
	
	//Manage Sellers
	
	@GetMapping("/ManageSellers")
	public String ShowManageSellers(Model model)
	{
		if(session.getAttribute("loggedInAdmin")==null) {
			return "redirect:/AdminLogin";
		}
		
		  List<AllUsers> sellerList = usersRepo.findAllByRole(UserRole.SELLER);
		  model.addAttribute("sellerList", sellerList);
		  return "Admin/ManageSellers";
	}
	
	//Product Categories
	
	@GetMapping("/ProductCategories")
	public String ShowProductCategories(Model model)
	{
		if(session.getAttribute("loggedInAdmin")==null)
		{
			return "redirect:/AdminLogin";
		}
		
		List<Categories> categories = categoryRepo.findAll();
		model.addAttribute("categories", categories);
		return "Admin/ProductCategories";
	}
	
	@PostMapping("/ProductCategories")
	public String AddProductCategories(@RequestParam("category") String categoryName, RedirectAttributes attributes)
	{
		try {
			
			if(categoryRepo.existsByCategoryName(categoryName)) {
				attributes.addFlashAttribute("msg", "Category Already Exists!!");
				return "redirect:/Admin/ProductCategories";
				
			}
			Categories category = new Categories();
			category.setCategoryName(categoryName);
			categoryRepo.save(category);
			
			attributes.addFlashAttribute("msg", "Category Successfully Added!!");
			
			
			return "redirect:/Admin/ProductCategories";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Admin/ProductCategories";
		}
	}
	
	@GetMapping("/DeleteCategory")
	public String DeleteCategory(@RequestParam("id")long id)
	{
		categoryRepo.deleteById(id);
		return "redirect:/Admin/ProductCategories";
	}
	
	
	//Change Password
	
	@GetMapping("/ChangePassword")
	public String ShowChangePassword()
	{
		if(session.getAttribute("loggedInAdmin")==null) {
			return "redirect:/AdminLogin";
		}
		return "Admin/ChangePassword";
	}
	@PostMapping("/ChangePassword")
	public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes)
	{
		try {
			String oldPassword = request.getParameter("oldPassword");
			String newPassword = request.getParameter("newPassword");
			String confirmPassword = request.getParameter("confirmPassword");
			
			AllUsers admin= (AllUsers) session.getAttribute("loggedInAdmin");
			
			if(!newPassword.equals(confirmPassword)) {
				attributes.addFlashAttribute("msg", "New Password and Confirm Password didn't match");
				return "redirect:/Admin/ChangePassword";
			}
			
			if(confirmPassword.equals(admin.getPassword()))
			{
				attributes.addFlashAttribute("msg", "Can't Change, Old Password and New Password are same!!");
				return "redirect:/Admin/ChangePassword";
			}
			
			if(oldPassword.equals(admin.getPassword())) {
				admin.setPassword(confirmPassword);
				usersRepo.save(admin);
				session.removeAttribute("loggedInAdmin");
				attributes.addFlashAttribute("msg", "Password Successfully Changed!!");
				return "redirect:/AdminLogin";
				
			}
			else {
				attributes.addFlashAttribute("msg", "Invalid Old Password!!");
				return "redirect:/Admin/ChangePassword";
			}
			
			
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Admin/ChangePassword";
		}
	}
	
	
	@GetMapping("/Enquiries")
	public String viewAllEnquiries(Model model) {
		if(session.getAttribute("loggedInAdmin")==null) {
			return "redirect:/AdminLogin";
		}
	    System.out.println("✅ Enquiries endpoint hit!");
	    model.addAttribute("enquiries", enquiryRepo.findAll());
	    return "Admin/view-enquiries";
	}
	

	
	//Admin Logout
	
	@GetMapping("/Logout")
	public String Logout(RedirectAttributes attributes)
	{
		session.removeAttribute("loggedInAdmin");
		attributes.addFlashAttribute("msg", "Successfully Logged Out!");
		return "redirect:/AdminLogin";
	}

}
