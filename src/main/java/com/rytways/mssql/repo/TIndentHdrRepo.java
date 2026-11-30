package com.rytways.mssql.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.mssql.model.TIndentHdr;

@Repository
public interface TIndentHdrRepo extends JpaRepository<TIndentHdr, String>, JpaSpecificationExecutor<TIndentHdr> {

	List<TIndentHdr> findByPoDateAfterOrderByPoDateDesc(LocalDateTime twoMonthsAgo);

	@Query(value = "SELECT TOP 1000 * FROM t_indent_hdr order by indent_no desc", nativeQuery = true)
	List<TIndentHdr> findLast1000Rows();

	List<TIndentHdr> findByCustomerCode(String netiqeCode);

//	@Query(value = "SELECT * FROM t_indent_hdr WHERE customer_code= :customerCode AND po_date >= :monthsAgo", nativeQuery = true)
//	List<TIndentHdr> findByCustomerCodeAndDateAfterOrderByPoDateDesc(String customerCode, LocalDateTime monthsAgo);

	@Query(value = "SELECT * FROM t_indent_hdr " + "WHERE customer_code = :customerCode " + "AND po_date >= :monthsAgo "
			+ "ORDER BY po_date DESC", nativeQuery = true)
	List<TIndentHdr> findByCustomerCodeAndDateAfterOrderByPoDateDesc(String customerCode, LocalDateTime monthsAgo);

	@Query("SELECT t.indentNo FROM TIndentHdr t " + "WHERE (:fromDate IS NULL OR t.indentDate >= :fromDate) "
			+ "AND (:toDate IS NULL OR t.indentDate <= :toDate)")
	List<String> findOrderNumbersByDate(@Param("fromDate") LocalDateTime fromDate,
			@Param("toDate") LocalDateTime toDate);
}
