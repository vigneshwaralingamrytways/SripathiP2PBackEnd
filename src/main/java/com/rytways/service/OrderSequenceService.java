package com.rytways.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.OrderSequence;
import com.rytways.model.OrderSequenceForCo;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.ProductUnitGroupMaster;
import com.rytways.model.SequenceNoForComplaint;
import com.rytways.model.SequenceNoForDeliveryNote;
import com.rytways.model.SequenceNoForExportInvoice;
import com.rytways.model.SequenceNoForInvoice;
import com.rytways.model.SequenceNoForProformaInvoice;
import com.rytways.model.SequenceNoForRfq;
import com.rytways.model.SequenceNoForWeighBridge;
import com.rytways.repository.OrderSequenceRepository;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.ProductUnitGroupMasterRepo;
import com.rytways.repository.SequenceNoForCoRepo;
import com.rytways.repository.SequenceNoForComplaintRepo;
import com.rytways.repository.SequenceNoForDeliveryNoteRepo;
import com.rytways.repository.SequenceNoForExportInvoiceRepo;
import com.rytways.repository.SequenceNoForInvoiceRepo;
import com.rytways.repository.SequenceNoForProformaInvoiceRepo;
import com.rytways.repository.SequenceNoForRfqRepo;
import com.rytways.repository.SequenceNoForWeighBridgeRepo;

@Service
public class OrderSequenceService {

	@Autowired
	private OrderSequenceRepository orderSequenceRepository;

	@Autowired
	private SequenceNoForCoRepo sequenceNoForCoRepo;

	@Autowired
	private SequenceNoForInvoiceRepo sequenceNoForInvoiceRepo;

	@Autowired
	private SequenceNoForRfqRepo sequenceNoForRfqRepo;

	@Autowired
	private SequenceNoForProformaInvoiceRepo sequenceNoForProformaInvoiceRepo;

	@Autowired
	private SequenceNoForExportInvoiceRepo sequenceNoForExportInvoiceRepo;

	@Autowired
	private SequenceNoForDeliveryNoteRepo sequenceNoForDeliveryNoteRepo;

	@Autowired
	private SequenceNoForWeighBridgeRepo sequenceNoForWeighBridgeRepo;

	@Autowired
	private SequenceNoForComplaintRepo sequenceNoForComplaintRepo;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Autowired
	private ProductUnitGroupMasterRepo productUnitGroupMasterRepo;

	@Transactional
	public Long getNextOrderId(Long companyId, Long unitId, int year) {
		Optional<OrderSequence> keyTableOptional = orderSequenceRepository.findByCompanyIdAndUnitIdAndYear(companyId,
				unitId, year);

		OrderSequence keyTable = keyTableOptional.orElseGet(() -> {
			OrderSequence newKeyTable = new OrderSequence();
			newKeyTable.setCompanyId(companyId);
			newKeyTable.setUnitId(unitId);
			newKeyTable.setYear(year);
			newKeyTable.setLastOrderId(0L);
			return newKeyTable;
		});

		Long nextOrderId = keyTable.getLastOrderId() + 1;
		keyTable.setLastOrderId(nextOrderId);

		orderSequenceRepository.save(keyTable);

		return nextOrderId;
	}

	public String getNextOrderId(ProductGroupMaster group, LocalDate date) {

		String prefix = group.getShortName() != null ? group.getShortName() : "";
		String monthStr = String.format("%02d", date.getMonthValue()); // e.g., 09
		String yearStr = String.format("%02d", date.getYear() % 100);

		OrderSequenceForCo sequence = sequenceNoForCoRepo.findByFinancialYearAndMonth(yearStr, monthStr)
				.orElseGet(() -> {
					OrderSequenceForCo newSeq = new OrderSequenceForCo();
					newSeq.setFinancialYear(yearStr);
					newSeq.setSequenceNo(0l);
					newSeq.setMonth(monthStr);
					return newSeq;
				});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForCoRepo.save(sequence);

		return String.format("%s-%s/%s-%04d", prefix, monthStr, yearStr, newSequenceNo);
	}

	public String getNextNotebookOrderId(LocalDate date) {
		int year = date.getYear();
		int month = date.getMonthValue();
		String financialYear;
		if (month >= 4) {
			financialYear = String.format("%02d-%02d", year % 100, (year + 1) % 100);
		} else {
			financialYear = String.format("%02d-%02d", (year - 1) % 100, year % 100);
		}

		String monthStr = String.format("%02d", month);

		OrderSequenceForCo sequence = sequenceNoForCoRepo.findByFinancialYearAndMonth(financialYear, monthStr)
				.orElseGet(() -> {
					OrderSequenceForCo newSeq = new OrderSequenceForCo();
					newSeq.setFinancialYear(financialYear);
					newSeq.setMonth(monthStr);
					newSeq.setSequenceNo(0L);
					return newSeq;
				});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForCoRepo.save(sequence);

		return String.format("NB-%03d/%s", newSequenceNo, financialYear);
	}
//	public String getNextInvoiceNo(LocalDate date,int companyId) {
//		String monthStr = String.format("%02d", date.getMonthValue()); // e.g., 09
//		String yearStr = String.format("%02d", date.getYear() % 100);
//
//		SequenceNoForInvoice sequence = sequenceNoForInvoiceRepo.findByFinancialYearAndMonthAndCompanyId(yearStr, monthStr,companyId)
//				.orElseGet(() -> {
//					SequenceNoForInvoice newSeq = new SequenceNoForInvoice();
//					newSeq.setFinancialYear(yearStr);
//					newSeq.setSequenceNo(0l);
//					newSeq.setMonth(monthStr);
//					newSeq.setCompanyId(companyId);
//					return newSeq;
//				});
//
//		long newSequenceNo = sequence.getSequenceNo() + 1;
//		sequence.setSequenceNo(newSequenceNo);
//		sequenceNoForInvoiceRepo.save(sequence);
//
//		return String.format("%s-%s/%s-%04d", "INV", monthStr, yearStr, newSequenceNo);
//	}

//	@Transactional
//	public String getNextInvoiceNo(LocalDate date, int companyId, Long productCategoryId) {
//
//		String prefix = productGroupMasterRepo.findById(productCategoryId).map(ProductGroupMaster::getPrefixName)
//				.filter(p -> p != null && !p.isEmpty()).orElse("INV");
//
////		String monthStr = String.format("%02d", date.getMonthValue());
//		String yearStr = String.format("%02d", date.getYear() % 100);
//
//		SequenceNoForInvoice sequence = sequenceNoForInvoiceRepo
//				.findByFinancialYearAndCompanyIdAndProductCategoryId(yearStr, companyId,productCategoryId).orElseGet(() -> {
//					SequenceNoForInvoice newSeq = new SequenceNoForInvoice();
//					newSeq.setFinancialYear(yearStr);
////					newSeq.setMonth(monthStr);
//					newSeq.setCompanyId(companyId);
//					newSeq.setProductCategoryId(productCategoryId);
//					newSeq.setSequenceNo(0L);
//					return newSeq;
//				});
////		SequenceNoForInvoice sequence = sequenceNoForInvoiceRepo
////				.findByFinancialYearAndMonthAndCompanyId(yearStr, monthStr, companyId).orElseGet(() -> {
////					SequenceNoForInvoice newSeq = new SequenceNoForInvoice();
////					newSeq.setFinancialYear(yearStr);
////					newSeq.setMonth(monthStr);
////					newSeq.setCompanyId(companyId);
////					newSeq.setSequenceNo(0L);
////					return newSeq;
////				});
//
//		long newSequenceNo = sequence.getSequenceNo() + 1;
//		sequence.setSequenceNo(newSequenceNo);
//
//		sequenceNoForInvoiceRepo.save(sequence);
//
//		System.out.println("Invoice No ===>" + companyId + " ===>" + newSequenceNo);
//
//		return String.format("%s/%d/%s", prefix,newSequenceNo, yearStr);
//	}
	public String getNextInvoiceNo(LocalDate date, int companyId, Long productCategoryId, String unit,
			String isNoteBook) {
		System.out.println(
				"ProductUnitGroupMaster====" + companyId + "==unit" + unit + "productCategoryId" + productCategoryId);
		ProductUnitGroupMaster group = productUnitGroupMasterRepo
				.findByProductCategoryIdAndUnit(productCategoryId, unit)
				.orElseThrow(() -> new RuntimeException("Product Category Group not found"));

		String groupName = group.getUnitGroup();

		// =========================
		// ? FINANCIAL YEAR LOGIC
		// =========================
		int year = date.getYear();
		int month = date.getMonthValue();

		String financialYear;

		if (month >= 4) {
			financialYear = String.format("%02d-%02d", year % 100, (year + 1) % 100);
		} else {
			financialYear = String.format("%02d-%02d", (year - 1) % 100, year % 100);
		}

		// =========================
		// SEQUENCE FETCH
		// =========================
		SequenceNoForInvoice sequence = sequenceNoForInvoiceRepo
				.findByFinancialYearAndCompanyIdAndUnitGroupAndIsNoteBook(financialYear, companyId, groupName,
						isNoteBook)
				.orElseGet(() -> {
					SequenceNoForInvoice newSeq = new SequenceNoForInvoice();
					newSeq.setFinancialYear(financialYear);
					newSeq.setCompanyId(companyId);
					newSeq.setProductCategoryId(productCategoryId);
					newSeq.setSequenceNo(0L);
					newSeq.setUnit(unit);
					newSeq.setUnitGroup(groupName);
					newSeq.setIsNoteBook(isNoteBook);
					return newSeq;
				});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		String prefix = group.getPrefixName();
		if ("Yes".equalsIgnoreCase(isNoteBook)) {
			prefix = "NB";
		}
		sequenceNoForInvoiceRepo.save(sequence);

		System.out.println("Invoice No ===>" + companyId + " ===>" + newSequenceNo);

		// =========================
		// FINAL FORMAT
		// =========================
		return String.format("%s/%d/%s", prefix, newSequenceNo, financialYear);
	}

	// ---------------Rfq No--------------------------

	public String getNextRfqNo(LocalDate date) {
		Long year = Long.valueOf(date.getYear());

		SequenceNoForRfq sequence = sequenceNoForRfqRepo.findByYear(year).orElseGet(() -> {
			SequenceNoForRfq newSeq = new SequenceNoForRfq();
			newSeq.setYear(year);
			newSeq.setSequenceNo(0l);
			newSeq.setShortName("EPA");
			newSeq.setSpecialCharacter("/");
			return newSeq;
		});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForRfqRepo.save(sequence);

		return String.format("%s%s%d%s%04d", sequence.getShortName(), sequence.getSpecialCharacter(),
				sequence.getYear(), sequence.getSpecialCharacter(), newSequenceNo);
	}

	// ----------------Proforma-------------------------
//
//	public String getNextProformaNo(LocalDate date, String companyShortName, String unit) {
//		String yearStr = getFinancialYear(date);
//
//		SequenceNoForProformaInvoice sequence = sequenceNoForProformaInvoiceRepo
//				.findByFinancialYearAndUnit(yearStr, unit).orElseGet(() -> {
//					SequenceNoForProformaInvoice newSeq = new SequenceNoForProformaInvoice();
//					newSeq.setFinancialYear(yearStr);
//					newSeq.setSequenceNo(0l);
//					newSeq.setShortName("SOC");
//					newSeq.setUnit(unit);
//					return newSeq;
//				});
//
//		long newSequenceNo = sequence.getSequenceNo() + 1;
//		sequence.setSequenceNo(newSequenceNo);
//		sequenceNoForProformaInvoiceRepo.save(sequence);
//
//		return String.format("%s/%s/%s/%04d/%s", companyShortName, sequence.getShortName(), unit, newSequenceNo,
//				yearStr);
//	}
	public String getNextProformaNo(LocalDate date, String companyShortName, String unit) {
		String yearStr = getFinancialYear(date);

		String trimmedUnit = unit != null ? unit.trim() : "";
		String unitDigit = !trimmedUnit.isEmpty() ? trimmedUnit.substring(trimmedUnit.length() - 1) : "";

		final String searchUnit = (unitDigit.equals("2") || unitDigit.equals("4")) ? "PM 2" : unit;

		SequenceNoForProformaInvoice sequence = sequenceNoForProformaInvoiceRepo
				.findByFinancialYearAndUnit(yearStr, searchUnit).orElseGet(() -> {
					SequenceNoForProformaInvoice newSeq = new SequenceNoForProformaInvoice();
					newSeq.setFinancialYear(yearStr);
					newSeq.setSequenceNo(0L);
					newSeq.setShortName("SOC");
					newSeq.setUnit(searchUnit);
					return newSeq;
				});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForProformaInvoiceRepo.save(sequence);

		String monthYear = date.format(DateTimeFormatter.ofPattern("MMyy"));

		return String.format("SOC%s%s%04d", unitDigit, monthYear, newSequenceNo);
	}

	private String getFinancialYear(LocalDate date) {
		int year = date.getYear();
		int month = date.getMonthValue();

		int startYear;
		int endYear;

		if (month >= 4) { // April to December
			startYear = year;
			endYear = year + 1;
		} else { // January to March
			startYear = year - 1;
			endYear = year;
		}

		return String.format("%02d-%02d", startYear % 100, endYear % 100);
	}

	public String getNextExportInvoiceNo(LocalDate date, String unit) {
		String yearStr = getFinancialYear(date);

		SequenceNoForExportInvoice sequence = sequenceNoForExportInvoiceRepo.findByFinancialYearAndUnit(yearStr, unit)
				.orElseGet(() -> {
					SequenceNoForExportInvoice newSeq = new SequenceNoForExportInvoice();
					newSeq.setFinancialYear(yearStr);
					newSeq.setSequenceNo(0l);
					newSeq.setShortName("EXP");
					newSeq.setUnit(unit);
					return newSeq;
				});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForExportInvoiceRepo.save(sequence);

		return String.format("%s/%s/%03d/%s", sequence.getShortName(), unit, newSequenceNo, yearStr);
	}

	public String getNextDeliveryNoteNo(LocalDate date, String unit) {
		String yearStr = getFinancialYear(date);

		SequenceNoForDeliveryNote sequence = sequenceNoForDeliveryNoteRepo.findByFinancialYearAndUnit(yearStr, unit)
				.orElseGet(() -> {
					SequenceNoForDeliveryNote newSeq = new SequenceNoForDeliveryNote();
					newSeq.setFinancialYear(yearStr);
					newSeq.setSequenceNo(0l);
					newSeq.setShortName("EXP");
					newSeq.setUnit(unit);
					return newSeq;
				});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForDeliveryNoteRepo.save(sequence);

		return String.format("%s/%s-%04d-%s", sequence.getShortName(), unit, newSequenceNo, yearStr);
	}

	public String getNextWeighBridgeNo(LocalDate date) {
		String yearStr = getFinancialYear(date);

		SequenceNoForWeighBridge sequence = sequenceNoForWeighBridgeRepo.findByFinancialYear(yearStr).orElseGet(() -> {
			SequenceNoForWeighBridge newSeq = new SequenceNoForWeighBridge();
			newSeq.setFinancialYear(yearStr);
			newSeq.setSequenceNo(0l);
			newSeq.setLength(4l);
			return newSeq;
		});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForWeighBridgeRepo.save(sequence);

		return String.format("%0" + sequence.getLength() + "d", newSequenceNo);
	}

	public String getNextComplaintNo(LocalDate date) {

		String yearStr = getFinancialYear(date);

		SequenceNoForComplaint sequence = sequenceNoForComplaintRepo.findByFinancialYear(yearStr).orElseGet(() -> {
			SequenceNoForComplaint newSeq = new SequenceNoForComplaint();
			newSeq.setFinancialYear(yearStr);
			newSeq.setSequenceNo(0l);
			newSeq.setLength(4l);
			newSeq.setPrefix("QC");
			return newSeq;
		});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForComplaintRepo.save(sequence);
		return String.format("%s-%s-%0" + sequence.getLength() + "d", sequence.getPrefix(), yearStr, newSequenceNo);
	}

}
