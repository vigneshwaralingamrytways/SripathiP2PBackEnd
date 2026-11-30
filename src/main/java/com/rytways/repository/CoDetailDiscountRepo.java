package com.rytways.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoDetailDiscount;

@Repository
public interface CoDetailDiscountRepo extends JpaRepository<CoDetailDiscount, Long> {

	List<CoDetailDiscount> findByCoDetailIdIn(List<Long> coDetailIdIds);

	void deleteByCoDetailId(Long coDetailIdId);

	List<CoDetailDiscount> findByCoDetailId(Long oldItemId);

	void deleteByCoDetailIdIn(Set<Long> deletedItemIds);
}
