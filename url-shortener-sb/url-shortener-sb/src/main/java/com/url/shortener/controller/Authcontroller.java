	package com.url.shortener.controller;
	
	import org.springframework.http.ResponseEntity;
	import org.springframework.web.bind.annotation.PostMapping;
	import org.springframework.web.bind.annotation.RequestBody;
	import org.springframework.web.bind.annotation.RequestMapping;
	import org.springframework.web.bind.annotation.RestController;
	
	import com.url.shortener.dto.LoginRequest;
	import com.url.shortener.dto.RegisterRequest;
	import com.url.shortener.models.User;
	import com.url.shortener.service.UserService;
	
	import lombok.AllArgsConstructor;
	import lombok.extern.slf4j.Slf4j;
	
	@RestController
	@RequestMapping("/api/auth")
	@AllArgsConstructor
	@Slf4j
	public class Authcontroller {
	
		private UserService userService;
	
		@PostMapping("/public/register")
		public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
			User user = new User();
			user.setUsername(registerRequest.getUsername());
			user.setPassword(registerRequest.getPassword());
			user.setRole("ROLE_USER");
			user.setEmail(registerRequest.getEmail());
			userService.registerUser(user);
			return ResponseEntity.ok("User created Successfully");
		}
	
		@PostMapping("/public/login")
		public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
			log.info("Logging in Auth Controller");
			return ResponseEntity.ok(userService.authenticateUser(loginRequest));
		}
	
	}
