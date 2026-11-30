package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.rytways.dto.LoadOptionIntegerDto;
import com.rytways.model.CurrencyMaster;

public interface CurrencyMasterRepo extends JpaRepository<CurrencyMaster, Integer>,JpaSpecificationExecutor<CurrencyMaster>{
	
	
	@Query("select new com.rytways.dto.LoadOptionIntegerDto (cm.currencyId as value, cm.currencyName as label) from CurrencyMaster cm")
	List<LoadOptionIntegerDto> findLoadOptions();

	Optional<CurrencyMaster> findByCurrencyName(String currencyName);

	boolean existsByCurrencyName(String string);
}
