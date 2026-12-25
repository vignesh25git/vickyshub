package com.vickyshub.grocery.correction;

import com.vickyshub.grocery.item.Item;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "grocery", name = "correction_pair")
public class CorrectionPair {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "left_item_id", nullable = false)
	private Item leftItem;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "right_item_id", nullable = false)
	private Item rightItem;

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Item getLeftItem() {
		return leftItem;
	}

	public void setLeftItem(Item leftItem) {
		this.leftItem = leftItem;
	}

	public Item getRightItem() {
		return rightItem;
	}

	public void setRightItem(Item rightItem) {
		this.rightItem = rightItem;
	}
}
