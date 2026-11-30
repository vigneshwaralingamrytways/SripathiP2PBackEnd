package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.RfqPriceWorkingDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.ApprovalsHistoryBackups;
import com.rytways.model.CfsInvoiceDetail;
import com.rytways.model.CfsInvoiceHdr;
import com.rytways.model.CoDetail;
import com.rytways.model.CustomerMaster;
import com.rytways.model.ExportInvoiceStatusMaster;
import com.rytways.model.InvoiceMenu;
import com.rytways.model.InvoiceMenuData;
import com.rytways.model.InvoiceMenuDataBackups;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.ProformaInvoiceDetail;
import com.rytways.model.ProformaInvoiceDetailBackups;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.ProformaInvoiceHdrBackups;
import com.rytways.model.RfqHdr;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryBackupsRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.BankDetailMasterRepo;
import com.rytways.repository.CfsInvoiceDetailRepo;
import com.rytways.repository.CfsInvoiceHdrRepo;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.ExportInvoiceStatusMasterRepo;
import com.rytways.repository.InvoiceMenuDataBackupsRepo;
import com.rytways.repository.InvoiceMenuDataRepo;
import com.rytways.repository.InvoiceMenuRepo;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ProformaInvoiceDetailBackupsRepository;
import com.rytways.repository.ProformaInvoiceDetailRepo;
import com.rytways.repository.ProformaInvoiceHdrBackupsRepository;
import com.rytways.repository.ProformaInvoiceHdrRepo;
import com.rytways.repository.RfqHdrRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.CfsInvoiceHdrSpecification;
import com.rytways.specifications.ProformaInvoiceSpecification;

@Service
public class ProformaInvoiceHdrService {

	@Autowired
	private ProformaInvoiceHdrRepo proformaInvoiceHdrRepo;

	@Autowired
	private ProformaInvoiceDetailRepo proformaInvoiceDetailRepo;
	@Autowired
	private ProformaInvoiceHdrBackupsRepository proformaInvoiceHdrBackupsRepository;
	@Autowired
	private ProformaInvoiceDetailBackupsRepository proformaInvoiceDetailBackupsRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Autowired
	private ExportInvoiceStatusMasterRepo exportInvoiceStatusMasterRepo;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;
	@Autowired
	private ApprovalsHistoryBackupsRepo approvalsHisBackupsRepo;
	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private RfqHdrRepo rfqHdrRepo;

	@Autowired
	private BankDetailMasterRepo bankDetailMasterRepo;

	@Autowired
	private InvoiceMenuRepo invoiceMenuRepo;

	@Autowired
	private InvoiceMenuDataRepo invoiceMenuDataRepo;
	@Autowired
	private InvoiceMenuDataBackupsRepo invoiceMenuDataBAckupsRepo;

	@Autowired
	private CfsInvoiceHdrRepo cfsInvoiceHdrRepo;

	@Autowired
	private CfsInvoiceDetailRepo cfsInvoiceDetailRepo;

	public List<ProformaInvoiceHdr> getAllProformaInvoice() {
//		return proformaInvoiceHdrRepo.findAll(Sort.by(Sort.Direction.DESC, "proformaInvoiceHdrId"));
		LocalDate today = LocalDate.now();
		LocalDate oneMonthAgo = today.minusMonths(1);

		return proformaInvoiceHdrRepo.findByProformaDateBetweenOrderByProformaInvoiceHdrIdDesc(oneMonthAgo, today);
	}

	public StreamingResponseBody writeExcel(ProformaInvoiceHdr filter) {

		List<ProformaInvoiceHdr> invoices = proformaInvoiceHdrRepo.findAll();

		invoices = invoices.stream()
				.filter(p -> filter.getFromDate() == null
						|| (p.getProformaDate() != null && !p.getProformaDate().isBefore(filter.getFromDate())))
				.filter(p -> filter.getToDate() == null
						|| (p.getProformaDate() != null && !p.getProformaDate().isAfter(filter.getToDate())))
				.filter(p -> filter.getUnit() == null || filter.getUnit().isEmpty()
						|| filter.getUnit().equals(p.getUnit()))
				.filter(p -> filter.getDealerDirectCustomer() == null
						|| filter.getDealerDirectCustomer().equals(p.getDealerDirectCustomer()))
				.filter(p -> filter.getExportInvoiceStatusId() == null
						|| filter.getExportInvoiceStatusId().equals(p.getExportInvoiceStatusId()))
				.collect(Collectors.toList());

		Workbook book = new XSSFWorkbook();

		try {
			Sheet sheet = book.createSheet("Proforma Invoice");

			String[] headers = { "S.No", "Proforma No", "Proforma Date", "Unit", "Customer Name", "Order Type",
					"Product Category", "Status" };

			CellStyle headerStyle = book.createCellStyle();
			org.apache.poi.ss.usermodel.Font font = book.createFont();
			font.setBold(true);
			headerStyle.setFont(font);

			CreationHelper helper = book.getCreationHelper();
			CellStyle dateStyle = book.createCellStyle();
			dateStyle.setDataFormat(helper.createDataFormat().getFormat("dd-MM-yyyy"));

			Row header = sheet.createRow(0);

			for (int i = 0; i < headers.length; i++) {
				Cell cell = header.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			int rowNum = 1;

			for (ProformaInvoiceHdr invoice : invoices) {
				Row row = sheet.createRow(rowNum);

				row.createCell(0).setCellValue(rowNum);
				row.createCell(1).setCellValue(invoice.getProformaNo() != null ? invoice.getProformaNo() : "");

				if (invoice.getProformaDate() != null) {
					Cell dateCell = row.createCell(2);
					dateCell.setCellValue(java.sql.Date.valueOf(invoice.getProformaDate()));
					dateCell.setCellStyle(dateStyle);
				}

				row.createCell(3).setCellValue(invoice.getUnit() != null ? invoice.getUnit() : "");

				String customerName = invoice.getCustomers() != null ? invoice.getCustomers().getCustomerName()
						: invoice.getDealers() != null ? invoice.getDealers().getCustomerName()
								: invoice.getConsignee() != null ? invoice.getConsignee() : "";

				row.createCell(4).setCellValue(customerName);
				row.createCell(5).setCellValue(invoice.getOrderType() != null ? invoice.getOrderType() : "");

				row.createCell(6).setCellValue(
						invoice.getProductGroupMaster() != null ? invoice.getProductGroupMaster().getGroupName() : "");

				row.createCell(7).setCellValue(
						invoice.getStatusMaster() != null ? invoice.getStatusMaster().getStatusName() : "");

				rowNum++;
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}

		} catch (Exception e) {
			try {
				book.close();
			} catch (Exception ignored) {
			}
			throw new RuntimeException("Failed to generate Proforma Invoice Excel", e);
		}

		return outputStream -> {
			try (Workbook workbook = book) {
				workbook.write(outputStream);
			}
		};
	}

	private CellStyle createHeaderStyle(Workbook book) {
		CellStyle style = book.createCellStyle();
		Font font = book.createFont();
		font.setBold(true);
		font.setColor(IndexedColors.BLACK.getIndex());
		style.setFont(font);
		style.setAlignment(HorizontalAlignment.CENTER);
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setBorderBottom(BorderStyle.THIN);
		style.setBorderTop(BorderStyle.THIN);
		style.setBorderLeft(BorderStyle.THIN);
		style.setBorderRight(BorderStyle.THIN);
		return style;
	}

	private void setCellValue(Row row, int colIndex, Object value) {
		Cell cell = row.createCell(colIndex);
		if (value == null) {
			cell.setCellValue("");
		} else {
			cell.setCellValue(value.toString());
		}
	}

	private void setCellValueForDate(Row row, int colIndex, Object value, CellStyle dateCellStyle,
			CellStyle dateTimeCellStyle) {
		Cell cell = row.createCell(colIndex);

		if (value == null) {
			cell.setBlank();
			return;
		}

		if (value instanceof LocalDateTime) {
			cell.setCellValue(java.sql.Timestamp.valueOf((LocalDateTime) value));
			cell.setCellStyle(dateTimeCellStyle);
		} else if (value instanceof LocalDate) {
			cell.setCellValue(java.sql.Date.valueOf((LocalDate) value));
			cell.setCellStyle(dateCellStyle);
		} else {
			cell.setCellValue(value.toString());
		}
	}

	private void setCellValueForNumber(Row row, int colIndex, Object value) {
		Cell cell = row.createCell(colIndex);
		if (value == null)
			cell.setCellValue(0);
		else if (value instanceof Number)
			cell.setCellValue(((Number) value).doubleValue());
		else {
			try {
				cell.setCellValue(Double.parseDouble(value.toString()));
			} catch (NumberFormatException e) {
				cell.setCellValue(0); // fallback if parsing fails
			}
		}
	}

	public List<RfqPriceWorkingDto> getPriceWorkingData(List<Long> rfqDetailIds) {

		// 1?? Fetch all menu data
		List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo.findRfqPriceWorkingData("Proforma", rfqDetailIds);

		// 2?? Fetch all RFQ Details in one shot
		List<ProformaInvoiceDetail> details = proformaInvoiceDetailRepo.findAllById(rfqDetailIds);

		Map<Long, ProformaInvoiceDetail> detailMap = details.stream()
				.collect(Collectors.toMap(ProformaInvoiceDetail::getProformaInvoiceDetailId, d -> d));

		// 3?? Create structure:
		// Map<Particular, Map<Product_GSM, Value>>
		Map<String, Map<String, String>> pivotMap = new LinkedHashMap<>();

		for (InvoiceMenuData data : menuDataList) {

			String particular = data.getInvoiceMenu().getTitle();

			ProformaInvoiceDetail detail = detailMap.get(data.getReferenceId());

			if (detail == null)
				continue;

			String columnKey = detail.getProduct().getQuality() + "_" + detail.getGsm() + " GSM " + "("
					+ detail.getQuantity().doubleValue() + "MT)";

			pivotMap.putIfAbsent(particular, new LinkedHashMap<>());

			pivotMap.get(particular).put(columnKey, data.getValue());
		}

		// 4?? Convert to DTO list
		List<RfqPriceWorkingDto> response = new ArrayList<>();

		for (Map.Entry<String, Map<String, String>> entry : pivotMap.entrySet()) {

			RfqPriceWorkingDto row = new RfqPriceWorkingDto();
			row.setParticular(entry.getKey());
			row.setValues(entry.getValue());

			response.add(row);
		}

		return response;
	}

	@Transactional
	public synchronized ProformaInvoiceHdr createProformaInvoice(ProformaInvoiceHdr proformaInvoiceHdr) {

		List<ProductCatalog> products = productRepository.findAll();

		if (proformaInvoiceHdr.getProformaDate() != null) {
			proformaInvoiceHdr.setProformaDate(proformaInvoiceHdr.getProformaDate());
		} else
			proformaInvoiceHdr.setProformaDate(LocalDate.now());
		proformaInvoiceHdr.setExportInvoiceStatusId(10l);

		String firstProductQuality = proformaInvoiceHdr.getProformaInvoiceDetails().get(0).getProductQuality();
		String unit = products.stream().filter(p -> p.getQuality().equalsIgnoreCase(firstProductQuality))
				.map(ProductCatalog::getMachineName).findFirst()
				.orElseThrow(() -> new IllegalStateException("Product not found: " + firstProductQuality));

		String proformaNo = orderSequenceService.getNextProformaNo(LocalDate.now(), "SPBPL", unit);
		proformaInvoiceHdr.setProformaNo(proformaNo);

		RfqHdr rfqHdr = rfqHdrRepo.findById(proformaInvoiceHdr.getRfqHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Rfq HDR ID Not Found"));
		rfqHdr.setProformaCreated("Yes");
		rfqHdrRepo.save(rfqHdr);
		proformaInvoiceHdr = proformaInvoiceHdrRepo.save(proformaInvoiceHdr);

		for (ProformaInvoiceDetail detail : proformaInvoiceHdr.getProformaInvoiceDetails()) {
			if (detail.getProformaInvoiceDetailId() != null && detail.getProformaInvoiceDetailId() == 0) {
				detail.setProformaInvoiceDetailId(null);
			}

			detail.setProformaInvoiceHdrId(proformaInvoiceHdr.getProformaInvoiceHdrId());
			if (detail.getProductId() == null) {
				detail.setProductId(
						products.stream().filter(p -> p.getQuality().equalsIgnoreCase(detail.getProductQuality()))
								.map(ProductCatalog::getId).findFirst().orElseThrow(
										() -> new IllegalStateException("Product not found: " + firstProductQuality)));
			}
			detail.setBalanceQty(detail.getQuantity());
			detail.setInvoicedQty(BigDecimal.ZERO);
			detail.setStatus("Open");
			if ("Inch".equalsIgnoreCase(detail.getUom())) {
				detail.setSizeA1(detail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
				if (detail.getSizeB1() != null && detail.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
					detail.setSizeB1(detail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
				}
			}
			proformaInvoiceDetailRepo.save(detail);

//			if (detail.getDynamicFields() != null && !detail.getDynamicFields().isEmpty()) {
//
//				for (Map.Entry<String, String> entry : detail.getDynamicFields().entrySet()) {
//
//					InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());
//
//					if (menu != null && entry.getValue() != null) {
//
//						InvoiceMenuData data = new InvoiceMenuData();
//						data.setReferenceId(savedDetail.getProformaInvoiceDetailId());
//						data.setInvoiceMenuId(menu.getId());
//						data.setValue(entry.getValue());
//						data.setReferenceType("Proforma");
//
//						invoiceMenuDataRepo.save(data);
//					}
//				}
//			}

		}

//		String apporoval = "ProformaInvoiceProcess";
//
//		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
//		if (approvalProcess.isPresent()) {
//
//			int i = 0;
//			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//				ApprovalsHistory approvalHistory = new ApprovalsHistory();
//				approvalHistory.setAppType(approvalProcess.get().getProcessName());
//				approvalHistory.setId(proformaInvoiceHdr.getProformaInvoiceHdrId());
//				approvalHistory.setAuthorityId(0);
//				approvalHistory.setShowApproval(0);
//				approvalHistory.setIsApproved(1);
//				approvalHistory.setApprovedBy(proformaInvoiceHdr.getCreatedBy());
//
//				approvalsHisRepo.save(approvalHistory);
//			}
//			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
//			Collections.sort(authorities);
//			for (ApprovalAuthorities authority : authorities) {
//				ApprovalsHistory approvalHistory = new ApprovalsHistory();
//				approvalHistory.setAppType(approvalProcess.get().getProcessName());
//				approvalHistory.setId(proformaInvoiceHdr.getProformaInvoiceHdrId());
//				approvalHistory.setAuthorityId(authority.getAuthorityId());
//				if (approvalProcess.get().getApprovalType() == "Parallel") {
//					approvalHistory.setShowApproval(1);
//				} else {
//					if (i == 0) {
//						approvalHistory.setShowApproval(1);
//					} else {
//						approvalHistory.setShowApproval(0);
//					}
//				}
//
//				approvalsHisRepo.save(approvalHistory);
//				i++;
//			}
//
//		}
		String apporoval = "ProformaInvoiceProcess";

		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		if (approvalProcess.isPresent()) {

			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId(proformaInvoiceHdr.getProformaInvoiceHdrId());
				approvalHistory.setAuthorityId(0);
				approvalHistory.setShowApproval(0);
				approvalHistory.setIsApproved(1);
				approvalHistory.setApprovedBy(proformaInvoiceHdr.getCreatedBy());

				approvalsHisRepo.save(approvalHistory);
			}
			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
			Collections.sort(authorities);

			if (!authorities.isEmpty()) {
				ApprovalAuthorities authority = authorities.get(0);

				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId(proformaInvoiceHdr.getProformaInvoiceHdrId());
				approvalHistory.setAuthorityId(authority.getAuthorityId());
				approvalHistory.setShowApproval(1);
				approvalHistory.setIsApproved(0);
				approvalHistory.setIsCancelled(0);

				approvalsHisRepo.save(approvalHistory);
			}
		}

		// ========== STEP 3: RETURN FULL INVOICE DETAILS ==========
		ProformaInvoiceHdr updatedHdr = proformaInvoiceHdrRepo.findById(proformaInvoiceHdr.getProformaInvoiceHdrId())
				.orElseThrow(() -> new RuntimeException("Proforma Invoice not found"));

		Optional<ProductGroupMaster> productGroupOpt = productGroupMasterRepo
				.findById(updatedHdr.getProductCategoryId());
		Optional<RfqHdr> rfqHdrOpt = rfqHdrRepo.findById(updatedHdr.getRfqHdrId());
		Optional<ExportInvoiceStatusMaster> status = exportInvoiceStatusMasterRepo
				.findById(updatedHdr.getExportInvoiceStatusId());
		if (productGroupOpt.isPresent())
			updatedHdr.setProductGroupMaster(productGroupOpt.get());

		if (status.isPresent())
			updatedHdr.setStatusMaster(status.get());

		if (rfqHdrOpt.isPresent())
			updatedHdr.setRfqHdr(rfqHdrOpt.get());

		List<ProformaInvoiceDetail> dets = proformaInvoiceDetailRepo
				.findByProformaInvoiceHdrId(updatedHdr.getProformaInvoiceHdrId());
		for (ProformaInvoiceDetail det : dets) {
//			List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
//					.findByReferenceIdAndReferenceType(det.getProformaInvoiceDetailId(), "Proforma");
//			Map<String, String> dynamicFields = new HashMap<>();
//
//			for (InvoiceMenuData data : menuDataList) {
//
//				InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);
//
//				if (menu != null) {
//					dynamicFields.put(menu.getMenuVariable(), data.getValue());
//				}
//			}
//
//			det.setDynamicFields(dynamicFields); // IMPORTANT
			det.setProformaInvoiceHdr(updatedHdr);
		}
		updatedHdr.setProformaInvoiceDetails(dets);
		return updatedHdr;
	}

	@Transactional
	public synchronized ProformaInvoiceHdr updateProformaInvoice(ProformaInvoiceHdr incomingHdr) {

		try {

			ProformaInvoiceHdr existingHdr = proformaInvoiceHdrRepo.findById(incomingHdr.getProformaInvoiceHdrId())
					.orElseThrow(() -> new IllegalArgumentException("Proforma Invoice Hdr Id Not Found"));
//			Long currentStatus = existingHdr.getExportInvoiceStatusId();
//			if (currentStatus != null && currentStatus >= 4L) {
//			    throw new IllegalStateException("Order has been sent to Production. Editing is locked.");
//			}

			boolean customerChanged = (incomingHdr.getCustomer() != null
					&& !incomingHdr.getCustomer().equals(existingHdr.getCustomer()));
			System.out.println("==customerChanged===incomingHdr.getCustomer()" + incomingHdr.getCustomer()
					+ "===existingHdr.getCustomer()" + existingHdr.getCustomer() + "==");
			List<ProductCatalog> products = productRepository.findAll();

			/*
			 * ========================================================== 2?? HEADER UPDATE
			 * ==========================================================
			 */
			existingHdr.setRfqHdrId(incomingHdr.getRfqHdrId());
			existingHdr.setProductCategoryId(incomingHdr.getProductCategoryId());
			existingHdr.setDealerDirectCustomer(incomingHdr.getDealerDirectCustomer());
			existingHdr.setCustomer(incomingHdr.getCustomer());
			existingHdr.setBillTo(incomingHdr.getBillTo());
			existingHdr.setPaymentTerms(incomingHdr.getPaymentTerms());
			existingHdr.setFinalDestination(incomingHdr.getFinalDestination());
			existingHdr.setPortOfDischarge(incomingHdr.getPortOfDischarge());
			existingHdr.setIncoTerms(incomingHdr.getIncoTerms());
			existingHdr.setCountry(incomingHdr.getCountry());
			existingHdr.setDeliveryAddress(incomingHdr.getDeliveryAddress());
			existingHdr.setDeliveryAddress1(incomingHdr.getDeliveryAddress1());
			existingHdr.setShipmentDate(incomingHdr.getShipmentDate());
			existingHdr.setTolerance(incomingHdr.getTolerance());
			existingHdr.setPacking(incomingHdr.getPacking());
			existingHdr.setPiValidity(incomingHdr.getPiValidity());
			existingHdr.setPoNumber(incomingHdr.getPoNumber());
			existingHdr.setPurchaseDate(incomingHdr.getPurchaseDate());
			existingHdr.setPortOfLoading(incomingHdr.getPortOfLoading());
			existingHdr.setCountryOfFinalDestination(incomingHdr.getCountryOfFinalDestination());
			existingHdr.setBankDetailId(incomingHdr.getBankDetailId());
			existingHdr.setHsnCode(incomingHdr.getHsnCode());
			existingHdr.setLcTerms(incomingHdr.getLcTerms());
			existingHdr.setConsignee(incomingHdr.getConsignee());
			existingHdr.setProformaDate(incomingHdr.getProformaDate());

			existingHdr.setSpecialInstructions(incomingHdr.getSpecialInstructions());
			existingHdr.setRemarks(incomingHdr.getRemarks());
			existingHdr.setModeOfTransport(incomingHdr.getModeOfTransport());
			existingHdr.setModeOfPackaging(incomingHdr.getModeOfPackaging());
			existingHdr.setCurrency(incomingHdr.getCurrency());
			existingHdr.setToleranceType(incomingHdr.getToleranceType());
			existingHdr.setOrderType(incomingHdr.getOrderType());
			existingHdr = proformaInvoiceHdrRepo.save(existingHdr);

			/*
			 * ========================================================== 2?? HANDLE DETAILS
			 * (ADD / UPDATE / DELETE)
			 * ==========================================================
			 */

			List<ProformaInvoiceDetail> existingDetails = proformaInvoiceDetailRepo
					.findByProformaInvoiceHdrId(existingHdr.getProformaInvoiceHdrId());

			Map<Long, ProformaInvoiceDetail> existingMap = existingDetails.stream()
					.collect(Collectors.toMap(ProformaInvoiceDetail::getProformaInvoiceDetailId, d -> d));

			List<Long> incomingIds = incomingHdr.getProformaInvoiceDetails().stream()
					.filter(d -> d.getProformaInvoiceDetailId() != null)
					.map(ProformaInvoiceDetail::getProformaInvoiceDetailId).collect(Collectors.toList());

			/* ================= DELETE REMOVED DETAILS ================= */
			for (ProformaInvoiceDetail oldDetail : existingDetails) {

				if (!incomingIds.contains(oldDetail.getProformaInvoiceDetailId())) {

					BigDecimal invoicedQty = coDetailRepo
							.sumInvoicedQtyByProformaDetailId(oldDetail.getProformaInvoiceDetailId());

					if (invoicedQty != null && invoicedQty.compareTo(BigDecimal.ZERO) > 0) {
						throw new IllegalArgumentException(
								"Cannot delete detail. Already invoiced qty exists: " + invoicedQty);
					}

					// Revoke CoDetail balance
					List<CoDetail> coDetails = coDetailRepo
							.findByProformaInvoiceDetailId(oldDetail.getProformaInvoiceDetailId());

					for (CoDetail co : coDetails) {
						co.setBalanceQty(BigDecimal.ZERO);
						coDetailRepo.save(co);
					}

//					// Delete menu data
//					invoiceMenuDataRepo.deleteByReferenceIdAndReferenceType(oldDetail.getProformaInvoiceDetailId(),
//							"Proforma");

					proformaInvoiceDetailRepo.delete(oldDetail);
				}
			}

			/* ================= ADD / UPDATE DETAILS ================= */
			for (ProformaInvoiceDetail incomingDetail : incomingHdr.getProformaInvoiceDetails()) {

				ProformaInvoiceDetail managedDetail;

				if (incomingDetail.getProformaInvoiceDetailId() != null) {

					// UPDATE
					managedDetail = existingMap.get(incomingDetail.getProformaInvoiceDetailId());

					if (managedDetail == null)
						throw new IllegalArgumentException("Detail not found for update");

				} else {

					// ADD
					managedDetail = new ProformaInvoiceDetail();
					managedDetail.setProformaInvoiceHdrId(existingHdr.getProformaInvoiceHdrId());
				}

				/* ---------- UOM Conversion ---------- */
				if ("Inch".equalsIgnoreCase(incomingDetail.getUom())) {
					if (incomingDetail.getSizeA1() != null)
						managedDetail.setSizeA1(incomingDetail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));

					if (incomingDetail.getSizeB1() != null)
						managedDetail.setSizeB1(incomingDetail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
				}

				/* ---------- Product Mapping ---------- */
				managedDetail.setProductQuality(incomingDetail.getProductQuality());

				ProductCatalog productCatalog = products.stream()
						.filter(p -> p.getQuality().equals(incomingDetail.getProductQuality())).findFirst()
						.orElseThrow(() -> new IllegalArgumentException("Product Not Found"));

				managedDetail.setProductId(productCatalog.getId());

				/* ---------- Copy Fields ---------- */
				managedDetail.setGsm(incomingDetail.getGsm());
				managedDetail.setSizeA(incomingDetail.getSizeA());
				managedDetail.setSizeB(incomingDetail.getSizeB());
				managedDetail.setBaseGsr(incomingDetail.getBaseGsr());
				managedDetail.setIncentiveAmount(incomingDetail.getIncentiveAmount());
				managedDetail.setModeOfPacking(incomingDetail.getModeOfPacking());
				managedDetail.setUom(incomingDetail.getUom());
				managedDetail.setExportPrice(incomingDetail.getExportPrice());
				managedDetail.setStdPrice(incomingDetail.getStdPrice());
				managedDetail.setSpecStatus(incomingDetail.getSpecStatus());
				managedDetail.setGrain(incomingDetail.getGrain());
				managedDetail.setNoOfSheets(incomingDetail.getNoOfSheets());
				managedDetail.setSubProductId(incomingDetail.getSubProductId());
				managedDetail.setPckType(incomingDetail.getPckType());
				managedDetail.setRfqDetId(incomingDetail.getRfqDetId());
				managedDetail.setUnit(incomingDetail.getUnit());
				managedDetail.setReamOD(incomingDetail.getReamOD());
				managedDetail.setReamWeight(incomingDetail.getReamWeight());
				managedDetail.setCoreID(incomingDetail.getCoreID());
				managedDetail.setSpecialInstructions(incomingDetail.getSpecialInstructions());
				managedDetail.setNomenclature(incomingDetail.getNomenclature());
				managedDetail.setUnit(incomingDetail.getUnit());
				managedDetail.setHsnCode(incomingDetail.getHsnCode());

				BigDecimal alreadyInvoicedQty = coDetailRepo
						.sumInvoicedQtyByProformaDetailId(incomingDetail.getProformaInvoiceDetailId());

				if (alreadyInvoicedQty == null)
					alreadyInvoicedQty = BigDecimal.ZERO;

				if (incomingDetail.getQuantity().compareTo(alreadyInvoicedQty) < 0) {
					throw new IllegalArgumentException(
							"Quantity cannot be less than already invoiced qty: " + alreadyInvoicedQty);
				}

				managedDetail.setQuantity(incomingDetail.getQuantity());
				managedDetail.setInvoicedQty(alreadyInvoicedQty);
				managedDetail.setBalanceQty(incomingDetail.getQuantity().subtract(alreadyInvoicedQty));
				managedDetail
						.setStatus(managedDetail.getBalanceQty().compareTo(BigDecimal.ZERO) == 0 ? "Closed" : "Open");

				managedDetail = proformaInvoiceDetailRepo.save(managedDetail);

				/* ---- Update CoDetail Balance ---- */
				List<CoDetail> coDetails = coDetailRepo
						.findByProformaInvoiceDetailId(managedDetail.getProformaInvoiceDetailId());

				for (CoDetail co : coDetails) {
					co.setBalanceQty(managedDetail.getBalanceQty());
					coDetailRepo.save(co);
				}

				/* ---- Dynamic Fields ---- */
//				invoiceMenuDataRepo.deleteByReferenceIdAndReferenceType(managedDetail.getProformaInvoiceDetailId(),
//						"Proforma");

//				if (incomingDetail.getDynamicFields() != null) {
//
//					for (Map.Entry<String, String> entry : incomingDetail.getDynamicFields().entrySet()) {
//
//						InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());
//
//						if (menu != null) {
//							InvoiceMenuData data = new InvoiceMenuData();
//							data.setReferenceId(managedDetail.getProformaInvoiceDetailId());
//							data.setInvoiceMenuId(menu.getId());
//							data.setValue(entry.getValue());
//							data.setReferenceType("Proforma");
//							invoiceMenuDataRepo.save(data);
//						}
//					}
//				}
			}

			/*
			 * ========================================================== 4?? SAVE HEADER
			 * ==========================================================
			 */

			/* ---------------- APPROVAL RESET ---------------- */
			if (existingHdr.getExportInvoiceStatusId() == 30) {

				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("ProformaInvoiceProcess",
						existingHdr.getProformaInvoiceHdrId());

				for (int i = 0; i < approvalHist.size(); i++) {
					ApprovalsHistory h = approvalHist.get(i);

//					if (i == 0) {
//						h.setApprovedBy(existingHdr.getCreatedBy());
//						h.setUpdatedOn(LocalDateTime.now());
//						h.setApproverRemarks("NA");
//						h.setIsApproved(1);
//						h.setIsCancelled(0);
//						h.setShowApproval(0);
//					} else {
//						h.setApprovedBy(0);
//						h.setApproverRemarks("");
//						h.setIsApproved(0);
//						h.setIsCancelled(0);
//						h.setShowApproval(i == 1 ? 1 : 0);
//					}
//					approvalsHisRepo.save(h);

					if (i == 0) {
						h.setApprovedBy(existingHdr.getCreatedBy());
						h.setUpdatedOn(LocalDateTime.now());
						h.setApproverRemarks("NA");
						h.setIsApproved(1);
						h.setIsCancelled(0);
						h.setShowApproval(0);
					} else if (i == 1) {
						h.setApprovedBy(0);
						h.setApproverRemarks("");
						h.setIsApproved(0);
						h.setIsCancelled(0);
						h.setShowApproval(1);
					}
				}
				if (!approvalHist.isEmpty()) {
					approvalsHisRepo.saveAll(approvalHist);
				}
//				existingHdr.setExportInvoiceStatusId(10L);
				if (existingHdr.getExportInvoiceStatusId() == 30 && customerChanged) {
					System.out
							.println("==existingHdr.getExportInvoiceStatusId==" + existingHdr.getExportInvoiceStatusId()
									+ "===customerChanged==" + customerChanged + "===");

					existingHdr.setExportInvoiceStatusId(50L);
				} else {
					existingHdr.setExportInvoiceStatusId(10L);
				}
				existingHdr = proformaInvoiceHdrRepo.save(existingHdr);
			}

			List<ProformaInvoiceDetail> dets = proformaInvoiceDetailRepo
					.findByProformaInvoiceHdrId(existingHdr.getProformaInvoiceHdrId());

			/*
			 * ========================================================== 5?? ORDER STATUS
			 * UPDATE ==========================================================
			 */
			boolean allClosed = dets.stream().allMatch(
					pd -> pd.getInvoicedQty() != null && pd.getInvoicedQty().compareTo(pd.getQuantity()) == 0);

			existingHdr.setOrderStatus(allClosed ? "Closed" : "Open");

			existingHdr = proformaInvoiceHdrRepo.save(existingHdr);

			ProformaInvoiceHdr updatedHdr = proformaInvoiceHdrRepo.findById(existingHdr.getProformaInvoiceHdrId())
					.orElseThrow(() -> new RuntimeException("Proforma not found"));

			for (ProformaInvoiceDetail det : dets) {

//				List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
//						.findByReferenceIdAndReferenceType(det.getRfqDetId(), "Proforma");
//
//				Map<String, String> dynamicFields = new HashMap<>();
//
//				for (InvoiceMenuData data : menuDataList) {
//
//					InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);
//
//					if (menu != null) {
//						dynamicFields.put(menu.getMenuVariable(), data.getValue());
//					}
//				}
//
//				det.setDynamicFields(dynamicFields);
				det.setProformaInvoiceHdr(updatedHdr);
			}

			updatedHdr.setProformaInvoiceDetails(dets);

			return updatedHdr;

		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	public synchronized ProformaInvoiceHdr updateProformaInvoiceNew(ProformaInvoiceHdr incomingHdr) {

		try {

			ProformaInvoiceHdr existingHdr = proformaInvoiceHdrRepo.findById(incomingHdr.getProformaInvoiceHdrId())
					.orElseThrow(() -> new IllegalArgumentException("Proforma Invoice Hdr Id Not Found"));
//			Long currentStatus = existingHdr.getExportInvoiceStatusId();
//			if (currentStatus != null && currentStatus >= 4L) {
//			    throw new IllegalStateException("Order has been sent to Production. Editing is locked.");
//			}

			List<ProformaInvoiceDetail> existingDetails = proformaInvoiceDetailRepo
					.findByProformaInvoiceHdrId(existingHdr.getProformaInvoiceHdrId());

			createProformaInvoiceBackup(existingHdr, existingDetails);

			boolean customerChanged = (incomingHdr.getCustomer() != null
					&& !incomingHdr.getCustomer().equals(existingHdr.getCustomer()));
			System.out.println("==customerChanged===incomingHdr.getCustomer()" + incomingHdr.getCustomer()
					+ "===existingHdr.getCustomer()" + existingHdr.getCustomer() + "==");
			List<ProductCatalog> products = productRepository.findAll();

			/*
			 * ========================================================== 2?? HEADER UPDATE
			 * ==========================================================
			 */
			existingHdr.setRfqHdrId(incomingHdr.getRfqHdrId());
			existingHdr.setProductCategoryId(incomingHdr.getProductCategoryId());
			existingHdr.setDealerDirectCustomer(incomingHdr.getDealerDirectCustomer());
			existingHdr.setCustomer(incomingHdr.getCustomer());
			existingHdr.setBillTo(incomingHdr.getBillTo());
			existingHdr.setPaymentTerms(incomingHdr.getPaymentTerms());
			existingHdr.setFinalDestination(incomingHdr.getFinalDestination());
			existingHdr.setPortOfDischarge(incomingHdr.getPortOfDischarge());
			existingHdr.setIncoTerms(incomingHdr.getIncoTerms());
			existingHdr.setCountry(incomingHdr.getCountry());
			existingHdr.setDeliveryAddress(incomingHdr.getDeliveryAddress());
			existingHdr.setDeliveryAddress1(incomingHdr.getDeliveryAddress1());
			existingHdr.setShipmentDate(incomingHdr.getShipmentDate());
			existingHdr.setTolerance(incomingHdr.getTolerance());
			existingHdr.setPacking(incomingHdr.getPacking());
			existingHdr.setPiValidity(incomingHdr.getPiValidity());
			existingHdr.setPoNumber(incomingHdr.getPoNumber());
			existingHdr.setPurchaseDate(incomingHdr.getPurchaseDate());
			existingHdr.setPortOfLoading(incomingHdr.getPortOfLoading());
			existingHdr.setCountryOfFinalDestination(incomingHdr.getCountryOfFinalDestination());
			existingHdr.setBankDetailId(incomingHdr.getBankDetailId());
			existingHdr.setHsnCode(incomingHdr.getHsnCode());
			existingHdr.setLcTerms(incomingHdr.getLcTerms());
			existingHdr.setConsignee(incomingHdr.getConsignee());
			existingHdr.setProformaDate(incomingHdr.getProformaDate());

			existingHdr.setSpecialInstructions(incomingHdr.getSpecialInstructions());
			existingHdr.setRemarks(incomingHdr.getRemarks());
			existingHdr.setModeOfTransport(incomingHdr.getModeOfTransport());
			existingHdr.setModeOfPackaging(incomingHdr.getModeOfPackaging());
			existingHdr.setCurrency(incomingHdr.getCurrency());
			existingHdr.setToleranceType(incomingHdr.getToleranceType());
			existingHdr.setOrderType(incomingHdr.getOrderType());
			existingHdr = proformaInvoiceHdrRepo.save(existingHdr);

			/*
			 * ========================================================== 2?? HANDLE DETAILS
			 * (ADD / UPDATE / DELETE)
			 * ==========================================================
			 */

			Map<Long, ProformaInvoiceDetail> existingMap = existingDetails.stream()
					.collect(Collectors.toMap(ProformaInvoiceDetail::getProformaInvoiceDetailId, d -> d));

			List<Long> incomingIds = incomingHdr.getProformaInvoiceDetails().stream()
					.filter(d -> d.getProformaInvoiceDetailId() != null)
					.map(ProformaInvoiceDetail::getProformaInvoiceDetailId).collect(Collectors.toList());

			/* ================= DELETE REMOVED DETAILS ================= */
			for (ProformaInvoiceDetail oldDetail : existingDetails) {

				if (!incomingIds.contains(oldDetail.getProformaInvoiceDetailId())) {

					BigDecimal invoicedQty = coDetailRepo
							.sumInvoicedQtyByProformaDetailId(oldDetail.getProformaInvoiceDetailId());

					if (invoicedQty != null && invoicedQty.compareTo(BigDecimal.ZERO) > 0) {
						throw new IllegalArgumentException(
								"Cannot delete detail. Already invoiced qty exists: " + invoicedQty);
					}

					// Revoke CoDetail balance
					List<CoDetail> coDetails = coDetailRepo
							.findByProformaInvoiceDetailId(oldDetail.getProformaInvoiceDetailId());

					for (CoDetail co : coDetails) {
						co.setBalanceQty(BigDecimal.ZERO);
						coDetailRepo.save(co);
					}

//					// Delete menu data
//					invoiceMenuDataRepo.deleteByReferenceIdAndReferenceType(oldDetail.getProformaInvoiceDetailId(),
//							"Proforma");

					proformaInvoiceDetailRepo.delete(oldDetail);
				}
			}

			/* ================= ADD / UPDATE DETAILS ================= */
			for (ProformaInvoiceDetail incomingDetail : incomingHdr.getProformaInvoiceDetails()) {

				ProformaInvoiceDetail managedDetail;

				if (incomingDetail.getProformaInvoiceDetailId() != null) {

					// UPDATE
					managedDetail = existingMap.get(incomingDetail.getProformaInvoiceDetailId());

					if (managedDetail == null)
						throw new IllegalArgumentException("Detail not found for update");

				} else {

					// ADD
					managedDetail = new ProformaInvoiceDetail();
					managedDetail.setProformaInvoiceHdrId(existingHdr.getProformaInvoiceHdrId());
				}

				/* ---------- UOM Conversion ---------- */
				if ("Inch".equalsIgnoreCase(incomingDetail.getUom())) {
					if (incomingDetail.getSizeA1() != null)
						managedDetail.setSizeA1(incomingDetail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));

					if (incomingDetail.getSizeB1() != null)
						managedDetail.setSizeB1(incomingDetail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
				}

				/* ---------- Product Mapping ---------- */
				managedDetail.setProductQuality(incomingDetail.getProductQuality());

				ProductCatalog productCatalog = products.stream()
						.filter(p -> p.getQuality().equals(incomingDetail.getProductQuality())).findFirst()
						.orElseThrow(() -> new IllegalArgumentException("Product Not Found"));

				managedDetail.setProductId(productCatalog.getId());

				/* ---------- Copy Fields ---------- */
				managedDetail.setGsm(incomingDetail.getGsm());
				managedDetail.setSizeA(incomingDetail.getSizeA());
				managedDetail.setSizeB(incomingDetail.getSizeB());
				managedDetail.setBaseGsr(incomingDetail.getBaseGsr());
				managedDetail.setIncentiveAmount(incomingDetail.getIncentiveAmount());
				managedDetail.setModeOfPacking(incomingDetail.getModeOfPacking());
				managedDetail.setUom(incomingDetail.getUom());
				managedDetail.setExportPrice(incomingDetail.getExportPrice());
				managedDetail.setStdPrice(incomingDetail.getStdPrice());
				managedDetail.setSpecStatus(incomingDetail.getSpecStatus());
				managedDetail.setGrain(incomingDetail.getGrain());
				managedDetail.setNoOfSheets(incomingDetail.getNoOfSheets());
				managedDetail.setSubProductId(incomingDetail.getSubProductId());
				managedDetail.setPckType(incomingDetail.getPckType());
				managedDetail.setRfqDetId(incomingDetail.getRfqDetId());
				managedDetail.setUnit(incomingDetail.getUnit());
				managedDetail.setReamOD(incomingDetail.getReamOD());
				managedDetail.setReamWeight(incomingDetail.getReamWeight());
				managedDetail.setCoreID(incomingDetail.getCoreID());
				managedDetail.setSpecialInstructions(incomingDetail.getSpecialInstructions());
				managedDetail.setNomenclature(incomingDetail.getNomenclature());
				managedDetail.setUnit(incomingDetail.getUnit());
				managedDetail.setHsnCode(incomingDetail.getHsnCode());

				BigDecimal alreadyInvoicedQty = coDetailRepo
						.sumInvoicedQtyByProformaDetailId(incomingDetail.getProformaInvoiceDetailId());

				if (alreadyInvoicedQty == null)
					alreadyInvoicedQty = BigDecimal.ZERO;

				if (incomingDetail.getQuantity().compareTo(alreadyInvoicedQty) < 0) {
					throw new IllegalArgumentException(
							"Quantity cannot be less than already invoiced qty: " + alreadyInvoicedQty);
				}

				managedDetail.setQuantity(incomingDetail.getQuantity());
				managedDetail.setInvoicedQty(alreadyInvoicedQty);
				managedDetail.setBalanceQty(incomingDetail.getQuantity().subtract(alreadyInvoicedQty));
				managedDetail
						.setStatus(managedDetail.getBalanceQty().compareTo(BigDecimal.ZERO) == 0 ? "Closed" : "Open");

				managedDetail = proformaInvoiceDetailRepo.save(managedDetail);

				/* ---- Update CoDetail Balance ---- */
				List<CoDetail> coDetails = coDetailRepo
						.findByProformaInvoiceDetailId(managedDetail.getProformaInvoiceDetailId());

				for (CoDetail co : coDetails) {
					co.setBalanceQty(managedDetail.getBalanceQty());
					coDetailRepo.save(co);
				}

				/* ---- Dynamic Fields ---- */
//				invoiceMenuDataRepo.deleteByReferenceIdAndReferenceType(managedDetail.getProformaInvoiceDetailId(),
//						"Proforma");

//				if (incomingDetail.getDynamicFields() != null) {
//
//					for (Map.Entry<String, String> entry : incomingDetail.getDynamicFields().entrySet()) {
//
//						InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());
//
//						if (menu != null) {
//							InvoiceMenuData data = new InvoiceMenuData();
//							data.setReferenceId(managedDetail.getProformaInvoiceDetailId());
//							data.setInvoiceMenuId(menu.getId());
//							data.setValue(entry.getValue());
//							data.setReferenceType("Proforma");
//							invoiceMenuDataRepo.save(data);
//						}
//					}
//				}
			}

			/*
			 * ========================================================== 4?? SAVE HEADER
			 * ==========================================================
			 */

			/* ---------------- APPROVAL RESET ---------------- */
//			if (existingHdr.getExportInvoiceStatusId() == 30) {
//
//				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("ProformaInvoiceProcess",
//						existingHdr.getProformaInvoiceHdrId());
//
//				for (int i = 0; i < approvalHist.size(); i++) {
//					ApprovalsHistory h = approvalHist.get(i);
//
////					if (i == 0) {
////						h.setApprovedBy(existingHdr.getCreatedBy());
////						h.setUpdatedOn(LocalDateTime.now());
////						h.setApproverRemarks("NA");
////						h.setIsApproved(1);
////						h.setIsCancelled(0);
////						h.setShowApproval(0);
////					} else {
////						h.setApprovedBy(0);
////						h.setApproverRemarks("");
////						h.setIsApproved(0);
////						h.setIsCancelled(0);
////						h.setShowApproval(i == 1 ? 1 : 0);
////					}
////					approvalsHisRepo.save(h);
//
//					if (i == 0) {
//						h.setApprovedBy(existingHdr.getCreatedBy());
//						h.setUpdatedOn(LocalDateTime.now());
//						h.setApproverRemarks("NA");
//						h.setIsApproved(1);
//						h.setIsCancelled(0);
//						h.setShowApproval(0);
//					} else if (i == 1) {
//						h.setApprovedBy(0);
//						h.setApproverRemarks("");
//						h.setIsApproved(0);
//						h.setIsCancelled(0);
//						h.setShowApproval(1);
//					}
//				}
//				if (!approvalHist.isEmpty()) {
//					approvalsHisRepo.saveAll(approvalHist);
//				}
////				existingHdr.setExportInvoiceStatusId(10L);
//				if (existingHdr.getExportInvoiceStatusId() == 30 && customerChanged) {
//					System.out
//							.println("==existingHdr.getExportInvoiceStatusId==" + existingHdr.getExportInvoiceStatusId()
//									+ "===customerChanged==" + customerChanged + "===");
//
//					existingHdr.setExportInvoiceStatusId(50L);
//				} else {
//					existingHdr.setExportInvoiceStatusId(10L);
//				}
//				existingHdr = proformaInvoiceHdrRepo.save(existingHdr);
//			}
////new logics 
///
			/* ---------------- APPROVAL RESET ---------------- */
			if (existingHdr.getExportInvoiceStatusId() != null && existingHdr.getExportInvoiceStatusId() == 30L) {

				// 1. Existing approval history backup
				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("ProformaInvoiceProcess",
						existingHdr.getProformaInvoiceHdrId());

				for (ApprovalsHistory h : approvalHist) {

					ApprovalsHistoryBackups backup = new ApprovalsHistoryBackups();

					backup.setOriginalApprovalHistoryId(h.getApprovalHistoryId());
					backup.setApprover(h.getApprover());
					backup.setApproverRemarks(h.getApproverRemarks());
					backup.setAuthorityId(h.getAuthorityId());
					backup.setId(h.getId());
					backup.setAppType(h.getAppType());
					backup.setShowApproval(h.getShowApproval());
					backup.setIsApproved(h.getIsApproved());
					backup.setIsCancelled(h.getIsCancelled());
					backup.setApprovedBy(h.getApprovedBy());
					backup.setDepartmentId(h.getDepartmentId());
					backup.setBackedUpOn(LocalDateTime.now());

					approvalsHisBackupsRepo.save(backup);
				}

				// 2. Delete existing approval history
				approvalsHisRepo.deleteByIdAndAppType(existingHdr.getProformaInvoiceHdrId(), "ProformaInvoiceProcess");

				// 3. Get approval process configuration
				Optional<ApprovalProcess> approvalProcessOpt = approvalRepo.findByProcessName("ProformaInvoiceProcess");

				if (approvalProcessOpt.isPresent()) {

					ApprovalProcess approvalProcess = approvalProcessOpt.get();

					// 4. Add creator approval history
					if (approvalProcess.getIncludeCreator() == ActiveStatus.Yes) {

						ApprovalsHistory creatorHistory = new ApprovalsHistory();

						creatorHistory.setAppType(approvalProcess.getProcessName());
						creatorHistory.setId(existingHdr.getProformaInvoiceHdrId());
						creatorHistory.setAuthorityId(0);
						creatorHistory.setShowApproval(0);
						creatorHistory.setIsApproved(1);
						creatorHistory.setIsCancelled(0);
						creatorHistory.setApprovedBy(incomingHdr.getCreatedBy());

						approvalsHisRepo.save(creatorHistory);
					}

					// 5. Add first authority as pending
					List<ApprovalAuthorities> authorities = new ArrayList<>(approvalProcess.getAuthorities());

					Collections.sort(authorities);

					if (!authorities.isEmpty()) {

						ApprovalAuthorities authority = authorities.get(0);

						ApprovalsHistory newHistory = new ApprovalsHistory();

						newHistory.setAppType(approvalProcess.getProcessName());
						newHistory.setId(existingHdr.getProformaInvoiceHdrId());
						newHistory.setAuthorityId(authority.getAuthorityId());
						newHistory.setShowApproval(1);
						newHistory.setIsApproved(0);
						newHistory.setIsCancelled(0);

						approvalsHisRepo.save(newHistory);
					}
				}

				// 6. Update Proforma status
				if (existingHdr.getExportInvoiceStatusId() == 30L) {
					existingHdr.setExportInvoiceStatusId(50L);
				} else {
					existingHdr.setExportInvoiceStatusId(10L);
				}

				existingHdr = proformaInvoiceHdrRepo.save(existingHdr);
			}

			List<ProformaInvoiceDetail> dets = proformaInvoiceDetailRepo
					.findByProformaInvoiceHdrId(existingHdr.getProformaInvoiceHdrId());

			/*
			 * ========================================================== 5?? ORDER STATUS
			 * UPDATE ==========================================================
			 */
			boolean allClosed = dets.stream().allMatch(
					pd -> pd.getInvoicedQty() != null && pd.getInvoicedQty().compareTo(pd.getQuantity()) == 0);

			existingHdr.setOrderStatus(allClosed ? "Closed" : "Open");

			existingHdr = proformaInvoiceHdrRepo.save(existingHdr);

			ProformaInvoiceHdr updatedHdr = proformaInvoiceHdrRepo.findById(existingHdr.getProformaInvoiceHdrId())
					.orElseThrow(() -> new RuntimeException("Proforma not found"));

			for (ProformaInvoiceDetail det : dets) {

//				List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
//						.findByReferenceIdAndReferenceType(det.getRfqDetId(), "Proforma");
//
//				Map<String, String> dynamicFields = new HashMap<>();
//
//				for (InvoiceMenuData data : menuDataList) {
//
//					InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);
//
//					if (menu != null) {
//						dynamicFields.put(menu.getMenuVariable(), data.getValue());
//					}
//				}
//
//				det.setDynamicFields(dynamicFields);
				det.setProformaInvoiceHdr(updatedHdr);
			}

			updatedHdr.setProformaInvoiceDetails(dets);

			return updatedHdr;

		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	private void createProformaInvoiceBackup(ProformaInvoiceHdr existingHdr,
			List<ProformaInvoiceDetail> existingDetails) {

		LocalDateTime now = LocalDateTime.now();

		// ---- Version: same PI-???? latest +1 ----
		Long nextVersion = proformaInvoiceHdrBackupsRepository
				.findFirstByProformaInvoiceHdrIdOrderByVersionDesc(existingHdr.getProformaInvoiceHdrId())
				.map(b -> b.getVersion() == null ? 1L : b.getVersion() + 1).orElse(1L);

		// ============================================================
		// HEADER BACKUP (mirror every field of ProformaInvoiceHdr)
		// ============================================================
		ProformaInvoiceHdrBackups headerBackup = new ProformaInvoiceHdrBackups();

		headerBackup.setProformaInvoiceHdrId(existingHdr.getProformaInvoiceHdrId());
		headerBackup.setRfqType(existingHdr.getRfqType());
		headerBackup.setConsignee(existingHdr.getConsignee());
		headerBackup.setProformaNo(existingHdr.getProformaNo());
		headerBackup.setInvoiceNo(existingHdr.getInvoiceNo());
		headerBackup.setProformaDate(existingHdr.getProformaDate());
		headerBackup.setProductCategoryId(existingHdr.getProductCategoryId());
		headerBackup.setLcTerms(existingHdr.getLcTerms());
		headerBackup.setBillTo(existingHdr.getBillTo());
		headerBackup.setCompanyId(existingHdr.getCompanyId());
		headerBackup.setCompanyLocation(existingHdr.getCompanyLocation());
		headerBackup.setUnit(existingHdr.getUnit());
		headerBackup.setBankDetailId(existingHdr.getBankDetailId());
		headerBackup.setHsnCode(existingHdr.getHsnCode());
		headerBackup.setPoNumber(existingHdr.getPoNumber());
		headerBackup.setPurchaseDate(existingHdr.getPurchaseDate());
		headerBackup.setCustomer(existingHdr.getCustomer());
		headerBackup.setDealerDirectCustomer(existingHdr.getDealerDirectCustomer());
		headerBackup.setDeliveryAddress(existingHdr.getDeliveryAddress());
		headerBackup.setPaymentTerms(existingHdr.getPaymentTerms());
		headerBackup.setCountry(existingHdr.getCountry());
		headerBackup.setIncoTerms(existingHdr.getIncoTerms());
		headerBackup.setModeOfTransport(existingHdr.getModeOfTransport());
		headerBackup.setShipmentDate(existingHdr.getShipmentDate());
		headerBackup.setToleranceType(existingHdr.getToleranceType());
		headerBackup.setTolerance(existingHdr.getTolerance());
		headerBackup.setPacking(existingHdr.getPacking());
		headerBackup.setPiValidity(existingHdr.getPiValidity());
		headerBackup.setPortOfLoading(existingHdr.getPortOfLoading());
		headerBackup.setModeOfPackaging(existingHdr.getModeOfPackaging());
		headerBackup.setCurrency(existingHdr.getCurrency());
		headerBackup.setPortOfDischarge(existingHdr.getPortOfDischarge());
		headerBackup.setExportInvoiceStatusId(existingHdr.getExportInvoiceStatusId());
		headerBackup.setRemarks(existingHdr.getRemarks());
		headerBackup.setRfqHdrId(existingHdr.getRfqHdrId());
		headerBackup.setApprovedByForPi(existingHdr.getApprovedByForPi());
		headerBackup.setApprovedDateForPi(existingHdr.getApprovedDateForPi());
		headerBackup.setFinalDestination(existingHdr.getFinalDestination());
		headerBackup.setCountryOfFinalDestination(existingHdr.getCountryOfFinalDestination());
		headerBackup.setOrderType(existingHdr.getOrderType());
		headerBackup.setCancelRemarksForPi(existingHdr.getCancelRemarksForPi());
		headerBackup.setCancelledByForPi(existingHdr.getCancelledByForPi());
		headerBackup.setCancelledDateForPi(existingHdr.getCancelledDateForPi());
		headerBackup.setDeliveryAddress1(existingHdr.getDeliveryAddress1());
		headerBackup.setOrderStatus(existingHdr.getOrderStatus());
		headerBackup.setExportInvoiceCreated(existingHdr.getExportInvoiceCreated());
		headerBackup.setCfsGenerated(existingHdr.getCfsGenerated());
		headerBackup.setSpecialInstructions(existingHdr.getSpecialInstructions());
		headerBackup.setVersion(nextVersion);
		headerBackup.setBackedUpOn(now);

		headerBackup = proformaInvoiceHdrBackupsRepository.save(headerBackup);

		// ============================================================
		// DETAIL BACKUPS (mirror every field of ProformaInvoiceDetail)
		// ============================================================
		List<ProformaInvoiceDetailBackups> detailBackups = new ArrayList<>();

		for (ProformaInvoiceDetail d : existingDetails) {

			ProformaInvoiceDetailBackups db = new ProformaInvoiceDetailBackups();

			db.setProformaInvoiceDetailId(d.getProformaInvoiceDetailId());
			db.setProformaInvoiceHdrBackupsId(headerBackup.getProformaInvoiceHdrBackupsId());

			db.setProformaInvoiceHdrId(d.getProformaInvoiceHdrId());

			db.setProductQuality(d.getProductQuality());
			db.setGsm(d.getGsm());
			db.setSizeA(d.getSizeA());
			db.setSizeB(d.getSizeB());
			db.setSizeA1(d.getSizeA1());
			db.setSizeB1(d.getSizeB1());
			db.setGrain(d.getGrain());
			db.setModeOfPacking(d.getModeOfPacking());
			db.setHsnCode(d.getHsnCode());
			db.setSpecialInstructions(d.getSpecialInstructions());
			db.setUnit(d.getUnit());
			db.setQuantity(d.getQuantity());
			db.setNoOfSheets(d.getNoOfSheets());
			db.setReamWeight(d.getReamWeight());
			db.setCoreID(d.getCoreID());
			db.setReamOD(d.getReamOD());
			db.setPckType(d.getPckType());
			db.setRfqDetId(d.getRfqDetId());

			db.setStdPrice(d.getStdPrice());
			db.setProductPrice(d.getProductPrice());
			db.setProductId(d.getProductId());
			db.setNetAmt(d.getNetAmt());

			db.setSpecStatus(d.getSpecStatus());
			db.setNomenclature(d.getNomenclature());
			db.setStatus(d.getStatus());
			db.setInvoicedQty(d.getInvoicedQty());
			db.setBalanceQty(d.getBalanceQty());
			db.setIncentiveAmount(d.getIncentiveAmount());
			db.setUom(d.getUom());
			db.setSubProductId(d.getSubProductId());
			db.setBaseGsr(d.getBaseGsr());
			db.setExportPrice(d.getExportPrice());

			db.setVersion(nextVersion);
			db.setBackedUpOn(now);

			detailBackups.add(db);
		}

		if (!detailBackups.isEmpty()) {
			proformaInvoiceDetailBackupsRepo.saveAll(detailBackups);
		}
	}

	public String cancelProformaInvoice(ProformaInvoiceHdr proformaInvoiceHdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		ProformaInvoiceHdr existingProformaInvoiceHdr = proformaInvoiceHdrRepo
				.findById(proformaInvoiceHdr.getProformaInvoiceHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Proforma Invoice Hdr Id Not Found"));
		existingProformaInvoiceHdr.setExportInvoiceStatusId(40l);
		existingProformaInvoiceHdr.setCancelledByForPi(userName);
		existingProformaInvoiceHdr.setCancelledDateForPi(LocalDate.now());
		existingProformaInvoiceHdr.setCancelRemarksForPi(proformaInvoiceHdr.getCancelRemarksForPi());
		proformaInvoiceHdrRepo.save(existingProformaInvoiceHdr);
		return "SOC Cancelled Successfully";
	}

	public List<ProformaInvoiceHdr> searchProformaInvoice(ProformaInvoiceHdr proformaInvoiceHdr) {
		boolean flag = false;

		if (proformaInvoiceHdr == null)
			return Collections.emptyList();

		List<Specification<ProformaInvoiceHdr>> specs = new ArrayList<>();

		if (proformaInvoiceHdr.getCustomer() != null && proformaInvoiceHdr.getCustomer() > 0) {
			specs.add(ProformaInvoiceSpecification.customer(proformaInvoiceHdr.getCustomer()));
		}
		if (proformaInvoiceHdr.getDealerDirectCustomer() != null && proformaInvoiceHdr.getDealerDirectCustomer() > 0) {
			Long dealerId = proformaInvoiceHdr.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(ProformaInvoiceSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (proformaInvoiceHdr.getExportInvoiceStatusId() != null
				&& proformaInvoiceHdr.getExportInvoiceStatusId() >= 0) {
			flag = proformaInvoiceHdr.getExportInvoiceStatusId() == 40;
			specs.add(ProformaInvoiceSpecification.orderStatusId(proformaInvoiceHdr.getExportInvoiceStatusId()));
		}
		if (proformaInvoiceHdr.getFromDate() != null) {
			specs.add(ProformaInvoiceSpecification.ordFromDate(proformaInvoiceHdr.getFromDate()));
		}
		if (proformaInvoiceHdr.getToDate() != null) {
			specs.add(ProformaInvoiceSpecification.ordTillDate(proformaInvoiceHdr.getToDate()));
		}
		if (proformaInvoiceHdr.getUnit() != null && !proformaInvoiceHdr.getUnit().trim().isEmpty()) {
			specs.add(ProformaInvoiceSpecification.unit(proformaInvoiceHdr.getUnit()));
		}
		if (!flag) {
			specs.add(ProformaInvoiceSpecification.orderStatusNotEqual(40l));
		}

		Specification<ProformaInvoiceHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return proformaInvoiceHdrRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "proformaInvoiceHdrId"));
	}

	public List<LoadOptionsDto> loadProformaInvoiceDTO() {
		return proformaInvoiceHdrRepo.findLoadOptions(30l);
	}

	public ProformaInvoiceHdr findByProformaInvoiceHdrId(Long proformaInvoiceHdrId) {
//		return proformaInvoiceHdrRepo.findById(proformaInvoiceHdrId)
//				.orElseThrow(() -> new IllegalArgumentException("Proforma Invoice Id Not Found"));
		System.out.println("Id===>" + proformaInvoiceHdrId);
		ProformaInvoiceHdr hdr = proformaInvoiceHdrRepo.findById(proformaInvoiceHdrId)
				.orElseThrow(() -> new RuntimeException("Proforma not found"));

		List<ProformaInvoiceDetail> details = proformaInvoiceDetailRepo
				.findByProformaInvoiceHdrId(hdr.getProformaInvoiceHdrId());
		for (ProformaInvoiceDetail det : details) {

			List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
					.findByReferenceIdAndReferenceType(det.getRfqDetId(), "RFQ");

			Map<String, String> dynamicFields = new HashMap<>();

			for (InvoiceMenuData data : menuDataList) {

				InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);

				if (menu != null) {
					dynamicFields.put(menu.getMenuVariable(), data.getValue());
				}
			}

			det.setDynamicFields(dynamicFields);
			det.setProformaInvoiceHdr(hdr);
		}
		hdr.setProformaInvoiceDetails(details);
		return hdr;
	}

	public ProformaInvoiceHdrBackups findByProformaInvoiceHdrIdBackups(Long proformaInvoiceHdrId) {
//		return proformaInvoiceHdrRepo.findById(proformaInvoiceHdrId)
//				.orElseThrow(() -> new IllegalArgumentException("Proforma Invoice Id Not Found"));
		System.out.println("Id===>" + proformaInvoiceHdrId);
		ProformaInvoiceHdrBackups hdr = proformaInvoiceHdrBackupsRepository
				.findFirstByProformaInvoiceHdrIdOrderByVersionDesc(proformaInvoiceHdrId)
				.orElseThrow(() -> new RuntimeException("Proforma not found"));

		List<ProformaInvoiceDetailBackups> details = proformaInvoiceDetailBackupsRepo
				.findByProformaInvoiceHdrBackupsId(hdr.getProformaInvoiceHdrBackupsId());
		for (ProformaInvoiceDetailBackups det : details) {

			List<InvoiceMenuDataBackups> menuDataList = invoiceMenuDataBAckupsRepo
					.findByReferenceIdAndReferenceType(det.getRfqDetId(), "RFQ");

			Map<String, String> dynamicFields = new HashMap<>();

			for (InvoiceMenuDataBackups data : menuDataList) {

				InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);

				if (menu != null) {
					dynamicFields.put(menu.getMenuVariable(), data.getValue());
				}
			}

			det.setDynamicFields(dynamicFields);
			det.setProformaInvoiceHdrBackups(hdr);
		}
		hdr.setProformaInvoiceDetailsBackups(details);
		return hdr;
	}

	public List<LoadOptionsDto> getBankDetails() {
		return bankDetailMasterRepo.findAll().stream()
				.map(item -> new LoadOptionsDto(item.getId(),
						item.getBankName() + "-" + item.getAccountNo() + "-" + item.getSwiftCode()))
				.collect(Collectors.toList());
	}

	public List<CfsInvoiceHdr> getAllCfsInvoice() {
		return cfsInvoiceHdrRepo.findAll(Sort.by(Sort.Direction.DESC, "cfsInvoiceHdrId"));
	}

	@Transactional
	public CfsInvoiceHdr generateCfsInvoice(CfsInvoiceHdr cfsInvoiceHdr) {
		Optional<ProformaInvoiceHdr> proformaHdr = proformaInvoiceHdrRepo
				.findById(cfsInvoiceHdr.getProformaInvoiceHdrId());

		List<ProductCatalog> products = productRepository.findAll();
		List<CfsInvoiceDetail> details = cfsInvoiceHdr.getCfsInvoiceDetail();
		Long firstProductId = cfsInvoiceHdr.getCfsInvoiceDetail().get(0).getProductId();
		String unit = products.stream().filter(p -> p.getId().equals(firstProductId))
				.map(ProductCatalog::getMachineName).findFirst()
				.orElseThrow(() -> new IllegalStateException("Product not found for id: " + firstProductId));

		String invoiceNo = orderSequenceService.getNextExportInvoiceNo(LocalDate.now(), unit);
		cfsInvoiceHdr.setInvoiceNo(invoiceNo);
		CfsInvoiceHdr savedHdr = cfsInvoiceHdrRepo.save(cfsInvoiceHdr);
		for (CfsInvoiceDetail det : details) {
			det.setCfsInvoiceHdrId(savedHdr.getCfsInvoiceHdrId());
		}
		cfsInvoiceDetailRepo.saveAll(details);

		if (proformaHdr.isPresent()) {
			proformaHdr.get().setCfsGenerated("Yes");
			proformaHdr.get().setInvoiceNo(savedHdr.getInvoiceNo());
			proformaInvoiceHdrRepo.save(proformaHdr.get());
		}
		return savedHdr;
	}

	public List<CfsInvoiceHdr> searchCfsInvoice(CfsInvoiceHdr cfsInvoiceHdr) {
		boolean flag = false;

		if (cfsInvoiceHdr == null)
			return Collections.emptyList();

		List<Specification<CfsInvoiceHdr>> specs = new ArrayList<>();

		if (cfsInvoiceHdr.getCustomer() != null && cfsInvoiceHdr.getCustomer() > 0) {
			specs.add(CfsInvoiceHdrSpecification.customer(cfsInvoiceHdr.getCustomer()));
		}
		if (cfsInvoiceHdr.getDealerDirectCustomer() != null && cfsInvoiceHdr.getDealerDirectCustomer() > 0) {
			Long dealerId = cfsInvoiceHdr.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(CfsInvoiceHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (cfsInvoiceHdr.getExportInvoiceStatusId() != null && cfsInvoiceHdr.getExportInvoiceStatusId() >= 0) {
			flag = cfsInvoiceHdr.getExportInvoiceStatusId() == 40;
			specs.add(CfsInvoiceHdrSpecification.orderStatusId(cfsInvoiceHdr.getExportInvoiceStatusId()));
		}
		if (cfsInvoiceHdr.getFromDate() != null) {
			specs.add(CfsInvoiceHdrSpecification.ordFromDate(cfsInvoiceHdr.getFromDate()));
		}
		if (cfsInvoiceHdr.getToDate() != null) {
			specs.add(CfsInvoiceHdrSpecification.ordTillDate(cfsInvoiceHdr.getToDate()));
		}
		if (!flag) {
			specs.add(CfsInvoiceHdrSpecification.orderStatusNotEqual(40l));
		}

		Specification<CfsInvoiceHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return cfsInvoiceHdrRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "cfsInvoiceHdrId"));
	}
}
