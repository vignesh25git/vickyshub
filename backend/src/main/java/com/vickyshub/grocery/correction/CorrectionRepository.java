package com.vickyshub.grocery.correction;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CorrectionRepository extends JpaRepository<CorrectionPair, Long> {

	@Query("select p from CorrectionPair p join fetch p.leftItem join fetch p.rightItem where p.userId = :userId")
	List<CorrectionPair> findByUserId(Long userId);

	boolean existsByUserIdAndLeftItem_IdAndRightItem_Id(Long userId, Long leftItemId, Long rightItemId);

	void deleteByUserId(Long userId);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from CorrectionPair p where p.userId = :userId and (p.leftItem.id = :itemId or p.rightItem.id = :itemId)")
	void deleteForItem(@Param("userId") Long userId, @Param("itemId") Long itemId);
}
