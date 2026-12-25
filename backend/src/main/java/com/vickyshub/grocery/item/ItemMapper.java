package com.vickyshub.grocery.item;

import org.springframework.stereotype.Component;

@Component
public class ItemMapper {

	public String toName(Item item) {
		return item.getName();
	}
}
