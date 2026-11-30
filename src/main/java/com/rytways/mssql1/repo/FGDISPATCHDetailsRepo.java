package com.rytways.mssql1.repo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.mssql1.model.FGDISPATCHDetails;

@Repository
public interface FGDISPATCHDetailsRepo extends JpaRepository<FGDISPATCHDetails, Long> {

	@Query("SELECT COALESCE(SUM(d.Weight),0) FROM FGDISPATCHDetails d WHERE d.ItemCode= :itemCode AND d.ordernumber= :orderNo AND d.LotNo != 'ST'")
	BigDecimal findDispatchDateAndTotalWeightByITEMCODEAndORDERNOAndLotNoNotST(@Param("itemCode") String newItemCode,
			@Param("orderNo") String indentNo);

//	@Query(value = "SELECT LEFT(d.ItemCode,3) AS itemPrefix, COALESCE(SUM(d.Weight),0) "
//			+ "FROM Allocation.FGDISPATCHDetails d " + "WHERE d.LotNo != 'ST' "
//			+ "GROUP BY LEFT(d.ItemCode,3)", nativeQuery = true)
//	List<Object[]> findTotalDispatchedGroupByProduct();

	@Query("SELECT d.ProductDescription,COALESCE(SUM(d.Weight),0) " + "FROM FGDISPATCHDetails d "
			+ "WHERE d.LotNo != 'ST' " + "GROUP BY d.ProductDescription")
	List<Object[]> findTotalDispatchedGroupByProduct();

	@Query("SELECT SUBSTRING(d.ItemCode,4,3) AS itemPrefix,COALESCE(SUM(d.Weight),0) " + "FROM FGDISPATCHDetails d "
			+ "WHERE d.LotNo != 'ST' AND UPPER(d.ProductDescription) =UPPER(:quality) "
			+ "GROUP BY SUBSTRING(d.ItemCode,4,3)")
	List<Object[]> findTotalDispatchedGroupByProductAndGsm(@Param("quality") String quality);

//	@Query(value = "SELECT " + "SUBSTRING(j.ItemCode, 10, 4) AS sizeA, " + "SUBSTRING(j.ItemCode, 14, 4) AS sizeB, "
//			+ "COALESCE(SUM(j.Weight), 0) AS totalWeight " + "FROM Allocation.FGDISPATCHDetails j "
//			+ "WHERE j.LotNo != 'ST' AND  UPPER(j.ProductDescription) = UPPER(:quality) "
//			+ "AND SUBSTRING(j.ItemCode, 4, 3) = :GSM "
//			+ "GROUP BY SUBSTRING(j.ItemCode, 10, 4), SUBSTRING(j.ItemCode, 14, 4)", nativeQuery = true)
//	List<Object[]> findTotalDispatchedGroupBySizeAndGsm(@Param("quality") String quality, @Param("GSM") BigDecimal GSM);
	@Query(value = "SELECT " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ItemCode, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 10, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeA, " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ItemCode, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 14, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeB, " + "  COALESCE(SUM(j.Weight), 0) AS totalWeight "
			+ "FROM Allocation.FGDISPATCHDetails j " + "WHERE j.LotNo != 'ST' "
			+ "  AND UPPER(j.ProductDescription) = UPPER(:quality) " + "  AND SUBSTRING(j.ItemCode, 4, 3) = :GSM "
			+ "GROUP BY "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 10, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1)), "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 14, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1))", nativeQuery = true)
	List<Object[]> findTotalDispatchedGroupBySizeAndGsm(@Param("quality") String quality, @Param("GSM") BigDecimal GSM);

	@Query("SELECT COALESCE(SUM(d.Weight),0) " + "FROM FGDISPATCHDetails d "
			+ "WHERE d.LotNo != 'ST' AND (:fromDate IS NULL OR d.CreatedOn >= :fromDate) AND (:toDate IS NULL OR d.CreatedOn <= :toDate)")
	Double findTotalDispatched(@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	@Query("SELECT d.ordernumber,COALESCE(SUM(d.Weight),0) " + "FROM FGDISPATCHDetails d "
			+ "WHERE d.LotNo != 'ST' AND d.ordernumber IN :orderNos GROUP BY d.ordernumber")
	List<Object[]> getDispatched(@Param("orderNos") List<String> orderNos);

	@Query("SELECT COALESCE(SUM(d.Weight),0) " + "FROM FGDISPATCHDetails d "
			+ "WHERE d.LotNo != 'ST' AND d.ordernumber IN :orderNos")
	BigDecimal getDispatchedTotal(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT LEFT(d.ItemCode,3) AS QUALITY,COALESCE(SUM(d.Weight),0) " + "FROM "
			+ "Allocation.FGDISPATCHDetails d "
			+ "WHERE d.LotNo != 'ST' AND d.ordernumber IN :orderNos GROUP BY LEFT(d.ItemCode,3)", nativeQuery = true)
	List<Object[]> getDispatchedOrderByProduct(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT CAST(SUBSTRING(d.ItemCode,4,3) AS DECIMAL(10,1)) AS GSM,COALESCE(SUM(d.Weight),0) " + "FROM "
			+ "Allocation.FGDISPATCHDetails d "
			+ "WHERE d.LotNo != 'ST' AND d.ordernumber IN :orderNos AND LEFT(d.ItemCode,3)=:quality "
			+ "GROUP BY SUBSTRING(d.ItemCode,4,3)", nativeQuery = true)
	List<Object[]> getDispatchedOrderByGsm(@Param("orderNos") List<String> orderNos,@Param("quality") String quality);

	@Query(value = "SELECT " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ItemCode, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 10, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeA, " + "  CAST( " + "    CASE "
			+ "      WHEN RIGHT(SUBSTRING(j.ItemCode, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "      ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 14, 1), 1) AS DECIMAL(5,1)) / 10 "
			+ "    END AS DECIMAL(5,1)) AS sizeB, " + "  COALESCE(SUM(j.Weight), 0) AS totalWeight "
			+ "FROM Allocation.FGDISPATCHDetails j " + "WHERE j.LotNo != 'ST' AND j.ordernumber IN :orderNos "
			+ "  AND UPPER(SUBSTRING(j.ItemCode, 1, 3)) = UPPER(:quality) " + "  AND SUBSTRING(j.ItemCode, 4, 3) = :gsm "
			+ "GROUP BY "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 10, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 10, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 10, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 10, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1)), "
			+ "  CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 14, 4), 1) = '0' THEN CAST(LEFT(SUBSTRING(j.ItemCode, 14, 4), 3) AS DECIMAL(5,1)) "
			+ "            ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 14, 3), 3) AS DECIMAL(5,1)) + CAST(RIGHT(SUBSTRING(j.ItemCode, 14, 1), 1) AS DECIMAL(5,1)) / 10 END AS DECIMAL(5,1))", nativeQuery = true)
	List<Object[]> getDispatchedOrderBySize(@Param("orderNos") List<String> orderNos, @Param("quality") String quality,
			@Param("gsm") BigDecimal gsm);

	@Query("SELECT d.ItemCode,d.ordernumber,COALESCE(SUM(d.Weight),0) FROM FGDISPATCHDetails d WHERE d.LotNo != 'ST' GROUP BY d.ItemCode,d.ordernumber")
	List<Object[]> findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();

}
