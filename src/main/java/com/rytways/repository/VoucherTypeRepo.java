package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.VoucherType;

@Repository
public interface VoucherTypeRepo extends JpaRepository<VoucherType, Long>{

	List<VoucherType> findByUnit(String unit);

}
