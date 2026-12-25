package com.vickyshub.grocery.correction;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record CorrectionOkRequest(@NotEmpty List<String> names) {
}
