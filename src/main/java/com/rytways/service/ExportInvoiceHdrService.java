package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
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
import com.rytways.dto.ContainerDetailDTO;
import com.rytways.dto.ContainerGroupDTO;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.CfsInvoiceHdr;
import com.rytways.model.ContainerDetails;
import com.rytways.model.ContainerMaster;
import com.rytways.model.CustomerMaster;
import com.rytways.model.ExportInvoiceDetail;
import com.rytways.model.ExportInvoiceHdr;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.CfsInvoiceHdrRepo;
import com.rytways.repository.ContainerDetailRepo;
import com.rytways.repository.ContainerMasterRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.DeliveryNoteHdrRepo;
import com.rytways.repository.ExportInvoiceDetailRepo;
import com.rytways.repository.ExportInvoiceHdrRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ProformaInvoiceHdrRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.ExportInvoiceHdrSpecification;

@Service
public class ExportInvoiceHdrService {

	@Autowired
	private ContainerDetailRepo containerDetailRepo;

	@Autowired
	private ContainerMasterRepo containerMasterRepo;

	@Autowired
	private ExportInvoiceHdrRepo exportInvoiceHdrRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private DeliveryNoteHdrRepo deliveryNoteHdrRepo;

	@Autowired
	private ProformaInvoiceHdrRepo proformaInvoiceHdrRepo;

	@Autowired
	private ExportInvoiceDetailRepo exportInvoiceDetailRepo;

	@Autowired
	private CfsInvoiceHdrRepo cfsInvoiceHdrRepo;

	public List<ExportInvoiceHdr> getAllExportInvoice() {
		return exportInvoiceHdrRepo.findAll(Sort.by(Sort.Direction.DESC, "exportInvoiceHdrId"));
	}

	@Transactional
	public ExportInvoiceHdr createExportInvoice(ExportInvoiceHdr exportInvoiceHdr) {
		try {
			List<CfsInvoiceHdr> cfsInvoiceHdr = cfsInvoiceHdrRepo
					.findByProformaInvoiceHdrId(exportInvoiceHdr.getProformaInvoiceHdrId());
			List<ProductCatalog> products = productRepository.findAll();
			if (exportInvoiceHdr.getInvoiceDate() != null) {
				exportInvoiceHdr.setInvoiceDate(exportInvoiceHdr.getInvoiceDate());
			} else
				exportInvoiceHdr.setInvoiceDate(LocalDate.now());
			exportInvoiceHdr.setExportInvoiceStatusId(10l);

			BigDecimal oceanFreight = exportInvoiceHdr.getOceanFreight() != null ? exportInvoiceHdr.getOceanFreight()
					: BigDecimal.ZERO;

			BigDecimal insurance = (exportInvoiceHdr.getInsurance() != null
					&& !exportInvoiceHdr.getInsurance().isEmpty()) ? new BigDecimal(exportInvoiceHdr.getInsurance())
							: BigDecimal.ZERO;

			BigDecimal discount = exportInvoiceHdr.getDiscount() != null ? exportInvoiceHdr.getDiscount()
					: BigDecimal.ZERO;

			BigDecimal commission = exportInvoiceHdr.getCommision() != null ? exportInvoiceHdr.getCommision()
					: BigDecimal.ZERO;

			exportInvoiceHdr.setInsurance(insurance.toString());
			exportInvoiceHdr.setCommision(commission);
			exportInvoiceHdr.setOceanFreight(oceanFreight);
			exportInvoiceHdr.setDiscount(discount);

			exportInvoiceHdr.setShowCommision(
					(exportInvoiceHdr.getShowCommision() == null || !exportInvoiceHdr.getShowCommision().isEmpty())
							? "No"
							: exportInvoiceHdr.getShowCommision());
			exportInvoiceHdr.setShowDiscount(
					(exportInvoiceHdr.getShowDiscount() == null || !exportInvoiceHdr.getShowDiscount().isEmpty()) ? "No"
							: exportInvoiceHdr.getShowDiscount());
			exportInvoiceHdr.setShowFob(
					(exportInvoiceHdr.getShowFob() == null || !exportInvoiceHdr.getShowFob().isEmpty()) ? "No"
							: exportInvoiceHdr.getShowFob());
			exportInvoiceHdr.setShowInsurance(
					(exportInvoiceHdr.getShowInsurance() == null || !exportInvoiceHdr.getShowInsurance().isEmpty())
							? "No"
							: exportInvoiceHdr.getShowInsurance());
			exportInvoiceHdr.setShowOceanFreight((exportInvoiceHdr.getShowOceanFreight() == null
					|| !exportInvoiceHdr.getShowOceanFreight().isEmpty()) ? "No"
							: exportInvoiceHdr.getShowOceanFreight());

			BigDecimal grandTotal = BigDecimal.ZERO;
			for (ExportInvoiceDetail detail : exportInvoiceHdr.getExportInvoiceDetails()) {
				detail.setExportInvoiceHdr(exportInvoiceHdr);

				if (detail.getContainerDetails() != null) {

					for (ContainerDetails containerDet : detail.getContainerDetails()) {

						containerDet.setId(null); // ? IMPORTANT FIX
						containerDet.setExportInvoiceDetail(detail);
					}
				}
				BigDecimal qty = detail.getInvoicedQty() != null ? detail.getInvoicedQty() : BigDecimal.ZERO;

				BigDecimal originalQty = detail.getQuantity() != null ? detail.getQuantity() : BigDecimal.ZERO;

				BigDecimal packingQty = originalQty.subtract(qty);
				detail.setPackingQty(packingQty);

				BigDecimal rate = detail.getBaseGsr() != null ? detail.getBaseGsr() : BigDecimal.ZERO;

				// ? Line total
				BigDecimal lineTotal = qty.multiply(rate);

				// set line total (if field exists)
				detail.setTotalAmt(lineTotal.doubleValue());

				// ? Line total
				grandTotal = grandTotal.add(lineTotal);
			}

			Long firstProductId = exportInvoiceHdr.getExportInvoiceDetails().get(0).getProductId();
			String unit = products.stream().filter(p -> p.getId().equals(firstProductId))
					.map(ProductCatalog::getMachineName).findFirst()
					.orElseThrow(() -> new IllegalStateException("Product not found for id: " + firstProductId));

			if (!cfsInvoiceHdr.isEmpty()) {
				exportInvoiceHdr.setInvoiceNo(cfsInvoiceHdr.get(0).getInvoiceNo());
			} else {
				String invoiceNo = orderSequenceService.getNextExportInvoiceNo(LocalDate.now(), unit);
				exportInvoiceHdr.setInvoiceNo(invoiceNo);
			}

			BigDecimal fob = grandTotal.subtract(insurance).subtract(commission).subtract(discount)
					.subtract(oceanFreight);

			exportInvoiceHdr.setFob(fob);
			exportInvoiceHdr.setTotalAmount(grandTotal);

			exportInvoiceHdr = exportInvoiceHdrRepo.save(exportInvoiceHdr);

			Optional<ProformaInvoiceHdr> proforma = proformaInvoiceHdrRepo
					.findById(exportInvoiceHdr.getProformaInvoiceHdrId());

			if (proforma.isPresent()) {
				proforma.get().setExportInvoiceCreated("Yes");
				proformaInvoiceHdrRepo.save(proforma.get());
			}

			String apporoval = "ExportInvoiceProcess";

			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
			if (approvalProcess.isPresent()) {

				int i = 0;
				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId(exportInvoiceHdr.getExportInvoiceHdrId());
					approvalHistory.setAuthorityId(0);
					approvalHistory.setShowApproval(0);
					approvalHistory.setIsApproved(1);
					approvalHistory.setApprovedBy(exportInvoiceHdr.getCreatedBy());

					approvalsHisRepo.save(approvalHistory);
				}
				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
				Collections.sort(authorities);
				for (ApprovalAuthorities authority : authorities) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId(exportInvoiceHdr.getExportInvoiceHdrId());
					approvalHistory.setAuthorityId(authority.getAuthorityId());
					if (approvalProcess.get().getApprovalType() == "Parallel") {
						approvalHistory.setShowApproval(1);
					} else {
						if (i == 0) {
							approvalHistory.setShowApproval(1);
						} else {
							approvalHistory.setShowApproval(0);
						}
					}

					approvalsHisRepo.save(approvalHistory);
					i++;
				}

			}
			// ========== STEP 3: RETURN FULL INVOICE DETAILS ==========
			return exportInvoiceHdrRepo.findById(exportInvoiceHdr.getExportInvoiceHdrId())
					.orElseThrow(() -> new RuntimeException("Export Invoice Hdr Id not found"));
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	@Transactional
	public ExportInvoiceHdr updateExportInvoice(ExportInvoiceHdr exportInvoiceHdr) {

		ExportInvoiceHdr existingHdr = exportInvoiceHdrRepo.findById(exportInvoiceHdr.getExportInvoiceHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Export Invoice Id Not Found"));

		// Map incoming details by ID for quick lookup
		Map<Long, ExportInvoiceDetail> detailMap = exportInvoiceHdr.getExportInvoiceDetails().stream()
				.collect(Collectors.toMap(ExportInvoiceDetail::getExportInvoiceDetailId, detail -> detail));

		existingHdr.setPlaceOfReceipt(exportInvoiceHdr.getPlaceOfReceipt());
		existingHdr.setPreCarriageBy(exportInvoiceHdr.getPreCarriageBy());
		existingHdr.setFlightNo(exportInvoiceHdr.getFlightNo());
		existingHdr.setLoadingType(exportInvoiceHdr.getLoadingType());
		existingHdr.setConsignee(exportInvoiceHdr.getConsignee());
		existingHdr.setBuyer(exportInvoiceHdr.getBuyer());
		existingHdr.setBuyerBank(exportInvoiceHdr.getBuyerBank());
		existingHdr.setNotify1(exportInvoiceHdr.getNotify1());
		existingHdr.setNotify2(exportInvoiceHdr.getNotify2());
		existingHdr.setNotifyParty1(exportInvoiceHdr.getNotifyParty1());
		existingHdr.setNotifyParty2(exportInvoiceHdr.getNotifyParty2());
		existingHdr.setInvoiceDate(exportInvoiceHdr.getInvoiceDate());

		BigDecimal oceanFreight = exportInvoiceHdr.getOceanFreight() != null ? exportInvoiceHdr.getOceanFreight()
				: BigDecimal.ZERO;

		BigDecimal insurance = exportInvoiceHdr.getInsurance() != null ? new BigDecimal(exportInvoiceHdr.getInsurance())
				: BigDecimal.ZERO;

		BigDecimal discount = exportInvoiceHdr.getDiscount() != null ? exportInvoiceHdr.getDiscount() : BigDecimal.ZERO;

		BigDecimal commission = exportInvoiceHdr.getCommision() != null ? exportInvoiceHdr.getCommision()
				: BigDecimal.ZERO;

		existingHdr.setInsurance(insurance.toString());
		existingHdr.setCommision(commission);
		existingHdr.setOceanFreight(oceanFreight);
		existingHdr.setDiscount(discount);

		existingHdr.setShowCommision(exportInvoiceHdr.getShowCommision());
		existingHdr.setShowDiscount(exportInvoiceHdr.getShowDiscount());
		existingHdr.setShowFob(exportInvoiceHdr.getShowFob());
		existingHdr.setShowInsurance(exportInvoiceHdr.getShowInsurance());
		existingHdr.setShowOceanFreight(exportInvoiceHdr.getShowOceanFreight());

		// Update containerNo for each existing line item
		BigDecimal grandTotal = BigDecimal.ZERO;
		for (ExportInvoiceDetail existingDetail : existingHdr.getExportInvoiceDetails()) {
			ExportInvoiceDetail incomingDetail = detailMap.get(existingDetail.getExportInvoiceDetailId());

			if (incomingDetail != null) {
				/* ===== UPDATE CONTAINER DETAILS ===== */

				// remove old containers
				existingDetail.getContainerDetails().clear();

				if (incomingDetail.getContainerDetails() != null) {

					for (ContainerDetails container : incomingDetail.getContainerDetails()) {

						container.setId(null); // treat as new
						container.setExportInvoiceDetail(existingDetail);

						existingDetail.getContainerDetails().add(container);
					}
				}
				BigDecimal qty = incomingDetail.getInvoicedQty() != null ? incomingDetail.getInvoicedQty()
						: BigDecimal.ZERO;

				BigDecimal originalQty = existingDetail.getQuantity() != null ? existingDetail.getQuantity()
						: BigDecimal.ZERO;

				existingDetail.setInvoicedQty(qty);

				BigDecimal packingQty = originalQty.subtract(qty);
				existingDetail.setPackingQty(packingQty);

				BigDecimal rate = incomingDetail.getBaseGsr() != null ? incomingDetail.getBaseGsr() : BigDecimal.ZERO;

				// ? Line total
				BigDecimal lineTotal = qty.multiply(rate);

				// set line total (if field exists)
				existingDetail.setTotalAmt(lineTotal.doubleValue());
				existingDetail.setNomenclature(incomingDetail.getNomenclature());

				// ? Line total
				grandTotal = grandTotal.add(lineTotal);
				System.out.println("Grand Total===>" + grandTotal + "--->" + qty + "--->" + rate + "--" + lineTotal);
			}
		}

		BigDecimal fob = grandTotal.subtract(insurance).subtract(commission).subtract(discount).subtract(oceanFreight);

		existingHdr.setFob(fob);
		existingHdr.setTotalAmount(grandTotal);

		return exportInvoiceHdrRepo.save(existingHdr);
	}

	public String cancelExportInvoice(ExportInvoiceHdr exportInvoiceHdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		ExportInvoiceHdr existingDeliveryNoteHdr = exportInvoiceHdrRepo
				.findById(exportInvoiceHdr.getExportInvoiceHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Export Invoice Hdr Id Not Found"));
		existingDeliveryNoteHdr.setExportInvoiceStatusId(40l);
		existingDeliveryNoteHdr.setCancelledByForEi(userName);
		existingDeliveryNoteHdr.setCancelledDateForEi(LocalDate.now());
		existingDeliveryNoteHdr.setCancelRemarksForEi(exportInvoiceHdr.getCancelRemarksForEi());
		exportInvoiceHdrRepo.save(existingDeliveryNoteHdr);
		return "Export Invoice Cancelled Successfully";
	}

	public List<ExportInvoiceHdr> searchExportInvoice(ExportInvoiceHdr exportInvoiceHdr) {
		boolean flag = false;

		if (exportInvoiceHdr == null)
			return Collections.emptyList();

		List<Specification<ExportInvoiceHdr>> specs = new ArrayList<>();

		if (exportInvoiceHdr.getCustomer() != null && exportInvoiceHdr.getCustomer() > 0) {
			specs.add(ExportInvoiceHdrSpecification.customer(exportInvoiceHdr.getCustomer()));
		}
		if (exportInvoiceHdr.getDealerDirectCustomer() != null && exportInvoiceHdr.getDealerDirectCustomer() > 0) {
			Long dealerId = exportInvoiceHdr.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(ExportInvoiceHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (exportInvoiceHdr.getExportInvoiceStatusId() != null && exportInvoiceHdr.getExportInvoiceStatusId() >= 0) {
			flag = exportInvoiceHdr.getExportInvoiceStatusId() == 40;
			specs.add(ExportInvoiceHdrSpecification.orderStatusId(exportInvoiceHdr.getExportInvoiceStatusId()));
		}
		if (exportInvoiceHdr.getFromDate() != null) {
			specs.add(ExportInvoiceHdrSpecification.ordFromDate(exportInvoiceHdr.getFromDate()));
		}
		if (exportInvoiceHdr.getToDate() != null) {
			specs.add(ExportInvoiceHdrSpecification.ordTillDate(exportInvoiceHdr.getToDate()));
		}
		if (!flag) {
			specs.add(ExportInvoiceHdrSpecification.orderStatusNotEqual(40l));
		}

		Specification<ExportInvoiceHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return exportInvoiceHdrRepo.findAll(combinedSpec);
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

	public StreamingResponseBody writeExcel(ExportInvoiceHdr invoiceHdr) {

		List<Long> invoiceOrderIds = new ArrayList<Long>();
		if (invoiceHdr.getFromDate() != null
				|| (invoiceHdr.getExportInvoiceStatusId() != null && invoiceHdr.getExportInvoiceStatusId() > 0)) {
			invoiceOrderIds = searchExportInvoice(invoiceHdr).stream().map(item -> item.getExportInvoiceHdrId())
					.collect(Collectors.toList());
		} else {
			invoiceOrderIds = exportInvoiceHdrRepo.findByExportInvoiceStatusIdNot(50l).stream()
					.map(item -> item.getExportInvoiceHdrId()).collect(Collectors.toList());
		}
		Workbook book = new XSSFWorkbook();
		CellStyle headerStyle = createHeaderStyle(book);

		CellStyle wrapStyle = book.createCellStyle();
		wrapStyle.setWrapText(true);

		CreationHelper creationHelper = book.getCreationHelper();
		// Date only
		CellStyle dateCellStyle = book.createCellStyle();
		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));

		// Date + Time (12-hour format)
		CellStyle dateTimeCellStyle = book.createCellStyle();
		dateTimeCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy hh:mm AM/PM"));

		try {
			Sheet sheet = book.createSheet("Export Invoice");
			String[] headers = { "S.No", "Company Name", "Company Address", "Customer Name", "Customer Address",
					"Customer GST", "Consignee", "Consignee Address", "Consignee GST", "Invoice No", "Invoice Date",
					"Delivery Note No.", "Delivery Note Date", "Buyer's Order No", "Buyer's Order Date",
					"Despatched Through", "Other Reference", "Terms Of Payment", "Terms Of Delivery", "Item Name",
					"Description Of goods", "HSN/SAC", "UOM", "Quantity", "Rate Per UOM", "Amount", "FSC is Applicable",
					"Discounts", "Freight", "Insurance", "CGST", "SGST", "IGST", "Rounding Off" };
			int rowNum = 0;
			int sNo = 1;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
				sheet.autoSizeColumn(i);
			}

			if (invoiceOrderIds.size() > 0) {
				List<ExportInvoiceDetail> invoiceDetails = exportInvoiceDetailRepo
						.findByExportInvoiceHdr_ExportInvoiceHdrIdIn(invoiceOrderIds);
				for (ExportInvoiceDetail invoiceDetail : invoiceDetails) {
//					Row row = sheet.createRow(rowNum++);
//					setCellValueForNumber(row, 0, sNo++);
//					setCellValue(row, 1, invoiceDetail.getInvoiceHdr().getCompany().getCompanyName());
//					setCellValue(row, 2, invoiceDetail.getInvoiceHdr().getCompanyLocation());
//					setCellValue(row, 3, invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getVoucherType());
//					setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//					setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getDealers().getCustomerAddress());
//					setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//					setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//					setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerAddress());
//					setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//					setCellValue(row, 10, invoiceDetail.getInvoiceHdr().getInvoiceNo());
//					setCellValueForDate(row, 11, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
//							dateTimeCellStyle);
//					setCellValue(row, 12, invoiceDetail.getInvoiceHdr().getDeliveryNoteNo());
//					setCellValueForDate(row, 13, invoiceDetail.getInvoiceHdr().getDeliveryNoteDate(), dateCellStyle,
//							dateTimeCellStyle);
//					setCellValue(row, 14, invoiceDetail.getOrderId());
//					setCellValueForDate(row, 15, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
//					setCellValue(row, 16, invoiceDetail.getInvoiceHdr().getVehicleNo());
//					setCellValue(row, 17, "");
//					setCellValue(row, 18, invoiceDetail.getInvoiceHdr().getPaymentTerms());
//					setCellValue(row, 19, invoiceDetail.getInvoiceHdr().getTermsOfDelivery());
//
//					StringBuilder desc = new StringBuilder();
//					StringBuilder itemName = new StringBuilder();
//
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//						desc.append(invoiceDetail.getProductQuality());
//						itemName.append(invoiceDetail.getProductQuality());
//					} else {
//						itemName.append(invoiceDetail.getProductQuality()).append(" (")
//								.append(invoiceDetail.getProduct().getProductCode()).append(") ")
//								.append(invoiceDetail.getGsm()).append(" GSM ");
//						if (invoiceDetail.getSizeB() != null
//								&& invoiceDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
//							itemName.append(invoiceDetail.getSizeA()).append("X").append(invoiceDetail.getSizeB())
//									.append(" ").append(invoiceDetail.getReamWeight()).append("X")
//									.append(invoiceDetail.getNoOfReams());
//							desc.append(invoiceDetail.getLotNo() != null ? invoiceDetail.getLotNo() : "").append(" ")
//									.append("NO OF BNDL-").append(invoiceDetail.getNoOfBundles());
//							if (invoiceDetail.getAdditionalNoOfReams() != null
//									&& (invoiceDetail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
//								desc.append("+1X").append(invoiceDetail.getAdditionalNoOfReams());
//							}
//						} else {
//							desc.append("SIZE ").append(invoiceDetail.getSizeA()).append("CM ");
//							desc.append("TOTAL REELs: ").append(invoiceDetail.getNoOfreels()).append(" NOS");
//						}
//					}
//					setCellValue(row, 20, itemName.toString());
//					setCellValue(row, 21, desc.toString());
//
//					setCellValue(row, 22, invoiceDetail.getHsncode());
//					setCellValue(row, 23, (invoiceDetail.getUom() == null || invoiceDetail.getUom().isEmpty()) ? "MT"
//							: invoiceDetail.getUom());
//
//					BigDecimal qty = BigDecimal.ZERO;
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//						qty = invoiceDetail.getQuantity();
//					} else {
//						qty = (invoiceDetail.getModeOfPacking() == null
//								|| invoiceDetail.getModeOfPacking().trim().isEmpty()
//								|| invoiceDetail.getModeOfPacking().equalsIgnoreCase("Reel"))
//										? invoiceDetail.getReelWeight() != null
//												? invoiceDetail.getReelWeight().divide(new BigDecimal("1000"))
//												: BigDecimal.ZERO
//										: invoiceDetail.getLoadedWeight() != null
//												? invoiceDetail.getLoadedWeight().divide(new BigDecimal("1000"))
//												: BigDecimal.ZERO;
//					}
//					setCellValueForNumber(row, 24, qty);
//					setCellValueForNumber(row, 25,
//							(invoiceDetail.getStdPrice() != null && invoiceDetail.getStdPrice() > 0)
//									? invoiceDetail.getStdPrice()
//									: 0.0);
//					setCellValueForNumber(row, 26,
//							qty.multiply(new BigDecimal(invoiceDetail.getStdPrice())).doubleValue());
//					setCellValue(row, 27,
//							invoiceDetail.getInvoiceHdr().getFscCertificateNo().equals("Yes")
//									? fscDetails.replace(",", "")
//									: "");
//
//					setCellValueForNumber(row, 29, invoiceDetail.getInvoiceHdr().getFreightAmount());
//					setCellValueForNumber(row, 30,
//							invoiceDetail.getInvoiceHdr().getInsurance() != null
//									? invoiceDetail.getInvoiceHdr().getInsurance().equalsIgnoreCase("Yes")
//											? invoiceDetail.getInvoiceHdr().getInsuranceAmount().doubleValue()
//											: 0.0
//									: 0.0);
//					double decimalPart = invoiceDetail.getNetAmt() - Math.floor(invoiceDetail.getNetAmt());
//					decimalPart = Math.round(decimalPart * 100.0) / 100.0;
//					setCellValueForNumber(row, 34, decimalPart);

				}
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return outputstream -> {
			try {
				book.write(outputstream);
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				book.close();
			}
		};
	}

	public List<ExportInvoiceHdr> getLastMonthData() {
		LocalDate today = LocalDate.now();
		LocalDate lastMonth = today.minusMonths(1);
		return exportInvoiceHdrRepo.findByInvoiceDateBetweenOrderByExportInvoiceHdrIdDesc(lastMonth, today);
	}

	public List<ContainerMaster> getAllContainerNo() {
		return containerMasterRepo.findAll();
	}

	public ContainerMaster createNewContainerNo(ContainerMaster containerMaster) {
		return containerMasterRepo.save(containerMaster);
	}

	public List<ContainerGroupDTO> loadContainerWiseData(Long exportInvoiceHdrId) {

		Optional<ExportInvoiceHdr> hdr = exportInvoiceHdrRepo.findById(exportInvoiceHdrId);

		Map<Long, ExportInvoiceDetail> exportInvoiceDetailMap = new HashMap<>();

		if (hdr.isPresent()) {
			exportInvoiceDetailMap = hdr.get().getExportInvoiceDetails().stream()
					.collect(Collectors.toMap(ExportInvoiceDetail::getExportInvoiceDetailId, detail -> detail));
		}

		List<ContainerDetails> containerDetails = containerDetailRepo
				.findContainerDetailsWithExportInvoiceDetail(new ArrayList<>(exportInvoiceDetailMap.keySet()));

		// Convert to DTO
		List<ContainerDetailDTO> result = new ArrayList<>();

		for (ContainerDetails det : containerDetails) {

			ExportInvoiceDetail detail = exportInvoiceDetailMap
					.get(det.getExportInvoiceDetail().getExportInvoiceDetailId());

			ContainerDetailDTO dto = new ContainerDetailDTO();

			dto.setId(det.getId());
			dto.setContainerNo(det.getContainerNo());
			dto.setContainerNoAndSealNo(det.getContainerNoAndSealNo());
			dto.setSealNo(det.getSealNo());
			dto.setNoOfPacking(det.getNoOfPacking());
			dto.setReelNo(det.getReelNo());
			dto.setReelWeight(det.getReelWeight());
			dto.setAdditionalReams(det.getAdditionalReams());
			dto.setExportInvoiceDetail(detail);
			dto.setNoOfReams(det.getNoOfReams());
			dto.setOriginalReelWeight(det.getOriginalReelWeight());

			result.add(dto);
		}

		// GROUP BY containerNo + sealNo
		Map<String, List<ContainerDetailDTO>> grouped = result.stream()
				.collect(Collectors.groupingBy(dto -> dto.getContainerNo() + "_" + dto.getSealNo()));

		List<ContainerGroupDTO> finalResult = new ArrayList<>();

		for (Map.Entry<String, List<ContainerDetailDTO>> entry : grouped.entrySet()) {

			List<ContainerDetailDTO> list = entry.getValue();

			ContainerGroupDTO group = new ContainerGroupDTO();
			group.setContainerNo(list.get(0).getContainerNo());
			group.setSealNo(list.get(0).getSealNo());
			group.setDetails(list);

			finalResult.add(group);
		}

		return finalResult;
	}

	public List<ExportInvoiceHdr> getPartialDispatchInvoices() {
		return exportInvoiceHdrRepo.findPartialDispatchInvoices();
	}

	public List<ExportInvoiceDetail> getPartialInvoiceDetails(Long exportInvoiceHdrId) {
		return exportInvoiceDetailRepo
				.findByExportInvoiceHdr_ExportInvoiceHdrIdAndPackingQtyGreaterThan(exportInvoiceHdrId, BigDecimal.ZERO);
	}

	@Transactional
	public void updateInvoiceStatus(ExportInvoiceHdr hdr) {
		ExportInvoiceHdr invHdr = exportInvoiceHdrRepo.findById(hdr.getExportInvoiceHdrId())
				.orElseThrow(() -> new RuntimeException("Invoice not found"));

		// Approval Required
		invHdr.setCfaStockApproval(true);

		invHdr.setCfaStockStatus(hdr.getCfaStockStatus());

		invHdr.setCfaStockReason(hdr.getCfaStockReason());

		exportInvoiceHdrRepo.save(invHdr);

		String apporoval = "CfaStockInvoiceProcess";

		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		if (approvalProcess.isPresent()) {

			int i = 0;
			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId(invHdr.getExportInvoiceHdrId());
				approvalHistory.setAuthorityId(0);
				approvalHistory.setShowApproval(0);
				approvalHistory.setIsApproved(1);
				approvalHistory.setApprovedBy(invHdr.getCreatedBy());

				approvalsHisRepo.save(approvalHistory);
			}
			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
			Collections.sort(authorities);
			for (ApprovalAuthorities authority : authorities) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId(invHdr.getExportInvoiceHdrId());
				approvalHistory.setAuthorityId(authority.getAuthorityId());
				if (approvalProcess.get().getApprovalType() == "Parallel") {
					approvalHistory.setShowApproval(1);
				} else {
					if (i == 0) {
						approvalHistory.setShowApproval(1);
					} else {
						approvalHistory.setShowApproval(0);
					}
				}

				approvalsHisRepo.save(approvalHistory);
				i++;
			}

		}

	}

	public List<ExportInvoiceHdr> cfaStockInvoicesForApproval() {
		return exportInvoiceHdrRepo.findByCfaStockApproval(true);
	}
}
