package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.ClientUsers;
import com.rytways.model.CoDetail;
import com.rytways.model.CoDetailTransaction;
import com.rytways.model.CoHdr;
import com.rytways.model.ItemStatus;
import com.rytways.model.SoDetail;
import com.rytways.model.SoDetailOld;
import com.rytways.model.SoHdr;
import com.rytways.model.SoStatusMaster;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoDetailTransactionRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.ManageUnitCapacityRepo;
import com.rytways.repository.NewSoDetailRepo;
import com.rytways.repository.OrderItemStatusRepo;
import com.rytways.repository.OrderStatusMasterRepo;
import com.rytways.repository.SoDetailRepo;
import com.rytways.repository.SoHdrNewRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.CoDetailSpecification;
import com.rytways.specifications.CoDetailTransactionSpecification;
import com.rytways.specifications.NewSoDetailSpecifictation;
import com.rytways.specifications.SoDetailSpecs;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

@Service
public class CoDetailService {

	@Value("${URL}")
	private String URL;

	@Autowired
	private SoDetailRepo orderItemRepository;
	@Autowired
	private SoHdrNewRepo soHdrNewRepo;

	@Autowired
	private OrderStatusMasterRepo orderStatusMasterRepo;

	@Autowired
	private OrderItemStatusRepo orderItemStatusRepo;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private NewSoDetailRepo newSoDetailRepo;

	@Autowired
	private ManageUnitCapacityRepo manageUnitCapacityRepo;

	@Autowired
	private CoDetailTransactionRepo coDetailTransactionRepo;

	private final RestTemplate restTemplate = new RestTemplate();

	@Transactional
	public CoDetail updateOrderItemStatus(Long rowId, String status) {
		CoDetail existingDet = coDetailRepo.findById(rowId)
				.orElseThrow(() -> new IllegalArgumentException("Co Detail Not Found"));

		existingDet.setStatus(status);

		return coDetailRepo.save(existingDet);
	}

	public List<SoDetailOld> getAllOrderItems() {
		return orderItemRepository.findAll();
	}

	public Optional<SoDetailOld> getOrderItemById(Long orderItemId) {
		return orderItemRepository.findById(orderItemId);
	}

	public SoDetailOld saveOrderItem(SoDetailOld orderItem) {

		return orderItemRepository.save(orderItem);
	}

	@Transactional
	public CoDetail updateOrderItem(CoDetail coDetail) {

		CoDetail existingDet = coDetailRepo.findById(coDetail.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Co Detail Not Found"));

		existingDet.setNoOfSheets(coDetail.getNoOfSheets());
		existingDet.setReamWeight(coDetail.getReamWeight());

		Optional<SoDetail> soDetail = newSoDetailRepo.findByCoDetId(coDetail.getRowId());
		if (soDetail.isPresent()) {
			soDetail.get().setNoOfSheets(coDetail.getNoOfSheets());
			soDetail.get().setReamWeight(coDetail.getReamWeight());
			newSoDetailRepo.save(soDetail.get());
		}

		return coDetailRepo.save(existingDet);
	}

	public List<SoDetailOld> searchOrderItemDetails(SoDetailOld ord) {
		Sort sort = Sort.by(Sort.Direction.ASC, "id");
		List<Specification<SoDetailOld>> specs = new ArrayList<>();
		if (ord.getFromDate() != null) {
			specs.add(SoDetailSpecs.fromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(SoDetailSpecs.toDate(ord.getToDate()));
		}
		Specification<SoDetailOld> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
		return orderItemRepository.findAll(combinedSpec, sort);
	}

	public List<SoDetailOld> getAllOrderItemsByOrderMasterId(Long orderMasterId) {
		return orderItemRepository.findAll();
	}

	public List<SoDetailOld> getAllOrderItemsByPoNo(String poNo) {
		return orderItemRepository.findByPoNo(poNo);
	}

	public List<SoStatusMaster> getAllOrderStatus() {
		return orderStatusMasterRepo.findAll();
	}

	public List<ItemStatus> getAllOrderItemStatusByIndentNoAndItemCode(SoDetailOld orderItem) {
		String indentNo = orderItem.getIndentNo();
		String itemCode = orderItem.getItemCode();
		return orderItemStatusRepo.findByIndentNoAndItemCode(indentNo, itemCode);
	}

	public List<CoDetail> getAllOrderItemsForCustomer() {
		return coDetailRepo.findAll();
	}

	public void getAllSoDetail() {
		List<SoDetailOld> soDetails = orderItemRepository.findAll();

		if (!soDetails.isEmpty()) {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<List<SoDetailOld>> requestEntity = new HttpEntity<>(soDetails, headers);

			ResponseEntity<String> response = restTemplate.postForEntity(URL.trim() + "api/insertSoDetails",
					requestEntity, String.class);

			if (response.getStatusCode().is2xxSuccessful()) {
				System.out.println("soDetails synced successfully to SQL Server.");
			} else {
				System.out.println("Failed to sync soDetails. Status: " + response.getStatusCode());
			}
		} else {
			System.out.println("No soDetails to sync.");
		}
	}

	public List<CoDetail> getAllOrderItemsById() {
		String username = SecurityUtils.getCurrentUser().getUsername();

		ClientUsers clientUser = clientUserRepository.findByUserName(username)
				.orElseThrow(() -> new IllegalArgumentException("Customer Not Found"));

		Long dealerId = clientUser.getCustomerId();

		List<Long> custIds = customerRepository.findAll().stream()
				.filter(p -> p.getDealerId() != null && p.getDealerId().equals(dealerId)).map(p -> p.getId())
				.collect(Collectors.toList());

		custIds.add(dealerId);

		Set<Long> coHdrIds = coHdrRepo.findByDealerDirectCustomerIn(custIds).stream().map(CoHdr::getRowId)
				.collect(Collectors.toSet());

		return coDetailRepo.findByCoHdr_RowIdIn(coHdrIds);
	}

	public List<CoDetail> searchOrderDetailsForCustomer(CoDetail coDetail) {
		List<Specification<CoDetail>> specs = new ArrayList<>();

		if (coDetail.getFromDate() != null || coDetail.getToDate() != null) {
			specs.add(CoDetailSpecification.orderDateBetween(coDetail.getFromDate(), coDetail.getToDate()));
		}
		if (coDetail.getProductQuality() != null && !coDetail.getProductQuality().trim().isEmpty()) {
			specs.add(CoDetailSpecification.productQuality(coDetail.getProductQuality()));
		}
		if (coDetail.getGsm() != null && (coDetail.getGsm().compareTo(BigDecimal.ZERO) > 0)) {
			specs.add(CoDetailSpecification.gsm(coDetail.getGsm()));
		}
		if (coDetail.getSizeA() != null && (coDetail.getSizeA().compareTo(BigDecimal.ZERO) > 0)) {
			specs.add(CoDetailSpecification.sizeA(coDetail.getSizeA()));
		}
		if (coDetail.getSizeB() != null && (coDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0)) {
			specs.add(CoDetailSpecification.sizeB(coDetail.getSizeB()));
		}
		if (coDetail.getUnit() != null && !coDetail.getUnit().trim().isEmpty()) {
			specs.add(CoDetailSpecification.unit(coDetail.getUnit()));
		}
		if (coDetail.getOrderType() != null && !coDetail.getOrderType().trim().isEmpty()) {
			specs.add(CoDetailSpecification.orderTypeLike(coDetail.getOrderType()));
		}

		Specification<CoDetail> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return coDetailRepo.findAll(combinedSpec);
	}

	public List<SoDetail> getAllNewSoDetails() {
		return newSoDetailRepo.findAll();
	}

	public List<SoDetail> searchNewSoDetails(SoDetail soDetail) {
		List<Specification<SoDetail>> specs = new ArrayList<>();

		if (soDetail.getFromDate() != null) {
			specs.add(NewSoDetailSpecifictation.orderDateBetween(soDetail.getFromDate(), soDetail.getToDate()));
		}
		if (soDetail.getUnit() != null && !soDetail.getUnit().trim().isEmpty()) {
			specs.add(NewSoDetailSpecifictation.unit(soDetail.getUnit()));
		}
		if (soDetail.getProductQuality() != null && !soDetail.getProductQuality().trim().isEmpty()) {
			specs.add(NewSoDetailSpecifictation.quality(soDetail.getProductQuality()));
		}
		if (soDetail.getGsm() != null && soDetail.getGsm().compareTo(new BigDecimal(0)) > 0) {
			specs.add(NewSoDetailSpecifictation.gsm(soDetail.getGsm()));
		}

		Specification<SoDetail> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return newSoDetailRepo.findAll(combinedSpec);
	}

	public List<CoDetail> getAllOrderItemsByOrderTypeForCustomer(String orderType) {
//		return coDetailRepo.findByCoHdr_OrderType(orderType);
		LocalDate today = LocalDate.now();
		LocalDate lastMonth = today.minusMonths(1);

		return coDetailRepo.findByCoHdr_OrderTypeAndCoHdr_PurchaseDateBetween(orderType, lastMonth, today);
	}

	public List<CoDetailTransaction> getCancelledLineItems() {
		return coDetailTransactionRepo.findByIsCancelled(true);
	}

	public List<CoDetailTransaction> searchCancelledLineItems(CoDetailTransaction coDetailTransaction) {
		List<Specification<CoDetailTransaction>> specs = new ArrayList<>();

		if (coDetailTransaction.getFromDate() != null) {
			specs.add(CoDetailTransactionSpecification.fromDate(coDetailTransaction.getFromDate()));
		}
		if (coDetailTransaction.getToDate() != null) {
			specs.add(CoDetailTransactionSpecification.toDate(coDetailTransaction.getToDate()));
		}
		if (coDetailTransaction.isCancelled()) {
			specs.add(CoDetailTransactionSpecification.cancelled(coDetailTransaction.isCancelled()));
		}
		if (coDetailTransaction.getProductQuality() != null
				&& !coDetailTransaction.getProductQuality().trim().isEmpty()) {
			specs.add(CoDetailTransactionSpecification.productQuality(coDetailTransaction.getProductQuality()));
		}
		if (coDetailTransaction.getGsm() != null && (coDetailTransaction.getGsm().compareTo(BigDecimal.ZERO) > 0)) {
			specs.add(CoDetailTransactionSpecification.gsm(coDetailTransaction.getGsm()));
		}
		if (coDetailTransaction.getSizeA() != null && (coDetailTransaction.getSizeA().compareTo(BigDecimal.ZERO) > 0)) {
			specs.add(CoDetailTransactionSpecification.sizeA(coDetailTransaction.getSizeA()));
		}
		if (coDetailTransaction.getSizeB() != null && (coDetailTransaction.getSizeB().compareTo(BigDecimal.ZERO) > 0)) {
			specs.add(CoDetailTransactionSpecification.sizeB(coDetailTransaction.getSizeB()));
		}
		if (coDetailTransaction.getUnit() != null && !coDetailTransaction.getUnit().trim().isEmpty()) {
			specs.add(CoDetailTransactionSpecification.unit(coDetailTransaction.getUnit()));
		}

		Specification<CoDetailTransaction> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return coDetailTransactionRepo.findAll(combinedSpec);
	}

	public String validateUnitWiseQty(CoDetail coDetail) {
		BigDecimal qty = coDetailRepo.findOverallQtyByUnitAndCCDate(coDetail.getUnit(), coDetail.getCcDate());
		BigDecimal allowedQty = manageUnitCapacityRepo.findQtyByUnit(coDetail.getUnit());
		BigDecimal overallQty = qty.add(coDetail.getQuantity());
		if (allowedQty.compareTo(overallQty) >= 0) {
			return "";
		}
		return coDetail.getUnit() + " Max Qty Of " + allowedQty + " MT for the " + coDetail.getCcDate()
				+ " has been reached. Please use the different ccDate";

		// PM 2 max qty of 300 MT for the ccDate has been reached. please use the
		// different ccDate
	}

	public List<CoDetail> searchBackLogOrder(CoDetail coDetail) {
		if (coDetail == null)
			return Collections.emptyList();
		System.out.println("coDetail===================+" + coDetail + "+===");
		System.out.println("bal===================+" + coDetail.getIsBalNeed() + "+==");
		List<Specification<CoDetail>> specs = new ArrayList<>();

		specs.add(CoDetailSpecification.orderType("Domestic"));// Domestic
//		specs.add(CoDetailSpecification.itemStatus(coDetail.getStatus()));
		specs.add(CoDetailSpecification.orderStatusIn());
//		specs.add(CoDetailSpecification.excludeCancelledAndClosed());
		specs.add(CoDetailSpecification.companyId(1L));
		if ("Yes".equalsIgnoreCase(coDetail.getIsBalNeed())) {
			specs.add(CoDetailSpecification.balanceQtyGreaterThanZeroPointOne());
			System.out.println("coDetail===================+" + coDetail + "+===");
			System.out.println("bal===================+" + coDetail.getIsBalNeed() + "+==");
//			throw new RuntimeException("Yes comes inseide the yes");
		} else {
			System.out.println("coDetail===================+" + coDetail + "+===");
			System.out.println("bal===================+" + coDetail.getIsBalNeed() + "+==");
			specs.add(CoDetailSpecification.balanceQtyGreaterThanZero());
//			throw new RuntimeException("No comes inseide the No");
		}

		if (coDetail.getStatus() != null && !coDetail.getStatus().trim().isEmpty()) {
			specs.add(CoDetailSpecification.itemStatus(coDetail.getStatus()));
		}
		if (coDetail != null && coDetail.getOrderNo() != null && !coDetail.getOrderNo().trim().isEmpty()) {
			specs.add(CoDetailSpecification.orderId(coDetail.getOrderNo()));
		}

//		if (coDetail.getFromDate() != null || coDetail.getToDate() != null) {
////			specs.add(CoDetailSpecification.PODateBetween(coDetail.getFromDate(), coDetail.getToDate()));//ccDateBetween
//			specs.add(CoDetailSpecification.ccDateBetween(coDetail.getFromDate(), coDetail.getToDate()));
//		}
		if (coDetail.getPoFromDate() != null || coDetail.getPoToDate() != null) {
			specs.add(CoDetailSpecification.PODateBetween(coDetail.getPoFromDate(), coDetail.getPoToDate()));
		}
		if (coDetail.getCcFromDate() != null || coDetail.getCcToDate() != null) {
			specs.add(CoDetailSpecification.ccDateBetween(coDetail.getCcFromDate(), coDetail.getCcToDate()));
		}
		if (coDetail.getUnit() != null && !coDetail.getUnit().trim().isEmpty()) {
			specs.add(CoDetailSpecification.unit(coDetail.getUnit()));
		}
		if (coDetail.getProductQuality() != null && !coDetail.getProductQuality().trim().isEmpty()) {
			specs.add(CoDetailSpecification.productQuality(coDetail.getProductQuality()));
		}
		if (coDetail.getGsm() != null && coDetail.getGsm().compareTo(BigDecimal.ZERO) > 0) {
			specs.add(CoDetailSpecification.gsm(coDetail.getGsm()));
		}

//		Specification<CoDetail> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

//		return coDetailRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "coHdr.purchaseDate"));

		Specification<CoDetail> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		List<CoDetail> coDetails = coDetailRepo.findAll(combinedSpec,
				Sort.by(Sort.Direction.DESC, "coHdr.purchaseDate"));

		for (CoDetail detail : coDetails) {
			if (detail.getCoHdr() != null && detail.getCoHdr().getRowId() != null) {
				List<SoHdr> soHdrs = soHdrNewRepo.findByCoHdrId(detail.getCoHdr().getRowId());
				if (soHdrs != null && !soHdrs.isEmpty()) {
					detail.setSoNo(soHdrs.get(0).getSoNo());
				} else {
					detail.setSoNo("-");
				}
			}
		}
		return coDetails;
	}

	public StreamingResponseBody trackBackLogOrder(CoDetail coDetailDto) {

		List<CoDetail> coDetails = searchBackLogOrder(coDetailDto);
		Workbook book = new SXSSFWorkbook();
		CellStyle headerStyle = createHeaderStyle(book);

		// ? Decimal style (IMPORTANT)
		CellStyle decimalStyle = book.createCellStyle();
		decimalStyle.setDataFormat(book.createDataFormat().getFormat("0.00"));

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
//			Unit Order Id PO No
//			PO Date 	Dealer Name 	Customer Name 	Product
//			GSM 	UOM 	Size A 	Size B 	Pck Type 	Qty 	Invoiced Qty 
			Sheet sheet = book.createSheet("CoDetail");
			((SXSSFSheet) sheet).trackAllColumnsForAutoSizing();
			String[] headers = { "Unit", "Order Id", "SO No", "PO No", "PO Date", "Dealer Name", "Customer Name",
					"Product", "GSM", "UOM", "Size A", "Size B", "Packing Type", "Order Qty", "Invoiced Qty",
					"Balance Qty" };
			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
//				sheet.autoSizeColumn(i);
			}

			if (coDetails != null && coDetails.size() > 0) {

				for (CoDetail coDetail : coDetails) {
//					SoHdr soHdr = soHdrNewRepo.findByCoHdrId(coDetail.getCoHdr().getRowId())
//							.orElseThrow(() -> new IllegalArgumentException(
//									"SoHdr not found for CoHdrId: " + coDetail.getCoHdr().getRowId()));

					List<SoHdr> soHdrList = soHdrNewRepo.findByCoHdrId(coDetail.getCoHdr().getRowId());
//					if (!soHdrOpt.isPresent()) {
//						continue;
//					}
//					SoHdr soHdr = soHdrOpt.get();
					String soNo = (soHdrList != null && !soHdrList.isEmpty()) ? soHdrList.get(0).getSoNo() : "-";
					Row row = sheet.createRow(rowNum++);
					Long productCategoryId = coDetail.getCoHdr().getProductCategoryId();
					setCellValue(row, 0, coDetail.getUnit());
//					setCellValue(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceNo());
//					setCellValueForDate(row, 2, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
//							dateTimeCellStyle);
					setCellValue(row, 1, coDetail.getCoHdr().getOrderId());
					setCellValue(row, 2, soNo);

					setCellValue(row, 3, coDetail.getCoHdr().getPoNumber());

					setCellValueForDate(row, 4, coDetail.getCoHdr().getPurchaseDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 5, coDetail.getCoHdr().getDealers().getCustomerName());
					setCellValue(row, 6, coDetail.getCoHdr().getCustomers().getCustomerName());
					setCellValue(row, 7, coDetail.getProductQuality());

					BigDecimal gsm = coDetail.getGsm().stripTrailingZeros();
					gsm = new BigDecimal(gsm.toPlainString());
					setCellValue(row, 8, gsm);

					String uom = (coDetail.getUom() != null && !coDetail.getUom().trim().isEmpty())
							? coDetail.getUom().toUpperCase()
							: "CM";
					setCellValue(row, 9, uom);
					BigDecimal sizeA = getDisplaySize(coDetail.getSizeA1(), coDetail.getSizeA(), uom,
							productCategoryId);
					BigDecimal sizeB = getDisplaySize(coDetail.getSizeB1(), coDetail.getSizeB(), uom,
							productCategoryId);

					setCellValueForNumber(row, 10, sizeA, decimalStyle, productCategoryId);
					setCellValueForNumber(row, 11, sizeB, decimalStyle, productCategoryId);
					setCellValue(row, 12, coDetail.getModeOfPacking());

					BigDecimal Qty = coDetail.getQuantity() == null ? BigDecimal.ZERO : coDetail.getQuantity();
					setCellValueForNumber(row, 13, Qty, decimalStyle, productCategoryId);

//					BigDecimal invoicedQty = coDetail.getInvoicedQty() == null ? BigDecimal.ZERO
//							: coDetail.getInvoicedQty();
//					setCellValueForNumber(row, 15, invoicedQty, decimalStyle, productCategoryId);
					BigDecimal invoiceQty = coDetail.getInvoicedQty() == null ? BigDecimal.ZERO
							: coDetail.getInvoicedQty();

//					if ("Reel".equalsIgnoreCase(coDetail.getModeOfPacking())) {
//
//						invoiceQty = coDetail.getReelWeight() != null
//								? coDetail.getReelWeight().divide(BigDecimal.valueOf(1000))
//								: BigDecimal.ZERO;
//
//					} else if ("Sheet".equalsIgnoreCase(coDetail.getModeOfPacking())) {
//
//						invoiceQty = coDetail.getLoadedWeight() != null
//								? coDetail.getLoadedWeight().divide(BigDecimal.valueOf(1000))
//								: BigDecimal.ZERO;
//					}

					setCellValueForNumber(row, 14, invoiceQty, decimalStyle, productCategoryId);

					BigDecimal balanceQty = coDetail.getBalanceQty() == null ? BigDecimal.ZERO
							: coDetail.getBalanceQty();
					setCellValueForNumber(row, 15, balanceQty, decimalStyle, productCategoryId);

//					String status = Qty.compareTo(invoicedQty) <= 0 ? "Closed" : "Open";
//					setCellValue(row, 14, status);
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

	public StreamingResponseBody reportForOrderById(Long orderId) throws JRException {
		CoDetail coDetail = coDetailRepo.findById(orderId)
				.orElseThrow(() -> new IllegalArgumentException("CoDetail is Not Found"));

		Map<String, Object> parameters = new HashMap<>();
//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//        parameters.put("orderType",coDetail.getOrderType() );
//        parameters.put("poNo", coDetail.getCoHdr().getPoNumber());
//        parameters.put("orderId", coDetail.getOrderNo());
//        parameters.put("productCategory", coDetail.getProductQuality());
//        parameters.put("dealerName", coDetail.getCoHdr().getCustomers().getCustomerName());
//        parameters.put("dealerGstNo", coDetail.getGst());
//        parameters.put("insurance", coDetail.getCoHdr().getInsurance());
//        parameters.put("billTo",coDetail.getCoHdr().getBillTo());
//        parameters.put("dealerAddress", coDetail.getCoHdr().getAddress2());
//        parameters.put("transportBy", coDetail.getCoHdr().getTransportBy());
//        parameters.put("deliveryTerms", coDetail.getCoHdr().getDeliveryTerms());
//        parameters.put("paymentsTerms", coDetail.getCoHdr().getPaymentTerms());
//        parameters.put("deliveryAddress", coDetail.getCoHdr().getDeliveryAddress());
		parameters.put("orderType", coDetail.getOrderType() != null ? coDetail.getOrderType()
				: (coDetail.getCoHdr() != null ? coDetail.getCoHdr().getOrderType() : ""));
		parameters.put("poNo", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getPoNumber() : "");
		parameters.put("orderId", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getOrderId() : "");
		parameters.put("productCategory", coDetail.getProductQuality() != null ? coDetail.getProductQuality() : "");
		if (coDetail.getCoHdr() != null && coDetail.getCoHdr().getDealers() != null) {
			parameters.put("dealerName", coDetail.getCoHdr().getDealers().getCustomerName());
			parameters.put("dealerGstNo", coDetail.getCoHdr().getDealers().getCustomerGst());
		} else {
			parameters.put("dealerName", "");
			parameters.put("dealerGstNo", "");
		}

		parameters.put("insurance", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getInsurance() : "");
		parameters.put("billTo", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getBillTo() : "");
		parameters.put("dealerAddress", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getAddress2() : "");
		parameters.put("transportBy", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getTransportBy() : "");
		parameters.put("deliveryTerms", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getDeliveryTerms() : "");
		parameters.put("paymentsTerms", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getPaymentTerms() : "");
		parameters.put("deliveryAddress", coDetail.getCoHdr() != null ? coDetail.getCoHdr().getDeliveryAddress() : "");

		JasperReport report = JasperCompileManager
				.compileReport(getClass().getResourceAsStream("/reports/soHandlingPdf.jrxml"));
		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());

		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
		byte[] pdfData = byteArrayOutputStream.toByteArray();

		return outputStream -> outputStream.write(pdfData);
	}

	private void setCellValueForNumber(Row row, int colIndex, Object value, CellStyle decimalStyle,
			Long productCategoryId) {

		Cell cell = row.createCell(colIndex);

		double number = 0.0;

		try {
			if (value == null) {
				number = 0.0;
			} else if (value instanceof BigDecimal) {
				number = ((BigDecimal) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
			} else if (value instanceof Double) {
				number = BigDecimal.valueOf((Double) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
			} else if (value instanceof Integer) {
				number = BigDecimal.valueOf((Integer) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
			} else {
				number = new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
			}
		} catch (Exception e) {
			number = 0.0;
		}

		cell.setCellValue(number);
		if (productCategoryId == 2)
			cell.setCellStyle(decimalStyle); // ?? forces 2 decimal display
	}

//	public static double cmToInch(double cm) {
//		return Math.round((cm / 2.54) * 10.0) / 10.0;
//	}

	private void setCellValue(Row row, int colIndex, Object value) {
		Cell cell = row.createCell(colIndex);
		if (value == null) {
			cell.setCellValue("");
		} else {
			cell.setCellValue(value.toString());
		}
	}

	public static BigDecimal getDisplaySize(BigDecimal size1, BigDecimal size, String uom, Long productCategoryId) {
		int scale = productCategoryId == 2 ? 2 : 1;
		if (uom != null && !uom.trim().isEmpty() && "INCHES".equalsIgnoreCase(uom)) {
			return size1.divide(BigDecimal.valueOf(2.54), scale, RoundingMode.HALF_UP);
		}

		return size.setScale(scale);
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

}
