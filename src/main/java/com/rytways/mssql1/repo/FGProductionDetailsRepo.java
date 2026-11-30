package com.rytways.mssql1.repo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.GsmWiseDetailsDTO;
import com.rytways.mssql1.model.FGProductionDetails;

@Repository
public interface FGProductionDetailsRepo extends JpaRepository<FGProductionDetails, Integer> {

//	@Query("SELECT COALESCE(SUM(j.PalletWeight),0) FROM FGProductionDetails j WHERE j.ItemCode = :ItemCode AND j.MAORDERNUMBER = :MAORDERNUMBER")
//	BigDecimal findTotalByITEMCODEAndORDERNO(@Param("ItemCode") String ItemCode, @Param("MAORDERNUMBER") String MAORDERNUMBER);

	@Query("SELECT COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0) * j.GSM) / 1000.0 ), 0) "
			+ "FROM FGProductionDetails j " + "WHERE j.ItemCode = :ItemCode AND j.MAORDERNUMBER = :MAORDERNUMBER"
			+ " AND j.LotNo != 'ST'")
	BigDecimal findTotalByITEMCODEAndORDERNOAndLotNoNotST(@Param("ItemCode") String ItemCode,
			@Param("MAORDERNUMBER") String MAORDERNUMBER);

	@Query(value = "SELECT LEFT(j.ItemCode,3) AS itemPrefix, "
			+ "COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0) * j.GSM) / 1000.0 ), 0) AS totalWeight "
			+ "FROM Production.FGProductionDetails j " + "WHERE j.LotNo != 'ST' "
			+ "GROUP BY LEFT(j.ItemCode,3)", nativeQuery = true)
	List<Object[]> findTotalConvertedGroupByProduct();

	@Query(value = "SELECT SUBSTRING(j.ItemCode,4,3) AS itemPrefix, "
			+ "COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0) * j.GSM) / 1000.0 ), 0) AS totalWeight "
			+ "FROM Production.FGProductionDetails j "
			+ "WHERE j.LotNo != 'ST' AND SUBSTRING(j.ItemCode,1,3) =:quality "
			+ "GROUP BY SUBSTRING(j.ItemCode,4,3)", nativeQuery = true)
	List<Object[]> findTotalConvertedGroupByProductAndGsm(@Param("quality") String quality);

	@Query(value = "SELECT i.Width,i.Length, COALESCE(SUM( (i.AcceptedNoofSheets * (i.Length / 100.0) * (i.Width / 100.0) * i.GSM) / 1000.0 ), 0) AS totalWeight "
			+ "FROM Production.FGProductionDetails i "
			+ "WHERE i.LotNo != 'ST' AND UPPER(SUBSTRING(i.ItemCode,1,3)) = UPPER(:Product) AND i.GSM =:GSM "
			+ "GROUP BY i.Width,i.Length", nativeQuery = true)
	List<Object[]> findTotalConvertedGroupBySizeAndGsm(@Param("Product") String Product, @Param("GSM") BigDecimal GSM);

	@Query(value = "SELECT COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0) * j.GSM) / 1000.0 ), 0) AS totalWeight "
			+ "FROM Production.FGProductionDetails j "
			+ "WHERE j.LotNo != 'ST' AND (:fromDate IS NULL OR j.CreatedOn >= :fromDate) AND (:toDate IS NULL OR j.CreatedOn <= :toDate)", nativeQuery = true)
	Double findTotalConverted(@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	@Query(value = "SELECT j.MAORDERNUMBER,COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0)"
			+ " * j.GSM) / 1000.0 ), 0) AS totalWeight FROM Production.FGProductionDetails j "
			+ "WHERE j.LotNo != 'ST' AND j.MAORDERNUMBER IN :orderNos GROUP BY j.MAORDERNUMBER", nativeQuery = true)
	List<Object[]> getConverted(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0)"
			+ " * j.GSM) / 1000.0 ), 0) AS totalWeight FROM Production.FGProductionDetails j "
			+ "WHERE j.LotNo != 'ST' AND j.MAORDERNUMBER IN :orderNos", nativeQuery = true)
	BigDecimal getConvertedTotal(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT LEFT(j.ItemCode,3) AS QUALITY,COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0)"
			+ " * (j.Width / 100.0) * j.GSM) / 1000.0 ), 0) AS totalWeight FROM Production.FGProductionDetails j "
			+ "WHERE j.LotNo != 'ST' AND j.MAORDERNUMBER IN :orderNos GROUP BY LEFT(j.ItemCode,3)", nativeQuery = true)
	List<Object[]> getConvertedOrderByProduct(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT CAST(j.GSM AS DECIMAL(10,1)) AS GSM,COALESCE(SUM( (j.AcceptedNoofSheets"
			+ " * (j.Length / 100.0)"
			+ " * (j.Width / 100.0) * j.GSM) / 1000.0 ), 0) AS totalWeight FROM Production.FGProductionDetails j "
			+ "WHERE j.LotNo != 'ST' AND j.MAORDERNUMBER IN :orderNos AND LEFT(j.ItemCode,3)=:quality "
			+ "GROUP BY j.GSM", nativeQuery = true)
	List<Object[]> getConvertedOrderByGsm(@Param("orderNos") List<String> orderNos, @Param("quality") String quality);

	@Query(value = "SELECT CAST(j.Width AS DECIMAL(10,1)) AS SIZEA,CAST(j.Length AS DECIMAL(10,1)) AS"
			+ " SIZEB,COALESCE(SUM( (j.AcceptedNoofSheets"
			+ " * (j.Length / 100.0)"
			+ " * (j.Width / 100.0) * j.GSM) / 1000.0 ), 0) AS totalWeight FROM Production.FGProductionDetails j "
			+ "WHERE j.LotNo != 'ST' AND j.MAORDERNUMBER IN :orderNos AND LEFT(j.ItemCode,3)=:quality AND j.GSM =:gsm "
			+ "GROUP BY j.Width,j.Length", nativeQuery = true)
	List<Object[]> getConvertedOrderBySize(@Param("orderNos") List<String> orderNos, @Param("quality") String quality,
			@Param("gsm") BigDecimal gsm);

	@Query("SELECT j.ItemCode,j.MAORDERNUMBER,COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100) * (j.Width / 100) * j.GSM) / 1000 ), 0) "
			+ "FROM FGProductionDetails j " + "WHERE j.LotNo != 'ST' GROUP BY j.ItemCode,j.MAORDERNUMBER")
	List<Object[]> findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
}
