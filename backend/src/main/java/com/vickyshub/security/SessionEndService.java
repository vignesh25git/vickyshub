package com.vickyshub.security;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;

@Service
public class SessionEndService {

	private final SessionRegistry sessions;

	public SessionEndService(SessionRegistry sessions) {
		this.sessions = sessions;
	}

	public void endSessions(String username) {
		if (username == null || username.isBlank()) {
			return;
		}
		for (Object principal : sessions.getAllPrincipals()) {
			if (principal != null && username.equalsIgnoreCase(principalName(principal))) {
				for (SessionInformation session : sessions.getAllSessions(principal, false)) {
					session.expireNow();
				}
			}
		}
	}

	private static String principalName(Object principal) {
		if (principal instanceof org.springframework.security.core.userdetails.UserDetails details) {
			return details.getUsername();
		}
		return String.valueOf(principal);
	}
}
