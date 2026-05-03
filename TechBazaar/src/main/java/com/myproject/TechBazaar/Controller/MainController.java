package com.myproject.TechBazaar.Controller;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.TechBazaar.API.SendSms;
import com.myproject.TechBazaar.Model.AllUsers;
import com.myproject.TechBazaar.Model.AllUsers.LoginStatus;
import com.myproject.TechBazaar.Model.AllUsers.UserRole;
import com.myproject.TechBazaar.Model.AllUsers.UserStatus;
import com.myproject.TechBazaar.Model.Enquiry;
import com.myproject.TechBazaar.Model.Enquiry.EnquiryStatus;
import com.myproject.TechBazaar.Repository.AllUsersrepository;
import com.myproject.TechBazaar.Repository.EnquiryRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {
	
	@Autowired
	private AllUsersrepository usersrepo;
	
	@Autowired
	private EnquiryRepository enquiryRepo;
	
	
    @GetMapping("/")
	public String ShowIndex()
	{
		return "index";
	}
    
    //User Registration 
    
    @GetMapping("/UserRegistration")
    public String ShowUserRegistration(Model model)
    {
    	AllUsers user= new AllUsers();
    	model.addAttribute("user", user);
    	return "UserRegistration";
    }
    
    @PostMapping("/UserRegistration")
    public String UserRegistration(@ModelAttribute("user") AllUsers user, @RequestParam("profilePicture") MultipartFile file, RedirectAttributes attributes)
    {
    	try {
    		
    		if(usersrepo.existsByEmail(user.getEmail())) {
    			attributes.addFlashAttribute("error", "User Already Exists!");
    			return "redirect:/UserRegistration";
    		}
    		
    		String storageFileName =System.currentTimeMillis() +"_"+ file.getOriginalFilename();
    		String UploadDir = "Public/ProfilePic/";
    		Path UploadPath = Paths.get(UploadDir);
    		
    		if(!Files.exists(UploadPath)) {
    			Files.createDirectories(UploadPath);
    		}
    		try(InputStream inputStream = file.getInputStream())
    		{
    		    Files.copy(inputStream, Paths.get(UploadDir+storageFileName), StandardCopyOption.REPLACE_EXISTING);
    		}
    		
    		user.setProfilePic(storageFileName);
    		user.setStatus(UserStatus.PENDING);
    		user.setRole(UserRole.USER);
    		user.setLoginStatus(LoginStatus.INACTIVE);
    		user.setRegDate(LocalDateTime.now());
    		
    		usersrepo.save(user);
    		attributes.addFlashAttribute("msg", "Registration Successful");
    		
			return "redirect:/UserRegistration";
		} catch (Exception e) {
			attributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/UserRegistration";
		}
    }
    
    //User Login
    
    @GetMapping("/UserLogin")
    public String ShowUserLogin()
    {
    	return "UserLogin";
    }
    
    @PostMapping("/UserLogin")
    public String UserLogin(HttpServletRequest request, RedirectAttributes attributes,HttpSession session )
    {
    	try {
    		String email = request.getParameter("email");
    		String password = request.getParameter("password");
    		
    		if (!usersrepo.existsByEmail(email)) {
    			attributes.addFlashAttribute("msg","User not found!");
    			return "redirect:/UserLogin";
    		}
    		AllUsers user = usersrepo.findByEmail(email);
    		
    		if(password.equals(user.getPassword()) && user.getRole().equals(UserRole.USER)) {
    			if(user.getStatus().equals(UserStatus.APPROVED)) {
    				session.setAttribute("loggedInUser", user);
    				
    				return "redirect:/Home";
    			}
    			else if(user.getStatus().equals(UserStatus.PENDING)){
    				attributes.addFlashAttribute("msg", "Registration Pending, wait for admin approval");
    			}
    			else {
    				attributes.addFlashAttribute("msg","Login Disabled, please contact admin");
    			}
    		}
    		else {
    			attributes.addFlashAttribute("msg","Invalid User or Wrong Password");
    		}
    		
			return "redirect:/UserLogin";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/UserLogin";
		}
    } 
    
    //Admin Login
    
    @GetMapping("/AdminLogin")
    public String ShowAdminLogin()
    {
    	return "AdminLogin";
    }
    
    @PostMapping("/AdminLogin")
    public String AdminLogin(HttpServletRequest request, RedirectAttributes attributes,HttpSession session)
    {
    	try {
    		String email = request.getParameter("email");
    		String password = request.getParameter("password");
    		
    		if (!usersrepo.existsByEmail(email)) {
    			attributes.addFlashAttribute("msg","User not found!");
    			return "redirect:/AdminLogin";
    		}
    	AllUsers user = usersrepo.findByEmail(email);
		
		if(password.equals(user.getPassword()) && user.getRole().equals(UserRole.ADMIN)) {
			
			session.setAttribute("loggedInAdmin", user);
			return "redirect:/Admin/Dashboard";
		}
			else {
				attributes.addFlashAttribute("msg", "Invalid User");
			}
		return "redirect:/AdminLogin";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/AdminLogin";
		}
    }
    
    //Seller Login
    
    @GetMapping("/SellerLogin")
    public String ShowSellerLogin()
    {
    	return "SellerLogin";
    }
    
    @PostMapping("/SellerLogin")
    public String SellerLogin(HttpServletRequest request, RedirectAttributes attributes, HttpSession session)
    {
    	try {
    		String email = request.getParameter("email");
    		String password = request.getParameter("password");
    		
    		if (!usersrepo.existsByEmail(email)) {
    			attributes.addFlashAttribute("msg","User not found!");
    			return "redirect:/SellerLogin";
    		}
    		AllUsers user = usersrepo.findByEmail(email);
    		
    		if(password.equals(user.getPassword()) && user.getRole().equals(UserRole.SELLER	)) {
    			
    			session.setAttribute("loggedInSeller", user);
    			return "redirect:/Seller/Dashboard";
    		}
    		else {
    			attributes.addFlashAttribute("msg","Invalid User or Wrong Password");
    		}
    		
			return "redirect:/SellerLogin";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/SellerLogin";
		}
    } 
    
    //Contact Us
    
    @GetMapping("/ContactUs")
    public String showContactForm(Model model) {
        model.addAttribute("enquiry", new Enquiry());
        return "ContactUs";
    }

    @PostMapping("/ContactUs")
    public String submitEnquiry(@ModelAttribute Enquiry enquiry, RedirectAttributes redirectAttributes) {
        
    	enquiry.setEnquiryStatus(EnquiryStatus.Pending);
    	enquiry.setEnquiryDate(LocalDateTime.now());
    	enquiryRepo.save(enquiry);
        SendSms sendSms = new SendSms();
        sendSms.sendEnquiryMessage(enquiry.getContactNumber());
        redirectAttributes.addFlashAttribute("msg", "Thank you! Your enquiry has been submitted.");
        return "redirect:/ContactUs";
    }

    //About Us
    
    @GetMapping("/AboutUs")
    public String ShowAboutUs()
    {
    	return "AboutUs";
    }
    
    //Seller Registration
    
    @GetMapping("/SellerRegistration")
    public String showSellerRegistration() {
        
        return "SellerRegistration";  
    }
  
    
    @PostMapping("/SellerRegistration")
    public String registerSeller(@ModelAttribute("seller") AllUsers seller, @RequestParam("profilePicture") MultipartFile file, RedirectAttributes attributes)
    {
    	try {
    		
    		if(usersrepo.existsByEmail(seller.getEmail())) {
    			attributes.addFlashAttribute("error", "User Already Exists!");
    			return "redirect:/SellerRegistration";
    		}
    		
    		String storageFileName =System.currentTimeMillis() +"_"+ file.getOriginalFilename();
    		String UploadDir = "Public/ProfilePic/";
    		Path UploadPath = Paths.get(UploadDir);
    		
    		if(!Files.exists(UploadPath)) {
    			Files.createDirectories(UploadPath);
    		}
    		try(InputStream inputStream = file.getInputStream())
    		{
    		    Files.copy(inputStream, Paths.get(UploadDir+storageFileName), StandardCopyOption.REPLACE_EXISTING);
    		}
    		
    		seller.setProfilePic(storageFileName);
    		seller.setStatus(UserStatus.PENDING);
    		seller.setRole(UserRole.SELLER);
    		seller.setLoginStatus(LoginStatus.INACTIVE);
    		seller.setRegDate(LocalDateTime.now());
    		
    		usersrepo.save(seller);
    		attributes.addFlashAttribute("msg", "Registration Successful");
    		
			return "redirect:/SellerRegistration";
		} catch (Exception e) {
			attributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/SellerRegistration";
		}
    }
    
}
