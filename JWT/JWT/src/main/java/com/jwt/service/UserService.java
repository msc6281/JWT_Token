package com.jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jwt.entity.User;
import com.jwt.repository.UserRepository;
import com.jwt.security.service.JwtService;

@Service
public class UserService {
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Autowired
	private JwtService jwtService;

	public User register(User user) {
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		return userRepo.save(user);
	}

	public String login(User user) {
		
		Authentication authenticate = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(user.getUserName(), user.getPassword())
			);
		
		if(authenticate.isAuthenticated()) {
			return jwtService.generateToken(user);
		}
		
		/*User user = userRepo.findByUserName(loginUser.getUserName());
		if(Objects.nonNull(user)) {

			if(loginUser.getUserName().equalsIgnoreCase(user.getUserName()) && passwordEncoder.matches(loginUser.getPassword(), user.getPassword()))
			   return "Login Successful";
			else 
				return "Invalid Password";
		}*/
		
		return "Invalid UserName";
	}
}
