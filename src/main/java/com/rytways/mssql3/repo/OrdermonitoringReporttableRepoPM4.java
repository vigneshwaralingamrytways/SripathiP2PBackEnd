package com.rytways.mssql3.repo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.mssql3.model.OrdermonitoringReporttable;

@Repository
public interface OrdermonitoringReporttableRepoPM4 extends JpaRepository<OrdermonitoringReporttable, Integer> {

//	@Query("SELECT COALESCE(SUM(j.DELIVEREDQTY),0) FROM OrdermonitoringReporttable j WHERE j.ITEMNO = :ITEMNO AND j.INDENTNO = :INDENTNO")
//	BigDecimal findTotalByITEMNOAndINDENTNO(@Param("ITEMNO") String ITEMNO, @Param("INDENTNO") String INDENTNO);

	@Query(value = "SELECT COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' AND j.ITEMNO = :ITEMNO AND j.INDENTNO = :INDENTNO", nativeQuery = true)
	BigDecimal findTotalByITEMNOAndINDENTNO(@Param("ITEMNO") String ITEMNO, @Param("INDENTNO") String INDENTNO);

	@Query(value = "SELECT COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' AND (:fromDate IS NULL OR j.CreatedOn >= :fromDate) AND (:toDate IS NULL OR j.CreatedOn <= :toDate)", nativeQuery = true)
	Double findTotalFinished(@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);

	@Query(value = "SELECT j.INDENTNO,COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' AND j.INDENTNO IN :orderNos GROUP BY j.INDENTNO", nativeQuery = true)
	List<Object[]> getFinished(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' AND j.INDENTNO IN :orderNos", nativeQuery = true)
	BigDecimal getFinishedTotal(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT j.QLTY,COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' AND j.INDENTNO IN :orderNos GROUP BY j.QLTY", nativeQuery = true)
	List<Object[]> getFinishedOrderByProduct(@Param("orderNos") List<String> orderNos);

	@Query(value = "SELECT CAST(j.GSM AS DECIMAL(10,1)) AS GSM,COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' AND j.INDENTNO IN :orderNos AND j.QLTY =:quality GROUP BY j.GSM", nativeQuery = true)
	List<Object[]> getFinishedOrderByGsm(@Param("orderNos") List<String> orderNos, @Param("quality") String quality);

	@Query(value = "SELECT CAST(j.SIZEA AS DECIMAL(10,1)) AS SIZEA,CAST(j.SIZEB AS DECIMAL(10,1)) AS SIZEB"
			+ ",COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' AND j.INDENTNO IN :orderNos AND j.QLTY =:quality AND j.gsm =:gsm "
			+ "GROUP BY j.SIZEA,j.SIZEB ", nativeQuery = true)
	List<Object[]> getFinishedOrderBySize(@Param("orderNos") List<String> orderNos, @Param("quality") String quality,
			@Param("gsm") BigDecimal gsm);

	@Query(value = "SELECT j.ITEMNO,j.INDENTNO,COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
			+ "FROM Report.ordermonitoringReporttable j "
			+ "WHERE j.LOTNO != 'ST' GROUP BY j.ITEMNO,j.INDENTNO", nativeQuery = true)
	List<Object[]> findTotalGroupByITEMCODEANDINDENTNO();
}
