package smartcontact.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import smartcontact.entity.User;
import smartcontact.repo.UserRepo;

@Service
public class CustomUserDetails implements UserDetailsService {

	@Autowired
	private UserRepo userRepo;
	
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepo.getUserByUserName(username);
		
		if (user==null) {
			throw new UsernameNotFoundException("could not found user");
		
		}
		CustomeUser customeUser = new CustomeUser(user);
		return customeUser;
	}

}
