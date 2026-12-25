package com.vickyshub.grocery.common;

import org.springframework.stereotype.Component;

import com.vickyshub.service.UserService;

@Component
public class GroceryUsers {

	private final UserService users;

	public GroceryUsers(UserService users) {
		this.users = users;
	}

	public Long idOf(String username) {
		return users.requireByUsername(username).getId();
	}
}
