package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.ConsolidatedInvoiceDTO;
import com.rytways.model.InvoiceHdr;

@Repository
public interface InvoiceHdrRepo extends JpaRepository<InvoiceHdr, Long>, JpaSpecificationExecutor<InvoiceHdr> {

	List<InvoiceHdr> findByDealerDirectCustomer(Long customerId);

	List<InvoiceHdr> findByStatusIdNotOrderByInvoiceDateDesc(Long statusId);

//	Optional<InvoiceHdr> findByInvoiceNo(String invoiceNo);

	List<InvoiceHdr> findByCloneInvoiceIdAndStatusId(Long invoiceId, Long statusId);

	@Query("SELECT o FROM InvoiceHdr o WHERE o.invoiceDate BETWEEN :fromDate AND :toDate")
	List<InvoiceHdr> findLastOneMonthData(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	@Query("SELECT new com.rytways.dto.ConsolidatedInvoiceDTO(" + "i.dealerDirectCustomer, " + "i.dealers.region, "
			+ "d.productId, " + "d.gsm, " + "d.modeOfPacking, " + "SUM(d.invoicedQty), d.unit, i.customer " + ") "
			+ "FROM InvoiceHdr i " + "JOIN i.invoiceDetails d " + "WHERE i.invoiceDate BETWEEN :startDate AND :endDate "
			+ "AND i.statusId IN (40, 60) " + // ? FILTER ADDED
			"GROUP BY i.dealerDirectCustomer, i.dealers.region, d.productId, d.gsm, d.modeOfPacking, d.unit, i.customer")
	List<ConsolidatedInvoiceDTO> getConsolidatedData(@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	List<InvoiceHdr> findAllByOrderByInvoiceDateDesc();

	List<InvoiceHdr> findByDealerDirectCustomerOrderByInvoiceDateDesc(Long customerId);

	Page<InvoiceHdr> findByStatusIdInOrderByInvoiceDateDesc(List<Long> statusIds, Pageable pageable);

//	   @Query("SELECT DISTINCT i FROM InvoiceHdr i " +
//	           "LEFT JOIN FETCH i.dealers " +
//	           "LEFT JOIN FETCH i.customers " +
//	           "LEFT JOIN FETCH i.company " +
//	           "LEFT JOIN FETCH i.productGroupMaster " +
//	           "LEFT JOIN FETCH i.voucherMaster " +
//	           "LEFT JOIN FETCH i.voucherTypeMaster " +
//	           "LEFT JOIN FETCH i.invoiceStatusMaster " +
//	           "LEFT JOIN FETCH i.invoiceDetails " +
//	           "WHERE i.dealerDirectCustomer = :customerId " +
//	           "ORDER BY i.invoiceDate DESC")
//	    List<InvoiceHdr> findByDealerDirectCustomerOrderByInvoiceDateDesc(@Param("customerId") Long customerId);
	@Query("SELECT o FROM InvoiceHdr o WHERE o.invoiceDate BETWEEN :fromDate AND :toDate Order By o.invoiceDate desc")
	List<InvoiceHdr> findLastOneMonthDataOrderByInvoiceDateDesc(@Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	List<InvoiceHdr> findByInvoiceDateBetween(LocalDate startDate, LocalDate endDate);

//	@Query("SELECT i FROM InvoiceHdr i " + "WHERE i.invoiceDate >= :start AND i.invoiceDate < :end "
//			+ "ORDER BY i.invoiceDate DESC")
//	List<InvoiceHdr> findLastThreeDaysDataOrderByInvoiceDateDesc(@Param("start") LocalDate start,
//			@Param("end") LocalDate end);

	@Query("SELECT i FROM InvoiceHdr i " + "WHERE i.invoiceDate >= :start AND i.invoiceDate < :end "
			+ "ORDER BY i.createdOn DESC")
	List<InvoiceHdr> findLastThreeDaysDataOrderByCreatedOnDesc(@Param("start") LocalDate start,
			@Param("end") LocalDate end);

	List<InvoiceHdr> findByStatusIdInOrderByInvoiceDateDesc(List<Long> statusIds);

	Page<InvoiceHdr> findByDealerDirectCustomerOrderByInvoiceDateDesc(Long customerId, Pageable pageable);
//	 @Query("SELECT DISTINCT i FROM InvoiceHdr i " +
//	           "LEFT JOIN FETCH i.dealers " +
//	           "LEFT JOIN FETCH i.customers " +
//	           "LEFT JOIN FETCH i.company " +
//	           "LEFT JOIN FETCH i.productGroupMaster " +
//	           "LEFT JOIN FETCH i.voucherMaster " +
//	           "LEFT JOIN FETCH i.voucherTypeMaster " +
//	           "LEFT JOIN FETCH i.invoiceStatusMaster " +
//	           "LEFT JOIN FETCH i.invoiceDetails " +
//	           "WHERE i.statusId IN :statusIds " +
//	           "ORDER BY i.invoiceDate DESC")
//	    List<InvoiceHdr> findByStatusIdInOrderByInvoiceDateDesc(@Param("statusIds") List<Long> statusIds);

	Optional<InvoiceHdr> findByDoHdrId(Long doHdrId);

}
