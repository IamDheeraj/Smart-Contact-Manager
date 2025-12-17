package smartcontact.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import smartcontact.entity.Contact;
import smartcontact.entity.User;
import smartcontact.helper.Message;
import smartcontact.repo.ContactRepository;
import smartcontact.repo.UserRepo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;




@Controller
@RequestMapping("/user")
public class HomeController {
	
	@Autowired
	private UserRepo userRepo;
	
	
	@Autowired
	private ContactRepository contactRepo;
	
	@ModelAttribute
	public void commonData(Model model, Principal principal) { 
		String name = principal.getName();
		User userDetails = userRepo.getUserByUserName(name);
		

		model.addAttribute("user", userDetails);

	}


	// Home page
	@GetMapping("/index")
	public String userPage(Model model, Principal principal) {
		model.addAttribute("title", "User Dashboard");
		
		
		return "normal/index";
	}


	// add contact page
	@GetMapping("/contact")
	public String addContact(Model model) {
		model.addAttribute("title", "Contact");
		model.addAttribute("contact",new Contact());
		
		return "normal/add-contact";
	}
	
	@PostMapping("/process-contact")
	public String processForm(@ModelAttribute Contact contact,@RequestParam("profileImage") MultipartFile file, Principal principal, HttpSession session) {
		
		try {
		String name = principal.getName();
		
		User userDetails = userRepo.getUserByUserName(name);
		
		if (file.isEmpty()) {
			System.out.println("image is empty");
			contact.setImage("contact.png");
		} else {
			contact.setImage(file.getOriginalFilename());
			
			File saveFile = new ClassPathResource("static/img").getFile();
			
			Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
			
			Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			System.out.println("image is uploaded");
		}
		
		userDetails.getContact().add(contact);
		
		contact.setUser(userDetails);
		
		userRepo.save(userDetails);
		
		session.setAttribute("message", new Message("Contact Successfully added ", "success"));
		
		} catch (Exception e) {
			
			
			System.out.println(e.getMessage());
			e.printStackTrace();
			session.setAttribute("message", new Message("Something went wrong "+e.getMessage(), "danger"));
		}
		
		
		return "normal/add-contact";
		
	}


	@GetMapping("/show-contact/{page}")
	public String showContact(@PathVariable("page") Integer page, Model model, Principal principal) {
		
		model.addAttribute("title", "View-Contact");
		
		String name = principal.getName();
		
		User user = userRepo.getUserByUserName(name);
		
		Pageable pageable = PageRequest.of(page, 5);
		 
		Page<Contact> userContacts = contactRepo.findContactsByUser(user.getId(), pageable);

		model.addAttribute("current", page);
		model.addAttribute("contact", userContacts);
		model.addAttribute("totalPages", userContacts.getTotalPages());
		
		return "normal/view-contact";
		
	}
	
	@GetMapping("/{id}/contact")
	public String userInfo(@PathVariable("id") Integer id, Model model, Principal principal){

		String userName = principal.getName();
		User user = this.userRepo.getUserByUserName(userName);

		Optional<Contact> optionalContact = this.contactRepo.findById(id);


		if (optionalContact.isPresent()) {
			Contact contact = optionalContact.get();
			boolean verifyUser = contact.getUser().getId() == user.getId();

			if (verifyUser) {
				model.addAttribute("title", contact.getName());
				model.addAttribute("contact", contact);
			} else {
				model.addAttribute("contact", null);


				System.out.println("user set to null from inside of nested else block");
			}

		}
		else {
			model.addAttribute("contact", null);
			System.out.println("user set to null");

		}
		return "normal/user-info";
	}

	// Deleting contact with id
	@GetMapping("/Delete/{cid}")
	public String deleteContact(@PathVariable("cid") int cid,Principal principal, HttpSession session){

		try {
			System.out.println(cid);

			String name = principal.getName();
			User userName = userRepo.getUserByUserName(name);

			Optional<Contact> contactId = this.contactRepo.findById(cid);

			Contact contact = contactId.get();

			if (contact.getUser().getId() == userName.getId()) {
				User user = contact.getUser();            // fetching user for unlink to contact
				user.getContact().remove(contact);        // removing user from contact
				contact.setUser(null);                    // setting user to null so contact unlink from user

				userRepo.save(user);                     // saving user entity so update will reflect on database

//			Deleting profile picture of contact


				File deleteFile = new ClassPathResource("static/img").getFile();

				File file1 = new File(deleteFile, contact.getImage());
				file1.delete();


				contactRepo.deleteById(contact.getCId());// deleting contact here

				session.setAttribute("messageForDelete", new Message("Contact Deleted successfully...", "success"));
			}
		}
		catch (Exception e){
			e.printStackTrace();
		}


		return "redirect:/user/show-contact/0";
	}

	// Updating form here this method for only returning view of update form
	@PostMapping("/update-contact/{cid}")
	public String updateForm(@PathVariable("cid") Integer cid, Model model){
		Contact contact = this.contactRepo.findById(cid).get();
		model.addAttribute("title","Update-contact");
		model.addAttribute("contact", contact);




		return "normal/update-form";
	}

		// updating contact details here
		@PostMapping("/process-update")
	public String processForm(@ModelAttribute Contact contact,@RequestParam("profileImage") MultipartFile file, Model model, HttpSession session, Principal principal ){

		// checking multipart file is empty or changed
		try {

			Contact contactDetail = this.contactRepo.findById(contact.getCId()).get();

			if (!file.isEmpty()){

				File deleteFile = new ClassPathResource("static/img").getFile();

				File file1 = new File(deleteFile, contactDetail.getImage());
				file1.delete();



				File saveFile = new ClassPathResource("static/img").getFile();
				Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());

				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				contact.setImage(file.getOriginalFilename());

				System.out.println("image is uploaded");

			}
			else {

				contact.setImage(contactDetail.getImage());

			}


			User user = this.userRepo.getUserByUserName(principal.getName());
			contact.setUser(user);
			this.contactRepo.save(contact);

			session.setAttribute("message", new Message("Contact updated successfully...", "success"));

		}
		catch (Exception e){
			e.printStackTrace();
			session.setAttribute("message", new Message("Contact not updated"+e.getMessage(), "danger"));
		}


		return "redirect:/user/"+contact.getCId()+"/contact";

	}
	// showing profile

	@GetMapping("/show-profile")
	public String showProfile(Model model,Principal principal){
		model.addAttribute("title", "User profile");

		return "normal/user";
	}


	// Deleting user here
	@PostMapping("/{id}/delete")
	public String deleteUser(@PathVariable("id") Integer id, Principal principal){
		String name = principal.getName();
		User userInfo = userRepo.getUserByUserName(name);
		userRepo.delete(userInfo);
		userRepo.save(userInfo);

		return "redirect:/";
	}




}
