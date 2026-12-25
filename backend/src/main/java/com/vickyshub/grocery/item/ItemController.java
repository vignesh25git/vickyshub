package com.vickyshub.grocery.item;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grocery")
public class ItemController {

	private final ItemService items;

	public ItemController(ItemService items) {
		this.items = items;
	}

	@GetMapping("/items")
	public List<String> items(Authentication authentication) {
		return items.names(authentication.getName());
	}

	@GetMapping("/items/history")
	public ItemHistoryResponse history(Authentication authentication, @RequestParam String name) {
		return items.history(authentication.getName(), name);
	}
}
