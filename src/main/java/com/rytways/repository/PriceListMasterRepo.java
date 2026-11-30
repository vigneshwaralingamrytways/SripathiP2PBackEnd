package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PriceListMaster;


@Repository
public interface PriceListMasterRepo extends JpaRepository<PriceListMaster, Long>, JpaSpecificationExecutor<PriceListMaster> {

	 Optional<PriceListMaster> findByProductIdAndRegionNameAndGsmRangeAndValidFromAndValidTo(
	            Long productId, String regionName, String gsmRange, LocalDate validFrom, LocalDate validTo
	    );

	Optional<PriceListMaster> findByProductIdAndGroupIdAndRegionNameAndGsmRangeAndValidFromAndValidTo(Long id,
			Long groupId, String regionName, String gsm, LocalDate validFrom, LocalDate validTo);

	List<PriceListMaster> findByRegionNameAndProductIdAndValidToGreaterThanEqual(String region, Long id, LocalDate validTo);

}