package com.vickyshub.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record GroceryOkRequest(@NotEmpty List<String> names) {
}
