package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.PriceListMasterItem;

@Repository
public interface PriceListMasterItemRepo
		extends JpaRepository<PriceListMasterItem, Long>, JpaSpecificationExecutor<PriceListMasterItem> {

	Optional<PriceListMasterItem> findByPriceIdAndProductIdAndGsmRange(Long priceId, Long productId, String gsmRange);

	List<PriceListMasterItem> findByPriceId(long priceId);

	List<PriceListMasterItem> findByPriceIdAndGroupId(long priceId, Long groupId);

	List<PriceListMasterItem> findByGroupId(Long groupId);

	List<PriceListMasterItem> findByPriceIdAndProductId(long priceId, Long productId);

	List<PriceListMasterItem> findByRegionNameAndProductIdAndPriceListMaster_ValidToGreaterThanEqual(String region,
			Long id, LocalDate now);

	List<PriceListMasterItem> findByRegionNameAndProductIdAndPriceListMaster_PriceStatusAndPriceListMaster_ValidToGreaterThanEqual(
			String region, Long id, String string, LocalDate now);

	List<PriceListMasterItem> findByRegionNameAndProductIdAndPriceListMaster_PriceStatusAndPriceListMaster_PriceListNameIdAndPriceListMaster_ValidToGreaterThanEqual(
			String region, Long id, String string, Long priceListNameId, LocalDate now);

	
	@Query("SELECT i FROM PriceListMasterItem i JOIN FETCH i.priceListMaster m WHERE i.productId = :productId")
	List<PriceListMasterItem> findByProductIdWithMaster(@Param("productId") Long productId);

	@Query("SELECT i FROM PriceListMasterItem i JOIN FETCH i.priceListMaster m WHERE i.groupId = :groupId")
	List<PriceListMasterItem> findByGroupIdWithMaster(@Param("groupId") Long groupId);

	@Query("SELECT DISTINCT i.groupId FROM PriceListMasterItem i WHERE i.groupId IS NOT NULL")
	List<Long> findAllDistinctGroupIds();
}
