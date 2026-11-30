package com.rytways.mssql1.repo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.mssql1.model.ImportMA;

@Repository
public interface ImportMARepo extends JpaRepository<ImportMA, Integer> {

//	@Query("SELECT COALESCE(SUM(j.WEIGHTMT),0) FROM ImportMA j WHERE j.ITEMCODE = :ITEMCODE AND j.ORDERNUMBER = :ORDERNUMBER")
//	BigDecimal findTotalByITEMCODEAndORDERNO(@Param("ITEMCODE") String ITEMCODE, @Param("ORDERNUMBER") String ORDERNUMBER);

	@Query(value = "SELECT COALESCE(SUM(CAST(SecQuantity AS DECIMAL(10,2))), 0) " + "FROM Production.ImportMA "
			+ "WHERE ITEMCODE = :ITEMCODE AND ORDERNUMBER = :ORDERNUMBER", nativeQuery = true)
	BigDecimal findTotalByITEMCODEAndORDERNO(@Param("ITEMCODE") String ITEMCODE,
			@Param("ORDERNUMBER") String ORDERNUMBER);

	@Query("SELECT i.Product, SUM(CAST(i.SecQuantity AS double)) " + "FROM ImportMA i GROUP BY i.Product")
	List<Object[]> findTotalPlannedGroupByProduct();

	@Query("SELECT i.GSM, SUM(CAST(i.SecQuantity AS double)) " + "FROM ImportMA i "
			+ "WHERE UPPER(i.Product) = UPPER(:Product) " + "GROUP BY i.GSM")
	List<Object[]> findTotalPlannedGroupByProductAndGsm(@Param("Product") String Product);

	@Query("SELECT i.SIZEA,i.SIZEB, SUM(CAST(i.SecQuantity AS double)) " + "FROM ImportMA i "
			+ "WHERE UPPER(i.Product) = UPPER(:Product) AND i.GSM =:GSM " + "GROUP BY i.SIZEA,i.SIZEB")
	List<Object[]> findTotalPlannedGroupBySizeAndGsm(@Param("Product") String Product, @Param("GSM") BigDecimal GSM);

	@Query(value = "SELECT i.ORDERNUMBER, SUM(CAST(i.SecQuantity AS DECIMAL(10,2))) " + "FROM Production.ImportMA i "
			+ "WHERE i.ORDERNUMBER IN :orderNos " + "GROUP BY i.ORDERNUMBER", nativeQuery = true)
	List<Object[]> getPlanned(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT SUM(CAST(i.SecQuantity AS DECIMAL(10,2))) " + "FROM Production.ImportMA i "
			+ "WHERE i.ORDERNUMBER IN :orderNos ", nativeQuery = true)
	BigDecimal getPlannedTotal(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT i.QUALITY, SUM(CAST(i.SecQuantity AS DECIMAL(10,2))) " + "FROM Production.ImportMA i "
			+ "WHERE i.ORDERNUMBER IN :orderNos " + "GROUP BY i.QUALITY", nativeQuery = true)
	List<Object[]> getPlannedOrderByProduct(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT CAST(i.GSM AS DECIMAL(10,1)) AS GSM, SUM(CAST(i.SecQuantity AS DECIMAL(10,2))) " + "FROM"
			+ " Production.ImportMA i " + "WHERE i.ORDERNUMBER IN :orderNos AND i.QUALITY=:quality "
			+ "GROUP BY i.GSM", nativeQuery = true)
	List<Object[]> getPlannedOrderByGsm(@Param("orderNos") List<String> orderNos, @Param("quality") String quality);

	@Query(value = "SELECT CAST(i.SIZEA AS DECIMAL(10,1)) AS SIZEA,CAST(i.SIZEB AS DECIMAL(10,1)) AS SIZEB"
			+ ", SUM(CAST(i.SecQuantity AS DECIMAL(10,2))) " + "FROM" + " Production.ImportMA i "
			+ "WHERE i.ORDERNUMBER IN :orderNos AND i.QUALITY=:quality AND i.GSM=:gsm "
			+ "GROUP BY i.SIZEA,i.SIZEB", nativeQuery = true)
	List<Object[]> getPlannedOrderBySize(@Param("orderNos") List<String> orderNos, @Param("quality") String quality,
			@Param("gsm") BigDecimal gsm);

	@Query(value = "SELECT ITEMCODE,ORDERNUMBER,COALESCE(SUM(CAST(SecQuantity AS DECIMAL(10,2))), 0) "
			+ "FROM Production.ImportMA " + "GROUP BY ITEMCODE,ORDERNUMBER", nativeQuery = true)
	List<Object[]> findTotalGroupByITEMCODEANDINDENTNO();

}
