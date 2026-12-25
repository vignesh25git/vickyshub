package com.vickyshub.tax.board;

public record TaxSlabViewDto(String range, Double from, Double upto, Double rate, Double ratePct) {
}
