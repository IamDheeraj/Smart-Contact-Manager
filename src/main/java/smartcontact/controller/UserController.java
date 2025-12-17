package smartcontact.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import smartcontact.entity.User;
import smartcontact.helper.Message;
import smartcontact.repo.UserRepo;


@Controller
public class UserController {
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private UserRepo userRepo;
	
	@RequestMapping("/")
	public String home(Model model) {
		model.addAttribute("title","Home-Page");
		return "home";
	}
	
	
	@GetMapping("/signin")
	public String login(Model model) {
		model.addAttribute("title", "Login-page");
		return"login";
	}
	
	
	@RequestMapping("/about")
	public String about(Model model) {
		model.addAttribute("title", "About-page");
		return"about";
	}
	
	@RequestMapping("/signup")
	public String signup(Model model) {
		User user = new User();
		model.addAttribute("title", "Register here");
		model.addAttribute("user", user);
		return"signup";
	}
	
	@PostMapping("/do_register")
	public String registerUser(@ModelAttribute("user") User user,@RequestParam(value = "agreement",defaultValue = "false") boolean agreement, Model model, HttpSession session ) {
		
		try {
			
			if(!agreement) {
				System.out.println("You have not agreed terms and conditions");
				throw new Exception("You have not agreed terms and conditions");
			}
			
			
			user.setRole("ROLE_USER");
			user.setEnabled(true);
			user.setImageUrl("default.png");
			user.setPassword(passwordEncoder.encode(user.getPassword()));
			
			
			System.out.println("Agreement "+agreement);
			System.out.println("USER"+ user);
			
			User saveUser = this.userRepo.save(user);
			
			model.addAttribute("user", new User());
			session.setAttribute("message", new Message("Successfully Registered!", "alert-success"));
			return "signup";
			
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("user", new User());
			session.setAttribute("message", new Message("something went wrong "+e.getMessage(), "alert-danger"));
			
			
			return "signup";
		}
		
		
	}
	
}
