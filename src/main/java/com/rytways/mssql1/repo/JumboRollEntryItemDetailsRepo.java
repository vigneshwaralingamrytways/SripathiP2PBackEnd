package com.rytways.mssql1.repo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.mssql1.model.JumboRollEntryItemDetails;

@Repository
public interface JumboRollEntryItemDetailsRepo extends JpaRepository<JumboRollEntryItemDetails, Integer> {

	@Query("SELECT COALESCE(SUM(j.REELWEIGTH),0) FROM JumboRollEntryItemDetails j WHERE j.ITEMCODE = :itemCode AND j.ORDERNO = :orderNo")
	BigDecimal findTotalByITEMCODEAndORDERNO(@Param("itemCode") String itemCode, @Param("orderNo") String orderNo);

	@Query(value = "SELECT SUBSTRING(j.ITEMCODE,1,3) AS itemPrefix, COALESCE(SUM(j.REELWEIGTH),0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j " + "GROUP BY SUBSTRING(j.ITEMCODE,1,3)", nativeQuery = true)
	List<Object[]> findTotalProducedGroupByProduct();

	@Query(value = "SELECT SUBSTRING(j.ITEMCODE, 4, 3) AS gsmPart, COALESCE(SUM(j.REELWEIGTH), 0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j "
			+ "WHERE UPPER(SUBSTRING(j.ITEMCODE, 1, 3)) = UPPER(:quality) "
			+ "GROUP BY SUBSTRING(j.ITEMCODE, 4, 3)", nativeQuery = true)
	List<Object[]> findTotalProducedGroupByProductAndGsm(@Param("quality") String quality);

//	@Query(value = "SELECT " + "SUBSTRING(j.ITEMCODE, 10, 4) AS sizeA, " + "SUBSTRING(j.ITEMCODE, 14, 4) AS sizeB, "
//			+ "COALESCE(SUM(j.REELWEIGTH), 0) AS totalWeight " + "FROM Production.JumboRollEntryItemDetails j "
//			+ "WHERE UPPER(SUBSTRING(j.ITEMCODE, 1, 3)) = UPPER(:quality) " + "AND SUBSTRING(j.ITEMCODE, 4, 3) = :GSM "
//			+ "GROUP BY SUBSTRING(j.ITEMCODE, 10, 4), SUBSTRING(j.ITEMCODE, 14, 4)", nativeQuery = true)
//	List<Object[]> findTotalProducedGroupBySizeAndGsm(@Param("quality") String quality, @Param("GSM") BigDecimal GSM);

	@Query(value = "SELECT " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ITEMCODE, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 10, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeA, " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ITEMCODE, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 14, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeB, " + "  COALESCE(SUM(j.REELWEIGTH), 0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j "
			+ "WHERE UPPER(SUBSTRING(j.ITEMCODE, 1, 3)) = UPPER(:quality) "
			+ "  AND SUBSTRING(j.ITEMCODE, 4, 3) = :GSM " + "GROUP BY "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 10, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1)), "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 14, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1))", nativeQuery = true)
	List<Object[]> findTotalProducedGroupBySizeAndGsm(@Param("quality") String quality, @Param("GSM") BigDecimal GSM);

	@Query(value = "SELECT COALESCE(SUM(j.REELWEIGTH),0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j WHERE (:fromDate IS NULL OR j.CREATEDON >= :fromDate) AND (:toDate IS NULL OR j.CREATEDON <= :toDate) ", nativeQuery = true)
	Double findTotalProduced(@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	@Query(value = "SELECT j.ORDERNO,COALESCE(SUM(j.REELWEIGTH),0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j WHERE j.ORDERNO IN :orderNos GROUP BY j.ORDERNO", nativeQuery = true)
	List<Object[]> getProduced(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT COALESCE(SUM(j.REELWEIGTH),0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j WHERE j.ORDERNO IN :orderNos", nativeQuery = true)
	BigDecimal getProducedTotal(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT LEFT(j.ITEMCODE,3) AS QUALITY,COALESCE(SUM(j.REELWEIGTH),0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j WHERE j.ORDERNO IN :orderNos GROUP BY LEFT(j.ITEMCODE,3)", nativeQuery = true)
	List<Object[]> getProducedOrderByProduct(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT CAST(SUBSTRING(j.ITEMCODE,4,3) AS DECIMAL(10,1)) AS GSM,COALESCE(SUM(j.REELWEIGTH),0)"
			+ " AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j WHERE j.ORDERNO IN :orderNos AND LEFT(j.ITEMCODE,3)=:quality "
			+ "GROUP BY SUBSTRING(j.ITEMCODE,4,3)", nativeQuery = true)
	List<Object[]> getProducedOrderByGsm(@Param("orderNos") List<String> orderNos, @Param("quality") String quality);

	@Query(value = "SELECT " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ITEMCODE, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 10, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeA, " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ITEMCODE, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 14, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeB, " + "  COALESCE(SUM(j.REELWEIGTH), 0) AS totalWeight "
			+ "FROM Production.JumboRollEntryItemDetails j "
			+ "WHERE j.ORDERNO IN :orderNos AND UPPER(SUBSTRING(j.ITEMCODE, 1, 3)) = UPPER(:quality) "
			+ "  AND SUBSTRING(j.ITEMCODE, 4, 3) = :gsm " + "GROUP BY "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 10, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1)), "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ITEMCODE, 14, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1))", nativeQuery = true)
	List<Object[]> getProducedOrderBySize(@Param("orderNos") List<String> orderNos, @Param("quality") String quality,
			@Param("gsm") BigDecimal gsm);

	@Query("SELECT j.ITEMCODE,j.ORDERNO,COALESCE(SUM(j.REELWEIGTH),0) FROM JumboRollEntryItemDetails j GROUP BY j.ITEMCODE,j.ORDERNO")
	List<Object[]> findTotalGroupByITEMCODEANDINDENTNO();

}
