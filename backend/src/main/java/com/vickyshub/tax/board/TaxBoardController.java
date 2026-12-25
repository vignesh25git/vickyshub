package com.vickyshub.tax.board;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax/board")
public class TaxBoardController {

	private final TaxBoardService board;

	public TaxBoardController(TaxBoardService board) {
		this.board = board;
	}

	@GetMapping
	public TaxBoardDto board(
			Authentication authentication,
			@RequestParam(required = false) String fy,
			@RequestParam(required = false) Integer takeHomeMonth) {
		return board.board(authentication.getName(), fy, takeHomeMonth);
	}
}
