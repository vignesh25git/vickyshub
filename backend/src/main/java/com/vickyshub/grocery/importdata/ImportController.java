package com.vickyshub.grocery.importdata;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.grocery.purchase.PurchaseRequest;

@RestController
@RequestMapping("/api/grocery")
public class ImportController {

	private final ImportService imports;

	public ImportController(ImportService imports) {
		this.imports = imports;
	}

	@PostMapping("/import")
	public ImportResponse importBill(Authentication authentication, @RequestBody List<PurchaseRequest> purchases) {
		return imports.importPurchases(authentication.getName(), purchases);
	}
}
