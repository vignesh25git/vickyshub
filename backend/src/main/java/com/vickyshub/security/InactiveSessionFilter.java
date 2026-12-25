package com.vickyshub.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.vickyshub.entity.AccountStatus;
import com.vickyshub.repository.UserAccountRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class InactiveSessionFilter extends OncePerRequestFilter {

	private final UserAccountRepository users;

	public InactiveSessionFilter(UserAccountRepository users) {
		this.users = users;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated() && authentication.getName() != null
				&& !"anonymousUser".equals(authentication.getName())) {
			boolean inactive = users.findByUsername(authentication.getName())
					.map(user -> user.getStatus() != AccountStatus.ACTIVE)
					.orElse(true);
			if (inactive) {
				HttpSession session = request.getSession(false);
				if (session != null) {
					session.invalidate();
				}
				SecurityContextHolder.clearContext();
				response.setStatus(401);
				response.setContentType("application/json");
				response.getWriter().write("{\"message\":\"This login is inactive\"}");
				return;
			}
		}
		filterChain.doFilter(request, response);
	}
}
