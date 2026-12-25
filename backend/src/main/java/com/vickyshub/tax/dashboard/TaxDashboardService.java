package com.vickyshub.tax.dashboard;

import org.springframework.stereotype.Service;

import com.vickyshub.tax.calc.TaxCalc;
import com.vickyshub.tax.common.TaxComputeDto;
import com.vickyshub.tax.common.TaxStore;

@Service
public class TaxDashboardService {

	private final TaxStore store;

	public TaxDashboardService(TaxStore store) {
		this.store = store;
	}

	public TaxComputeDto compute(String username, String fy) {
		return TaxCalc.compute(store.document(username), fy);
	}

	public TaxDashboardDto dashboard(String username) {
		return TaxCalc.dashboard(store.document(username));
	}
}
