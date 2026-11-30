package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.SalesInvoiceReportByCustomerDTO;
import com.rytways.dto.SalesInvoiceReportDTO;
import com.rytways.model.SalesInvoiceReport;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.SalesInvoiceReportRepo;

@Service
public class SalesInvoiceDispatchReportTrackingService {

	@Autowired
	private SalesInvoiceReportRepo salesInvoiceReportRepo;

	@Autowired
	private CoDetailRepo coDetailRepo;

	public List<SalesInvoiceReportDTO> getLastMonthData() {
		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusMonths(1);

		return salesInvoiceReportRepo.getUnitWiseSummary(startDate, endDate);
	}

	@Transactional
	public void generateStagingData(LocalDate startDate, LocalDate endDate) {

		// ?? Step 1: Delete old staging data
		salesInvoiceReportRepo.deleteByOrderDateBetween(startDate, endDate);

		// ?? Step 2: Fetch aggregated data
		List<Object[]> results = coDetailRepo.getBookedAndInvoicedQty(startDate, endDate);

		if (results == null || results.isEmpty()) {
			return;
		}

		List<SalesInvoiceReport> reports = new ArrayList<>();

		for (Object[] row : results) {

			SalesInvoiceReport report = new SalesInvoiceReport();

			// ? Correct column mapping
			LocalDate orderDate = (LocalDate) row[0];
			Long dealerDirectCustomer = row[1] != null ? ((Number) row[1]).longValue() : null;
			Long customer = row[2] != null ? ((Number) row[2]).longValue() : null;
			String unit = (String) row[3];
			BigDecimal bookedQty = row[4] != null ? (BigDecimal) row[4] : BigDecimal.ZERO;
			BigDecimal invoicedQty = row[5] != null ? (BigDecimal) row[5] : BigDecimal.ZERO;

			// ? Set values
			report.setOrderDate(orderDate);
			report.setDealerDirectCustomer(dealerDirectCustomer);
			report.setCustomer(customer);
			report.setUnit(unit);
			report.setBookedQty(bookedQty);
			report.setInvoicedQty(invoicedQty);

			reports.add(report);
		}

		// ?? Step 4: Save
		salesInvoiceReportRepo.saveAll(reports);
	}

	public List<SalesInvoiceReportByCustomerDTO> getLastMonthDataByUnitAndCustomerWise(String unit) {

		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusMonths(1);
		return salesInvoiceReportRepo.getBookedAndInvoicedQty(unit, startDate, endDate);

	}

	public List<SalesInvoiceReportDTO> searchInvoiceDispatchReport(SalesInvoiceReport request) {

		if (request == null) {
			return Collections.emptyList();
		}

		String unit = (request.getUnit() != null && !request.getUnit().trim().isEmpty()) ? request.getUnit() : null;

		LocalDate fromDate = request.getFromDate();
		LocalDate toDate = request.getToDate();

		return salesInvoiceReportRepo.searchUnitWiseSummary(unit, fromDate, toDate);
	}

	public List<SalesInvoiceReportByCustomerDTO> searchInvoiceDispatchReportByCustomer(SalesInvoiceReport request) {

		if (request == null) {
			return Collections.emptyList();
		}

		String unit = (request.getUnit() != null && !request.getUnit().trim().isEmpty()) ? request.getUnit() : null;

		LocalDate fromDate = request.getFromDate();
		LocalDate toDate = request.getToDate();

		Long customerId = request.getCustomer(); // assuming Long
		Long dealerId = request.getDealerDirectCustomer(); // assuming Long

		return salesInvoiceReportRepo.searchBookedAndInvoicedQty(unit, fromDate, toDate, customerId, dealerId);
	}
}
