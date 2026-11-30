package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.dto.SalesInvoiceReportByCustomerDTO;
import com.rytways.dto.SalesInvoiceReportDTO;
import com.rytways.model.SalesInvoiceReport;

@Repository
public interface SalesInvoiceReportRepo
		extends JpaRepository<SalesInvoiceReport, Long>, JpaSpecificationExecutor<SalesInvoiceReport> {

	@Query("SELECT new com.rytways.dto.SalesInvoiceReportDTO(" + "s.unit, SUM(s.bookedQty), SUM(s.invoicedQty)) "
			+ "FROM SalesInvoiceReport s " + "WHERE s.orderDate BETWEEN :startDate AND :endDate " + "GROUP BY s.unit ORDER BY s.unit")
	List<SalesInvoiceReportDTO> getUnitWiseSummary(LocalDate startDate, LocalDate endDate);

	void deleteByOrderDateBetween(LocalDate startDate, LocalDate endDate);

	@Query("SELECT new com.rytways.dto.SalesInvoiceReportByCustomerDTO("
			+ "s.unit, s.orderDate, s.dealerDirectCustomer, d.customerName, " + "s.customer, c.customerName, "
			+ "SUM(s.bookedQty), SUM(s.invoicedQty)) " + "FROM SalesInvoiceReport s "
			+ "LEFT JOIN CustomerMaster d ON d.id = s.dealerDirectCustomer "
			+ "LEFT JOIN CustomerMaster c ON c.id = s.customer " + "WHERE s.unit = :unit "
			+ "AND s.orderDate BETWEEN :startDate AND :endDate "
			+ "GROUP BY s.unit, s.orderDate, s.dealerDirectCustomer, d.customerName, s.customer, c.customerName ORDER BY s.orderDate desc")
	List<SalesInvoiceReportByCustomerDTO> getBookedAndInvoicedQty(String unit, LocalDate startDate, LocalDate endDate);

	@Query("SELECT new com.rytways.dto.SalesInvoiceReportDTO("
			+ "s.unit, COALESCE(SUM(s.bookedQty),0), COALESCE(SUM(s.invoicedQty),0)) " + "FROM SalesInvoiceReport s "
			+ "WHERE (:unit IS NULL OR s.unit = :unit) " + "AND (:fromDate IS NULL OR s.orderDate >= :fromDate) "
			+ "AND (:toDate IS NULL OR s.orderDate <= :toDate) " + "GROUP BY s.unit " + "ORDER BY s.unit")
	List<SalesInvoiceReportDTO> searchUnitWiseSummary(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT new com.rytways.dto.SalesInvoiceReportByCustomerDTO("
			+ "s.unit, s.orderDate, s.dealerDirectCustomer, d.customerName, " + "s.customer, c.customerName, "
			+ "COALESCE(SUM(s.bookedQty),0), COALESCE(SUM(s.invoicedQty),0)) " + "FROM SalesInvoiceReport s "
			+ "LEFT JOIN CustomerMaster d ON d.id = s.dealerDirectCustomer "
			+ "LEFT JOIN CustomerMaster c ON c.id = s.customer " + "WHERE (:unit IS NULL OR s.unit = :unit) "
			+ "AND (:fromDate IS NULL OR s.orderDate >= :fromDate) "
			+ "AND (:toDate IS NULL OR s.orderDate <= :toDate) "
			+ "AND (:customerId IS NULL OR s.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR s.dealerDirectCustomer = :dealerId) "
			+ "GROUP BY s.unit, s.orderDate, s.dealerDirectCustomer, d.customerName, s.customer, c.customerName "
			+ "ORDER BY s.orderDate DESC")
	List<SalesInvoiceReportByCustomerDTO> searchBookedAndInvoicedQty(@Param("unit") String unit,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customerId") Long customerId, @Param("dealerId") Long dealerId);

}
