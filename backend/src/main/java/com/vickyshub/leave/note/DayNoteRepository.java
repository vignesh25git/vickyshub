package com.vickyshub.leave.note;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DayNoteRepository extends JpaRepository<DayNote, Long> {

	List<DayNote> findByUserIdOrderByNoteDateAsc(Long userId);

	Optional<DayNote> findByUserIdAndNoteDate(Long userId, LocalDate noteDate);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
