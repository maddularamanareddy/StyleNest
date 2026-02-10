package com.kodnest.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.kodnest.entity.User;
import com.kodnest.repository.UserRepository;

@Service
public class UserserviceImplementation implements UserService {
	
	private final UserRepository userrepository;
	private final BCryptPasswordEncoder passwordencode;
	
	public UserserviceImplementation(UserRepository userrepository,BCryptPasswordEncoder passwordencode) {
		this.userrepository=userrepository;
		this.passwordencode= passwordencode;
	}
	
	

	@Override
	public User registerUser(User user) {
		if (userrepository.findByUsername(user.getUsername()).isPresent()) {
		    throw new RuntimeException("Username already exists");
		}

		if (userrepository.findByEmail(user.getEmail()).isPresent()) {
		    throw new RuntimeException("Email already exists");
		}
		user.setPassword(passwordencode.encode(user.getPassword()));
		
		return userrepository.save(user);

	}



	@Override
	public void forgotPassword(String email, String newPassword) {
                   User user = userrepository.findByEmail(email)
	                .orElseThrow(() -> new RuntimeException("Email not registered"));

	        user.setPassword(passwordencode.encode(newPassword));
	        userrepository.save(user);
	    }
		
	
}
