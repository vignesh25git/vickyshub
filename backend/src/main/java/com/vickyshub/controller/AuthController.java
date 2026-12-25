package com.vickyshub.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.dto.CsrfTokenResponse;
import com.vickyshub.dto.LoginRequest;
import com.vickyshub.dto.UserResponse;
import com.vickyshub.exception.ApiException;
import com.vickyshub.security.LoginAttemptService;
import com.vickyshub.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;
	private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
	private final LoginAttemptService loginAttempts;
	private final UserService users;

	public AuthController(
			AuthenticationManager authenticationManager,
			SecurityContextRepository securityContextRepository,
			SessionAuthenticationStrategy sessionAuthenticationStrategy,
			LoginAttemptService loginAttempts,
			UserService users) {
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
		this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
		this.loginAttempts = loginAttempts;
		this.users = users;
	}

	@GetMapping("/csrf")
	public CsrfTokenResponse csrf(CsrfToken token) {
		return new CsrfTokenResponse(token.getToken(), token.getHeaderName());
	}

	@PostMapping("/login")
	public UserResponse login(
			@Valid @RequestBody LoginRequest request,
			HttpServletRequest httpRequest,
			HttpServletResponse httpResponse) {
		String username = request.username().trim();
		if (loginAttempts.blocked(username)) {
			throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many failed sign-in attempts. Try again later.");
		}
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(username, request.password()));
			SecurityContext context = SecurityContextHolder.createEmptyContext();
			context.setAuthentication(authentication);
			SecurityContextHolder.setContext(context);
			securityContextRepository.saveContext(context, httpRequest, httpResponse);
			sessionAuthenticationStrategy.onAuthentication(authentication, httpRequest, httpResponse);
			loginAttempts.succeeded(username);
			return UserResponse.from(users.requireByUsername(authentication.getName()));
		}
		catch (DisabledException ex) {
			throw new ApiException(HttpStatus.FORBIDDEN, "This login is inactive");
		}
		catch (BadCredentialsException ex) {
			loginAttempts.failed(username);
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Username or password is incorrect");
		}
	}

	@GetMapping("/me")
	public UserResponse me(Authentication authentication) {
		return UserResponse.from(users.requireByUsername(authentication.getName()));
	}

	@PostMapping("/logout")
	public void logout(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		SecurityContextHolder.clearContext();
	}
}
