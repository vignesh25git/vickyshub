package com.vickyshub.grocery.backup;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.grocery.common.GroceryUsers;
import com.vickyshub.grocery.correction.CorrectionService;
import com.vickyshub.grocery.purchase.PurchaseRequest;
import com.vickyshub.grocery.purchase.PurchaseService;

@Service
public class BackupService {

	private final GroceryUsers users;
	private final PurchaseService purchases;
	private final CorrectionService corrections;

	public BackupService(GroceryUsers users, PurchaseService purchases, CorrectionService corrections) {
		this.users = users;
		this.purchases = purchases;
		this.corrections = corrections;
	}

	@Transactional(readOnly = true)
	public BackupRequest export(String username) {
		List<PurchaseRequest> rows = purchases.list(username, null).purchases().stream()
				.map(row -> new PurchaseRequest(
						row.item(), row.price(), row.qty(), row.unit(), row.date(), row.store()))
				.toList();
		return new BackupRequest(rows, corrections.okPairKeys(username));
	}

	@Transactional
	public void load(String username, BackupRequest request) {
		List<PurchaseRequest> clean = validateAll(request);
		Long userId = users.idOf(username);
		corrections.clearForUser(userId);
		purchases.deleteAllForUser(userId);
		for (PurchaseRequest row : clean) {
			purchases.saveForUser(userId, row);
		}
		if (request != null && request.okPairs() != null) {
			for (String pair : request.okPairs()) {
				String[] parts = pair.split("\\|\\|");
				if (parts.length == 2) {
					corrections.markOkForUser(userId, List.of(parts[0], parts[1]));
				}
			}
		}
	}

	public List<PurchaseRequest> validateAll(BackupRequest request) {
		if (request == null || request.purchases() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Backup file has no purchases");
		}
		List<PurchaseRequest> clean = new ArrayList<>();
		int index = 0;
		for (PurchaseRequest row : request.purchases()) {
			index++;
			try {
				clean.add(purchases.validate(row));
			}
			catch (RuntimeException ex) {
				throw new ApiException(HttpStatus.BAD_REQUEST,
						"Backup row " + index + " is invalid: " + ex.getMessage() + ". Existing grocery data was kept.");
			}
		}
		return clean;
	}
}
