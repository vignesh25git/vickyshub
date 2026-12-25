package com.vickyshub.tax.board;

import com.vickyshub.tax.holding.TaxHoldingDto;

public record TaxHoldingBoardRow(TaxHoldingDto holding, Double leftQty, Boolean canRemove, String typeLabel) {
}
