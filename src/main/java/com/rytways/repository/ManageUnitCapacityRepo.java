package com.rytways.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.rytways.model.ManageUnitCapacity;

public interface ManageUnitCapacityRepo extends JpaRepository<ManageUnitCapacity, Long> {

	@Query("SELECT qty from ManageUnitCapacity u WHERE u.unit =:unit")
	BigDecimal findQtyByUnit(String unit);

}