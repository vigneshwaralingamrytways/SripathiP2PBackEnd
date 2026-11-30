package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProductCatalog;

@Repository
public interface ProductRepository
		extends JpaRepository<ProductCatalog, Long>, JpaSpecificationExecutor<ProductCatalog> {

	// @Query("SELECT DISTINCT gsm FROM product_master WHERE quality = :quality",
	// nativeQuery=true)
	// List<String> findDistinctGsmByQuality(@Param("quality") String quality);

	@Query(value = "select DISTINCT gsm from product_master where quality = :quality", nativeQuery = true)
	List<String> findDistinctGsmByQuality(@Param("quality") String quality);

	/*
	 * @Query(value =
	 * "select * from product_master where quality = :quality and gsm= :gsm",
	 * nativeQuery = true) List<ProductMaster>
	 * findByQualityAndGsm(@Param("quality")String quality, @Param("gsm")String
	 * gsm, @Param("regionName")String regionName);
	 */

	@Query(value = "select * from product_master where quality = :quality and machine_name= :machineName", nativeQuery = true)
	Optional<ProductCatalog> findByName(@Param("quality") String quality, @Param("machineName") String machineName);

	@Query(value = "SELECT DISTINCT pm.* FROM product_master pm "
			+ "WHERE pm.quality = :quality AND pm.gsm = :gsm AND pm.color_shade = :colorShade", nativeQuery = true)
	Optional<ProductCatalog> findByQualityAndGsm(@Param("quality") String quality, @Param("gsm") String gsm,
			@Param("colorShade") String colorShade);

	@Query(value = "SELECT DISTINCT rr.price " + "FROM product_master pm " + "JOIN region_rate rr "
			+ "WHERE pm.quality = :quality AND pm.gsm = :gsm AND rr.region_name = :regionName", nativeQuery = true)
	Optional<Double> findPriceByQualityAndGsmAndRegionName(@Param("quality") String quality, @Param("gsm") String gsm,
			@Param("regionName") String regionName);

	@Query(value = "select *  from product_master where machine_name = :machineName", nativeQuery = true)
	List<ProductCatalog> listQualityByUnit(@Param("machineName") String machineName);

	@Query(value = "select * from product_master where quality = :quality", nativeQuery = true)
	Optional<ProductCatalog> findExportProductByName(@Param("quality") String quality);

	/*
	 * @Query(value =
	 * "SELECT gsm_min, gsm_max, sizea_min, sizea_max, sizeb_min, sizeb_max FROM product_master WHERE machine_name = :machineName"
	 * , nativeQuery = true) List<Object[]>
	 * findDetailByMachineName(@Param("machineName") String machineName);
	 */

	List<ProductCatalog> findByMachineName(String machineName);

//	    List<ProductCatalog> findByProductCategoryId(Long productCategoryId);

	Optional<ProductCatalog> findByQualityAndMachineName(String productQuality, String unit);

	List<ProductCatalog> findByProductCategoryIdAndStatus(Long productCategoryId, String string);

	List<ProductCatalog> findByGsmGroupName(String gsmGroupName);

	Optional<ProductCatalog> findFirstByProductCode(String itemCode);

	List<ProductCatalog> findByStatus(String string);

	@Query(value = "SELECT product_code FROM product_catalog WHERE UPPER(quality) = UPPER(:quality)", nativeQuery = true)
	String findByQuality(@Param("quality") String quality);

	@Query(value = "select *  from product_master where machine_name = :machineName order by order_sequence", nativeQuery = true)
	List<ProductCatalog> listQualityByUnitOrderByOrderSequence(@Param("machineName") String machineName);

	List<ProductCatalog> findByStatusOrderByOrderSequence(String string);

	List<ProductCatalog> findByProductCategoryIdAndStatusOrderByOrderSequence(Long productCategoryId, String string);

	List<ProductCatalog> findByProductCategoryIdAndStatusAndProductTypeOrderByOrderSequence(Long productCategoryId,
			String status,String productType);

	List<ProductCatalog> findByStatusAndProductTypeOrderByOrderSequence(String string, String string2);

	List<ProductCatalog> findByProductCategoryId(Long productCategoryId);
	@Query(value = "SELECT * FROM product_catalog WHERE id > :maxId AND id IN(:ids)", nativeQuery = true)
	List<ProductCatalog> findByMaxId(@Param("maxId") Long maxId,@Param("ids") List<Long> ids);

	List<ProductCatalog> findByGroupIdAndStatus(Long sourceGroupId, String string);
}