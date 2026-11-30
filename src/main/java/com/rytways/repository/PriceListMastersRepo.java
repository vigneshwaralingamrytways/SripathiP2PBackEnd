package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.PriceListMasters;

@Repository
public interface PriceListMastersRepo
		extends JpaRepository<PriceListMasters, Long>, JpaSpecificationExecutor<PriceListMasters> {

	Optional<PriceListMasters> findByProductCategoryIdAndRegionNameAndValidFromAndValidTo(Long productCategoryId,
			String regionName, LocalDate validFrom, LocalDate validTo);

	List<PriceListMasters> findByProductCategoryIdAndValidFromAndValidTo(Long productCategoryId, LocalDate oldValidFrom,
			LocalDate oldValidTo);

	@Modifying
	@Query("UPDATE PriceListMasters p SET p.validTo = :newValidTo " + "WHERE p.productCategoryId = :productCategoryId "
			+ "AND p.validFrom = :oldValidFrom " + "AND p.validTo = :oldValidTo")
	void updateValidToByProductCategoryAndDates(@Param("productCategoryId") Long productCategoryId,
			@Param("oldValidFrom") LocalDate oldValidFrom, @Param("oldValidTo") LocalDate oldValidTo,
			@Param("newValidTo") LocalDate newValidTo);

	@Modifying
	@Query("UPDATE PriceListMasters p SET p.validTo = :newValidTo " + "WHERE p.productCategoryId = :productCategoryId "
			+ "AND p.validFrom = :oldValidFrom " + "AND p.validTo = :oldValidTo " + "AND p.regionName IN :regionNames")
	void updateValidToByProductCategoryAndDatesAndRegionNameIn(@Param("productCategoryId") Long productCategoryId,
			@Param("oldValidFrom") LocalDate oldValidFrom, @Param("oldValidTo") LocalDate oldValidTo,
			@Param("newValidTo") LocalDate newValidTo, @Param("regionNames") Set<String> regionNames);

	Optional<PriceListMasters> findByProductCategoryIdAndRegionNameAndValidFromLessThanEqualAndValidToGreaterThanEqual(
			Long productCategoryId, String regionName, LocalDate validFrom, LocalDate validTo);

	@Query("SELECT p FROM PriceListMasters p " + "WHERE p.productCategoryId = :productCategoryId "
			+ "AND p.regionName = :regionName " + "AND p.validFrom <= :validTo " + "AND p.validTo >= :validFrom")
	Optional<PriceListMasters> findOverlappingPriceList(@Param("productCategoryId") Long productCategoryId,
			@Param("regionName") String regionName, @Param("validFrom") LocalDate validFrom,
			@Param("validTo") LocalDate validTo);

	List<PriceListMasters> findByRegionNameAndPriceStatusAndValidToGreaterThanEqual(String region, String string,
			LocalDate now);

	List<PriceListMasters> findByRegionNameAndPriceStatus(String region, String string);

	List<PriceListMasters> findByProductCategoryIdAndRegionName(Long categoryId, String regionName);

	@Query("SELECT p FROM PriceListMasters p ORDER BY p.priceId desc")
	List<PriceListMasters> findAllOrderByPriceIdDesc();

//	@Query("SELECT p FROM PriceListMasters p  where price_status='Created' ORDER BY p.priceId desc")
//	List<PriceListMasters> findAllOrderByPriceIdDesc1();

	@Query("SELECT p FROM PriceListMasters p " + "WHERE p.productCategoryId = :productCategoryId "
			+ " AND p.priceStatus != 'Rejected'" + "AND p.priceListNameId = :priceListNameId "
			+ "AND p.validFrom <= :validTo " + "AND p.validTo >= :validFrom")
	Optional<PriceListMasters> findOverlappingPriceList(@Param("productCategoryId") Long productCategoryId,
			@Param("priceListNameId") Long priceListNameId, @Param("validFrom") LocalDate validFrom,
			@Param("validTo") LocalDate validTo);
//	@Query("SELECT p FROM PriceListMasters p " + "WHERE p.productCategoryId = :productCategoryId "
//			+ "AND p.priceListNameId = :priceListNameId " + "AND p.regionName = :regionName "
//			+ "AND p.priceStatus = 'Approved' " + "AND p.validFrom <= :validTo " + "AND p.validTo >= :validFrom")
//	Optional<PriceListMasters> findOverlappingPriceList(@Param("productCategoryId") Long productCategoryId,
//			@Param("priceListNameId") Long priceListNameId, @Param("regionName") String regionName,
//			@Param("validFrom") LocalDate validFrom, @Param("validTo") LocalDate validTo);

	@Modifying
	@Query("UPDATE PriceListMasters p SET p.validTo = :newValidTo " + "WHERE p.productCategoryId = :productCategoryId "
			+ "AND p.validFrom = :oldValidFrom " + "AND p.validTo = :oldValidTo "
			+ "AND p.priceListNameId IN :priceListNameIds")
	void updateValidToByProductCategoryAndDatesAndPriceListNameIdIn(@Param("productCategoryId") Long productCategoryId,
			@Param("oldValidFrom") LocalDate oldValidFrom, @Param("oldValidTo") LocalDate oldValidTo,
			@Param("newValidTo") LocalDate newValidTo, @Param("priceListNameIds") Set<Long> priceListNameIds);

	List<PriceListMasters> findByProductCategoryIdAndPriceListNameId(Long categoryId, Long priceListNameId);

	Optional<PriceListMasters> findByProductCategoryIdAndPriceListNameIdAndValidFromAndValidTo(Long categoryId,
			Long priceListNameId, LocalDate oldFrom, LocalDate oldTo);

	List<PriceListMasters> findByProductCategoryIdAndRegionNameAndPriceListNameId(Long categoryId, String regionName,
			Long priceListNameId);

	List<PriceListMasters> findByRegionNameAndPriceStatusAndPriceListNameIdIn(String region, String string,
			List<Long> priceListNameIds);

	List<PriceListMasters> findByRegionNameAndPriceStatusAndPriceListNameId(String region, String string,
			Long priceListNameId);

	List<PriceListMasters> findByProductCategoryIdInAndPriceListNameIdInAndPriceStatus(List<Long> mappedCategoryIds,
			List<Long> mappedPriceListNameIds, String string);

	Optional<PriceListMasters> findByProductCategoryIdAndRegionNameAndPriceListNameIdAndValidFromAndValidTo(
			Long categoryId, String region, Long priceListNameId, LocalDate oldFrom, LocalDate oldTo);

	Optional<PriceListMasters> findByProductCategoryIdAndRegionNameAndPriceListNameIdAndValidFromAndValidToAndPriceStatusOrderByPriceIdDesc(
			Long productCategoryId, String regionName, Long priceListNameId, LocalDate validFrom, LocalDate validTo,
			String priceStatus);

	long countByProductCategoryIdAndPriceListNameIdAndPriceStatusAndValidToGreaterThanEqual(Long productCategoryId,
			Long priceListNameId, String priceStatus, LocalDate validTo);

	List<PriceListMasters> findByRegionNameAndPriceListNameIdIn(String regionName, List<Long> priceListNameIds);

	@Query("SELECT p.priceId " + "FROM PriceListMasters p " + "WHERE p.priceStatus = 'Approved' "
			+ "AND p.productCategoryId IN :categoryIds " + "AND p.priceListNameId IN :priceListNameIds " + "AND ("
			+ "       (p.validFrom <= :today AND p.validTo >= :today) " + "       OR p.validFrom > :today" + "    )")
	List<Long> findPendingAcknowledgementPriceIds(@Param("categoryIds") List<Long> categoryIds,
			@Param("priceListNameIds") List<Long> priceListNameIds, @Param("today") LocalDate today);

//
//	@Query("SELECT DISTINCT p FROM PriceListMasters p " + "WHERE p.productCategoryId = :productCategoryId "
//			+ "AND p.priceStatus IN ('Created') " + "ORDER BY p.validFrom DESC")
//	List<PriceListMasters> findPriceListsByProductCategoryId(@Param("productCategoryId") Long productCategoryId);
	@Query("SELECT p FROM PriceListMasters p " + "WHERE p.productCategoryId = :productCategoryId "
//			+ "AND p.priceStatus = 'Created' " 
			+ "AND p.validFrom = (" + "   SELECT MAX(p2.validFrom) FROM PriceListMasters p2 "
			+ "   WHERE p2.productCategoryId = p.productCategoryId " + "   AND p2.regionName = p.regionName "
			+ "   AND p2.priceListNameId = p.priceListNameId " + " "
//					+ "  AND p2.priceStatus = 'Created'" 
			+ ") " + "ORDER BY p.validFrom DESC")
	List<PriceListMasters> findPriceListsByProductCategoryId(@Param("productCategoryId") Long productCategoryId);
}
