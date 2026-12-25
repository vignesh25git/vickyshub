package com.vickyshub.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.LeaveDayNote;

public interface LeaveDayNoteRepository extends JpaRepository<LeaveDayNote, Long> {

	List<LeaveDayNote> findByUserIdOrderByNoteDateAsc(Long userId);

	Optional<LeaveDayNote> findByUserIdAndNoteDate(Long userId, LocalDate noteDate);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
