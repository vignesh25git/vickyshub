package com.vickyshub.personal.board;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personal")
public class PersonalBoardController {

	private final PersonalBoardService board;

	public PersonalBoardController(PersonalBoardService board) {
		this.board = board;
	}

	@GetMapping("/board")
	public PersonalBoardDto board(
			Authentication authentication,
			@RequestParam(required = false) String expenseMonth,
			@RequestParam(required = false) String expenseCat,
			@RequestParam(required = false) String expenseSub,
			@RequestParam(required = false) String expenseMode,
			@RequestParam(required = false) String budgetMonth,
			@RequestParam(required = false) String graphMonth,
			@RequestParam(required = false) String graphCat,
			@RequestParam(required = false) Integer upcomingDays) {
		return board.board(authentication.getName(), expenseMonth, expenseCat, expenseSub, expenseMode,
				budgetMonth, graphMonth, graphCat, upcomingDays);
	}
}
