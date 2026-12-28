package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.CoDetailDTO;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.helper.DiscountColumn;
import com.rytways.helper.NumberToWords;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.BankDetailMaster;
import com.rytways.model.CfsInvoiceDetail;
import com.rytways.model.CfsInvoiceHdr;
import com.rytways.model.ClientUsers;
import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;
import com.rytways.model.ContainerDetails;
import com.rytways.model.CustomerMaster;
import com.rytways.model.DeliveryNoteDetail;
import com.rytways.model.DeliveryNoteHdr;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.DispatchOrderLoadPosition;
import com.rytways.model.ExcessPercentRuleForInvoice;
import com.rytways.model.ExportInvoiceDetail;
import com.rytways.model.ExportInvoiceHdr;
import com.rytways.model.InvoiceCompanyMaster;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceDiscount;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.InvoicePayment;
import com.rytways.model.ManageUnitLedger;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.ProformaInvoiceDetail;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountGsm;
import com.rytways.model.RequestDiscountHeader;
import com.rytways.model.RequestDiscountProduct;
import com.rytways.model.RfqDetail;
import com.rytways.model.RfqHdr;
import com.rytways.model.UnitMaster;
import com.rytways.model.Users;
import com.rytways.model.VehicleBookingDetails;
import com.rytways.model.VoucherTypeMaster;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.CfsInvoiceDetailRepo;
import com.rytways.repository.CfsInvoiceHdrRepo;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.ContainerDetailRepo;
import com.rytways.repository.CustomerInvoiceCreditNoteRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.DispatchDeliveryAddressRepo;
import com.rytways.repository.DispatchOrderDetailsRepo;
import com.rytways.repository.DispatchOrderHdrRepo;
import com.rytways.repository.ExcessPercentRuleForInvoiceRepo;
import com.rytways.repository.FscCertificateDetailsRepo;
import com.rytways.repository.InvoiceCompanyRepo;
import com.rytways.repository.InvoiceDetailsRepo;
import com.rytways.repository.InvoiceDiscountRepo;
import com.rytways.repository.InvoiceHdrRepo;
import com.rytways.repository.InvoicePaymentRepo;
import com.rytways.repository.InvoiceStatusRepo;
import com.rytways.repository.ManageUnitLedgerRepo;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ProductUnitGroupMasterRepo;
import com.rytways.repository.ProformaInvoiceDetailRepo;
import com.rytways.repository.RequestDiscountDetailRepo;
import com.rytways.repository.RequestDiscountGsmRepo;
import com.rytways.repository.RequestDiscountHdrRepo;
import com.rytways.repository.RequestDiscountProductRepo;
import com.rytways.repository.SequenceNoForInvoiceRepo;
import com.rytways.repository.UnitRepository;
import com.rytways.repository.UserRepository;
import com.rytways.repository.VehicleBookingDetailsRepo;
import com.rytways.repository.VehicleBookingHdrRepo;
import com.rytways.repository.VoucherTypeMasterRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.InvoiceDetailSpecification;
import com.rytways.specifications.InvoiceHdrSpecification;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class InvoiceDetailService {

	@Autowired
	private InvoiceHdrRepo invoiceHdrRepo;

	@Autowired
	private DispatchOrderDetailsRepo dispatchOrderDetailsRepo;
	@Autowired
	private VehicleBookingDetailsRepo vehicleBookingDetailsRepo;

	@Autowired
	private VehicleBookingHdrRepo vehicleBookingHdrRepo;
	@Autowired
	private SequenceNoForInvoiceRepo sequenceNoForInvoiceRepo;
	@Autowired
	private DispatchOrderHdrRepo dispatchOrderHdrRepo;
	@Autowired
	private DispatchDeliveryAddressRepo dispatchDeliveryAddressRepo;

	@Autowired
	private InvoiceDetailsRepo invoiceDetailsRepo;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private InvoiceDiscountRepo invoiceDiscountRepo;

	@Autowired
	private RequestDiscountDetailRepo requestDiscountDetailRepo;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private InvoiceStatusRepo invoiceStatusRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private InvoiceCompanyRepo invoiceCompanyRepo;

	@Autowired
	private RequestDiscountProductRepo requestDiscountProductRepo;

	@Autowired
	private RequestDiscountGsmRepo requestDiscountGsmRepo;

	@Autowired
	private RequestDiscountHdrService requestDiscountHdrService;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private FscCertificateDetailsRepo fscCertificateDetailsRepo;

	@Autowired
	private ExcessPercentRuleForInvoiceRepo excessPercentRuleForInvoiceRepo;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private UnitRepository unitRepository;

	@Autowired
	private ProformaInvoiceDetailRepo proformaInvoiceDetailRepo;

	@Autowired
	private VoucherTypeMasterRepo voucherTypeMasterRepo;

	@Autowired
	private ProductUnitGroupMasterRepo productUnitGroupMasterRepo;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CfsInvoiceDetailRepo cfsInvoiceDetailRepo;

	@Autowired
	private ManageUnitLedgerRepo manageUnitLedgerRepo;

	@Autowired
	private RequestDiscountHdrRepo requestDiscountHdrRepo;

	@Autowired
	private InvoicePaymentRepo invoicePaymentRepo;

	@Autowired
	private CustomerInvoiceCreditNoteRepo customerInvoiceCreditNoteRepo;

	@Autowired
	private CfsInvoiceHdrRepo cfsInvoiceHdrRepo;

	@Autowired
	private ContainerDetailRepo containerDetailRepo;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Transactional
	public InvoiceHdr createInvoice(InvoiceHdr invoiceHdr) {

		try {

			Objects.requireNonNull(invoiceHdr, "Invoice header cannot be null");
			Objects.requireNonNull(invoiceHdr.getInvoiceDetails(), "Invoice details cannot be null");

			boolean isApprovalRequired = false;

//			Optional<ManageUnitLedger> voucherType = manageUnitLedgerRepo.findById(invoiceHdr.getVoucherTypeId());
			Optional<ManageUnitLedger> voucherType = invoiceHdr.getVoucherTypeId() != null
					? manageUnitLedgerRepo.findById(invoiceHdr.getVoucherTypeId())
					: Optional.empty();
			List<InvoiceDiscount> discountItems = invoiceHdr.getInvoiceDiscount() != null
					? invoiceHdr.getInvoiceDiscount()
					: Collections.emptyList();

			if (invoiceHdr.getIsNoteBook() == null || invoiceHdr.getIsNoteBook().trim().isEmpty()) {
				invoiceHdr.setIsNoteBook("No");
			}

			// ================= CASH DISCOUNT (HEADER LEVEL) =================

			BigDecimal cashDiscountPerc = BigDecimal.ZERO;
			BigDecimal totalCashDiscountAmount = BigDecimal.ZERO;

			// find CD from discount list
			for (InvoiceDiscount disc : discountItems) {
				if ("Yes".equalsIgnoreCase(disc.getIsApplicable()) && (disc.getRequestDiscountDetailId() != null)
						&& ("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {

					if (disc.getDiscountPercentage() != null) {
						cashDiscountPerc = BigDecimal.valueOf(disc.getDiscountPercentage())
								.divide(BigDecimal.valueOf(100));
					}
					break; // only one CD
				}
			}

			List<ProductCatalog> products = productRepository.findAll();

//			invoiceHdr.setInvoiceDate(LocalDate.now());
			if (invoiceHdr.getStatusId() != 10) {

				String invoiceNo = orderSequenceService.getNextInvoiceNo(LocalDate.now(), invoiceHdr.getCompanyId(),
						invoiceHdr.getProductCategoryId(), invoiceHdr.getUnit(), invoiceHdr.getIsNoteBook());
				invoiceHdr.setInvoiceNo(invoiceNo);
			}

			if ("Others".equalsIgnoreCase(invoiceHdr.getDeliveryAddress1())) {
				isApprovalRequired = true;
			}
			if (Boolean.TRUE.equals(invoiceHdr.getIsExportInvoice())) {
				isApprovalRequired = true;
			}
			Optional<UnitMaster> unitMasOpt = unitRepository.findByUnitName(invoiceHdr.getUnit());
			if (unitMasOpt.isPresent())
				invoiceHdr.setSalesLedger(unitMasOpt.get().getSalesLedger());

			/* ---------- SET PRODUCT & BASIC VALIDATION ---------- */
			for (InvoiceDetail detail : invoiceHdr.getInvoiceDetails()) {

				if (invoiceHdr.getInvoiceType().equals("Manual Invoice")) {
					if (invoiceHdr.getProductType().equalsIgnoreCase("Scrape")) {
						detail.setProductId(0l);
						detail.setGsm(BigDecimal.ZERO);
						detail.setUnit(invoiceHdr.getUnit());
					} else {
						ProductCatalog product = products.stream()
								.filter(p -> p.getQuality().equalsIgnoreCase(detail.getProductQuality())).findFirst()
								.orElseThrow(() -> new RuntimeException(
										"Product not found for quality: " + detail.getProductQuality()));

						detail.setProductId(product.getId());
						detail.setUnit(product.getMachineName());
						detail.setHsncode(product.getHsnCode());
					}
					detail.setInvoiceHdr(invoiceHdr);
					isApprovalRequired = true;
				} else {
					detail.setInvoiceHdr(invoiceHdr);
					if (detail.getProduct() != null) {
						detail.setHsncode(detail.getProduct().getHsnCode());
					}

					if (detail.getNewPrice() != null && detail.getStdPrice() != null
							&& !detail.getStdPrice().equals(detail.getNewPrice())) {
						isApprovalRequired = true;
					}
				}
			}

			invoiceHdr.setInsuranceAmount(
					(invoiceHdr.getInsurance() != null && invoiceHdr.getInsurance().equalsIgnoreCase("Yes"))
							? invoiceHdr.getInsuranceAmount()
							: BigDecimal.ZERO);
			invoiceHdr.setApprovalRequired(isApprovalRequired);

			/* ---------- SAVE HEADER ---------- */
			InvoiceHdr savedInvoice = invoiceHdrRepo.save(invoiceHdr);

			/* ---------- CALCULATE EACH ITEM ---------- */
			for (InvoiceDetail det : savedInvoice.getInvoiceDetails()) {

				BigDecimal qty = BigDecimal.ZERO;
				BigDecimal qtyInMt = BigDecimal.ZERO;
				BigDecimal price = BigDecimal.ZERO;
				if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
					qty = det.getQuantity();
					price = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice()) : BigDecimal.ZERO;
				} else {
					qtyInMt = det.getModeOfPacking().equalsIgnoreCase("Reel")
							? det.getReelWeight() != null ? det.getReelWeight().divide(new BigDecimal("1000"))
									: BigDecimal.ZERO
							: det.getLoadedWeight() != null ? det.getLoadedWeight().divide(new BigDecimal("1000"))
									: BigDecimal.ZERO;
					qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
							? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
							: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;

					price = det.getStdPrice() != null
							? BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000))
							: BigDecimal.ZERO;

					BigDecimal allowedQty = det.getQuantity()
							.add(det.getQuantity().multiply(getExcessPercent(det.getQuantity())));
//					if (qtyInMt.compareTo(allowedQty) > 0) {
//						throw new RuntimeException("Invoiced quantity cannot exceed more than the allowed quantity");
//					}

					if (qtyInMt.compareTo(det.getQuantity()) > 0) {
						isApprovalRequired = true;
					}
					if (det.getRowId() == null) {
						throw new RuntimeException(
								"CO Detail rowId cannot be null for item: " + det.getProductQuality());
					}
					CoDetail coDetail = coDetailRepo.findById(det.getRowId())
							.orElseThrow(() -> new RuntimeException("CO Detail not found"));

					BigDecimal orderedQty = coDetail.getQuantity();
					BigDecimal alreadyInvoiced = coDetail.getInvoicedQty() != null ? coDetail.getInvoicedQty()
							: BigDecimal.ZERO;
					BigDecimal totalAfterInvoice = alreadyInvoiced.add(qtyInMt);
//					if (qtyInMt.compareTo(BigDecimal.ZERO) < 0) {
//						throw new RuntimeException("Invoiced quantity cannot be less than zero");
//					}

//					BigDecimal totalAfterInvoice = alreadyInvoiced.add(qtyInMt);
//
//					if (totalAfterInvoice.compareTo(allowedQty) > 0) {
//						throw new RuntimeException(
//								"Total invoiced quantity cannot exceed the Allowed ordered quantity");
//					}
//
//					if (totalAfterInvoice.compareTo(BigDecimal.ZERO) < 0) {
//						throw new RuntimeException("Total invoiced quantity cannot be less than zero");
//					}
					// ? Update cumulative invoiced qty
					coDetail.setInvoicedQty(totalAfterInvoice);
					det.setInvoicedQty(totalAfterInvoice);
					BigDecimal balQty = orderedQty.subtract(totalAfterInvoice);
					if (balQty.compareTo(BigDecimal.ZERO) < 0) {
//						throw new RuntimeException("Balance quantity cannot be less than zero");
						det.setBalanceQty(BigDecimal.ZERO);
					}

//					if (balQty.compareTo(orderedQty) > 0) {
//						throw new RuntimeException("Balance quantity cannot exceed the ordered quantity");
//					}
					det.setBalanceQty(balQty);
					coDetail.setBalanceQty(balQty);

					// ? Update order status
					System.out.println("total Qyt=====>" + orderedQty + "===" + totalAfterInvoice);
					if (totalAfterInvoice.compareTo(orderedQty) >= 0) {
						coDetail.setStatus("Closed");
					} else {
						coDetail.setStatus("Open");
					}
					// ***************************************************************************************
					coDetailRepo.save(coDetail);
					// ***************************************************************************************
				}

				if (price.compareTo(BigDecimal.ZERO) <= 0) {
					throw new RuntimeException(
							"Basic price must be greater than zero. Given value: " + price.doubleValue());
				}

				BigDecimal totalBasic = price.multiply(qty);
				BigDecimal totalDiscount = BigDecimal.ZERO;

				for (InvoiceDiscount disc : discountItems) {

					if (!"Yes".equalsIgnoreCase(disc.getIsApplicable()))
						continue;

					boolean matched = false;

					if (disc.getRequestDiscountDetailId() != null) {

						if (("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {

							continue; // only one CD
						}

						Optional<RequestDiscountDetail> reqOpt = requestDiscountDetailRepo
								.findById(disc.getRequestDiscountDetailId());

						if (reqOpt.isPresent()) {

							Set<Long> validProducts = requestDiscountProductRepo
									.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId()).stream()
									.map(RequestDiscountProduct::getProductId).collect(Collectors.toSet());

							boolean productMatch = det.getProductId() != null
									&& validProducts.contains(det.getProductId());
							boolean gsmMatch = false;

							if (det.getGsm() != null) {
								for (RequestDiscountGsm gsm : requestDiscountGsmRepo
										.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId())) {

									BigDecimal from = BigDecimal.valueOf(gsm.getGsmFrom());
									BigDecimal to = BigDecimal.valueOf(gsm.getGsmTo());

									if (det.getGsm().compareTo(from) >= 0 && det.getGsm().compareTo(to) <= 0) {
										gsmMatch = true;
										break;
									}
								}
							}

							if (!productMatch || !gsmMatch) {
								// ? Reject discount if NOT matched
								matched = false;
								continue; // move to next discount
							}

							if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0
									&& reqOpt.get().getDiscountPercentage() != null
									&& reqOpt.get().getDiscountPercentage() > 0) {

								isApprovalRequired = disc.getDiscountPercentage()
										.compareTo(reqOpt.get().getDiscountPercentage()) != 0;

							} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0
									&& reqOpt.get().getDiscountPerMt() != null && reqOpt.get().getDiscountPerMt() > 0) {

								isApprovalRequired = disc.getDiscountPerMt()
										.compareTo(reqOpt.get().getDiscountPerMt()) != 0;
							}

							String detailMode = det.getModeOfPacking() != null ? det.getModeOfPacking()
									: det.getSizeB().compareTo(BigDecimal.ZERO) > 0 ? "Sheet" : "Reel";

							String discountType = reqOpt.get().getRequestDiscountHeader().getDiscountType();

							if (discountType.equalsIgnoreCase("Both") || discountType.equalsIgnoreCase(detailMode)) {
								matched = true;
							}

						}

					} else if ("Overall".equalsIgnoreCase(disc.getDiscountType())) {
						matched = true;
						isApprovalRequired = true;
					} else if (disc.getLineItems() != null) {

						String key = det.getProductQuality() + "-" + det.getGsm() + "-" + det.getSizeA() + "-"
								+ det.getSizeB();

						matched = disc.getLineItems().stream().anyMatch(i -> i.equalsIgnoreCase(key));
						isApprovalRequired = true;
					}

					if (matched) {
						InvoiceDiscount newDisc = new InvoiceDiscount();
						BeanUtils.copyProperties(disc, newDisc);
						newDisc.setId(null);
						newDisc.setInvoiceItemId(det.getInvoiceItemId());

						BigDecimal discount = BigDecimal.ZERO;
						if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0) {
							discount = totalBasic.multiply(BigDecimal.valueOf(disc.getDiscountPercentage()))
									.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
						} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0) {
							discount = BigDecimal.valueOf(disc.getDiscountPerMt()).multiply(qtyInMt);
						}

						newDisc.setDiscountAmount(discount.doubleValue());
						invoiceDiscountRepo.save(newDisc);
						totalDiscount = totalDiscount.add(discount);
					}
				}

				if (totalBasic.compareTo(totalDiscount) < 0) {
					throw new RuntimeException(
							"Total Amount Cannot be less than Discount Amount : " + totalDiscount.doubleValue());
				}
				BigDecimal finalAmount = totalBasic.subtract(totalDiscount);

				BigDecimal CashDiscountAmt = finalAmount.multiply(cashDiscountPerc);

				totalCashDiscountAmount = totalCashDiscountAmount.add(CashDiscountAmt);

				finalAmount = finalAmount.subtract(CashDiscountAmt);

				BigDecimal gstPerc = BigDecimal.ZERO;
				BigDecimal gstAmt = BigDecimal.ZERO;

				if (voucherType.isPresent()) {
					if (voucherType.get().getIgstPercentage() != null) {
						gstPerc = voucherType.get().getIgstPercentage();
						gstAmt = finalAmount.multiply(gstPerc).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
						det.setIgst(gstAmt.doubleValue());
						det.setGst(gstPerc.doubleValue());
					} else {
						BigDecimal cgst = voucherType.get().getCgstPercentage() != null
								? voucherType.get().getCgstPercentage()
								: BigDecimal.ZERO;
						BigDecimal sgst = voucherType.get().getSgstPercentage() != null
								? voucherType.get().getSgstPercentage()
								: BigDecimal.ZERO;
						gstPerc = cgst.add(sgst);
						gstAmt = finalAmount.multiply(gstPerc).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
						det.setCgst(gstAmt.divide(BigDecimal.valueOf(2)).doubleValue());
						det.setSgst(gstAmt.divide(BigDecimal.valueOf(2)).doubleValue());
						det.setGst(gstPerc.doubleValue());
					}
					if (voucherType.get().getHsnCode() != null && !voucherType.get().getHsnCode().isEmpty()) {
						det.setHsncode(voucherType.get().getHsnCode());
					}
				}

				BigDecimal netAmt = finalAmount.add(gstAmt);

				if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
					if (invoiceHdr.getProductType().equalsIgnoreCase("Scrape"))
						det.setUom(det.getUom());
					else
						det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
				} else {
					det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
				}
				det.setDealerDiscount(totalDiscount.doubleValue());
				det.setTotalAmt(finalAmount.doubleValue());
				det.setNetAmt(netAmt.doubleValue());

				invoiceDetailsRepo.save(det);
			}

			/* ---------- FINAL SAVE ---------- */
			savedInvoice.setApprovalRequired(isApprovalRequired);
			if (!isApprovalRequired && savedInvoice.getStatusId() != 10) {
				savedInvoice.setStatusId(40L);
			}

			BigDecimal totalCgst = BigDecimal.ZERO;
			BigDecimal totalSgst = BigDecimal.ZERO;
			BigDecimal totalIgst = BigDecimal.ZERO;
			BigDecimal totalAmt = BigDecimal.ZERO;
			BigDecimal netAmt = BigDecimal.ZERO;

			for (InvoiceDetail d : savedInvoice.getInvoiceDetails()) {
				totalAmt = totalAmt.add(BigDecimal.valueOf(d.getTotalAmt() == null ? 0 : d.getTotalAmt()));
			}

			BigDecimal insuranceAmt = savedInvoice.getInsuranceAmount() == null ? BigDecimal.ZERO
					: savedInvoice.getInsuranceAmount();
			savedInvoice.setInsuranceAmount(insuranceAmt);
			BigDecimal freightAmt = savedInvoice.getFreightAmount() == null ? BigDecimal.ZERO
					: savedInvoice.getFreightAmount();
			savedInvoice.setFreightAmount(freightAmt);
			BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));

			totalAmt = totalAmt.add(insuranceValue).add(freightAmt);
			savedInvoice.setTotalAmt(totalAmt);

			if (voucherType.isPresent()) {
				if (voucherType.get().getIgstPercentage() != null) {
					totalIgst = totalAmt.multiply(voucherType.get().getIgstPercentage()).divide(BigDecimal.valueOf(100),
							2, RoundingMode.DOWN);
					savedInvoice.setIgst(totalIgst);

				} else {
					BigDecimal cgst = voucherType.get().getCgstPercentage() != null
							? voucherType.get().getCgstPercentage()
							: BigDecimal.ZERO;
					BigDecimal sgst = voucherType.get().getSgstPercentage() != null
							? voucherType.get().getSgstPercentage()
							: BigDecimal.ZERO;
					BigDecimal hundred = BigDecimal.valueOf(100);

					BigDecimal cgstPercent = cgst;
					BigDecimal sgstPercent = sgst;

					totalCgst = totalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					totalSgst = totalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					savedInvoice.setCgst(totalCgst);
					savedInvoice.setSgst(totalSgst);
				}
			}
			netAmt = netAmt.add(totalAmt).add(totalIgst).add(totalCgst).add(totalSgst);

			if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")
					&& "Scrape".equalsIgnoreCase(invoiceHdr.getProductType())) {
				BigDecimal tcsPercentage = invoiceHdr.getTcsPercentage() == null ? BigDecimal.ZERO
						: invoiceHdr.getTcsPercentage();
				BigDecimal taxValue = netAmt.multiply(tcsPercentage.divide(BigDecimal.valueOf(100)));
				savedInvoice.setTcsPercentage(tcsPercentage);
				savedInvoice.setTcs(taxValue);
				netAmt = netAmt.add(taxValue);
			}
			savedInvoice.setNetAmt(netAmt);
			savedInvoice.setCashDiscount(totalCashDiscountAmount);
			savedInvoice.setCashDiscountPercentage(cashDiscountPerc.doubleValue());

			List<RequestDiscountHeader> reqHdrs = requestDiscountHdrRepo.findCreditNoteByDealerCustomer(
					savedInvoice.getDealerDirectCustomer(), savedInvoice.getCustomer(), savedInvoice.getInvoiceDate());
			if (!reqHdrs.isEmpty()) {
				RequestDiscountHeader reqHdr = reqHdrs.get(0);
				List<RequestDiscountDetail> reqDets = requestDiscountDetailRepo
						.findByRequestDiscountId(reqHdr.getRequestDiscountId());
				if (!reqDets.isEmpty()) {
					RequestDiscountDetail reqDet = reqDets.get(0);
					savedInvoice.setCashDiscountPercentageForCreditNote(reqDet.getDiscountPercentage());
					Long customerId = "Self".equalsIgnoreCase(savedInvoice.getBillTo())
							? savedInvoice.getDealerDirectCustomer()
							: savedInvoice.getCustomer();
					Optional<CustomerMaster> custOpt = customerRepository.findById(customerId);
					if (custOpt.isPresent()) {
						savedInvoice.setCashDiscountDays(custOpt.get().getCashDiscountDays());
					}
				}
			}
			savedInvoice = invoiceHdrRepo.save(savedInvoice);
			// for the do
			if (invoiceHdr.getDispatchOrderHdrId() != null) {
				syncDispatchOrderDetailsAndHdr(savedInvoice, invoiceHdr);
			}
			// ===== STEP: UPDATE CO HDR INVOICE COMPLETION STATUS =====

			// Collect all affected CO HDR IDs from invoice
			if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Order Invoice")) {
				Set<Long> coHdrIds = new HashSet<>();

				for (InvoiceDetail det : savedInvoice.getInvoiceDetails()) {
					if (det.getRowId() != null) {
						CoDetail cd = coDetailRepo.findById(det.getRowId()).orElse(null);
						if (cd != null && cd.getCoHdr() != null) {
							coHdrIds.add(cd.getCoHdr().getRowId());
						}
					}
				}

				// Process EACH CO HDR independently
				for (Long coHdrId : coHdrIds) {

					CoHdr coHdr = coHdrRepo.findById(coHdrId)
							.orElseThrow(() -> new RuntimeException("CO Header not found: " + coHdrId));

					boolean allClosed = coHdr.getCoDetails().stream()
							.allMatch(d -> "Closed".equalsIgnoreCase(d.getStatus()));

					if (allClosed)
						coHdr.setInvoiceStatus("Closed");
					else {
						coHdr.setInvoiceStatus("Open");
					}

					coHdrRepo.save(coHdr);
				}
			}

			if (isApprovalRequired) {
				String apporoval = "InvoiceProcess";

				Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
				if (approvalProcess.isPresent()) {

					int i = 0;
					if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
						ApprovalsHistory approvalHistory = new ApprovalsHistory();
						approvalHistory.setAppType(approvalProcess.get().getProcessName());
						approvalHistory.setId(savedInvoice.getInvoiceId());
						approvalHistory.setAuthorityId(0);
						approvalHistory.setShowApproval(0);
						approvalHistory.setIsApproved(1);
						approvalHistory.setApprovedBy(savedInvoice.getCreatedBy());

						approvalsHisRepo.save(approvalHistory);
					}
					List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
					Collections.sort(authorities);
					for (ApprovalAuthorities authority : authorities) {
						ApprovalsHistory approvalHistory = new ApprovalsHistory();
						approvalHistory.setAppType(approvalProcess.get().getProcessName());
						approvalHistory.setId(savedInvoice.getInvoiceId());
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

			// ======= STEP 14: CLONE INVOICE (Pertanian / Ramnas) - fixed (no shared
			// collection) =======
			int company = savedInvoice.getCompanyId(); // Pertanian / Ramnas
			boolean cloneRequired = (company == 2);

			if (cloneRequired) {

				// ================== 1. PREPARE CLONE HEADER ==================

				InvoiceHdr clone = new InvoiceHdr();

				BeanUtils.copyProperties(savedInvoice, clone, "invoiceId", "invoiceDetails", "invoiceDiscount",
						"company", "dealers", "customers", "productGroupMaster", "invoiceStatusMaster", "company",
						"companyId", "companyLocation", "invoiceNo", "statusId");

				clone.setInvoiceId(null);
				clone.setCompanyId(1); // Sripathi
				clone.setInvoiceDate(savedInvoice.getInvoiceDate());
				if (invoiceHdr.getStatusId() != 10) {
					String invoiceNoForClone = orderSequenceService.getNextInvoiceNo(LocalDate.now(),
							clone.getCompanyId(), invoiceHdr.getProductCategoryId(), clone.getUnit(),
							invoiceHdr.getIsNoteBook());
					clone.setInvoiceNo(invoiceNoForClone);
				}
				Optional<InvoiceCompanyMaster> companyMas = invoiceCompanyRepo.findById(clone.getCompanyId());
				if (companyMas.isPresent())
					clone.setCompanyLocation(companyMas.get().getCompanyAddress());
				clone.setApprovalRequired(false);
				clone.setStatusId(40L);
				// Manually Setting Voucher Type & Sales Ledger
				List<VoucherTypeMaster> voucherTypeMaster = voucherTypeMasterRepo.findByUnit(clone.getUnit());
				Long VoucherId = "PM 4".equalsIgnoreCase(clone.getUnit()) ? 41L : 210L;
				if (voucherTypeMaster.size() > 0) {
					VoucherId = voucherTypeMaster.get(0).getId();
				}
				clone.setVoucherId(VoucherId);
				Long VoucherTypeId = getVoucherTypeIdByUnit(clone.getUnit());
				clone.setVoucherTypeId(VoucherTypeId);
				Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo.findById(clone.getVoucherTypeId());
//				if (manageUnitLedger.isPresent()) {
//					clone.setVoucherId(manageUnitLedger.get().getVoucherId());
//				}
				clone.setCloneInvoiceId(savedInvoice.getInvoiceId());

				BigDecimal totalCDAmountForClone = BigDecimal.ZERO;

				// ================== 2. FIND CUSTOMER & TAX MODE ==================

				Optional<InvoiceCompanyMaster> companyOpt = invoiceCompanyRepo.findById(2);

				CustomerMaster cloneCustomer = null;

				if (companyOpt.isPresent()) {
					String gstNo = companyOpt.get().getGst();
					List<CustomerMaster> customers = customerRepository.findByCustomerGst(gstNo);

					if (!customers.isEmpty()) {
						cloneCustomer = customers.get(0);
						clone.setDealerDirectCustomer(cloneCustomer.getId());
//						clone.setDeliveryAddress1(cloneCustomer.getCustomerAddress());
						clone.setBillToAddr(cloneCustomer.getCustomerAddress());
						clone.setCustomer(savedInvoice.getCustomer());
					}
				}

				clone.setBillTo("Customer");
				InvoiceHdr cloneSaved = invoiceHdrRepo.save(clone);

				ProductGroupMaster group = productGroupMasterRepo.findById(cloneSaved.getProductCategoryId())
						.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));

				// ================== 3. CLONE DETAILS (PRICE - 500) ==================

				Map<Long, Long> itemMap = new HashMap<>();
				Map<Long, InvoiceDetail> newDetailsById = new HashMap<>();
				List<InvoiceDetail> clonedDetails = new ArrayList<>();

				for (InvoiceDetail oldDet : savedInvoice.getInvoiceDetails()) {

					InvoiceDetail newDet = new InvoiceDetail();
					BeanUtils.copyProperties(oldDet, newDet, "invoiceItemId", "invoiceHdr");

					newDet.setInvoiceItemId(null);
					newDet.setInvoiceHdr(cloneSaved);

					double originalPrice = oldDet.getStdPrice() != null ? oldDet.getStdPrice() : 0.0;
					Double cloneInvoiceDiscount = group.getCloneInvoiceDiscount() == null ? 0.0
							: group.getCloneInvoiceDiscount();
					double clonePrice = Math.max(0, originalPrice - cloneInvoiceDiscount);
					if (clonePrice <= 0)
						throw new RuntimeException("Clone Price Cannot Be Less Than Or Equal To Zero");
					newDet.setStdPrice(clonePrice);

					InvoiceDetail savedDet = invoiceDetailsRepo.save(newDet);

					itemMap.put(oldDet.getInvoiceItemId(), savedDet.getInvoiceItemId());
					newDetailsById.put(savedDet.getInvoiceItemId(), savedDet);
					clonedDetails.add(savedDet);
				}

				// ================== 4. CLONE DISCOUNTS ==================

				Map<Long, BigDecimal> totalDiscountPerItem = new HashMap<>();

				for (InvoiceDetail oldDet : savedInvoice.getInvoiceDetails()) {

					Long newItemId = itemMap.get(oldDet.getInvoiceItemId());
					if (newItemId == null)
						continue;

					List<InvoiceDiscount> discounts = invoiceDiscountRepo
							.findByInvoiceItemId(oldDet.getInvoiceItemId());

					if (discounts.size() > 0) {
						InvoiceDetail newDet = newDetailsById.get(newItemId);
						BigDecimal qty = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
								? newDet.getReelWeight() != null ? newDet.getReelWeight().divide(new BigDecimal("1000"))
										: BigDecimal.ZERO
								: newDet.getLoadedWeight() != null
										? newDet.getLoadedWeight().divide(new BigDecimal("1000"))
										: BigDecimal.ZERO;

						BigDecimal qtyInKg = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
								? newDet.getReelWeight() != null ? newDet.getReelWeight() : BigDecimal.ZERO
								: newDet.getLoadedWeight() != null ? newDet.getLoadedWeight() : BigDecimal.ZERO;

						BigDecimal basic = BigDecimal.valueOf(newDet.getStdPrice()).divide(BigDecimal.valueOf(1000))
								.multiply(qtyInKg);

						for (InvoiceDiscount oldDisc : discounts) {

							InvoiceDiscount newDisc = new InvoiceDiscount();
							BeanUtils.copyProperties(oldDisc, newDisc, "id");
							newDisc.setId(null);
							newDisc.setInvoiceItemId(newItemId);

							BigDecimal discountAmt = BigDecimal.ZERO;

							if (oldDisc.getDiscountPercentage() != null && oldDisc.getDiscountPercentage() > 0) {
								discountAmt = basic.multiply(BigDecimal.valueOf(oldDisc.getDiscountPercentage()))
										.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
							} else if (oldDisc.getDiscountPerMt() != null && oldDisc.getDiscountPerMt() > 0) {
								discountAmt = BigDecimal.valueOf(oldDisc.getDiscountPerMt()).multiply(qty);
							}

							newDisc.setDiscountAmount(discountAmt.doubleValue());
							invoiceDiscountRepo.save(newDisc);

							totalDiscountPerItem.merge(newItemId, discountAmt, BigDecimal::add);
						}
					}
				}

				BigDecimal gstPerc = BigDecimal.ZERO;
				if (manageUnitLedger.isPresent()) {
					gstPerc = manageUnitLedger.get().getCgstPercentage();
				} else {
					gstPerc = BigDecimal.valueOf(9);
				}

				// ================== 5. RECALCULATE GST & TOTAL ==================

				for (InvoiceDetail det : clonedDetails) {

					BigDecimal qty = BigDecimal.ZERO;
					BigDecimal stdPrice = BigDecimal.ZERO;
					if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						qty = det.getQuantity();
						stdPrice = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice()) : BigDecimal.ZERO;
					} else {

						qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
								? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
								: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;
						stdPrice = BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000));
					}
					BigDecimal basic = stdPrice.multiply(qty);

					BigDecimal discount = totalDiscountPerItem.getOrDefault(det.getInvoiceItemId(), BigDecimal.ZERO);

					BigDecimal finalAmt = basic.subtract(discount);

					BigDecimal cashDiscountForClone = finalAmt.multiply(cashDiscountPerc);

					totalCDAmountForClone = totalCDAmountForClone.add(cashDiscountForClone);

					finalAmt = finalAmt.subtract(cashDiscountForClone);

					if (finalAmt.compareTo(BigDecimal.ZERO) < 0)
						finalAmt = BigDecimal.ZERO;

					BigDecimal gstAmt = BigDecimal.ZERO;

					BigDecimal hundred = BigDecimal.valueOf(100);

					BigDecimal cgstPercent = gstPerc;
					BigDecimal sgstPercent = gstPerc;

					totalCgst = finalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					totalSgst = finalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					gstAmt = gstAmt.add(totalCgst).add(totalSgst);
					det.setCgst(totalCgst.doubleValue());
					det.setSgst(totalSgst.doubleValue());
					det.setIgst(null);

					det.setDealerDiscount(discount.doubleValue());
					det.setTotalAmt(finalAmt.doubleValue());
					det.setNetAmt(finalAmt.add(gstAmt).doubleValue());

					invoiceDetailsRepo.save(det);
				}

				// ================== 6. UPDATE CLONE HEADER TOTALS ==================

				BigDecimal totalCgstForClone = BigDecimal.ZERO;
				BigDecimal totalSgstForClone = BigDecimal.ZERO;
				BigDecimal totalAmtForClone = BigDecimal.ZERO;
				BigDecimal netAmtForClone = BigDecimal.ZERO;

				for (InvoiceDetail d : clonedDetails) {
					totalAmtForClone = totalAmtForClone
							.add(d.getTotalAmt() == null ? BigDecimal.ZERO : BigDecimal.valueOf(d.getTotalAmt()));
				}

				BigDecimal insuranceAmtForClone = savedInvoice.getInsuranceAmount() == null ? BigDecimal.ZERO
						: savedInvoice.getInsuranceAmount().divide(new BigDecimal("100"));

				cloneSaved.setInsuranceAmount(savedInvoice.getInsuranceAmount() == null ? BigDecimal.ZERO
						: savedInvoice.getInsuranceAmount());

				BigDecimal freightAmtForClone = savedInvoice.getFreightAmount() == null ? BigDecimal.ZERO
						: savedInvoice.getFreightAmount();
				cloneSaved.setFreightAmount(freightAmtForClone);

				BigDecimal insuranceValueForClonet = totalAmtForClone.multiply(insuranceAmtForClone);

				totalAmtForClone = totalAmtForClone.add(insuranceValueForClonet).add(freightAmtForClone);
				cloneSaved.setTotalAmt(totalAmtForClone);

				cloneSaved.setIgst(null);

				BigDecimal cgst = gstPerc;
				BigDecimal sgst = gstPerc;
				BigDecimal hundred = BigDecimal.valueOf(100);

				BigDecimal cgstPercent = cgst;
				BigDecimal sgstPercent = sgst;

				totalCgstForClone = totalAmtForClone.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

				totalSgstForClone = totalAmtForClone.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

				cloneSaved.setCgst(totalCgstForClone);
				cloneSaved.setSgst(totalSgstForClone);

				netAmtForClone = netAmtForClone.add(totalAmtForClone).add(totalCgstForClone).add(totalSgstForClone);

				cloneSaved.setNetAmt(netAmtForClone);
				cloneSaved.setCashDiscount(totalCDAmountForClone);
				cloneSaved.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
				cloneSaved.setStatusId(40L);

				invoiceHdrRepo.save(cloneSaved);
			}

			// ========== STEP 3: RETURN FULL INVOICE DETAILS ==========
			return invoiceHdrRepo.findById(savedInvoice.getInvoiceId())
					.orElseThrow(() -> new RuntimeException("Invoice not found"));

		} catch (

		Exception e) {
			e.printStackTrace(); // ?? THIS WILL SHOW THE REAL LINE
			System.out.println("Exception type = " + e.getClass().getName());
			throw e;
		}
	}

	private Long getVoucherTypeIdByUnit(String unit) {

		switch (unit) {

		case "PM 1":
			return 24L;

		case "PM 2":
			return 210L;

		case "PM 3":
			return 13L;

		case "PM 4":
			return 41L;

		case "PM 5":
			return 34L;

		default:
			return 210L;
		}
	}

	private BigDecimal getExcessPercent(BigDecimal qty) {
		return excessPercentRuleForInvoiceRepo.findMatchingRule(qty).map(ExcessPercentRuleForInvoice::getPercentage)
				.orElseThrow(() -> new RuntimeException("No excess percent rule found for qty: " + qty));
	}

	@Transactional
	public InvoiceHdr updateInvoice(InvoiceHdr updatedHdr) {

		try {
			InvoiceHdr existing = invoiceHdrRepo.findById(updatedHdr.getInvoiceId())
					.orElseThrow(() -> new RuntimeException("Invoice not found"));

			boolean isApprovalRequired = false;

			// =====================================================
			// 1?? CAPTURE OLD SNAPSHOT (QTY + MAPPED VALUES)
			// =====================================================
			Map<Long, BigDecimal> oldInvoiceQtyMap = existing.getInvoiceDetails().stream()
					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toMap(InvoiceDetail::getInvoiceItemId,
							d -> d.getInvoicedQty() != null ? d.getInvoicedQty() : BigDecimal.ZERO));

			Map<Long, BigDecimal> oldInvoiceWeightMap = existing.getInvoiceDetails().stream()
					.filter(d -> d.getInvoiceItemId() != null)
					.collect(Collectors.toMap(InvoiceDetail::getInvoiceItemId, d -> {
						if (d.getModeOfPacking() != null && d.getModeOfPacking().equalsIgnoreCase("Reel")) {
							return d.getReelWeight() != null ? d.getReelWeight().divide(new BigDecimal("1000"))
									: BigDecimal.ZERO;
						} else {
							return d.getLoadedWeight() != null ? d.getLoadedWeight().divide(new BigDecimal("1000"))
									: BigDecimal.ZERO;
						}
					}));
			Map<Long, String> oldMappedValueMap = existing.getInvoiceDetails().stream()
					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toMap(InvoiceDetail::getInvoiceItemId,
							d -> d.getProductQuality() + "-" + d.getGsm() + "-" + d.getSizeA() + "-" + d.getSizeB()));

			// ? CAPTURE COMPANY IDs BEFORE HEADER UPDATE OVERWRITES THEM
			int oldCompanyId = existing.getCompanyId();
			int newCompanyId = updatedHdr.getCompanyId();

			// =====================================================
			// 2?? HEADER UPDATES
			// =====================================================
			existing.setDeliveryAddress1(updatedHdr.getDeliveryAddress1());
			existing.setDeliveryAddress(updatedHdr.getDeliveryAddress());
			existing.setProductCategoryId(updatedHdr.getProductCategoryId());
			existing.setDealerDirectCustomer(updatedHdr.getDealerDirectCustomer());
			existing.setCustomer(updatedHdr.getCustomer());
			existing.setBillTo(updatedHdr.getBillTo());
			existing.setCompanyId(updatedHdr.getCompanyId());
			existing.setCompanyLocation(updatedHdr.getCompanyLocation());
			existing.setFreightAmount(updatedHdr.getFreightAmount());
			existing.setInsurance(updatedHdr.getInsurance());
			existing.setInsuranceAmount(updatedHdr.getInsuranceAmount());
			existing.setVehicleNo(updatedHdr.getVehicleNo());
			existing.setFscCertificateNo(updatedHdr.getFscCertificateNo());
			existing.setPaymentTerms(updatedHdr.getPaymentTerms());
			existing.setStatusId(updatedHdr.getStatusId());
			existing.setUnit(updatedHdr.getUnit());
			existing.setVoucherTypeId(updatedHdr.getVoucherTypeId());
			existing.setInsuranceNo(updatedHdr.getInsuranceNo());
			existing.setReasonForApproval(updatedHdr.getReasonForApproval());
			existing.setEffectiveInvoiceDate(updatedHdr.getEffectiveInvoiceDate());
			existing.setDispatchDeliveryAddress(updatedHdr.getDispatchDeliveryAddress());
			existing.setInvoiceDate(updatedHdr.getInvoiceDate());
//			existing.setVoucherType(updatedHdr.getVoucherType());
			existing.setTcsPercentage(updatedHdr.getTcsPercentage());
			existing.setBillToAddr(updatedHdr.getBillToAddr());
			existing.setTallyName(updatedHdr.getTallyName());
			existing.setConsigneeGstNo(updatedHdr.getConsigneeGstNo());
			existing.setConsigneeName(updatedHdr.getConsigneeName());

			if (existing.getInvoiceNo() == null || existing.getInvoiceNo().isEmpty()) {
				String invoiceNo = orderSequenceService.getNextInvoiceNo(LocalDate.now(), updatedHdr.getCompanyId(),
						updatedHdr.getProductCategoryId(), updatedHdr.getUnit(), updatedHdr.getIsNoteBook());
				existing.setInvoiceNo(invoiceNo);
			}

			Optional<ManageUnitLedger> voucherType = manageUnitLedgerRepo.findById(existing.getVoucherTypeId());

			Optional<UnitMaster> unitMasOpt = unitRepository.findByUnitName(existing.getUnit());
			if (unitMasOpt.isPresent())
				existing.setSalesLedger(unitMasOpt.get().getSalesLedger());

			if ("Others".equalsIgnoreCase(updatedHdr.getDeliveryAddress1())
					&& !Objects.equals(existing.getDeliveryAddress(), updatedHdr.getDeliveryAddress())) {
				isApprovalRequired = true;
			}

			// =====================================================
			// 3?? IDENTIFY DELETED ITEMS
			// =====================================================
			Set<Long> existingIds = existing.getInvoiceDetails().stream().map(InvoiceDetail::getInvoiceItemId)
					.filter(Objects::nonNull).collect(Collectors.toSet());

			Set<Long> incomingIds = updatedHdr.getInvoiceDetails().stream().map(InvoiceDetail::getInvoiceItemId)
					.filter(Objects::nonNull).collect(Collectors.toSet());

			Set<Long> deletedIds = new HashSet<>(existingIds);
			deletedIds.removeAll(incomingIds);

			// =====================================================
			// 4?? ROLLBACK CO QTY FOR DELETED ITEMS
			// =====================================================
			for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {

				if (!deletedIds.contains(oldDet.getInvoiceItemId()))
					continue;
				if (oldDet.getRowId() == null)
					continue;

				CoDetail coDetail = coDetailRepo.findById(oldDet.getRowId())
						.orElseThrow(() -> new RuntimeException("CO Detail not found"));

				BigDecimal rollbackQty = oldInvoiceQtyMap.getOrDefault(oldDet.getInvoiceItemId(), BigDecimal.ZERO);

				BigDecimal newInvQty = coDetail.getInvoicedQty().subtract(rollbackQty);
				if (newInvQty.compareTo(BigDecimal.ZERO) < 0)
					newInvQty = BigDecimal.ZERO;

				coDetail.setInvoicedQty(newInvQty);
				coDetail.setBalanceQty(coDetail.getQuantity().subtract(newInvQty));
				coDetail.setStatus(newInvQty.compareTo(coDetail.getQuantity()) >= 0 ? "Closed" : "Open");

				coDetailRepo.save(coDetail);
			}

			if (!deletedIds.isEmpty()) {
				invoiceDiscountRepo.deleteByInvoiceItemIdIn(deletedIds);
			}

			// =====================================================
			// 5?? SYNC INVOICE ITEMS
			// =====================================================
			Map<Long, InvoiceDetail> existingItemMap = existing.getInvoiceDetails().stream()
					.filter(d -> d.getInvoiceItemId() != null)
					.collect(Collectors.toMap(InvoiceDetail::getInvoiceItemId, d -> d));

			List<InvoiceDetail> finalItems = new ArrayList<>();

			for (InvoiceDetail incoming : updatedHdr.getInvoiceDetails()) {

				InvoiceDetail det = incoming.getInvoiceItemId() != null
						? existingItemMap.getOrDefault(incoming.getInvoiceItemId(), new InvoiceDetail())
						: new InvoiceDetail();

				det.setInvoiceHdr(existing);
				BeanUtils.copyProperties(incoming, det, "invoiceItemId", "invoiceHdr", "invoicedQty");

				finalItems.add(det);
			}

			existing.getInvoiceDetails().clear();
			existing.getInvoiceDetails().addAll(finalItems);

			existing = invoiceHdrRepo.save(existing);

			if (updatedHdr.getDispatchOrderHdrId() != null || existing.getDispatchOrderHdrId() != null) {
				syncDispatchOrderDetailsAndHdr(existing, updatedHdr);
			}
			// ================= CASH DISCOUNT (HEADER LEVEL) =================

			BigDecimal cashDiscountPerc = BigDecimal.ZERO;
			BigDecimal totalCashDiscountAmount = BigDecimal.ZERO;

			// find CD from discount list
//			for (InvoiceDiscount disc : updatedHdr.getInvoiceDiscount()) {
//				if ("Yes".equalsIgnoreCase(disc.getIsApplicable())
//						&& ("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
//								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {

			List<InvoiceDiscount> discountItems = updatedHdr.getInvoiceDiscount() != null
					? updatedHdr.getInvoiceDiscount()
					: Collections.emptyList();

			for (InvoiceDiscount disc : discountItems) {
				if ("Yes".equalsIgnoreCase(disc.getIsApplicable())
						&& ("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {

					if (disc.getDiscountPercentage() != null) {
						cashDiscountPerc = BigDecimal.valueOf(disc.getDiscountPercentage())
								.divide(BigDecimal.valueOf(100));
					}
					break; // only one CD
				}
			}

			// =====================================================
			// 6?? APPLY QTY, DISCOUNTS & APPROVAL LOGIC
			// =====================================================
			for (InvoiceDetail det : existing.getInvoiceDetails()) {

//				invoiceDiscountRepo.deleteByInvoiceItemId(det.getInvoiceItemId());
				if (updatedHdr.getInvoiceDiscount() != null) {
					invoiceDiscountRepo.deleteByInvoiceItemId(det.getInvoiceItemId());
				}
				String oldMapped = oldMappedValueMap.get(det.getInvoiceItemId());
				String newMapped = det.getProductQuality() + "-" + det.getGsm() + "-" + det.getSizeA() + "-"
						+ det.getSizeB();

				boolean isValueChanged = oldMapped != null && !oldMapped.equalsIgnoreCase(newMapped);

//				BigDecimal mtQty = "Reel".equalsIgnoreCase(det.getModeOfPacking())
//						? det.getReelWeight().divide(new BigDecimal("1000"))
//						: det.getLoadedWeight().divide(new BigDecimal("1000"));
//
//				BigDecimal qtyInKg = "Reel".equalsIgnoreCase(det.getModeOfPacking()) ? det.getReelWeight()
//						: det.getLoadedWeight();
//
//				BigDecimal totalBasic = BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000))
//						.multiply(qtyInKg);
				BigDecimal qty = BigDecimal.ZERO;

				BigDecimal qtyInMt = BigDecimal.ZERO;
				BigDecimal price = BigDecimal.ZERO;
				if (updatedHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
					qty = det.getQuantity();
					price = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice()) : BigDecimal.ZERO;
				} else {
					qtyInMt = det.getModeOfPacking().equalsIgnoreCase("Reel")
							? det.getReelWeight() != null ? det.getReelWeight().divide(new BigDecimal("1000"))
									: BigDecimal.ZERO
							: det.getLoadedWeight() != null ? det.getLoadedWeight().divide(new BigDecimal("1000"))
									: BigDecimal.ZERO;
					qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
							? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
							: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;

					price = det.getStdPrice() != null
							? BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000))
							: BigDecimal.ZERO;

					BigDecimal allowedQty = det.getQuantity()
							.add(det.getQuantity().multiply(getExcessPercent(det.getQuantity())));
					if (qtyInMt.compareTo(allowedQty) > 0) {
						isApprovalRequired = true;
					}

				}
				// ////////////////////////////newly added
//				finalItems

				if (det.getRowId() != null) {
					CoDetail coDetail = coDetailRepo.findById(det.getRowId())
							.orElseThrow(() -> new RuntimeException("CO Detail not found"));
					BigDecimal orderedQty = coDetail.getQuantity() != null ? coDetail.getQuantity() : BigDecimal.ZERO;
//					BigDecimal oldInvQty1 = oldInvoiceQtyMap.getOrDefault(det.getInvoiceItemId(), BigDecimal.ZERO);
					BigDecimal oldInvQty = coDetail.getInvoicedQty() != null ? coDetail.getInvoicedQty()
							: BigDecimal.ZERO;
					BigDecimal oldBalQty = coDetail.getBalanceQty() != null ? coDetail.getBalanceQty()
							: BigDecimal.ZERO;

//					BigDecimal oldQyInMt = BigDecimal.ZERO;
					BigDecimal oldQyInMt = oldInvoiceWeightMap.getOrDefault(det.getInvoiceItemId(), BigDecimal.ZERO);
					BigDecimal difference = qtyInMt.subtract(oldQyInMt);
//					if(difference.compareTo(BigDecimal.ZERO)>0) {
//						
//					}
//					if (qtyInMt.compareTo(BigDecimal.ZERO) < 0) {
//						throw new RuntimeException("Invoiced quantity cannot be less than zero");
//					}
					if (difference.compareTo(BigDecimal.ZERO) != 0) {
						BigDecimal totalAfterInvoice = oldInvQty.add(difference);
//						if (totalAfterInvoice.compareTo(BigDecimal.ZERO) < 0) {
//							throw new RuntimeException("Total invoiced quantity cannot be less than zero");
//						}
						BigDecimal allowedQty = coDetail.getQuantity()
								.add(coDetail.getQuantity().multiply(getExcessPercent(coDetail.getQuantity())));
//						if (totalAfterInvoice.compareTo(allowedQty) > 0) {
//							throw new RuntimeException(
//									"Total invoiced quantity cannot exceed the  Allowed ordered quantity");
//						}

						coDetail.setInvoicedQty(totalAfterInvoice);
						BigDecimal newBalQty = oldBalQty.subtract(difference);
						if (newBalQty.compareTo(BigDecimal.ZERO) < 0) {
//							throw new RuntimeException("Balance quantity cannot be less than zero");
							coDetail.setBalanceQty(BigDecimal.ZERO);
						}

//						if (newBalQty.compareTo(orderedQty) > 0) {
//							throw new RuntimeException("Balance quantity cannot exceed the ordered quantity");
//						}
						coDetail.setBalanceQty(newBalQty);
						coDetail.setStatus(
								totalAfterInvoice.compareTo(coDetail.getQuantity()) >= 0 ? "Closed" : "Open");
						coDetailRepo.save(coDetail);
						det.setInvoicedQty(totalAfterInvoice);
						det.setBalanceQty(newBalQty);
					}

				}

				/////////////////////////////////////////////////////
				BigDecimal totalBasic = qty.multiply(price);
				BigDecimal totalDiscount = BigDecimal.ZERO;

				for (InvoiceDiscount disc : updatedHdr.getInvoiceDiscount()) {

//					if (!"Yes".equalsIgnoreCase(disc.getIsApplicable()))
//						continue;

					boolean isMatched = false;

					if (disc.getRequestDiscountDetailId() != null) {

						if (("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {

							continue;
						}

						Optional<RequestDiscountDetail> reqOpt = requestDiscountDetailRepo
								.findById(disc.getRequestDiscountDetailId());

						if (reqOpt.isPresent()) {

							if (("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
									|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {

								if (disc.getDiscountPercentage() != null) {
									cashDiscountPerc = BigDecimal.valueOf(disc.getDiscountPercentage())
											.divide(BigDecimal.valueOf(100));
								}
								continue; // only one CD
							}

							Set<Long> validProducts = requestDiscountProductRepo
									.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId()).stream()
									.map(RequestDiscountProduct::getProductId).collect(Collectors.toSet());

							boolean productMatch = det.getProductId() != null
									&& validProducts.contains(det.getProductId());
							boolean gsmMatch = false;

							if (det.getGsm() != null) {
								for (RequestDiscountGsm gsm : requestDiscountGsmRepo
										.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId())) {

									BigDecimal from = BigDecimal.valueOf(gsm.getGsmFrom());
									BigDecimal to = BigDecimal.valueOf(gsm.getGsmTo());

									if (det.getGsm().compareTo(from) >= 0 && det.getGsm().compareTo(to) <= 0) {
										gsmMatch = true;
										break;
									}
								}
							}

							if (!productMatch || !gsmMatch) {
								// ? Reject discount if NOT matched
								isMatched = false;
								continue; // move to next discount
							}

							if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0
									&& reqOpt.get().getDiscountPercentage() != null
									&& reqOpt.get().getDiscountPercentage() > 0) {

								isApprovalRequired = disc.getDiscountPercentage()
										.compareTo(reqOpt.get().getDiscountPercentage()) != 0;

							} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0
									&& reqOpt.get().getDiscountPerMt() != null && reqOpt.get().getDiscountPerMt() > 0) {

								isApprovalRequired = disc.getDiscountPerMt()
										.compareTo(reqOpt.get().getDiscountPerMt()) != 0;
							}

							String detailMode = det.getModeOfPacking() != null ? det.getModeOfPacking()
									: det.getSizeB().compareTo(BigDecimal.ZERO) > 0 ? "Sheet" : "Reel";

							String discountType = reqOpt.get().getRequestDiscountHeader().getDiscountType();

							if (discountType.equalsIgnoreCase("Both") || discountType.equalsIgnoreCase(detailMode)) {
								isMatched = true;
							}

						}

					}

					else if ("Overall".equalsIgnoreCase(disc.getDiscountType())) {
						isMatched = true;
						if (isValueChanged)
							isApprovalRequired = true;
//					} else {
//						for (String item : disc.getLineItems()) {
//							if (item.equalsIgnoreCase(newMapped)) {
//								isMatched = true;
//								if (isValueChanged)
//									isApprovalRequired = true;
//								break;
//							}
//						}
//					}
					} else if (disc.getLineItems() != null && !disc.getLineItems().isEmpty()) {
						for (String item : disc.getLineItems()) {
							if (item != null && item.equalsIgnoreCase(newMapped)) {
								isMatched = true;
								if (isValueChanged)
									isApprovalRequired = true;
								break;
							}
						}
					}

					if (isMatched) {
						InvoiceDiscount newDisc = new InvoiceDiscount();
						BeanUtils.copyProperties(disc, newDisc);
						newDisc.setId(null);
						newDisc.setInvoiceItemId(det.getInvoiceItemId());
						String applicableValue = disc.getIsApplicable();
						if (applicableValue == null || applicableValue.trim().isEmpty()) {
							applicableValue = "No";
						}
						newDisc.setIsApplicable(applicableValue);

						BigDecimal discAmt = BigDecimal.ZERO;
						if (disc.getDiscountPercentage() != null) {
							discAmt = totalBasic.multiply(BigDecimal.valueOf(disc.getDiscountPercentage()))
									.divide(BigDecimal.valueOf(100));
						} else if (disc.getDiscountPerMt() != null) {
							discAmt = BigDecimal.valueOf(disc.getDiscountPerMt()).multiply(qtyInMt);
						}

						totalDiscount = totalDiscount.add(discAmt);
						newDisc.setDiscountAmount(discAmt.doubleValue());
						invoiceDiscountRepo.save(newDisc);
					}
				}

				if (totalBasic.compareTo(totalDiscount) < 0) {
					throw new RuntimeException(
							"Total Amount Cannot be less than Discount Amount : " + totalDiscount.doubleValue());
				}

				// Recalculate values
				BigDecimal finalAmount = totalBasic.subtract(totalDiscount);

				BigDecimal CashDiscountAmt = finalAmount.multiply(cashDiscountPerc);

				totalCashDiscountAmount = totalCashDiscountAmount.add(CashDiscountAmt);

				finalAmount = finalAmount.subtract(CashDiscountAmt);

				BigDecimal gstPct = BigDecimal.ZERO;
				BigDecimal gst = BigDecimal.ZERO;

				if (voucherType.isPresent()) {
					if (voucherType.get().getIgstPercentage() != null) {
						gstPct = voucherType.get().getIgstPercentage();
						gst = finalAmount.multiply(gstPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
						det.setIgst(gst.doubleValue());
						det.setGst(gstPct.doubleValue());
					} else {
						BigDecimal cgst = voucherType.get().getCgstPercentage() != null
								? voucherType.get().getCgstPercentage()
								: BigDecimal.ZERO;
						BigDecimal sgst = voucherType.get().getSgstPercentage() != null
								? voucherType.get().getSgstPercentage()
								: BigDecimal.ZERO;
						gstPct = cgst.add(sgst);
						gst = finalAmount.multiply(gstPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
						det.setCgst(gst.divide(BigDecimal.valueOf(2)).doubleValue());
						det.setSgst(gst.divide(BigDecimal.valueOf(2)).doubleValue());
						det.setGst(gstPct.doubleValue());
					}
					if (voucherType.get().getHsnCode() != null && !voucherType.get().getHsnCode().isEmpty()) {
						det.setHsncode(voucherType.get().getHsnCode());
					}
				}

				BigDecimal net = finalAmount.add(gst);
				if (updatedHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
					if (updatedHdr.getProductType().equalsIgnoreCase("Scrape"))
						det.setUom(det.getUom());
					else
						det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
				} else {
					det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
				}
				det.setTotalAmt(finalAmount.doubleValue());
				det.setDealerDiscount(totalDiscount.doubleValue());
				det.setNetAmt(net.doubleValue());

				invoiceDetailsRepo.save(det);
			}

			// ========================================
			// 5?? APPROVAL REBUILD LOGIC
			// ========================================
			existing.setApprovalRequired(isApprovalRequired);

			if (isApprovalRequired) {
				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("InvoiceProcess",
						updatedHdr.getInvoiceId());
				if (approvalHist.isEmpty()) {
					String apporoval = "InvoiceProcess";

					Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
					if (approvalProcess.isPresent()) {

						int i = 0;
						if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
							ApprovalsHistory approvalHistory = new ApprovalsHistory();
							approvalHistory.setAppType(approvalProcess.get().getProcessName());
							approvalHistory.setId(updatedHdr.getInvoiceId());
							approvalHistory.setAuthorityId(0);
							approvalHistory.setShowApproval(0);
							approvalHistory.setIsApproved(1);
							approvalHistory.setApprovedBy(updatedHdr.getCreatedBy());

							approvalsHisRepo.save(approvalHistory);
						}
						List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
						Collections.sort(authorities);
						for (ApprovalAuthorities authority : authorities) {
							ApprovalsHistory approvalHistory = new ApprovalsHistory();
							approvalHistory.setAppType(approvalProcess.get().getProcessName());
							approvalHistory.setId(updatedHdr.getInvoiceId());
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
				} else {
					for (int i = 0; i < approvalHist.size(); i++) {
						ApprovalsHistory h = approvalHist.get(i);
						if (i == 0) {
							h.setApprovedBy(updatedHdr.getCreatedBy());
							h.setUpdatedOn(LocalDateTime.now());
							h.setApproverRemarks("NA");
							h.setIsApproved(1);
							h.setIsCancelled(0);
							h.setShowApproval(i == 1 ? 1 : 0);
						} else {
							h.setApprovedBy(0);
							h.setApproverRemarks("");
							h.setIsApproved(0);
							h.setIsCancelled(0);
							h.setShowApproval(i == 1 ? 1 : 0);
						}
						approvalsHisRepo.save(h);
					}
				}
			} else if (!isApprovalRequired && existing.getStatusId() != 10) {
				existing.setStatusId(40L);
			}

			BigDecimal totalCgst = BigDecimal.ZERO;

			BigDecimal totalSgst = BigDecimal.ZERO;

			BigDecimal totalIgst = BigDecimal.ZERO;

			BigDecimal totalAmt = existing.getInvoiceDetails().stream()
					.map(d -> d.getTotalAmt() == null ? BigDecimal.ZERO : BigDecimal.valueOf(d.getTotalAmt()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);

			BigDecimal netAmt = BigDecimal.ZERO;

			BigDecimal insuranceAmt = existing.getInsuranceAmount() == null ? BigDecimal.ZERO
					: existing.getInsuranceAmount();

			BigDecimal freightAmt = existing.getFreightAmount() == null ? BigDecimal.ZERO : existing.getFreightAmount();
			BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));

			totalAmt = totalAmt.add(insuranceValue).add(freightAmt);
			existing.setTotalAmt(totalAmt);

			if (voucherType.isPresent()) {
				if (voucherType.get().getIgstPercentage() != null) {
					totalIgst = totalAmt.multiply(voucherType.get().getIgstPercentage()).divide(BigDecimal.valueOf(100),
							2, RoundingMode.DOWN);
					existing.setIgst(totalIgst);
				} else {
					BigDecimal cgst = voucherType.get().getCgstPercentage() != null
							? voucherType.get().getCgstPercentage()
							: BigDecimal.ZERO;
					BigDecimal sgst = voucherType.get().getSgstPercentage() != null
							? voucherType.get().getSgstPercentage()
							: BigDecimal.ZERO;
//					totalCgst = totalAmt.multiply(cgst.add(sgst)).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//					existing.setCgst(totalCgst);
//					totalSgst = totalAmt.multiply(cgst.add(sgst)).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//					existing.setSgst(totalSgst);
					BigDecimal hundred = BigDecimal.valueOf(100);

					BigDecimal cgstPercent = cgst;
					BigDecimal sgstPercent = sgst;

					totalCgst = totalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					totalSgst = totalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					existing.setCgst(totalCgst);
					existing.setSgst(totalSgst);

				}
			}
			netAmt = netAmt.add(totalAmt).add(totalIgst).add(totalSgst).add(totalCgst);

//			if (updatedHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//				BigDecimal taxValue = netAmt.multiply(new BigDecimal("0.01"));
//				existing.setTcs(taxValue);
//				netAmt = netAmt.add(taxValue);
//			}
			if (updatedHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")
					&& "Scrape".equalsIgnoreCase(updatedHdr.getProductType())) {
				BigDecimal tcsPercentage = updatedHdr.getTcsPercentage() == null ? BigDecimal.ZERO
						: updatedHdr.getTcsPercentage();
				BigDecimal taxValue = netAmt.multiply(tcsPercentage.divide(BigDecimal.valueOf(100)));
				existing.setTcsPercentage(tcsPercentage);
				existing.setTcs(taxValue);
				netAmt = netAmt.add(taxValue);
			}
			existing.setNetAmt(netAmt);
			existing.setCashDiscount(totalCashDiscountAmount);
			existing.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
			existing = invoiceHdrRepo.save(existing);

			// ===== STEP: UPDATE CO HDR INVOICE COMPLETION STATUS =====

			// Collect all affected CO HDR IDs from invoice
			if (existing.getInvoiceType().equalsIgnoreCase("Order Invoice")) {
				Set<Long> coHdrIds = new HashSet<>();

				for (InvoiceDetail det : existing.getInvoiceDetails()) {
					if (det.getRowId() != null) {
						CoDetail cd = coDetailRepo.findById(det.getRowId()).orElse(null);
						if (cd != null && cd.getCoHdr() != null) {
							coHdrIds.add(cd.getCoHdr().getRowId());
						}
					}
				}

				// Process EACH CO HDR independently
				for (Long coHdrId : coHdrIds) {

					CoHdr coHdr = coHdrRepo.findById(coHdrId)
							.orElseThrow(() -> new RuntimeException("CO Header not found: " + coHdrId));

					boolean allClosed = coHdr.getCoDetails().stream()
							.allMatch(d -> "Closed".equalsIgnoreCase(d.getStatus()));

					if (allClosed)
						coHdr.setInvoiceStatus("Closed");
					else {
						coHdr.setInvoiceStatus("Open");
					}

					coHdrRepo.save(coHdr);
				}
			}

			boolean companyChanged = oldCompanyId != newCompanyId;

			if (companyChanged) {

				if (oldCompanyId == 1 && newCompanyId == 2) {
					// ================== 1. PREPARE CLONE HEADER ==================

					InvoiceHdr clone = new InvoiceHdr();

					BeanUtils.copyProperties(existing, clone, "invoiceId", "invoiceDetails", "invoiceDiscount",
							"company", "dealers", "customers", "productGroupMaster", "invoiceStatusMaster", "company",
							"companyId", "companyLocation", "invoiceNo", "statusId");

					clone.setInvoiceId(null);
					clone.setCompanyId(1); // Sripathi
					clone.setInvoiceDate(existing.getInvoiceDate());
					String invoiceNoForClone = orderSequenceService.getNextInvoiceNo(LocalDate.now(),
							clone.getCompanyId(), existing.getProductCategoryId(), existing.getUnit(),
							existing.getIsNoteBook());
					clone.setInvoiceNo(invoiceNoForClone);
					Optional<InvoiceCompanyMaster> companyMas = invoiceCompanyRepo.findById(clone.getCompanyId());
					if (companyMas.isPresent())
						clone.setCompanyLocation(companyMas.get().getCompanyAddress());
					clone.setApprovalRequired(false);
					// Manually Updating Voucher Type & Sales Ledger
////					clone.setVoucherTypeId(3l);
//					Long VoucherTypeId = "PM 4".equalsIgnoreCase(clone.getUnit()) ? 41L : 210L;
//					clone.setVoucherTypeId(VoucherTypeId);
////					clone.setVoucherType("Sales - GST");
//					Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo
//							.findById(clone.getVoucherTypeId());
//					if (manageUnitLedger.isPresent()) {
//						clone.setVoucherId(manageUnitLedger.get().getVoucherId());
//					}
					// Manually Setting Voucher Type & Sales Ledger
					List<VoucherTypeMaster> voucherTypeMaster = voucherTypeMasterRepo.findByUnit(clone.getUnit());
					Long VoucherId = "PM 4".equalsIgnoreCase(clone.getUnit()) ? 41L : 210L;// NEED TO REWRITE
					if (voucherTypeMaster.size() > 0) {
						VoucherId = voucherTypeMaster.get(0).getId();
					}
					clone.setVoucherId(VoucherId);
					Long VoucherTypeId = getVoucherTypeIdByUnit(clone.getUnit());
					clone.setVoucherTypeId(VoucherTypeId);
					Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo
							.findById(clone.getVoucherTypeId());
					clone.setStatusId(40L);
					clone.setCloneInvoiceId(existing.getInvoiceId());

					BigDecimal totalCDAmountForClone = BigDecimal.ZERO;

					// ================== 2. FIND CUSTOMER & TAX MODE ==================

					Optional<InvoiceCompanyMaster> companyOpt = invoiceCompanyRepo.findById(2);

					CustomerMaster cloneCustomer = null;

					if (companyOpt.isPresent()) {
						String gstNo = companyOpt.get().getGst();
						List<CustomerMaster> customers = customerRepository.findByCustomerGst(gstNo);

						if (!customers.isEmpty()) {
							cloneCustomer = customers.get(0);
							clone.setDealerDirectCustomer(cloneCustomer.getId());
//							clone.setDeliveryAddress1(cloneCustomer.getCustomerAddress());
							clone.setBillToAddr(cloneCustomer.getCustomerAddress());
							clone.setCustomer(existing.getCustomer());
						}
					}

					clone.setBillTo("Customer");
					InvoiceHdr cloneSaved = invoiceHdrRepo.save(clone);

					ProductGroupMaster group = productGroupMasterRepo.findById(cloneSaved.getProductCategoryId())
							.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));
					Double cloneInvoiceDiscount = group.getCloneInvoiceDiscount() == null ? 0.0
							: group.getCloneInvoiceDiscount();

					// ================== 3. CLONE DETAILS (PRICE - 500) ==================

					Map<Long, Long> itemMap = new HashMap<>();
					Map<Long, InvoiceDetail> newDetailsById = new HashMap<>();
					List<InvoiceDetail> clonedDetails = new ArrayList<>();

					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {

						InvoiceDetail newDet = new InvoiceDetail();
						BeanUtils.copyProperties(oldDet, newDet, "invoiceItemId", "invoiceHdr");

						newDet.setInvoiceItemId(null);
						newDet.setInvoiceHdr(cloneSaved);

						double originalPrice = oldDet.getStdPrice() != null ? oldDet.getStdPrice() : 0.0;
						double clonePrice = Math.max(0, originalPrice - cloneInvoiceDiscount);
						if (clonePrice <= 0)
							throw new RuntimeException("Clone Price Cannot Be Less Than Or Equal To Zero");
						newDet.setStdPrice(clonePrice);

						InvoiceDetail savedDet = invoiceDetailsRepo.save(newDet);

						itemMap.put(oldDet.getInvoiceItemId(), savedDet.getInvoiceItemId());
						newDetailsById.put(savedDet.getInvoiceItemId(), savedDet);
						clonedDetails.add(savedDet);
					}

					// ================== 4. CLONE DISCOUNTS ==================

					Map<Long, BigDecimal> totalDiscountPerItem = new HashMap<>();

					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {

						Long newItemId = itemMap.get(oldDet.getInvoiceItemId());
						if (newItemId == null)
							continue;

						List<InvoiceDiscount> discounts = invoiceDiscountRepo
								.findByInvoiceItemId(oldDet.getInvoiceItemId());

						if (discounts.size() > 0) {
							InvoiceDetail newDet = newDetailsById.get(newItemId);
							BigDecimal qty = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
									? newDet.getReelWeight() != null
											? newDet.getReelWeight().divide(new BigDecimal("1000"))
											: BigDecimal.ZERO
									: newDet.getLoadedWeight() != null
											? newDet.getLoadedWeight().divide(new BigDecimal("1000"))
											: BigDecimal.ZERO;

							BigDecimal qtyInKg = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
									? newDet.getReelWeight() != null ? newDet.getReelWeight() : BigDecimal.ZERO
									: newDet.getLoadedWeight() != null ? newDet.getLoadedWeight() : BigDecimal.ZERO;

							BigDecimal basic = BigDecimal.valueOf(newDet.getStdPrice()).divide(BigDecimal.valueOf(1000))
									.multiply(qtyInKg);

							for (InvoiceDiscount oldDisc : discounts) {

								InvoiceDiscount newDisc = new InvoiceDiscount();
								BeanUtils.copyProperties(oldDisc, newDisc, "id");
								newDisc.setId(null);
								newDisc.setInvoiceItemId(newItemId);

								BigDecimal discountAmt = BigDecimal.ZERO;

								if (oldDisc.getDiscountPercentage() != null && oldDisc.getDiscountPercentage() > 0) {
									discountAmt = basic.multiply(BigDecimal.valueOf(oldDisc.getDiscountPercentage()))
											.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
								} else if (oldDisc.getDiscountPerMt() != null && oldDisc.getDiscountPerMt() > 0) {
									discountAmt = BigDecimal.valueOf(oldDisc.getDiscountPerMt()).multiply(qty);
								}

								newDisc.setDiscountAmount(discountAmt.doubleValue());
								invoiceDiscountRepo.save(newDisc);

								totalDiscountPerItem.merge(newItemId, discountAmt, BigDecimal::add);
							}
						}
					}

					BigDecimal gstPerc = BigDecimal.ZERO;
					if (manageUnitLedger.isPresent()) {
						gstPerc = manageUnitLedger.get().getCgstPercentage();
					} else {
						gstPerc = BigDecimal.valueOf(9);
					}

					// ================== 5. RECALCULATE GST & TOTAL ==================

					for (InvoiceDetail det : clonedDetails) {

						BigDecimal qty = BigDecimal.ZERO;
						BigDecimal stdPrice = BigDecimal.ZERO;
						if (existing.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
							qty = det.getQuantity();
							stdPrice = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice())
									: BigDecimal.ZERO;
						} else {

							qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
									? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
									: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;
							stdPrice = BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000));
						}
						BigDecimal basic = stdPrice.multiply(qty);

						BigDecimal discount = totalDiscountPerItem.getOrDefault(det.getInvoiceItemId(),
								BigDecimal.ZERO);

						BigDecimal finalAmt = basic.subtract(discount);

						BigDecimal cashDiscountForClone = finalAmt.multiply(cashDiscountPerc);

						totalCDAmountForClone = totalCDAmountForClone.add(cashDiscountForClone);

						finalAmt = finalAmt.subtract(cashDiscountForClone);

						if (finalAmt.compareTo(BigDecimal.ZERO) < 0)
							finalAmt = BigDecimal.ZERO;

						BigDecimal gstAmt = BigDecimal.ZERO;

						BigDecimal hundred = BigDecimal.valueOf(100);

						BigDecimal cgstPercent = gstPerc;
						BigDecimal sgstPercent = gstPerc;

						totalCgst = finalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

						totalSgst = finalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

						gstAmt = gstAmt.add(totalCgst).add(totalSgst);
						det.setCgst(totalCgst.doubleValue());
						det.setSgst(totalSgst.doubleValue());
						det.setIgst(null);

						det.setDealerDiscount(discount.doubleValue());
						det.setTotalAmt(finalAmt.doubleValue());
						det.setNetAmt(finalAmt.add(gstAmt).doubleValue());

						invoiceDetailsRepo.save(det);
					}

					// ================== 6. UPDATE CLONE HEADER TOTALS ==================

					BigDecimal totalCgstForClone = BigDecimal.ZERO;
					BigDecimal totalSgstForClone = BigDecimal.ZERO;
					BigDecimal totalAmtForClone = BigDecimal.ZERO;
					BigDecimal netAmtForClone = BigDecimal.ZERO;

					for (InvoiceDetail d : clonedDetails) {
						totalAmtForClone = totalAmtForClone
								.add(d.getTotalAmt() == null ? BigDecimal.ZERO : BigDecimal.valueOf(d.getTotalAmt()));
					}

					BigDecimal insuranceAmtForClone = existing.getInsuranceAmount() == null ? BigDecimal.ZERO
							: existing.getInsuranceAmount().divide(new BigDecimal("100"));

					cloneSaved.setInsuranceAmount(
							existing.getInsuranceAmount() == null ? BigDecimal.ZERO : existing.getInsuranceAmount());

					BigDecimal freightAmtForClone = existing.getFreightAmount() == null ? BigDecimal.ZERO
							: existing.getFreightAmount();
					cloneSaved.setFreightAmount(freightAmtForClone);

					BigDecimal insuranceValueForClonet = totalAmtForClone.multiply(insuranceAmtForClone);

					totalAmtForClone = totalAmtForClone.add(insuranceValueForClonet).add(freightAmtForClone);
					cloneSaved.setTotalAmt(totalAmtForClone);

					cloneSaved.setIgst(null);

					BigDecimal cgst = gstPerc;
					BigDecimal sgst = gstPerc;
					BigDecimal hundred = BigDecimal.valueOf(100);

					BigDecimal cgstPercent = cgst;
					BigDecimal sgstPercent = sgst;

					totalCgstForClone = totalAmtForClone.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					totalSgstForClone = totalAmtForClone.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					cloneSaved.setCgst(totalCgstForClone);
					cloneSaved.setSgst(totalSgstForClone);

					netAmtForClone = netAmtForClone.add(totalAmtForClone).add(totalCgstForClone).add(totalSgstForClone);

					cloneSaved.setNetAmt(netAmtForClone);
					cloneSaved.setCashDiscount(totalCDAmountForClone);
					cloneSaved.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
					cloneSaved.setStatusId(40L);

					invoiceHdrRepo.save(cloneSaved);

				} else if (oldCompanyId == 2 && newCompanyId == 1) {
					// -- Company 2 ? 1 : CANCEL CLONE + REDUCE COUNTER -----

					Long cloneId = existing.getInvoiceId();
					if (cloneId != null) {

						List<InvoiceHdr> cloneInvoices = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(cloneId, 40L);

						if (cloneInvoices != null && cloneInvoices.size() > 0) {
							InvoiceHdr cloneInvoice = cloneInvoices.get(0); // Cancel the clone
							cloneInvoice.setStatusId(50L); // Cancelled  adjust to your status code
							cloneInvoice.setCancelledDate(LocalDate.now());
							cloneInvoice.setCancelledBy(SecurityUtils.getCurrentUser().getUsername());
							cloneInvoice.setCancelRemarks("Company Changed");
							invoiceHdrRepo.save(cloneInvoice);

							// Reduce counter ONLY if this was the last invoice
//							reduceSequenceIfLast(cloneInvoice, cloneInvoice.getProductCategoryId());
						}
					}
				}
			} else {
				// ================== COMPANY NOT CHANGED  UPDATE CLONE IF EXISTS
				// ==================

				// Find active clone linked to this invoice
				List<InvoiceHdr> cloneInvoices = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(existing.getInvoiceId(),
						40L);

				if (cloneInvoices != null && !cloneInvoices.isEmpty()) {

					InvoiceHdr cloneSaved = cloneInvoices.get(0);

					// -- 1. Update clone header fields (mirror the original) ------
					cloneSaved.setInvoiceDate(existing.getInvoiceDate());
					cloneSaved.setEffectiveInvoiceDate(existing.getEffectiveInvoiceDate());
					cloneSaved.setFreightAmount(existing.getFreightAmount());
					cloneSaved.setInsuranceAmount(existing.getInsuranceAmount());
					cloneSaved.setInsurance(existing.getInsurance());
					cloneSaved.setInsuranceNo(existing.getInsuranceNo());
					cloneSaved.setVehicleNo(existing.getVehicleNo());
					cloneSaved.setPaymentTerms(existing.getPaymentTerms());
					cloneSaved.setFscCertificateNo(existing.getFscCertificateNo());
					cloneSaved.setDeliveryAddress(existing.getDeliveryAddress());
					cloneSaved.setDeliveryAddress1(existing.getDeliveryAddress1());
					cloneSaved.setDispatchDeliveryAddress(existing.getDispatchDeliveryAddress());

					cloneSaved.setReasonForApproval(existing.getReasonForApproval());
					cloneSaved.setUnit(existing.getUnit());
//					cloneSaved.setDealerDirectCustomer(existing.getDealerDirectCustomer());
//					cloneSaved.setCustomer(existing.getCustomer());
//					cloneSaved.setVoucherType(existing.getVoucherType());
					cloneSaved.setApprovalRequired(false);
					// Manually Updating Voucher Type & Sales Ledger
//					cloneSaved.setVoucherTypeId(3l);
//					Long VoucherTypeId = "PM 4".equalsIgnoreCase(cloneSaved.getUnit()) ? 41L : 210L;
//					cloneSaved.setVoucherTypeId(VoucherTypeId);
////					cloneSaved.setVoucherType("Sales - GST");
//					Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo
//							.findById(cloneSaved.getVoucherTypeId());
//					if (manageUnitLedger.isPresent()) {
//						cloneSaved.setVoucherId(manageUnitLedger.get().getVoucherId());
//					}
					// Manually Setting Voucher Type & Sales Ledger
					List<VoucherTypeMaster> voucherTypeMaster = voucherTypeMasterRepo.findByUnit(cloneSaved.getUnit());
					Long VoucherId = "PM 4".equalsIgnoreCase(cloneSaved.getUnit()) ? 41L : 210L;
					if (voucherTypeMaster.size() > 0) {
						VoucherId = voucherTypeMaster.get(0).getId();
					}
					cloneSaved.setVoucherId(VoucherId);
					Long VoucherTypeId = getVoucherTypeIdByUnit(cloneSaved.getUnit());
					cloneSaved.setVoucherTypeId(VoucherTypeId);
					Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo
							.findById(cloneSaved.getVoucherTypeId());
					cloneSaved.setStatusId(40L);

					// ================== 2. FIND CUSTOMER & TAX MODE ==================

					Optional<InvoiceCompanyMaster> companyOpt = invoiceCompanyRepo.findById(2);

					CustomerMaster cloneCustomer = null;

					if (companyOpt.isPresent()) {
						String gstNo = companyOpt.get().getGst();
						List<CustomerMaster> customers = customerRepository.findByCustomerGst(gstNo);

						if (!customers.isEmpty()) {
							cloneCustomer = customers.get(0);
							cloneSaved.setDealerDirectCustomer(cloneCustomer.getId());
//							clone.setDeliveryAddress1(cloneCustomer.getCustomerAddress());
							cloneSaved.setBillToAddr(cloneCustomer.getCustomerAddress());
							cloneSaved.setCustomer(existing.getCustomer());
						}
					}

					cloneSaved.setBillTo("Customer");

					if (cloneSaved.getInvoiceNo() == null || cloneSaved.getInvoiceNo().isEmpty()) {
						String invoiceNo = orderSequenceService.getNextInvoiceNo(LocalDate.now(),
								cloneSaved.getCompanyId(), existing.getProductCategoryId(), existing.getUnit(),
								existing.getIsNoteBook());
						cloneSaved.setInvoiceNo(invoiceNo);
					}
					invoiceHdrRepo.save(cloneSaved);
					ProductGroupMaster group = productGroupMasterRepo.findById(cloneSaved.getProductCategoryId())
							.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));
					Double cloneInvoiceDiscount = group.getCloneInvoiceDiscount() == null ? 0.0
							: group.getCloneInvoiceDiscount();

//					// -- 2. Sync clone line items ----------------------------------
//
//					// Delete old clone details + discounts
//					List<InvoiceDetail> oldCloneDetails = cloneSaved.getInvoiceDetails();
//					if (oldCloneDetails != null && !oldCloneDetails.isEmpty()) {
//						Set<Long> oldCloneItemIds = oldCloneDetails.stream().map(InvoiceDetail::getInvoiceItemId)
//								.filter(Objects::nonNull).collect(Collectors.toSet());
//						invoiceDiscountRepo.deleteByInvoiceItemIdIn(oldCloneItemIds);
//						invoiceDetailsRepo.deleteAll(oldCloneDetails);
//					}
					List<InvoiceDetail> oldDetails = invoiceDetailsRepo
							.findByInvoiceHdr_InvoiceId(cloneSaved.getInvoiceId());

					if (!oldDetails.isEmpty()) {

						Set<Long> ids = oldDetails.stream().map(InvoiceDetail::getInvoiceItemId)
								.filter(Objects::nonNull).collect(Collectors.toSet());

						invoiceDiscountRepo.deleteByInvoiceItemIdIn(ids);

						invoiceDetailsRepo.deleteAll(oldDetails); // ? safer

						invoiceDetailsRepo.flush();
					}

					// clear persistence context references
					cloneSaved.getInvoiceDetails().clear();

					// Re-clone details from updated original (price - 500)
					Map<Long, Long> itemMap = new HashMap<>();
					Map<Long, InvoiceDetail> newDetailsById = new HashMap<>();
					List<InvoiceDetail> clonedDetails = new ArrayList<>();
					BigDecimal totalCDAmountForClone = BigDecimal.ZERO;

					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {

						InvoiceDetail newDet = new InvoiceDetail();
						BeanUtils.copyProperties(oldDet, newDet, "invoiceItemId", "invoiceHdr");

						newDet.setInvoiceItemId(null);
						newDet.setInvoiceHdr(cloneSaved);

						double originalPrice = oldDet.getStdPrice() != null ? oldDet.getStdPrice() : 0.0;
						double clonePrice = Math.max(0, originalPrice - cloneInvoiceDiscount);
						if (clonePrice <= 0)
							throw new RuntimeException("Clone Price Cannot Be Less Than Or Equal To Zero");
						newDet.setStdPrice(clonePrice);

						InvoiceDetail savedDet = invoiceDetailsRepo.save(newDet);

						itemMap.put(oldDet.getInvoiceItemId(), savedDet.getInvoiceItemId());
						newDetailsById.put(savedDet.getInvoiceItemId(), savedDet);
						clonedDetails.add(savedDet);
					}

					// -- 3. Re-clone discounts -------------------------------------

					Map<Long, BigDecimal> totalDiscountPerItem = new HashMap<>();

					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {

						Long newItemId = itemMap.get(oldDet.getInvoiceItemId());
						if (newItemId == null)
							continue;

						List<InvoiceDiscount> discounts = invoiceDiscountRepo
								.findByInvoiceItemId(oldDet.getInvoiceItemId());

						if (!discounts.isEmpty()) {

							InvoiceDetail newDet = newDetailsById.get(newItemId);

							BigDecimal qty = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
									? newDet.getReelWeight() != null
											? newDet.getReelWeight().divide(new BigDecimal("1000"))
											: BigDecimal.ZERO
									: newDet.getLoadedWeight() != null
											? newDet.getLoadedWeight().divide(new BigDecimal("1000"))
											: BigDecimal.ZERO;

							BigDecimal qtyInKg = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
									? newDet.getReelWeight() != null ? newDet.getReelWeight() : BigDecimal.ZERO
									: newDet.getLoadedWeight() != null ? newDet.getLoadedWeight() : BigDecimal.ZERO;

							BigDecimal basic = BigDecimal.valueOf(newDet.getStdPrice()).divide(BigDecimal.valueOf(1000))
									.multiply(qtyInKg);

							for (InvoiceDiscount oldDisc : discounts) {

								InvoiceDiscount newDisc = new InvoiceDiscount();
								BeanUtils.copyProperties(oldDisc, newDisc, "id");
								newDisc.setId(null);
								newDisc.setInvoiceItemId(newItemId);

								BigDecimal discountAmt = BigDecimal.ZERO;
								if (oldDisc.getDiscountPercentage() != null && oldDisc.getDiscountPercentage() > 0) {
									discountAmt = basic.multiply(BigDecimal.valueOf(oldDisc.getDiscountPercentage()))
											.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
								} else if (oldDisc.getDiscountPerMt() != null && oldDisc.getDiscountPerMt() > 0) {
									discountAmt = BigDecimal.valueOf(oldDisc.getDiscountPerMt()).multiply(qty);
								}

								newDisc.setDiscountAmount(discountAmt.doubleValue());
								invoiceDiscountRepo.save(newDisc);

								totalDiscountPerItem.merge(newItemId, discountAmt, BigDecimal::add);
							}
						}
					}

					// -- 4. Recalculate GST & amounts for clone details ------------

					BigDecimal totalCgstForClone = BigDecimal.ZERO;
					BigDecimal totalSgstForClone = BigDecimal.ZERO;
					BigDecimal totalAmtForClone = BigDecimal.ZERO;
					BigDecimal netAmtForClone = BigDecimal.ZERO;

					BigDecimal gstPerc = BigDecimal.ZERO;
					if (manageUnitLedger.isPresent()) {
						gstPerc = manageUnitLedger.get().getCgstPercentage();
					} else {
						gstPerc = BigDecimal.valueOf(9);
					}

					for (InvoiceDetail det : clonedDetails) {

						BigDecimal qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
								? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
								: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;

						BigDecimal stdPrice = BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000));

						BigDecimal basic = stdPrice.multiply(qty);
						BigDecimal discount = totalDiscountPerItem.getOrDefault(det.getInvoiceItemId(),
								BigDecimal.ZERO);
						BigDecimal finalAmt = basic.subtract(discount);

						BigDecimal cashDiscountForClone = finalAmt.multiply(cashDiscountPerc);
						totalCDAmountForClone = totalCDAmountForClone.add(cashDiscountForClone);
						finalAmt = finalAmt.subtract(cashDiscountForClone);

						if (finalAmt.compareTo(BigDecimal.ZERO) < 0)
							finalAmt = BigDecimal.ZERO;

						BigDecimal hundred = BigDecimal.valueOf(100);
						BigDecimal cgstPercent = gstPerc;
						BigDecimal sgstPercent = gstPerc;

						BigDecimal detCgst = finalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
						BigDecimal detSgst = finalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

						det.setCgst(detCgst.doubleValue());
						det.setSgst(detSgst.doubleValue());
						det.setIgst(null);
						det.setDealerDiscount(discount.doubleValue());
						det.setTotalAmt(finalAmt.doubleValue());
						det.setNetAmt(finalAmt.add(detCgst).add(detSgst).doubleValue());

						invoiceDetailsRepo.save(det);

						totalAmtForClone = totalAmtForClone.add(finalAmt);
					}

					// -- 5. Update clone header totals -----------------------------

					BigDecimal insuranceAmtForClone = existing.getInsuranceAmount() == null ? BigDecimal.ZERO
							: existing.getInsuranceAmount().divide(new BigDecimal("100"));
					BigDecimal freightAmtForClone = existing.getFreightAmount() == null ? BigDecimal.ZERO
							: existing.getFreightAmount();

					BigDecimal insuranceValueForClone = totalAmtForClone.multiply(insuranceAmtForClone);
					totalAmtForClone = totalAmtForClone.add(insuranceValueForClone).add(freightAmtForClone);

					BigDecimal hundred = BigDecimal.valueOf(100);
					BigDecimal cgstPercent = gstPerc;
					BigDecimal sgstPercent = gstPerc;

					totalCgstForClone = totalAmtForClone.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
					totalSgstForClone = totalAmtForClone.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);

					netAmtForClone = totalAmtForClone.add(totalCgstForClone).add(totalSgstForClone);

					cloneSaved.setTotalAmt(totalAmtForClone);
					cloneSaved.setCgst(totalCgstForClone);
					cloneSaved.setSgst(totalSgstForClone);
					cloneSaved.setIgst(null);
					cloneSaved.setNetAmt(netAmtForClone);
					cloneSaved.setCashDiscount(totalCDAmountForClone);
					cloneSaved.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
					cloneSaved.setFreightAmount(freightAmtForClone);
					cloneSaved.setInsuranceAmount(existing.getInsuranceAmount());
					cloneSaved.setStatusId(40L);

					invoiceHdrRepo.save(cloneSaved);
				}
				// No clone exists  nothing extra to do
			}
			// ========================================
			// 6?? RETURN UPDATED INVOICE
			// ========================================
//			return invoiceHdrRepo.findById(updatedHdr.getInvoiceId())
//					.orElseThrow(() -> new RuntimeException("Invoice not found"));
			InvoiceHdr result = invoiceHdrRepo.findById(updatedHdr.getInvoiceId())
					.orElseThrow(() -> new RuntimeException("Invoice not found"));

			List<Long> itemIds = result.getInvoiceDetails().stream().map(InvoiceDetail::getInvoiceItemId)
					.filter(Objects::nonNull).collect(Collectors.toList());

			if (!itemIds.isEmpty()) {
				result.setInvoiceDiscount(invoiceDiscountRepo.findByInvoiceItemIdIn(itemIds));
			}

			return result;
		} catch (

		Exception e) {
			e.printStackTrace(); // ?? THIS WILL SHOW THE REAL LINE
			System.out.println("Exception type = " + e.getClass().getName());
			throw e;
		}
	}

	private void syncDispatchOrderDetailsAndHdr(InvoiceHdr savedHdr, InvoiceHdr sourceHdr) {
		try {
			Long hdrId = sourceHdr.getDispatchOrderHdrId() != null ? sourceHdr.getDispatchOrderHdrId()
					: (sourceHdr.getDoHdrId() != null ? sourceHdr.getDoHdrId()
							: (savedHdr.getDispatchOrderHdrId() != null ? savedHdr.getDispatchOrderHdrId()
									: savedHdr.getDoHdrId()));

			boolean hasDetailId = savedHdr.getInvoiceDetails() != null
					&& savedHdr.getInvoiceDetails().stream().anyMatch(d -> d.getDispatchOrderDetailsId() != null);

			if (hdrId == null && !hasDetailId) {
				return;
			}

			Set<Long> targetHdrIds = new HashSet<>();
			if (hdrId != null) {
				targetHdrIds.add(hdrId);
			}

			if (savedHdr.getInvoiceDetails() != null) {
				for (InvoiceDetail det : savedHdr.getInvoiceDetails()) {
					Long detId = det.getDispatchOrderDetailsId() != null ? det.getDispatchOrderDetailsId() : null;

					if (detId == null) {
						continue;
					}

					DispatchOrderDetails doDet = dispatchOrderDetailsRepo.findById(detId)
							.orElseThrow(() -> new RuntimeException("DispatchOrderDetails not found: " + detId));

					if (doDet.getDispatchOrderHdr() != null
							&& doDet.getDispatchOrderHdr().getDispatchOrderHdrId() != null) {
						targetHdrIds.add(doDet.getDispatchOrderHdr().getDispatchOrderHdrId());
					}

					BigDecimal orderedQty = doDet.getQuantity() != null ? doDet.getQuantity() : BigDecimal.ZERO;
					BigDecimal existingInvQty = doDet.getInvoicedQty() != null ? doDet.getInvoicedQty()
							: BigDecimal.ZERO;
					BigDecimal itemInvQty = det.getInvoicedQty() != null ? det.getInvoicedQty() : BigDecimal.ZERO;

					BigDecimal newInvQty = existingInvQty.add(itemInvQty);
					BigDecimal newBalQty = orderedQty.subtract(newInvQty);
					if (newBalQty.compareTo(BigDecimal.ZERO) < 0) {
						newBalQty = BigDecimal.ZERO;
					}

					doDet.setInvoicedQty(newInvQty);
					doDet.setBalanceQty(newBalQty);
					dispatchOrderDetailsRepo.save(doDet);
				}
			}

			for (Long dispatchHdrId : targetHdrIds) {
				DispatchOrderHdr doHdr = dispatchOrderHdrRepo.findById(dispatchHdrId)
						.orElseThrow(() -> new RuntimeException("DispatchOrderHdr not found: " + dispatchHdrId));

				if (savedHdr.getInvoiceNo() != null && !savedHdr.getInvoiceNo().trim().isEmpty()) {
					doHdr.setInvoiceNo(savedHdr.getInvoiceNo());
				}
				doHdr.setDispatchStatusId(5L);
				doHdr.setIsInvoiced("Yes");
				doHdr.setIsVehicleBooked("Yes");
				dispatchOrderHdrRepo.save(doHdr);

				List<VehicleBookingDetails> vbDetails = vehicleBookingDetailsRepo
						.findByDispatchOrderHdrId(dispatchHdrId);
				for (VehicleBookingDetails vbd : vbDetails) {
					if (vbd.getVehicleBookingHdrId() != null) {
						vehicleBookingHdrRepo.findById(vbd.getVehicleBookingHdrId()).ifPresent(vbHdr -> {
							vbHdr.setVehicleBookingStatusId(6L);
							vbHdr.setIsInvoiced("Yes");
							vehicleBookingHdrRepo.save(vbHdr);
						});
					}
				}
			}
		} catch (Exception e) {
			throw new RuntimeException("error in sycn with do hdrs:" + e.getMessage());
		}
	}

	private String getFy(LocalDate date) {
		int year = date.getYear();
		int month = date.getMonthValue();

		int fyStart;
		int fyEnd;

		// Financial year starts in April (month 4)
		if (month >= 4) {
			fyStart = year;
			fyEnd = year + 1;
		} else {
			fyStart = year - 1;
			fyEnd = year;
		}

		// Format as "26-27" (last 2 digits only)
		String start = String.valueOf(fyStart).substring(2);
		String end = String.valueOf(fyEnd).substring(2);

		return start + "-" + end;
	}

	// ----------------------------------------------------------------------------

	public List<CoDetail> getCoHdrsByCustomer(Long dealerDirectCustomer, Long customer, Long productCategoryId,
			String isNoteBook) {

		List<CoDetail> details = coDetailRepo.findOpenCoDetails(dealerDirectCustomer, customer, productCategoryId);
//		List<CoDetail> details = coDetailRepo.findCoDetailsByCustomerAndCategory(dealerDirectCustomer, customer,
//				productCategoryId);

		if (details == null || details.isEmpty()) {
			return new ArrayList<>();
		}
		if (productCategoryId != null && productCategoryId == 3) {
			return details.stream()
					.filter(detail -> detail.getProduct() != null
							&& detail.getProduct().getIsNoteBookOrderApplicable() != null
							&& isNoteBook.equalsIgnoreCase(detail.getProduct().getIsNoteBookOrderApplicable()))
					.collect(Collectors.toList());
		}
		System.out.println("Detail size :" + details.size());
		return details;
	}

	public List<CoDetail> getCoHdrsByCustomerForExp(Long dealerDirectCustomer, Long customer, Long productCategoryId,
			String isNoteBook) {

		List<CoDetail> details = coDetailRepo.findOpenCoDetailsForExp(dealerDirectCustomer, customer,
				productCategoryId);
//		List<CoDetail> details = coDetailRepo.findCoDetailsByCustomerAndCategory(dealerDirectCustomer, customer,
//				productCategoryId);

		if (details == null || details.isEmpty()) {
			return new ArrayList<>();
		}
		if (productCategoryId != null && productCategoryId == 3) {
			return details.stream()
					.filter(detail -> detail.getProduct() != null
							&& detail.getProduct().getIsNoteBookOrderApplicable() != null
							&& isNoteBook.equalsIgnoreCase(detail.getProduct().getIsNoteBookOrderApplicable()))
					.collect(Collectors.toList());
		}
		System.out.println("Detail size :" + details.size());
		return details;
	}

	public List<CoDetailDTO> getCoHdrsByCustomerForDO(Long customerIds, Long dispatchOrderHdrId) {

		List<CoDetailDTO> dtos = new ArrayList<>();

//		Optional<DispatchOrderHdr> hdrOpt = dispatchOrderHdrId != null
//				? dispatchOrderHdrRepo.findById(dispatchOrderHdrId)
//				: null;
		DispatchOrderHdr hdr = dispatchOrderHdrId != null
				? dispatchOrderHdrRepo.findById(dispatchOrderHdrId).orElse(null)
				: null;
//		DispatchOrderHdr hdr = hdrOpt.get();
		if (hdr != null && "Yes".equalsIgnoreCase(hdr.getIsDetailSaved())) {
			for (DispatchOrderDetails det : hdr.getDispatchOrderDetails()) {
				CoDetailDTO dto = new CoDetailDTO();
				dto.setProductQuality(det.getProductQuality());
				dto.setGsm(det.getGsm());
				dto.setSizeA(det.getSizeA());
				dto.setSizeB(det.getSizeB());
				dto.setQuantity(det.getQuantity());
				dto.setStdPrice(det.getStdPrice());
				dto.setOrderId(det.getOrderId());
				dto.setPoNumber(det.getPoNumber());
				dto.setCcDate(det.getCcDate());
				dto.setCoDetailId(det.getCoDetailsId());
				dto.setCustomerName(
						det.getCustomerId() != null
								? customerRepository.findById(det.getCustomerId()).map(CustomerMaster::getCustomerName)
										.orElse("")
								: "");
				dto.setPoDate(det.getOrderDate());
				dto.setDispatchOrderDetailsId(det.getDispatchOrderDetailsId());
				dto.setBalanceQty(det.getBalanceQty());
				DispatchOrderLoadPosition loadPos = det.getDispatchOrderLoadPosition();
				BigDecimal doQty = (loadPos.getBackQty() != null ? loadPos.getBackQty() : BigDecimal.ZERO)
						.add(loadPos.getFrontQty() != null ? loadPos.getFrontQty() : BigDecimal.ZERO)
						.add(loadPos.getMiddleQty() != null ? loadPos.getMiddleQty() : BigDecimal.ZERO);
				dto.setDoQty(doQty);
				dtos.add(dto);
			}
			return dtos;
		}
		if (customerIds == null) {
			return dtos;
		}
		User currentUser = SecurityUtils.getCurrentUser();

		String username = currentUser.getUsername();

		Optional<Users> userOptional = userRepository.findByUserName(username);

		Users approvedUser = null;

		if (userOptional.isPresent()) {
			approvedUser = userOptional.get();
		} else {
			throw new UsernameNotFoundException("User Not Found");
		}
//		String unitsStr = approvedUser.getMachineName();
//		String unit = hdr.getUnit() || "";
//		List<String> unitList = Arrays.stream(unitsStr.split(",")).map(String::trim).filter(s -> !s.isEmpty())
//				.collect(Collectors.toList());
//		List<Object[]> arrObject = coDetailRepo.findByCoHdrsByCustomerForDOCustomerId(customerIds, unit);
		String unitsStr = approvedUser.getMachineName();
		List<String> unitList;

		if (hdr != null && hdr.getUnit() != null && !hdr.getUnit().trim().isEmpty()) {
			unitList = Collections.singletonList(hdr.getUnit().trim());
		} else if (unitsStr != null && !unitsStr.trim().isEmpty()) {
			unitList = Arrays.stream(unitsStr.split(",")).map(String::trim).filter(s -> !s.isEmpty())
					.collect(Collectors.toList());
		} else {
			unitList = Collections.singletonList("");
		}

		List<Object[]> arrObject = coDetailRepo.findByCoHdrsByCustomerForDOCustomerId(customerIds, unitList);
		for (Object[] arr : arrObject) {
			String quality = arr[0] != null ? arr[0].toString() : null;
			BigDecimal gsm = arr[1] != null ? new BigDecimal(arr[1].toString()) : BigDecimal.ZERO;
			BigDecimal sizeA = arr[2] != null ? new BigDecimal(arr[2].toString()) : BigDecimal.ZERO;
			BigDecimal sizeB = arr[3] != null ? new BigDecimal(arr[3].toString()) : BigDecimal.ZERO;
			BigDecimal qty = arr[4] != null ? new BigDecimal(arr[4].toString()) : BigDecimal.ZERO;
			Double stdPrice = arr[5] != null ? Double.valueOf(arr[5].toString()) : 0.0;
			String orderId = arr[6] != null ? arr[6].toString() : null;
			String poNo = arr[7] != null ? arr[7].toString() : "";
			String ccDateStr = arr[8] != null ? arr[8].toString() : "";
			LocalDate ccDate = !ccDateStr.isEmpty() ? LocalDate.parse(ccDateStr.substring(0, 10)) : null;
			String customerName = arr[9] != null ? arr[9].toString() : "";
			LocalDate poDate = arr[10] != null ? ((java.sql.Date) arr[10]).toLocalDate() : null;
			Long coDetailId = arr[11] != null ? Long.parseLong(arr[11].toString()) : null;
			BigDecimal balanceQty = arr[12] != null ? new BigDecimal(arr[12].toString()) : BigDecimal.ZERO;
			CoDetailDTO dto = new CoDetailDTO();
			dto.setProductQuality(quality);
			dto.setGsm(gsm);
			dto.setSizeA(sizeA);
			dto.setSizeB(sizeB);
			dto.setQuantity(qty);
			dto.setBalanceQty(balanceQty);
			dto.setStdPrice(stdPrice);
			dto.setOrderId(orderId);
			dto.setPoNumber(poNo);
			dto.setCcDate(ccDate);
			dto.setCustomerName(customerName);
			dto.setPoDate(poDate);
			dto.setCoDetailId(coDetailId);
			dtos.add(dto);
		}

		return dtos;
	}

	public List<InvoiceHdr> loadData() {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
		if (clientUserOpt.isPresent()) {
			return invoiceHdrRepo.findByDealerDirectCustomerOrderByInvoiceDateDesc(clientUserOpt.get().getCustomerId());
		} else {
			List<Long> statusIds = Arrays.asList(10L, 20L, 30L);
			return invoiceHdrRepo.findByStatusIdInOrderByInvoiceDateDesc(statusIds);
		}

	}

	public Page<InvoiceHdr> loadData(Pageable pageable) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
		System.out.println("username ========================================================================= "
				+ userName + ", clientUserOpt = " + clientUserOpt.isPresent() + ", customerId = "
				+ (clientUserOpt.isPresent() ? clientUserOpt.get().getCustomerId() : null));
//		throw new RuntimeException("testing new");
		if (clientUserOpt.isPresent()) {
			return invoiceHdrRepo.findByDealerDirectCustomerOrderByInvoiceDateDesc(clientUserOpt.get().getCustomerId(),
					pageable);
		} else {
			List<Long> statusIds = Arrays.asList(10L, 20L, 30L);
			return invoiceHdrRepo.findByStatusIdInOrderByInvoiceDateDesc(statusIds, pageable);
		}
	}

	public Page<InvoiceHdr> loadDataForExpInvoice(Pageable pageable) {
		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(username);
		System.out.println("username ========================================================================= "
				+ username + ", clientUserOpt = " + clientUserOpt.isPresent() + ", customerId = "
				+ (clientUserOpt.isPresent() ? clientUserOpt.get().getCustomerId() : null));
//		throw new RuntimeException("testing");
		Page<InvoiceHdr> invoices;
		if (clientUserOpt.isPresent()) {
			invoices = invoiceHdrRepo
					.findByDealerDirectCustomerOrderByInvoiceDateDesc(clientUserOpt.get().getCustomerId(), pageable);
		} else {
			List<Long> statusIds = Arrays.asList(10L, 20L, 30L, 40L);
			invoices = invoiceHdrRepo.findByStatusIdInOrderByInvoiceDateDesc(statusIds, pageable);
		}

		List<InvoiceHdr> filtered = new ArrayList<>();
		for (InvoiceHdr hdr : invoices.getContent()) {
			if (hasExportOrder(hdr)) {
				filtered.add(hdr);
			}
		}
		return new PageImpl<>(filtered, pageable, filtered.size());
	}

	private boolean hasExportOrder(InvoiceHdr hdr) {
		if (hdr.getInvoiceDetails() == null) {
			return false;
		}
		for (InvoiceDetail det : hdr.getInvoiceDetails()) {
			if (det.getRowId() != null) {
				CoDetail coDet = coDetailRepo.findById(det.getRowId()).orElse(null);
				if (coDet != null && coDet.getCoHdr() != null
						&& ("Export-MRH".equalsIgnoreCase(coDet.getCoHdr().getOrderType())
								|| "Export-SEZ".equalsIgnoreCase(coDet.getCoHdr().getOrderType()))) {
					return true;
				}
			}
		}
		return false;
	}
//	public List<InvoiceDiscount> getInvoiceDiscountsByInvoiceItemIds(List<Long> invoiceIds) {
//
//		// 1. Find unique InvoiceDiscounts
//		Map<Long, InvoiceDiscount> uniqueDiscounts = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceIds).stream()
//				.collect(Collectors.toMap(d -> d.getRequestDiscountDetailId(), d -> d,
//						(existing, replacement) -> existing));
////		for (String key : uniqueDiscounts.keySet())
////			System.out.println("Unique Discount Key1 ===>" + key);
//
//		Optional<InvoiceDetail> invoiceDet = invoiceDetailsRepo.findById(invoiceIds.get(0));
//
//		RequestDiscountHeader hdr = new RequestDiscountHeader();
//		if (invoiceDet.isPresent()) {
//			InvoiceHdr invHdr = invoiceDet.get().getInvoiceHdr();
//			hdr.setDealerDirectCustomer(invHdr.getDealerDirectCustomer());
//			hdr.setCustomer(invHdr.getCustomer());
//			hdr.setProductCategoryId(invHdr.getProductCategoryId());
//			hdr.setRequestDiscountApprovalStatusId(60l);
//			hdr.setRequestDiscountStatusId(10l);
//			hdr.setApplicableToDate(LocalDate.now());
//		}
//
//		List<RequestDiscountDetail> allDiscounts = requestDiscountHdrService.getDiscountByCustomers(hdr);
//
//		List<InvoiceDiscount> finalList = new ArrayList<InvoiceDiscount>();
//		// 2. For each discount, load its own quality + gsm and set inside
//		// requestDiscountDetail
//		for (RequestDiscountDetail discount : allDiscounts) {
//
//			Long requestDetailId = discount.getRequestDiscountDetailId(); // <-- Get from InvoiceDiscount table
//
//			InvoiceDiscount invDisc;
//
//			// If applied ? use existing
//			String disName = discount.getRequestDiscountHeader().getDiscountName().equalsIgnoreCase("Others")
//					? discount.getRequestDiscountHeader().getDiscountName1()
//					: discount.getRequestDiscountHeader().getDiscountName();
////			String contains = discount.getDiscountPerMt() + "_" + discount.getDiscountPercentage() + "_" + disName + "_"
////					+ discount.getRequestDiscountDetailId();
//			Long key = discount.getRequestDiscountDetailId();
//			System.out.println("Unique Discount Key2 ===>" + key);
//			if (uniqueDiscounts.containsKey(key)) {
//				invDisc = uniqueDiscounts.get(key);
//				invDisc.setIsApplicable("Yes");
//			}
//			// If not applied ? create new DTO
//			else {
//				invDisc = new InvoiceDiscount();
//				invDisc.setRequestDiscountDetailId(discount.getRequestDiscountDetailId());
//				invDisc.setDiscountName(disName);
//				invDisc.setDiscountPercentage(discount.getDiscountPercentage());
//				invDisc.setDiscountPerMt(discount.getDiscountPerMt());
//				invDisc.setIsApplicable("No");
//			}
//			invDisc.setIncludesAllGsm(discount.getIncludesAllGsm());
//			invDisc.setIncludesAllProducts(discount.getIncludesAllProducts());
//
//			invDisc.setRequestDiscountDetail(discount);
//			// Load product quality list
//			List<LoadOptionsDto> qualityOptions = requestDiscountProductRepo
//					.findByRequestDiscountDetailId(requestDetailId).stream().map(p -> {
//						LoadOptionsDto dto = new LoadOptionsDto();
//						dto.setValue(p.getProductId());
//						dto.setLabel(p.getProductMaster().getQuality());
//						return dto;
//					}).collect(Collectors.toList());
//
//			// Load GSM ranges
//			List<String> gsmRanges = requestDiscountGsmRepo.findByRequestDiscountDetailId(requestDetailId).stream()
//					.map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct().collect(Collectors.toList());
//
//			invDisc.setQuality(qualityOptions);
//			invDisc.setGsmRanges(gsmRanges);
//
//			finalList.add(invDisc);
//		}
//
//		List<InvoiceDiscount> unMatched = uniqueDiscounts.values().stream()
//				.filter(item -> item.getRequestDiscountDetailId() == null).collect(Collectors.toList());
//
//		finalList.addAll(unMatched);
//
//		return finalList;
//	}

	public List<InvoiceDiscount> getInvoiceDiscountsByInvoiceItemIds(List<Long> invoiceIds) {

		// 1?? Load all invoice discounts once
		List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceIds);

		Set<LocalDate> orderDates = invoiceDetailsRepo.findAllById(invoiceIds).stream().map(InvoiceDetail::getOrderDate)
				.collect(Collectors.toSet());

		// 2?? Separate request-based and manual discounts
		Map<Long, InvoiceDiscount> requestBasedMap = invoiceDiscounts.stream()
				.filter(d -> d.getRequestDiscountDetailId() != null).collect(Collectors.toMap(
						InvoiceDiscount::getRequestDiscountDetailId, d -> d, (existing, replacement) -> existing));

		List<InvoiceDiscount> manualDiscounts = invoiceDiscounts.stream()
				.filter(d -> d.getRequestDiscountDetailId() == null).collect(Collectors.toList());

		// 3?? Load invoice header info
		Optional<InvoiceDetail> invoiceDet = invoiceDetailsRepo.findById(invoiceIds.get(0));

		RequestDiscountHeader hdr = new RequestDiscountHeader();
		if (invoiceDet.isPresent()) {
			InvoiceHdr invHdr = invoiceDet.get().getInvoiceHdr();
			hdr.setDealerDirectCustomer(invHdr.getDealerDirectCustomer());
			hdr.setCustomer(invHdr.getCustomer());
			hdr.setProductCategoryId(invHdr.getProductCategoryId());
			hdr.setRequestDiscountApprovalStatusId(60L);
//			hdr.setRequestDiscountStatusId(10L);
//			hdr.setApplicableToDate(LocalDate.now());
			hdr.setOrderDates(new ArrayList<LocalDate>(orderDates));
		}

		// 4?? Get all applicable request discounts
		List<RequestDiscountDetail> allDiscounts = requestDiscountHdrService.getDiscountByCustomers(hdr);

		List<InvoiceDiscount> finalList = new ArrayList<>();

		// 5?? Match RequestDiscountDetail with InvoiceDiscount
		for (RequestDiscountDetail discount : allDiscounts) {

			Long requestDetailId = discount.getRequestDiscountDetailId();
			InvoiceDiscount invDisc;

			String disName = discount.getRequestDiscountHeader().getDiscountName().equalsIgnoreCase("Others")
					? discount.getRequestDiscountHeader().getDiscountName1()
					: discount.getRequestDiscountHeader().getDiscountName();

			if (requestBasedMap.containsKey(requestDetailId)) {

				// ? Already applied in invoice
				invDisc = requestBasedMap.get(requestDetailId);
				invDisc.setIsApplicable("Yes");

			} else {

				// ? Not applied yet
				invDisc = new InvoiceDiscount();
				invDisc.setRequestDiscountDetailId(requestDetailId);
				invDisc.setDiscountName(disName);
				invDisc.setDiscountPercentage(discount.getDiscountPercentage());
				invDisc.setDiscountPerMt(discount.getDiscountPerMt());
				invDisc.setIsApplicable("No");
			}

			invDisc.setIncludesAllGsm(discount.getIncludesAllGsm());
			invDisc.setIncludesAllProducts(discount.getIncludesAllProducts());
			invDisc.setRequestDiscountDetail(discount);

			// Load quality
			List<LoadOptionsDto> qualityOptions = requestDiscountProductRepo
					.findByRequestDiscountDetailId(requestDetailId).stream().map(p -> {
						LoadOptionsDto dto = new LoadOptionsDto();
						dto.setValue(p.getProductId());
						dto.setLabel(p.getProductMaster().getQuality());
						return dto;
					}).collect(Collectors.toList());

			// Load GSM ranges
			List<String> gsmRanges = requestDiscountGsmRepo.findByRequestDiscountDetailId(requestDetailId).stream()
					.map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct().collect(Collectors.toList());

			invDisc.setQuality(qualityOptions);
			invDisc.setGsmRanges(gsmRanges);

			finalList.add(invDisc);
		}

		// 6?? Add manual invoice discounts (no requestDiscountDetailId)
		for (InvoiceDiscount manual : manualDiscounts) {

			String disName = manual.getDiscountName();

			boolean alreadyExists = finalList.stream().anyMatch(
					d -> d.getRequestDiscountDetailId() == null && Objects.equals(d.getDiscountName(), disName)
							&& Objects.equals(d.getDiscountPercentage(), manual.getDiscountPercentage())
							&& Objects.equals(d.getDiscountPerMt(), manual.getDiscountPerMt()));

			if (!alreadyExists) {
				manual.setIsApplicable("Yes");
				finalList.add(manual);
			}
		}

		return finalList;
	}

	@Transactional
	public InvoiceHdr cancelInvoice(InvoiceHdr hdr) {

		InvoiceHdr invoiceHdr = invoiceHdrRepo.findById(hdr.getInvoiceId())
				.orElseThrow(() -> new IllegalArgumentException("Invoice Id Not Found"));

		invoiceHdr.setCancelledBy(SecurityUtils.getCurrentUser().getUsername());
		invoiceHdr.setCancelledDate(LocalDate.now());
		invoiceHdr.setCancelRemarks(hdr.getCancelRemarks());
		invoiceHdr.setStatusId(50L); // Cancelled

		for (InvoiceDetail detail : invoiceHdr.getInvoiceDetails()) {

			if (detail.getRowId() == null)
				continue;

			CoDetail coDetail = coDetailRepo.findById(detail.getRowId())
					.orElseThrow(() -> new RuntimeException("CO Detail not found"));

			BigDecimal cancelledQty = detail.getInvoicedQty() == null ? BigDecimal.ZERO : detail.getInvoicedQty();

			BigDecimal currentInvoiced = coDetail.getInvoicedQty() == null ? BigDecimal.ZERO
					: coDetail.getInvoicedQty();

			BigDecimal newInvoiced = currentInvoiced.subtract(cancelledQty);

			if (newInvoiced.compareTo(BigDecimal.ZERO) < 0)
				newInvoiced = BigDecimal.ZERO;

			coDetail.setInvoicedQty(newInvoiced);
			coDetail.setBalanceQty(coDetail.getQuantity().subtract(newInvoiced));

			coDetail.setStatus(newInvoiced.compareTo(coDetail.getQuantity()) >= 0 ? "Closed" : "Open");

			coDetailRepo.save(coDetail);
		}

		invoiceHdrRepo.save(invoiceHdr);
//		reduceSequenceIfLast(invoiceHdr, hdr.getProductCategoryId());

		List<InvoiceHdr> invoiceHdrCloneList = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(hdr.getInvoiceId(), 40L);
		if (invoiceHdrCloneList != null && invoiceHdrCloneList.size() > 0) {
			InvoiceHdr invoiceHdrClone = invoiceHdrCloneList.get(0);
			invoiceHdrClone.setCancelledBy(SecurityUtils.getCurrentUser().getUsername());
			invoiceHdrClone.setCancelledDate(LocalDate.now());
			invoiceHdrClone.setCancelRemarks(hdr.getCancelRemarks());
			invoiceHdrClone.setStatusId(50L);
			invoiceHdrRepo.save(invoiceHdrClone);

			// Reduce counter ONLY if this was the last invoice
//			reduceSequenceIfLast(invoiceHdrClone, hdr.getProductCategoryId());
		}

		return invoiceHdrRepo.findById(invoiceHdr.getInvoiceId()).get();
	}

//	// ? Extracted helper method  reusable for both normal and clone invoices
//	private void reduceSequenceIfLast(InvoiceHdr invoice, Long productCategoryId) {
//		try {
//			String fy = getFy(invoice.getCreatedOn().toLocalDate());
//			ProductUnitGroupMaster groupMas = productUnitGroupMasterRepo
//					.findByProductCategoryIdAndUnit(productCategoryId, invoice.getUnit())
//					.orElseThrow(() -> new RuntimeException("Group not found"));
//			SequenceNoForInvoice counter = sequenceNoForInvoiceRepo
//					.findByFinancialYearAndCompanyIdAndUnitGroup(fy, invoice.getCompanyId(), groupMas.getUnitGroup())
//					.orElseThrow(() -> new RuntimeException(
//							"Invoice counter not found for companyId: " + invoice.getCompanyId()));
//			Long lastSequenceNo = counter.getSequenceNo();
//			Long extractInvoiceNo = (invoice.getInvoiceNo() != null && !invoice.getInvoiceNo().isEmpty())
//					? Long.valueOf(invoice.getInvoiceNo().split("/")[1])
//					: 0L;
//			if (lastSequenceNo.equals(extractInvoiceNo)) {
//				counter.setSequenceNo(counter.getSequenceNo() - 1);
//				sequenceNoForInvoiceRepo.save(counter);
//			}
//		} catch (Exception e) {
//			// Log but don't fail the cancellation if sequence adjustment fails
////			log.warn("Could not reduce sequence for invoice {}: {}", invoice.getInvoiceNo(), e.getMessage());
//			e.printStackTrace();
//		}
//	}

	public List<LoadOptionsDto> loadStatus() {
		return invoiceStatusRepo.findAll().stream()
				.map(item -> new LoadOptionsDto(item.getStatusId(), item.getStatusName())).collect(Collectors.toList());
	}

	public List<InvoiceHdr> searchInvoice(InvoiceHdr ord) {

		boolean flag = false;

		if (ord == null)
			return Collections.emptyList();

		List<Specification<InvoiceHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(InvoiceHdrSpecification.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(InvoiceHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getStatusId() != null && ord.getStatusId() >= 0) {
			flag = ord.getStatusId() == 50;
			specs.add(InvoiceHdrSpecification.orderStatusId(ord.getStatusId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(InvoiceHdrSpecification.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(InvoiceHdrSpecification.ordTillDate(ord.getToDate()));
		}
		if (!flag) {
			specs.add(InvoiceHdrSpecification.orderStatusNotEqual(50l));
		}
		if (ord.getCompanyId() >= 0) {

			specs.add(InvoiceHdrSpecification.companyIdEquals(ord.getCompanyId()));
		}
		if (Boolean.TRUE.equals(ord.getIsExportInvoice())) {
			specs.add(InvoiceHdrSpecification.isExportInvoice());
		}
		Specification<InvoiceHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

//		return invoiceHdrRepo.findAll(combinedSpec);
		// -- descending order by invoiceDate -----------------------
		return invoiceHdrRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "invoiceDate"));
	}

	public static BigDecimal getDisplaySize(BigDecimal size1, BigDecimal size, String uom, Long productCategoryId) {
		int scale = productCategoryId == 2 ? 2 : 1;
		if (uom != null && !uom.trim().isEmpty() && "INCHES".equalsIgnoreCase(uom)) {
			return size1.divide(BigDecimal.valueOf(2.54), scale, RoundingMode.HALF_UP);
		}

		return size.setScale(scale);
	}

	public StreamingResponseBody reportForInvoice(InvoiceHdr invoice) throws JRException {

		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails().replace(", ", "\n");

		List<InvoiceDetail> entries = invoice.getInvoiceDetails();

		List<Long> invoiceDetailId = entries.stream().map(InvoiceDetail::getInvoiceItemId).collect(Collectors.toList());

		List<InvoiceDiscount> invoiceDiscount = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceDetailId);

		String hsc = productRepository.findById(entries.get(0).getProductId()).get().getHsnCode();

		for (InvoiceDetail det : entries) {

			StringBuilder desc = new StringBuilder();
			if (invoice.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
				desc.append(det.getProductQuality());
				det.setTotalAmt1(det.getQuantity().multiply(new BigDecimal(det.getStdPrice())).doubleValue());
			} else {
				String uom = (det.getUom() != null && !det.getUom().trim().isEmpty()) ? det.getUom().toUpperCase()
						: "CM";
				BigDecimal sizeA = getDisplaySize(det.getSizeA1(), det.getSizeA(), uom,
						det.getInvoiceHdr().getProductCategoryId());
				BigDecimal sizeB = getDisplaySize(det.getSizeB1(), det.getSizeB(), uom,
						det.getInvoiceHdr().getProductCategoryId());
				desc.append(det.getProductQuality()).append(" (").append(det.getProduct().getProductCode()).append(") ")
						.append(det.getGsm()).append(" GSM ");
				if (det.getSizeB() != null && det.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
					desc.append(sizeA).append("X").append(sizeB).append(" ").append(det.getReamWeight()).append("X")
							.append(det.getNoOfReams()).append("\n")
							.append(det.getLotNo() != null ? det.getLotNo() : "").append(" ").append("NO OF BNDL-")
							.append(det.getNoOfBundles());
					if (det.getAdditionalNoOfReams() != null
							&& (det.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
						desc.append("+1X").append(det.getAdditionalNoOfReams());
					}
					desc.append("\n").append("PO No. ").append(det.getPoNumber()).append("PO Date : ")
							.append(det.getOrderDate());
				} else {
					desc.append("\n").append("SIZE ").append(sizeA).append(uom).append(", ").append("TOTAL REELs: ")
							.append(det.getNoOfreels()).append(" NOS").append("\n").append("PO No. ")
							.append(det.getPoNumber()).append(" / PO Date : ").append(det.getOrderDate());
				}
				BigDecimal Qty = (det.getModeOfPacking() == null || det.getModeOfPacking().equalsIgnoreCase("Reel")
						|| det.getModeOfPacking().isEmpty()) ? det.getReelWeight().divide(new BigDecimal("1000"))
								: det.getLoadedWeight().divide(new BigDecimal("1000"));

				det.setQuantity(Qty);
				BigDecimal stdPrice = new BigDecimal(det.getStdPrice());
				BigDecimal totalAmt = Qty.multiply(stdPrice);

				det.setTotalAmt1(totalAmt.setScale(3, RoundingMode.DOWN).doubleValue());
			}

			det.setDescription(desc.toString());
			det.setUom((det.getUom() == null || det.getUom().isEmpty() || det.getUom().equalsIgnoreCase("CM")
					|| det.getUom().equalsIgnoreCase("Inches")) ? "MT" : det.getUom());
			det.setRatePerUom(
					(det.getStdPrice() != null && det.getStdPrice() > 0) ? det.getStdPrice().toString() : "0");
		}

		Map<String, Object> parameters = new HashMap<String, Object>();

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

		if (invoice.getCompanyId() == 1) {
			String path = (invoice.getCompany().getImgPath() != null && !invoice.getCompany().getImgPath().isEmpty())
					? invoice.getCompany().getImgPath()
					: getClass().getResource("/images/sripathiblacklogo.png").getPath();

			parameters.put("logo", path);
		}
		parameters.put("companyLocation", invoice.getCompanyLocation());
		parameters.put("companyName", invoice.getCompany().getCompanyName().toUpperCase());

		parameters.put("gstNo", invoice.getCompany().getGst() != null ? invoice.getCompany().getGst() : "");
		parameters.put("panNo", invoice.getCompany().getPan() != null ? invoice.getCompany().getPan() : "");
		parameters.put("cinNo", invoice.getCompany().getCinNo() != null ? invoice.getCompany().getCinNo() : "");

		if (invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) {
			parameters.put("customerName", invoice.getDealers().getCustomerName());
			parameters.put("customerState", invoice.getDealers().getCustState());
			parameters.put("customerAddress", invoice.getBillToAddr());
			parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());

			parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
			parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
			parameters.put("consigneeState", invoice.getCustomers().getCustState());
			parameters.put("consigneeAddress", invoice.getDeliveryAddress());

		} else {
			if ("Self".equalsIgnoreCase(invoice.getBillTo())) {
				parameters.put("customerName", invoice.getDealers().getCustomerName());
				parameters.put("customerState", invoice.getDealers().getCustState());
				parameters.put("customerAddress", invoice.getBillToAddr());
				parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());

				if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
					parameters.put("consigneeName", invoice.getConsigneeName());
				} else {
					if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
						parameters.put("consigneeName", invoice.getDealers().getCustomerName());
					} else {
						parameters.put("consigneeName", "");
					}
				}

				if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
					parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
				} else
					parameters.put("consigneeGstNo", invoice.getDealers().getCustomerGst());

//				parameters.put("consigneeName", invoice.getDealers().getCustomerName());
				parameters.put("consigneeState", invoice.getDealers().getCustState());
				parameters.put("consigneeAddress", invoice.getDeliveryAddress());

			} else {
				parameters.put("customerName", invoice.getCustomers().getCustomerName());
				parameters.put("customerState", invoice.getCustomers().getCustState());
				parameters.put("customerAddress", invoice.getBillToAddr());
				parameters.put("customerGstNo", invoice.getCustomers().getCustomerGst());

				if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
					parameters.put("consigneeName", invoice.getConsigneeName());
				} else {
					if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
						parameters.put("consigneeName", invoice.getDealers().getCustomerName());
					} else {
						parameters.put("consigneeName", "");
					}
				}

//				parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
				parameters.put("consigneeState", invoice.getCustomers().getCustState());
				parameters.put("consigneeAddress", invoice.getDeliveryAddress());
				if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
					parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
				} else
					parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
			}
		}

		parameters.put("invoiceNo", invoice.getInvoiceNo() != null ? invoice.getInvoiceNo() : "");
		String formattedInvoiceDate = invoice.getInvoiceDate().format(formatter);
		parameters.put("invoiceDate", formattedInvoiceDate);

		parameters.put("deliveryNoteNo", "");
		parameters.put("deliveryNoteDate", "");
		parameters.put("buyersOrderNo", "");
		parameters.put("buyersOrderDate", "");
		parameters.put("dispatchedThrough", invoice.getVehicleNo());
		parameters.put("otherReference", invoice.getFscCertificateNo().equalsIgnoreCase("Yes") ? fscDetails : "");
		parameters.put("tcs", invoice.getTcs());
		parameters.put("tcsPercentage", invoice.getTcsPercentage());
		parameters.put("productType", invoice.getProductType() != null ? invoice.getProductType() : "");
		parameters.put("termsOfPayment", invoice.getPaymentTerms() != null ? invoice.getPaymentTerms() : "");
		if (invoice.getCompanyId() == 2) {
			List<InvoiceHdr> invoiceHdr = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(invoice.getInvoiceId(), 40L);
			StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
			if (!invoiceHdr.isEmpty()) {
				dispatchFrom.append("GSTIN : ")
						.append(invoiceHdr.get(0).getCompany().getGst() == null ? ""
								: invoiceHdr.get(0).getCompany().getGst())
						.append("\n").append(invoiceHdr.get(0).getCompany().getCompanyName()).append("\n")
						.append(invoiceHdr.get(0).getDispatchDeliveryAddress() != null
								? invoiceHdr.get(0).getDispatchDeliveryAddress()
								: "");
			}
			parameters.put("termsOfDelivery", dispatchFrom.toString());
		} else if (invoice.getCompanyId() == 1)
			parameters.put("termsOfDelivery", "");

		BigDecimal totalAmt2 = BigDecimal.valueOf(invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
																														// quantity
				.reduce(0.0, Double::sum));

		BigDecimal insuranceAmt = invoice.getInsuranceAmount() != null ? invoice.getInsuranceAmount() : BigDecimal.ZERO;

		BigDecimal insuranceValue = totalAmt2.multiply(insuranceAmt.divide(new BigDecimal("100")));

		parameters.put("insurance", insuranceValue.setScale(2, RoundingMode.DOWN).doubleValue());
		parameters.put("freight", invoice.getFreightAmount() == null ? 0.0 : invoice.getFreightAmount().doubleValue());
		BigDecimal cgst = invoice.getCgst() != null ? invoice.getCgst() : BigDecimal.ZERO;
		BigDecimal sgst = invoice.getSgst() != null ? invoice.getSgst() : BigDecimal.ZERO;
		BigDecimal igst = invoice.getIgst() != null ? invoice.getIgst() : BigDecimal.ZERO;
		parameters.put("cgst", cgst);
		parameters.put("sgst", sgst);
		parameters.put("igst", igst);
		Double totalAmt = invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
				// quantity
				.reduce(0.0, Double::sum);
		totalAmt = Math.floor(totalAmt * 100) / 100.0;
		parameters.put("totalAmt", totalAmt);
		parameters.put("totalAmt1", invoice.getTotalAmt().doubleValue());

		BigDecimal totalGstAmt = cgst.add(sgst).add(igst);
		parameters.put("totalGstAmt", totalGstAmt);

		parameters.put("hsn",
				invoice.getVoucherTypeMaster().getHsnCode() != null ? invoice.getVoucherTypeMaster().getHsnCode()
						: hsc);

		parameters.put("cgstPercentage",
				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
						: invoice.getVoucherTypeMaster().getCgstPercentage() != null
								? invoice.getVoucherTypeMaster().getCgstPercentage().toPlainString()
								: "0.0");
		parameters.put("sgstPercentage",
				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
						: invoice.getVoucherTypeMaster().getSgstPercentage() != null
								? invoice.getVoucherTypeMaster().getSgstPercentage().toPlainString()
								: "0.0");
		parameters.put("igstPercentage",
				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "0"
						: invoice.getVoucherTypeMaster().getIgstPercentage() != null
								? invoice.getVoucherTypeMaster().getIgstPercentage().toPlainString()
								: "0.0");

		parameters.put("uom", "MT");
		BigDecimal qty = entries.stream().map(InvoiceDetail::getQuantity) // extract quantity
				.reduce(BigDecimal.ZERO, BigDecimal::add); // sum
		parameters.put("quantity", qty);

//		Double netAmount = invoice.getNetAmt().doubleValue(); // sum
//		double decimalPart = netAmount - Math.floor(netAmount);
//		netAmount -= decimalPart;
//		decimalPart = Math.round(decimalPart * 100.0) / 100.0;
//		parameters.put("netAmount", netAmount);
//		parameters.put("roundedoff", decimalPart);
		Double netAmount = invoice.getNetAmt().doubleValue();
		double decimalPart = netAmount - Math.floor(netAmount);
		double finalAmount;
		// Apply rounding rule
		if (decimalPart >= 0.5) {
			finalAmount = Math.ceil(netAmount); // add 1
		} else {
			finalAmount = Math.floor(netAmount); // keep lower
		}
		// Rounded off difference
		double roundedOff = finalAmount - netAmount;
		// Limit to 2 decimal places
		roundedOff = Math.round(roundedOff * 100.0) / 100.0;

		parameters.put("netAmount", finalAmount);
		parameters.put("roundedoff", roundedOff);

		parameters.put("ratePerUom", ""); // Doubt
		parameters.put("invoiceType", invoice.getInvoiceType());

		String amountInWords = NumberToWords.convertAmount(netAmount);
		parameters.put("amountInWords", amountInWords);

		String amountInWordsForGst = NumberToWords.convertAmount(totalGstAmt.doubleValue());
		parameters.put("amountInWordsForGst", amountInWordsForGst);

		Map<String, BigDecimal> discountGrouped = invoiceDiscount.stream().filter(d -> d.getDiscountName() != null)
				.collect(Collectors.groupingBy(InvoiceDiscount::getDiscountName, Collectors.reducing(BigDecimal.ZERO,
						d -> d.getDiscountAmount() != null ? new BigDecimal(d.getDiscountAmount()) : BigDecimal.ZERO,
						BigDecimal::add)));

		for (Map.Entry<String, BigDecimal> discount : discountGrouped.entrySet()) {
			InvoiceDetail det = new InvoiceDetail();
			det.setDescription(discount.getKey().concat(" (-)"));
			det.setQuantity(BigDecimal.ZERO);
			det.setHsncode("");
			det.setUom("");
			det.setRatePerUom("");
			Double totalAmt1 = (discount.getValue() != null
					? Math.floor(discount.getValue().doubleValue() * 100) / 100.0
					: 0.0);
			det.setTotalAmt1(totalAmt1);
			entries.add(det);
		}

		if (invoice.getCashDiscount() != null && invoice.getCashDiscount().compareTo(BigDecimal.ZERO) > 0
				&& invoice.getCashDiscountPercentage() != null && invoice.getCashDiscountPercentage() > 0) {
			InvoiceDetail det = new InvoiceDetail();
			det.setDescription("Cash Discount - " + invoice.getCashDiscountPercentage() + " % (-)");
			det.setQuantity(BigDecimal.ZERO);
			det.setHsncode("");
			det.setUom("");
			det.setRatePerUom("");
			Double totalAmt1 = Math.floor(invoice.getCashDiscount().doubleValue() * 100) / 100.0;
			det.setTotalAmt1(totalAmt1);
			entries.add(det);
		}

		JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(entries);

		parameters.put("dataset", datasource);
//
		JasperReport report = null;
		if (invoice.getCompanyId() == 1) {
			report = JasperCompileManager.compileReport(getClass().getResourceAsStream("/reports/OrderInvoice.jrxml"));
		} else if (invoice.getCompanyId() == 2) {
			report = JasperCompileManager
					.compileReport(getClass().getResourceAsStream("/reports/PertanianOrderInvoice.jrxml"));
		}
		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
		byte[] pdfData = byteArrayOutputStream.toByteArray();
		return outputStream -> outputStream.write(pdfData);

	}

	public InvoiceHdr updateStatus(Long invoiceId) {
		Optional<ClientUsers> clientUser = clientUserRepository
				.findByUserName(SecurityUtils.getCurrentUser().getUsername());
		InvoiceHdr hdr = invoiceHdrRepo.findById(invoiceId)
				.orElseThrow(() -> new IllegalArgumentException("Invoice Id Not Found"));
		hdr.setAcknowledgedBy(clientUser.get().getPersonName());
		hdr.setAcknowledgedDate(LocalDateTime.now());
		hdr.setStatusId(60l);
		invoiceHdrRepo.save(hdr);
		return hdr;
	}

	public StreamingResponseBody reportForRfq(RfqHdr rfqHdr) throws JRException {

		Map<String, Object> parameters = new HashMap<String, Object>();

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

		String qualities = rfqHdr.getRfqDetails().stream().map(RfqDetail::getProductQuality).filter(Objects::nonNull)
				.distinct() // ensures uniqueness
				.collect(Collectors.joining(", "));

		List<BigDecimal> gsms = rfqHdr.getRfqDetails().stream().map(RfqDetail::getGsm).filter(Objects::nonNull)
				.distinct().sorted().collect(Collectors.toList());

		String resultGsm;
		if (gsms.size() == 1) {
			resultGsm = gsms.get(0) + " GSM";
		} else if (gsms.size() == 2) {
			resultGsm = gsms.get(0) + " AND " + gsms.get(1) + " GSM";
		} else {
			resultGsm = gsms.subList(0, gsms.size() - 1).stream().map(BigDecimal::toString)
					.collect(Collectors.joining(", ")) + " AND " + gsms.get(gsms.size() - 1) + " GSM";
		}

		String sizes = rfqHdr.getRfqDetails().stream().map(item -> {
			BigDecimal a = item.getSizeA();
			BigDecimal b = item.getSizeB();

			boolean hasA = a != null && a.compareTo(BigDecimal.ZERO) != 0;
			boolean hasB = b != null && b.compareTo(BigDecimal.ZERO) != 0;

			if (hasA && hasB) {
				return a + " X " + b + " CM";
			} else if (hasA) {
				return a + " CM";
			}
			return null; // skip if both missing
		}).filter(Objects::nonNull).distinct().collect(Collectors.joining(", "));

		BigDecimal overallQty = rfqHdr.getRfqDetails().stream()
				.map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
				.reduce(BigDecimal.ZERO, BigDecimal::add);

//		String formattedPODate = rfqHdr.getPurchaseDate().format(formatter);
		StringBuilder reference = new StringBuilder();
//		reference.append("(PO NO.").append(rfqHdr.getPoNumber()).append(" DT.").append(formattedPODate).append(")");
		parameters.put("reference", reference.toString());
		parameters.put("unit", rfqHdr.getRfqDetails().get(0).getUnit() + "-"
				+ rfqHdr.getProductGroupMaster().getGroupName().toUpperCase());
		parameters.put("buyerName", rfqHdr.getCustomers().getCustomerName());
		parameters.put("dealerName", rfqHdr.getDealers().getCustomerName());
		parameters.put("quality", qualities);
		parameters.put("gsm", resultGsm);
		parameters.put("size", sizes);
		parameters.put("quantity", overallQty.toString() + " MT");
		parameters.put("payment", rfqHdr.getPaymentTerms() != null ? rfqHdr.getPaymentTerms() : "");
//		parameters.put("price", rfqHdr.getPriceTerms() != null ? rfqHdr.getPriceTerms() : "");
//		parameters.put("port", rfqHdr.getPortOfDespatch() != null ? rfqHdr.getPortOfDespatch() : "");
		String formattedRfqDate = rfqHdr.getRfqDate().format(formatter);
		parameters.put("rfqNoAndDate", "NO. " + rfqHdr.getRfqNo() + " DT. " + formattedRfqDate);

		JasperReport report = JasperCompileManager.compileReport(getClass().getResourceAsStream("/reports/RFQ.jrxml"));
		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
		byte[] pdfData = byteArrayOutputStream.toByteArray();
		return outputStream -> outputStream.write(pdfData);
	}

	public StreamingResponseBody reportForProfoma(ProformaInvoiceHdr proformaInvoiceHdr) throws JRException {

		try {
			Map<String, Object> parameters = new HashMap<String, Object>();

			List<ProformaInvoiceDetail> profromaInvoiceDetails = proformaInvoiceDetailRepo
					.findByProformaInvoiceHdrId(proformaInvoiceHdr.getProformaInvoiceHdrId());

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			String piDateFormatter = proformaInvoiceHdr.getProformaDate().format(formatter);
			parameters.put("pino", proformaInvoiceHdr.getProformaNo());
			parameters.put("pono", proformaInvoiceHdr.getPoNumber());
//			String formattedPoDate = proformaInvoiceHdr.getPurchaseDate().format(formatter);
			String formattedPoDate = proformaInvoiceHdr.getPurchaseDate() != null
					? proformaInvoiceHdr.getPurchaseDate().format(formatter)
					: "";
			parameters.put("date", piDateFormatter);
			parameters.put("poDate", formattedPoDate);

			String path = (proformaInvoiceHdr.getCompany().getImgPath() != null
					&& !proformaInvoiceHdr.getCompany().getImgPath().isEmpty())
							? proformaInvoiceHdr.getCompany().getImgPath()
							: getClass().getResource("/images/sripathiblacklogo.png").getPath();

			String isoImgPath = getClass().getResource("/images/IsoImage.jpeg").getPath();
			parameters.put("logo", path);
			parameters.put("logo1", isoImgPath);

			String displayCustomerName;
			String displayAddress;
			if ("Dealer".equalsIgnoreCase(proformaInvoiceHdr.getBillTo())) {
				displayCustomerName = proformaInvoiceHdr.getDealers() != null
						? proformaInvoiceHdr.getDealers().getCustomerName()
						: "";
				displayAddress = proformaInvoiceHdr.getDeliveryAddress();
			} else if ("Consignee".equalsIgnoreCase(proformaInvoiceHdr.getBillTo())) {
				displayCustomerName = proformaInvoiceHdr.getConsignee() != null ? proformaInvoiceHdr.getConsignee()
						: "";
				displayAddress = proformaInvoiceHdr.getDeliveryAddress();
			} else {
				displayCustomerName = proformaInvoiceHdr.getCustomers() != null
						? proformaInvoiceHdr.getCustomers().getCustomerName()
						: "";
				displayAddress = proformaInvoiceHdr.getDeliveryAddress();
			}

			StringBuilder address = new StringBuilder();
//			address.append(proformaInvoiceHdr.getCustomers().getCustomerName()).append("\n")
//					.append(proformaInvoiceHdr.getDeliveryAddress());

//					.append("\n").append("TEL: ")
//					.append(proformaInvoiceHdr.getDealers().getMobileNo() != null
//							? proformaInvoiceHdr.getDealers().getMobileNo()
//							: "");

			address.append(displayCustomerName).append("\n").append(displayAddress);
			parameters.put("address", address.toString());
			parameters.put("address1",
					(proformaInvoiceHdr.getConsignee() == null ? "" : proformaInvoiceHdr.getConsignee()));
			parameters.put("portOfShipment",
					proformaInvoiceHdr.getPortOfLoading() != null ? proformaInvoiceHdr.getPortOfLoading() : "");
			parameters.put("finalDestination",
					proformaInvoiceHdr.getFinalDestination() != null ? proformaInvoiceHdr.getFinalDestination() : "");
			parameters.put("portOfDischarge",
					proformaInvoiceHdr.getPortOfDischarge() != null ? proformaInvoiceHdr.getPortOfDischarge() : "");
			parameters.put("countryOfOrigin",
					proformaInvoiceHdr.getCountry() != null ? proformaInvoiceHdr.getCountry() : "");

			parameters.put("priceTerms",
					proformaInvoiceHdr.getIncoTerms() != null ? proformaInvoiceHdr.getIncoTerms() : "");
			parameters.put("paymentTerms",
					proformaInvoiceHdr.getPaymentTerms() != null ? proformaInvoiceHdr.getPaymentTerms() : "");
			parameters.put("shipment",
					proformaInvoiceHdr.getShipmentDate() != null ? proformaInvoiceHdr.getShipmentDate().toString()
							: "");
			StringBuilder tolerance = new StringBuilder();
			tolerance.append(proformaInvoiceHdr.getToleranceType() != null ? proformaInvoiceHdr.getToleranceType() : "")
					.append(" ")
					.append(proformaInvoiceHdr.getTolerance() != null ? proformaInvoiceHdr.getTolerance() : "")
					.append("% QUANTITY & DIRECTLY CORRESPONDING VARIATION IN VALUE ACCEPTABLE");
			parameters.put("tolerance", tolerance.toString());
			parameters.put("packing", proformaInvoiceHdr.getPacking() != null ? proformaInvoiceHdr.getPacking() : "");
			parameters.put("piValidity",
					proformaInvoiceHdr.getPiValidity() != null ? proformaInvoiceHdr.getPiValidity() : "");

			if (proformaInvoiceHdr.getBankDetailId() != null && proformaInvoiceHdr.getBankDetailId() > 0) {
				System.out.println("bank Details====>" + proformaInvoiceHdr.getBankDetailMaster().getBankName());
				String bankName = proformaInvoiceHdr.getBankDetailMaster().getBankName();
				String bankAddress = proformaInvoiceHdr.getBankDetailMaster().getAddress();

				parameters.put("bankDetails", bankName + " " + (bankAddress != null ? bankAddress : ""));
				parameters.put("accountNo", proformaInvoiceHdr.getBankDetailMaster().getAccountNo());
				parameters.put("ifscCode",
						proformaInvoiceHdr.getBankDetailMaster().getSwiftCode() != null
								? proformaInvoiceHdr.getBankDetailMaster().getSwiftCode()
								: "");
			} else {
				parameters.put("bankDetails", "");
				parameters.put("accountNo", "");
				parameters.put("ifscCode", "");
			}
//			parameters.put("customerName", proformaInvoiceHdr.getDealers().getCustomerName());
			parameters.put("customerName", displayCustomerName);
			parameters.put("companyName", proformaInvoiceHdr.getCompany().getCompanyName());

//			Double totalAmt = profromaInvoiceDetails.stream()
//					.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : item.getBaseGsr().doubleValue())
//							* (item.getQuantity() == null ? 0.0 : item.getQuantity().doubleValue()))
//					.sum();
			BigDecimal totalAmt = profromaInvoiceDetails.stream().map(item -> {
				BigDecimal price = item.getBaseGsr() == null ? BigDecimal.ZERO : item.getBaseGsr();
				BigDecimal qty = item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity();
				return price.multiply(qty);
			}).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

			parameters.put("totalAmt", totalAmt.doubleValue());
			String currency = proformaInvoiceHdr.getCurrency() != null ? proformaInvoiceHdr.getCurrency() : "";
			String amountInWords;
			if ("INR".equalsIgnoreCase(currency)) {
				amountInWords = NumberToWords.convertToWords(totalAmt.longValue());
			} else {
				amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
			}
			parameters.put("amountInWords", amountInWords);
			parameters.put("currency", currency);

//			parameters.put("qty",
//					profromaInvoiceDetails.stream()
//							.map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
//							.reduce(BigDecimal.ZERO, BigDecimal::add));
			parameters.put("qty",
					profromaInvoiceDetails.stream()
							.map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
							.reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP));

			List<ProformaInvoiceDetail> invoiceDetails = profromaInvoiceDetails;

			parameters.put("specialInstructions",
					proformaInvoiceHdr.getSpecialInstructions() != null ? proformaInvoiceHdr.getSpecialInstructions()
							: "");

			for (ProformaInvoiceDetail detail : invoiceDetails) {

				StringBuilder size = new StringBuilder();
//				size.append(detail.getSizeA());
//				if (detail.getSizeB() != null && detail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
//					size.append(" X ").append(detail.getSizeB());
//				}
//				size.append(" ").append(detail.getUom());
				String uom = detail.getUom() == null ? "" : detail.getUom();
				BigDecimal sizeA = detail.getSizeA();
				BigDecimal sizeB = detail.getSizeB();
				if (uom.equalsIgnoreCase("Inch")) {
					sizeA = detail.getSizeA1() != null
							? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
							: sizeA;
					if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
						sizeB = detail.getSizeB1() != null
								? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
								: sizeB;
					}
				}
				// Remove trailing zeros
				if (sizeA != null)
					sizeA = sizeA.stripTrailingZeros();
				if (sizeB != null)
					sizeB = sizeB.stripTrailingZeros();
				size.append(sizeA.toPlainString());
				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
					size.append("X").append(sizeB.toPlainString());
				}
				size.append(" ").append(uom);

				String desc = (detail.getNomenclature() != null ? detail.getNomenclature()
						: (detail.getProductQuality()));
				detail.setDescription(
						desc + "\n" + detail.getGsm().stripTrailingZeros().toPlainString() + " GSM " + size.toString()
								+ "\n" + (detail.getHsnCode() == null ? "" : ("HS Code : " + detail.getHsnCode())));
				detail.setQuantity((detail.getQuantity() == null ? BigDecimal.ZERO : detail.getQuantity()).setScale(2,
						RoundingMode.HALF_UP));
//				detail.setStdPrice(detail.getBaseGsr() != null ? detail.getBaseGsr().doubleValue() : 0.0);
				detail.setStdPrice((detail.getBaseGsr() == null ? BigDecimal.ZERO : detail.getBaseGsr())
						.setScale(2, RoundingMode.HALF_UP).doubleValue());
//				detail.setTotalAmt(detail.getQuantity().doubleValue() * detail.getStdPrice());
				detail.setTotalAmt(detail.getQuantity().multiply(BigDecimal.valueOf(detail.getStdPrice()))
						.setScale(2, RoundingMode.HALF_UP).doubleValue());
				detail.setSize(size.toString());
			}

			JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
			parameters.put("dataset", datasource);

			JasperReport report = JasperCompileManager
					.compileReport(getClass().getResourceAsStream("/reports/ProfomaInvoice.jrxml"));
			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
			byte[] pdfData = byteArrayOutputStream.toByteArray();
			return outputStream -> outputStream.write(pdfData);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public StreamingResponseBody reportForDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) throws JRException {
		Map<String, Object> parameters = new HashMap<String, Object>();

		InvoiceCompanyMaster invoiceCompany = invoiceCompanyRepo.findById(1).get();

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		String deliveryDateFormatter = deliveryNoteHdr.getDeliveryDate().format(formatter);

		parameters.put("deliveryDate", deliveryDateFormatter);
		parameters.put("deliveryNoteNo", deliveryNoteHdr.getDeliveryNoteNo());
		parameters.put("paymentTerms",
				deliveryNoteHdr.getPaymentTerms() != null ? deliveryNoteHdr.getPaymentTerms() : "");
		parameters.put("supplierRef",
				deliveryNoteHdr.getSupplierReference() != null ? deliveryNoteHdr.getSupplierReference() : "");
		parameters.put("otherReference",
				deliveryNoteHdr.getOtherReference() != null ? deliveryNoteHdr.getOtherReference() : "");
		parameters.put("despatchDocumentNo",
				deliveryNoteHdr.getDespatchDocNo() != null ? deliveryNoteHdr.getDespatchDocNo() : "");
		parameters.put("despatchThrough",
				deliveryNoteHdr.getDespatchedThrough() != null ? deliveryNoteHdr.getDespatchedThrough() : "");
		parameters.put("destination", deliveryNoteHdr.getDestination() != null ? deliveryNoteHdr.getDestination() : "");
		parameters.put("flightNo", deliveryNoteHdr.getFlightNo() != null ? deliveryNoteHdr.getFlightNo() : "");
		parameters.put("placeOfReceipt",
				deliveryNoteHdr.getPlaceOfReceipt() != null ? deliveryNoteHdr.getPlaceOfReceipt() : "");
		parameters.put("portOfLoading",
				deliveryNoteHdr.getPortOfLoading() != null ? deliveryNoteHdr.getPortOfLoading() : "");
		parameters.put("portOfDischarge",
				deliveryNoteHdr.getPortOfDischarge() != null ? deliveryNoteHdr.getPortOfDischarge() : "");
		parameters.put("country", deliveryNoteHdr.getCountry() != null ? deliveryNoteHdr.getCountry() : "");
		parameters.put("termsOfDelivery",
				deliveryNoteHdr.getTermsOfDelivery() != null ? deliveryNoteHdr.getTermsOfDelivery() : "");

		parameters.put("hsnCode", deliveryNoteHdr.getDeliveryNoteDetails().get(0).getHsnCode() == null ? ""
				: deliveryNoteHdr.getDeliveryNoteDetails().get(0).getHsnCode());
		parameters.put("pan", "");
		parameters.put("buyersOrderNo", "");
		parameters.put("buyerOrderDate", "");
		parameters.put("portOfDischarge", deliveryNoteHdr.getPortOfDischarge());
		Double totalAmt = deliveryNoteHdr.getDeliveryNoteDetails().stream()
				.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : item.getBaseGsr().doubleValue())
						* (item.getInvoicedQty() == null ? 0.0 : item.getInvoicedQty().doubleValue()))
				.sum();

		Double decimal = totalAmt - Math.floor(totalAmt);
		parameters.put("roundOff", decimal);
		parameters.put("totalAmt", totalAmt - decimal);
		String amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
		parameters.put("amountInWords", amountInWords);

		String unit = deliveryNoteHdr.getDeliveryNoteDetails().get(0).getUnit();
		parameters.put("unit", unit);

		StringBuilder companyAddress = new StringBuilder();
		companyAddress.append(unit).append("-").append(deliveryNoteHdr.getProductGroupMaster().getGroupName())
				.append("\n").append(invoiceCompany.getCompanyAddress()).append("\n").append("Ph.")
				.append(invoiceCompany.getContactNo() != null ? invoiceCompany.getContactNo() : "").append("\n")
				.append("State Name : ").append(invoiceCompany.getState().getStateName()).append(" Code : ").append("")
				.append("\n").append("CIN : ")
				.append(invoiceCompany.getCinNo() == null ? "" : invoiceCompany.getCinNo()).append("\n")
				.append("Email : ")
				.append(invoiceCompany.getContactEmail() != null ? invoiceCompany.getContactEmail() : "");

		StringBuilder consigneeAddress = new StringBuilder();

		consigneeAddress.append(deliveryNoteHdr.getDealers().getCustomerName().toUpperCase()).append("\n")
				.append(deliveryNoteHdr.getDealers().getCustomerAddress()).append("\n").append("GSTIN/UIN : ")
				.append(deliveryNoteHdr.getDealers().getCustomerGst()).append("\n").append("URP : ");

		StringBuilder customerAddress = new StringBuilder();

		customerAddress.append(deliveryNoteHdr.getCustomers().getCustomerName().toUpperCase()).append("\n")
				.append(deliveryNoteHdr.getCustomers().getCustomerAddress());

		parameters.put("companyAddress", companyAddress.toString());
		parameters.put("consigneeAddress", consigneeAddress.toString());
		parameters.put("customerAddress", customerAddress.toString());

		parameters.put("qty",
				deliveryNoteHdr.getDeliveryNoteDetails().stream()
						.map(item -> item.getInvoicedQty() == null ? BigDecimal.ZERO : item.getInvoicedQty())
						.reduce(BigDecimal.ZERO, BigDecimal::add));

		List<DeliveryNoteDetail> invoiceDetails = deliveryNoteHdr.getDeliveryNoteDetails();

		for (DeliveryNoteDetail detail : invoiceDetails) {
			detail.setDescription(detail.getProductQuality() + " " + detail.getGsm() + " GSM");
			detail.setQuantity(detail.getInvoicedQty() == null ? BigDecimal.ZERO : detail.getInvoicedQty());
			detail.setRate(detail.getBaseGsr() != null ? detail.getBaseGsr().doubleValue() : 0.0);
			detail.setTotalAmt(detail.getQuantity().doubleValue() * detail.getRate());
			detail.setPer("MT");
			detail.setDiscountPercentage(0.0);
			detail.setHsnCode(detail.getHsnCode() == null ? "" : detail.getHsnCode());
		}

		JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
		parameters.put("dataset", datasource);

		JasperReport report = JasperCompileManager
				.compileReport(getClass().getResourceAsStream("/reports/DeliveryNote.jrxml"));
		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
		byte[] pdfData = byteArrayOutputStream.toByteArray();
		return outputStream -> outputStream.write(pdfData);
	}

	public StreamingResponseBody reportForExportInvoice(ExportInvoiceHdr exportInvoiceHdr) throws JRException {

		try {
			Map<String, Object> parameters = new HashMap<String, Object>();

			InvoiceCompanyMaster invoiceCompany = invoiceCompanyRepo.findById(1).get();

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			String EIDateFormatter = exportInvoiceHdr.getInvoiceDate().format(formatter);
			String PIDateFormatter = exportInvoiceHdr.getProformaDate().format(formatter);
			String PoDateFormatter = exportInvoiceHdr.getPurchaseDate().format(formatter);

			String path = (invoiceCompany.getImgPath() != null && !invoiceCompany.getImgPath().isEmpty())
					? invoiceCompany.getImgPath()
					: getClass().getResource("/images/sripathiblacklogo.png").getPath();

			String isoImgPath = getClass().getResource("/images/IsoImage.jpeg").getPath();

			parameters.put("logo", path);
			parameters.put("logo1", isoImgPath);

			parameters.put("companyName", invoiceCompany.getCompanyName().toUpperCase());
			parameters.put("invoiceNoAndDate", exportInvoiceHdr.getInvoiceNo() + " DT. " + EIDateFormatter);
			parameters.put("invoiceDate", " DT. " + EIDateFormatter);
			parameters.put("proformaNoAndDate", exportInvoiceHdr.getProformaNo() + " DT. " + PIDateFormatter);
			parameters.put("buyerOrderNoAndDate", exportInvoiceHdr.getPoNumber() + " DT. " + PoDateFormatter);
			parameters.put("paymentTerms",
					exportInvoiceHdr.getPaymentTerms() != null ? exportInvoiceHdr.getPaymentTerms() : "");
			parameters.put("incoTerms", exportInvoiceHdr.getIncoTerms() != null ? exportInvoiceHdr.getIncoTerms() : "");

			parameters.put("preCarriageBy",
					exportInvoiceHdr.getPreCarriageBy() != null ? exportInvoiceHdr.getPreCarriageBy() : "");
			parameters.put("despatchDocumentNo",
					exportInvoiceHdr.getDespatchDocNo() != null ? exportInvoiceHdr.getDespatchDocNo() : "");
			parameters.put("despatchThrough",
					exportInvoiceHdr.getDespatchedThrough() != null ? exportInvoiceHdr.getDespatchedThrough() : "");
			parameters.put("finalDestination",
					exportInvoiceHdr.getFinalDestination() != null ? exportInvoiceHdr.getFinalDestination() : "");
			parameters.put("countryOfFinalDestination",
					exportInvoiceHdr.getCountryOfFinalDestination() != null
							? exportInvoiceHdr.getCountryOfFinalDestination()
							: "");
			parameters.put("flightNo", exportInvoiceHdr.getFlightNo() != null ? exportInvoiceHdr.getFlightNo() : "");
			parameters.put("placeOfReceipt",
					exportInvoiceHdr.getPlaceOfReceipt() != null ? exportInvoiceHdr.getPlaceOfReceipt() : "");
			parameters.put("portOfLoading",
					exportInvoiceHdr.getPortOfLoading() != null ? exportInvoiceHdr.getPortOfLoading() : "");
			parameters.put("portOfDischarge",
					exportInvoiceHdr.getPortOfDischarge() != null ? exportInvoiceHdr.getPortOfDischarge() : "");
			parameters.put("countryOfOrigin",
					exportInvoiceHdr.getCountry() != null ? exportInvoiceHdr.getCountry() : "");

			parameters.put("portOfDischarge",
					exportInvoiceHdr.getPortOfDischarge() != null ? exportInvoiceHdr.getPortOfDischarge() : "");
//			Double totalAmt = exportInvoiceHdr.getExportInvoiceDetails().stream()
//					.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : (item.getBaseGsr().doubleValue() / 1000))
//							* (item.getInvoicedQty() == null ? 0.0 : (item.getInvoicedQty().doubleValue() * 1000)))
//					.sum();
//
//			totalAmt = Math.round(totalAmt * 100.0) / 100.0;
//
//			// Change Here
//			parameters.put("totalAmt", totalAmt);
			BigDecimal totalAmt = exportInvoiceHdr.getExportInvoiceDetails().stream().map(item -> {
				BigDecimal baseGsr = item.getBaseGsr() == null ? BigDecimal.ZERO : item.getBaseGsr();

				BigDecimal qty = (item.getInvoicedQty() == null
						|| item.getInvoicedQty().compareTo(BigDecimal.ZERO) <= 0) ? item.getQuantity()
								: item.getInvoicedQty();

				// (baseGsr / 1000) * (qty * 1000)
				return baseGsr.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP)
						.multiply(qty.multiply(BigDecimal.valueOf(1000)));
			}).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP); // ? 2 decimal here

			// convert to Double
			Double finalTotal = totalAmt.doubleValue();

			parameters.put("totalAmt", finalTotal);
			String amountInWords;
			if ("INR".equalsIgnoreCase(exportInvoiceHdr.getProformaInvoiceHdr().getCurrency())) {
				amountInWords = NumberToWords.convertToWords(totalAmt.longValue());
			} else {
				amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
			}
			parameters.put("amountInWords", amountInWords);

			String unit = exportInvoiceHdr.getExportInvoiceDetails().get(0).getUnit();
			parameters.put("unit", unit);

			StringBuilder companyAddress = new StringBuilder();
			companyAddress.append(invoiceCompany.getCompanyName()).append("\n")
					.append(invoiceCompany.getCompanyAddress()).append("\n").append("Ph.")
					.append(invoiceCompany.getContactNo() != null ? invoiceCompany.getContactNo() : "").append("\n")
					.append("State Name : ").append(invoiceCompany.getState().getStateName()).append(" Code : ")
					.append("").append("\n").append("CIN : ")
					.append(invoiceCompany.getCinNo() == null ? "" : invoiceCompany.getCinNo()).append("\n")
					.append("Email : ")
					.append(invoiceCompany.getContactEmail() != null ? invoiceCompany.getContactEmail() : "");

//			StringBuilder consigneeAddress = new StringBuilder();

//			consigneeAddress.append(exportInvoiceHdr.getDealers().getCustomerName().toUpperCase()).append("\n")
//					.append(exportInvoiceHdr.getDealers().getCustomerAddress()).append("\n").append("GSTIN/UIN : ")
//					.append(exportInvoiceHdr.getDealers().getCustomerGst()).append("\n").append("URP : ");

//			StringBuilder customerAddress = new StringBuilder();
//
//			customerAddress.append(exportInvoiceHdr.getCustomers().getCustomerName().toUpperCase()).append("\n")
//					.append(exportInvoiceHdr.getCustomers().getCustomerAddress());

			parameters.put("companyLocation", companyAddress.toString());
			String consigneeAddr = exportInvoiceHdr.getConsignee() == null ? "" : exportInvoiceHdr.getConsignee();
			String customerAddr = exportInvoiceHdr.getBuyer() == null ? "" : exportInvoiceHdr.getBuyer();
//			parameters.put("consigneeAddress", consigneeAddress.toString());
			parameters.put("consigneeName",
					"Consignee" + (exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("Consignee") ? "/Notify1"
							: exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("Consignee") ? "/Notify2" : ""));
			parameters.put("buyerName",
					"Buyer" + (exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("Buyer") ? "/Notify1"
							: exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("Buyer") ? "/Notify2" : ""));
			parameters.put("Notify1", (exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("New") ? "Notify1" : ""));
			parameters.put("Notify2", (exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("New") ? "Notify2" : ""));
			parameters.put("notify1Address",
					(exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("New") ? exportInvoiceHdr.getNotify1() : ""));
			parameters.put("notify2Address",
					(exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("New") ? exportInvoiceHdr.getNotify2() : ""));

			parameters.put("consigneeAddress", consigneeAddr);
			parameters.put("customerAddress", customerAddr);

			parameters.put("currency", exportInvoiceHdr.getProformaInvoiceHdr().getCurrency());
			if ("Bank Invoice".equalsIgnoreCase(exportInvoiceHdr.getInvoiceType())) {

				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowInsurance())) {
					parameters.put("insurance", Double.parseDouble(exportInvoiceHdr.getInsurance()));
				}
				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowOceanFreight())) {
					parameters.put("freight", exportInvoiceHdr.getOceanFreight().doubleValue());
				}
				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowCommision())) {
					parameters.put("commission", exportInvoiceHdr.getCommision().doubleValue());
				}
				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowFob())) {
					parameters.put("fob", exportInvoiceHdr.getFob().doubleValue());
				}
				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowDiscount())) {
					parameters.put("discount", exportInvoiceHdr.getDiscount().doubleValue());
				}
				parameters.put("totalCfr", totalAmt.doubleValue());
				// Change here
				String lcTerms = exportInvoiceHdr.getProformaInvoiceHdr().getLcTerms() != null
						? exportInvoiceHdr.getProformaInvoiceHdr().getLcTerms().replaceAll("<[^>]*>", "")
						: "";
				parameters.put("lcTerms", lcTerms);

//				StringBuilder bankDetails = new StringBuilder();
//				ProformaInvoiceHdr proformaInvoiceHdr = exportInvoiceHdr.getProformaInvoiceHdr();
//				if (proformaInvoiceHdr.getBankDetailId() != null && proformaInvoiceHdr.getBankDetailId() > 0) {
//					String bankName = proformaInvoiceHdr.getBankDetailMaster().getBankName();
//					String bankAddress = proformaInvoiceHdr.getBankDetailMaster().getAddress();
//
//					bankDetails.append("Bank Name : ").append(bankName).append("\n").append("Account No : ")
//							.append(proformaInvoiceHdr.getBankDetailMaster().getAccountNo()).append("\n")
//							.append("Swift Code  : ")
//							.append(proformaInvoiceHdr.getBankDetailMaster().getSwiftCode() != null
//									? proformaInvoiceHdr.getBankDetailMaster().getSwiftCode()
//									: "")
//							.append("\n").append("Bank Addr.  : ").append(bankAddress != null ? bankAddress : "");
//					parameters.put("bankDetails", bankDetails.toString());
//				} else {
//					parameters.put("bankDetails", "");
//				}
				String bankDetails = exportInvoiceHdr.getBuyerBank() == null ? "" : exportInvoiceHdr.getBuyerBank();
				parameters.put("bankDetails", bankDetails);
				StringBuilder bankDetails1 = new StringBuilder();
				if (exportInvoiceHdr.getProformaInvoiceHdr().getBankDetailMaster() != null) {
					BankDetailMaster bank = exportInvoiceHdr.getProformaInvoiceHdr().getBankDetailMaster();
					bankDetails1.append("Bank Name : ").append(bank.getBankName()).append("\n").append("Account No : ")
							.append(bank.getAccountNo()).append("\n").append("Bank Addr. : ")
							.append((bank.getAddress() == null ? "" : bank.getAddress())).append("\n")
							.append("IFSC Code : ").append((bank.getIfscCode() == null ? "" : bank.getIfscCode()))
							.append("\n").append("SWIFT Code : ")
							.append((bank.getSwiftCode() == null ? "" : bank.getSwiftCode()));
				}
				parameters.put("bankDetails1", bankDetails1.toString());
			}

			parameters.put("qty", exportInvoiceHdr.getExportInvoiceDetails().stream().map(item -> {
				BigDecimal qty = (item.getInvoicedQty() == null
						|| item.getInvoicedQty().compareTo(BigDecimal.ZERO) <= 0)
								? item.getQuantity().multiply(BigDecimal.valueOf(1000))
								: item.getInvoicedQty().multiply(new BigDecimal("1000"));
				return qty.setScale(2, RoundingMode.HALF_UP);
			}).reduce(BigDecimal.ZERO, BigDecimal::add));

			List<ExportInvoiceDetail> invoiceDetails = exportInvoiceHdr.getExportInvoiceDetails();
			List<Long> exportInvDetIds = exportInvoiceHdr.getExportInvoiceDetails().stream()
					.map(ExportInvoiceDetail::getExportInvoiceDetailId).collect(Collectors.toList());

			List<ContainerDetails> containerDetailsList = containerDetailRepo
					.findContainerDetailsWithExportInvoiceDetail(exportInvDetIds);

			StringBuilder containerSealBuilder = new StringBuilder();

			Set<String> uniqueValues = containerDetailsList.stream().map(cd -> {
				String container = cd.getContainerNo() == null ? "" : cd.getContainerNo();
				String seal = cd.getSealNo() == null ? "" : cd.getSealNo();
				return container + " / " + seal;
			}).collect(Collectors.toSet()); // ensures uniqueness

			uniqueValues.forEach(val -> containerSealBuilder.append(val).append(", "));

			// remove last comma
			if (containerSealBuilder.length() > 0) {
				containerSealBuilder.setLength(containerSealBuilder.length() - 2);
			}

			String noOfPackType = " ";
			int noOfPackingType = 0;
			boolean hasReel = false;
			boolean hasBundle = false;
			boolean hasPallet = false;
			boolean hasBulkPallet = false;
			int i = 0;
			for (ExportInvoiceDetail detail : invoiceDetails) {
				if (i == 0) {
					detail.setContainerNo(containerSealBuilder.toString());
					i++;
				} else {
					detail.setContainerNo("");
				}
//				String uom = detail.getUom() == null ? "" : detail.getUom();
//				BigDecimal sizeA = detail.getSizeA();
//				BigDecimal sizeB = detail.getSizeB();
//				if (uom.equalsIgnoreCase("Inch")) {
//					sizeA = detail.getSizeA1() != null
//							? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
//							: sizeA;
//					if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
//						sizeB = detail.getSizeB1() != null
//								? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
//								: sizeB;
//					}
//				}
//
//				StringBuilder desc = new StringBuilder();
//				desc.append(detail.getProductQuality() + " " + detail.getGsm() + " GSM").append("\n").append("SIZE ")
//						.append(sizeA);
//				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
//					desc.append(" X ").append(sizeB);
//				}
//				desc.append(" ").append(uom);

//				detail.setDescription(desc.toString());
				String desc = (detail.getNomenclature() != null ? detail.getNomenclature() : "");
				detail.setDescription(
						desc + "\n" + (detail.getHsnCode() == null ? "" : ("HS Code : " + detail.getHsnCode())));
//				detail.setQuantity(detail.getInvoicedQty() == null ? BigDecimal.ZERO
//						: detail.getInvoicedQty().multiply(new BigDecimal("1000")));
				BigDecimal qty = (detail.getInvoicedQty() == null
						|| detail.getInvoicedQty().compareTo(BigDecimal.ZERO) <= 0)
								? detail.getQuantity().multiply(BigDecimal.valueOf(1000))
								: detail.getInvoicedQty().multiply(BigDecimal.valueOf(1000));

				detail.setQuantity(qty.setScale(2, RoundingMode.HALF_UP));
				detail.setRate(detail.getBaseGsr() != null ? (detail.getBaseGsr().doubleValue() / 1000) : 0.0);
				BigDecimal qty1 = detail.getQuantity() == null ? BigDecimal.ZERO : detail.getQuantity();
				BigDecimal rate = detail.getRate() == null ? BigDecimal.ZERO : BigDecimal.valueOf(detail.getRate());

				BigDecimal total = qty1.multiply(rate).setScale(2, RoundingMode.HALF_UP);

				detail.setTotalAmt(total.doubleValue());
//				detail.setTotalAmt(detail.getQuantity().doubleValue() * detail.getRate());

				int noOf = 0;
				String packages = " ";

				List<ContainerDetails> containerDet = detail.getContainerDetails();
				if (!"Sheet".equalsIgnoreCase(detail.getModeOfPacking())) {
					packages += "Reels";
					noOf = containerDet.size();
					noOfPackingType += noOf;
					hasReel = true;
//					noOfPackType += "Reels";
				} else {
					noOf = containerDet.stream()
							.mapToInt(item -> item.getNoOfPacking() == null ? 0 : item.getNoOfPacking().intValue())
							.sum();
					packages += "Bundle".equalsIgnoreCase(detail.getModeOfPackaging()) ? "Bundles"
							: "Pallet".equalsIgnoreCase(detail.getModeOfPackaging()) ? "Pallets" : "Bulk Pallets";
					noOfPackingType += noOf;
					String mode = detail.getModeOfPackaging();

					if ("Bundle".equalsIgnoreCase(mode)) {
						hasBundle = true;
					} else if ("Pallet".equalsIgnoreCase(mode)) {
						hasPallet = true;
					} else {
						hasBulkPallet = true; // default case
					}
//					noOfPackType += packages;
				}
				// sum of no of packages
				detail.setNoOfBundles(noOf + packages);
			}

			int typeCount = 0;
			if (hasReel)
				typeCount++;
			if (hasBundle)
				typeCount++;
			if (hasPallet)
				typeCount++;
			if (hasBulkPallet)
				typeCount++;

			if (typeCount == 1) {
				if (hasReel)
					noOfPackType = "Reels";
				else if (hasBundle)
					noOfPackType = "Bundles";
				else if (hasPallet)
					noOfPackType = "Pallets";
				else if (hasBulkPallet)
					noOfPackType = "Bulk Pallets";
				parameters.put("noOfBundles", noOfPackingType + " " + noOfPackType);
			} else {
				noOfPackType = ""; // multiple types ? empty
				parameters.put("noOfBundles", "");
			}

//			parameters.put("noOfBundles", "");
			parameters.put("invoiceType", exportInvoiceHdr.getInvoiceType());

			JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
			parameters.put("dataset", datasource);

			JasperReport report;

			if ("Bank Invoice".equalsIgnoreCase(exportInvoiceHdr.getInvoiceType())) {
				report = JasperCompileManager
						.compileReport(getClass().getResourceAsStream("/reports/BankInvoice.jrxml"));
			} else if ("CFSInvoice".equalsIgnoreCase(exportInvoiceHdr.getInvoiceType())) {
				report = JasperCompileManager
						.compileReport(getClass().getResourceAsStream("/reports/CFSInvoice.jrxml"));
			} else {
				report = JasperCompileManager
						.compileReport(getClass().getResourceAsStream("/reports/CFSInvoice.jrxml"));
			}

			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
			byte[] pdfData = byteArrayOutputStream.toByteArray();
			return outputStream -> outputStream.write(pdfData);

		} catch (Exception e) {
			e.printStackTrace();
			throw e;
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

//	private void setCellValueForNumber(Row row, int colIndex, Object value) {
//		Cell cell = row.createCell(colIndex);
//		if (value == null)
//			cell.setCellValue(0);
//		else if (value instanceof Number)
//			cell.setCellValue(((Number) value).doubleValue());
//		else {
//			try {
//				cell.setCellValue(Double.parseDouble(value.toString()));
//			} catch (NumberFormatException e) {
//				cell.setCellValue(0); // fallback if parsing fails
//			}
//		}
//	}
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

	private BigDecimal scale2(BigDecimal value) {
		return value != null ? value.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
	}

	public StreamingResponseBody writeExcelPartial(List<Long> invoiceOrderIds) {

		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails();
//		List<Long> invoiceOrderIds = new ArrayList<Long>();
//		if (invoiceHdr.getFromDate() != null || invoiceHdr.getDealerDirectCustomer() != null
//				|| (invoiceHdr.getStatusId() != null && invoiceHdr.getStatusId() > 0)) {
//			invoiceOrderIds = searchInvoice(invoiceHdr).stream().map(item -> item.getInvoiceId())
//					.collect(Collectors.toList());
//		} else {
//			invoiceOrderIds = invoiceHdrRepo.findByStatusIdNotOrderByInvoiceDateDesc(50l).stream()
//					.map(item -> item.getInvoiceId()).collect(Collectors.toList());
//		}
		Workbook book = new XSSFWorkbook();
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
			Sheet sheet = book.createSheet("Invoice");
			String[] headers = { "Invoice No", "Invoice Date", "Voucher Type", "Sales Ledger", "Customer Name",
					"Customer Address", "Customer GST", "Consignee", "Consignee Address", "Consignee GST",
					"Delivery Note No.", "Delivery Note Date", "Buyer's Order No", "Buyer's Order Date",
					"Despatched Through", "Other Reference", "Terms Of Payment", "Terms Of Delivery", "Item Name",
					"Description Of goods", "HSN/SAC", "UOM", "Quantity", "Rate Per UOM", "Amount", "FSC is Applicable",
					"Discount 1 - Rebate", "Value", "Discount 2 - Reel", "Value", "Discount 3 - Consumer", "Value",
					"Discount 4 - CD", "Value", "Discount 5 - Special", "Value", "Discount 6 - Additional", "Value",
					"Discount 7 - Others", "Value", "Freight Ledger", "Value", "Insurance Ledger", "Value", "TCS",
					"Value", "CGST L.name", "CGST", "SGST L.name", "SGST", "IGST L.name", "IGST", "Rounding Off",
					"Net Amount" };
			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
				sheet.autoSizeColumn(i);
			}

			// Discount column mapping (priority order)
			Map<List<String>, DiscountColumn> discountColumnMap = new LinkedHashMap<>();

			discountColumnMap.put(Arrays.asList("additional", "trade"), new DiscountColumn(36, 37, "Trade Discount"));
			discountColumnMap.put(Arrays.asList("special"), new DiscountColumn(34, 35, "Special discount"));
			discountColumnMap.put(Arrays.asList("rebate"), new DiscountColumn(26, 27, "Rebate"));
			discountColumnMap.put(Arrays.asList("reel"), new DiscountColumn(28, 29, "Reel Discount On Sales"));
			discountColumnMap.put(Arrays.asList("consumer"),
					new DiscountColumn(30, 31, "Consumer Scheme Discount Sales"));

			// Others column
			DiscountColumn othersColumn = new DiscountColumn(38, 39, "Dealer Discount On Sales");

			Set<String> uniqueInvoiceNos = new HashSet<String>();

			if (invoiceOrderIds != null && invoiceOrderIds.size() > 0) {
				List<InvoiceDetail> invoiceDetails = invoiceDetailsRepo
						.findByInvoiceHdr_InvoiceIdInOrderByInvoiceHdr_InvoiceIdAsc(new HashSet<>(invoiceOrderIds));

				// Build map of last invoiceItemId per invoiceId
				Map<Long, Long> lastItemIdPerInvoice = new LinkedHashMap<>();
				for (InvoiceDetail invoiceDetail : invoiceDetails) {
					lastItemIdPerInvoice.put(invoiceDetail.getInvoiceHdr().getInvoiceId(),
							invoiceDetail.getInvoiceItemId());
				}

				for (InvoiceDetail invoiceDetail : invoiceDetails) {
					Row row = sheet.createRow(rowNum++);

					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();

					String invoiceNo = invoiceDetail.getInvoiceHdr().getInvoiceNo();
					setCellValue(row, 0, invoiceNo);
					setCellValueForDate(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
							dateTimeCellStyle);
					boolean isFirstRowForInvoice = uniqueInvoiceNos.add(invoiceNo);
					if (isFirstRowForInvoice) {
						String voucherType = (invoiceDetail.getInvoiceHdr().getVoucherMaster() != null
								&& invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType()
										: invoiceDetail.getInvoiceHdr().getSalesLedger();
						setCellValue(row, 2, voucherType); // Voucher Type
						setCellValue(row, 3, invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSalesLedgerName()); // Sales
																															// Ledger

						if (invoiceDetail.getInvoiceHdr().getCloneInvoiceId() != null
								&& invoiceDetail.getInvoiceHdr().getCloneInvoiceId() > 0) {
							setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
							setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
							setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
							setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getDeliveryAddress());
							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerAddress());
							setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());

						} else {
//							String deliveryAdd1 = invoiceDetail.getInvoiceHdr().getDeliveryAddress1();
							String deliveryAdd = invoiceDetail.getInvoiceHdr().getDeliveryAddress();
							if ("Self".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillTo())) {
								if (invoiceDetail.getInvoiceHdr().getTallyName() != null
										&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getTallyName());
								} else
									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr()); // Bill To
								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());

								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
								} else {
									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
										setCellValue(row, 7,
												invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
									} else {
										setCellValue(row, 7, "");
									}
								}

								setCellValue(row, 8, deliveryAdd); // Ship To

								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
								} else
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
							} else {
								setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());

								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
								} else {
									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
										if (invoiceDetail.getInvoiceHdr().getTallyName() != null
												&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
											setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getTallyName());
										} else
											setCellValue(row, 7,
													invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
									} else {
										setCellValue(row, 7, "");
									}
								}
								setCellValue(row, 8, deliveryAdd);

								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
								} else
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
							}

						}
						if (invoiceDetail.getInvoiceHdr().getCompanyId() == 2) {
							// Terms Of Delivery
							List<InvoiceHdr> invoiceHdrs = invoiceHdrRepo
									.findByCloneInvoiceIdAndStatusId(invoiceDetail.getInvoiceHdr().getInvoiceId(), 40L);
							StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
							if (!invoiceHdrs.isEmpty()) {
								dispatchFrom.append("GSTIN : ")
										.append(invoiceHdrs.get(0).getCompany().getGst() == null ? ""
												: invoiceHdrs.get(0).getCompany().getGst())
										.append("\n").append(invoiceHdrs.get(0).getCompany().getCompanyName())
										.append("\n").append(invoiceHdrs.get(0).getCompanyLocation());
							}
							setCellValue(row, 17, dispatchFrom);
						} else {
							setCellValue(row, 17, invoiceDetail.getInvoiceHdr().getTermsOfDelivery());
						}

						setCellValue(row, 10, invoiceDetail.getInvoiceHdr().getDeliveryNoteNo());
						setCellValueForDate(row, 11, invoiceDetail.getInvoiceHdr().getDeliveryNoteDate(), dateCellStyle,
								dateTimeCellStyle);
						setCellValue(row, 14, invoiceDetail.getInvoiceHdr().getVehicleNo());
						setCellValue(row, 16, invoiceDetail.getInvoiceHdr().getPaymentTerms());
						setCellValue(row, 25,
								invoiceDetail.getInvoiceHdr().getFscCertificateNo().equals("Yes")
										? fscDetails.replace(",", "")
										: "");

						String unit = (invoiceDetail.getUnit() == null || invoiceDetail.getUnit().trim().isEmpty())
								? invoiceDetail.getInvoiceHdr().getUnit()
								: invoiceDetail.getUnit();
						if ("PM 1".equalsIgnoreCase(unit) || "PM 3".equalsIgnoreCase(unit)) {
							setCellValue(row, 40, "Lorry Freight - Received");
						} else
							setCellValue(row, 40, "Lorry Freight - Outward");
						BigDecimal freight = invoiceDetail.getInvoiceHdr().getFreightAmount() == null ? BigDecimal.ZERO
								: invoiceDetail.getInvoiceHdr().getFreightAmount();
						freight = freight.setScale(2, RoundingMode.HALF_UP);
						setCellValueForNumber(row, 41, freight, decimalStyle, productCategoryId);

						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							setCellValue(row, 42, "");
							setCellValueForNumber(row, 43, BigDecimal.ZERO, decimalStyle, productCategoryId);

						} else {
							BigDecimal insuranceAmt = invoiceDetail.getInvoiceHdr().getInsuranceAmount() == null
									? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getInsuranceAmount();
							setCellValue(row, 42, "Insurance " + insuranceAmt.doubleValue() + " %");

							BigDecimal totalAmt = BigDecimal.valueOf(invoiceDetail.getInvoiceHdr().getInvoiceDetails()
									.stream().map(InvoiceDetail::getTotalAmt).reduce(0.0, Double::sum));

							BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
							setCellValueForNumber(row, 43, insuranceValue.setScale(2, RoundingMode.DOWN), decimalStyle,
									productCategoryId);
						}

						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							BigDecimal tcsPer = invoiceDetail.getInvoiceHdr().getTcsPercentage() == null
									? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getTcsPercentage();
							setCellValue(row, 44, "TCS- " + tcsPer.doubleValue() + " %");

							BigDecimal tcs = invoiceDetail.getInvoiceHdr().getTcs() == null ? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getTcs();

							setCellValueForNumber(row, 45, tcs.setScale(2, RoundingMode.DOWN), decimalStyle,
									productCategoryId);
						} else {
							setCellValue(row, 44, "");
							setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
						}

						String cgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getCgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getCgstLedgerName()
										: "";
						setCellValue(row, 46, cgstLedgerName);
						setCellValueForNumber(row, 47, scale2(invoiceDetail.getInvoiceHdr().getCgst()), decimalStyle,
								productCategoryId);

						String sgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getSgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSgstLedgerName()
										: "";
						setCellValue(row, 48, sgstLedgerName);
						setCellValueForNumber(row, 49, scale2(invoiceDetail.getInvoiceHdr().getSgst()), decimalStyle,
								productCategoryId);

						String igstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getIgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getIgstLedgerName()
										: "";
						setCellValue(row, 50, igstLedgerName);
						setCellValueForNumber(row, 51, scale2(invoiceDetail.getInvoiceHdr().getIgst()), decimalStyle,
								productCategoryId);
						BigDecimal roundedOff = BigDecimal.ZERO;
						// Set values
						setCellValueForNumber(row, 52, roundedOff, decimalStyle, productCategoryId);

						setCellValueForNumber(row, 53, scale2(invoiceDetail.getInvoiceHdr().getNetAmt()), decimalStyle,
								productCategoryId);

						BigDecimal cdAmount = invoiceDetail.getInvoiceHdr().getCashDiscount();
						Double cdPercentage = invoiceDetail.getInvoiceHdr().getCashDiscountPercentage();

						if (cdPercentage != null && cdPercentage > 0 && cdAmount != null
								&& cdAmount.compareTo(BigDecimal.ZERO) > 0) {

							cdAmount = cdAmount.setScale(2, RoundingMode.HALF_UP);

							setCellValue(row, 32, "Cash Discount On Sales");
							setCellValueForNumber(row, 33, cdAmount, decimalStyle, productCategoryId);
						}

					} else {
						setCellValue(row, 2, "");
						setCellValue(row, 3, "");
						setCellValue(row, 4, "");
						setCellValue(row, 5, "");
						setCellValue(row, 6, "");
						setCellValue(row, 7, "");
						setCellValue(row, 8, "");
						setCellValue(row, 9, "");
						setCellValue(row, 10, "");
						setCellValue(row, 11, "");
						setCellValue(row, 14, "");
						setCellValue(row, 16, "");
						setCellValue(row, 17, "");
						setCellValue(row, 25, "");
						setCellValue(row, 40, "");
						setCellValue(row, 41, "");
						setCellValue(row, 42, "");
						setCellValue(row, 43, "");

						setCellValue(row, 44, "");
						setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);

						// Comment this
						setCellValue(row, 46, "");
						setCellValueForNumber(row, 47, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValue(row, 48, "");
						setCellValueForNumber(row, 49, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValue(row, 50, "");
						setCellValueForNumber(row, 51, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValueForNumber(row, 52, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValueForNumber(row, 53, BigDecimal.ZERO, decimalStyle, productCategoryId);
					}

					setCellValue(row, 12, invoiceDetail.getPoNumber()); // changed -> order id
					setCellValueForDate(row, 13, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 15, "");

					StringBuilder desc = new StringBuilder();
					StringBuilder itemName = new StringBuilder();

					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						desc.append(invoiceDetail.getProductQuality());
						itemName.append(invoiceDetail.getProductQuality());
					} else {
						String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
								? invoiceDetail.getUom().toUpperCase()
								: "CM";
						BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
								invoiceDetail.getInvoiceHdr().getProductCategoryId());
						BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
								invoiceDetail.getInvoiceHdr().getProductCategoryId());

						// Set the Product Name
						BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
						gsm = new BigDecimal(gsm.toPlainString());
						// -----------------------------------------------------------------------------
						itemName.append(invoiceDetail.getProduct().getQuality()).append(" ");
						itemName.append(gsm).append(" GSM ");
						if (invoiceDetail.getSizeB() != null
								&& invoiceDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
							desc.append(sizeA).append("X").append(sizeB).append(" ")
									.append(invoiceDetail.getReamWeight()).append("X")
									.append(invoiceDetail.getNoOfReams()).append(" ");
							if (invoiceDetail.getLotNo() != null) {
								desc.append(invoiceDetail.getLotNo()).append(" ");
							}
							desc.append("NO OF BNDL-").append(invoiceDetail.getNoOfBundles());
							if (invoiceDetail.getAdditionalNoOfReams() != null
									&& (invoiceDetail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
								desc.append("+1X").append(invoiceDetail.getAdditionalNoOfReams());
							}
						} else {
							desc.append("SIZE ").append(sizeA).append(uom).append(" ").append("TOTAL REELs: ")
									.append(invoiceDetail.getNoOfreels()).append(" NOS");
						}

					}
					Long lastItemId = lastItemIdPerInvoice.get(invoiceDetail.getInvoiceHdr().getInvoiceId());
					boolean isLastLine = invoiceDetail.getInvoiceItemId().equals(lastItemId);
					if (isLastLine && invoiceDetail.getInvoiceHdr().getInsurance() != null
							&& invoiceDetail.getInvoiceHdr().getInsurance().equals("No")
							&& invoiceDetail.getInvoiceHdr().getInsuranceNo() != null
							&& !invoiceDetail.getInvoiceHdr().getInsuranceNo().isEmpty()) {
						desc.append(" Insurance No : ").append(invoiceDetail.getInvoiceHdr().getInsuranceNo());
					}
					setCellValue(row, 18, itemName.toString());
					setCellValue(row, 19, desc.toString());

					setCellValue(row, 20, invoiceDetail.getHsncode());
					if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
							|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
						setCellValue(row, 21, "Kgs");
					} else
						setCellValue(row, 21,
								(invoiceDetail.getUom() == null || invoiceDetail.getUom().isEmpty()
										|| "CM".equalsIgnoreCase(invoiceDetail.getUom())
										|| "Inches".equalsIgnoreCase(invoiceDetail.getUom())) ? "Kgs"
												: invoiceDetail.getUom());

					BigDecimal qty = BigDecimal.ZERO;
					BigDecimal stdPrice = BigDecimal.ZERO;

					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
								|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							qty = invoiceDetail.getQuantity() != null
									? invoiceDetail.getQuantity().multiply(BigDecimal.valueOf(1000))
									: BigDecimal.ZERO;
							stdPrice = invoiceDetail.getStdPrice() != null
									? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(
											BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP)
									: BigDecimal.ZERO;
						} else {
							qty = invoiceDetail.getQuantity() != null ? invoiceDetail.getQuantity() : BigDecimal.ZERO;
							stdPrice = invoiceDetail.getStdPrice() != null
									? BigDecimal.valueOf(invoiceDetail.getStdPrice())
									: BigDecimal.ZERO;
						}
					} else {
						qty = (invoiceDetail.getModeOfPacking() == null
								|| invoiceDetail.getModeOfPacking().trim().isEmpty()
								|| invoiceDetail.getModeOfPacking().equalsIgnoreCase("Reel"))
										? (invoiceDetail.getReelWeight() != null ? invoiceDetail.getReelWeight()
												: BigDecimal.ZERO)
										: (invoiceDetail.getLoadedWeight() != null ? invoiceDetail.getLoadedWeight()
												: BigDecimal.ZERO);

						stdPrice = invoiceDetail.getStdPrice() != null
								? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(BigDecimal.valueOf(1000))
								: BigDecimal.ZERO;
					}

					// ? Apply 2 decimal rounding
					qty = qty.setScale(2, RoundingMode.HALF_UP);
					stdPrice = stdPrice.setScale(2, RoundingMode.HALF_UP);

					// ? Total calculation with rounding
					BigDecimal total = qty.multiply(stdPrice).setScale(2, RoundingMode.HALF_UP);

					// ? Set values
					setCellValueForNumber(row, 22, qty, decimalStyle, productCategoryId);
					setCellValueForNumber(row, 23, stdPrice.doubleValue(), decimalStyle, productCategoryId);
					setCellValueForNumber(row, 24, total.doubleValue(), decimalStyle, productCategoryId);

					// Fetch discounts
					List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo
							.findByInvoiceItemId(invoiceDetail.getInvoiceItemId());

					// ?? Accumulator for Others
					BigDecimal othersTotal = BigDecimal.ZERO;
					StringBuilder othersNames = new StringBuilder();

					for (InvoiceDiscount discount : invoiceDiscounts) {

						String discountName = discount.getDiscountName();
						Double discountAmount = discount.getDiscountAmount();

						BigDecimal discountValue = discountAmount != null
								? BigDecimal.valueOf(discountAmount).setScale(2, RoundingMode.HALF_UP)
								: BigDecimal.ZERO;
						String discountNameLower = discountName.toLowerCase();

						boolean matched = false;

						for (Map.Entry<List<String>, DiscountColumn> entry : discountColumnMap.entrySet()) {

							DiscountColumn column = entry.getValue();

							for (String key : entry.getKey()) {

								if (discountNameLower.contains(key)) {

//									setCellValue(row, column.getNameCol(), discountName);
//									setCellValue(row, column.getNameCol(), column.getDiscountName());
									String finalName = column.getDiscountName();

									if (discountNameLower.contains("additional")) {
										finalName = "Additional Special Discount";
									} else if (discountNameLower.contains("trade")) {
										finalName = "Trade Discount";
									}

									setCellValue(row, column.getNameCol(), finalName);
									setCellValueForNumber(row, column.getValueCol(), discountValue.doubleValue(),
											decimalStyle, productCategoryId);

									matched = true;
									break;
								}
							}

							if (matched) {
								break;
							}
						}

//						// fallback ? Others column
//						if (!matched) {
//							setCellValue(row, othersColumn.getNameCol(), discountName);
//							setCellValueForNumber(row, othersColumn.getValueCol(), discountAmount, decimalStyle,
//									productCategoryId);
//						}
						// ? Collect unmatched discounts
						if (!matched) {
							othersTotal = othersTotal.add(discountValue);

							if (othersNames.length() > 0) {
								othersNames.append(", ");
							}
							othersNames.append(discountName);
						}
					}
					// ? Set Others column ONCE
					if (othersTotal.compareTo(BigDecimal.ZERO) > 0) {
//						setCellValue(row, othersColumn.getNameCol(), othersNames.toString());
						setCellValue(row, othersColumn.getNameCol(), "Dealer Discount On Sales");

						setCellValueForNumber(row, othersColumn.getValueCol(), othersTotal.doubleValue(), decimalStyle,
								productCategoryId);
					}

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

	public StreamingResponseBody writeExcelWithUnit(InvoiceHdr invoiceHdr) {

		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails();
		List<Long> invoiceOrderIds = new ArrayList<Long>();
		if (invoiceHdr.getFromDate() != null || invoiceHdr.getDealerDirectCustomer() != null
				|| (invoiceHdr.getStatusId() != null && invoiceHdr.getStatusId() > 0)) {
			invoiceOrderIds = searchInvoice(invoiceHdr).stream().map(item -> item.getInvoiceId())
					.collect(Collectors.toList());
		} else {
			invoiceOrderIds = invoiceHdrRepo.findByStatusIdNotOrderByInvoiceDateDesc(50l).stream()
					.map(item -> item.getInvoiceId()).collect(Collectors.toList());
		}
		Workbook book = new XSSFWorkbook();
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
//			Quantity22
			Sheet sheet = book.createSheet("Invoice");
			String[] headers = { "Invoice No", "Invoice Date", "Voucher Type", "Sales Ledger", "Customer Name",
					"Customer Address", "Customer GST", "Consignee", "Consignee Address", "Consignee GST",
					"Delivery Note No.", "Delivery Note Date", "Buyer's Order No", "Buyer's Order Date",
					"Despatched Through", "Other Reference", "Terms Of Payment", "Terms Of Delivery", "Item Name",
					"Description Of goods", "HSN/SAC", "UOM", "Quantity", "Rate Per UOM", "Amount", "FSC is Applicable",
					"Discount 1 - Rebate", "Value", "Discount 2 - Reel", "Value", "Discount 3 - Consumer", "Value",
					"Discount 4 - CD", "Value", "Discount 5 - Special", "Value", "Discount 6 - Additional", "Value",
					"Discount 7 - Others", "Value", "Freight Ledger", "Value", "Insurance Ledger", "Value", "TCS",
					"Value", "CGST L.name", "CGST", "SGST L.name", "SGST", "IGST L.name", "IGST", "Rounding Off",
					"Net Amount", "Unit" };
			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
				sheet.autoSizeColumn(i);
			}

			// Discount column mapping (priority order)
			Map<List<String>, DiscountColumn> discountColumnMap = new LinkedHashMap<>();

			discountColumnMap.put(Arrays.asList("additional", "trade"), new DiscountColumn(36, 37, "Trade Discount"));
			discountColumnMap.put(Arrays.asList("special"), new DiscountColumn(34, 35, "Special discount"));
			discountColumnMap.put(Arrays.asList("rebate"), new DiscountColumn(26, 27, "Rebate"));
			discountColumnMap.put(Arrays.asList("reel"), new DiscountColumn(28, 29, "Reel Discount On Sales"));
			discountColumnMap.put(Arrays.asList("consumer"),
					new DiscountColumn(30, 31, "Consumer Scheme Discount Sales"));

			// Others column
			DiscountColumn othersColumn = new DiscountColumn(38, 39, "Dealer Discount On Sales");

			Set<String> uniqueInvoiceNos = new HashSet<String>();

			if (invoiceOrderIds != null && invoiceOrderIds.size() > 0) {
				List<InvoiceDetail> invoiceDetails = invoiceDetailsRepo
						.findByInvoiceHdr_InvoiceIdInOrderByInvoiceHdr_InvoiceIdAsc(new HashSet<>(invoiceOrderIds));

				// Build map of last invoiceItemId per invoiceId
				Map<Long, Long> lastItemIdPerInvoice = new LinkedHashMap<>();
				for (InvoiceDetail invoiceDetail : invoiceDetails) {
					lastItemIdPerInvoice.put(invoiceDetail.getInvoiceHdr().getInvoiceId(),
							invoiceDetail.getInvoiceItemId());
				}

				for (InvoiceDetail invoiceDetail : invoiceDetails) {
					Row row = sheet.createRow(rowNum++);

					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();

					String invoiceNo = invoiceDetail.getInvoiceHdr().getInvoiceNo();
					setCellValue(row, 0, invoiceNo);
					setCellValueForDate(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
							dateTimeCellStyle);
					boolean isFirstRowForInvoice = uniqueInvoiceNos.add(invoiceNo);
					if (isFirstRowForInvoice) {
						String voucherType = (invoiceDetail.getInvoiceHdr().getVoucherMaster() != null
								&& invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType()
										: invoiceDetail.getInvoiceHdr().getSalesLedger();
						setCellValue(row, 2, voucherType); // Voucher Type
						setCellValue(row, 3, invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSalesLedgerName()); // Sales
																															// Ledger

						if (invoiceDetail.getInvoiceHdr().getCloneInvoiceId() != null
								&& invoiceDetail.getInvoiceHdr().getCloneInvoiceId() > 0) {
							setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
							setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
							setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
							setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getDeliveryAddress());
							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerAddress());
							setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());

						} else {
//							String deliveryAdd1 = invoiceDetail.getInvoiceHdr().getDeliveryAddress1();
							String deliveryAdd = invoiceDetail.getInvoiceHdr().getDeliveryAddress();
							if ("Self".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillTo())) {
								if (invoiceDetail.getInvoiceHdr().getTallyName() != null
										&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getTallyName());
								} else
									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr()); // Bill To
								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());

								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
								} else {
									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
										setCellValue(row, 7,
												invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
									} else {
										setCellValue(row, 7, "");
									}
								}

								setCellValue(row, 8, deliveryAdd); // Ship To

								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
								} else
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
							} else {
								setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());

								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
								} else {
									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
										if (invoiceDetail.getInvoiceHdr().getTallyName() != null
												&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
											setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getTallyName());
										} else
											setCellValue(row, 7,
													invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
									} else {
										setCellValue(row, 7, "");
									}
								}
								setCellValue(row, 8, deliveryAdd);

								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
								} else
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
							}

						}
						if (invoiceDetail.getInvoiceHdr().getCompanyId() == 2) {
							// Terms Of Delivery
							List<InvoiceHdr> invoiceHdrs = invoiceHdrRepo
									.findByCloneInvoiceIdAndStatusId(invoiceDetail.getInvoiceHdr().getInvoiceId(), 40L);
							StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
							if (!invoiceHdrs.isEmpty()) {
								dispatchFrom.append("GSTIN : ")
										.append(invoiceHdrs.get(0).getCompany().getGst() == null ? ""
												: invoiceHdrs.get(0).getCompany().getGst())
										.append("\n").append(invoiceHdrs.get(0).getCompany().getCompanyName())
										.append("\n").append(invoiceHdrs.get(0).getCompanyLocation());
							}
							setCellValue(row, 17, dispatchFrom);
						} else {
							setCellValue(row, 17, invoiceDetail.getInvoiceHdr().getTermsOfDelivery());
						}

						setCellValue(row, 10, invoiceDetail.getInvoiceHdr().getDeliveryNoteNo());
						setCellValueForDate(row, 11, invoiceDetail.getInvoiceHdr().getDeliveryNoteDate(), dateCellStyle,
								dateTimeCellStyle);
						setCellValue(row, 14, invoiceDetail.getInvoiceHdr().getVehicleNo());
						setCellValue(row, 16, invoiceDetail.getInvoiceHdr().getPaymentTerms());
						setCellValue(row, 25,
								invoiceDetail.getInvoiceHdr().getFscCertificateNo().equals("Yes")
										? fscDetails.replace(",", "")
										: "");
						String unit = (invoiceDetail.getUnit() == null || invoiceDetail.getUnit().trim().isEmpty())
								? invoiceDetail.getInvoiceHdr().getUnit()
								: invoiceDetail.getUnit();
						if ("PM 1".equalsIgnoreCase(unit) || "PM 3".equalsIgnoreCase(unit)) {
							setCellValue(row, 40, "Lorry Freight - Received");
						} else
							setCellValue(row, 40, "Lorry Freight - Outward");

						BigDecimal freight = invoiceDetail.getInvoiceHdr().getFreightAmount() == null ? BigDecimal.ZERO
								: invoiceDetail.getInvoiceHdr().getFreightAmount();
						freight = freight.setScale(2, RoundingMode.HALF_UP);
						setCellValueForNumber(row, 41, freight, decimalStyle, productCategoryId);

						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							setCellValue(row, 42, "");
							setCellValueForNumber(row, 43, BigDecimal.ZERO, decimalStyle, productCategoryId);

						} else {
							BigDecimal insuranceAmt = invoiceDetail.getInvoiceHdr().getInsuranceAmount() == null
									? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getInsuranceAmount();
							setCellValue(row, 42, "Insurance " + insuranceAmt.doubleValue() + " %");

							BigDecimal totalAmt = BigDecimal.valueOf(invoiceDetail.getInvoiceHdr().getInvoiceDetails()
									.stream().map(InvoiceDetail::getTotalAmt).reduce(0.0, Double::sum));

							BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
							setCellValueForNumber(row, 43, insuranceValue.setScale(2, RoundingMode.DOWN), decimalStyle,
									productCategoryId);
						}

						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							BigDecimal tcsPer = invoiceDetail.getInvoiceHdr().getTcsPercentage() == null
									? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getTcsPercentage();
							setCellValue(row, 44, "TCS- " + tcsPer.doubleValue() + " %");

							BigDecimal tcs = invoiceDetail.getInvoiceHdr().getTcs() == null ? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getTcs();

							setCellValueForNumber(row, 45, tcs.setScale(2, RoundingMode.DOWN), decimalStyle,
									productCategoryId);
						} else {
							setCellValue(row, 44, "");
							setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
						}

						String cgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getCgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getCgstLedgerName()
										: "";
						setCellValue(row, 46, cgstLedgerName);
						setCellValueForNumber(row, 47, scale2(invoiceDetail.getInvoiceHdr().getCgst()), decimalStyle,
								productCategoryId);

						String sgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getSgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSgstLedgerName()
										: "";
						setCellValue(row, 48, sgstLedgerName);
						setCellValueForNumber(row, 49, scale2(invoiceDetail.getInvoiceHdr().getSgst()), decimalStyle,
								productCategoryId);

						String igstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getIgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getIgstLedgerName()
										: "";
						setCellValue(row, 50, igstLedgerName);
						setCellValueForNumber(row, 51, scale2(invoiceDetail.getInvoiceHdr().getIgst()), decimalStyle,
								productCategoryId);
						BigDecimal roundedOff = BigDecimal.ZERO;
						// Set values
						setCellValueForNumber(row, 52, roundedOff, decimalStyle, productCategoryId);

						setCellValueForNumber(row, 53, scale2(invoiceDetail.getInvoiceHdr().getNetAmt()), decimalStyle,
								productCategoryId);

						BigDecimal cdAmount = invoiceDetail.getInvoiceHdr().getCashDiscount();
						Double cdPercentage = invoiceDetail.getInvoiceHdr().getCashDiscountPercentage();

						if (cdPercentage != null && cdPercentage > 0 && cdAmount != null
								&& cdAmount.compareTo(BigDecimal.ZERO) > 0) {

							cdAmount = cdAmount.setScale(2, RoundingMode.HALF_UP);

							setCellValue(row, 32, "Cash Discount On Sales");
							setCellValueForNumber(row, 33, cdAmount, decimalStyle, productCategoryId);
						}

					} else {
						setCellValue(row, 2, "");
						setCellValue(row, 3, "");
						setCellValue(row, 4, "");
						setCellValue(row, 5, "");
						setCellValue(row, 6, "");
						setCellValue(row, 7, "");
						setCellValue(row, 8, "");
						setCellValue(row, 9, "");
						setCellValue(row, 10, "");
						setCellValue(row, 11, "");
						setCellValue(row, 14, "");
						setCellValue(row, 16, "");
						setCellValue(row, 17, "");
						setCellValue(row, 25, "");
						setCellValue(row, 40, "");
						setCellValue(row, 41, "");
						setCellValue(row, 42, "");
						setCellValue(row, 43, "");

						setCellValue(row, 44, "");
						setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);

						// Comment this
						setCellValue(row, 46, "");
						setCellValueForNumber(row, 47, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValue(row, 48, "");
						setCellValueForNumber(row, 49, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValue(row, 50, "");
						setCellValueForNumber(row, 51, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValueForNumber(row, 52, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValueForNumber(row, 53, BigDecimal.ZERO, decimalStyle, productCategoryId);
					}

					setCellValue(row, 12, invoiceDetail.getPoNumber()); // changed -> order id
					setCellValueForDate(row, 13, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 15, "");
					setCellValue(row, 54, invoiceDetail.getUnit());

					StringBuilder desc = new StringBuilder();
					StringBuilder itemName = new StringBuilder();

					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						desc.append(invoiceDetail.getProductQuality());
						itemName.append(invoiceDetail.getProductQuality());
					} else {
						String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
								? invoiceDetail.getUom().toUpperCase()
								: "CM";
						BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
								invoiceDetail.getInvoiceHdr().getProductCategoryId());
						BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
								invoiceDetail.getInvoiceHdr().getProductCategoryId());

						// Set the Product Name
						BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
						gsm = new BigDecimal(gsm.toPlainString());
						// -----------------------------------------------------------------------------
						itemName.append(invoiceDetail.getProduct().getQuality()).append(" ");
						itemName.append(gsm).append(" GSM ");
						if (invoiceDetail.getSizeB() != null
								&& invoiceDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
							desc.append(sizeA).append("X").append(sizeB).append(" ")
									.append(invoiceDetail.getReamWeight()).append("X")
									.append(invoiceDetail.getNoOfReams()).append(" ");
							if (invoiceDetail.getLotNo() != null) {
								desc.append(invoiceDetail.getLotNo()).append(" ");
							}
							desc.append("NO OF BNDL-").append(invoiceDetail.getNoOfBundles());
							if (invoiceDetail.getAdditionalNoOfReams() != null
									&& (invoiceDetail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
								desc.append("+1X").append(invoiceDetail.getAdditionalNoOfReams());
							}
						} else {
							desc.append("SIZE ").append(sizeA).append(uom).append(" ").append("TOTAL REELs: ")
									.append(invoiceDetail.getNoOfreels()).append(" NOS");
						}

					}
					Long lastItemId = lastItemIdPerInvoice.get(invoiceDetail.getInvoiceHdr().getInvoiceId());
					boolean isLastLine = invoiceDetail.getInvoiceItemId().equals(lastItemId);
					if (isLastLine && invoiceDetail.getInvoiceHdr().getInsurance() != null
							&& invoiceDetail.getInvoiceHdr().getInsurance().equals("No")
							&& invoiceDetail.getInvoiceHdr().getInsuranceNo() != null
							&& !invoiceDetail.getInvoiceHdr().getInsuranceNo().isEmpty()) {
						desc.append(" Insurance No : ").append(invoiceDetail.getInvoiceHdr().getInsuranceNo());
					}
					setCellValue(row, 18, itemName.toString());
					setCellValue(row, 19, desc.toString());

					setCellValue(row, 20, invoiceDetail.getHsncode());
					if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
							|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
						setCellValue(row, 21, "Kgs");
					} else
						setCellValue(row, 21,
								(invoiceDetail.getUom() == null || invoiceDetail.getUom().isEmpty()
										|| "CM".equalsIgnoreCase(invoiceDetail.getUom())
										|| "Inches".equalsIgnoreCase(invoiceDetail.getUom())) ? "Kgs"
												: invoiceDetail.getUom());

					BigDecimal qty = BigDecimal.ZERO;
					BigDecimal stdPrice = BigDecimal.ZERO;

					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
								|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							qty = invoiceDetail.getQuantity() != null
									? invoiceDetail.getQuantity().multiply(BigDecimal.valueOf(1000))
									: BigDecimal.ZERO;
							stdPrice = invoiceDetail.getStdPrice() != null
									? BigDecimal.valueOf(invoiceDetail.getStdPrice())
									: BigDecimal.ZERO;
						} else {
							qty = invoiceDetail.getQuantity() != null ? invoiceDetail.getQuantity() : BigDecimal.ZERO;
							stdPrice = invoiceDetail.getStdPrice() != null
									? BigDecimal.valueOf(invoiceDetail.getStdPrice())
									: BigDecimal.ZERO;
						}
					} else {
						qty = (invoiceDetail.getModeOfPacking() == null
								|| invoiceDetail.getModeOfPacking().trim().isEmpty()
								|| invoiceDetail.getModeOfPacking().equalsIgnoreCase("Reel"))
										? (invoiceDetail.getReelWeight() != null ? invoiceDetail.getReelWeight()
												: BigDecimal.ZERO)
										: (invoiceDetail.getLoadedWeight() != null ? invoiceDetail.getLoadedWeight()
												: BigDecimal.ZERO);

						stdPrice = invoiceDetail.getStdPrice() != null
								? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(BigDecimal.valueOf(1000))
								: BigDecimal.ZERO;
					}

					// ? Apply 2 decimal rounding
					qty = qty.setScale(2, RoundingMode.HALF_UP);
					stdPrice = stdPrice.setScale(2, RoundingMode.HALF_UP);

					// ? Total calculation with rounding
					BigDecimal total = qty.multiply(stdPrice).setScale(2, RoundingMode.HALF_UP);

					// ? Set values
					setCellValueForNumber(row, 22, qty, decimalStyle, productCategoryId);
					setCellValueForNumber(row, 23, stdPrice.doubleValue(), decimalStyle, productCategoryId);
					setCellValueForNumber(row, 24, total.doubleValue(), decimalStyle, productCategoryId);

					// Fetch discounts
					List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo
							.findByInvoiceItemId(invoiceDetail.getInvoiceItemId());

					// ?? Accumulator for Others
					BigDecimal othersTotal = BigDecimal.ZERO;
					StringBuilder othersNames = new StringBuilder();

					for (InvoiceDiscount discount : invoiceDiscounts) {

						String discountName = discount.getDiscountName();
						Double discountAmount = discount.getDiscountAmount();

						BigDecimal discountValue = discountAmount != null
								? BigDecimal.valueOf(discountAmount).setScale(2, RoundingMode.HALF_UP)
								: BigDecimal.ZERO;
						String discountNameLower = discountName.toLowerCase();

						boolean matched = false;

						for (Map.Entry<List<String>, DiscountColumn> entry : discountColumnMap.entrySet()) {

							DiscountColumn column = entry.getValue();

							for (String key : entry.getKey()) {

								if (discountNameLower.contains(key)) {

//									setCellValue(row, column.getNameCol(), discountName);
//									setCellValue(row, column.getNameCol(), column.getDiscountName());
									String finalName = column.getDiscountName();

									if (discountNameLower.contains("additional")) {
										finalName = "Additional Special Discount";
									} else if (discountNameLower.contains("trade")) {
										finalName = "Trade Discount";
									}

									setCellValue(row, column.getNameCol(), finalName);
									setCellValueForNumber(row, column.getValueCol(), discountValue.doubleValue(),
											decimalStyle, productCategoryId);

									matched = true;
									break;
								}
							}

							if (matched) {
								break;
							}
						}

//						// fallback ? Others column
//						if (!matched) {
//							setCellValue(row, othersColumn.getNameCol(), discountName);
//							setCellValueForNumber(row, othersColumn.getValueCol(), discountAmount, decimalStyle,
//									productCategoryId);
//						}
						// ? Collect unmatched discounts
						if (!matched) {
							othersTotal = othersTotal.add(discountValue);

							if (othersNames.length() > 0) {
								othersNames.append(", ");
							}
							othersNames.append(discountName);
						}
					}
					// ? Set Others column ONCE
					if (othersTotal.compareTo(BigDecimal.ZERO) > 0) {
//						setCellValue(row, othersColumn.getNameCol(), othersNames.toString());
						setCellValue(row, othersColumn.getNameCol(), "Dealer Discount On Sales");

						setCellValueForNumber(row, othersColumn.getValueCol(), othersTotal.doubleValue(), decimalStyle,
								productCategoryId);
					}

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

	public StreamingResponseBody writeExcel(InvoiceHdr invoiceHdr) {

		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails();
		List<Long> invoiceOrderIds = new ArrayList<Long>();
		if (invoiceHdr.getFromDate() != null || invoiceHdr.getDealerDirectCustomer() != null
				|| (invoiceHdr.getStatusId() != null && invoiceHdr.getStatusId() > 0)) {
			invoiceOrderIds = searchInvoice(invoiceHdr).stream().map(item -> item.getInvoiceId())
					.collect(Collectors.toList());
		} else {
			invoiceOrderIds = invoiceHdrRepo.findByStatusIdNotOrderByInvoiceDateDesc(50l).stream()
					.map(item -> item.getInvoiceId()).collect(Collectors.toList());
		}
		Workbook book = new XSSFWorkbook();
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
			Sheet sheet = book.createSheet("Invoice");
			String[] headers = { "Invoice No", "Invoice Date", "Voucher Type", "Sales Ledger", "Customer Name",
					"Customer Address", "Customer GST", "Consignee", "Consignee Address", "Consignee GST",
					"Delivery Note No.", "Delivery Note Date", "Buyer's Order No", "Buyer's Order Date",
					"Despatched Through", "Other Reference", "Terms Of Payment", "Terms Of Delivery", "Item Name",
					"Description Of goods", "HSN/SAC", "UOM", "Quantity", "Rate Per UOM", "Amount", "FSC is Applicable",
					"Discount 1 - Rebate", "Value", "Discount 2 - Reel", "Value", "Discount 3 - Consumer", "Value",
					"Discount 4 - CD", "Value", "Discount 5 - Special", "Value", "Discount 6 - Additional", "Value",
					"Discount 7 - Others", "Value", "Freight Ledger", "Value", "Insurance Ledger", "Value", "TCS",
					"Value", "CGST L.name", "CGST", "SGST L.name", "SGST", "IGST L.name", "IGST", "Rounding Off",
					"Net Amount" };
			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
				sheet.autoSizeColumn(i);
			}

			// Discount column mapping (priority order)
			Map<List<String>, DiscountColumn> discountColumnMap = new LinkedHashMap<>();

			discountColumnMap.put(Arrays.asList("additional", "trade"), new DiscountColumn(36, 37, "Trade Discount"));
			discountColumnMap.put(Arrays.asList("special"), new DiscountColumn(34, 35, "Special discount"));
			discountColumnMap.put(Arrays.asList("rebate"), new DiscountColumn(26, 27, "Rebate"));
			discountColumnMap.put(Arrays.asList("reel"), new DiscountColumn(28, 29, "Reel Discount On Sales"));
			discountColumnMap.put(Arrays.asList("consumer"),
					new DiscountColumn(30, 31, "Consumer Scheme Discount Sales"));

			// Others column
			DiscountColumn othersColumn = new DiscountColumn(38, 39, "Dealer Discount On Sales");

			Set<String> uniqueInvoiceNos = new HashSet<String>();

			if (invoiceOrderIds != null && invoiceOrderIds.size() > 0) {
				List<InvoiceDetail> invoiceDetails = invoiceDetailsRepo
						.findByInvoiceHdr_InvoiceIdInOrderByInvoiceHdr_InvoiceIdAsc(new HashSet<>(invoiceOrderIds));

				// Build map of last invoiceItemId per invoiceId
				Map<Long, Long> lastItemIdPerInvoice = new LinkedHashMap<>();
				for (InvoiceDetail invoiceDetail : invoiceDetails) {
					lastItemIdPerInvoice.put(invoiceDetail.getInvoiceHdr().getInvoiceId(),
							invoiceDetail.getInvoiceItemId());
				}

				for (InvoiceDetail invoiceDetail : invoiceDetails) {
					Row row = sheet.createRow(rowNum++);

					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();

					String invoiceNo = invoiceDetail.getInvoiceHdr().getInvoiceNo();
					setCellValue(row, 0, invoiceNo);
					setCellValueForDate(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
							dateTimeCellStyle);
					boolean isFirstRowForInvoice = uniqueInvoiceNos.add(invoiceNo);
					if (isFirstRowForInvoice) {
						String voucherType = (invoiceDetail.getInvoiceHdr().getVoucherMaster() != null
								&& invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType()
										: invoiceDetail.getInvoiceHdr().getSalesLedger();
						setCellValue(row, 2, voucherType); // Voucher Type
						setCellValue(row, 3, invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSalesLedgerName()); // Sales
																															// Ledger

						if (invoiceDetail.getInvoiceHdr().getCloneInvoiceId() != null
								&& invoiceDetail.getInvoiceHdr().getCloneInvoiceId() > 0) {
							setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
							setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
							setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
							setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getDeliveryAddress());
							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerAddress());
							setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());

						} else {
//							String deliveryAdd1 = invoiceDetail.getInvoiceHdr().getDeliveryAddress1();
							String deliveryAdd = invoiceDetail.getInvoiceHdr().getDeliveryAddress();
							if ("Self".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillTo())) {
								if (invoiceDetail.getInvoiceHdr().getTallyName() != null
										&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getTallyName());
								} else
									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr()); // Bill To
								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());

								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
								} else {
									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
										setCellValue(row, 7,
												invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
									} else {
										setCellValue(row, 7, "");
									}
								}

								setCellValue(row, 8, deliveryAdd); // Ship To

								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
								} else
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
							} else {
								setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());

								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
								} else {
									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
										if (invoiceDetail.getInvoiceHdr().getTallyName() != null
												&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
											setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getTallyName());
										} else
											setCellValue(row, 7,
													invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
									} else {
										setCellValue(row, 7, "");
									}
								}
								setCellValue(row, 8, deliveryAdd);

								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
								} else
									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
							}

						}
						if (invoiceDetail.getInvoiceHdr().getCompanyId() == 2) {
							// Terms Of Delivery
							List<InvoiceHdr> invoiceHdrs = invoiceHdrRepo
									.findByCloneInvoiceIdAndStatusId(invoiceDetail.getInvoiceHdr().getInvoiceId(), 40L);
							StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
							if (!invoiceHdrs.isEmpty()) {
								dispatchFrom.append("GSTIN : ")
										.append(invoiceHdrs.get(0).getCompany().getGst() == null ? ""
												: invoiceHdrs.get(0).getCompany().getGst())
										.append("\n").append(invoiceHdrs.get(0).getCompany().getCompanyName())
										.append("\n").append(invoiceHdrs.get(0).getCompanyLocation());
							}
							setCellValue(row, 17, dispatchFrom);
						} else {
							setCellValue(row, 17, invoiceDetail.getInvoiceHdr().getTermsOfDelivery());
						}

						setCellValue(row, 10, invoiceDetail.getInvoiceHdr().getDeliveryNoteNo());
						setCellValueForDate(row, 11, invoiceDetail.getInvoiceHdr().getDeliveryNoteDate(), dateCellStyle,
								dateTimeCellStyle);
						setCellValue(row, 14, invoiceDetail.getInvoiceHdr().getVehicleNo());
						setCellValue(row, 16, invoiceDetail.getInvoiceHdr().getPaymentTerms());
						setCellValue(row, 25,
								invoiceDetail.getInvoiceHdr().getFscCertificateNo().equals("Yes")
										? fscDetails.replace(",", "")
										: "");

						String unit = (invoiceDetail.getUnit() == null || invoiceDetail.getUnit().trim().isEmpty())
								? invoiceDetail.getInvoiceHdr().getUnit()
								: invoiceDetail.getUnit();
						if ("PM 1".equalsIgnoreCase(unit) || "PM 3".equalsIgnoreCase(unit)) {
							setCellValue(row, 40, "Lorry Freight - Received");
						} else
							setCellValue(row, 40, "Lorry Freight - Outward");
						BigDecimal freight = invoiceDetail.getInvoiceHdr().getFreightAmount() == null ? BigDecimal.ZERO
								: invoiceDetail.getInvoiceHdr().getFreightAmount();
						freight = freight.setScale(2, RoundingMode.HALF_UP);
						setCellValueForNumber(row, 41, freight, decimalStyle, productCategoryId);

						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							setCellValue(row, 42, "");
							setCellValueForNumber(row, 43, BigDecimal.ZERO, decimalStyle, productCategoryId);

						} else {
							BigDecimal insuranceAmt = invoiceDetail.getInvoiceHdr().getInsuranceAmount() == null
									? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getInsuranceAmount();
							setCellValue(row, 42, "Insurance " + insuranceAmt.doubleValue() + " %");

							BigDecimal totalAmt = BigDecimal.valueOf(invoiceDetail.getInvoiceHdr().getInvoiceDetails()
									.stream().map(InvoiceDetail::getTotalAmt).reduce(0.0, Double::sum));

							BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
							setCellValueForNumber(row, 43, insuranceValue.setScale(2, RoundingMode.DOWN), decimalStyle,
									productCategoryId);
						}

						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							BigDecimal tcsPer = invoiceDetail.getInvoiceHdr().getTcsPercentage() == null
									? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getTcsPercentage();
							setCellValue(row, 44, "TCS- " + tcsPer.doubleValue() + " %");

							BigDecimal tcs = invoiceDetail.getInvoiceHdr().getTcs() == null ? BigDecimal.ZERO
									: invoiceDetail.getInvoiceHdr().getTcs();

							setCellValueForNumber(row, 45, tcs.setScale(2, RoundingMode.DOWN), decimalStyle,
									productCategoryId);
						} else {
							setCellValue(row, 44, "");
							setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
						}

						String cgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getCgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getCgstLedgerName()
										: "";
						setCellValue(row, 46, cgstLedgerName);
						setCellValueForNumber(row, 47, scale2(invoiceDetail.getInvoiceHdr().getCgst()), decimalStyle,
								productCategoryId);

						String sgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getSgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSgstLedgerName()
										: "";
						setCellValue(row, 48, sgstLedgerName);
						setCellValueForNumber(row, 49, scale2(invoiceDetail.getInvoiceHdr().getSgst()), decimalStyle,
								productCategoryId);

						String igstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
								.getIgstLedgerName() != null)
										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getIgstLedgerName()
										: "";
						setCellValue(row, 50, igstLedgerName);
						setCellValueForNumber(row, 51, scale2(invoiceDetail.getInvoiceHdr().getIgst()), decimalStyle,
								productCategoryId);
						BigDecimal roundedOff = BigDecimal.ZERO;
						// Set values
						setCellValueForNumber(row, 52, roundedOff, decimalStyle, productCategoryId);

						setCellValueForNumber(row, 53, scale2(invoiceDetail.getInvoiceHdr().getNetAmt()), decimalStyle,
								productCategoryId);

						BigDecimal cdAmount = invoiceDetail.getInvoiceHdr().getCashDiscount();
						Double cdPercentage = invoiceDetail.getInvoiceHdr().getCashDiscountPercentage();

						if (cdPercentage != null && cdPercentage > 0 && cdAmount != null
								&& cdAmount.compareTo(BigDecimal.ZERO) > 0) {

							cdAmount = cdAmount.setScale(2, RoundingMode.HALF_UP);

							setCellValue(row, 32, "Cash Discount On Sales");
							setCellValueForNumber(row, 33, cdAmount, decimalStyle, productCategoryId);
						}

					} else {
						setCellValue(row, 2, "");
						setCellValue(row, 3, "");
						setCellValue(row, 4, "");
						setCellValue(row, 5, "");
						setCellValue(row, 6, "");
						setCellValue(row, 7, "");
						setCellValue(row, 8, "");
						setCellValue(row, 9, "");
						setCellValue(row, 10, "");
						setCellValue(row, 11, "");
						setCellValue(row, 14, "");
						setCellValue(row, 16, "");
						setCellValue(row, 17, "");
						setCellValue(row, 25, "");
						setCellValue(row, 40, "");
						setCellValue(row, 41, "");
						setCellValue(row, 42, "");
						setCellValue(row, 43, "");

						setCellValue(row, 44, "");
						setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);

						// Comment this
						setCellValue(row, 46, "");
						setCellValueForNumber(row, 47, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValue(row, 48, "");
						setCellValueForNumber(row, 49, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValue(row, 50, "");
						setCellValueForNumber(row, 51, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValueForNumber(row, 52, BigDecimal.ZERO, decimalStyle, productCategoryId);
						setCellValueForNumber(row, 53, BigDecimal.ZERO, decimalStyle, productCategoryId);
					}

					setCellValue(row, 12, invoiceDetail.getPoNumber()); // changed -> order id
					setCellValueForDate(row, 13, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 15, "");

					StringBuilder desc = new StringBuilder();
					StringBuilder itemName = new StringBuilder();

					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						desc.append(invoiceDetail.getProductQuality());
						itemName.append(invoiceDetail.getProductQuality());
					} else {
						String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
								? invoiceDetail.getUom().toUpperCase()
								: "CM";
						BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
								invoiceDetail.getInvoiceHdr().getProductCategoryId());
						BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
								invoiceDetail.getInvoiceHdr().getProductCategoryId());

						// Set the Product Name
						BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
						gsm = new BigDecimal(gsm.toPlainString());
						// -----------------------------------------------------------------------------
						itemName.append(invoiceDetail.getProduct().getQuality()).append(" ");
						itemName.append(gsm).append(" GSM ");
						if (invoiceDetail.getSizeB() != null
								&& invoiceDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
							desc.append(sizeA).append("X").append(sizeB).append(" ")
									.append(invoiceDetail.getReamWeight()).append("X")
									.append(invoiceDetail.getNoOfReams()).append(" ");
							if (invoiceDetail.getLotNo() != null) {
								desc.append(invoiceDetail.getLotNo()).append(" ");
							}
							desc.append("NO OF BNDL-").append(invoiceDetail.getNoOfBundles());
							if (invoiceDetail.getAdditionalNoOfReams() != null
									&& (invoiceDetail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
								desc.append("+1X").append(invoiceDetail.getAdditionalNoOfReams());
							}
						} else {
							desc.append("SIZE ").append(sizeA).append(uom).append(" ").append("TOTAL REELs: ")
									.append(invoiceDetail.getNoOfreels()).append(" NOS");
						}

					}
					Long lastItemId = lastItemIdPerInvoice.get(invoiceDetail.getInvoiceHdr().getInvoiceId());
					boolean isLastLine = invoiceDetail.getInvoiceItemId().equals(lastItemId);
					if (isLastLine && invoiceDetail.getInvoiceHdr().getInsurance() != null
							&& invoiceDetail.getInvoiceHdr().getInsurance().equals("No")
							&& invoiceDetail.getInvoiceHdr().getInsuranceNo() != null
							&& !invoiceDetail.getInvoiceHdr().getInsuranceNo().isEmpty()) {
						desc.append(" Insurance No : ").append(invoiceDetail.getInvoiceHdr().getInsuranceNo());
					}
					setCellValue(row, 18, itemName.toString());
					setCellValue(row, 19, desc.toString());

					setCellValue(row, 20, invoiceDetail.getHsncode());
					if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
							|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
						setCellValue(row, 21, "Kgs");
					} else
						setCellValue(row, 21,
								(invoiceDetail.getUom() == null || invoiceDetail.getUom().isEmpty()
										|| "CM".equalsIgnoreCase(invoiceDetail.getUom())
										|| "Inches".equalsIgnoreCase(invoiceDetail.getUom())) ? "Kgs"
												: invoiceDetail.getUom());

					BigDecimal qty = BigDecimal.ZERO;
					BigDecimal stdPrice = BigDecimal.ZERO;

					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
								|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
							qty = invoiceDetail.getQuantity() != null
									? invoiceDetail.getQuantity().multiply(BigDecimal.valueOf(1000))
									: BigDecimal.ZERO;
							stdPrice = invoiceDetail.getStdPrice() != null
									? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(
											BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP)
									: BigDecimal.ZERO;
						} else {
							qty = invoiceDetail.getQuantity() != null ? invoiceDetail.getQuantity() : BigDecimal.ZERO;
							stdPrice = invoiceDetail.getStdPrice() != null
									? BigDecimal.valueOf(invoiceDetail.getStdPrice())
									: BigDecimal.ZERO;
						}
					} else {
						qty = (invoiceDetail.getModeOfPacking() == null
								|| invoiceDetail.getModeOfPacking().trim().isEmpty()
								|| invoiceDetail.getModeOfPacking().equalsIgnoreCase("Reel"))
										? (invoiceDetail.getReelWeight() != null ? invoiceDetail.getReelWeight()
												: BigDecimal.ZERO)
										: (invoiceDetail.getLoadedWeight() != null ? invoiceDetail.getLoadedWeight()
												: BigDecimal.ZERO);

						stdPrice = invoiceDetail.getStdPrice() != null
								? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(BigDecimal.valueOf(1000))
								: BigDecimal.ZERO;
					}

					// ? Apply 2 decimal rounding
					qty = qty.setScale(2, RoundingMode.HALF_UP);
					stdPrice = stdPrice.setScale(2, RoundingMode.HALF_UP);

					// ? Total calculation with rounding
					BigDecimal total = qty.multiply(stdPrice).setScale(2, RoundingMode.HALF_UP);

					// ? Set values
					setCellValueForNumber(row, 22, qty, decimalStyle, productCategoryId);
					setCellValueForNumber(row, 23, stdPrice.doubleValue(), decimalStyle, productCategoryId);
					setCellValueForNumber(row, 24, total.doubleValue(), decimalStyle, productCategoryId);

					// Fetch discounts
					List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo
							.findByInvoiceItemId(invoiceDetail.getInvoiceItemId());

					// ?? Accumulator for Others
					BigDecimal othersTotal = BigDecimal.ZERO;
					StringBuilder othersNames = new StringBuilder();

					for (InvoiceDiscount discount : invoiceDiscounts) {

						String discountName = discount.getDiscountName();
						Double discountAmount = discount.getDiscountAmount();

						BigDecimal discountValue = discountAmount != null
								? BigDecimal.valueOf(discountAmount).setScale(2, RoundingMode.HALF_UP)
								: BigDecimal.ZERO;
						String discountNameLower = discountName.toLowerCase();

						boolean matched = false;

						for (Map.Entry<List<String>, DiscountColumn> entry : discountColumnMap.entrySet()) {

							DiscountColumn column = entry.getValue();

							for (String key : entry.getKey()) {

								if (discountNameLower.contains(key)) {

//									setCellValue(row, column.getNameCol(), discountName);
//									setCellValue(row, column.getNameCol(), column.getDiscountName());
									String finalName = column.getDiscountName();

									if (discountNameLower.contains("additional")) {
										finalName = "Additional Special Discount";
									} else if (discountNameLower.contains("trade")) {
										finalName = "Trade Discount";
									}

									setCellValue(row, column.getNameCol(), finalName);
									setCellValueForNumber(row, column.getValueCol(), discountValue.doubleValue(),
											decimalStyle, productCategoryId);

									matched = true;
									break;
								}
							}

							if (matched) {
								break;
							}
						}

//						// fallback ? Others column
//						if (!matched) {
//							setCellValue(row, othersColumn.getNameCol(), discountName);
//							setCellValueForNumber(row, othersColumn.getValueCol(), discountAmount, decimalStyle,
//									productCategoryId);
//						}
						// ? Collect unmatched discounts
						if (!matched) {
							othersTotal = othersTotal.add(discountValue);

							if (othersNames.length() > 0) {
								othersNames.append(", ");
							}
							othersNames.append(discountName);
						}
					}
					// ? Set Others column ONCE
					if (othersTotal.compareTo(BigDecimal.ZERO) > 0) {
//						setCellValue(row, othersColumn.getNameCol(), othersNames.toString());
						setCellValue(row, othersColumn.getNameCol(), "Dealer Discount On Sales");

						setCellValueForNumber(row, othersColumn.getValueCol(), othersTotal.doubleValue(), decimalStyle,
								productCategoryId);
					}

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

	public List<InvoiceDiscount> getInvoiceDiscountsByInvoiceItemId(Long invoiceItemId) {

		List<InvoiceDiscount> discountDetails = invoiceDiscountRepo.findByInvoiceItemId(invoiceItemId);

		for (InvoiceDiscount detail : discountDetails) {

			Long requestDiscountDetailId = detail.getRequestDiscountDetailId();

			// If no request discount linked, skip safely
			if (requestDiscountDetailId == null) {
				detail.setIncludesAllGsm("No");
				detail.setIncludesAllProducts("No");
				continue;
			}

			// ---------- PRODUCTS ----------
			List<RequestDiscountProduct> reqProducts = requestDiscountProductRepo
					.findByRequestDiscountDetailId(requestDiscountDetailId);

			List<LoadOptionsDto> qualityList = new ArrayList<>();
			for (RequestDiscountProduct product : reqProducts) {
				LoadOptionsDto dto = new LoadOptionsDto();
				dto.setValue(product.getProductId());
				dto.setLabel(product.getProductMaster().getQuality());
				qualityList.add(dto);
			}

			if (!reqProducts.isEmpty()) {
				detail.setIncludesAllGsm(reqProducts.get(0).getRequestDiscountDetail().getIncludesAllGsm());
				detail.setIncludesAllProducts(reqProducts.get(0).getRequestDiscountDetail().getIncludesAllProducts());
			}

			// ---------- GSM ----------
			List<String> gsmRanges = requestDiscountGsmRepo.findByRequestDiscountDetailId(requestDiscountDetailId)
					.stream()
					.collect(Collectors.collectingAndThen(
							Collectors.toMap(g -> g.getGsmFrom() + "-" + g.getGsmTo(), g -> g, (g1, g2) -> g1,
									LinkedHashMap::new),
							m -> m.values().stream().map(g -> g.getGsmFrom() + "-" + g.getGsmTo())
									.collect(Collectors.toList())));

			detail.setQuality(qualityList);
			detail.setGsmRanges(gsmRanges);
		}

		return discountDetails;
	}

	public List<InvoiceHdr> getLastThreeDaysData() {

		LocalDate today = LocalDate.now();
		LocalDate lastThreeDays = today.minusDays(1); // today + 1 previous days

		return invoiceHdrRepo.findLastThreeDaysDataOrderByCreatedOnDesc(lastThreeDays, today.plusDays(1));
	}

	public List<LoadOptionsStringDto> getDispatchDeliveryLocation() {
		return dispatchDeliveryAddressRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getAddress(), item.getAddress()))
				.collect(Collectors.toList());
	}

	public List<LoadOptionsDto> loadVoucherTypes(String unit) {
		return voucherTypeMasterRepo.findByUnit(unit).stream().filter(item -> "ACTIVE".equals(item.getIsActive()))
				.map(item -> new LoadOptionsDto(item.getId(), item.getVoucherType())).collect(Collectors.toList());
	}

	public List<InvoiceHdr> getLastMonthData(InvoiceHdr invoiceHdr) {
		LocalDate today = LocalDate.now();
		LocalDate lastMonth = today.minusMonths(1);
		return invoiceHdrRepo.findLastOneMonthDataOrderByInvoiceDateDesc(lastMonth, today);
	}

	public StreamingResponseBody reportForCfsInvoice(CfsInvoiceHdr cfsInvoiceHdr) {
		try {
			Map<String, Object> parameters = new HashMap<String, Object>();

			List<CfsInvoiceHdr> cfsInv = cfsInvoiceHdrRepo
					.findByProformaInvoiceHdrId(cfsInvoiceHdr.getProformaInvoiceHdrId());
			List<CfsInvoiceDetail> invDets = new ArrayList<CfsInvoiceDetail>();
			if (!cfsInv.isEmpty()) {
				invDets = cfsInvoiceDetailRepo.findByCfsInvoiceHdrId(cfsInv.get(0).getCfsInvoiceHdrId());
			}

			InvoiceCompanyMaster invoiceCompany = invoiceCompanyRepo.findById(1).get();

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			String EIDateFormatter = cfsInvoiceHdr.getCreatedOn().toLocalDate().format(formatter);
			String PIDateFormatter = cfsInvoiceHdr.getProformaDate().format(formatter);
			String PODateFormatter = cfsInvoiceHdr.getPurchaseDate().format(formatter);

			String path = (invoiceCompany.getImgPath() != null && !invoiceCompany.getImgPath().isEmpty())
					? invoiceCompany.getImgPath()
					: getClass().getResource("/images/sripathiblacklogo.png").getPath();

			String isoImgPath = getClass().getResource("/images/IsoImage.jpeg").getPath();

			parameters.put("logo", path);
			parameters.put("logo1", isoImgPath);

			parameters.put("companyName", invoiceCompany.getCompanyName().toUpperCase());
			parameters.put("invoiceNoAndDate", cfsInvoiceHdr.getInvoiceNo() + " DT. " + EIDateFormatter);
			parameters.put("invoiceDate", " DT. " + EIDateFormatter);
			parameters.put("proformaNoAndDate", cfsInvoiceHdr.getProformaNo() + " DT. " + PIDateFormatter);
			parameters.put("buyerOrderNoAndDate", cfsInvoiceHdr.getPurchaseDate() + " DT. " + PODateFormatter);
			parameters.put("paymentTerms",
					cfsInvoiceHdr.getPaymentTerms() != null ? cfsInvoiceHdr.getPaymentTerms() : "");
			parameters.put("incoTerms", cfsInvoiceHdr.getIncoTerms() != null ? cfsInvoiceHdr.getIncoTerms() : "");

			parameters.put("preCarriageBy",
					cfsInvoiceHdr.getModeOfTransport() == null ? "" : cfsInvoiceHdr.getModeOfTransport());
			parameters.put("despatchDocumentNo", "");
			parameters.put("despatchThrough", "");
			parameters.put("finalDestination",
					cfsInvoiceHdr.getFinalDestination() != null ? cfsInvoiceHdr.getFinalDestination() : "");
			parameters.put("countryOfFinalDestination",
					cfsInvoiceHdr.getCountryOfFinalDestination() != null ? cfsInvoiceHdr.getCountryOfFinalDestination()
							: "");
			parameters.put("flightNo", "");
			parameters.put("placeOfReceipt",
					cfsInvoiceHdr.getPortOfLoading() == null ? "" : cfsInvoiceHdr.getPortOfLoading());
			parameters.put("portOfLoading",
					cfsInvoiceHdr.getPortOfLoading() != null ? cfsInvoiceHdr.getPortOfLoading() : "");
			parameters.put("countryOfOrigin", cfsInvoiceHdr.getCountry() != null ? cfsInvoiceHdr.getCountry() : "");
			parameters.put("portOfDischarge",
					cfsInvoiceHdr.getPortOfDischarge() != null ? cfsInvoiceHdr.getPortOfDischarge() : "");
//			Double totalAmt = exportInvoiceHdr.getExportInvoiceDetails().stream()
//					.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : (item.getBaseGsr().doubleValue() / 1000))
//							* (item.getInvoicedQty() == null ? 0.0 : (item.getInvoicedQty().doubleValue() * 1000)))
//					.sum();
//
//			totalAmt = Math.round(totalAmt * 100.0) / 100.0;
//
//			// Change Here
//			parameters.put("totalAmt", totalAmt);
			BigDecimal totalAmt = invDets.stream().map(item -> {
				BigDecimal baseGsr = item.getBaseGsr() == null ? BigDecimal.ZERO : item.getBaseGsr();

				BigDecimal qty = item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity();

				// (baseGsr / 1000) * (qty * 1000)
				return baseGsr.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP)
						.multiply(qty.multiply(BigDecimal.valueOf(1000)));
			}).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP); // ? 2 decimal here

			// convert to Double
			Double finalTotal = totalAmt.doubleValue();

			parameters.put("totalAmt", finalTotal);
			String amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
			parameters.put("amountInWords", amountInWords);

			String unit = invDets.get(0).getUnit();
			parameters.put("unit", unit);

			StringBuilder companyAddress = new StringBuilder();
			companyAddress.append(invoiceCompany.getCompanyName()).append("\n")
					.append(invoiceCompany.getCompanyAddress()).append("\n").append("Ph.")
					.append(invoiceCompany.getContactNo() != null ? invoiceCompany.getContactNo() : "").append("\n")
					.append("State Name : ").append(invoiceCompany.getState().getStateName()).append(" Code : ")
					.append("").append("\n").append("CIN : ")
					.append(invoiceCompany.getCinNo() == null ? "" : invoiceCompany.getCinNo()).append("\n")
					.append("Email : ")
					.append(invoiceCompany.getContactEmail() != null ? invoiceCompany.getContactEmail() : "");

			StringBuilder consigneeAddress = new StringBuilder();

//			consigneeAddress.append(cfsInvoiceHdr.getDealers().getCustomerName().toUpperCase()).append("\n")
//					.append(cfsInvoiceHdr.getDealers().getCustomerAddress()).append("\n").append("GSTIN/UIN : ")
//					.append(cfsInvoiceHdr.getDealers().getCustomerGst()).append("\n").append("URP : ");
			consigneeAddress.append(cfsInvoiceHdr.getConsignee());

			StringBuilder customerAddress = new StringBuilder();

			customerAddress.append(cfsInvoiceHdr.getCustomers().getCustomerName().toUpperCase()).append("\n")
					.append(cfsInvoiceHdr.getCustomers().getCustomerAddress());

			parameters.put("companyLocation", companyAddress.toString());
			parameters.put("consigneeAddress", consigneeAddress.toString());
			parameters.put("customerAddress", customerAddress.toString());

			parameters.put("currency", cfsInvoiceHdr.getCurrency());

			parameters.put("qty", invDets.stream().map(item -> {
				BigDecimal qty = item.getQuantity() == null ? BigDecimal.ZERO
						: item.getQuantity().multiply(new BigDecimal("1000"));
				return qty.setScale(2, RoundingMode.HALF_UP);
			}).reduce(BigDecimal.ZERO, BigDecimal::add));

			List<CfsInvoiceDetail> invoiceDetails = invDets;

			for (CfsInvoiceDetail detail : invoiceDetails) {

				String uom = detail.getUom() == null ? "" : detail.getUom();
				BigDecimal sizeA = detail.getSizeA();
				BigDecimal sizeB = detail.getSizeB();
				if (uom.equalsIgnoreCase("Inch")) {
					sizeA = detail.getSizeA1() != null
							? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
							: sizeA;
					if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
						sizeB = detail.getSizeB1() != null
								? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
								: sizeB;
					}
				}

				StringBuilder desc = new StringBuilder();
				desc.append(detail.getProductQuality() + " " + detail.getGsm() + " GSM").append("\n").append("SIZE ")
						.append(sizeA);
				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
					desc.append(" X ").append(sizeB);
				}
				desc.append(" ").append(uom);

				detail.setDescription(desc.toString());
				BigDecimal qty = detail.getQuantity() == null ? BigDecimal.ZERO
						: detail.getQuantity().multiply(BigDecimal.valueOf(1000));

				detail.setQuantity(qty.setScale(2, RoundingMode.HALF_UP));
				detail.setRate(detail.getBaseGsr() != null ? (detail.getBaseGsr().doubleValue() / 1000) : 0.0);
				BigDecimal qty1 = detail.getQuantity() == null ? BigDecimal.ZERO : detail.getQuantity();
				BigDecimal rate = detail.getRate() == null ? BigDecimal.ZERO : BigDecimal.valueOf(detail.getRate());

				BigDecimal total = qty1.multiply(rate).setScale(2, RoundingMode.HALF_UP);

				detail.setTotalAmt(total.doubleValue());
				detail.setContainerNo("");

				detail.setNoOfBundles("");
			}

			parameters.put("noOfBundles", "");

			JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
			parameters.put("dataset", datasource);

			JasperReport report = JasperCompileManager
					.compileReport(getClass().getResourceAsStream("/reports/CfsInvoiceReport.jrxml"));

			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
			byte[] pdfData = byteArrayOutputStream.toByteArray();
			return outputStream -> outputStream.write(pdfData);

		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e.getMessage());
		}
	}

	@Transactional
	public InvoicePayment updatePaymentInvoice(InvoicePayment invoicePayment) {
		// 1?? Fetch Invoice
		InvoiceHdr invoice = invoiceHdrRepo.findById(invoicePayment.getInvoiceId())
				.orElseThrow(() -> new RuntimeException("Invoice not found"));

		LocalDate invoiceDate = invoice.getInvoiceDate();
		int month = invoiceDate.getMonthValue();
		int year = invoiceDate.getYear();

		// 2?? Total Paid Till Now
		BigDecimal totalPaid = invoicePaymentRepo.getTotalPaidAmountByInvoiceId(invoicePayment.getInvoiceId());
		if (totalPaid == null) {
			totalPaid = BigDecimal.ZERO;
		}

		BigDecimal newTotalPaid = totalPaid.add(invoicePayment.getPaidAmount());

		// 3?? Validate Full Payment
		if (invoice.getNetAmt() == null) {
			throw new RuntimeException("Invoice net amount is null");
		}

		if (newTotalPaid.compareTo(invoice.getNetAmt()) == 0) {
			// 4?? Check CD Eligibility
			LocalDate paidDate = invoicePayment.getPaidDate();

			long daysBetween = ChronoUnit.DAYS.between(invoiceDate, paidDate);

			boolean isEligibleForCD = false;
			if (invoice.getCashDiscountDays() != null) {
				isEligibleForCD = daysBetween <= invoice.getCashDiscountDays();
			}

			// 5?? Get Invoice Items
			List<InvoiceDetail> items = invoiceDetailsRepo.findByInvoiceHdr_InvoiceId(invoicePayment.getInvoiceId());

			for (InvoiceDetail item : items) {

				// ?? Line Amount (IMPORTANT: choose correct field)
				BigDecimal lineAmount = BigDecimal.valueOf(item.getTotalAmt() != null ? item.getTotalAmt() : 0.0)
						.subtract(
								BigDecimal.valueOf(item.getDealerDiscount() == null ? 0.0 : item.getDealerDiscount()));

				// ?? Credit Note Doubt
				BigDecimal creditNote = customerInvoiceCreditNoteRepo.getCreditNoteDiscount(
						invoice.getDealerDirectCustomer(), invoice.getCustomer(), invoice.getInvoiceId(),
						item.getInvoiceItemId(), month, year);

				// ?? Cash Discount (Line Level)
				BigDecimal cashDiscount = BigDecimal.ZERO;

				if (isEligibleForCD) {
					if (invoice.getCashDiscountPercentage() != null) {
						cashDiscount = lineAmount.multiply(BigDecimal.valueOf(invoice.getCashDiscountPercentage()))
								.divide(BigDecimal.valueOf(100));
					}
				}

				// ?? Total Deduction
				BigDecimal totalDeduction = creditNote.add(cashDiscount);

				// ?? NSR Calculation
				BigDecimal nsr = (lineAmount.subtract(totalDeduction)).divide(item.getInvoicedQty());

				// ?? Safety: Avoid negative NSR
				if (nsr.compareTo(BigDecimal.ZERO) < 0) {
					nsr = BigDecimal.ZERO;
				}

				item.setNsr(nsr);
			}

			// 6?? Save Updated Items
			invoiceDetailsRepo.saveAll(items);
		}

		invoicePayment = invoicePaymentRepo.save(invoicePayment);

		// 8?? Update Invoice Paid Info
		invoice.setPaidAmount(newTotalPaid);
		if (newTotalPaid.compareTo(invoice.getNetAmt()) == 0) {
			invoice.setPaidDate(invoicePayment.getPaidDate());
		}

		invoiceHdrRepo.save(invoice);

		return invoicePayment;
	}

	public List<InvoiceDetail> searchInvoiceDetails(InvoiceDetail invoiceDetail) {

		if (invoiceDetail == null)
			return Collections.emptyList();

		List<Specification<InvoiceDetail>> specs = new ArrayList<>();

		specs.add(InvoiceDetailSpecification.rowIdNotNull());
		specs.add(InvoiceDetailSpecification.cloneInvoiceIdNull());
		if (invoiceDetail.getFromDate() != null || invoiceDetail.getToDate() != null) {
			specs.add(InvoiceDetailSpecification.orderDateBetween(invoiceDetail.getFromDate(),
					invoiceDetail.getToDate()));
		}
		if (invoiceDetail.getUnit() != null && !invoiceDetail.getUnit().trim().isEmpty()) {
			specs.add(InvoiceDetailSpecification.unit(invoiceDetail.getUnit()));
		}
		if (invoiceDetail.getProductQuality() != null && !invoiceDetail.getProductQuality().trim().isEmpty()) {
			specs.add(InvoiceDetailSpecification.productQuality(invoiceDetail.getProductQuality()));
		}
		if (invoiceDetail.getGsm() != null && invoiceDetail.getGsm().compareTo(BigDecimal.ZERO) > 0) {
			specs.add(InvoiceDetailSpecification.gsm(invoiceDetail.getGsm()));
		}

		Specification<InvoiceDetail> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return invoiceDetailsRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "invoiceHdr.invoiceDate"));
	}

	public StreamingResponseBody trackOrderToInvoice(InvoiceDetail invoiceDetailDto) {

		List<InvoiceDetail> invoiceDetails = searchInvoiceDetails(invoiceDetailDto);
		Workbook book = new XSSFWorkbook();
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
			Sheet sheet = book.createSheet("Invoice");
			String[] headers = { "Unit", "INV No", "INV Date", "Order Id", "PO No", "PO Date", "Dealer Name",
					"Customer Name", "Product", "GSM", "UOM", "Size A", "Size B", "Packing Type", "Order Qty",
					"Invoiced Qty", "Status" };
			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
				sheet.autoSizeColumn(i);
			}

			if (invoiceDetails != null && invoiceDetails.size() > 0) {

				for (InvoiceDetail invoiceDetail : invoiceDetails) {

					Row row = sheet.createRow(rowNum++);
					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();
					setCellValue(row, 0, invoiceDetail.getUnit());
					setCellValue(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceNo());
					setCellValueForDate(row, 2, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 3, invoiceDetail.getOrderId());
					setCellValue(row, 4, invoiceDetail.getPoNumber());
					setCellValueForDate(row, 5, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
					setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
					setCellValue(row, 8, invoiceDetail.getProductQuality());

					BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
					gsm = new BigDecimal(gsm.toPlainString());
					setCellValue(row, 9, gsm);

					String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
							? invoiceDetail.getUom().toUpperCase()
							: "CM";
					setCellValue(row, 10, uom);
					BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
							productCategoryId);
					BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
							productCategoryId);

					setCellValueForNumber(row, 11, sizeA, decimalStyle, productCategoryId);
					setCellValueForNumber(row, 12, sizeB, decimalStyle, productCategoryId);
					setCellValue(row, 13, invoiceDetail.getModeOfPacking());

					BigDecimal Qty = invoiceDetail.getQuantity() == null ? BigDecimal.ZERO
							: invoiceDetail.getQuantity();
					setCellValueForNumber(row, 14, Qty, decimalStyle, productCategoryId);

					BigDecimal invoicedQty = invoiceDetail.getInvoicedQty() == null ? BigDecimal.ZERO
							: invoiceDetail.getInvoicedQty();
//					setCellValueForNumber(row, 15, invoicedQty, decimalStyle, productCategoryId);
					BigDecimal invoiceQty = BigDecimal.ZERO;

					if ("Reel".equalsIgnoreCase(invoiceDetail.getModeOfPacking())) {

						invoiceQty = invoiceDetail.getReelWeight() != null
								? invoiceDetail.getReelWeight().divide(BigDecimal.valueOf(1000))
								: BigDecimal.ZERO;

					} else if ("Sheet".equalsIgnoreCase(invoiceDetail.getModeOfPacking())) {

						invoiceQty = invoiceDetail.getLoadedWeight() != null
								? invoiceDetail.getLoadedWeight().divide(BigDecimal.valueOf(1000))
								: BigDecimal.ZERO;
					}

					setCellValueForNumber(row, 15, invoiceQty, decimalStyle, productCategoryId);

//					BigDecimal balanceQty = invoiceDetail.getBalanceQty() == null ? BigDecimal.ZERO
//							: invoiceDetail.getBalanceQty();
//					setCellValueForNumber(row, 16, balanceQty, decimalStyle, productCategoryId);

					String status = Qty.compareTo(invoicedQty) <= 0 ? "Closed" : "Open";
					setCellValue(row, 16, status);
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

	public StreamingResponseBody reportForInvoiceDiscountItemWise(InvoiceHdr invoice) throws JRException {
		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails().replace(", ", "\n");

		List<InvoiceDetail> entries = invoice.getInvoiceDetails();

		List<Long> invoiceDetailId = entries.stream().map(InvoiceDetail::getInvoiceItemId).collect(Collectors.toList());

		List<InvoiceDiscount> invoiceDiscount = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceDetailId);

		String hsc = productRepository.findById(entries.get(0).getProductId()).get().getHsnCode();

		for (InvoiceDetail det : entries) {

			StringBuilder desc = new StringBuilder();
			if (invoice.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
				desc.append(det.getProductQuality());
				det.setTotalAmt1(det.getQuantity().multiply(new BigDecimal(det.getStdPrice())).doubleValue());
			} else {
				String uom = (det.getUom() != null && !det.getUom().trim().isEmpty()) ? det.getUom().toUpperCase()
						: "CM";
				BigDecimal sizeA = getDisplaySize(det.getSizeA1(), det.getSizeA(), uom,
						det.getInvoiceHdr().getProductCategoryId());
				BigDecimal sizeB = getDisplaySize(det.getSizeB1(), det.getSizeB(), uom,
						det.getInvoiceHdr().getProductCategoryId());
				desc.append(det.getProductQuality()).append(" (").append(det.getProduct().getProductCode()).append(") ")
						.append(det.getGsm()).append(" GSM ");
				if (det.getSizeB() != null && det.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
					desc.append(sizeA).append("X").append(sizeB).append(" ").append(det.getReamWeight()).append("X")
							.append(det.getNoOfReams()).append("\n")
							.append(det.getLotNo() != null ? det.getLotNo() : "").append(" ").append("NO OF BNDL-")
							.append(det.getNoOfBundles());
					if (det.getAdditionalNoOfReams() != null
							&& (det.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
						desc.append("+1X").append(det.getAdditionalNoOfReams());
					}
					desc.append("\n").append("PO No. ").append(det.getPoNumber()).append("PO Date : ")
							.append(det.getOrderDate());
				} else {
					desc.append("\n").append("SIZE ").append(sizeA).append(uom).append(", ").append("TOTAL REELs: ")
							.append(det.getNoOfreels()).append(" NOS").append("\n").append("PO No. ")
							.append(det.getPoNumber()).append(" / PO Date : ").append(det.getOrderDate());
				}
				BigDecimal Qty = (det.getModeOfPacking() == null || det.getModeOfPacking().equalsIgnoreCase("Reel")
						|| det.getModeOfPacking().isEmpty()) ? det.getReelWeight().divide(new BigDecimal("1000"))
								: det.getLoadedWeight().divide(new BigDecimal("1000"));

				det.setQuantity(Qty);
				BigDecimal stdPrice = new BigDecimal(det.getStdPrice());
				BigDecimal totalAmt = Qty.multiply(stdPrice);

				det.setTotalAmt1(totalAmt.setScale(3, RoundingMode.DOWN).doubleValue());
			}

			det.setDescription(desc.toString());
			det.setUom((det.getUom() == null || det.getUom().isEmpty() || det.getUom().equalsIgnoreCase("CM")
					|| det.getUom().equalsIgnoreCase("Inches")) ? "MT" : det.getUom());
			det.setRatePerUom(
					(det.getStdPrice() != null && det.getStdPrice() > 0) ? det.getStdPrice().toString() : "0");
		}

		Map<String, Object> parameters = new HashMap<String, Object>();

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

		if (invoice.getCompanyId() == 1) {
			String path = (invoice.getCompany().getImgPath() != null && !invoice.getCompany().getImgPath().isEmpty())
					? invoice.getCompany().getImgPath()
					: getClass().getResource("/images/sripathiblacklogo.png").getPath();

			parameters.put("logo", path);
		}
		parameters.put("companyLocation", invoice.getCompanyLocation());
		parameters.put("companyName", invoice.getCompany().getCompanyName().toUpperCase());

		parameters.put("gstNo", invoice.getCompany().getGst() != null ? invoice.getCompany().getGst() : "");
		parameters.put("panNo", invoice.getCompany().getPan() != null ? invoice.getCompany().getPan() : "");
		parameters.put("cinNo", invoice.getCompany().getCinNo() != null ? invoice.getCompany().getCinNo() : "");

		if (invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) {
			parameters.put("customerName", invoice.getDealers().getCustomerName());
			parameters.put("customerState", invoice.getDealers().getCustState());
			parameters.put("customerAddress", invoice.getBillToAddr());
			parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());

			parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
			parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
			parameters.put("consigneeState", invoice.getCustomers().getCustState());
			parameters.put("consigneeAddress", invoice.getDeliveryAddress());

		} else {
			if ("Self".equalsIgnoreCase(invoice.getBillTo())) {
				parameters.put("customerName", invoice.getDealers().getCustomerName());
				parameters.put("customerState", invoice.getDealers().getCustState());
				parameters.put("customerAddress", invoice.getBillToAddr());
				parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());

				if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
					parameters.put("consigneeName", invoice.getConsigneeName());
				} else {
					if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
						parameters.put("consigneeName", invoice.getDealers().getCustomerName());
					} else {
						parameters.put("consigneeName", "");
					}
				}

				if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
					parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
				} else
					parameters.put("consigneeGstNo", invoice.getDealers().getCustomerGst());

//				parameters.put("consigneeName", invoice.getDealers().getCustomerName());
				parameters.put("consigneeState", invoice.getDealers().getCustState());
				parameters.put("consigneeAddress", invoice.getDeliveryAddress());

			} else {
				parameters.put("customerName", invoice.getCustomers().getCustomerName());
				parameters.put("customerState", invoice.getCustomers().getCustState());
				parameters.put("customerAddress", invoice.getBillToAddr());
				parameters.put("customerGstNo", invoice.getCustomers().getCustomerGst());

				if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
					parameters.put("consigneeName", invoice.getConsigneeName());
				} else {
					if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
						parameters.put("consigneeName", invoice.getDealers().getCustomerName());
					} else {
						parameters.put("consigneeName", "");
					}
				}

//				parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
				parameters.put("consigneeState", invoice.getCustomers().getCustState());
				parameters.put("consigneeAddress", invoice.getDeliveryAddress());
				if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
					parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
				} else
					parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
			}
		}

		parameters.put("invoiceNo", invoice.getInvoiceNo() != null ? invoice.getInvoiceNo() : "");
		String formattedInvoiceDate = invoice.getInvoiceDate().format(formatter);
		parameters.put("invoiceDate", formattedInvoiceDate);

		parameters.put("deliveryNoteNo", "");
		parameters.put("deliveryNoteDate", "");
		parameters.put("buyersOrderNo", "");
		parameters.put("buyersOrderDate", "");
		parameters.put("dispatchedThrough", invoice.getVehicleNo());
		parameters.put("otherReference", invoice.getFscCertificateNo().equalsIgnoreCase("Yes") ? fscDetails : "");
		parameters.put("tcs", invoice.getTcs());
		parameters.put("tcsPercentage", invoice.getTcsPercentage());
		parameters.put("productType", invoice.getProductType() != null ? invoice.getProductType() : "");
		parameters.put("termsOfPayment", invoice.getPaymentTerms() != null ? invoice.getPaymentTerms() : "");
		if (invoice.getCompanyId() == 2) {
			List<InvoiceHdr> invoiceHdr = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(invoice.getInvoiceId(), 40L);
			StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
			if (!invoiceHdr.isEmpty()) {
				dispatchFrom.append("GSTIN : ")
						.append(invoiceHdr.get(0).getCompany().getGst() == null ? ""
								: invoiceHdr.get(0).getCompany().getGst())
						.append("\n").append(invoiceHdr.get(0).getCompany().getCompanyName()).append("\n")
						.append(invoiceHdr.get(0).getDispatchDeliveryAddress() != null
								? invoiceHdr.get(0).getDispatchDeliveryAddress()
								: "");
			}
			parameters.put("termsOfDelivery", dispatchFrom.toString());
		} else if (invoice.getCompanyId() == 1)
			parameters.put("termsOfDelivery", "");

		BigDecimal totalAmt2 = BigDecimal.valueOf(invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
																														// quantity
				.reduce(0.0, Double::sum));

		BigDecimal insuranceAmt = invoice.getInsuranceAmount() != null ? invoice.getInsuranceAmount() : BigDecimal.ZERO;

		BigDecimal insuranceValue = totalAmt2.multiply(insuranceAmt.divide(new BigDecimal("100")));

		parameters.put("insurance", insuranceValue.setScale(2, RoundingMode.DOWN).doubleValue());
		parameters.put("freight", invoice.getFreightAmount() == null ? 0.0 : invoice.getFreightAmount().doubleValue());
		BigDecimal cgst = invoice.getCgst() != null ? invoice.getCgst() : BigDecimal.ZERO;
		BigDecimal sgst = invoice.getSgst() != null ? invoice.getSgst() : BigDecimal.ZERO;
		BigDecimal igst = invoice.getIgst() != null ? invoice.getIgst() : BigDecimal.ZERO;
		parameters.put("cgst", cgst);
		parameters.put("sgst", sgst);
		parameters.put("igst", igst);
		Double totalAmt = invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
				// quantity
				.reduce(0.0, Double::sum);
		totalAmt = Math.floor(totalAmt * 100) / 100.0;
		parameters.put("totalAmt", totalAmt);
		parameters.put("totalAmt1", invoice.getTotalAmt().doubleValue());

		BigDecimal totalGstAmt = cgst.add(sgst).add(igst);
		parameters.put("totalGstAmt", totalGstAmt);

		parameters.put("hsn",
				invoice.getVoucherTypeMaster().getHsnCode() != null ? invoice.getVoucherTypeMaster().getHsnCode()
						: hsc);

		parameters.put("cgstPercentage",
				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
						: invoice.getVoucherTypeMaster().getCgstPercentage() != null
								? invoice.getVoucherTypeMaster().getCgstPercentage().toPlainString()
								: "0.0");
		parameters.put("sgstPercentage",
				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
						: invoice.getVoucherTypeMaster().getSgstPercentage() != null
								? invoice.getVoucherTypeMaster().getSgstPercentage().toPlainString()
								: "0.0");
		parameters.put("igstPercentage",
				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "0"
						: invoice.getVoucherTypeMaster().getIgstPercentage() != null
								? invoice.getVoucherTypeMaster().getIgstPercentage().toPlainString()
								: "0.0");

		parameters.put("uom", "MT");
		BigDecimal qty = entries.stream().map(InvoiceDetail::getQuantity) // extract quantity
				.reduce(BigDecimal.ZERO, BigDecimal::add); // sum
		parameters.put("quantity", qty);

//		Double netAmount = invoice.getNetAmt().doubleValue(); // sum
//		double decimalPart = netAmount - Math.floor(netAmount);
//		netAmount -= decimalPart;
//		decimalPart = Math.round(decimalPart * 100.0) / 100.0;
//		parameters.put("netAmount", netAmount);
//		parameters.put("roundedoff", decimalPart);
		Double netAmount = invoice.getNetAmt().doubleValue();
		double decimalPart = netAmount - Math.floor(netAmount);
		double finalAmount;
		// Apply rounding rule
		if (decimalPart >= 0.5) {
			finalAmount = Math.ceil(netAmount); // add 1
		} else {
			finalAmount = Math.floor(netAmount); // keep lower
		}
		// Rounded off difference
		double roundedOff = finalAmount - netAmount;
		// Limit to 2 decimal places
		roundedOff = Math.round(roundedOff * 100.0) / 100.0;

		parameters.put("netAmount", finalAmount);
		parameters.put("roundedoff", roundedOff);

		parameters.put("ratePerUom", ""); // Doubt
		parameters.put("invoiceType", invoice.getInvoiceType());

		String amountInWords = NumberToWords.convertAmount(netAmount);
		parameters.put("amountInWords", amountInWords);

		String amountInWordsForGst = NumberToWords.convertAmount(totalGstAmt.doubleValue());
		parameters.put("amountInWordsForGst", amountInWordsForGst);

//		Map<String, BigDecimal> discountGrouped = invoiceDiscount.stream().filter(d -> d.getDiscountName() != null)
//				.collect(Collectors.groupingBy(InvoiceDiscount::getDiscountName, Collectors.reducing(BigDecimal.ZERO,
//						d -> d.getDiscountAmount() != null ? new BigDecimal(d.getDiscountAmount()) : BigDecimal.ZERO,
//						BigDecimal::add)));
//
//		for (Map.Entry<String, BigDecimal> discount : discountGrouped.entrySet()) {
//			InvoiceDetail det = new InvoiceDetail();
//			det.setDescription(discount.getKey().concat(" (-)"));
//			det.setQuantity(BigDecimal.ZERO);
//			det.setHsncode("");
//			det.setUom("");
//			det.setRatePerUom("");
//			Double totalAmt1 = (discount.getValue() != null
//					? Math.floor(discount.getValue().doubleValue() * 100) / 100.0
//					: 0.0);
//			det.setTotalAmt1(totalAmt1);
//			entries.add(det);
//		}
//
//		if (invoice.getCashDiscount() != null && invoice.getCashDiscount().compareTo(BigDecimal.ZERO) > 0
//				&& invoice.getCashDiscountPercentage() != null && invoice.getCashDiscountPercentage() > 0) {
//			InvoiceDetail det = new InvoiceDetail();
//			det.setDescription("Cash Discount - " + invoice.getCashDiscountPercentage() + " % (-)");
//			det.setQuantity(BigDecimal.ZERO);
//			det.setHsncode("");
//			det.setUom("");
//			det.setRatePerUom("");
//			Double totalAmt1 = Math.floor(invoice.getCashDiscount().doubleValue() * 100) / 100.0;
//			det.setTotalAmt1(totalAmt1);
//			entries.add(det);
//		}
//
//		JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(entries);
//
//		parameters.put("dataset", datasource);

		// Create a new list for report data
		int serialNo = 1;
		List<InvoiceDetail> reportEntries = new ArrayList<>();

		for (InvoiceDetail item : entries) {

			item.setSerialNo(serialNo++);
			// Add original invoice item
			reportEntries.add(item);

			// Get discounts for this invoice item
			List<InvoiceDiscount> itemDiscounts = invoiceDiscount.stream()
					.filter(d -> d.getInvoiceItemId().equals(item.getInvoiceItemId())).collect(Collectors.toList());

			// Add each discount as a separate row
			for (InvoiceDiscount discount : itemDiscounts) {

				InvoiceDetail discountRow = new InvoiceDetail();

				discountRow.setDescription("   " + discount.getDiscountName() + " (-)");
				discountRow.setQuantity(BigDecimal.ZERO);
				discountRow.setHsncode("");
				discountRow.setUom("");
				discountRow.setRatePerUom(
						discount.getDiscountPerMt() != null ? discount.getDiscountPerMt().toString() : "");

				Double discountAmount = discount.getDiscountAmount() != null
						? Math.floor(discount.getDiscountAmount().doubleValue() * 100) / 100.0
						: 0.0;

				discountRow.setTotalAmt1(discountAmount);

				reportEntries.add(discountRow);
			}
		}

		// Cash Discount
		if (invoice.getCashDiscount() != null && invoice.getCashDiscount().compareTo(BigDecimal.ZERO) > 0
				&& invoice.getCashDiscountPercentage() != null && invoice.getCashDiscountPercentage() > 0) {

			InvoiceDetail det = new InvoiceDetail();
			det.setDescription("Cash Discount - " + invoice.getCashDiscountPercentage() + " % (-)");
			det.setQuantity(BigDecimal.ZERO);
			det.setHsncode("");
			det.setUom("");
			det.setRatePerUom("");

			Double totalAmt1 = Math.floor(invoice.getCashDiscount().doubleValue() * 100) / 100.0;
			det.setTotalAmt1(totalAmt1);

			reportEntries.add(det);
		}

		// Use reportEntries instead of entries
		JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(reportEntries);

		parameters.put("dataset", datasource);

		JasperReport report = null;
		if (invoice.getCompanyId() == 1) {
			report = JasperCompileManager
					.compileReport(getClass().getResourceAsStream("/reports/OrderInvoiceDiscountItemWise.jrxml"));
		} else if (invoice.getCompanyId() == 2) {
			report = JasperCompileManager.compileReport(
					getClass().getResourceAsStream("/reports/PertanianOrderInvoiceDiscountItemWise.jrxml"));
		}
		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
		byte[] pdfData = byteArrayOutputStream.toByteArray();
		return outputStream -> outputStream.write(pdfData);
	}

	public List<InvoiceHdr> loadUnApprovedData() {
		List<Long> statusIds = Arrays.asList(20L, 30L);
		return invoiceHdrRepo.findByStatusIdInOrderByInvoiceDateDesc(statusIds);
	}

}

//package com.rytways.service;
//
//import java.io.ByteArrayOutputStream;
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.time.temporal.ChronoUnit;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//import java.util.Optional;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//import org.apache.poi.ss.usermodel.BorderStyle;
//import org.apache.poi.ss.usermodel.Cell;
//import org.apache.poi.ss.usermodel.CellStyle;
//import org.apache.poi.ss.usermodel.CreationHelper;
//import org.apache.poi.ss.usermodel.FillPatternType;
//import org.apache.poi.ss.usermodel.Font;
//import org.apache.poi.ss.usermodel.HorizontalAlignment;
//import org.apache.poi.ss.usermodel.IndexedColors;
//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.ss.usermodel.VerticalAlignment;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.beans.BeanUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.Sort;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
//
//import com.rytways.Categories.ActiveStatus;
//import com.rytways.dto.LoadOptionsDto;
//import com.rytways.dto.LoadOptionsStringDto;
//import com.rytways.helper.DiscountColumn;
//import com.rytways.helper.NumberToWords;
//import com.rytways.model.ApprovalAuthorities;
//import com.rytways.model.ApprovalProcess;
//import com.rytways.model.ApprovalsHistory;
//import com.rytways.model.BankDetailMaster;
//import com.rytways.model.CfsInvoiceDetail;
//import com.rytways.model.CfsInvoiceHdr;
//import com.rytways.model.ClientUsers;
//import com.rytways.model.CoDetail;
//import com.rytways.model.CoDetailDiscount;
//import com.rytways.model.CoHdr;
//import com.rytways.model.ContainerDetails;
//import com.rytways.model.CustomerMaster;
//import com.rytways.model.DeliveryNoteDetail;
//import com.rytways.model.DeliveryNoteHdr;
//import com.rytways.model.ExcessPercentRuleForInvoice;
//import com.rytways.model.ExportInvoiceDetail;
//import com.rytways.model.ExportInvoiceHdr;
//import com.rytways.model.InvoiceCompanyMaster;
//import com.rytways.model.InvoiceDetail;
//import com.rytways.model.InvoiceDiscount;
//import com.rytways.model.InvoiceHdr;
//import com.rytways.model.InvoicePayment;
//import com.rytways.model.ManageUnitLedger;
//import com.rytways.model.ProductCatalog;
//import com.rytways.model.ProductGroupMaster;
//import com.rytways.model.ProductUnitGroupMaster;
//import com.rytways.model.ProformaInvoiceDetail;
//import com.rytways.model.ProformaInvoiceHdr;
//import com.rytways.model.RequestDiscountDetail;
//import com.rytways.model.RequestDiscountHeader;
//import com.rytways.model.RequestDiscountProduct;
//import com.rytways.model.RfqDetail;
//import com.rytways.model.RfqHdr;
//import com.rytways.model.SequenceNoForInvoice;
//import com.rytways.model.UnitMaster;
//import com.rytways.model.VoucherTypeMaster;
//import com.rytways.repository.ApprovalProcessRepo;
//import com.rytways.repository.ApprovalsHistoryRepo;
//import com.rytways.repository.CfsInvoiceDetailRepo;
//import com.rytways.repository.CfsInvoiceHdrRepo;
//import com.rytways.repository.ClientUserRepository;
//import com.rytways.repository.CoDetailDiscountRepo;
//import com.rytways.repository.CoDetailRepo;
//import com.rytways.repository.CoHdrRepo;
//import com.rytways.repository.ContainerDetailRepo;
//import com.rytways.repository.CustomerInvoiceCreditNoteRepo;
//import com.rytways.repository.CustomerRepository;
//import com.rytways.repository.DispatchDeliveryAddressRepo;
//import com.rytways.repository.ExcessPercentRuleForInvoiceRepo;
//import com.rytways.repository.FscCertificateDetailsRepo;
//import com.rytways.repository.InvoiceCompanyRepo;
//import com.rytways.repository.InvoiceDetailsRepo;
//import com.rytways.repository.InvoiceDiscountRepo;
//import com.rytways.repository.InvoiceHdrRepo;
//import com.rytways.repository.InvoicePaymentRepo;
//import com.rytways.repository.InvoiceStatusRepo;
//import com.rytways.repository.ManageUnitLedgerRepo;
//import com.rytways.repository.ProductGroupMasterRepo;
//import com.rytways.repository.ProductRepository;
//import com.rytways.repository.ProductUnitGroupMasterRepo;
//import com.rytways.repository.ProformaInvoiceDetailRepo;
//import com.rytways.repository.RequestDiscountDetailRepo;
//import com.rytways.repository.RequestDiscountGsmRepo;
//import com.rytways.repository.RequestDiscountHdrRepo;
//import com.rytways.repository.RequestDiscountProductRepo;
//import com.rytways.repository.SequenceNoForInvoiceRepo;
//import com.rytways.repository.UnitRepository;
//import com.rytways.repository.VoucherTypeMasterRepo;
//import com.rytways.security.SecurityUtils;
//import com.rytways.specifications.InvoiceDetailSpecification;
//import com.rytways.specifications.InvoiceHdrSpecification;
//
//import net.sf.jasperreports.engine.JREmptyDataSource;
//import net.sf.jasperreports.engine.JRException;
//import net.sf.jasperreports.engine.JasperCompileManager;
//import net.sf.jasperreports.engine.JasperExportManager;
//import net.sf.jasperreports.engine.JasperFillManager;
//import net.sf.jasperreports.engine.JasperPrint;
//import net.sf.jasperreports.engine.JasperReport;
//import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
//
//@Service
//public class InvoiceDetailService {
//
//	@Autowired
//	private InvoiceHdrRepo invoiceHdrRepo;
//
//	@Autowired
//	private SequenceNoForInvoiceRepo sequenceNoForInvoiceRepo;
//
//	@Autowired
//	private DispatchDeliveryAddressRepo dispatchDeliveryAddressRepo;
//
//	@Autowired
//	private InvoiceDetailsRepo invoiceDetailsRepo;
//
//	@Autowired
//	private ProductRepository productRepository;
//
//	@Autowired
//	private CustomerRepository customerRepository;
//
//	@Autowired
//	private CoDetailRepo coDetailRepo;
//
//	@Autowired
//	private InvoiceDiscountRepo invoiceDiscountRepo;
//
//	@Autowired
//	private RequestDiscountDetailRepo requestDiscountDetailRepo;
//
//	@Autowired
//	private ApprovalProcessRepo approvalRepo;
//
//	@Autowired
//	private ApprovalsHistoryRepo approvalsHisRepo;
//
//	@Autowired
//	private InvoiceStatusRepo invoiceStatusRepo;
//
//	@Autowired
//	private OrderSequenceService orderSequenceService;
//
//	@Autowired
//	private InvoiceCompanyRepo invoiceCompanyRepo;
//
//	@Autowired
//	private RequestDiscountProductRepo requestDiscountProductRepo;
//
//	@Autowired
//	private RequestDiscountGsmRepo requestDiscountGsmRepo;
//
//	@Autowired
//	private RequestDiscountHdrService requestDiscountHdrService;
//
//	@Autowired
//	private ClientUserRepository clientUserRepository;
//
//	@Autowired
//	private FscCertificateDetailsRepo fscCertificateDetailsRepo;
//
//	@Autowired
//	private ExcessPercentRuleForInvoiceRepo excessPercentRuleForInvoiceRepo;
//
//	@Autowired
//	private CoHdrRepo coHdrRepo;
//
//	@Autowired
//	private UnitRepository unitRepository;
//
//	@Autowired
//	private ProformaInvoiceDetailRepo proformaInvoiceDetailRepo;
//
//	@Autowired
//	private VoucherTypeMasterRepo voucherTypeMasterRepo;
//
//	@Autowired
//	private ProductUnitGroupMasterRepo productUnitGroupMasterRepo;
//
//	@Autowired
//	private CfsInvoiceDetailRepo cfsInvoiceDetailRepo;
//
//	@Autowired
//	private ManageUnitLedgerRepo manageUnitLedgerRepo;
//
//	@Autowired
//	private RequestDiscountHdrRepo requestDiscountHdrRepo;
//
//	@Autowired
//	private InvoicePaymentRepo invoicePaymentRepo;
//
//	@Autowired
//	private CustomerInvoiceCreditNoteRepo customerInvoiceCreditNoteRepo;
//
//	@Autowired
//	private CfsInvoiceHdrRepo cfsInvoiceHdrRepo;
//
//	@Autowired
//	private ContainerDetailRepo containerDetailRepo;
//
//	@Autowired
//	private CoDetailDiscountRepo coDetailDiscountRepo;
//
//	@Autowired
//	private ProductGroupMasterRepo productGroupMasterRepo;
//
//	@Transactional
//	public InvoiceHdr createInvoice(InvoiceHdr invoiceHdr) {
//
//		try {
//
//			Objects.requireNonNull(invoiceHdr, "Invoice header cannot be null");
//			Objects.requireNonNull(invoiceHdr.getInvoiceDetails(), "Invoice details cannot be null");
//
//			boolean isApprovalRequired = false;
//
//			Optional<ManageUnitLedger> voucherType = manageUnitLedgerRepo.findById(invoiceHdr.getVoucherTypeId());
//
//			List<Long> coDetIds = invoiceHdr.getInvoiceDetails().stream().map(InvoiceDetail::getRowId)
//					.filter(Objects::nonNull).collect(Collectors.toList());
//
//			// fetch all discount items
//			List<CoDetailDiscount> allDiscountItems = coDetIds.isEmpty() ? Collections.emptyList()
//					: coDetailDiscountRepo.findByCoDetailIdIn(coDetIds);
//
//			// store in map using coDetailId
//			Map<Long, List<CoDetailDiscount>> discountItemsMap = allDiscountItems.stream()
//					.filter(item -> item.getCoDetailId() != null)
//					.collect(Collectors.groupingBy(CoDetailDiscount::getCoDetailId));
//
//			// ================= CASH DISCOUNT (HEADER LEVEL) =================
//
//			BigDecimal cashDiscountPerc = BigDecimal.ZERO;
//			BigDecimal totalCashDiscountAmount = BigDecimal.ZERO;
//
//			// find CD from discount list
//			for (CoDetailDiscount disc : allDiscountItems) {
//				if ("Yes".equalsIgnoreCase(disc.getIsApplicable()) && (disc.getRequestDiscountDetailId() != null)
//						&& ("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
//								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {
//
//					if (disc.getDiscountPercentage() != null) {
//						cashDiscountPerc = BigDecimal.valueOf(disc.getDiscountPercentage())
//								.divide(BigDecimal.valueOf(100));
//					}
//					break; // only one CD
//				}
//			}
//
//			List<ProductCatalog> products = productRepository.findAll();
//
//			if (invoiceHdr.getStatusId() != 10) {
//				String invoiceNo = orderSequenceService.getNextInvoiceNo(LocalDate.now(), invoiceHdr.getCompanyId(),
//						invoiceHdr.getProductCategoryId(), invoiceHdr.getUnit());
//				invoiceHdr.setInvoiceNo(invoiceNo);
//			}
//
//			if ("Others".equalsIgnoreCase(invoiceHdr.getDeliveryAddress1())) {
//				isApprovalRequired = true;
//			}
//
//			Optional<UnitMaster> unitMasOpt = unitRepository.findByUnitName(invoiceHdr.getUnit());
//			if (unitMasOpt.isPresent())
//				invoiceHdr.setSalesLedger(unitMasOpt.get().getSalesLedger());
//
//			/* ---------- SET PRODUCT & BASIC VALIDATION ---------- */
//			for (InvoiceDetail detail : invoiceHdr.getInvoiceDetails()) {
//
//				if (invoiceHdr.getInvoiceType().equals("Manual Invoice")) {
//					if (invoiceHdr.getProductType().equalsIgnoreCase("Scrape")) {
//						detail.setProductId(0l);
//						detail.setGsm(BigDecimal.ZERO);
//					} else {
//						ProductCatalog product = products.stream()
//								.filter(p -> p.getQuality().equalsIgnoreCase(detail.getProductQuality())).findFirst()
//								.orElseThrow(() -> new RuntimeException(
//										"Product not found for quality: " + detail.getProductQuality()));
//
//						detail.setProductId(product.getId());
//						detail.setHsncode(product.getHsnCode());
//					}
//					detail.setInvoiceHdr(invoiceHdr);
//					isApprovalRequired = true;
//				} else {
//					detail.setInvoiceHdr(invoiceHdr);
//					if (detail.getProduct() != null) {
//						detail.setHsncode(detail.getProduct().getHsnCode());
//					}
//
//					if (detail.getNewPrice() != null && detail.getStdPrice() != null
//							&& !detail.getStdPrice().equals(detail.getNewPrice())) {
//						isApprovalRequired = true;
//					}
//				}
//			}
//
//			invoiceHdr.setInsuranceAmount(
//					(invoiceHdr.getInsurance() != null && invoiceHdr.getInsurance().equalsIgnoreCase("Yes"))
//							? invoiceHdr.getInsuranceAmount()
//							: BigDecimal.ZERO);
//			invoiceHdr.setApprovalRequired(isApprovalRequired);
//
//			/* ---------- SAVE HEADER ---------- */
//			InvoiceHdr savedInvoice = invoiceHdrRepo.save(invoiceHdr);
//
//			/* ---------- CALCULATE EACH ITEM ---------- */
//			for (InvoiceDetail det : savedInvoice.getInvoiceDetails()) {
//
//				BigDecimal qty = BigDecimal.ZERO;
//				BigDecimal qtyInMt = BigDecimal.ZERO;
//				BigDecimal price = BigDecimal.ZERO;
//				if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//					qty = det.getQuantity();
//					price = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice()) : BigDecimal.ZERO;
//				} else {
//					qtyInMt = det.getModeOfPacking().equalsIgnoreCase("Reel")
//							? det.getReelWeight() != null ? det.getReelWeight().divide(new BigDecimal("1000"))
//									: BigDecimal.ZERO
//							: det.getLoadedWeight() != null ? det.getLoadedWeight().divide(new BigDecimal("1000"))
//									: BigDecimal.ZERO;
//					qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
//							? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
//							: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;
//
//					price = det.getStdPrice() != null
//							? BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000))
//							: BigDecimal.ZERO;
//
//					BigDecimal allowedQty = det.getQuantity()
//							.add(det.getQuantity().multiply(getExcessPercent(det.getQuantity())));
//					if (qtyInMt.compareTo(allowedQty) > 0) {
//						isApprovalRequired = true;
//					}
//
//					CoDetail coDetail = coDetailRepo.findById(det.getRowId())
//							.orElseThrow(() -> new RuntimeException("CO Detail not found"));
//
//					BigDecimal orderedQty = coDetail.getQuantity();
//					BigDecimal alreadyInvoiced = coDetail.getInvoicedQty() != null ? coDetail.getInvoicedQty()
//							: BigDecimal.ZERO;
//					BigDecimal totalAfterInvoice = alreadyInvoiced.add(qtyInMt);
//					// Update cumulative invoiced qty
//					coDetail.setInvoicedQty(totalAfterInvoice);
//					det.setInvoicedQty(totalAfterInvoice);
//					BigDecimal balQty = orderedQty.subtract(totalAfterInvoice);
//					det.setBalanceQty(balQty);
//					coDetail.setBalanceQty(balQty);
//
//					// ? Update order status
//					if (totalAfterInvoice.compareTo(orderedQty) >= 0) {
//						coDetail.setStatus("Closed");
//					} else {
//						coDetail.setStatus("Open");
//					}
//					// ***************************************************************************************
//					coDetailRepo.save(coDetail);
//					// ***************************************************************************************
//				}
//
//				if (price.compareTo(BigDecimal.ZERO) <= 0) {
//					throw new RuntimeException(
//							"Basic price must be greater than zero. Given value: " + price.doubleValue());
//				}
//
//				BigDecimal totalBasic = price.multiply(qty);
//				BigDecimal totalDiscount = BigDecimal.ZERO;
//
//				List<CoDetailDiscount> discountItems = discountItemsMap.getOrDefault(det.getRowId(),
//						Collections.emptyList());
//
//				for (CoDetailDiscount disc : discountItems) {
//					if (!"Yes".equalsIgnoreCase(disc.getIsApplicable()))
//						continue;
//
////					boolean matched = false;
//
//					if (disc.getRequestDiscountDetailId() != null) {
//
//						if (("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
//								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {
//
//							continue; // only one CD
//						}
//
//						Optional<RequestDiscountDetail> reqOpt = requestDiscountDetailRepo
//								.findById(disc.getRequestDiscountDetailId());
//
//						if (reqOpt.isPresent()) {
//
////							Set<Long> validProducts = requestDiscountProductRepo
////									.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId()).stream()
////									.map(RequestDiscountProduct::getProductId).collect(Collectors.toSet());
////
////							boolean productMatch = det.getProductId() != null
////									&& validProducts.contains(det.getProductId());
////							boolean gsmMatch = false;
////
////							if (det.getGsm() != null) {
////								for (RequestDiscountGsm gsm : requestDiscountGsmRepo
////										.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId())) {
////
////									BigDecimal from = BigDecimal.valueOf(gsm.getGsmFrom());
////									BigDecimal to = BigDecimal.valueOf(gsm.getGsmTo());
////
////									if (det.getGsm().compareTo(from) >= 0 && det.getGsm().compareTo(to) <= 0) {
////										gsmMatch = true;
////										break;
////									}
////								}
////							}
////
////							if (!productMatch || !gsmMatch) {
////								// ? Reject discount if NOT matched
////								matched = false;
////								continue; // move to next discount
////							}
//
//							if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0
//									&& reqOpt.get().getDiscountPercentage() != null
//									&& reqOpt.get().getDiscountPercentage() > 0) {
//
//								isApprovalRequired = disc.getDiscountPercentage()
//										.compareTo(reqOpt.get().getDiscountPercentage()) != 0;
//
//							} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0
//									&& reqOpt.get().getDiscountPerMt() != null && reqOpt.get().getDiscountPerMt() > 0) {
//
//								isApprovalRequired = disc.getDiscountPerMt()
//										.compareTo(reqOpt.get().getDiscountPerMt()) != 0;
//							}
//
////							String detailMode = det.getModeOfPacking() != null ? det.getModeOfPacking()
////									: det.getSizeB().compareTo(BigDecimal.ZERO) > 0 ? "Sheet" : "Reel";
////
////							String discountType = reqOpt.get().getRequestDiscountHeader().getDiscountType();
//
////							if (discountType.equalsIgnoreCase("Both") || discountType.equalsIgnoreCase(detailMode)) {
////								matched = true;
////							}
//
//						}
//
//					} else if ("Overall".equalsIgnoreCase(disc.getDiscountType())) {
////						matched = true;
//						isApprovalRequired = true;
//					} else if (disc.getLineItems() != null) {
//
////						String key = det.getProductQuality() + "-" + det.getGsm() + "-" + det.getSizeA() + "-"
////								+ det.getSizeB();
//
////						matched = disc.getLineItems().stream().anyMatch(i -> i.equalsIgnoreCase(key));
//						isApprovalRequired = true;
//					}
//
////					if (matched) {
//					InvoiceDiscount newDisc = new InvoiceDiscount();
////						BeanUtils.copyProperties(disc, newDisc);
//					newDisc.setDiscountName(disc.getDiscountName());
//					newDisc.setDiscountPercentage(disc.getDiscountPercentage());
//					newDisc.setDiscountPerMt(disc.getDiscountPerMt());
//					newDisc.setDiscountType(disc.getDiscountType());
//					newDisc.setDiscountRemarks(disc.getDiscountRemarks());
//					newDisc.setIds(disc.getIds());
//					newDisc.setIsApplicable(disc.getIsApplicable());
//					newDisc.setRequestDiscountDetailId(disc.getRequestDiscountDetailId());
//					newDisc.setId(null);
//					newDisc.setInvoiceItemId(det.getInvoiceItemId());
//
//					BigDecimal discount = BigDecimal.ZERO;
//					if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0) {
//						discount = totalBasic.multiply(BigDecimal.valueOf(disc.getDiscountPercentage()))
//								.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//					} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0) {
//						discount = BigDecimal.valueOf(disc.getDiscountPerMt()).multiply(qtyInMt);
//					}
//
//					newDisc.setDiscountAmount(discount.doubleValue());
//					invoiceDiscountRepo.save(newDisc);
//					totalDiscount = totalDiscount.add(discount);
////					}
//				}
//
//				if (totalBasic.compareTo(totalDiscount) < 0) {
//					throw new RuntimeException(
//							"Total Amount Cannot be less than Discount Amount : " + totalDiscount.doubleValue());
//				}
//				BigDecimal finalAmount = totalBasic.subtract(totalDiscount);
//
//				BigDecimal CashDiscountAmt = finalAmount.multiply(cashDiscountPerc);
//
//				totalCashDiscountAmount = totalCashDiscountAmount.add(CashDiscountAmt);
//
//				finalAmount = finalAmount.subtract(CashDiscountAmt);
//
//				BigDecimal gstPerc = BigDecimal.ZERO;
//				BigDecimal gstAmt = BigDecimal.ZERO;
//
//				if (voucherType.isPresent()) {
//					if (voucherType.get().getIgstPercentage() != null) {
//						gstPerc = voucherType.get().getIgstPercentage();
//						gstAmt = finalAmount.multiply(gstPerc).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//						det.setIgst(gstAmt.doubleValue());
//					} else {
//						BigDecimal cgst = voucherType.get().getCgstPercentage() != null
//								? voucherType.get().getCgstPercentage()
//								: BigDecimal.ZERO;
//						BigDecimal sgst = voucherType.get().getSgstPercentage() != null
//								? voucherType.get().getSgstPercentage()
//								: BigDecimal.ZERO;
//						gstPerc = cgst.add(sgst);
//						gstAmt = finalAmount.multiply(gstPerc).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//						det.setCgst(gstAmt.divide(BigDecimal.valueOf(2)).doubleValue());
//						det.setSgst(gstAmt.divide(BigDecimal.valueOf(2)).doubleValue());
//					}
//					if (voucherType.get().getHsnCode() != null && !voucherType.get().getHsnCode().isEmpty()) {
//						det.setHsncode(voucherType.get().getHsnCode());
//					}
//				}
//
//				BigDecimal netAmt = finalAmount.add(gstAmt);
//
//				if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//					if (invoiceHdr.getProductType().equalsIgnoreCase("Scrape"))
//						det.setUom(det.getUom());
//					else
//						det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
//				} else {
//					det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
//				}
//				det.setDealerDiscount(totalDiscount.doubleValue());
//				det.setTotalAmt(finalAmount.doubleValue());
//				det.setNetAmt(netAmt.doubleValue());
//
//				invoiceDetailsRepo.save(det);
//			}
//
//			/* ---------- FINAL SAVE ---------- */
//			savedInvoice.setApprovalRequired(isApprovalRequired);
//			if (!isApprovalRequired && savedInvoice.getStatusId() != 10) {
//				savedInvoice.setStatusId(40L);
//			}
//
//			BigDecimal totalCgst = BigDecimal.ZERO;
//			BigDecimal totalSgst = BigDecimal.ZERO;
//			BigDecimal totalIgst = BigDecimal.ZERO;
//			BigDecimal totalAmt = BigDecimal.ZERO;
//			BigDecimal netAmt = BigDecimal.ZERO;
//
//			for (InvoiceDetail d : savedInvoice.getInvoiceDetails()) {
//				totalAmt = totalAmt.add(BigDecimal.valueOf(d.getTotalAmt() == null ? 0 : d.getTotalAmt()));
//			}
//
//			BigDecimal insuranceAmt = savedInvoice.getInsuranceAmount() == null ? BigDecimal.ZERO
//					: savedInvoice.getInsuranceAmount();
//			savedInvoice.setInsuranceAmount(insuranceAmt);
//			BigDecimal freightAmt = savedInvoice.getFreightAmount() == null ? BigDecimal.ZERO
//					: savedInvoice.getFreightAmount();
//			savedInvoice.setFreightAmount(freightAmt);
//			BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
//
//			totalAmt = totalAmt.add(insuranceValue).add(freightAmt);
//			savedInvoice.setTotalAmt(totalAmt);
//
//			if (voucherType.isPresent()) {
//				if (voucherType.get().getIgstPercentage() != null) {
//					totalIgst = totalAmt.multiply(voucherType.get().getIgstPercentage()).divide(BigDecimal.valueOf(100),
//							2, RoundingMode.DOWN);
//					savedInvoice.setIgst(totalIgst);
//				} else {
//					BigDecimal cgst = voucherType.get().getCgstPercentage() != null
//							? voucherType.get().getCgstPercentage()
//							: BigDecimal.ZERO;
//					BigDecimal sgst = voucherType.get().getSgstPercentage() != null
//							? voucherType.get().getSgstPercentage()
//							: BigDecimal.ZERO;
//					BigDecimal hundred = BigDecimal.valueOf(100);
//
//					BigDecimal cgstPercent = cgst;
//					BigDecimal sgstPercent = sgst;
//
//					totalCgst = totalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					totalSgst = totalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					savedInvoice.setCgst(totalCgst);
//					savedInvoice.setSgst(totalSgst);
//				}
//			}
//			netAmt = netAmt.add(totalAmt).add(totalIgst).add(totalCgst).add(totalSgst);
//
//			if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")
//					&& "Scrape".equalsIgnoreCase(invoiceHdr.getProductType())) {
//				BigDecimal tcsPercentage = invoiceHdr.getTcsPercentage() == null ? BigDecimal.ZERO
//						: invoiceHdr.getTcsPercentage();
//				BigDecimal taxValue = netAmt.multiply(tcsPercentage.divide(BigDecimal.valueOf(100)));
//				savedInvoice.setTcsPercentage(tcsPercentage);
//				savedInvoice.setTcs(taxValue);
//				netAmt = netAmt.add(taxValue);
//			}
//			savedInvoice.setNetAmt(netAmt);
//			savedInvoice.setCashDiscount(totalCashDiscountAmount);
//			savedInvoice.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
//
//			List<RequestDiscountHeader> reqHdrs = requestDiscountHdrRepo.findCreditNoteByDealerCustomer(
//					savedInvoice.getDealerDirectCustomer(), savedInvoice.getCustomer(), savedInvoice.getInvoiceDate());
//			if (!reqHdrs.isEmpty()) {
//				RequestDiscountHeader reqHdr = reqHdrs.get(0);
//				List<RequestDiscountDetail> reqDets = requestDiscountDetailRepo
//						.findByRequestDiscountId(reqHdr.getRequestDiscountId());
//				if (!reqDets.isEmpty()) {
//					RequestDiscountDetail reqDet = reqDets.get(0);
//					savedInvoice.setCashDiscountPercentageForCreditNote(reqDet.getDiscountPercentage());
//					Long customerId = "Self".equalsIgnoreCase(savedInvoice.getBillTo())
//							? savedInvoice.getDealerDirectCustomer()
//							: savedInvoice.getCustomer();
//					Optional<CustomerMaster> custOpt = customerRepository.findById(customerId);
//					if (custOpt.isPresent()) {
//						savedInvoice.setCashDiscountDays(custOpt.get().getCashDiscountDays());
//					}
//				}
//			}
//			savedInvoice = invoiceHdrRepo.save(savedInvoice);
//
//			// ===== STEP: UPDATE CO HDR INVOICE COMPLETION STATUS =====
//
//			// Collect all affected CO HDR IDs from invoice
//			if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Order Invoice")) {
//				Set<Long> coHdrIds = new HashSet<>();
//
//				for (InvoiceDetail det : savedInvoice.getInvoiceDetails()) {
//					if (det.getRowId() != null) {
//						CoDetail cd = coDetailRepo.findById(det.getRowId()).orElse(null);
//						if (cd != null && cd.getCoHdr() != null) {
//							coHdrIds.add(cd.getCoHdr().getRowId());
//						}
//					}
//				}
//
//				// Process EACH CO HDR independently
//				for (Long coHdrId : coHdrIds) {
//
//					CoHdr coHdr = coHdrRepo.findById(coHdrId)
//							.orElseThrow(() -> new RuntimeException("CO Header not found: " + coHdrId));
//
//					boolean allClosed = coHdr.getCoDetails().stream()
//							.allMatch(d -> "Closed".equalsIgnoreCase(d.getStatus()));
//
//					if (allClosed)
//						coHdr.setInvoiceStatus("Closed");
//					else {
//						coHdr.setInvoiceStatus("Open");
//					}
//
//					coHdrRepo.save(coHdr);
//				}
//			}
//
//			if (isApprovalRequired) {
//				String apporoval = "InvoiceProcess";
//
//				Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
//				if (approvalProcess.isPresent()) {
//
//					int i = 0;
//					if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//						ApprovalsHistory approvalHistory = new ApprovalsHistory();
//						approvalHistory.setAppType(approvalProcess.get().getProcessName());
//						approvalHistory.setId(savedInvoice.getInvoiceId());
//						approvalHistory.setAuthorityId(0);
//						approvalHistory.setShowApproval(0);
//						approvalHistory.setIsApproved(1);
//						approvalHistory.setApprovedBy(savedInvoice.getCreatedBy());
//
//						approvalsHisRepo.save(approvalHistory);
//					}
//					List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
//					Collections.sort(authorities);
//					for (ApprovalAuthorities authority : authorities) {
//						ApprovalsHistory approvalHistory = new ApprovalsHistory();
//						approvalHistory.setAppType(approvalProcess.get().getProcessName());
//						approvalHistory.setId(savedInvoice.getInvoiceId());
//						approvalHistory.setAuthorityId(authority.getAuthorityId());
//						if (approvalProcess.get().getApprovalType() == "Parallel") {
//							approvalHistory.setShowApproval(1);
//						} else {
//							if (i == 0) {
//								approvalHistory.setShowApproval(1);
//							} else {
//								approvalHistory.setShowApproval(0);
//							}
//						}
//
//						approvalsHisRepo.save(approvalHistory);
//						i++;
//					}
//
//				}
//			}
//
//			// ======= STEP 14: CLONE INVOICE (Pertanian / Ramnas) - fixed (no shared
//			int company = savedInvoice.getCompanyId(); // Pertanian / Ramnas
//			boolean cloneRequired = (company == 2);
//
//			if (cloneRequired) {
//
//				// ================== 1. PREPARE CLONE HEADER ==================
//
//				InvoiceHdr clone = new InvoiceHdr();
//
//				BeanUtils.copyProperties(savedInvoice, clone, "invoiceId", "invoiceDetails", "invoiceDiscount",
//						"company", "dealers", "customers", "productGroupMaster", "invoiceStatusMaster", "company",
//						"companyId", "companyLocation", "invoiceNo", "statusId");
//
//				clone.setInvoiceId(null);
//				clone.setCompanyId(1); // Sripathi
//				clone.setInvoiceDate(savedInvoice.getInvoiceDate());
//				if (invoiceHdr.getStatusId() != 10) {
//					String invoiceNoForClone = orderSequenceService.getNextInvoiceNo(LocalDate.now(),
//							clone.getCompanyId(), invoiceHdr.getProductCategoryId(), clone.getUnit());
//					clone.setInvoiceNo(invoiceNoForClone);
//				}
//				Optional<InvoiceCompanyMaster> companyMas = invoiceCompanyRepo.findById(clone.getCompanyId());
//				if (companyMas.isPresent())
//					clone.setCompanyLocation(companyMas.get().getCompanyAddress());
//				clone.setApprovalRequired(false);
//				clone.setStatusId(40L);
//
//				// Manually Setting Voucher Type & Sales Ledger
//				List<VoucherTypeMaster> voucherTypeMaster = voucherTypeMasterRepo.findByUnit(clone.getUnit());
//				Long VoucherId = "PM 4".equalsIgnoreCase(clone.getUnit()) ? 41L : 210L;
//				if (voucherTypeMaster.size() > 0) {
//					VoucherId = voucherTypeMaster.get(0).getId();
//				}
//				clone.setVoucherId(VoucherId);
//				Long VoucherTypeId = getVoucherTypeIdByUnit(clone.getUnit());
//				clone.setVoucherTypeId(VoucherTypeId);
//				Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo.findById(clone.getVoucherTypeId());
//				clone.setCloneInvoiceId(savedInvoice.getInvoiceId());
//
//				BigDecimal totalCDAmountForClone = BigDecimal.ZERO;
//
//				// ================== 2. FIND CUSTOMER & TAX MODE ==================
//
//				Optional<InvoiceCompanyMaster> companyOpt = invoiceCompanyRepo.findById(2);
//
//				CustomerMaster cloneCustomer = null;
//
//				if (companyOpt.isPresent()) {
//					String gstNo = companyOpt.get().getGst();
//					List<CustomerMaster> customers = customerRepository.findByCustomerGst(gstNo);
//
//					if (!customers.isEmpty()) {
//						cloneCustomer = customers.get(0);
//						clone.setDealerDirectCustomer(cloneCustomer.getId());
//						clone.setBillToAddr(cloneCustomer.getCustomerAddress());
//						clone.setCustomer(savedInvoice.getCustomer());
//					}
//				}
//
//				clone.setBillTo("Customer");
//				InvoiceHdr cloneSaved = invoiceHdrRepo.save(clone);
//				ProductGroupMaster group = productGroupMasterRepo.findById(cloneSaved.getProductCategoryId())
//						.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));
//				Double cloneInvoiceDiscount = group.getCloneInvoiceDiscount() == null ? 0.0
//						: group.getCloneInvoiceDiscount();
//
//				// ================== 3. CLONE DETAILS (PRICE - 500) ==================
//
//				Map<Long, Long> itemMap = new HashMap<>();
//				Map<Long, InvoiceDetail> newDetailsById = new HashMap<>();
//				List<InvoiceDetail> clonedDetails = new ArrayList<>();
//
//				for (InvoiceDetail oldDet : savedInvoice.getInvoiceDetails()) {
//
//					InvoiceDetail newDet = new InvoiceDetail();
//					BeanUtils.copyProperties(oldDet, newDet, "invoiceItemId", "invoiceHdr");
//
//					newDet.setInvoiceItemId(null);
//					newDet.setInvoiceHdr(cloneSaved);
//
//					double originalPrice = oldDet.getStdPrice() != null ? oldDet.getStdPrice() : 0.0;
//					double clonePrice = Math.max(0, originalPrice - cloneInvoiceDiscount);
//					if (clonePrice <= 0)
//						throw new RuntimeException("Clone Price Cannot Be Less Than Or Equal To Zero");
//					newDet.setStdPrice(clonePrice);
//
//					InvoiceDetail savedDet = invoiceDetailsRepo.save(newDet);
//
//					itemMap.put(oldDet.getInvoiceItemId(), savedDet.getInvoiceItemId());
//					newDetailsById.put(savedDet.getInvoiceItemId(), savedDet);
//					clonedDetails.add(savedDet);
//				}
//
//				// ================== 4. CLONE DISCOUNTS ==================
//
//				Map<Long, BigDecimal> totalDiscountPerItem = new HashMap<>();
//
//				for (InvoiceDetail oldDet : savedInvoice.getInvoiceDetails()) {
//
//					Long newItemId = itemMap.get(oldDet.getInvoiceItemId());
//					if (newItemId == null)
//						continue;
//
//					List<InvoiceDiscount> discounts = invoiceDiscountRepo
//							.findByInvoiceItemId(oldDet.getInvoiceItemId());
//
//					if (discounts.size() > 0) {
//						InvoiceDetail newDet = newDetailsById.get(newItemId);
//						BigDecimal qty = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
//								? newDet.getReelWeight() != null ? newDet.getReelWeight().divide(new BigDecimal("1000"))
//										: BigDecimal.ZERO
//								: newDet.getLoadedWeight() != null
//										? newDet.getLoadedWeight().divide(new BigDecimal("1000"))
//										: BigDecimal.ZERO;
//
//						BigDecimal qtyInKg = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
//								? newDet.getReelWeight() != null ? newDet.getReelWeight() : BigDecimal.ZERO
//								: newDet.getLoadedWeight() != null ? newDet.getLoadedWeight() : BigDecimal.ZERO;
//
//						BigDecimal basic = BigDecimal.valueOf(newDet.getStdPrice()).divide(BigDecimal.valueOf(1000))
//								.multiply(qtyInKg);
//
//						for (InvoiceDiscount oldDisc : discounts) {
//
//							InvoiceDiscount newDisc = new InvoiceDiscount();
//							BeanUtils.copyProperties(oldDisc, newDisc, "id");
//							newDisc.setId(null);
//							newDisc.setInvoiceItemId(newItemId);
//
//							BigDecimal discountAmt = BigDecimal.ZERO;
//
//							if (oldDisc.getDiscountPercentage() != null && oldDisc.getDiscountPercentage() > 0) {
//								discountAmt = basic.multiply(BigDecimal.valueOf(oldDisc.getDiscountPercentage()))
//										.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//							} else if (oldDisc.getDiscountPerMt() != null && oldDisc.getDiscountPerMt() > 0) {
//								discountAmt = BigDecimal.valueOf(oldDisc.getDiscountPerMt()).multiply(qty);
//							}
//
//							newDisc.setDiscountAmount(discountAmt.doubleValue());
//							invoiceDiscountRepo.save(newDisc);
//
//							totalDiscountPerItem.merge(newItemId, discountAmt, BigDecimal::add);
//						}
//					}
//				}
//
//				BigDecimal gstPerc = BigDecimal.ZERO;
//				if (manageUnitLedger.isPresent()) {
//					gstPerc = manageUnitLedger.get().getCgstPercentage();
//				} else {
//					gstPerc = BigDecimal.valueOf(9);
//				}
//
//				// ================== 5. RECALCULATE GST & TOTAL ==================
//
//				for (InvoiceDetail det : clonedDetails) {
//
//					BigDecimal qty = BigDecimal.ZERO;
//					BigDecimal stdPrice = BigDecimal.ZERO;
//					if (invoiceHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//						qty = det.getQuantity();
//						stdPrice = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice()) : BigDecimal.ZERO;
//					} else {
//
//						qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
//								? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
//								: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;
//						stdPrice = BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000));
//					}
//					BigDecimal basic = stdPrice.multiply(qty);
//
//					BigDecimal discount = totalDiscountPerItem.getOrDefault(det.getInvoiceItemId(), BigDecimal.ZERO);
//
//					BigDecimal finalAmt = basic.subtract(discount);
//
//					BigDecimal cashDiscountForClone = finalAmt.multiply(cashDiscountPerc);
//
//					totalCDAmountForClone = totalCDAmountForClone.add(cashDiscountForClone);
//
//					finalAmt = finalAmt.subtract(cashDiscountForClone);
//
//					if (finalAmt.compareTo(BigDecimal.ZERO) < 0)
//						finalAmt = BigDecimal.ZERO;
//
//					BigDecimal gstAmt = BigDecimal.ZERO;
//
//					BigDecimal hundred = BigDecimal.valueOf(100);
//
//					BigDecimal cgstPercent = gstPerc;
//					BigDecimal sgstPercent = gstPerc;
//
//					totalCgst = finalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					totalSgst = finalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					gstAmt = gstAmt.add(totalCgst).add(totalSgst);
//					det.setCgst(totalCgst.doubleValue());
//					det.setSgst(totalSgst.doubleValue());
//					det.setIgst(null);
//
//					det.setDealerDiscount(discount.doubleValue());
//					det.setTotalAmt(finalAmt.doubleValue());
//					det.setNetAmt(finalAmt.add(gstAmt).doubleValue());
//
//					invoiceDetailsRepo.save(det);
//				}
//
//				// ================== 6. UPDATE CLONE HEADER TOTALS ==================
//
//				BigDecimal totalCgstForClone = BigDecimal.ZERO;
//				BigDecimal totalSgstForClone = BigDecimal.ZERO;
//				BigDecimal totalAmtForClone = BigDecimal.ZERO;
//				BigDecimal netAmtForClone = BigDecimal.ZERO;
//
//				for (InvoiceDetail d : clonedDetails) {
//					totalAmtForClone = totalAmtForClone
//							.add(d.getTotalAmt() == null ? BigDecimal.ZERO : BigDecimal.valueOf(d.getTotalAmt()));
//				}
//
//				BigDecimal insuranceAmtForClone = savedInvoice.getInsuranceAmount() == null ? BigDecimal.ZERO
//						: savedInvoice.getInsuranceAmount().divide(new BigDecimal("100"));
//
//				cloneSaved.setInsuranceAmount(savedInvoice.getInsuranceAmount() == null ? BigDecimal.ZERO
//						: savedInvoice.getInsuranceAmount());
//
//				BigDecimal freightAmtForClone = savedInvoice.getFreightAmount() == null ? BigDecimal.ZERO
//						: savedInvoice.getFreightAmount();
//				cloneSaved.setFreightAmount(freightAmtForClone);
//
//				BigDecimal insuranceValueForClonet = totalAmtForClone.multiply(insuranceAmtForClone);
//
//				totalAmtForClone = totalAmtForClone.add(insuranceValueForClonet).add(freightAmtForClone);
//				cloneSaved.setTotalAmt(totalAmtForClone);
//
//				cloneSaved.setIgst(null);
//
//				BigDecimal cgst = gstPerc;
//				BigDecimal sgst = gstPerc;
//				BigDecimal hundred = BigDecimal.valueOf(100);
//
//				BigDecimal cgstPercent = cgst;
//				BigDecimal sgstPercent = sgst;
//
//				totalCgstForClone = totalAmtForClone.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//				totalSgstForClone = totalAmtForClone.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//				cloneSaved.setCgst(totalCgstForClone);
//				cloneSaved.setSgst(totalSgstForClone);
//
//				netAmtForClone = netAmtForClone.add(totalAmtForClone).add(totalCgstForClone).add(totalSgstForClone);
//
//				cloneSaved.setNetAmt(netAmtForClone);
//				cloneSaved.setCashDiscount(totalCDAmountForClone);
//				cloneSaved.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
//				cloneSaved.setStatusId(40L);
//
//				invoiceHdrRepo.save(cloneSaved);
//			}
//
//			// ========== STEP 3: RETURN FULL INVOICE DETAILS ==========
//			return invoiceHdrRepo.findById(savedInvoice.getInvoiceId())
//					.orElseThrow(() -> new RuntimeException("Invoice not found"));
//
//		} catch (
//
//		Exception e) {
//			e.printStackTrace(); // ?? THIS WILL SHOW THE REAL LINE
//			System.out.println("Exception type = " + e.getClass().getName());
//			throw e;
//		}
//	}
//
//	private Long getVoucherTypeIdByUnit(String unit) {
//
//		switch (unit) {
//
//		case "PM 1":
//			return 24L;
//
//		case "PM 2":
//			return 210L;
//
//		case "PM 3":
//			return 13L;
//
//		case "PM 4":
//			return 41L;
//
//		case "PM 5":
//			return 34L;
//
//		default:
//			return 210L;
//		}
//	}
//
//	private BigDecimal getExcessPercent(BigDecimal qty) {
//		return excessPercentRuleForInvoiceRepo.findMatchingRule(qty).map(ExcessPercentRuleForInvoice::getPercentage)
//				.orElseThrow(() -> new RuntimeException("No excess percent rule found for qty: " + qty));
//	}
//
//	@Transactional
//	public InvoiceHdr updateInvoice(InvoiceHdr updatedHdr) {
//
//		try {
//			InvoiceHdr existing = invoiceHdrRepo.findById(updatedHdr.getInvoiceId())
//					.orElseThrow(() -> new RuntimeException("Invoice not found"));
//
//			boolean isApprovalRequired = false;
//
//			// =====================================================
//			// 1?? CAPTURE OLD SNAPSHOT (QTY + MAPPED VALUES)
//			// =====================================================
//			Map<Long, BigDecimal> oldInvoiceQtyMap = existing.getInvoiceDetails().stream()
//					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toMap(InvoiceDetail::getInvoiceItemId,
//							d -> d.getInvoicedQty() != null ? d.getInvoicedQty() : BigDecimal.ZERO));
//
//			Map<Long, String> oldMappedValueMap = existing.getInvoiceDetails().stream()
//					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toMap(InvoiceDetail::getInvoiceItemId,
//							d -> d.getProductQuality() + "-" + d.getGsm() + "-" + d.getSizeA() + "-" + d.getSizeB()));
//
//			// ? CAPTURE COMPANY IDs BEFORE HEADER UPDATE OVERWRITES THEM
//			int oldCompanyId = existing.getCompanyId();
//			int newCompanyId = updatedHdr.getCompanyId();
//
//			// =====================================================
//			// 2?? HEADER UPDATES
//			// =====================================================
//			existing.setDeliveryAddress1(updatedHdr.getDeliveryAddress1());
//			existing.setDeliveryAddress(updatedHdr.getDeliveryAddress());
//			existing.setProductCategoryId(updatedHdr.getProductCategoryId());
//			existing.setDealerDirectCustomer(updatedHdr.getDealerDirectCustomer());
//			existing.setCustomer(updatedHdr.getCustomer());
//			existing.setBillTo(updatedHdr.getBillTo());
//			existing.setCompanyId(updatedHdr.getCompanyId());
//			existing.setCompanyLocation(updatedHdr.getCompanyLocation());
//			existing.setFreightAmount(updatedHdr.getFreightAmount());
//			existing.setInsurance(updatedHdr.getInsurance());
//			existing.setInsuranceAmount(updatedHdr.getInsuranceAmount());
//			existing.setVehicleNo(updatedHdr.getVehicleNo());
//			existing.setFscCertificateNo(updatedHdr.getFscCertificateNo());
//			existing.setPaymentTerms(updatedHdr.getPaymentTerms());
//			existing.setStatusId(updatedHdr.getStatusId());
//			existing.setUnit(updatedHdr.getUnit());
//			existing.setVoucherTypeId(updatedHdr.getVoucherTypeId());
//			existing.setInsuranceNo(updatedHdr.getInsuranceNo());
//			existing.setReasonForApproval(updatedHdr.getReasonForApproval());
//			existing.setEffectiveInvoiceDate(updatedHdr.getEffectiveInvoiceDate());
//			existing.setDispatchDeliveryAddress(updatedHdr.getDispatchDeliveryAddress());
//			existing.setInvoiceDate(updatedHdr.getInvoiceDate());
//			existing.setTcsPercentage(updatedHdr.getTcsPercentage());
//			existing.setBillToAddr(updatedHdr.getBillToAddr());
//			existing.setTallyName(updatedHdr.getTallyName());
//			existing.setConsigneeGstNo(updatedHdr.getConsigneeGstNo());
//			existing.setConsigneeName(updatedHdr.getConsigneeName());
//
//			if (existing.getInvoiceNo() == null || existing.getInvoiceNo().isEmpty()) {
//				String invoiceNo = orderSequenceService.getNextInvoiceNo(LocalDate.now(), updatedHdr.getCompanyId(),
//						updatedHdr.getProductCategoryId(), updatedHdr.getUnit());
//				existing.setInvoiceNo(invoiceNo);
//			}
//
//			Optional<ManageUnitLedger> voucherType = manageUnitLedgerRepo.findById(existing.getVoucherTypeId());
//
//			Optional<UnitMaster> unitMasOpt = unitRepository.findByUnitName(existing.getUnit());
//			if (unitMasOpt.isPresent())
//				existing.setSalesLedger(unitMasOpt.get().getSalesLedger());
//
//			if ("Others".equalsIgnoreCase(updatedHdr.getDeliveryAddress1())
//					&& !Objects.equals(existing.getDeliveryAddress(), updatedHdr.getDeliveryAddress())) {
//				isApprovalRequired = true;
//			}
//
//			// =====================================================
//			// 3?? IDENTIFY DELETED ITEMS
//			// =====================================================
//			Set<Long> existingIds = existing.getInvoiceDetails().stream().map(InvoiceDetail::getInvoiceItemId)
//					.filter(Objects::nonNull).collect(Collectors.toSet());
//
//			Set<Long> incomingIds = updatedHdr.getInvoiceDetails().stream().map(InvoiceDetail::getInvoiceItemId)
//					.filter(Objects::nonNull).collect(Collectors.toSet());
//
//			Set<Long> deletedIds = new HashSet<>(existingIds);
//			deletedIds.removeAll(incomingIds);
//
//			// =====================================================
//			// 4?? ROLLBACK CO QTY FOR DELETED ITEMS
//			// =====================================================
//			for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {
//
//				if (!deletedIds.contains(oldDet.getInvoiceItemId()))
//					continue;
//				if (oldDet.getRowId() == null)
//					continue;
//
//				CoDetail coDetail = coDetailRepo.findById(oldDet.getRowId())
//						.orElseThrow(() -> new RuntimeException("CO Detail not found"));
//
//				BigDecimal rollbackQty = oldInvoiceQtyMap.getOrDefault(oldDet.getInvoiceItemId(), BigDecimal.ZERO);
//
//				BigDecimal newInvQty = coDetail.getInvoicedQty().subtract(rollbackQty);
//				if (newInvQty.compareTo(BigDecimal.ZERO) < 0)
//					newInvQty = BigDecimal.ZERO;
//
//				coDetail.setInvoicedQty(newInvQty);
//				coDetail.setBalanceQty(coDetail.getQuantity().subtract(newInvQty));
//				coDetail.setStatus(newInvQty.compareTo(coDetail.getQuantity()) >= 0 ? "Closed" : "Open");
//
//				coDetailRepo.save(coDetail);
//			}
//
////			if (!deletedIds.isEmpty()) {
////				invoiceDiscountRepo.deleteByInvoiceItemIdIn(deletedIds);
////			}
//			invoiceDiscountRepo.deleteByInvoiceItemIdIn(existingIds);
//
//			// =====================================================
//			// 5?? SYNC INVOICE ITEMS
//			// =====================================================
//			Map<Long, InvoiceDetail> existingItemMap = existing.getInvoiceDetails().stream()
//					.filter(d -> d.getInvoiceItemId() != null)
//					.collect(Collectors.toMap(InvoiceDetail::getInvoiceItemId, d -> d));
//
//			List<InvoiceDetail> finalItems = new ArrayList<>();
//
//			for (InvoiceDetail incoming : updatedHdr.getInvoiceDetails()) {
//
//				InvoiceDetail det = incoming.getInvoiceItemId() != null
//						? existingItemMap.getOrDefault(incoming.getInvoiceItemId(), new InvoiceDetail())
//						: new InvoiceDetail();
//
//				det.setInvoiceHdr(existing);
//				BeanUtils.copyProperties(incoming, det, "invoiceItemId", "invoiceHdr", "invoicedQty");
//
//				finalItems.add(det);
//			}
//
//			existing.getInvoiceDetails().clear();
//			existing.getInvoiceDetails().addAll(finalItems);
//
//			existing = invoiceHdrRepo.save(existing);
//
//			// ================= CASH DISCOUNT (HEADER LEVEL) =================
//
//			BigDecimal cashDiscountPerc = BigDecimal.ZERO;
//			BigDecimal totalCashDiscountAmount = BigDecimal.ZERO;
//
//			List<Long> coDetIds = existing.getInvoiceDetails().stream().map(InvoiceDetail::getRowId)
//					.filter(Objects::nonNull).collect(Collectors.toList());
//
//			// fetch all discount items
//			List<CoDetailDiscount> allDiscountItems = coDetIds.isEmpty() ? Collections.emptyList()
//					: coDetailDiscountRepo.findByCoDetailIdIn(coDetIds);
//
//			// store in map using coDetailId
//			Map<Long, List<CoDetailDiscount>> discountItemsMap = allDiscountItems.stream()
//					.filter(item -> item.getCoDetailId() != null)
//					.collect(Collectors.groupingBy(CoDetailDiscount::getCoDetailId));
//
//			// find CD from discount list
//			for (CoDetailDiscount disc : allDiscountItems) {
//				if ("Yes".equalsIgnoreCase(disc.getIsApplicable())
//						&& ("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
//								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {
//
//					if (disc.getDiscountPercentage() != null) {
//						cashDiscountPerc = BigDecimal.valueOf(disc.getDiscountPercentage())
//								.divide(BigDecimal.valueOf(100));
//					}
//					break; // only one CD
//				}
//			}
//
//			// =====================================================
//			// 6?? APPLY QTY, DISCOUNTS & APPROVAL LOGIC
//			// =====================================================
//			for (InvoiceDetail det : existing.getInvoiceDetails()) {
//
//				String oldMapped = oldMappedValueMap.get(det.getInvoiceItemId());
//				String newMapped = det.getProductQuality() + "-" + det.getGsm() + "-" + det.getSizeA() + "-"
//						+ det.getSizeB();
//
//				boolean isValueChanged = oldMapped != null && !oldMapped.equalsIgnoreCase(newMapped);
//
//				BigDecimal qty = BigDecimal.ZERO;
//				BigDecimal qtyInMt = BigDecimal.ZERO;
//				BigDecimal price = BigDecimal.ZERO;
//				if (updatedHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//					qty = det.getQuantity();
//					price = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice()) : BigDecimal.ZERO;
//				} else {
//					qtyInMt = det.getModeOfPacking().equalsIgnoreCase("Reel")
//							? det.getReelWeight() != null ? det.getReelWeight().divide(new BigDecimal("1000"))
//									: BigDecimal.ZERO
//							: det.getLoadedWeight() != null ? det.getLoadedWeight().divide(new BigDecimal("1000"))
//									: BigDecimal.ZERO;
//					qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
//							? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
//							: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;
//
//					price = det.getStdPrice() != null
//							? BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000))
//							: BigDecimal.ZERO;
//
//					BigDecimal allowedQty = det.getQuantity()
//							.add(det.getQuantity().multiply(getExcessPercent(det.getQuantity())));
//					if (qtyInMt.compareTo(allowedQty) > 0) {
//						isApprovalRequired = true;
//					}
//
//				}
//
//				BigDecimal totalBasic = qty.multiply(price);
//				BigDecimal totalDiscount = BigDecimal.ZERO;
//
//				List<CoDetailDiscount> discountItems = discountItemsMap.getOrDefault(det.getRowId(),
//						Collections.emptyList());
//
//				for (CoDetailDiscount disc : discountItems) {
//					if (!"Yes".equalsIgnoreCase(disc.getIsApplicable()))
//						continue;
//
////					boolean matched = false;
//
//					if (disc.getRequestDiscountDetailId() != null) {
//
//						if (("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
//								|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {
//
//							continue; // only one CD
//						}
//
//						Optional<RequestDiscountDetail> reqOpt = requestDiscountDetailRepo
//								.findById(disc.getRequestDiscountDetailId());
//
//						if (reqOpt.isPresent()) {
//
////							Set<Long> validProducts = requestDiscountProductRepo
////									.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId()).stream()
////									.map(RequestDiscountProduct::getProductId).collect(Collectors.toSet());
//							//
////							boolean productMatch = det.getProductId() != null
////									&& validProducts.contains(det.getProductId());
////							boolean gsmMatch = false;
//							//
////							if (det.getGsm() != null) {
////								for (RequestDiscountGsm gsm : requestDiscountGsmRepo
////										.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId())) {
//							//
////									BigDecimal from = BigDecimal.valueOf(gsm.getGsmFrom());
////									BigDecimal to = BigDecimal.valueOf(gsm.getGsmTo());
//							//
////									if (det.getGsm().compareTo(from) >= 0 && det.getGsm().compareTo(to) <= 0) {
////										gsmMatch = true;
////										break;
////									}
////								}
////							}
//							//
////							if (!productMatch || !gsmMatch) {
////								// ? Reject discount if NOT matched
////								matched = false;
////								continue; // move to next discount
////							}
//
//							if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0
//									&& reqOpt.get().getDiscountPercentage() != null
//									&& reqOpt.get().getDiscountPercentage() > 0) {
//
//								isApprovalRequired = disc.getDiscountPercentage()
//										.compareTo(reqOpt.get().getDiscountPercentage()) != 0;
//
//							} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0
//									&& reqOpt.get().getDiscountPerMt() != null && reqOpt.get().getDiscountPerMt() > 0) {
//
//								isApprovalRequired = disc.getDiscountPerMt()
//										.compareTo(reqOpt.get().getDiscountPerMt()) != 0;
//							}
//
////							String detailMode = det.getModeOfPacking() != null ? det.getModeOfPacking()
////									: det.getSizeB().compareTo(BigDecimal.ZERO) > 0 ? "Sheet" : "Reel";
//							//
////							String discountType = reqOpt.get().getRequestDiscountHeader().getDiscountType();
//
////							if (discountType.equalsIgnoreCase("Both") || discountType.equalsIgnoreCase(detailMode)) {
////								matched = true;
////							}
//
//						}
//
//					} else if ("Overall".equalsIgnoreCase(disc.getDiscountType())) {
////						matched = true;
//						isApprovalRequired = true;
//					} else if (disc.getLineItems() != null) {
//
////						String key = det.getProductQuality() + "-" + det.getGsm() + "-" + det.getSizeA() + "-"
////								+ det.getSizeB();
//
////						matched = disc.getLineItems().stream().anyMatch(i -> i.equalsIgnoreCase(key));
//						isApprovalRequired = true;
//					}
//
////					if (matched) {
//					InvoiceDiscount newDisc = new InvoiceDiscount();
////						BeanUtils.copyProperties(disc, newDisc);
//					newDisc.setDiscountName(disc.getDiscountName());
//					newDisc.setDiscountPercentage(disc.getDiscountPercentage());
//					newDisc.setDiscountPerMt(disc.getDiscountPerMt());
//					newDisc.setDiscountType(disc.getDiscountType());
//					newDisc.setDiscountRemarks(disc.getDiscountRemarks());
//					newDisc.setIds(disc.getIds());
//					newDisc.setIsApplicable(disc.getIsApplicable());
//					newDisc.setRequestDiscountDetailId(disc.getRequestDiscountDetailId());
//					newDisc.setId(null);
//					newDisc.setInvoiceItemId(det.getInvoiceItemId());
//
//					BigDecimal discount = BigDecimal.ZERO;
//					if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0) {
//						discount = totalBasic.multiply(BigDecimal.valueOf(disc.getDiscountPercentage()))
//								.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//					} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0) {
//						discount = BigDecimal.valueOf(disc.getDiscountPerMt()).multiply(qtyInMt);
//					}
//
//					newDisc.setDiscountAmount(discount.doubleValue());
//					invoiceDiscountRepo.save(newDisc);
//					totalDiscount = totalDiscount.add(discount);
////					}
//				}
//
//				if (totalBasic.compareTo(totalDiscount) < 0) {
//					throw new RuntimeException(
//							"Total Amount Cannot be less than Discount Amount : " + totalDiscount.doubleValue());
//				}
//
//				// Recalculate values
//				BigDecimal finalAmount = totalBasic.subtract(totalDiscount);
//
//				BigDecimal CashDiscountAmt = finalAmount.multiply(cashDiscountPerc);
//
//				totalCashDiscountAmount = totalCashDiscountAmount.add(CashDiscountAmt);
//
//				finalAmount = finalAmount.subtract(CashDiscountAmt);
//
//				BigDecimal gstPct = BigDecimal.ZERO;
//				BigDecimal gst = BigDecimal.ZERO;
//
//				if (voucherType.isPresent()) {
//					if (voucherType.get().getIgstPercentage() != null) {
//						gstPct = voucherType.get().getIgstPercentage();
//						gst = finalAmount.multiply(gstPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//						det.setIgst(gst.doubleValue());
//					} else {
//						BigDecimal cgst = voucherType.get().getCgstPercentage() != null
//								? voucherType.get().getCgstPercentage()
//								: BigDecimal.ZERO;
//						BigDecimal sgst = voucherType.get().getSgstPercentage() != null
//								? voucherType.get().getSgstPercentage()
//								: BigDecimal.ZERO;
//						gstPct = cgst.add(sgst);
//						gst = finalAmount.multiply(gstPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//						det.setCgst(gst.divide(BigDecimal.valueOf(2)).doubleValue());
//						det.setSgst(gst.divide(BigDecimal.valueOf(2)).doubleValue());
//					}
//					if (voucherType.get().getHsnCode() != null && !voucherType.get().getHsnCode().isEmpty()) {
//						det.setHsncode(voucherType.get().getHsnCode());
//					}
//				}
//
//				BigDecimal net = finalAmount.add(gst);
//				if (updatedHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//					if (updatedHdr.getProductType().equalsIgnoreCase("Scrape"))
//						det.setUom(det.getUom());
//					else
//						det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
//				} else {
//					det.setUom((det.getUom() != null && !det.getUom().isEmpty()) ? det.getUom() : "CM");
//				}
//				det.setTotalAmt(finalAmount.doubleValue());
//				det.setDealerDiscount(totalDiscount.doubleValue());
//				det.setNetAmt(net.doubleValue());
//
//				invoiceDetailsRepo.save(det);
//			}
//
//			// ========================================
//			// 5?? APPROVAL REBUILD LOGIC
//			// ========================================
//			existing.setApprovalRequired(isApprovalRequired);
//
//			if (isApprovalRequired) {
//				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("InvoiceProcess",
//						updatedHdr.getInvoiceId());
//				if (approvalHist.isEmpty()) {
//					String apporoval = "InvoiceProcess";
//
//					Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
//					if (approvalProcess.isPresent()) {
//
//						int i = 0;
//						if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//							ApprovalsHistory approvalHistory = new ApprovalsHistory();
//							approvalHistory.setAppType(approvalProcess.get().getProcessName());
//							approvalHistory.setId(updatedHdr.getInvoiceId());
//							approvalHistory.setAuthorityId(0);
//							approvalHistory.setShowApproval(0);
//							approvalHistory.setIsApproved(1);
//							approvalHistory.setApprovedBy(updatedHdr.getCreatedBy());
//
//							approvalsHisRepo.save(approvalHistory);
//						}
//						List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
//						Collections.sort(authorities);
//						for (ApprovalAuthorities authority : authorities) {
//							ApprovalsHistory approvalHistory = new ApprovalsHistory();
//							approvalHistory.setAppType(approvalProcess.get().getProcessName());
//							approvalHistory.setId(updatedHdr.getInvoiceId());
//							approvalHistory.setAuthorityId(authority.getAuthorityId());
//							if (approvalProcess.get().getApprovalType() == "Parallel") {
//								approvalHistory.setShowApproval(1);
//							} else {
//								if (i == 0) {
//									approvalHistory.setShowApproval(1);
//								} else {
//									approvalHistory.setShowApproval(0);
//								}
//							}
//
//							approvalsHisRepo.save(approvalHistory);
//							i++;
//						}
//
//					}
//				} else {
//					for (int i = 0; i < approvalHist.size(); i++) {
//						ApprovalsHistory h = approvalHist.get(i);
//						if (i == 0) {
//							h.setApprovedBy(updatedHdr.getCreatedBy());
//							h.setUpdatedOn(LocalDateTime.now());
//							h.setApproverRemarks("NA");
//							h.setIsApproved(1);
//							h.setIsCancelled(0);
//							h.setShowApproval(i == 1 ? 1 : 0);
//						} else {
//							h.setApprovedBy(0);
//							h.setApproverRemarks("");
//							h.setIsApproved(0);
//							h.setIsCancelled(0);
//							h.setShowApproval(i == 1 ? 1 : 0);
//						}
//						approvalsHisRepo.save(h);
//					}
//				}
//			} else if (!isApprovalRequired && existing.getStatusId() != 10) {
//				existing.setStatusId(40L);
//			}
//
//			BigDecimal totalCgst = BigDecimal.ZERO;
//
//			BigDecimal totalSgst = BigDecimal.ZERO;
//
//			BigDecimal totalIgst = BigDecimal.ZERO;
//
//			BigDecimal totalAmt = existing.getInvoiceDetails().stream()
//					.map(d -> d.getTotalAmt() == null ? BigDecimal.ZERO : BigDecimal.valueOf(d.getTotalAmt()))
//					.reduce(BigDecimal.ZERO, BigDecimal::add);
//
//			BigDecimal netAmt = BigDecimal.ZERO;
//
//			BigDecimal insuranceAmt = existing.getInsuranceAmount() == null ? BigDecimal.ZERO
//					: existing.getInsuranceAmount();
//
//			BigDecimal freightAmt = existing.getFreightAmount() == null ? BigDecimal.ZERO : existing.getFreightAmount();
//			BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
//
//			totalAmt = totalAmt.add(insuranceValue).add(freightAmt);
//			existing.setTotalAmt(totalAmt);
//
//			if (voucherType.isPresent()) {
//				if (voucherType.get().getIgstPercentage() != null) {
//					totalIgst = totalAmt.multiply(voucherType.get().getIgstPercentage()).divide(BigDecimal.valueOf(100),
//							2, RoundingMode.DOWN);
//					existing.setIgst(totalIgst);
//				} else {
//					BigDecimal cgst = voucherType.get().getCgstPercentage() != null
//							? voucherType.get().getCgstPercentage()
//							: BigDecimal.ZERO;
//					BigDecimal sgst = voucherType.get().getSgstPercentage() != null
//							? voucherType.get().getSgstPercentage()
//							: BigDecimal.ZERO;
//					BigDecimal hundred = BigDecimal.valueOf(100);
//
//					BigDecimal cgstPercent = cgst;
//					BigDecimal sgstPercent = sgst;
//
//					totalCgst = totalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					totalSgst = totalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					existing.setCgst(totalCgst);
//					existing.setSgst(totalSgst);
//
//				}
//			}
//			netAmt = netAmt.add(totalAmt).add(totalIgst).add(totalSgst).add(totalCgst);
//
//			if (updatedHdr.getInvoiceType().equalsIgnoreCase("Manual Invoice")
//					&& "Scrape".equalsIgnoreCase(updatedHdr.getProductType())) {
//				BigDecimal tcsPercentage = updatedHdr.getTcsPercentage() == null ? BigDecimal.ZERO
//						: updatedHdr.getTcsPercentage();
//				BigDecimal taxValue = netAmt.multiply(tcsPercentage.divide(BigDecimal.valueOf(100)));
//				existing.setTcsPercentage(tcsPercentage);
//				existing.setTcs(taxValue);
//				netAmt = netAmt.add(taxValue);
//			}
//			existing.setNetAmt(netAmt);
//			existing.setCashDiscount(totalCashDiscountAmount);
//			existing.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
//			existing = invoiceHdrRepo.save(existing);
//
//			// ===== STEP: UPDATE CO HDR INVOICE COMPLETION STATUS =====
//
//			// Collect all affected CO HDR IDs from invoice
//			if (existing.getInvoiceType().equalsIgnoreCase("Order Invoice")) {
//				Set<Long> coHdrIds = new HashSet<>();
//
//				for (InvoiceDetail det : existing.getInvoiceDetails()) {
//					if (det.getRowId() != null) {
//						CoDetail cd = coDetailRepo.findById(det.getRowId()).orElse(null);
//						if (cd != null && cd.getCoHdr() != null) {
//							coHdrIds.add(cd.getCoHdr().getRowId());
//						}
//					}
//				}
//
//				// Process EACH CO HDR independently
//				for (Long coHdrId : coHdrIds) {
//
//					CoHdr coHdr = coHdrRepo.findById(coHdrId)
//							.orElseThrow(() -> new RuntimeException("CO Header not found: " + coHdrId));
//
//					boolean allClosed = coHdr.getCoDetails().stream()
//							.allMatch(d -> "Closed".equalsIgnoreCase(d.getStatus()));
//
//					if (allClosed)
//						coHdr.setInvoiceStatus("Closed");
//					else {
//						coHdr.setInvoiceStatus("Open");
//					}
//
//					coHdrRepo.save(coHdr);
//				}
//			}
//
//			boolean companyChanged = oldCompanyId != newCompanyId;
//
//			if (companyChanged) {
//
//				if (oldCompanyId == 1 && newCompanyId == 2) {
//					// ================== 1. PREPARE CLONE HEADER ==================
//
//					InvoiceHdr clone = new InvoiceHdr();
//
//					BeanUtils.copyProperties(existing, clone, "invoiceId", "invoiceDetails", "invoiceDiscount",
//							"company", "dealers", "customers", "productGroupMaster", "invoiceStatusMaster", "company",
//							"companyId", "companyLocation", "invoiceNo", "statusId");
//
//					clone.setInvoiceId(null);
//					clone.setCompanyId(1); // Sripathi
//					clone.setInvoiceDate(existing.getInvoiceDate());
//					String invoiceNoForClone = orderSequenceService.getNextInvoiceNo(LocalDate.now(),
//							clone.getCompanyId(), existing.getProductCategoryId(), existing.getUnit());
//					clone.setInvoiceNo(invoiceNoForClone);
//					Optional<InvoiceCompanyMaster> companyMas = invoiceCompanyRepo.findById(clone.getCompanyId());
//					if (companyMas.isPresent())
//						clone.setCompanyLocation(companyMas.get().getCompanyAddress());
//					clone.setApprovalRequired(false);
//
//					// Manually Setting Voucher Type & Sales Ledger
//					List<VoucherTypeMaster> voucherTypeMaster = voucherTypeMasterRepo.findByUnit(clone.getUnit());
//					Long VoucherId = "PM 4".equalsIgnoreCase(clone.getUnit()) ? 41L : 210L;
//					if (voucherTypeMaster.size() > 0) {
//						VoucherId = voucherTypeMaster.get(0).getId();
//					}
//					clone.setVoucherId(VoucherId);
//					Long VoucherTypeId = getVoucherTypeIdByUnit(clone.getUnit());
//					clone.setVoucherTypeId(VoucherTypeId);
//					Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo
//							.findById(clone.getVoucherTypeId());
//					clone.setStatusId(40L);
//					clone.setCloneInvoiceId(existing.getInvoiceId());
//
//					BigDecimal totalCDAmountForClone = BigDecimal.ZERO;
//
//					// ================== 2. FIND CUSTOMER & TAX MODE ==================
//
//					Optional<InvoiceCompanyMaster> companyOpt = invoiceCompanyRepo.findById(2);
//
//					CustomerMaster cloneCustomer = null;
//
//					if (companyOpt.isPresent()) {
//						String gstNo = companyOpt.get().getGst();
//						List<CustomerMaster> customers = customerRepository.findByCustomerGst(gstNo);
//
//						if (!customers.isEmpty()) {
//							cloneCustomer = customers.get(0);
//							clone.setDealerDirectCustomer(cloneCustomer.getId());
//							clone.setBillToAddr(cloneCustomer.getCustomerAddress());
//							clone.setCustomer(existing.getCustomer());
//						}
//					}
//
//					clone.setBillTo("Customer");
//					InvoiceHdr cloneSaved = invoiceHdrRepo.save(clone);
//					ProductGroupMaster group = productGroupMasterRepo.findById(cloneSaved.getProductCategoryId())
//							.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));
//					Double cloneInvoiceDiscount = group.getCloneInvoiceDiscount() == null ? 0.0
//							: group.getCloneInvoiceDiscount();
//
//					// ================== 3. CLONE DETAILS (PRICE - 500) ==================
//
//					Map<Long, Long> itemMap = new HashMap<>();
//					Map<Long, InvoiceDetail> newDetailsById = new HashMap<>();
//					List<InvoiceDetail> clonedDetails = new ArrayList<>();
//
//					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {
//
//						InvoiceDetail newDet = new InvoiceDetail();
//						BeanUtils.copyProperties(oldDet, newDet, "invoiceItemId", "invoiceHdr");
//
//						newDet.setInvoiceItemId(null);
//						newDet.setInvoiceHdr(cloneSaved);
//
//						double originalPrice = oldDet.getStdPrice() != null ? oldDet.getStdPrice() : 0.0;
//						double clonePrice = Math.max(0, originalPrice - cloneInvoiceDiscount);
//						if (clonePrice <= 0)
//							throw new RuntimeException("Clone Price Cannot Be Less Than Or Equal To Zero");
//						newDet.setStdPrice(clonePrice);
//
//						InvoiceDetail savedDet = invoiceDetailsRepo.save(newDet);
//
//						itemMap.put(oldDet.getInvoiceItemId(), savedDet.getInvoiceItemId());
//						newDetailsById.put(savedDet.getInvoiceItemId(), savedDet);
//						clonedDetails.add(savedDet);
//					}
//
//					// ================== 4. CLONE DISCOUNTS ==================
//
//					Map<Long, BigDecimal> totalDiscountPerItem = new HashMap<>();
//
//					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {
//
//						Long newItemId = itemMap.get(oldDet.getInvoiceItemId());
//						if (newItemId == null)
//							continue;
//
//						List<InvoiceDiscount> discounts = invoiceDiscountRepo
//								.findByInvoiceItemId(oldDet.getInvoiceItemId());
//
//						if (discounts.size() > 0) {
//							InvoiceDetail newDet = newDetailsById.get(newItemId);
//							BigDecimal qty = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
//									? newDet.getReelWeight() != null
//											? newDet.getReelWeight().divide(new BigDecimal("1000"))
//											: BigDecimal.ZERO
//									: newDet.getLoadedWeight() != null
//											? newDet.getLoadedWeight().divide(new BigDecimal("1000"))
//											: BigDecimal.ZERO;
//
//							BigDecimal qtyInKg = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
//									? newDet.getReelWeight() != null ? newDet.getReelWeight() : BigDecimal.ZERO
//									: newDet.getLoadedWeight() != null ? newDet.getLoadedWeight() : BigDecimal.ZERO;
//
//							BigDecimal basic = BigDecimal.valueOf(newDet.getStdPrice()).divide(BigDecimal.valueOf(1000))
//									.multiply(qtyInKg);
//
//							for (InvoiceDiscount oldDisc : discounts) {
//
//								InvoiceDiscount newDisc = new InvoiceDiscount();
//								BeanUtils.copyProperties(oldDisc, newDisc, "id");
//								newDisc.setId(null);
//								newDisc.setInvoiceItemId(newItemId);
//
//								BigDecimal discountAmt = BigDecimal.ZERO;
//
//								if (oldDisc.getDiscountPercentage() != null && oldDisc.getDiscountPercentage() > 0) {
//									discountAmt = basic.multiply(BigDecimal.valueOf(oldDisc.getDiscountPercentage()))
//											.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//								} else if (oldDisc.getDiscountPerMt() != null && oldDisc.getDiscountPerMt() > 0) {
//									discountAmt = BigDecimal.valueOf(oldDisc.getDiscountPerMt()).multiply(qty);
//								}
//
//								newDisc.setDiscountAmount(discountAmt.doubleValue());
//								invoiceDiscountRepo.save(newDisc);
//
//								totalDiscountPerItem.merge(newItemId, discountAmt, BigDecimal::add);
//							}
//						}
//					}
//
//					BigDecimal gstPerc = BigDecimal.ZERO;
//					if (manageUnitLedger.isPresent()) {
//						gstPerc = manageUnitLedger.get().getCgstPercentage();
//					} else {
//						gstPerc = BigDecimal.valueOf(9);
//					}
//
//					// ================== 5. RECALCULATE GST & TOTAL ==================
//
//					for (InvoiceDetail det : clonedDetails) {
//
//						BigDecimal qty = BigDecimal.ZERO;
//						BigDecimal stdPrice = BigDecimal.ZERO;
//						if (existing.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//							qty = det.getQuantity();
//							stdPrice = det.getStdPrice() != null ? BigDecimal.valueOf(det.getStdPrice())
//									: BigDecimal.ZERO;
//						} else {
//
//							qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
//									? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
//									: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;
//							stdPrice = BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000));
//						}
//						BigDecimal basic = stdPrice.multiply(qty);
//
//						BigDecimal discount = totalDiscountPerItem.getOrDefault(det.getInvoiceItemId(),
//								BigDecimal.ZERO);
//
//						BigDecimal finalAmt = basic.subtract(discount);
//
//						BigDecimal cashDiscountForClone = finalAmt.multiply(cashDiscountPerc);
//
//						totalCDAmountForClone = totalCDAmountForClone.add(cashDiscountForClone);
//
//						finalAmt = finalAmt.subtract(cashDiscountForClone);
//
//						if (finalAmt.compareTo(BigDecimal.ZERO) < 0)
//							finalAmt = BigDecimal.ZERO;
//
//						BigDecimal gstAmt = BigDecimal.ZERO;
//
//						BigDecimal hundred = BigDecimal.valueOf(100);
//
//						BigDecimal cgstPercent = gstPerc;
//						BigDecimal sgstPercent = gstPerc;
//
//						totalCgst = finalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//						totalSgst = finalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//						gstAmt = gstAmt.add(totalCgst).add(totalSgst);
//						det.setCgst(totalCgst.doubleValue());
//						det.setSgst(totalSgst.doubleValue());
//						det.setIgst(null);
//
//						det.setDealerDiscount(discount.doubleValue());
//						det.setTotalAmt(finalAmt.doubleValue());
//						det.setNetAmt(finalAmt.add(gstAmt).doubleValue());
//
//						invoiceDetailsRepo.save(det);
//					}
//
//					// ================== 6. UPDATE CLONE HEADER TOTALS ==================
//
//					BigDecimal totalCgstForClone = BigDecimal.ZERO;
//					BigDecimal totalSgstForClone = BigDecimal.ZERO;
//					BigDecimal totalAmtForClone = BigDecimal.ZERO;
//					BigDecimal netAmtForClone = BigDecimal.ZERO;
//
//					for (InvoiceDetail d : clonedDetails) {
//						totalAmtForClone = totalAmtForClone
//								.add(d.getTotalAmt() == null ? BigDecimal.ZERO : BigDecimal.valueOf(d.getTotalAmt()));
//					}
//
//					BigDecimal insuranceAmtForClone = existing.getInsuranceAmount() == null ? BigDecimal.ZERO
//							: existing.getInsuranceAmount().divide(new BigDecimal("100"));
//
//					cloneSaved.setInsuranceAmount(
//							existing.getInsuranceAmount() == null ? BigDecimal.ZERO : existing.getInsuranceAmount());
//
//					BigDecimal freightAmtForClone = existing.getFreightAmount() == null ? BigDecimal.ZERO
//							: existing.getFreightAmount();
//					cloneSaved.setFreightAmount(freightAmtForClone);
//
//					BigDecimal insuranceValueForClonet = totalAmtForClone.multiply(insuranceAmtForClone);
//
//					totalAmtForClone = totalAmtForClone.add(insuranceValueForClonet).add(freightAmtForClone);
//					cloneSaved.setTotalAmt(totalAmtForClone);
//
//					cloneSaved.setIgst(null);
//
//					BigDecimal cgst = gstPerc;
//					BigDecimal sgst = gstPerc;
//					BigDecimal hundred = BigDecimal.valueOf(100);
//
//					BigDecimal cgstPercent = cgst;
//					BigDecimal sgstPercent = sgst;
//
//					totalCgstForClone = totalAmtForClone.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					totalSgstForClone = totalAmtForClone.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					cloneSaved.setCgst(totalCgstForClone);
//					cloneSaved.setSgst(totalSgstForClone);
//
//					netAmtForClone = netAmtForClone.add(totalAmtForClone).add(totalCgstForClone).add(totalSgstForClone);
//
//					cloneSaved.setNetAmt(netAmtForClone);
//					cloneSaved.setCashDiscount(totalCDAmountForClone);
//					cloneSaved.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
//					cloneSaved.setStatusId(40L);
//
//					invoiceHdrRepo.save(cloneSaved);
//
//				} else if (oldCompanyId == 2 && newCompanyId == 1) {
//					// -- Company 2 ? 1 : CANCEL CLONE + REDUCE COUNTER -----
//
//					Long cloneId = existing.getInvoiceId();
//					if (cloneId != null) {
//
//						List<InvoiceHdr> cloneInvoices = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(cloneId, 40L);
//
//						if (cloneInvoices != null && cloneInvoices.size() > 0) {
//							InvoiceHdr cloneInvoice = cloneInvoices.get(0); // Cancel the clone
//							cloneInvoice.setStatusId(50L); // Cancelled  adjust to your status code
//							cloneInvoice.setCancelledDate(LocalDate.now());
//							cloneInvoice.setCancelledBy(SecurityUtils.getCurrentUser().getUsername());
//							cloneInvoice.setCancelRemarks("Company Changed");
//							invoiceHdrRepo.save(cloneInvoice);
//
//							// Reduce counter ONLY if this was the last invoice
//							// reduceSequenceIfLast(cloneInvoice, cloneInvoice.getProductCategoryId());
//						}
//					}
//				}
//			} else {
//				// ================== COMPANY NOT CHANGED  UPDATE CLONE IF EXISTS
//				// ==================
//
//				// Find active clone linked to this invoice
//				List<InvoiceHdr> cloneInvoices = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(existing.getInvoiceId(),
//						40L);
//
//				if (cloneInvoices != null && !cloneInvoices.isEmpty()) {
//
//					InvoiceHdr cloneSaved = cloneInvoices.get(0);
//
//					// -- 1. Update clone header fields (mirror the original) ------
//					cloneSaved.setInvoiceDate(existing.getInvoiceDate());
//					cloneSaved.setEffectiveInvoiceDate(existing.getEffectiveInvoiceDate());
//					cloneSaved.setFreightAmount(existing.getFreightAmount());
//					cloneSaved.setInsuranceAmount(existing.getInsuranceAmount());
//					cloneSaved.setInsurance(existing.getInsurance());
//					cloneSaved.setInsuranceNo(existing.getInsuranceNo());
//					cloneSaved.setVehicleNo(existing.getVehicleNo());
//					cloneSaved.setPaymentTerms(existing.getPaymentTerms());
//					cloneSaved.setFscCertificateNo(existing.getFscCertificateNo());
//					cloneSaved.setDeliveryAddress(existing.getDeliveryAddress());
//					cloneSaved.setDeliveryAddress1(existing.getDeliveryAddress1());
//					cloneSaved.setDispatchDeliveryAddress(existing.getDispatchDeliveryAddress());
//
//					cloneSaved.setReasonForApproval(existing.getReasonForApproval());
//					cloneSaved.setUnit(existing.getUnit());
//					cloneSaved.setApprovalRequired(false);
//
//					// Manually Setting Voucher Type & Sales Ledger
//					List<VoucherTypeMaster> voucherTypeMaster = voucherTypeMasterRepo.findByUnit(cloneSaved.getUnit());
//					Long VoucherId = "PM 4".equalsIgnoreCase(cloneSaved.getUnit()) ? 41L : 210L;
//					if (voucherTypeMaster.size() > 0) {
//						VoucherId = voucherTypeMaster.get(0).getId();
//					}
//					cloneSaved.setVoucherId(VoucherId);
//					Long VoucherTypeId = getVoucherTypeIdByUnit(cloneSaved.getUnit());
//					cloneSaved.setVoucherTypeId(VoucherTypeId);
//					Optional<ManageUnitLedger> manageUnitLedger = manageUnitLedgerRepo
//							.findById(cloneSaved.getVoucherTypeId());
//					cloneSaved.setStatusId(40L);
//
//					// ================== 2. FIND CUSTOMER & TAX MODE ==================
//
//					Optional<InvoiceCompanyMaster> companyOpt = invoiceCompanyRepo.findById(2);
//
//					CustomerMaster cloneCustomer = null;
//
//					if (companyOpt.isPresent()) {
//						String gstNo = companyOpt.get().getGst();
//						List<CustomerMaster> customers = customerRepository.findByCustomerGst(gstNo);
//
//						if (!customers.isEmpty()) {
//							cloneCustomer = customers.get(0);
//							cloneSaved.setDealerDirectCustomer(cloneCustomer.getId());
//							cloneSaved.setBillToAddr(cloneCustomer.getCustomerAddress());
//							cloneSaved.setCustomer(existing.getCustomer());
//						}
//					}
//
//					cloneSaved.setBillTo("Customer");
//
//					if (cloneSaved.getInvoiceNo() == null || cloneSaved.getInvoiceNo().isEmpty()) {
//						String invoiceNo = orderSequenceService.getNextInvoiceNo(LocalDate.now(),
//								cloneSaved.getCompanyId(), existing.getProductCategoryId(), existing.getUnit());
//						cloneSaved.setInvoiceNo(invoiceNo);
//					}
//					invoiceHdrRepo.save(cloneSaved);
//					ProductGroupMaster group = productGroupMasterRepo.findById(cloneSaved.getProductCategoryId())
//							.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));
//					Double cloneInvoiceDiscount = group.getCloneInvoiceDiscount() == null ? 0.0
//							: group.getCloneInvoiceDiscount();
//
////					// -- 2. Sync clone line items ----------------------------------
//					List<InvoiceDetail> oldDetails = invoiceDetailsRepo
//							.findByInvoiceHdr_InvoiceId(cloneSaved.getInvoiceId());
//
//					if (!oldDetails.isEmpty()) {
//
//						Set<Long> ids = oldDetails.stream().map(InvoiceDetail::getInvoiceItemId)
//								.filter(Objects::nonNull).collect(Collectors.toSet());
//
//						invoiceDiscountRepo.deleteByInvoiceItemIdIn(ids);
//
//						invoiceDetailsRepo.deleteAll(oldDetails); // ? safer
//
//						invoiceDetailsRepo.flush();
//					}
//
//					// clear persistence context references
//					cloneSaved.getInvoiceDetails().clear();
//
//					// Re-clone details from updated original (price - 500)
//					Map<Long, Long> itemMap = new HashMap<>();
//					Map<Long, InvoiceDetail> newDetailsById = new HashMap<>();
//					List<InvoiceDetail> clonedDetails = new ArrayList<>();
//					BigDecimal totalCDAmountForClone = BigDecimal.ZERO;
//
//					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {
//
//						InvoiceDetail newDet = new InvoiceDetail();
//						BeanUtils.copyProperties(oldDet, newDet, "invoiceItemId", "invoiceHdr");
//
//						newDet.setInvoiceItemId(null);
//						newDet.setInvoiceHdr(cloneSaved);
//
//						double originalPrice = oldDet.getStdPrice() != null ? oldDet.getStdPrice() : 0.0;
//						double clonePrice = Math.max(0, originalPrice - cloneInvoiceDiscount);
//						if (clonePrice <= 0)
//							throw new RuntimeException("Clone Price Cannot Be Less Than Or Equal To Zero");
//						newDet.setStdPrice(clonePrice);
//
//						InvoiceDetail savedDet = invoiceDetailsRepo.save(newDet);
//
//						itemMap.put(oldDet.getInvoiceItemId(), savedDet.getInvoiceItemId());
//						newDetailsById.put(savedDet.getInvoiceItemId(), savedDet);
//						clonedDetails.add(savedDet);
//					}
//
//					// -- 3. Re-clone discounts -------------------------------------
//
//					Map<Long, BigDecimal> totalDiscountPerItem = new HashMap<>();
//
//					for (InvoiceDetail oldDet : existing.getInvoiceDetails()) {
//
//						Long newItemId = itemMap.get(oldDet.getInvoiceItemId());
//						if (newItemId == null)
//							continue;
//
//						List<InvoiceDiscount> discounts = invoiceDiscountRepo
//								.findByInvoiceItemId(oldDet.getInvoiceItemId());
//
//						if (!discounts.isEmpty()) {
//
//							InvoiceDetail newDet = newDetailsById.get(newItemId);
//
//							BigDecimal qty = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
//									? newDet.getReelWeight() != null
//											? newDet.getReelWeight().divide(new BigDecimal("1000"))
//											: BigDecimal.ZERO
//									: newDet.getLoadedWeight() != null
//											? newDet.getLoadedWeight().divide(new BigDecimal("1000"))
//											: BigDecimal.ZERO;
//
//							BigDecimal qtyInKg = newDet.getModeOfPacking().equalsIgnoreCase("Reel")
//									? newDet.getReelWeight() != null ? newDet.getReelWeight() : BigDecimal.ZERO
//									: newDet.getLoadedWeight() != null ? newDet.getLoadedWeight() : BigDecimal.ZERO;
//
//							BigDecimal basic = BigDecimal.valueOf(newDet.getStdPrice()).divide(BigDecimal.valueOf(1000))
//									.multiply(qtyInKg);
//
//							for (InvoiceDiscount oldDisc : discounts) {
//
//								InvoiceDiscount newDisc = new InvoiceDiscount();
//								BeanUtils.copyProperties(oldDisc, newDisc, "id");
//								newDisc.setId(null);
//								newDisc.setInvoiceItemId(newItemId);
//
//								BigDecimal discountAmt = BigDecimal.ZERO;
//								if (oldDisc.getDiscountPercentage() != null && oldDisc.getDiscountPercentage() > 0) {
//									discountAmt = basic.multiply(BigDecimal.valueOf(oldDisc.getDiscountPercentage()))
//											.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
//								} else if (oldDisc.getDiscountPerMt() != null && oldDisc.getDiscountPerMt() > 0) {
//									discountAmt = BigDecimal.valueOf(oldDisc.getDiscountPerMt()).multiply(qty);
//								}
//
//								newDisc.setDiscountAmount(discountAmt.doubleValue());
//								invoiceDiscountRepo.save(newDisc);
//
//								totalDiscountPerItem.merge(newItemId, discountAmt, BigDecimal::add);
//							}
//						}
//					}
//
//					// -- 4. Recalculate GST & amounts for clone details ------------
//
//					BigDecimal totalCgstForClone = BigDecimal.ZERO;
//					BigDecimal totalSgstForClone = BigDecimal.ZERO;
//					BigDecimal totalAmtForClone = BigDecimal.ZERO;
//					BigDecimal netAmtForClone = BigDecimal.ZERO;
//
//					BigDecimal gstPerc = BigDecimal.ZERO;
//					if (manageUnitLedger.isPresent()) {
//						gstPerc = manageUnitLedger.get().getCgstPercentage();
//					} else {
//						gstPerc = BigDecimal.valueOf(9);
//					}
//
//					for (InvoiceDetail det : clonedDetails) {
//
//						BigDecimal qty = det.getModeOfPacking().equalsIgnoreCase("Reel")
//								? det.getReelWeight() != null ? det.getReelWeight() : BigDecimal.ZERO
//								: det.getLoadedWeight() != null ? det.getLoadedWeight() : BigDecimal.ZERO;
//
//						BigDecimal stdPrice = BigDecimal.valueOf(det.getStdPrice()).divide(BigDecimal.valueOf(1000));
//
//						BigDecimal basic = stdPrice.multiply(qty);
//						BigDecimal discount = totalDiscountPerItem.getOrDefault(det.getInvoiceItemId(),
//								BigDecimal.ZERO);
//						BigDecimal finalAmt = basic.subtract(discount);
//
//						BigDecimal cashDiscountForClone = finalAmt.multiply(cashDiscountPerc);
//						totalCDAmountForClone = totalCDAmountForClone.add(cashDiscountForClone);
//						finalAmt = finalAmt.subtract(cashDiscountForClone);
//
//						if (finalAmt.compareTo(BigDecimal.ZERO) < 0)
//							finalAmt = BigDecimal.ZERO;
//
//						BigDecimal hundred = BigDecimal.valueOf(100);
//						BigDecimal cgstPercent = gstPerc;
//						BigDecimal sgstPercent = gstPerc;
//
//						BigDecimal detCgst = finalAmt.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//						BigDecimal detSgst = finalAmt.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//						det.setCgst(detCgst.doubleValue());
//						det.setSgst(detSgst.doubleValue());
//						det.setIgst(null);
//						det.setDealerDiscount(discount.doubleValue());
//						det.setTotalAmt(finalAmt.doubleValue());
//						det.setNetAmt(finalAmt.add(detCgst).add(detSgst).doubleValue());
//
//						invoiceDetailsRepo.save(det);
//
//						totalAmtForClone = totalAmtForClone.add(finalAmt);
//					}
//
//					// -- 5. Update clone header totals -----------------------------
//
//					BigDecimal insuranceAmtForClone = existing.getInsuranceAmount() == null ? BigDecimal.ZERO
//							: existing.getInsuranceAmount().divide(new BigDecimal("100"));
//					BigDecimal freightAmtForClone = existing.getFreightAmount() == null ? BigDecimal.ZERO
//							: existing.getFreightAmount();
//
//					BigDecimal insuranceValueForClone = totalAmtForClone.multiply(insuranceAmtForClone);
//					totalAmtForClone = totalAmtForClone.add(insuranceValueForClone).add(freightAmtForClone);
//
//					BigDecimal hundred = BigDecimal.valueOf(100);
//					BigDecimal cgstPercent = gstPerc;
//					BigDecimal sgstPercent = gstPerc;
//
//					totalCgstForClone = totalAmtForClone.multiply(cgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//					totalSgstForClone = totalAmtForClone.multiply(sgstPercent).divide(hundred, 2, RoundingMode.HALF_UP);
//
//					netAmtForClone = totalAmtForClone.add(totalCgstForClone).add(totalSgstForClone);
//
//					cloneSaved.setTotalAmt(totalAmtForClone);
//					cloneSaved.setCgst(totalCgstForClone);
//					cloneSaved.setSgst(totalSgstForClone);
//					cloneSaved.setIgst(null);
//					cloneSaved.setNetAmt(netAmtForClone);
//					cloneSaved.setCashDiscount(totalCDAmountForClone);
//					cloneSaved.setCashDiscountPercentage(cashDiscountPerc.doubleValue());
//					cloneSaved.setFreightAmount(freightAmtForClone);
//					cloneSaved.setInsuranceAmount(existing.getInsuranceAmount());
//					cloneSaved.setStatusId(40L);
//
//					invoiceHdrRepo.save(cloneSaved);
//				}
//			}
//			// ========================================
//			// 6?? RETURN UPDATED INVOICE
//			// ========================================
//			return invoiceHdrRepo.findById(updatedHdr.getInvoiceId())
//					.orElseThrow(() -> new RuntimeException("Invoice not found"));
//		} catch (
//
//		Exception e) {
//			e.printStackTrace(); // ?? THIS WILL SHOW THE REAL LINE
//			System.out.println("Exception type = " + e.getClass().getName());
//			throw e;
//		}
//	}
//
//	private String getFy(LocalDate date) {
//		int year = date.getYear();
//		int month = date.getMonthValue();
//
//		int fyStart;
//		int fyEnd;
//
//		// Financial year starts in April (month 4)
//		if (month >= 4) {
//			fyStart = year;
//			fyEnd = year + 1;
//		} else {
//			fyStart = year - 1;
//			fyEnd = year;
//		}
//
//		// Format as "26-27" (last 2 digits only)
//		String start = String.valueOf(fyStart).substring(2);
//		String end = String.valueOf(fyEnd).substring(2);
//
//		return start + "-" + end;
//	}
//
//	// ----------------------------------------------------------------------------
//
//	public List<CoDetail> getCoHdrsByCustomer(Long dealerDirectCustomer, Long customer, Long productCategoryId) {
//		List<CoDetail> details = coDetailRepo.findOpenCoDetails(dealerDirectCustomer, customer, productCategoryId);
//		System.out.println("Detail size :" + details.size());
//		return details;
//	}
//
//	public List<InvoiceHdr> loadData() {
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
//		if (clientUserOpt.isPresent()) {
//			return invoiceHdrRepo.findByDealerDirectCustomerOrderByInvoiceDateDesc(clientUserOpt.get().getCustomerId());
//		} else {
//			return invoiceHdrRepo.findAllByOrderByInvoiceDateDesc();
//		}
//
//	}
//
////	public List<InvoiceDiscount> getInvoiceDiscountsByInvoiceItemIds(List<Long> invoiceIds) {
////
////		// 1. Find unique InvoiceDiscounts
////		Map<Long, InvoiceDiscount> uniqueDiscounts = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceIds).stream()
////				.collect(Collectors.toMap(d -> d.getRequestDiscountDetailId(), d -> d,
////						(existing, replacement) -> existing));
//////		for (String key : uniqueDiscounts.keySet())
//////			System.out.println("Unique Discount Key1 ===>" + key);
////
////		Optional<InvoiceDetail> invoiceDet = invoiceDetailsRepo.findById(invoiceIds.get(0));
////
////		RequestDiscountHeader hdr = new RequestDiscountHeader();
////		if (invoiceDet.isPresent()) {
////			InvoiceHdr invHdr = invoiceDet.get().getInvoiceHdr();
////			hdr.setDealerDirectCustomer(invHdr.getDealerDirectCustomer());
////			hdr.setCustomer(invHdr.getCustomer());
////			hdr.setProductCategoryId(invHdr.getProductCategoryId());
////			hdr.setRequestDiscountApprovalStatusId(60l);
////			hdr.setRequestDiscountStatusId(10l);
////			hdr.setApplicableToDate(LocalDate.now());
////		}
////
////		List<RequestDiscountDetail> allDiscounts = requestDiscountHdrService.getDiscountByCustomers(hdr);
////
////		List<InvoiceDiscount> finalList = new ArrayList<InvoiceDiscount>();
////		// 2. For each discount, load its own quality + gsm and set inside
////		// requestDiscountDetail
////		for (RequestDiscountDetail discount : allDiscounts) {
////
////			Long requestDetailId = discount.getRequestDiscountDetailId(); // <-- Get from InvoiceDiscount table
////
////			InvoiceDiscount invDisc;
////
////			// If applied ? use existing
////			String disName = discount.getRequestDiscountHeader().getDiscountName().equalsIgnoreCase("Others")
////					? discount.getRequestDiscountHeader().getDiscountName1()
////					: discount.getRequestDiscountHeader().getDiscountName();
//////			String contains = discount.getDiscountPerMt() + "_" + discount.getDiscountPercentage() + "_" + disName + "_"
//////					+ discount.getRequestDiscountDetailId();
////			Long key = discount.getRequestDiscountDetailId();
////			System.out.println("Unique Discount Key2 ===>" + key);
////			if (uniqueDiscounts.containsKey(key)) {
////				invDisc = uniqueDiscounts.get(key);
////				invDisc.setIsApplicable("Yes");
////			}
////			// If not applied ? create new DTO
////			else {
////				invDisc = new InvoiceDiscount();
////				invDisc.setRequestDiscountDetailId(discount.getRequestDiscountDetailId());
////				invDisc.setDiscountName(disName);
////				invDisc.setDiscountPercentage(discount.getDiscountPercentage());
////				invDisc.setDiscountPerMt(discount.getDiscountPerMt());
////				invDisc.setIsApplicable("No");
////			}
////			invDisc.setIncludesAllGsm(discount.getIncludesAllGsm());
////			invDisc.setIncludesAllProducts(discount.getIncludesAllProducts());
////
////			invDisc.setRequestDiscountDetail(discount);
////			// Load product quality list
////			List<LoadOptionsDto> qualityOptions = requestDiscountProductRepo
////					.findByRequestDiscountDetailId(requestDetailId).stream().map(p -> {
////						LoadOptionsDto dto = new LoadOptionsDto();
////						dto.setValue(p.getProductId());
////						dto.setLabel(p.getProductMaster().getQuality());
////						return dto;
////					}).collect(Collectors.toList());
////
////			// Load GSM ranges
////			List<String> gsmRanges = requestDiscountGsmRepo.findByRequestDiscountDetailId(requestDetailId).stream()
////					.map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct().collect(Collectors.toList());
////
////			invDisc.setQuality(qualityOptions);
////			invDisc.setGsmRanges(gsmRanges);
////
////			finalList.add(invDisc);
////		}
////
////		List<InvoiceDiscount> unMatched = uniqueDiscounts.values().stream()
////				.filter(item -> item.getRequestDiscountDetailId() == null).collect(Collectors.toList());
////
////		finalList.addAll(unMatched);
////
////		return finalList;
////	}
//
//	public List<InvoiceDiscount> getInvoiceDiscountsByInvoiceItemIds(List<Long> invoiceIds) {
//
//		// 1?? Load all invoice discounts once
//		List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceIds);
//
//		Set<LocalDate> orderDates = invoiceDetailsRepo.findAllById(invoiceIds).stream().map(InvoiceDetail::getOrderDate)
//				.collect(Collectors.toSet());
//
//		// 2?? Separate request-based and manual discounts
//		Map<Long, InvoiceDiscount> requestBasedMap = invoiceDiscounts.stream()
//				.filter(d -> d.getRequestDiscountDetailId() != null).collect(Collectors.toMap(
//						InvoiceDiscount::getRequestDiscountDetailId, d -> d, (existing, replacement) -> existing));
//
//		List<InvoiceDiscount> manualDiscounts = invoiceDiscounts.stream()
//				.filter(d -> d.getRequestDiscountDetailId() == null).collect(Collectors.toList());
//
//		// 3?? Load invoice header info
//		Optional<InvoiceDetail> invoiceDet = invoiceDetailsRepo.findById(invoiceIds.get(0));
//
//		RequestDiscountHeader hdr = new RequestDiscountHeader();
//		if (invoiceDet.isPresent()) {
//			InvoiceHdr invHdr = invoiceDet.get().getInvoiceHdr();
//			hdr.setDealerDirectCustomer(invHdr.getDealerDirectCustomer());
//			hdr.setCustomer(invHdr.getCustomer());
//			hdr.setProductCategoryId(invHdr.getProductCategoryId());
//			hdr.setRequestDiscountApprovalStatusId(60L);
////			hdr.setRequestDiscountStatusId(10L);
////			hdr.setApplicableToDate(LocalDate.now());
//			hdr.setOrderDates(new ArrayList<LocalDate>(orderDates));
//		}
//
//		// 4?? Get all applicable request discounts
//		List<RequestDiscountDetail> allDiscounts = requestDiscountHdrService.getDiscountByCustomers(hdr);
//
//		List<InvoiceDiscount> finalList = new ArrayList<>();
//
//		// 5?? Match RequestDiscountDetail with InvoiceDiscount
//		for (RequestDiscountDetail discount : allDiscounts) {
//
//			Long requestDetailId = discount.getRequestDiscountDetailId();
//			InvoiceDiscount invDisc;
//
//			String disName = discount.getRequestDiscountHeader().getDiscountName().equalsIgnoreCase("Others")
//					? discount.getRequestDiscountHeader().getDiscountName1()
//					: discount.getRequestDiscountHeader().getDiscountName();
//
//			if (requestBasedMap.containsKey(requestDetailId)) {
//
//				// ? Already applied in invoice
//				invDisc = requestBasedMap.get(requestDetailId);
//				invDisc.setIsApplicable("Yes");
//
//			} else {
//
//				// ? Not applied yet
//				invDisc = new InvoiceDiscount();
//				invDisc.setRequestDiscountDetailId(requestDetailId);
//				invDisc.setDiscountName(disName);
//				invDisc.setDiscountPercentage(discount.getDiscountPercentage());
//				invDisc.setDiscountPerMt(discount.getDiscountPerMt());
//				invDisc.setIsApplicable("No");
//			}
//
//			invDisc.setIncludesAllGsm(discount.getIncludesAllGsm());
//			invDisc.setIncludesAllProducts(discount.getIncludesAllProducts());
//			invDisc.setRequestDiscountDetail(discount);
//
//			// Load quality
//			List<LoadOptionsDto> qualityOptions = requestDiscountProductRepo
//					.findByRequestDiscountDetailId(requestDetailId).stream().map(p -> {
//						LoadOptionsDto dto = new LoadOptionsDto();
//						dto.setValue(p.getProductId());
//						dto.setLabel(p.getProductMaster().getQuality());
//						return dto;
//					}).collect(Collectors.toList());
//
//			// Load GSM ranges
//			List<String> gsmRanges = requestDiscountGsmRepo.findByRequestDiscountDetailId(requestDetailId).stream()
//					.map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct().collect(Collectors.toList());
//
//			invDisc.setQuality(qualityOptions);
//			invDisc.setGsmRanges(gsmRanges);
//
//			finalList.add(invDisc);
//		}
//
//		// 6?? Add manual invoice discounts (no requestDiscountDetailId)
//		for (InvoiceDiscount manual : manualDiscounts) {
//
//			String disName = manual.getDiscountName();
//
//			boolean alreadyExists = finalList.stream().anyMatch(
//					d -> d.getRequestDiscountDetailId() == null && Objects.equals(d.getDiscountName(), disName)
//							&& Objects.equals(d.getDiscountPercentage(), manual.getDiscountPercentage())
//							&& Objects.equals(d.getDiscountPerMt(), manual.getDiscountPerMt()));
//
//			if (!alreadyExists) {
//				manual.setIsApplicable("Yes");
//				finalList.add(manual);
//			}
//		}
//
//		return finalList;
//	}
//
//	@Transactional
//	public InvoiceHdr cancelInvoice(InvoiceHdr hdr) {
//
//		InvoiceHdr invoiceHdr = invoiceHdrRepo.findById(hdr.getInvoiceId())
//				.orElseThrow(() -> new IllegalArgumentException("Invoice Id Not Found"));
//
//		invoiceHdr.setCancelledBy(SecurityUtils.getCurrentUser().getUsername());
//		invoiceHdr.setCancelledDate(LocalDate.now());
//		invoiceHdr.setCancelRemarks(hdr.getCancelRemarks());
//		invoiceHdr.setStatusId(50L); // Cancelled
//
//		for (InvoiceDetail detail : invoiceHdr.getInvoiceDetails()) {
//
//			if (detail.getRowId() == null)
//				continue;
//
//			CoDetail coDetail = coDetailRepo.findById(detail.getRowId())
//					.orElseThrow(() -> new RuntimeException("CO Detail not found"));
//
//			BigDecimal cancelledQty = detail.getInvoicedQty() == null ? BigDecimal.ZERO : detail.getInvoicedQty();
//
//			BigDecimal currentInvoiced = coDetail.getInvoicedQty() == null ? BigDecimal.ZERO
//					: coDetail.getInvoicedQty();
//
//			BigDecimal newInvoiced = currentInvoiced.subtract(cancelledQty);
//
//			if (newInvoiced.compareTo(BigDecimal.ZERO) < 0)
//				newInvoiced = BigDecimal.ZERO;
//
//			coDetail.setInvoicedQty(newInvoiced);
//			coDetail.setBalanceQty(coDetail.getQuantity().subtract(newInvoiced));
//
//			coDetail.setStatus(newInvoiced.compareTo(coDetail.getQuantity()) >= 0 ? "Closed" : "Open");
//
//			coDetailRepo.save(coDetail);
//		}
//
//		invoiceHdrRepo.save(invoiceHdr);
//		// reduceSequenceIfLast(invoiceHdr, hdr.getProductCategoryId());
//
//		List<InvoiceHdr> invoiceHdrCloneList = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(hdr.getInvoiceId(), 40L);
//		if (invoiceHdrCloneList != null && invoiceHdrCloneList.size() > 0) {
//			InvoiceHdr invoiceHdrClone = invoiceHdrCloneList.get(0);
//			invoiceHdrClone.setCancelledBy(SecurityUtils.getCurrentUser().getUsername());
//			invoiceHdrClone.setCancelledDate(LocalDate.now());
//			invoiceHdrClone.setCancelRemarks(hdr.getCancelRemarks());
//			invoiceHdrClone.setStatusId(50L);
//			invoiceHdrRepo.save(invoiceHdrClone);
//
//			// Reduce counter ONLY if this was the last invoice
//			// reduceSequenceIfLast(invoiceHdrClone, hdr.getProductCategoryId());
//		}
//
//		return invoiceHdrRepo.findById(invoiceHdr.getInvoiceId()).get();
//	}
//
//	// ? Extracted helper method  reusable for both normal and clone invoices
//	private void reduceSequenceIfLast(InvoiceHdr invoice, Long productCategoryId) {
//		try {
//			String fy = getFy(invoice.getCreatedOn().toLocalDate());
//			ProductUnitGroupMaster groupMas = productUnitGroupMasterRepo
//					.findByProductCategoryIdAndUnit(productCategoryId, invoice.getUnit())
//					.orElseThrow(() -> new RuntimeException("Group not found"));
//			SequenceNoForInvoice counter = sequenceNoForInvoiceRepo
//					.findByFinancialYearAndCompanyIdAndUnitGroup(fy, invoice.getCompanyId(), groupMas.getUnitGroup())
//					.orElseThrow(() -> new RuntimeException(
//							"Invoice counter not found for companyId: " + invoice.getCompanyId()));
//			Long lastSequenceNo = counter.getSequenceNo();
//			Long extractInvoiceNo = (invoice.getInvoiceNo() != null && !invoice.getInvoiceNo().isEmpty())
//					? Long.valueOf(invoice.getInvoiceNo().split("/")[1])
//					: 0L;
//			if (lastSequenceNo.equals(extractInvoiceNo)) {
//				counter.setSequenceNo(counter.getSequenceNo() - 1);
//				sequenceNoForInvoiceRepo.save(counter);
//			}
//		} catch (Exception e) {
//			// Log but don't fail the cancellation if sequence adjustment fails
////			log.warn("Could not reduce sequence for invoice {}: {}", invoice.getInvoiceNo(), e.getMessage());
//			e.printStackTrace();
//		}
//	}
//
//	public List<LoadOptionsDto> loadStatus() {
//		return invoiceStatusRepo.findAll().stream()
//				.map(item -> new LoadOptionsDto(item.getStatusId(), item.getStatusName())).collect(Collectors.toList());
//	}
//
//	public List<InvoiceHdr> searchInvoice(InvoiceHdr ord) {
//
//		boolean flag = false;
//
//		if (ord == null)
//			return Collections.emptyList();
//
//		List<Specification<InvoiceHdr>> specs = new ArrayList<>();
//
//		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
//			specs.add(InvoiceHdrSpecification.customer(ord.getCustomer()));
//		}
//		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
//			Long dealerId = ord.getDealerDirectCustomer();
//			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
//			List<Long> dealerAndSubIds = new ArrayList<>();
//			dealerAndSubIds.add(dealerId);
//			for (CustomerMaster sub : subEntities) {
//				dealerAndSubIds.add(sub.getId());
//			}
//			specs.add(InvoiceHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
//		}
//		if (ord.getStatusId() != null && ord.getStatusId() >= 0) {
//			flag = ord.getStatusId() == 50;
//			specs.add(InvoiceHdrSpecification.orderStatusId(ord.getStatusId()));
//		}
//		if (ord.getFromDate() != null) {
//			specs.add(InvoiceHdrSpecification.ordFromDate(ord.getFromDate()));
//		}
//		if (ord.getToDate() != null) {
//			specs.add(InvoiceHdrSpecification.ordTillDate(ord.getToDate()));
//		}
//		if (!flag) {
//			specs.add(InvoiceHdrSpecification.orderStatusNotEqual(50l));
//		}
//
//		Specification<InvoiceHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
//
////		return invoiceHdrRepo.findAll(combinedSpec);
//		// -- descending order by invoiceDate -----------------------
//		return invoiceHdrRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "invoiceDate"));
//	}
//
//	public static BigDecimal getDisplaySize(BigDecimal size1, BigDecimal size, String uom, Long productCategoryId) {
//		int scale = productCategoryId == 2 ? 2 : 1;
//		if (uom != null && !uom.trim().isEmpty() && "INCHES".equalsIgnoreCase(uom)) {
//			return size1.divide(BigDecimal.valueOf(2.54), scale, RoundingMode.HALF_UP);
//		}
//
//		return size.setScale(scale);
//	}
//
//	public StreamingResponseBody reportForInvoice(InvoiceHdr invoice) throws JRException {
//
//		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails().replace(", ", "\n");
//
//		List<InvoiceDetail> entries = invoice.getInvoiceDetails();
//
//		List<Long> invoiceDetailId = entries.stream().map(InvoiceDetail::getInvoiceItemId).collect(Collectors.toList());
//
//		List<InvoiceDiscount> invoiceDiscount = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceDetailId);
//
//		String hsc = productRepository.findById(entries.get(0).getProductId()).get().getHsnCode();
//
//		for (InvoiceDetail det : entries) {
//
//			StringBuilder desc = new StringBuilder();
//			if (invoice.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//				desc.append(det.getProductQuality());
//				det.setTotalAmt1(det.getQuantity().multiply(new BigDecimal(det.getStdPrice())).doubleValue());
//			} else {
//				String uom = (det.getUom() != null && !det.getUom().trim().isEmpty()) ? det.getUom().toUpperCase()
//						: "CM";
//				BigDecimal sizeA = getDisplaySize(det.getSizeA1(), det.getSizeA(), uom,
//						det.getInvoiceHdr().getProductCategoryId());
//				BigDecimal sizeB = getDisplaySize(det.getSizeB1(), det.getSizeB(), uom,
//						det.getInvoiceHdr().getProductCategoryId());
//				desc.append(det.getProductQuality()).append(" (").append(det.getProduct().getProductCode()).append(") ")
//						.append(det.getGsm()).append(" GSM ");
//				if (det.getSizeB() != null && det.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
//					desc.append(sizeA).append("X").append(sizeB).append(" ").append(det.getReamWeight()).append("X")
//							.append(det.getNoOfReams()).append("\n")
//							.append(det.getLotNo() != null ? det.getLotNo() : "").append(" ").append("NO OF BNDL-")
//							.append(det.getNoOfBundles());
//					if (det.getAdditionalNoOfReams() != null
//							&& (det.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
//						desc.append("+1X").append(det.getAdditionalNoOfReams());
//					}
//					desc.append("\n").append("PO No. ").append(det.getPoNumber()).append("PO Date : ")
//							.append(det.getOrderDate());
//				} else {
//					desc.append("\n").append("SIZE ").append(sizeA).append(uom).append(", ").append("TOTAL REELs: ")
//							.append(det.getNoOfreels()).append(" NOS").append("\n").append("PO No. ")
//							.append(det.getPoNumber()).append(" / PO Date : ").append(det.getOrderDate());
//				}
//				BigDecimal Qty = (det.getModeOfPacking() == null || det.getModeOfPacking().equalsIgnoreCase("Reel")
//						|| det.getModeOfPacking().isEmpty()) ? det.getReelWeight().divide(new BigDecimal("1000"))
//								: det.getLoadedWeight().divide(new BigDecimal("1000"));
//
//				det.setQuantity(Qty);
//				BigDecimal stdPrice = new BigDecimal(det.getStdPrice());
//				BigDecimal totalAmt = Qty.multiply(stdPrice);
//
//				det.setTotalAmt1(totalAmt.setScale(3, RoundingMode.DOWN).doubleValue());
//			}
//
//			det.setDescription(desc.toString());
//			det.setUom((det.getUom() == null || det.getUom().isEmpty() || det.getUom().equalsIgnoreCase("CM")
//					|| det.getUom().equalsIgnoreCase("Inches")) ? "MT" : det.getUom());
//			det.setRatePerUom(
//					(det.getStdPrice() != null && det.getStdPrice() > 0) ? det.getStdPrice().toString() : "0");
//		}
//
//		Map<String, Object> parameters = new HashMap<String, Object>();
//
//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//
//		if (invoice.getCompanyId() == 1) {
//			String path = (invoice.getCompany().getImgPath() != null && !invoice.getCompany().getImgPath().isEmpty())
//					? invoice.getCompany().getImgPath()
//					: getClass().getResource("/images/sripathiblacklogo.png").getPath();
//
//			parameters.put("logo", path);
//		}
//		parameters.put("companyLocation", invoice.getCompanyLocation());
//		parameters.put("companyName", invoice.getCompany().getCompanyName().toUpperCase());
//
//		parameters.put("gstNo", invoice.getCompany().getGst() != null ? invoice.getCompany().getGst() : "");
//		parameters.put("panNo", invoice.getCompany().getPan() != null ? invoice.getCompany().getPan() : "");
//		parameters.put("cinNo", invoice.getCompany().getCinNo() != null ? invoice.getCompany().getCinNo() : "");
//
//		if (invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) {
//			parameters.put("customerName", invoice.getDealers().getCustomerName());
//			parameters.put("customerState", invoice.getDealers().getCustState());
//			parameters.put("customerAddress", invoice.getBillToAddr());
//			parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());
//
//			parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
//			parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
//			parameters.put("consigneeState", invoice.getCustomers().getCustState());
//			parameters.put("consigneeAddress", invoice.getDeliveryAddress());
//
//		} else {
//			if ("Self".equalsIgnoreCase(invoice.getBillTo())) {
//				parameters.put("customerName", invoice.getDealers().getCustomerName());
//				parameters.put("customerState", invoice.getDealers().getCustState());
//				parameters.put("customerAddress", invoice.getBillToAddr());
//				parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());
//
//				if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
//					parameters.put("consigneeName", invoice.getConsigneeName());
//				} else {
//					if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
//						parameters.put("consigneeName", invoice.getDealers().getCustomerName());
//					} else {
//						parameters.put("consigneeName", "");
//					}
//				}
//
//				if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
//					parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
//				} else
//					parameters.put("consigneeGstNo", invoice.getDealers().getCustomerGst());
//
////				parameters.put("consigneeName", invoice.getDealers().getCustomerName());
//				parameters.put("consigneeState", invoice.getDealers().getCustState());
//				parameters.put("consigneeAddress", invoice.getDeliveryAddress());
//
//			} else {
//				parameters.put("customerName", invoice.getCustomers().getCustomerName());
//				parameters.put("customerState", invoice.getCustomers().getCustState());
//				parameters.put("customerAddress", invoice.getBillToAddr());
//				parameters.put("customerGstNo", invoice.getCustomers().getCustomerGst());
//
//				if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
//					parameters.put("consigneeName", invoice.getConsigneeName());
//				} else {
//					if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
//						parameters.put("consigneeName", invoice.getDealers().getCustomerName());
//					} else {
//						parameters.put("consigneeName", "");
//					}
//				}
//
////				parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
//				parameters.put("consigneeState", invoice.getCustomers().getCustState());
//				parameters.put("consigneeAddress", invoice.getDeliveryAddress());
//				if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
//					parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
//				} else
//					parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
//			}
//		}
//
//		parameters.put("invoiceNo", invoice.getInvoiceNo() != null ? invoice.getInvoiceNo() : "");
//		String formattedInvoiceDate = invoice.getInvoiceDate().format(formatter);
//		parameters.put("invoiceDate", formattedInvoiceDate);
//
//		parameters.put("deliveryNoteNo", "");
//		parameters.put("deliveryNoteDate", "");
//		parameters.put("buyersOrderNo", "");
//		parameters.put("buyersOrderDate", "");
//		parameters.put("dispatchedThrough", invoice.getVehicleNo());
//		parameters.put("otherReference", invoice.getFscCertificateNo().equalsIgnoreCase("Yes") ? fscDetails : "");
//		parameters.put("tcs", invoice.getTcs());
//		parameters.put("tcsPercentage", invoice.getTcsPercentage());
//		parameters.put("productType", invoice.getProductType() != null ? invoice.getProductType() : "");
//		parameters.put("termsOfPayment", invoice.getPaymentTerms() != null ? invoice.getPaymentTerms() : "");
//		if (invoice.getCompanyId() == 2) {
//			List<InvoiceHdr> invoiceHdr = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(invoice.getInvoiceId(), 40L);
//			StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
//			if (!invoiceHdr.isEmpty()) {
//				dispatchFrom.append("GSTIN : ")
//						.append(invoiceHdr.get(0).getCompany().getGst() == null ? ""
//								: invoiceHdr.get(0).getCompany().getGst())
//						.append("\n").append(invoiceHdr.get(0).getCompany().getCompanyName()).append("\n")
//						.append(invoiceHdr.get(0).getDispatchDeliveryAddress() != null
//								? invoiceHdr.get(0).getDispatchDeliveryAddress()
//								: "");
//			}
//			parameters.put("termsOfDelivery", dispatchFrom.toString());
//		} else if (invoice.getCompanyId() == 1)
//			parameters.put("termsOfDelivery", "");
//
//		BigDecimal totalAmt2 = BigDecimal.valueOf(invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
//																														// quantity
//				.reduce(0.0, Double::sum));
//
//		BigDecimal insuranceAmt = invoice.getInsuranceAmount() != null ? invoice.getInsuranceAmount() : BigDecimal.ZERO;
//
//		BigDecimal insuranceValue = totalAmt2.multiply(insuranceAmt.divide(new BigDecimal("100")));
//
//		parameters.put("insurance", insuranceValue.setScale(2, RoundingMode.DOWN).doubleValue());
//		parameters.put("freight", invoice.getFreightAmount() == null ? 0.0 : invoice.getFreightAmount().doubleValue());
//		BigDecimal cgst = invoice.getCgst() != null ? invoice.getCgst() : BigDecimal.ZERO;
//		BigDecimal sgst = invoice.getSgst() != null ? invoice.getSgst() : BigDecimal.ZERO;
//		BigDecimal igst = invoice.getIgst() != null ? invoice.getIgst() : BigDecimal.ZERO;
//		parameters.put("cgst", cgst);
//		parameters.put("sgst", sgst);
//		parameters.put("igst", igst);
//		Double totalAmt = invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
//				// quantity
//				.reduce(0.0, Double::sum);
//		totalAmt = Math.floor(totalAmt * 100) / 100.0;
//		parameters.put("totalAmt", totalAmt);
//		parameters.put("totalAmt1", invoice.getTotalAmt().doubleValue());
//
//		BigDecimal totalGstAmt = cgst.add(sgst).add(igst);
//		parameters.put("totalGstAmt", totalGstAmt);
//
//		parameters.put("hsn",
//				invoice.getVoucherTypeMaster().getHsnCode() != null ? invoice.getVoucherTypeMaster().getHsnCode()
//						: hsc);
//
//		parameters.put("cgstPercentage",
//				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
//						: invoice.getVoucherTypeMaster().getCgstPercentage() != null
//								? invoice.getVoucherTypeMaster().getCgstPercentage().toPlainString()
//								: "0.0");
//		parameters.put("sgstPercentage",
//				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
//						: invoice.getVoucherTypeMaster().getSgstPercentage() != null
//								? invoice.getVoucherTypeMaster().getSgstPercentage().toPlainString()
//								: "0.0");
//		parameters.put("igstPercentage",
//				(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "0"
//						: invoice.getVoucherTypeMaster().getIgstPercentage() != null
//								? invoice.getVoucherTypeMaster().getIgstPercentage().toPlainString()
//								: "0.0");
//
//		parameters.put("uom", "MT");
//		BigDecimal qty = entries.stream().map(InvoiceDetail::getQuantity) // extract quantity
//				.reduce(BigDecimal.ZERO, BigDecimal::add); // sum
//		parameters.put("quantity", qty);
//
////		Double netAmount = invoice.getNetAmt().doubleValue(); // sum
////		double decimalPart = netAmount - Math.floor(netAmount);
////		netAmount -= decimalPart;
////		decimalPart = Math.round(decimalPart * 100.0) / 100.0;
////		parameters.put("netAmount", netAmount);
////		parameters.put("roundedoff", decimalPart);
//		Double netAmount = invoice.getNetAmt().doubleValue();
//		double decimalPart = netAmount - Math.floor(netAmount);
//		double finalAmount;
//		// Apply rounding rule
//		if (decimalPart >= 0.5) {
//			finalAmount = Math.ceil(netAmount); // add 1
//		} else {
//			finalAmount = Math.floor(netAmount); // keep lower
//		}
//		// Rounded off difference
//		double roundedOff = finalAmount - netAmount;
//		// Limit to 2 decimal places
//		roundedOff = Math.round(roundedOff * 100.0) / 100.0;
//
//		parameters.put("netAmount", finalAmount);
//		parameters.put("roundedoff", roundedOff);
//
//		parameters.put("ratePerUom", ""); // Doubt
//		parameters.put("invoiceType", invoice.getInvoiceType());
//
//		String amountInWords = NumberToWords.convertAmount(netAmount);
//		parameters.put("amountInWords", amountInWords);
//
//		String amountInWordsForGst = NumberToWords.convertAmount(totalGstAmt.doubleValue());
//		parameters.put("amountInWordsForGst", amountInWordsForGst);
//
//		Map<String, BigDecimal> discountGrouped = invoiceDiscount.stream().filter(d -> d.getDiscountName() != null)
//				.collect(Collectors.groupingBy(InvoiceDiscount::getDiscountName, Collectors.reducing(BigDecimal.ZERO,
//						d -> d.getDiscountAmount() != null ? new BigDecimal(d.getDiscountAmount()) : BigDecimal.ZERO,
//						BigDecimal::add)));
//
//		for (Map.Entry<String, BigDecimal> discount : discountGrouped.entrySet()) {
//			InvoiceDetail det = new InvoiceDetail();
//			det.setDescription(discount.getKey().concat(" (-)"));
//			det.setQuantity(BigDecimal.ZERO);
//			det.setHsncode("");
//			det.setUom("");
//			det.setRatePerUom("");
//			Double totalAmt1 = (discount.getValue() != null
//					? Math.floor(discount.getValue().doubleValue() * 100) / 100.0
//					: 0.0);
//			det.setTotalAmt1(totalAmt1);
//			entries.add(det);
//		}
//
//		if (invoice.getCashDiscount() != null && invoice.getCashDiscount().compareTo(BigDecimal.ZERO) > 0
//				&& invoice.getCashDiscountPercentage() != null && invoice.getCashDiscountPercentage() > 0) {
//			InvoiceDetail det = new InvoiceDetail();
//			det.setDescription("Cash Discount - " + invoice.getCashDiscountPercentage() + " % (-)");
//			det.setQuantity(BigDecimal.ZERO);
//			det.setHsncode("");
//			det.setUom("");
//			det.setRatePerUom("");
//			Double totalAmt1 = Math.floor(invoice.getCashDiscount().doubleValue() * 100) / 100.0;
//			det.setTotalAmt1(totalAmt1);
//			entries.add(det);
//		}
//
//		JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(entries);
//
//		parameters.put("dataset", datasource);
//
//		JasperReport report = null;
//		if (invoice.getCompanyId() == 1) {
//			report = JasperCompileManager.compileReport(getClass().getResourceAsStream("/reports/OrderInvoice.jrxml"));
//		} else if (invoice.getCompanyId() == 2) {
//			report = JasperCompileManager
//					.compileReport(getClass().getResourceAsStream("/reports/PertanianOrderInvoice.jrxml"));
//		}
//		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
//		byte[] pdfData = byteArrayOutputStream.toByteArray();
//		return outputStream -> outputStream.write(pdfData);
//	}
//
//	public InvoiceHdr updateStatus(Long invoiceId) {
//		Optional<ClientUsers> clientUser = clientUserRepository
//				.findByUserName(SecurityUtils.getCurrentUser().getUsername());
//		InvoiceHdr hdr = invoiceHdrRepo.findById(invoiceId)
//				.orElseThrow(() -> new IllegalArgumentException("Invoice Id Not Found"));
//		hdr.setAcknowledgedBy(clientUser.get().getPersonName());
//		hdr.setAcknowledgedDate(LocalDateTime.now());
//		hdr.setStatusId(60l);
//		invoiceHdrRepo.save(hdr);
//		return hdr;
//	}
//
//	public StreamingResponseBody reportForRfq(RfqHdr rfqHdr) throws JRException {
//
//		Map<String, Object> parameters = new HashMap<String, Object>();
//
//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//
//		String qualities = rfqHdr.getRfqDetails().stream().map(RfqDetail::getProductQuality).filter(Objects::nonNull)
//				.distinct() // ensures uniqueness
//				.collect(Collectors.joining(", "));
//
//		List<BigDecimal> gsms = rfqHdr.getRfqDetails().stream().map(RfqDetail::getGsm).filter(Objects::nonNull)
//				.distinct().sorted().collect(Collectors.toList());
//
//		String resultGsm;
//		if (gsms.size() == 1) {
//			resultGsm = gsms.get(0) + " GSM";
//		} else if (gsms.size() == 2) {
//			resultGsm = gsms.get(0) + " AND " + gsms.get(1) + " GSM";
//		} else {
//			resultGsm = gsms.subList(0, gsms.size() - 1).stream().map(BigDecimal::toString)
//					.collect(Collectors.joining(", ")) + " AND " + gsms.get(gsms.size() - 1) + " GSM";
//		}
//
//		String sizes = rfqHdr.getRfqDetails().stream().map(item -> {
//			BigDecimal a = item.getSizeA();
//			BigDecimal b = item.getSizeB();
//
//			boolean hasA = a != null && a.compareTo(BigDecimal.ZERO) != 0;
//			boolean hasB = b != null && b.compareTo(BigDecimal.ZERO) != 0;
//
//			if (hasA && hasB) {
//				return a + " X " + b + " CM";
//			} else if (hasA) {
//				return a + " CM";
//			}
//			return null; // skip if both missing
//		}).filter(Objects::nonNull).distinct().collect(Collectors.joining(", "));
//
//		BigDecimal overallQty = rfqHdr.getRfqDetails().stream()
//				.map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
//				.reduce(BigDecimal.ZERO, BigDecimal::add);
//
////		String formattedPODate = rfqHdr.getPurchaseDate().format(formatter);
//		StringBuilder reference = new StringBuilder();
////		reference.append("(PO NO.").append(rfqHdr.getPoNumber()).append(" DT.").append(formattedPODate).append(")");
//		parameters.put("reference", reference.toString());
//		parameters.put("unit", rfqHdr.getRfqDetails().get(0).getUnit() + "-"
//				+ rfqHdr.getProductGroupMaster().getGroupName().toUpperCase());
//		parameters.put("buyerName", rfqHdr.getCustomers().getCustomerName());
//		parameters.put("dealerName", rfqHdr.getDealers().getCustomerName());
//		parameters.put("quality", qualities);
//		parameters.put("gsm", resultGsm);
//		parameters.put("size", sizes);
//		parameters.put("quantity", overallQty.toString() + " MT");
//		parameters.put("payment", rfqHdr.getPaymentTerms() != null ? rfqHdr.getPaymentTerms() : "");
////		parameters.put("price", rfqHdr.getPriceTerms() != null ? rfqHdr.getPriceTerms() : "");
////		parameters.put("port", rfqHdr.getPortOfDespatch() != null ? rfqHdr.getPortOfDespatch() : "");
//		String formattedRfqDate = rfqHdr.getRfqDate().format(formatter);
//		parameters.put("rfqNoAndDate", "NO. " + rfqHdr.getRfqNo() + " DT. " + formattedRfqDate);
//
//		JasperReport report = JasperCompileManager.compileReport(getClass().getResourceAsStream("/reports/RFQ.jrxml"));
//		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
//		byte[] pdfData = byteArrayOutputStream.toByteArray();
//		return outputStream -> outputStream.write(pdfData);
//	}
//
//	public StreamingResponseBody reportForProfoma(ProformaInvoiceHdr proformaInvoiceHdr) throws JRException {
//
//		try {
//			Map<String, Object> parameters = new HashMap<String, Object>();
//
//			List<ProformaInvoiceDetail> profromaInvoiceDetails = proformaInvoiceDetailRepo
//					.findByProformaInvoiceHdrId(proformaInvoiceHdr.getProformaInvoiceHdrId());
//
//			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//			String piDateFormatter = proformaInvoiceHdr.getProformaDate().format(formatter);
//			parameters.put("pino", proformaInvoiceHdr.getProformaNo());
//			parameters.put("pono", proformaInvoiceHdr.getPoNumber());
//			String formattedPoDate = proformaInvoiceHdr.getPurchaseDate().format(formatter);
//			parameters.put("date", piDateFormatter);
//			parameters.put("poDate", formattedPoDate);
//
//			String path = (proformaInvoiceHdr.getCompany().getImgPath() != null
//					&& !proformaInvoiceHdr.getCompany().getImgPath().isEmpty())
//							? proformaInvoiceHdr.getCompany().getImgPath()
//							: getClass().getResource("/images/sripathiblacklogo.png").getPath();
//
//			String isoImgPath = getClass().getResource("/images/IsoImage.jpeg").getPath();
//			parameters.put("logo", path);
//			parameters.put("logo1", isoImgPath);
//
//			StringBuilder address = new StringBuilder();
//			address.append(proformaInvoiceHdr.getDealers().getCustomerName()).append("\n")
//					.append(proformaInvoiceHdr.getDeliveryAddress());
////					.append("\n").append("TEL: ")
////					.append(proformaInvoiceHdr.getDealers().getMobileNo() != null
////							? proformaInvoiceHdr.getDealers().getMobileNo()
////							: "");
//			parameters.put("address", address.toString());
//			parameters.put("address1",
//					(proformaInvoiceHdr.getConsignee() == null ? "" : proformaInvoiceHdr.getConsignee()));
//			parameters.put("portOfShipment",
//					proformaInvoiceHdr.getPortOfLoading() != null ? proformaInvoiceHdr.getPortOfLoading() : "");
//			parameters.put("finalDestination",
//					proformaInvoiceHdr.getFinalDestination() != null ? proformaInvoiceHdr.getFinalDestination() : "");
//			parameters.put("portOfDischarge",
//					proformaInvoiceHdr.getPortOfDischarge() != null ? proformaInvoiceHdr.getPortOfDischarge() : "");
//			parameters.put("countryOfOrigin",
//					proformaInvoiceHdr.getCountry() != null ? proformaInvoiceHdr.getCountry() : "");
//
//			parameters.put("priceTerms",
//					proformaInvoiceHdr.getIncoTerms() != null ? proformaInvoiceHdr.getIncoTerms() : "");
//			parameters.put("paymentTerms",
//					proformaInvoiceHdr.getPaymentTerms() != null ? proformaInvoiceHdr.getPaymentTerms() : "");
//			parameters.put("shipment",
//					proformaInvoiceHdr.getShipmentDate() != null ? proformaInvoiceHdr.getShipmentDate().toString()
//							: "");
//			StringBuilder tolerance = new StringBuilder();
//			tolerance.append(proformaInvoiceHdr.getToleranceType() != null ? proformaInvoiceHdr.getToleranceType() : "")
//					.append(" ")
//					.append(proformaInvoiceHdr.getTolerance() != null ? proformaInvoiceHdr.getTolerance() : "")
//					.append("% QUANTITY & DIRECTLY CORRESPONDING VARIATION IN VALUE ACCEPTABLE");
//			parameters.put("tolerance", tolerance.toString());
//			parameters.put("packing", proformaInvoiceHdr.getPacking() != null ? proformaInvoiceHdr.getPacking() : "");
//			parameters.put("piValidity",
//					proformaInvoiceHdr.getPiValidity() != null ? proformaInvoiceHdr.getPiValidity() : "");
//
//			if (proformaInvoiceHdr.getBankDetailId() != null && proformaInvoiceHdr.getBankDetailId() > 0) {
//				System.out.println("bank Details====>" + proformaInvoiceHdr.getBankDetailMaster().getBankName());
//				String bankName = proformaInvoiceHdr.getBankDetailMaster().getBankName();
//				String bankAddress = proformaInvoiceHdr.getBankDetailMaster().getAddress();
//
//				parameters.put("bankDetails", bankName + " " + (bankAddress != null ? bankAddress : ""));
//				parameters.put("accountNo", proformaInvoiceHdr.getBankDetailMaster().getAccountNo());
//				parameters.put("ifscCode",
//						proformaInvoiceHdr.getBankDetailMaster().getSwiftCode() != null
//								? proformaInvoiceHdr.getBankDetailMaster().getSwiftCode()
//								: "");
//			} else {
//				parameters.put("bankDetails", "");
//				parameters.put("accountNo", "");
//				parameters.put("ifscCode", "");
//			}
//			parameters.put("customerName", proformaInvoiceHdr.getDealers().getCustomerName());
//			parameters.put("companyName", proformaInvoiceHdr.getCompany().getCompanyName());
//
////			Double totalAmt = profromaInvoiceDetails.stream()
////					.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : item.getBaseGsr().doubleValue())
////							* (item.getQuantity() == null ? 0.0 : item.getQuantity().doubleValue()))
////					.sum();
//			BigDecimal totalAmt = profromaInvoiceDetails.stream().map(item -> {
//				BigDecimal price = item.getBaseGsr() == null ? BigDecimal.ZERO : item.getBaseGsr();
//				BigDecimal qty = item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity();
//				return price.multiply(qty);
//			}).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
//
//			parameters.put("totalAmt", totalAmt.doubleValue());
//			String currency = proformaInvoiceHdr.getCurrency() != null ? proformaInvoiceHdr.getCurrency() : "";
//			String amountInWords;
//			if ("INR".equalsIgnoreCase(currency)) {
//				amountInWords = NumberToWords.convertToWords(totalAmt.longValue());
//			} else {
//				amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
//			}
//			parameters.put("amountInWords", amountInWords);
//			parameters.put("currency", currency);
//
////			parameters.put("qty",
////					profromaInvoiceDetails.stream()
////							.map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
////							.reduce(BigDecimal.ZERO, BigDecimal::add));
//			parameters.put("qty",
//					profromaInvoiceDetails.stream()
//							.map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
//							.reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP));
//
//			List<ProformaInvoiceDetail> invoiceDetails = profromaInvoiceDetails;
//
//			parameters.put("specialInstructions",
//					proformaInvoiceHdr.getSpecialInstructions() != null ? proformaInvoiceHdr.getSpecialInstructions()
//							: "");
//
//			for (ProformaInvoiceDetail detail : invoiceDetails) {
//
//				StringBuilder size = new StringBuilder();
////				size.append(detail.getSizeA());
////				if (detail.getSizeB() != null && detail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
////					size.append(" X ").append(detail.getSizeB());
////				}
////				size.append(" ").append(detail.getUom());
//				String uom = detail.getUom() == null ? "" : detail.getUom();
//				BigDecimal sizeA = detail.getSizeA();
//				BigDecimal sizeB = detail.getSizeB();
//				if (uom.equalsIgnoreCase("Inch")) {
//					sizeA = detail.getSizeA1() != null
//							? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
//							: sizeA;
//					if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
//						sizeB = detail.getSizeB1() != null
//								? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
//								: sizeB;
//					}
//				}
//				// Remove trailing zeros
//				if (sizeA != null)
//					sizeA = sizeA.stripTrailingZeros();
//				if (sizeB != null)
//					sizeB = sizeB.stripTrailingZeros();
//				size.append(sizeA.toPlainString());
//				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
//					size.append("X").append(sizeB.toPlainString());
//				}
//				size.append(" ").append(uom);
//
//				String desc = (detail.getNomenclature() != null ? detail.getNomenclature()
//						: (detail.getProductQuality()));
//				detail.setDescription(
//						desc + "\n" + detail.getGsm().stripTrailingZeros().toPlainString() + " GSM " + size.toString()
//								+ "\n" + (detail.getHsnCode() == null ? "" : ("HS Code : " + detail.getHsnCode())));
//				detail.setQuantity((detail.getQuantity() == null ? BigDecimal.ZERO : detail.getQuantity()).setScale(2,
//						RoundingMode.HALF_UP));
////				detail.setStdPrice(detail.getBaseGsr() != null ? detail.getBaseGsr().doubleValue() : 0.0);
//				detail.setStdPrice((detail.getBaseGsr() == null ? BigDecimal.ZERO : detail.getBaseGsr())
//						.setScale(2, RoundingMode.HALF_UP).doubleValue());
////				detail.setTotalAmt(detail.getQuantity().doubleValue() * detail.getStdPrice());
//				detail.setTotalAmt(detail.getQuantity().multiply(BigDecimal.valueOf(detail.getStdPrice()))
//						.setScale(2, RoundingMode.HALF_UP).doubleValue());
//				detail.setSize(size.toString());
//			}
//
//			JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
//			parameters.put("dataset", datasource);
//
//			JasperReport report = JasperCompileManager
//					.compileReport(getClass().getResourceAsStream("/reports/ProfomaInvoice.jrxml"));
//			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
//			byte[] pdfData = byteArrayOutputStream.toByteArray();
//			return outputStream -> outputStream.write(pdfData);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//
//		return null;
//	}
//
//	public StreamingResponseBody reportForDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) throws JRException {
//		Map<String, Object> parameters = new HashMap<String, Object>();
//
//		InvoiceCompanyMaster invoiceCompany = invoiceCompanyRepo.findById(1).get();
//
//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//		String deliveryDateFormatter = deliveryNoteHdr.getDeliveryDate().format(formatter);
//
//		parameters.put("deliveryDate", deliveryDateFormatter);
//		parameters.put("deliveryNoteNo", deliveryNoteHdr.getDeliveryNoteNo());
//		parameters.put("paymentTerms",
//				deliveryNoteHdr.getPaymentTerms() != null ? deliveryNoteHdr.getPaymentTerms() : "");
//		parameters.put("supplierRef",
//				deliveryNoteHdr.getSupplierReference() != null ? deliveryNoteHdr.getSupplierReference() : "");
//		parameters.put("otherReference",
//				deliveryNoteHdr.getOtherReference() != null ? deliveryNoteHdr.getOtherReference() : "");
//		parameters.put("despatchDocumentNo",
//				deliveryNoteHdr.getDespatchDocNo() != null ? deliveryNoteHdr.getDespatchDocNo() : "");
//		parameters.put("despatchThrough",
//				deliveryNoteHdr.getDespatchedThrough() != null ? deliveryNoteHdr.getDespatchedThrough() : "");
//		parameters.put("destination", deliveryNoteHdr.getDestination() != null ? deliveryNoteHdr.getDestination() : "");
//		parameters.put("flightNo", deliveryNoteHdr.getFlightNo() != null ? deliveryNoteHdr.getFlightNo() : "");
//		parameters.put("placeOfReceipt",
//				deliveryNoteHdr.getPlaceOfReceipt() != null ? deliveryNoteHdr.getPlaceOfReceipt() : "");
//		parameters.put("portOfLoading",
//				deliveryNoteHdr.getPortOfLoading() != null ? deliveryNoteHdr.getPortOfLoading() : "");
//		parameters.put("portOfDischarge",
//				deliveryNoteHdr.getPortOfDischarge() != null ? deliveryNoteHdr.getPortOfDischarge() : "");
//		parameters.put("country", deliveryNoteHdr.getCountry() != null ? deliveryNoteHdr.getCountry() : "");
//		parameters.put("termsOfDelivery",
//				deliveryNoteHdr.getTermsOfDelivery() != null ? deliveryNoteHdr.getTermsOfDelivery() : "");
//
//		parameters.put("hsnCode", deliveryNoteHdr.getDeliveryNoteDetails().get(0).getHsnCode() == null ? ""
//				: deliveryNoteHdr.getDeliveryNoteDetails().get(0).getHsnCode());
//		parameters.put("pan", "");
//		parameters.put("buyersOrderNo", "");
//		parameters.put("buyerOrderDate", "");
//		parameters.put("portOfDischarge", deliveryNoteHdr.getPortOfDischarge());
//		Double totalAmt = deliveryNoteHdr.getDeliveryNoteDetails().stream()
//				.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : item.getBaseGsr().doubleValue())
//						* (item.getInvoicedQty() == null ? 0.0 : item.getInvoicedQty().doubleValue()))
//				.sum();
//
//		Double decimal = totalAmt - Math.floor(totalAmt);
//		parameters.put("roundOff", decimal);
//		parameters.put("totalAmt", totalAmt - decimal);
//		String amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
//		parameters.put("amountInWords", amountInWords);
//
//		String unit = deliveryNoteHdr.getDeliveryNoteDetails().get(0).getUnit();
//		parameters.put("unit", unit);
//
//		StringBuilder companyAddress = new StringBuilder();
//		companyAddress.append(unit).append("-").append(deliveryNoteHdr.getProductGroupMaster().getGroupName())
//				.append("\n").append(invoiceCompany.getCompanyAddress()).append("\n").append("Ph.")
//				.append(invoiceCompany.getContactNo() != null ? invoiceCompany.getContactNo() : "").append("\n")
//				.append("State Name : ").append(invoiceCompany.getState().getStateName()).append(" Code : ").append("")
//				.append("\n").append("CIN : ")
//				.append(invoiceCompany.getCinNo() == null ? "" : invoiceCompany.getCinNo()).append("\n")
//				.append("Email : ")
//				.append(invoiceCompany.getContactEmail() != null ? invoiceCompany.getContactEmail() : "");
//
//		StringBuilder consigneeAddress = new StringBuilder();
//
//		consigneeAddress.append(deliveryNoteHdr.getDealers().getCustomerName().toUpperCase()).append("\n")
//				.append(deliveryNoteHdr.getDealers().getCustomerAddress()).append("\n").append("GSTIN/UIN : ")
//				.append(deliveryNoteHdr.getDealers().getCustomerGst()).append("\n").append("URP : ");
//
//		StringBuilder customerAddress = new StringBuilder();
//
//		customerAddress.append(deliveryNoteHdr.getCustomers().getCustomerName().toUpperCase()).append("\n")
//				.append(deliveryNoteHdr.getCustomers().getCustomerAddress());
//
//		parameters.put("companyAddress", companyAddress.toString());
//		parameters.put("consigneeAddress", consigneeAddress.toString());
//		parameters.put("customerAddress", customerAddress.toString());
//
//		parameters.put("qty",
//				deliveryNoteHdr.getDeliveryNoteDetails().stream()
//						.map(item -> item.getInvoicedQty() == null ? BigDecimal.ZERO : item.getInvoicedQty())
//						.reduce(BigDecimal.ZERO, BigDecimal::add));
//
//		List<DeliveryNoteDetail> invoiceDetails = deliveryNoteHdr.getDeliveryNoteDetails();
//
//		for (DeliveryNoteDetail detail : invoiceDetails) {
//			detail.setDescription(detail.getProductQuality() + " " + detail.getGsm() + " GSM");
//			detail.setQuantity(detail.getInvoicedQty() == null ? BigDecimal.ZERO : detail.getInvoicedQty());
//			detail.setRate(detail.getBaseGsr() != null ? detail.getBaseGsr().doubleValue() : 0.0);
//			detail.setTotalAmt(detail.getQuantity().doubleValue() * detail.getRate());
//			detail.setPer("MT");
//			detail.setDiscountPercentage(0.0);
//			detail.setHsnCode(detail.getHsnCode() == null ? "" : detail.getHsnCode());
//		}
//
//		JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
//		parameters.put("dataset", datasource);
//
//		JasperReport report = JasperCompileManager
//				.compileReport(getClass().getResourceAsStream("/reports/DeliveryNote.jrxml"));
//		JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
//		byte[] pdfData = byteArrayOutputStream.toByteArray();
//		return outputStream -> outputStream.write(pdfData);
//	}
//
//	public StreamingResponseBody reportForExportInvoice(ExportInvoiceHdr exportInvoiceHdr) throws JRException {
//
//		try {
//			Map<String, Object> parameters = new HashMap<String, Object>();
//
//			InvoiceCompanyMaster invoiceCompany = invoiceCompanyRepo.findById(1).get();
//
//			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//			String EIDateFormatter = exportInvoiceHdr.getInvoiceDate().format(formatter);
//			String PIDateFormatter = exportInvoiceHdr.getProformaDate().format(formatter);
//			String PoDateFormatter = exportInvoiceHdr.getPurchaseDate().format(formatter);
//
//			String path = (invoiceCompany.getImgPath() != null && !invoiceCompany.getImgPath().isEmpty())
//					? invoiceCompany.getImgPath()
//					: getClass().getResource("/images/sripathiblacklogo.png").getPath();
//
//			String isoImgPath = getClass().getResource("/images/IsoImage.jpeg").getPath();
//
//			parameters.put("logo", path);
//			parameters.put("logo1", isoImgPath);
//
//			parameters.put("companyName", invoiceCompany.getCompanyName().toUpperCase());
//			parameters.put("invoiceNoAndDate", exportInvoiceHdr.getInvoiceNo() + " DT. " + EIDateFormatter);
//			parameters.put("invoiceDate", " DT. " + EIDateFormatter);
//			parameters.put("proformaNoAndDate", exportInvoiceHdr.getProformaNo() + " DT. " + PIDateFormatter);
//			parameters.put("buyerOrderNoAndDate", exportInvoiceHdr.getPoNumber() + " DT. " + PoDateFormatter);
//			parameters.put("paymentTerms",
//					exportInvoiceHdr.getPaymentTerms() != null ? exportInvoiceHdr.getPaymentTerms() : "");
//			parameters.put("incoTerms", exportInvoiceHdr.getIncoTerms() != null ? exportInvoiceHdr.getIncoTerms() : "");
//
//			parameters.put("preCarriageBy",
//					exportInvoiceHdr.getPreCarriageBy() != null ? exportInvoiceHdr.getPreCarriageBy() : "");
//			parameters.put("despatchDocumentNo",
//					exportInvoiceHdr.getDespatchDocNo() != null ? exportInvoiceHdr.getDespatchDocNo() : "");
//			parameters.put("despatchThrough",
//					exportInvoiceHdr.getDespatchedThrough() != null ? exportInvoiceHdr.getDespatchedThrough() : "");
//			parameters.put("finalDestination",
//					exportInvoiceHdr.getFinalDestination() != null ? exportInvoiceHdr.getFinalDestination() : "");
//			parameters.put("countryOfFinalDestination",
//					exportInvoiceHdr.getCountryOfFinalDestination() != null
//							? exportInvoiceHdr.getCountryOfFinalDestination()
//							: "");
//			parameters.put("flightNo", exportInvoiceHdr.getFlightNo() != null ? exportInvoiceHdr.getFlightNo() : "");
//			parameters.put("placeOfReceipt",
//					exportInvoiceHdr.getPlaceOfReceipt() != null ? exportInvoiceHdr.getPlaceOfReceipt() : "");
//			parameters.put("portOfLoading",
//					exportInvoiceHdr.getPortOfLoading() != null ? exportInvoiceHdr.getPortOfLoading() : "");
//			parameters.put("portOfDischarge",
//					exportInvoiceHdr.getPortOfDischarge() != null ? exportInvoiceHdr.getPortOfDischarge() : "");
//			parameters.put("countryOfOrigin",
//					exportInvoiceHdr.getCountry() != null ? exportInvoiceHdr.getCountry() : "");
//
//			parameters.put("portOfDischarge",
//					exportInvoiceHdr.getPortOfDischarge() != null ? exportInvoiceHdr.getPortOfDischarge() : "");
////			Double totalAmt = exportInvoiceHdr.getExportInvoiceDetails().stream()
////					.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : (item.getBaseGsr().doubleValue() / 1000))
////							* (item.getInvoicedQty() == null ? 0.0 : (item.getInvoicedQty().doubleValue() * 1000)))
////					.sum();
////
////			totalAmt = Math.round(totalAmt * 100.0) / 100.0;
////
////			// Change Here
////			parameters.put("totalAmt", totalAmt);
//			BigDecimal totalAmt = exportInvoiceHdr.getExportInvoiceDetails().stream().map(item -> {
//				BigDecimal baseGsr = item.getBaseGsr() == null ? BigDecimal.ZERO : item.getBaseGsr();
//
//				BigDecimal qty = (item.getInvoicedQty() == null
//						|| item.getInvoicedQty().compareTo(BigDecimal.ZERO) <= 0) ? item.getQuantity()
//								: item.getInvoicedQty();
//
//				// (baseGsr / 1000) * (qty * 1000)
//				return baseGsr.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP)
//						.multiply(qty.multiply(BigDecimal.valueOf(1000)));
//			}).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP); // ? 2 decimal here
//
//			// convert to Double
//			Double finalTotal = totalAmt.doubleValue();
//
//			parameters.put("totalAmt", finalTotal);
//			String amountInWords;
//			if ("INR".equalsIgnoreCase(exportInvoiceHdr.getProformaInvoiceHdr().getCurrency())) {
//				amountInWords = NumberToWords.convertToWords(totalAmt.longValue());
//			} else {
//				amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
//			}
//			parameters.put("amountInWords", amountInWords);
//
//			String unit = exportInvoiceHdr.getExportInvoiceDetails().get(0).getUnit();
//			parameters.put("unit", unit);
//
//			StringBuilder companyAddress = new StringBuilder();
//			companyAddress.append(invoiceCompany.getCompanyName()).append("\n")
//					.append(invoiceCompany.getCompanyAddress()).append("\n").append("Ph.")
//					.append(invoiceCompany.getContactNo() != null ? invoiceCompany.getContactNo() : "").append("\n")
//					.append("State Name : ").append(invoiceCompany.getState().getStateName()).append(" Code : ")
//					.append("").append("\n").append("CIN : ")
//					.append(invoiceCompany.getCinNo() == null ? "" : invoiceCompany.getCinNo()).append("\n")
//					.append("Email : ")
//					.append(invoiceCompany.getContactEmail() != null ? invoiceCompany.getContactEmail() : "");
//
////			StringBuilder consigneeAddress = new StringBuilder();
//
////			consigneeAddress.append(exportInvoiceHdr.getDealers().getCustomerName().toUpperCase()).append("\n")
////					.append(exportInvoiceHdr.getDealers().getCustomerAddress()).append("\n").append("GSTIN/UIN : ")
////					.append(exportInvoiceHdr.getDealers().getCustomerGst()).append("\n").append("URP : ");
//
////			StringBuilder customerAddress = new StringBuilder();
////
////			customerAddress.append(exportInvoiceHdr.getCustomers().getCustomerName().toUpperCase()).append("\n")
////					.append(exportInvoiceHdr.getCustomers().getCustomerAddress());
//
//			parameters.put("companyLocation", companyAddress.toString());
//			String consigneeAddr = exportInvoiceHdr.getConsignee() == null ? "" : exportInvoiceHdr.getConsignee();
//			String customerAddr = exportInvoiceHdr.getBuyer() == null ? "" : exportInvoiceHdr.getBuyer();
////			parameters.put("consigneeAddress", consigneeAddress.toString());
//			parameters.put("consigneeName",
//					"Consignee" + (exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("Consignee") ? "/Notify1"
//							: exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("Consignee") ? "/Notify2" : ""));
//			parameters.put("buyerName",
//					"Buyer" + (exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("Buyer") ? "/Notify1"
//							: exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("Buyer") ? "/Notify2" : ""));
//			parameters.put("Notify1", (exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("New") ? "Notify1" : ""));
//			parameters.put("Notify2", (exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("New") ? "Notify2" : ""));
//			parameters.put("notify1Address",
//					(exportInvoiceHdr.getNotifyParty1().equalsIgnoreCase("New") ? exportInvoiceHdr.getNotify1() : ""));
//			parameters.put("notify2Address",
//					(exportInvoiceHdr.getNotifyParty2().equalsIgnoreCase("New") ? exportInvoiceHdr.getNotify2() : ""));
//
//			parameters.put("consigneeAddress", consigneeAddr);
//			parameters.put("customerAddress", customerAddr);
//
//			parameters.put("currency", exportInvoiceHdr.getProformaInvoiceHdr().getCurrency());
//			if ("Bank Invoice".equalsIgnoreCase(exportInvoiceHdr.getInvoiceType())) {
//
//				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowInsurance())) {
//					parameters.put("insurance", Double.parseDouble(exportInvoiceHdr.getInsurance()));
//				}
//				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowOceanFreight())) {
//					parameters.put("freight", exportInvoiceHdr.getOceanFreight().doubleValue());
//				}
//				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowCommision())) {
//					parameters.put("commission", exportInvoiceHdr.getCommision().doubleValue());
//				}
//				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowFob())) {
//					parameters.put("fob", exportInvoiceHdr.getFob().doubleValue());
//				}
//				if ("Yes".equalsIgnoreCase(exportInvoiceHdr.getShowDiscount())) {
//					parameters.put("discount", exportInvoiceHdr.getDiscount().doubleValue());
//				}
//				parameters.put("totalCfr", totalAmt.doubleValue());
//				// Change here
//				String lcTerms = exportInvoiceHdr.getProformaInvoiceHdr().getLcTerms() != null
//						? exportInvoiceHdr.getProformaInvoiceHdr().getLcTerms().replaceAll("<[^>]*>", "")
//						: "";
//				parameters.put("lcTerms", lcTerms);
//
////				StringBuilder bankDetails = new StringBuilder();
////				ProformaInvoiceHdr proformaInvoiceHdr = exportInvoiceHdr.getProformaInvoiceHdr();
////				if (proformaInvoiceHdr.getBankDetailId() != null && proformaInvoiceHdr.getBankDetailId() > 0) {
////					String bankName = proformaInvoiceHdr.getBankDetailMaster().getBankName();
////					String bankAddress = proformaInvoiceHdr.getBankDetailMaster().getAddress();
////
////					bankDetails.append("Bank Name : ").append(bankName).append("\n").append("Account No : ")
////							.append(proformaInvoiceHdr.getBankDetailMaster().getAccountNo()).append("\n")
////							.append("Swift Code  : ")
////							.append(proformaInvoiceHdr.getBankDetailMaster().getSwiftCode() != null
////									? proformaInvoiceHdr.getBankDetailMaster().getSwiftCode()
////									: "")
////							.append("\n").append("Bank Addr.  : ").append(bankAddress != null ? bankAddress : "");
////					parameters.put("bankDetails", bankDetails.toString());
////				} else {
////					parameters.put("bankDetails", "");
////				}
//				String bankDetails = exportInvoiceHdr.getBuyerBank() == null ? "" : exportInvoiceHdr.getBuyerBank();
//				parameters.put("bankDetails", bankDetails);
//				StringBuilder bankDetails1 = new StringBuilder();
//				if (exportInvoiceHdr.getProformaInvoiceHdr().getBankDetailMaster() != null) {
//					BankDetailMaster bank = exportInvoiceHdr.getProformaInvoiceHdr().getBankDetailMaster();
//					bankDetails1.append("Bank Name : ").append(bank.getBankName()).append("\n").append("Account No : ")
//							.append(bank.getAccountNo()).append("\n").append("Bank Addr. : ")
//							.append((bank.getAddress() == null ? "" : bank.getAddress())).append("\n")
//							.append("IFSC Code : ").append((bank.getIfscCode() == null ? "" : bank.getIfscCode()))
//							.append("\n").append("SWIFT Code : ")
//							.append((bank.getSwiftCode() == null ? "" : bank.getSwiftCode()));
//				}
//				parameters.put("bankDetails1", bankDetails1.toString());
//			}
//
//			parameters.put("qty", exportInvoiceHdr.getExportInvoiceDetails().stream().map(item -> {
//				BigDecimal qty = (item.getInvoicedQty() == null
//						|| item.getInvoicedQty().compareTo(BigDecimal.ZERO) <= 0)
//								? item.getQuantity().multiply(BigDecimal.valueOf(1000))
//								: item.getInvoicedQty().multiply(new BigDecimal("1000"));
//				return qty.setScale(2, RoundingMode.HALF_UP);
//			}).reduce(BigDecimal.ZERO, BigDecimal::add));
//
//			List<ExportInvoiceDetail> invoiceDetails = exportInvoiceHdr.getExportInvoiceDetails();
//			List<Long> exportInvDetIds = exportInvoiceHdr.getExportInvoiceDetails().stream()
//					.map(ExportInvoiceDetail::getExportInvoiceDetailId).collect(Collectors.toList());
//
//			List<ContainerDetails> containerDetailsList = containerDetailRepo
//					.findContainerDetailsWithExportInvoiceDetail(exportInvDetIds);
//
//			StringBuilder containerSealBuilder = new StringBuilder();
//
//			Set<String> uniqueValues = containerDetailsList.stream().map(cd -> {
//				String container = cd.getContainerNo() == null ? "" : cd.getContainerNo();
//				String seal = cd.getSealNo() == null ? "" : cd.getSealNo();
//				return container + " / " + seal;
//			}).collect(Collectors.toSet()); // ensures uniqueness
//
//			uniqueValues.forEach(val -> containerSealBuilder.append(val).append(", "));
//
//			// remove last comma
//			if (containerSealBuilder.length() > 0) {
//				containerSealBuilder.setLength(containerSealBuilder.length() - 2);
//			}
//
//			String noOfPackType = " ";
//			int noOfPackingType = 0;
//			boolean hasReel = false;
//			boolean hasBundle = false;
//			boolean hasPallet = false;
//			boolean hasBulkPallet = false;
//			int i = 0;
//			for (ExportInvoiceDetail detail : invoiceDetails) {
//				if (i == 0) {
//					detail.setContainerNo(containerSealBuilder.toString());
//					i++;
//				} else {
//					detail.setContainerNo("");
//				}
////				String uom = detail.getUom() == null ? "" : detail.getUom();
////				BigDecimal sizeA = detail.getSizeA();
////				BigDecimal sizeB = detail.getSizeB();
////				if (uom.equalsIgnoreCase("Inch")) {
////					sizeA = detail.getSizeA1() != null
////							? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
////							: sizeA;
////					if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
////						sizeB = detail.getSizeB1() != null
////								? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
////								: sizeB;
////					}
////				}
////
////				StringBuilder desc = new StringBuilder();
////				desc.append(detail.getProductQuality() + " " + detail.getGsm() + " GSM").append("\n").append("SIZE ")
////						.append(sizeA);
////				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
////					desc.append(" X ").append(sizeB);
////				}
////				desc.append(" ").append(uom);
//
////				detail.setDescription(desc.toString());
//				String desc = (detail.getNomenclature() != null ? detail.getNomenclature() : "");
//				detail.setDescription(
//						desc + "\n" + (detail.getHsnCode() == null ? "" : ("HS Code : " + detail.getHsnCode())));
////				detail.setQuantity(detail.getInvoicedQty() == null ? BigDecimal.ZERO
////						: detail.getInvoicedQty().multiply(new BigDecimal("1000")));
//				BigDecimal qty = (detail.getInvoicedQty() == null
//						|| detail.getInvoicedQty().compareTo(BigDecimal.ZERO) <= 0)
//								? detail.getQuantity().multiply(BigDecimal.valueOf(1000))
//								: detail.getInvoicedQty().multiply(BigDecimal.valueOf(1000));
//
//				detail.setQuantity(qty.setScale(2, RoundingMode.HALF_UP));
//				detail.setRate(detail.getBaseGsr() != null ? (detail.getBaseGsr().doubleValue() / 1000) : 0.0);
//				BigDecimal qty1 = detail.getQuantity() == null ? BigDecimal.ZERO : detail.getQuantity();
//				BigDecimal rate = detail.getRate() == null ? BigDecimal.ZERO : BigDecimal.valueOf(detail.getRate());
//
//				BigDecimal total = qty1.multiply(rate).setScale(2, RoundingMode.HALF_UP);
//
//				detail.setTotalAmt(total.doubleValue());
////				detail.setTotalAmt(detail.getQuantity().doubleValue() * detail.getRate());
//
//				int noOf = 0;
//				String packages = " ";
//
//				List<ContainerDetails> containerDet = detail.getContainerDetails();
//				if (!"Sheet".equalsIgnoreCase(detail.getModeOfPacking())) {
//					packages += "Reels";
//					noOf = containerDet.size();
//					noOfPackingType += noOf;
//					hasReel = true;
////					noOfPackType += "Reels";
//				} else {
//					noOf = containerDet.stream()
//							.mapToInt(item -> item.getNoOfPacking() == null ? 0 : item.getNoOfPacking().intValue())
//							.sum();
//					packages += "Bundle".equalsIgnoreCase(detail.getModeOfPackaging()) ? "Bundles"
//							: "Pallet".equalsIgnoreCase(detail.getModeOfPackaging()) ? "Pallets" : "Bulk Pallets";
//					noOfPackingType += noOf;
//					String mode = detail.getModeOfPackaging();
//
//					if ("Bundle".equalsIgnoreCase(mode)) {
//						hasBundle = true;
//					} else if ("Pallet".equalsIgnoreCase(mode)) {
//						hasPallet = true;
//					} else {
//						hasBulkPallet = true; // default case
//					}
////					noOfPackType += packages;
//				}
//				// sum of no of packages
//				detail.setNoOfBundles(noOf + packages);
//			}
//
//			int typeCount = 0;
//			if (hasReel)
//				typeCount++;
//			if (hasBundle)
//				typeCount++;
//			if (hasPallet)
//				typeCount++;
//			if (hasBulkPallet)
//				typeCount++;
//
//			if (typeCount == 1) {
//				if (hasReel)
//					noOfPackType = "Reels";
//				else if (hasBundle)
//					noOfPackType = "Bundles";
//				else if (hasPallet)
//					noOfPackType = "Pallets";
//				else if (hasBulkPallet)
//					noOfPackType = "Bulk Pallets";
//				parameters.put("noOfBundles", noOfPackingType + " " + noOfPackType);
//			} else {
//				noOfPackType = ""; // multiple types ? empty
//				parameters.put("noOfBundles", "");
//			}
//
////			parameters.put("noOfBundles", "");
//			parameters.put("invoiceType", exportInvoiceHdr.getInvoiceType());
//
//			JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
//			parameters.put("dataset", datasource);
//
//			JasperReport report;
//
//			if ("Bank Invoice".equalsIgnoreCase(exportInvoiceHdr.getInvoiceType())) {
//				report = JasperCompileManager
//						.compileReport(getClass().getResourceAsStream("/reports/BankInvoice.jrxml"));
//			} else if ("CFSInvoice".equalsIgnoreCase(exportInvoiceHdr.getInvoiceType())) {
//				report = JasperCompileManager
//						.compileReport(getClass().getResourceAsStream("/reports/CFSInvoice.jrxml"));
//			} else {
//				report = JasperCompileManager
//						.compileReport(getClass().getResourceAsStream("/reports/CFSInvoice.jrxml"));
//			}
//
//			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
//			byte[] pdfData = byteArrayOutputStream.toByteArray();
//			return outputStream -> outputStream.write(pdfData);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			throw e;
//		}
//
//	}
//
//	private CellStyle createHeaderStyle(Workbook book) {
//		CellStyle style = book.createCellStyle();
//		Font font = book.createFont();
//		font.setBold(true);
//		font.setColor(IndexedColors.BLACK.getIndex());
//		style.setFont(font);
//		style.setAlignment(HorizontalAlignment.CENTER);
//		style.setVerticalAlignment(VerticalAlignment.CENTER);
//		style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
//		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//		style.setBorderBottom(BorderStyle.THIN);
//		style.setBorderTop(BorderStyle.THIN);
//		style.setBorderLeft(BorderStyle.THIN);
//		style.setBorderRight(BorderStyle.THIN);
//		return style;
//	}
//
//	private void setCellValue(Row row, int colIndex, Object value) {
//		Cell cell = row.createCell(colIndex);
//		if (value == null) {
//			cell.setCellValue("");
//		} else {
//			cell.setCellValue(value.toString());
//		}
//	}
//
//	private void setCellValueForDate(Row row, int colIndex, Object value, CellStyle dateCellStyle,
//			CellStyle dateTimeCellStyle) {
//		Cell cell = row.createCell(colIndex);
//
//		if (value == null) {
//			cell.setBlank();
//			return;
//		}
//
//		if (value instanceof LocalDateTime) {
//			cell.setCellValue(java.sql.Timestamp.valueOf((LocalDateTime) value));
//			cell.setCellStyle(dateTimeCellStyle);
//		} else if (value instanceof LocalDate) {
//			cell.setCellValue(java.sql.Date.valueOf((LocalDate) value));
//			cell.setCellStyle(dateCellStyle);
//		} else {
//			cell.setCellValue(value.toString());
//		}
//	}
//
////	private void setCellValueForNumber(Row row, int colIndex, Object value) {
////		Cell cell = row.createCell(colIndex);
////		if (value == null)
////			cell.setCellValue(0);
////		else if (value instanceof Number)
////			cell.setCellValue(((Number) value).doubleValue());
////		else {
////			try {
////				cell.setCellValue(Double.parseDouble(value.toString()));
////			} catch (NumberFormatException e) {
////				cell.setCellValue(0); // fallback if parsing fails
////			}
////		}
////	}
//	private void setCellValueForNumber(Row row, int colIndex, Object value, CellStyle decimalStyle,
//			Long productCategoryId) {
//
//		Cell cell = row.createCell(colIndex);
//
//		double number = 0.0;
//
//		try {
//			if (value == null) {
//				number = 0.0;
//			} else if (value instanceof BigDecimal) {
//				number = ((BigDecimal) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
//			} else if (value instanceof Double) {
//				number = BigDecimal.valueOf((Double) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
//			} else if (value instanceof Integer) {
//				number = BigDecimal.valueOf((Integer) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
//			} else {
//				number = new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
//			}
//		} catch (Exception e) {
//			number = 0.0;
//		}
//
//		cell.setCellValue(number);
//		if (productCategoryId == 2)
//			cell.setCellStyle(decimalStyle); // ?? forces 2 decimal display
//	}
//
//	private BigDecimal scale2(BigDecimal value) {
//		return value != null ? value.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
//	}
//
//	public StreamingResponseBody writeExcelPartial(List<Long> invoiceOrderIds) {
//
//		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails();
////		List<Long> invoiceOrderIds = new ArrayList<Long>();
////		if (invoiceHdr.getFromDate() != null || invoiceHdr.getDealerDirectCustomer() != null
////				|| (invoiceHdr.getStatusId() != null && invoiceHdr.getStatusId() > 0)) {
////			invoiceOrderIds = searchInvoice(invoiceHdr).stream().map(item -> item.getInvoiceId())
////					.collect(Collectors.toList());
////		} else {
////			invoiceOrderIds = invoiceHdrRepo.findByStatusIdNotOrderByInvoiceDateDesc(50l).stream()
////					.map(item -> item.getInvoiceId()).collect(Collectors.toList());
////		}
//		Workbook book = new XSSFWorkbook();
//		CellStyle headerStyle = createHeaderStyle(book);
//
//		// ? Decimal style (IMPORTANT)
//		CellStyle decimalStyle = book.createCellStyle();
//		decimalStyle.setDataFormat(book.createDataFormat().getFormat("0.00"));
//
//		CellStyle wrapStyle = book.createCellStyle();
//		wrapStyle.setWrapText(true);
//
//		CreationHelper creationHelper = book.getCreationHelper();
//		// Date only
//		CellStyle dateCellStyle = book.createCellStyle();
//		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));
//
//		// Date + Time (12-hour format)
//		CellStyle dateTimeCellStyle = book.createCellStyle();
//		dateTimeCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy hh:mm AM/PM"));
//
//		try {
//			Sheet sheet = book.createSheet("Invoice");
//			String[] headers = { "Invoice No", "Invoice Date", "Voucher Type", "Sales Ledger", "Customer Name",
//					"Customer Address", "Customer GST", "Consignee", "Consignee Address", "Consignee GST",
//					"Delivery Note No.", "Delivery Note Date", "Buyer's Order No", "Buyer's Order Date",
//					"Despatched Through", "Other Reference", "Terms Of Payment", "Terms Of Delivery", "Item Name",
//					"Description Of goods", "HSN/SAC", "UOM", "Quantity", "Rate Per UOM", "Amount", "FSC is Applicable",
//					"Discount 1 - Rebate", "Value", "Discount 2 - Reel", "Value", "Discount 3 - Consumer", "Value",
//					"Discount 4 - CD", "Value", "Discount 5 - Special", "Value", "Discount 6 - Additional", "Value",
//					"Discount 7 - Others", "Value", "Freight Ledger", "Value", "Insurance Ledger", "Value", "TCS",
//					"Value", "CGST L.name", "CGST", "SGST L.name", "SGST", "IGST L.name", "IGST", "Rounding Off",
//					"Net Amount" };
//			int rowNum = 0;
//			Row rowHeader = sheet.createRow(rowNum++);
//			for (int i = 0; i < headers.length; i++) {
//				Cell cell = rowHeader.createCell(i);
//				cell.setCellValue(headers[i]);
//				cell.setCellStyle(headerStyle);
//				sheet.autoSizeColumn(i);
//			}
//
//			// Discount column mapping (priority order)
//			Map<List<String>, DiscountColumn> discountColumnMap = new LinkedHashMap<>();
//
//			discountColumnMap.put(Arrays.asList("additional", "trade"), new DiscountColumn(36, 37, "Trade Discount"));
//			discountColumnMap.put(Arrays.asList("special"), new DiscountColumn(34, 35, "Special discount"));
//			discountColumnMap.put(Arrays.asList("rebate"), new DiscountColumn(26, 27, "Rebate"));
//			discountColumnMap.put(Arrays.asList("reel"), new DiscountColumn(28, 29, "Reel Discount On Sales"));
//			discountColumnMap.put(Arrays.asList("consumer"),
//					new DiscountColumn(30, 31, "Consumer Scheme Discount Sales"));
//
//			// Others column
//			DiscountColumn othersColumn = new DiscountColumn(38, 39, "Dealer Discount On Sales");
//
//			Set<String> uniqueInvoiceNos = new HashSet<String>();
//
//			if (invoiceOrderIds != null && invoiceOrderIds.size() > 0) {
//				List<InvoiceDetail> invoiceDetails = invoiceDetailsRepo
//						.findByInvoiceHdr_InvoiceIdInOrderByInvoiceHdr_InvoiceIdAsc(new HashSet<>(invoiceOrderIds));
//
//				// Build map of last invoiceItemId per invoiceId
//				Map<Long, Long> lastItemIdPerInvoice = new LinkedHashMap<>();
//				for (InvoiceDetail invoiceDetail : invoiceDetails) {
//					lastItemIdPerInvoice.put(invoiceDetail.getInvoiceHdr().getInvoiceId(),
//							invoiceDetail.getInvoiceItemId());
//				}
//
//				for (InvoiceDetail invoiceDetail : invoiceDetails) {
//					Row row = sheet.createRow(rowNum++);
//
//					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();
//
//					String invoiceNo = invoiceDetail.getInvoiceHdr().getInvoiceNo();
//					setCellValue(row, 0, invoiceNo);
//					setCellValueForDate(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
//							dateTimeCellStyle);
//					boolean isFirstRowForInvoice = uniqueInvoiceNos.add(invoiceNo);
//					if (isFirstRowForInvoice) {
//						String voucherType = (invoiceDetail.getInvoiceHdr().getVoucherMaster() != null
//								&& invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType()
//										: invoiceDetail.getInvoiceHdr().getSalesLedger();
//						setCellValue(row, 2, voucherType); // Voucher Type
//						setCellValue(row, 3, invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSalesLedgerName()); // Sales
//																															// Ledger
//
//						if (invoiceDetail.getInvoiceHdr().getCloneInvoiceId() != null
//								&& invoiceDetail.getInvoiceHdr().getCloneInvoiceId() > 0) {
//							setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//							setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
//							setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//							setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
////							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getDeliveryAddress());
//							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerAddress());
//							setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//
//						} else {
////							String deliveryAdd1 = invoiceDetail.getInvoiceHdr().getDeliveryAddress1();
//							String deliveryAdd = invoiceDetail.getInvoiceHdr().getDeliveryAddress();
//							if ("Self".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillTo())) {
//								if (invoiceDetail.getInvoiceHdr().getTallyName() != null
//										&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
//									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getTallyName());
//								} else
//									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr()); // Bill To
//								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
//									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
//								} else {
//									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
//										setCellValue(row, 7,
//												invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//									} else {
//										setCellValue(row, 7, "");
//									}
//								}
//
//								setCellValue(row, 8, deliveryAdd); // Ship To
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
//								} else
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//							} else {
//								setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
//								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
//									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
//								} else {
//									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
//										if (invoiceDetail.getInvoiceHdr().getTallyName() != null
//												&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
//											setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getTallyName());
//										} else
//											setCellValue(row, 7,
//													invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//									} else {
//										setCellValue(row, 7, "");
//									}
//								}
//								setCellValue(row, 8, deliveryAdd);
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
//								} else
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//							}
//
//						}
//						if (invoiceDetail.getInvoiceHdr().getCompanyId() == 2) {
//							// Terms Of Delivery
//							List<InvoiceHdr> invoiceHdrs = invoiceHdrRepo
//									.findByCloneInvoiceIdAndStatusId(invoiceDetail.getInvoiceHdr().getInvoiceId(), 40L);
//							StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
//							if (!invoiceHdrs.isEmpty()) {
//								dispatchFrom.append("GSTIN : ")
//										.append(invoiceHdrs.get(0).getCompany().getGst() == null ? ""
//												: invoiceHdrs.get(0).getCompany().getGst())
//										.append("\n").append(invoiceHdrs.get(0).getCompany().getCompanyName())
//										.append("\n").append(invoiceHdrs.get(0).getCompanyLocation());
//							}
//							setCellValue(row, 17, dispatchFrom);
//						} else {
//							setCellValue(row, 17, invoiceDetail.getInvoiceHdr().getTermsOfDelivery());
//						}
//
//						setCellValue(row, 10, invoiceDetail.getInvoiceHdr().getDeliveryNoteNo());
//						setCellValueForDate(row, 11, invoiceDetail.getInvoiceHdr().getDeliveryNoteDate(), dateCellStyle,
//								dateTimeCellStyle);
//						setCellValue(row, 14, invoiceDetail.getInvoiceHdr().getVehicleNo());
//						setCellValue(row, 16, invoiceDetail.getInvoiceHdr().getPaymentTerms());
//						setCellValue(row, 25,
//								invoiceDetail.getInvoiceHdr().getFscCertificateNo().equals("Yes")
//										? fscDetails.replace(",", "")
//										: "");
//
//						String unit = (invoiceDetail.getUnit() == null || invoiceDetail.getUnit().trim().isEmpty())
//								? invoiceDetail.getInvoiceHdr().getUnit()
//								: invoiceDetail.getUnit();
//						if ("PM 1".equalsIgnoreCase(unit) || "PM 3".equalsIgnoreCase(unit)) {
//							setCellValue(row, 40, "Lorry Freight - Received");
//						} else
//
//							setCellValue(row, 40, "Lorry Freight - Outward");
//						BigDecimal freight = invoiceDetail.getInvoiceHdr().getFreightAmount() == null ? BigDecimal.ZERO
//								: invoiceDetail.getInvoiceHdr().getFreightAmount();
//						freight = freight.setScale(2, RoundingMode.HALF_UP);
//						setCellValueForNumber(row, 41, freight, decimalStyle, productCategoryId);
//
//						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//							setCellValue(row, 42, "");
//							setCellValueForNumber(row, 43, BigDecimal.ZERO, decimalStyle, productCategoryId);
//
//						} else {
//							BigDecimal insuranceAmt = invoiceDetail.getInvoiceHdr().getInsuranceAmount() == null
//									? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getInsuranceAmount();
//							setCellValue(row, 42, "Insurance " + insuranceAmt.doubleValue() + " %");
//
//							BigDecimal totalAmt = BigDecimal.valueOf(invoiceDetail.getInvoiceHdr().getInvoiceDetails()
//									.stream().map(InvoiceDetail::getTotalAmt).reduce(0.0, Double::sum));
//
//							BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
//							setCellValueForNumber(row, 43, insuranceValue.setScale(2, RoundingMode.DOWN), decimalStyle,
//									productCategoryId);
//						}
//
//						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//							BigDecimal tcsPer = invoiceDetail.getInvoiceHdr().getTcsPercentage() == null
//									? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getTcsPercentage();
//							setCellValue(row, 44, "TCS- " + tcsPer.doubleValue() + " %");
//
//							BigDecimal tcs = invoiceDetail.getInvoiceHdr().getTcs() == null ? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getTcs();
//
//							setCellValueForNumber(row, 45, tcs.setScale(2, RoundingMode.DOWN), decimalStyle,
//									productCategoryId);
//						} else {
//							setCellValue(row, 44, "");
//							setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						}
//
//						String cgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getCgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getCgstLedgerName()
//										: "";
//						setCellValue(row, 46, cgstLedgerName);
//						setCellValueForNumber(row, 47, scale2(invoiceDetail.getInvoiceHdr().getCgst()), decimalStyle,
//								productCategoryId);
//
//						String sgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getSgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSgstLedgerName()
//										: "";
//						setCellValue(row, 48, sgstLedgerName);
//						setCellValueForNumber(row, 49, scale2(invoiceDetail.getInvoiceHdr().getSgst()), decimalStyle,
//								productCategoryId);
//
//						String igstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getIgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getIgstLedgerName()
//										: "";
//						setCellValue(row, 50, igstLedgerName);
//						setCellValueForNumber(row, 51, scale2(invoiceDetail.getInvoiceHdr().getIgst()), decimalStyle,
//								productCategoryId);
//						BigDecimal roundedOff = BigDecimal.ZERO;
//						// Set values
//						setCellValueForNumber(row, 52, roundedOff, decimalStyle, productCategoryId);
//
//						setCellValueForNumber(row, 53, scale2(invoiceDetail.getInvoiceHdr().getNetAmt()), decimalStyle,
//								productCategoryId);
//
//						BigDecimal cdAmount = invoiceDetail.getInvoiceHdr().getCashDiscount();
//						Double cdPercentage = invoiceDetail.getInvoiceHdr().getCashDiscountPercentage();
//
//						if (cdPercentage != null && cdPercentage > 0 && cdAmount != null
//								&& cdAmount.compareTo(BigDecimal.ZERO) > 0) {
//
//							cdAmount = cdAmount.setScale(2, RoundingMode.HALF_UP);
//
//							setCellValue(row, 32, "Cash Discount On Sales");
//							setCellValueForNumber(row, 33, cdAmount, decimalStyle, productCategoryId);
//						}
//
//					} else {
//						setCellValue(row, 2, "");
//						setCellValue(row, 3, "");
//						setCellValue(row, 4, "");
//						setCellValue(row, 5, "");
//						setCellValue(row, 6, "");
//						setCellValue(row, 7, "");
//						setCellValue(row, 8, "");
//						setCellValue(row, 9, "");
//						setCellValue(row, 10, "");
//						setCellValue(row, 11, "");
//						setCellValue(row, 14, "");
//						setCellValue(row, 16, "");
//						setCellValue(row, 17, "");
//						setCellValue(row, 25, "");
//						setCellValue(row, 40, "");
//						setCellValue(row, 41, "");
//						setCellValue(row, 42, "");
//						setCellValue(row, 43, "");
//
//						setCellValue(row, 44, "");
//						setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
//
//						// Comment this
//						setCellValue(row, 46, "");
//						setCellValueForNumber(row, 47, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValue(row, 48, "");
//						setCellValueForNumber(row, 49, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValue(row, 50, "");
//						setCellValueForNumber(row, 51, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValueForNumber(row, 52, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValueForNumber(row, 53, BigDecimal.ZERO, decimalStyle, productCategoryId);
//					}
//
//					setCellValue(row, 12, invoiceDetail.getPoNumber()); // changed -> order id
//					setCellValueForDate(row, 13, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
//					setCellValue(row, 15, "");
//
//					StringBuilder desc = new StringBuilder();
//					StringBuilder itemName = new StringBuilder();
//
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//						desc.append(invoiceDetail.getProductQuality());
//						itemName.append(invoiceDetail.getProductQuality());
//					} else {
//						String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
//								? invoiceDetail.getUom().toUpperCase()
//								: "CM";
//						BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
//								invoiceDetail.getInvoiceHdr().getProductCategoryId());
//						BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
//								invoiceDetail.getInvoiceHdr().getProductCategoryId());
//
//						// Set the Product Name
//						BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
//						gsm = new BigDecimal(gsm.toPlainString());
//						// -----------------------------------------------------------------------------
//						itemName.append(invoiceDetail.getProduct().getQuality()).append(" ");
//						itemName.append(gsm).append(" GSM ");
//						if (invoiceDetail.getSizeB() != null
//								&& invoiceDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
//							desc.append(sizeA).append("X").append(sizeB).append(" ")
//									.append(invoiceDetail.getReamWeight()).append("X")
//									.append(invoiceDetail.getNoOfReams()).append(" ");
//							if (invoiceDetail.getLotNo() != null) {
//								desc.append(invoiceDetail.getLotNo()).append(" ");
//							}
//							desc.append("NO OF BNDL-").append(invoiceDetail.getNoOfBundles());
//							if (invoiceDetail.getAdditionalNoOfReams() != null
//									&& (invoiceDetail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
//								desc.append("+1X").append(invoiceDetail.getAdditionalNoOfReams());
//							}
//						} else {
//							desc.append("SIZE ").append(sizeA).append(uom).append(" ").append("TOTAL REELs: ")
//									.append(invoiceDetail.getNoOfreels()).append(" NOS");
//						}
//
//					}
//					Long lastItemId = lastItemIdPerInvoice.get(invoiceDetail.getInvoiceHdr().getInvoiceId());
//					boolean isLastLine = invoiceDetail.getInvoiceItemId().equals(lastItemId);
//					if (isLastLine && invoiceDetail.getInvoiceHdr().getInsurance() != null
//							&& invoiceDetail.getInvoiceHdr().getInsurance().equals("No")
//							&& invoiceDetail.getInvoiceHdr().getInsuranceNo() != null
//							&& !invoiceDetail.getInvoiceHdr().getInsuranceNo().isEmpty()) {
//						desc.append(" Insurance No : ").append(invoiceDetail.getInvoiceHdr().getInsuranceNo());
//					}
//					setCellValue(row, 18, itemName.toString());
//					setCellValue(row, 19, desc.toString());
//
//					setCellValue(row, 20, invoiceDetail.getHsncode());
//if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
//		|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//	setCellValue(row, 21, "Kgs");
//} else
//					setCellValue(row, 21,
//							(invoiceDetail.getUom() == null || invoiceDetail.getUom().isEmpty()
//									|| "CM".equalsIgnoreCase(invoiceDetail.getUom())
//									|| "Inches".equalsIgnoreCase(invoiceDetail.getUom())) ? "Kgs"
//											: invoiceDetail.getUom());
//
//					BigDecimal qty = BigDecimal.ZERO;
//					BigDecimal stdPrice = BigDecimal.ZERO;
//
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
//		|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//	qty = invoiceDetail.getQuantity() != null
//			? invoiceDetail.getQuantity().multiply(BigDecimal.valueOf(1000))
//			: BigDecimal.ZERO;
//} else
//						qty = invoiceDetail.getQuantity() != null ? invoiceDetail.getQuantity() : BigDecimal.ZERO;
//						stdPrice = invoiceDetail.getStdPrice() != null ? BigDecimal.valueOf(invoiceDetail.getStdPrice())
//								: BigDecimal.ZERO;
//					} else {
//						qty = (invoiceDetail.getModeOfPacking() == null
//								|| invoiceDetail.getModeOfPacking().trim().isEmpty()
//								|| invoiceDetail.getModeOfPacking().equalsIgnoreCase("Reel"))
//										? (invoiceDetail.getReelWeight() != null ? invoiceDetail.getReelWeight()
//												: BigDecimal.ZERO)
//										: (invoiceDetail.getLoadedWeight() != null ? invoiceDetail.getLoadedWeight()
//												: BigDecimal.ZERO);
//
//						stdPrice = invoiceDetail.getStdPrice() != null
//								? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(BigDecimal.valueOf(1000))
//								: BigDecimal.ZERO;
//					}
//
//					// ? Apply 2 decimal rounding
//					qty = qty.setScale(2, RoundingMode.HALF_UP);
//					stdPrice = stdPrice.setScale(2, RoundingMode.HALF_UP);
//
//					// ? Total calculation with rounding
//					BigDecimal total = qty.multiply(stdPrice).setScale(2, RoundingMode.HALF_UP);
//
//					// ? Set values
//					setCellValueForNumber(row, 22, qty, decimalStyle, productCategoryId);
//					setCellValueForNumber(row, 23, stdPrice.doubleValue(), decimalStyle, productCategoryId);
//					setCellValueForNumber(row, 24, total.doubleValue(), decimalStyle, productCategoryId);
//
//					// Fetch discounts
//					List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo
//							.findByInvoiceItemId(invoiceDetail.getInvoiceItemId());
//
//					// ?? Accumulator for Others
//					BigDecimal othersTotal = BigDecimal.ZERO;
//					StringBuilder othersNames = new StringBuilder();
//
//					for (InvoiceDiscount discount : invoiceDiscounts) {
//
//						String discountName = discount.getDiscountName();
//						Double discountAmount = discount.getDiscountAmount();
//
//						BigDecimal discountValue = discountAmount != null
//								? BigDecimal.valueOf(discountAmount).setScale(2, RoundingMode.HALF_UP)
//								: BigDecimal.ZERO;
//						String discountNameLower = discountName.toLowerCase();
//
//						boolean matched = false;
//
//						for (Map.Entry<List<String>, DiscountColumn> entry : discountColumnMap.entrySet()) {
//
//							DiscountColumn column = entry.getValue();
//
//							for (String key : entry.getKey()) {
//
//								if (discountNameLower.contains(key)) {
//
////									setCellValue(row, column.getNameCol(), discountName);
////									setCellValue(row, column.getNameCol(), column.getDiscountName());
//									String finalName = column.getDiscountName();
//
//									if (discountNameLower.contains("additional")) {
//										finalName = "Additional Special Discount";
//									} else if (discountNameLower.contains("trade")) {
//										finalName = "Trade Discount";
//									}
//
//									setCellValue(row, column.getNameCol(), finalName);
//									setCellValueForNumber(row, column.getValueCol(), discountValue.doubleValue(),
//											decimalStyle, productCategoryId);
//
//									matched = true;
//									break;
//								}
//							}
//
//							if (matched) {
//								break;
//							}
//						}
//
////						// fallback ? Others column
////						if (!matched) {
////							setCellValue(row, othersColumn.getNameCol(), discountName);
////							setCellValueForNumber(row, othersColumn.getValueCol(), discountAmount, decimalStyle,
////									productCategoryId);
////						}
//						// ? Collect unmatched discounts
//						if (!matched) {
//							othersTotal = othersTotal.add(discountValue);
//
//							if (othersNames.length() > 0) {
//								othersNames.append(", ");
//							}
//							othersNames.append(discountName);
//						}
//					}
//					// ? Set Others column ONCE
//					if (othersTotal.compareTo(BigDecimal.ZERO) > 0) {
////						setCellValue(row, othersColumn.getNameCol(), othersNames.toString());
//						setCellValue(row, othersColumn.getNameCol(), "Dealer Discount On Sales");
//
//						setCellValueForNumber(row, othersColumn.getValueCol(), othersTotal.doubleValue(), decimalStyle,
//								productCategoryId);
//					}
//
//				}
//			}
//
//			for (int i = 0; i < headers.length; i++) {
//				sheet.autoSizeColumn(i);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return outputstream -> {
//			try {
//				book.write(outputstream);
//			} catch (Exception e) {
//				e.printStackTrace();
//			} finally {
//				book.close();
//			}
//		};
//	}
//
//	public StreamingResponseBody writeExcelWithUnit(InvoiceHdr invoiceHdr) {
//
//		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails();
//		List<Long> invoiceOrderIds = new ArrayList<Long>();
//		if (invoiceHdr.getFromDate() != null || invoiceHdr.getDealerDirectCustomer() != null
//				|| (invoiceHdr.getStatusId() != null && invoiceHdr.getStatusId() > 0)) {
//			invoiceOrderIds = searchInvoice(invoiceHdr).stream().map(item -> item.getInvoiceId())
//					.collect(Collectors.toList());
//		} else {
//			invoiceOrderIds = invoiceHdrRepo.findByStatusIdNotOrderByInvoiceDateDesc(50l).stream()
//					.map(item -> item.getInvoiceId()).collect(Collectors.toList());
//		}
//		Workbook book = new XSSFWorkbook();
//		CellStyle headerStyle = createHeaderStyle(book);
//
//		// ? Decimal style (IMPORTANT)
//		CellStyle decimalStyle = book.createCellStyle();
//		decimalStyle.setDataFormat(book.createDataFormat().getFormat("0.00"));
//
//		CellStyle wrapStyle = book.createCellStyle();
//		wrapStyle.setWrapText(true);
//
//		CreationHelper creationHelper = book.getCreationHelper();
//		// Date only
//		CellStyle dateCellStyle = book.createCellStyle();
//		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));
//
//		// Date + Time (12-hour format)
//		CellStyle dateTimeCellStyle = book.createCellStyle();
//		dateTimeCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy hh:mm AM/PM"));
//
//		try {
//			Sheet sheet = book.createSheet("Invoice");
//			String[] headers = { "Invoice No", "Invoice Date", "Voucher Type", "Sales Ledger", "Customer Name",
//					"Customer Address", "Customer GST", "Consignee", "Consignee Address", "Consignee GST",
//					"Delivery Note No.", "Delivery Note Date", "Buyer's Order No", "Buyer's Order Date",
//					"Despatched Through", "Other Reference", "Terms Of Payment", "Terms Of Delivery", "Item Name",
//					"Description Of goods", "HSN/SAC", "UOM", "Quantity", "Rate Per UOM", "Amount", "FSC is Applicable",
//					"Discount 1 - Rebate", "Value", "Discount 2 - Reel", "Value", "Discount 3 - Consumer", "Value",
//					"Discount 4 - CD", "Value", "Discount 5 - Special", "Value", "Discount 6 - Additional", "Value",
//					"Discount 7 - Others", "Value", "Freight Ledger", "Value", "Insurance Ledger", "Value", "TCS",
//					"Value", "CGST L.name", "CGST", "SGST L.name", "SGST", "IGST L.name", "IGST", "Rounding Off",
//					"Net Amount", "Unit" };
//			int rowNum = 0;
//			Row rowHeader = sheet.createRow(rowNum++);
//			for (int i = 0; i < headers.length; i++) {
//				Cell cell = rowHeader.createCell(i);
//				cell.setCellValue(headers[i]);
//				cell.setCellStyle(headerStyle);
//				sheet.autoSizeColumn(i);
//			}
//
//			// Discount column mapping (priority order)
//			Map<List<String>, DiscountColumn> discountColumnMap = new LinkedHashMap<>();
//
//			discountColumnMap.put(Arrays.asList("additional", "trade"), new DiscountColumn(36, 37, "Trade Discount"));
//			discountColumnMap.put(Arrays.asList("special"), new DiscountColumn(34, 35, "Special discount"));
//			discountColumnMap.put(Arrays.asList("rebate"), new DiscountColumn(26, 27, "Rebate"));
//			discountColumnMap.put(Arrays.asList("reel"), new DiscountColumn(28, 29, "Reel Discount On Sales"));
//			discountColumnMap.put(Arrays.asList("consumer"),
//					new DiscountColumn(30, 31, "Consumer Scheme Discount Sales"));
//
//			// Others column
//			DiscountColumn othersColumn = new DiscountColumn(38, 39, "Dealer Discount On Sales");
//
//			Set<String> uniqueInvoiceNos = new HashSet<String>();
//
//			if (invoiceOrderIds != null && invoiceOrderIds.size() > 0) {
//				List<InvoiceDetail> invoiceDetails = invoiceDetailsRepo
//						.findByInvoiceHdr_InvoiceIdInOrderByInvoiceHdr_InvoiceIdAsc(new HashSet<>(invoiceOrderIds));
//
//				// Build map of last invoiceItemId per invoiceId
//				Map<Long, Long> lastItemIdPerInvoice = new LinkedHashMap<>();
//				for (InvoiceDetail invoiceDetail : invoiceDetails) {
//					lastItemIdPerInvoice.put(invoiceDetail.getInvoiceHdr().getInvoiceId(),
//							invoiceDetail.getInvoiceItemId());
//				}
//
//				for (InvoiceDetail invoiceDetail : invoiceDetails) {
//					Row row = sheet.createRow(rowNum++);
//
//					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();
//
//					String invoiceNo = invoiceDetail.getInvoiceHdr().getInvoiceNo();
//					setCellValue(row, 0, invoiceNo);
//					setCellValueForDate(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
//							dateTimeCellStyle);
//					boolean isFirstRowForInvoice = uniqueInvoiceNos.add(invoiceNo);
//					if (isFirstRowForInvoice) {
//						String voucherType = (invoiceDetail.getInvoiceHdr().getVoucherMaster() != null
//								&& invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType()
//										: invoiceDetail.getInvoiceHdr().getSalesLedger();
//						setCellValue(row, 2, voucherType); // Voucher Type
//						setCellValue(row, 3, invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSalesLedgerName()); // Sales
//																															// Ledger
//
//						if (invoiceDetail.getInvoiceHdr().getCloneInvoiceId() != null
//								&& invoiceDetail.getInvoiceHdr().getCloneInvoiceId() > 0) {
//							setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//							setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
//							setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//							setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
////							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getDeliveryAddress());
//							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerAddress());
//							setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//
//						} else {
////							String deliveryAdd1 = invoiceDetail.getInvoiceHdr().getDeliveryAddress1();
//							String deliveryAdd = invoiceDetail.getInvoiceHdr().getDeliveryAddress();
//							if ("Self".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillTo())) {
//								if (invoiceDetail.getInvoiceHdr().getTallyName() != null
//										&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
//									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getTallyName());
//								} else
//									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr()); // Bill To
//								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
//									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
//								} else {
//									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
//										setCellValue(row, 7,
//												invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//									} else {
//										setCellValue(row, 7, "");
//									}
//								}
//
//								setCellValue(row, 8, deliveryAdd); // Ship To
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
//								} else
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//							} else {
//								setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
//								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
//									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
//								} else {
//									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
//										if (invoiceDetail.getInvoiceHdr().getTallyName() != null
//												&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
//											setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getTallyName());
//										} else
//											setCellValue(row, 7,
//													invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//									} else {
//										setCellValue(row, 7, "");
//									}
//								}
//								setCellValue(row, 8, deliveryAdd);
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
//								} else
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//							}
//
//						}
//						if (invoiceDetail.getInvoiceHdr().getCompanyId() == 2) {
//							// Terms Of Delivery
//							List<InvoiceHdr> invoiceHdrs = invoiceHdrRepo
//									.findByCloneInvoiceIdAndStatusId(invoiceDetail.getInvoiceHdr().getInvoiceId(), 40L);
//							StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
//							if (!invoiceHdrs.isEmpty()) {
//								dispatchFrom.append("GSTIN : ")
//										.append(invoiceHdrs.get(0).getCompany().getGst() == null ? ""
//												: invoiceHdrs.get(0).getCompany().getGst())
//										.append("\n").append(invoiceHdrs.get(0).getCompany().getCompanyName())
//										.append("\n").append(invoiceHdrs.get(0).getCompanyLocation());
//							}
//							setCellValue(row, 17, dispatchFrom);
//						} else {
//							setCellValue(row, 17, invoiceDetail.getInvoiceHdr().getTermsOfDelivery());
//						}
//
//						setCellValue(row, 10, invoiceDetail.getInvoiceHdr().getDeliveryNoteNo());
//						setCellValueForDate(row, 11, invoiceDetail.getInvoiceHdr().getDeliveryNoteDate(), dateCellStyle,
//								dateTimeCellStyle);
//						setCellValue(row, 14, invoiceDetail.getInvoiceHdr().getVehicleNo());
//						setCellValue(row, 16, invoiceDetail.getInvoiceHdr().getPaymentTerms());
//						setCellValue(row, 25,
//								invoiceDetail.getInvoiceHdr().getFscCertificateNo().equals("Yes")
//										? fscDetails.replace(",", "")
//										: "");
//						String unit = (invoiceDetail.getUnit() == null || invoiceDetail.getUnit().trim().isEmpty())
//								? invoiceDetail.getInvoiceHdr().getUnit()
//								: invoiceDetail.getUnit();
//						if ("PM 1".equalsIgnoreCase(unit) || "PM 3".equalsIgnoreCase(unit)) {
//							setCellValue(row, 40, "Lorry Freight - Received");
//						} else
//
//							setCellValue(row, 40, "Lorry Freight - Outward");
//
//						BigDecimal freight = invoiceDetail.getInvoiceHdr().getFreightAmount() == null ? BigDecimal.ZERO
//								: invoiceDetail.getInvoiceHdr().getFreightAmount();
//						freight = freight.setScale(2, RoundingMode.HALF_UP);
//						setCellValueForNumber(row, 41, freight, decimalStyle, productCategoryId);
//
//						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//							setCellValue(row, 42, "");
//							setCellValueForNumber(row, 43, BigDecimal.ZERO, decimalStyle, productCategoryId);
//
//						} else {
//							BigDecimal insuranceAmt = invoiceDetail.getInvoiceHdr().getInsuranceAmount() == null
//									? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getInsuranceAmount();
//							setCellValue(row, 42, "Insurance " + insuranceAmt.doubleValue() + " %");
//
//							BigDecimal totalAmt = BigDecimal.valueOf(invoiceDetail.getInvoiceHdr().getInvoiceDetails()
//									.stream().map(InvoiceDetail::getTotalAmt).reduce(0.0, Double::sum));
//
//							BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
//							setCellValueForNumber(row, 43, insuranceValue.setScale(2, RoundingMode.DOWN), decimalStyle,
//									productCategoryId);
//						}
//
//						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//							BigDecimal tcsPer = invoiceDetail.getInvoiceHdr().getTcsPercentage() == null
//									? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getTcsPercentage();
//							setCellValue(row, 44, "TCS- " + tcsPer.doubleValue() + " %");
//
//							BigDecimal tcs = invoiceDetail.getInvoiceHdr().getTcs() == null ? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getTcs();
//
//							setCellValueForNumber(row, 45, tcs.setScale(2, RoundingMode.DOWN), decimalStyle,
//									productCategoryId);
//						} else {
//							setCellValue(row, 44, "");
//							setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						}
//
//						String cgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getCgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getCgstLedgerName()
//										: "";
//						setCellValue(row, 46, cgstLedgerName);
//						setCellValueForNumber(row, 47, scale2(invoiceDetail.getInvoiceHdr().getCgst()), decimalStyle,
//								productCategoryId);
//
//						String sgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getSgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSgstLedgerName()
//										: "";
//						setCellValue(row, 48, sgstLedgerName);
//						setCellValueForNumber(row, 49, scale2(invoiceDetail.getInvoiceHdr().getSgst()), decimalStyle,
//								productCategoryId);
//
//						String igstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getIgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getIgstLedgerName()
//										: "";
//						setCellValue(row, 50, igstLedgerName);
//						setCellValueForNumber(row, 51, scale2(invoiceDetail.getInvoiceHdr().getIgst()), decimalStyle,
//								productCategoryId);
//						BigDecimal roundedOff = BigDecimal.ZERO;
//						// Set values
//						setCellValueForNumber(row, 52, roundedOff, decimalStyle, productCategoryId);
//
//						setCellValueForNumber(row, 53, scale2(invoiceDetail.getInvoiceHdr().getNetAmt()), decimalStyle,
//								productCategoryId);
//
//						BigDecimal cdAmount = invoiceDetail.getInvoiceHdr().getCashDiscount();
//						Double cdPercentage = invoiceDetail.getInvoiceHdr().getCashDiscountPercentage();
//
//						if (cdPercentage != null && cdPercentage > 0 && cdAmount != null
//								&& cdAmount.compareTo(BigDecimal.ZERO) > 0) {
//
//							cdAmount = cdAmount.setScale(2, RoundingMode.HALF_UP);
//
//							setCellValue(row, 32, "Cash Discount On Sales");
//							setCellValueForNumber(row, 33, cdAmount, decimalStyle, productCategoryId);
//						}
//
//					} else {
//						setCellValue(row, 2, "");
//						setCellValue(row, 3, "");
//						setCellValue(row, 4, "");
//						setCellValue(row, 5, "");
//						setCellValue(row, 6, "");
//						setCellValue(row, 7, "");
//						setCellValue(row, 8, "");
//						setCellValue(row, 9, "");
//						setCellValue(row, 10, "");
//						setCellValue(row, 11, "");
//						setCellValue(row, 14, "");
//						setCellValue(row, 16, "");
//						setCellValue(row, 17, "");
//						setCellValue(row, 25, "");
//						setCellValue(row, 40, "");
//						setCellValue(row, 41, "");
//						setCellValue(row, 42, "");
//						setCellValue(row, 43, "");
//
//						setCellValue(row, 44, "");
//						setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
//
//						// Comment this
//						setCellValue(row, 46, "");
//						setCellValueForNumber(row, 47, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValue(row, 48, "");
//						setCellValueForNumber(row, 49, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValue(row, 50, "");
//						setCellValueForNumber(row, 51, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValueForNumber(row, 52, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValueForNumber(row, 53, BigDecimal.ZERO, decimalStyle, productCategoryId);
//					}
//
//					setCellValue(row, 12, invoiceDetail.getPoNumber()); // changed -> order id
//					setCellValueForDate(row, 13, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
//					setCellValue(row, 15, "");
//					setCellValue(row, 54, invoiceDetail.getUnit());
//
//					StringBuilder desc = new StringBuilder();
//					StringBuilder itemName = new StringBuilder();
//
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//						desc.append(invoiceDetail.getProductQuality());
//						itemName.append(invoiceDetail.getProductQuality());
//					} else {
//						String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
//								? invoiceDetail.getUom().toUpperCase()
//								: "CM";
//						BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
//								invoiceDetail.getInvoiceHdr().getProductCategoryId());
//						BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
//								invoiceDetail.getInvoiceHdr().getProductCategoryId());
//
//						// Set the Product Name
//						BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
//						gsm = new BigDecimal(gsm.toPlainString());
//						// -----------------------------------------------------------------------------
//						itemName.append(invoiceDetail.getProduct().getQuality()).append(" ");
//						itemName.append(gsm).append(" GSM ");
//						if (invoiceDetail.getSizeB() != null
//								&& invoiceDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
//							desc.append(sizeA).append("X").append(sizeB).append(" ")
//									.append(invoiceDetail.getReamWeight()).append("X")
//									.append(invoiceDetail.getNoOfReams()).append(" ");
//							if (invoiceDetail.getLotNo() != null) {
//								desc.append(invoiceDetail.getLotNo()).append(" ");
//							}
//							desc.append("NO OF BNDL-").append(invoiceDetail.getNoOfBundles());
//							if (invoiceDetail.getAdditionalNoOfReams() != null
//									&& (invoiceDetail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
//								desc.append("+1X").append(invoiceDetail.getAdditionalNoOfReams());
//							}
//						} else {
//							desc.append("SIZE ").append(sizeA).append(uom).append(" ").append("TOTAL REELs: ")
//									.append(invoiceDetail.getNoOfreels()).append(" NOS");
//						}
//
//					}
//					Long lastItemId = lastItemIdPerInvoice.get(invoiceDetail.getInvoiceHdr().getInvoiceId());
//					boolean isLastLine = invoiceDetail.getInvoiceItemId().equals(lastItemId);
//					if (isLastLine && invoiceDetail.getInvoiceHdr().getInsurance() != null
//							&& invoiceDetail.getInvoiceHdr().getInsurance().equals("No")
//							&& invoiceDetail.getInvoiceHdr().getInsuranceNo() != null
//							&& !invoiceDetail.getInvoiceHdr().getInsuranceNo().isEmpty()) {
//						desc.append(" Insurance No : ").append(invoiceDetail.getInvoiceHdr().getInsuranceNo());
//					}
//					setCellValue(row, 18, itemName.toString());
//					setCellValue(row, 19, desc.toString());
//
//					setCellValue(row, 20, invoiceDetail.getHsncode());
//if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
//		|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//	setCellValue(row, 21, "Kgs");
//} else
//					setCellValue(row, 21,
//							(invoiceDetail.getUom() == null || invoiceDetail.getUom().isEmpty()
//									|| "CM".equalsIgnoreCase(invoiceDetail.getUom())
//									|| "Inches".equalsIgnoreCase(invoiceDetail.getUom())) ? "Kgs"
//											: invoiceDetail.getUom());
//
//					BigDecimal qty = BigDecimal.ZERO;
//					BigDecimal stdPrice = BigDecimal.ZERO;
//
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
//		|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//	qty = invoiceDetail.getQuantity() != null
//			? invoiceDetail.getQuantity().multiply(BigDecimal.valueOf(1000))
//			: BigDecimal.ZERO;
//} else
//						qty = invoiceDetail.getQuantity() != null ? invoiceDetail.getQuantity() : BigDecimal.ZERO;
//						stdPrice = invoiceDetail.getStdPrice() != null ? BigDecimal.valueOf(invoiceDetail.getStdPrice())
//								: BigDecimal.ZERO;
//					} else {
//						qty = (invoiceDetail.getModeOfPacking() == null
//								|| invoiceDetail.getModeOfPacking().trim().isEmpty()
//								|| invoiceDetail.getModeOfPacking().equalsIgnoreCase("Reel"))
//										? (invoiceDetail.getReelWeight() != null ? invoiceDetail.getReelWeight()
//												: BigDecimal.ZERO)
//										: (invoiceDetail.getLoadedWeight() != null ? invoiceDetail.getLoadedWeight()
//												: BigDecimal.ZERO);
//
//						stdPrice = invoiceDetail.getStdPrice() != null
//								? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(BigDecimal.valueOf(1000))
//								: BigDecimal.ZERO;
//					}
//
//					// ? Apply 2 decimal rounding
//					qty = qty.setScale(2, RoundingMode.HALF_UP);
//					stdPrice = stdPrice.setScale(2, RoundingMode.HALF_UP);
//
//					// ? Total calculation with rounding
//					BigDecimal total = qty.multiply(stdPrice).setScale(2, RoundingMode.HALF_UP);
//
//					// ? Set values
//					setCellValueForNumber(row, 22, qty, decimalStyle, productCategoryId);
//					setCellValueForNumber(row, 23, stdPrice.doubleValue(), decimalStyle, productCategoryId);
//					setCellValueForNumber(row, 24, total.doubleValue(), decimalStyle, productCategoryId);
//
//					// Fetch discounts
//					List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo
//							.findByInvoiceItemId(invoiceDetail.getInvoiceItemId());
//
//					// ?? Accumulator for Others
//					BigDecimal othersTotal = BigDecimal.ZERO;
//					StringBuilder othersNames = new StringBuilder();
//
//					for (InvoiceDiscount discount : invoiceDiscounts) {
//
//						String discountName = discount.getDiscountName();
//						Double discountAmount = discount.getDiscountAmount();
//
//						BigDecimal discountValue = discountAmount != null
//								? BigDecimal.valueOf(discountAmount).setScale(2, RoundingMode.HALF_UP)
//								: BigDecimal.ZERO;
//						String discountNameLower = discountName.toLowerCase();
//
//						boolean matched = false;
//
//						for (Map.Entry<List<String>, DiscountColumn> entry : discountColumnMap.entrySet()) {
//
//							DiscountColumn column = entry.getValue();
//
//							for (String key : entry.getKey()) {
//
//								if (discountNameLower.contains(key)) {
//
////									setCellValue(row, column.getNameCol(), discountName);
////									setCellValue(row, column.getNameCol(), column.getDiscountName());
//									String finalName = column.getDiscountName();
//
//									if (discountNameLower.contains("additional")) {
//										finalName = "Additional Special Discount";
//									} else if (discountNameLower.contains("trade")) {
//										finalName = "Trade Discount";
//									}
//
//									setCellValue(row, column.getNameCol(), finalName);
//									setCellValueForNumber(row, column.getValueCol(), discountValue.doubleValue(),
//											decimalStyle, productCategoryId);
//
//									matched = true;
//									break;
//								}
//							}
//
//							if (matched) {
//								break;
//							}
//						}
//
////						// fallback ? Others column
////						if (!matched) {
////							setCellValue(row, othersColumn.getNameCol(), discountName);
////							setCellValueForNumber(row, othersColumn.getValueCol(), discountAmount, decimalStyle,
////									productCategoryId);
////						}
//						// ? Collect unmatched discounts
//						if (!matched) {
//							othersTotal = othersTotal.add(discountValue);
//
//							if (othersNames.length() > 0) {
//								othersNames.append(", ");
//							}
//							othersNames.append(discountName);
//						}
//					}
//					// ? Set Others column ONCE
//					if (othersTotal.compareTo(BigDecimal.ZERO) > 0) {
////						setCellValue(row, othersColumn.getNameCol(), othersNames.toString());
//						setCellValue(row, othersColumn.getNameCol(), "Dealer Discount On Sales");
//
//						setCellValueForNumber(row, othersColumn.getValueCol(), othersTotal.doubleValue(), decimalStyle,
//								productCategoryId);
//					}
//
//				}
//			}
//
//			for (int i = 0; i < headers.length; i++) {
//				sheet.autoSizeColumn(i);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return outputstream -> {
//			try {
//				book.write(outputstream);
//			} catch (Exception e) {
//				e.printStackTrace();
//			} finally {
//				book.close();
//			}
//		};
//
//	}
//
//	public StreamingResponseBody writeExcel(InvoiceHdr invoiceHdr) {
//
//		String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails();
//		List<Long> invoiceOrderIds = new ArrayList<Long>();
//		if (invoiceHdr.getFromDate() != null || invoiceHdr.getDealerDirectCustomer() != null
//				|| (invoiceHdr.getStatusId() != null && invoiceHdr.getStatusId() > 0)) {
//			invoiceOrderIds = searchInvoice(invoiceHdr).stream().map(item -> item.getInvoiceId())
//					.collect(Collectors.toList());
//		} else {
//			invoiceOrderIds = invoiceHdrRepo.findByStatusIdNotOrderByInvoiceDateDesc(50l).stream()
//					.map(item -> item.getInvoiceId()).collect(Collectors.toList());
//		}
//		Workbook book = new XSSFWorkbook();
//		CellStyle headerStyle = createHeaderStyle(book);
//
//		// ? Decimal style (IMPORTANT)
//		CellStyle decimalStyle = book.createCellStyle();
//		decimalStyle.setDataFormat(book.createDataFormat().getFormat("0.00"));
//
//		CellStyle wrapStyle = book.createCellStyle();
//		wrapStyle.setWrapText(true);
//
//		CreationHelper creationHelper = book.getCreationHelper();
//		// Date only
//		CellStyle dateCellStyle = book.createCellStyle();
//		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));
//
//		// Date + Time (12-hour format)
//		CellStyle dateTimeCellStyle = book.createCellStyle();
//		dateTimeCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy hh:mm AM/PM"));
//
//		try {
//			Sheet sheet = book.createSheet("Invoice");
//			String[] headers = { "Invoice No", "Invoice Date", "Voucher Type", "Sales Ledger", "Customer Name",
//					"Customer Address", "Customer GST", "Consignee", "Consignee Address", "Consignee GST",
//					"Delivery Note No.", "Delivery Note Date", "Buyer's Order No", "Buyer's Order Date",
//					"Despatched Through", "Other Reference", "Terms Of Payment", "Terms Of Delivery", "Item Name",
//					"Description Of goods", "HSN/SAC", "UOM", "Quantity", "Rate Per UOM", "Amount", "FSC is Applicable",
//					"Discount 1 - Rebate", "Value", "Discount 2 - Reel", "Value", "Discount 3 - Consumer", "Value",
//					"Discount 4 - CD", "Value", "Discount 5 - Special", "Value", "Discount 6 - Additional", "Value",
//					"Discount 7 - Others", "Value", "Freight Ledger", "Value", "Insurance Ledger", "Value", "TCS",
//					"Value", "CGST L.name", "CGST", "SGST L.name", "SGST", "IGST L.name", "IGST", "Rounding Off",
//					"Net Amount" };
//			int rowNum = 0;
//			Row rowHeader = sheet.createRow(rowNum++);
//			for (int i = 0; i < headers.length; i++) {
//				Cell cell = rowHeader.createCell(i);
//				cell.setCellValue(headers[i]);
//				cell.setCellStyle(headerStyle);
//				sheet.autoSizeColumn(i);
//			}
//
//			// Discount column mapping (priority order)
//			Map<List<String>, DiscountColumn> discountColumnMap = new LinkedHashMap<>();
//
//			discountColumnMap.put(Arrays.asList("additional", "trade"), new DiscountColumn(36, 37, "Trade Discount"));
//			discountColumnMap.put(Arrays.asList("special"), new DiscountColumn(34, 35, "Special discount"));
//			discountColumnMap.put(Arrays.asList("rebate"), new DiscountColumn(26, 27, "Rebate"));
//			discountColumnMap.put(Arrays.asList("reel"), new DiscountColumn(28, 29, "Reel Discount On Sales"));
//			discountColumnMap.put(Arrays.asList("consumer"),
//					new DiscountColumn(30, 31, "Consumer Scheme Discount Sales"));
//
//			// Others column
//			DiscountColumn othersColumn = new DiscountColumn(38, 39, "Dealer Discount On Sales");
//
//			Set<String> uniqueInvoiceNos = new HashSet<String>();
//
//			if (invoiceOrderIds != null && invoiceOrderIds.size() > 0) {
//				List<InvoiceDetail> invoiceDetails = invoiceDetailsRepo
//						.findByInvoiceHdr_InvoiceIdInOrderByInvoiceHdr_InvoiceIdAsc(new HashSet<>(invoiceOrderIds));
//
//				// Build map of last invoiceItemId per invoiceId
//				Map<Long, Long> lastItemIdPerInvoice = new LinkedHashMap<>();
//				for (InvoiceDetail invoiceDetail : invoiceDetails) {
//					lastItemIdPerInvoice.put(invoiceDetail.getInvoiceHdr().getInvoiceId(),
//							invoiceDetail.getInvoiceItemId());
//				}
//
//				for (InvoiceDetail invoiceDetail : invoiceDetails) {
//					Row row = sheet.createRow(rowNum++);
//
//					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();
//
//					String invoiceNo = invoiceDetail.getInvoiceHdr().getInvoiceNo();
//					setCellValue(row, 0, invoiceNo);
//					setCellValueForDate(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
//							dateTimeCellStyle);
//					boolean isFirstRowForInvoice = uniqueInvoiceNos.add(invoiceNo);
//					if (isFirstRowForInvoice) {
//						String voucherType = (invoiceDetail.getInvoiceHdr().getVoucherMaster() != null
//								&& invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherMaster().getVoucherType()
//										: invoiceDetail.getInvoiceHdr().getSalesLedger();
//						setCellValue(row, 2, voucherType); // Voucher Type
//						setCellValue(row, 3, invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSalesLedgerName()); // Sales
//																															// Ledger
//
//						if (invoiceDetail.getInvoiceHdr().getCloneInvoiceId() != null
//								&& invoiceDetail.getInvoiceHdr().getCloneInvoiceId() > 0) {
//							setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//							setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
//							setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//							setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
////							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getDeliveryAddress());
//							setCellValue(row, 8, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerAddress());
//							setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//
//						} else {
////							String deliveryAdd1 = invoiceDetail.getInvoiceHdr().getDeliveryAddress1();
//							String deliveryAdd = invoiceDetail.getInvoiceHdr().getDeliveryAddress();
//							if ("Self".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillTo())) {
//								if (invoiceDetail.getInvoiceHdr().getTallyName() != null
//										&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
//									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getTallyName());
//								} else
//									setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr()); // Bill To
//								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
//									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
//								} else {
//									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
//										setCellValue(row, 7,
//												invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//									} else {
//										setCellValue(row, 7, "");
//									}
//								}
//
//								setCellValue(row, 8, deliveryAdd); // Ship To
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
//								} else
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getDealers().getCustomerGst());
//							} else {
//								setCellValue(row, 4, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//								setCellValue(row, 5, invoiceDetail.getInvoiceHdr().getBillToAddr());
//								setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeName() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeName().trim().isEmpty()) {
//									setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getConsigneeName());
//								} else {
//									if (deliveryAdd.equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getBillToAddr())) {
//										if (invoiceDetail.getInvoiceHdr().getTallyName() != null
//												&& !invoiceDetail.getInvoiceHdr().getTallyName().isEmpty()) {
//											setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getTallyName());
//										} else
//											setCellValue(row, 7,
//													invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//									} else {
//										setCellValue(row, 7, "");
//									}
//								}
//								setCellValue(row, 8, deliveryAdd);
//
//								if (invoiceDetail.getInvoiceHdr().getConsigneeGstNo() != null
//										&& !invoiceDetail.getInvoiceHdr().getConsigneeGstNo().trim().isEmpty()) {
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getConsigneeGstNo());
//								} else
//									setCellValue(row, 9, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerGst());
//							}
//
//						}
//						if (invoiceDetail.getInvoiceHdr().getCompanyId() == 2) {
//							// Terms Of Delivery
//							List<InvoiceHdr> invoiceHdrs = invoiceHdrRepo
//									.findByCloneInvoiceIdAndStatusId(invoiceDetail.getInvoiceHdr().getInvoiceId(), 40L);
//							StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
//							if (!invoiceHdrs.isEmpty()) {
//								dispatchFrom.append("GSTIN : ")
//										.append(invoiceHdrs.get(0).getCompany().getGst() == null ? ""
//												: invoiceHdrs.get(0).getCompany().getGst())
//										.append("\n").append(invoiceHdrs.get(0).getCompany().getCompanyName())
//										.append("\n").append(invoiceHdrs.get(0).getCompanyLocation());
//							}
//							setCellValue(row, 17, dispatchFrom);
//						} else {
//							setCellValue(row, 17, invoiceDetail.getInvoiceHdr().getTermsOfDelivery());
//						}
//
//						setCellValue(row, 10, invoiceDetail.getInvoiceHdr().getDeliveryNoteNo());
//						setCellValueForDate(row, 11, invoiceDetail.getInvoiceHdr().getDeliveryNoteDate(), dateCellStyle,
//								dateTimeCellStyle);
//						setCellValue(row, 14, invoiceDetail.getInvoiceHdr().getVehicleNo());
//						setCellValue(row, 16, invoiceDetail.getInvoiceHdr().getPaymentTerms());
//						setCellValue(row, 25,
//								invoiceDetail.getInvoiceHdr().getFscCertificateNo().equals("Yes")
//										? fscDetails.replace(",", "")
//										: "");
//						String unit = (invoiceDetail.getUnit() == null || invoiceDetail.getUnit().trim().isEmpty())
//								? invoiceDetail.getInvoiceHdr().getUnit()
//								: invoiceDetail.getUnit();
//						if ("PM 1".equalsIgnoreCase(unit) || "PM 3".equalsIgnoreCase(unit)) {
//							setCellValue(row, 40, "Lorry Freight - Received");
//						} else
//
//							setCellValue(row, 40, "Lorry Freight - Outward");
//						BigDecimal freight = invoiceDetail.getInvoiceHdr().getFreightAmount() == null ? BigDecimal.ZERO
//								: invoiceDetail.getInvoiceHdr().getFreightAmount();
//						freight = freight.setScale(2, RoundingMode.HALF_UP);
//						setCellValueForNumber(row, 41, freight, decimalStyle, productCategoryId);
//
//						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//							setCellValue(row, 42, "");
//							setCellValueForNumber(row, 43, BigDecimal.ZERO, decimalStyle, productCategoryId);
//
//						} else {
//							BigDecimal insuranceAmt = invoiceDetail.getInvoiceHdr().getInsuranceAmount() == null
//									? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getInsuranceAmount();
//							setCellValue(row, 42, "Insurance " + insuranceAmt.doubleValue() + " %");
//
//							BigDecimal totalAmt = BigDecimal.valueOf(invoiceDetail.getInvoiceHdr().getInvoiceDetails()
//									.stream().map(InvoiceDetail::getTotalAmt).reduce(0.0, Double::sum));
//
//							BigDecimal insuranceValue = totalAmt.multiply(insuranceAmt.divide(new BigDecimal("100")));
//							setCellValueForNumber(row, 43, insuranceValue.setScale(2, RoundingMode.DOWN), decimalStyle,
//									productCategoryId);
//						}
//
//						if ("Scrape".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//							BigDecimal tcsPer = invoiceDetail.getInvoiceHdr().getTcsPercentage() == null
//									? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getTcsPercentage();
//							setCellValue(row, 44, "TCS- " + tcsPer.doubleValue() + " %");
//
//							BigDecimal tcs = invoiceDetail.getInvoiceHdr().getTcs() == null ? BigDecimal.ZERO
//									: invoiceDetail.getInvoiceHdr().getTcs();
//
//							setCellValueForNumber(row, 45, tcs.setScale(2, RoundingMode.DOWN), decimalStyle,
//									productCategoryId);
//						} else {
//							setCellValue(row, 44, "");
//							setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						}
//
//						String cgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getCgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getCgstLedgerName()
//										: "";
//						setCellValue(row, 46, cgstLedgerName);
//						setCellValueForNumber(row, 47, scale2(invoiceDetail.getInvoiceHdr().getCgst()), decimalStyle,
//								productCategoryId);
//
//						String sgstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getSgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getSgstLedgerName()
//										: "";
//						setCellValue(row, 48, sgstLedgerName);
//						setCellValueForNumber(row, 49, scale2(invoiceDetail.getInvoiceHdr().getSgst()), decimalStyle,
//								productCategoryId);
//
//						String igstLedgerName = (invoiceDetail.getInvoiceHdr().getVoucherTypeMaster()
//								.getIgstLedgerName() != null)
//										? invoiceDetail.getInvoiceHdr().getVoucherTypeMaster().getIgstLedgerName()
//										: "";
//						setCellValue(row, 50, igstLedgerName);
//						setCellValueForNumber(row, 51, scale2(invoiceDetail.getInvoiceHdr().getIgst()), decimalStyle,
//								productCategoryId);
//						BigDecimal roundedOff = BigDecimal.ZERO;
//						// Set values
//						setCellValueForNumber(row, 52, roundedOff, decimalStyle, productCategoryId);
//
//						setCellValueForNumber(row, 53, scale2(invoiceDetail.getInvoiceHdr().getNetAmt()), decimalStyle,
//								productCategoryId);
//
//						BigDecimal cdAmount = invoiceDetail.getInvoiceHdr().getCashDiscount();
//						Double cdPercentage = invoiceDetail.getInvoiceHdr().getCashDiscountPercentage();
//
//						if (cdPercentage != null && cdPercentage > 0 && cdAmount != null
//								&& cdAmount.compareTo(BigDecimal.ZERO) > 0) {
//
//							cdAmount = cdAmount.setScale(2, RoundingMode.HALF_UP);
//
//							setCellValue(row, 32, "Cash Discount On Sales");
//							setCellValueForNumber(row, 33, cdAmount, decimalStyle, productCategoryId);
//						}
//
//					} else {
//						setCellValue(row, 2, "");
//						setCellValue(row, 3, "");
//						setCellValue(row, 4, "");
//						setCellValue(row, 5, "");
//						setCellValue(row, 6, "");
//						setCellValue(row, 7, "");
//						setCellValue(row, 8, "");
//						setCellValue(row, 9, "");
//						setCellValue(row, 10, "");
//						setCellValue(row, 11, "");
//						setCellValue(row, 14, "");
//						setCellValue(row, 16, "");
//						setCellValue(row, 17, "");
//						setCellValue(row, 25, "");
//						setCellValue(row, 40, "");
//						setCellValue(row, 41, "");
//						setCellValue(row, 42, "");
//						setCellValue(row, 43, "");
//
//						setCellValue(row, 44, "");
//						setCellValueForNumber(row, 45, BigDecimal.ZERO, decimalStyle, productCategoryId);
//
//						// Comment this
//						setCellValue(row, 46, "");
//						setCellValueForNumber(row, 47, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValue(row, 48, "");
//						setCellValueForNumber(row, 49, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValue(row, 50, "");
//						setCellValueForNumber(row, 51, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValueForNumber(row, 52, BigDecimal.ZERO, decimalStyle, productCategoryId);
//						setCellValueForNumber(row, 53, BigDecimal.ZERO, decimalStyle, productCategoryId);
//					}
//
//					setCellValue(row, 12, invoiceDetail.getPoNumber()); // changed -> order id
//					setCellValueForDate(row, 13, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
//					setCellValue(row, 15, "");
//
//					StringBuilder desc = new StringBuilder();
//					StringBuilder itemName = new StringBuilder();
//
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//						desc.append(invoiceDetail.getProductQuality());
//						itemName.append(invoiceDetail.getProductQuality());
//					} else {
//						String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
//								? invoiceDetail.getUom().toUpperCase()
//								: "CM";
//						BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
//								invoiceDetail.getInvoiceHdr().getProductCategoryId());
//						BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
//								invoiceDetail.getInvoiceHdr().getProductCategoryId());
//
//						// Set the Product Name
//						BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
//						gsm = new BigDecimal(gsm.toPlainString());
//						// -----------------------------------------------------------------------------
//						itemName.append(invoiceDetail.getProduct().getQuality()).append(" ");
//						itemName.append(gsm).append(" GSM ");
//						if (invoiceDetail.getSizeB() != null
//								&& invoiceDetail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
//							desc.append(sizeA).append("X").append(sizeB).append(" ")
//									.append(invoiceDetail.getReamWeight()).append("X")
//									.append(invoiceDetail.getNoOfReams()).append(" ");
//							if (invoiceDetail.getLotNo() != null) {
//								desc.append(invoiceDetail.getLotNo()).append(" ");
//							}
//							desc.append("NO OF BNDL-").append(invoiceDetail.getNoOfBundles());
//							if (invoiceDetail.getAdditionalNoOfReams() != null
//									&& (invoiceDetail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
//								desc.append("+1X").append(invoiceDetail.getAdditionalNoOfReams());
//							}
//						} else {
//							desc.append("SIZE ").append(sizeA).append(uom).append(" ").append("TOTAL REELs: ")
//									.append(invoiceDetail.getNoOfreels()).append(" NOS");
//						}
//
//					}
//					Long lastItemId = lastItemIdPerInvoice.get(invoiceDetail.getInvoiceHdr().getInvoiceId());
//					boolean isLastLine = invoiceDetail.getInvoiceItemId().equals(lastItemId);
//					if (isLastLine && invoiceDetail.getInvoiceHdr().getInsurance() != null
//							&& invoiceDetail.getInvoiceHdr().getInsurance().equals("No")
//							&& invoiceDetail.getInvoiceHdr().getInsuranceNo() != null
//							&& !invoiceDetail.getInvoiceHdr().getInsuranceNo().isEmpty()) {
//						desc.append(" Insurance No : ").append(invoiceDetail.getInvoiceHdr().getInsuranceNo());
//					}
//					setCellValue(row, 18, itemName.toString());
//					setCellValue(row, 19, desc.toString());
//
//					setCellValue(row, 20, invoiceDetail.getHsncode());
//if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
//		|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//	setCellValue(row, 21, "Kgs");
//} else
//					setCellValue(row, 21,
//							(invoiceDetail.getUom() == null || invoiceDetail.getUom().isEmpty()
//									|| "CM".equalsIgnoreCase(invoiceDetail.getUom())
//									|| "Inches".equalsIgnoreCase(invoiceDetail.getUom())) ? "Kgs"
//											: invoiceDetail.getUom());
//
//					BigDecimal qty = BigDecimal.ZERO;
//					BigDecimal stdPrice = BigDecimal.ZERO;
//
//					if (invoiceDetail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//if ("Mix".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())
//		|| "Stock Lot".equalsIgnoreCase(invoiceDetail.getInvoiceHdr().getProductType())) {
//	qty = invoiceDetail.getQuantity() != null
//			? invoiceDetail.getQuantity().multiply(BigDecimal.valueOf(1000))
//			: BigDecimal.ZERO;
//} else
//						qty = invoiceDetail.getQuantity() != null ? invoiceDetail.getQuantity() : BigDecimal.ZERO;
//						stdPrice = invoiceDetail.getStdPrice() != null ? BigDecimal.valueOf(invoiceDetail.getStdPrice())
//								: BigDecimal.ZERO;
//					} else {
//						qty = (invoiceDetail.getModeOfPacking() == null
//								|| invoiceDetail.getModeOfPacking().trim().isEmpty()
//								|| invoiceDetail.getModeOfPacking().equalsIgnoreCase("Reel"))
//										? (invoiceDetail.getReelWeight() != null ? invoiceDetail.getReelWeight()
//												: BigDecimal.ZERO)
//										: (invoiceDetail.getLoadedWeight() != null ? invoiceDetail.getLoadedWeight()
//												: BigDecimal.ZERO);
//
//						stdPrice = invoiceDetail.getStdPrice() != null
//								? BigDecimal.valueOf(invoiceDetail.getStdPrice()).divide(BigDecimal.valueOf(1000))
//								: BigDecimal.ZERO;
//					}
//
//					// ? Apply 2 decimal rounding
//					qty = qty.setScale(2, RoundingMode.HALF_UP);
//					stdPrice = stdPrice.setScale(2, RoundingMode.HALF_UP);
//
//					// ? Total calculation with rounding
//					BigDecimal total = qty.multiply(stdPrice).setScale(2, RoundingMode.HALF_UP);
//
//					// ? Set values
//					setCellValueForNumber(row, 22, qty, decimalStyle, productCategoryId);
//					setCellValueForNumber(row, 23, stdPrice.doubleValue(), decimalStyle, productCategoryId);
//					setCellValueForNumber(row, 24, total.doubleValue(), decimalStyle, productCategoryId);
//
//					// Fetch discounts
//					List<InvoiceDiscount> invoiceDiscounts = invoiceDiscountRepo
//							.findByInvoiceItemId(invoiceDetail.getInvoiceItemId());
//
//					// ?? Accumulator for Others
//					BigDecimal othersTotal = BigDecimal.ZERO;
//					StringBuilder othersNames = new StringBuilder();
//
//					for (InvoiceDiscount discount : invoiceDiscounts) {
//
//						String discountName = discount.getDiscountName();
//						Double discountAmount = discount.getDiscountAmount();
//
//						BigDecimal discountValue = discountAmount != null
//								? BigDecimal.valueOf(discountAmount).setScale(2, RoundingMode.HALF_UP)
//								: BigDecimal.ZERO;
//						String discountNameLower = discountName.toLowerCase();
//
//						boolean matched = false;
//
//						for (Map.Entry<List<String>, DiscountColumn> entry : discountColumnMap.entrySet()) {
//
//							DiscountColumn column = entry.getValue();
//
//							for (String key : entry.getKey()) {
//
//								if (discountNameLower.contains(key)) {
//
////									setCellValue(row, column.getNameCol(), discountName);
////									setCellValue(row, column.getNameCol(), column.getDiscountName());
//									String finalName = column.getDiscountName();
//
//									if (discountNameLower.contains("additional")) {
//										finalName = "Additional Special Discount";
//									} else if (discountNameLower.contains("trade")) {
//										finalName = "Trade Discount";
//									}
//
//									setCellValue(row, column.getNameCol(), finalName);
//									setCellValueForNumber(row, column.getValueCol(), discountValue.doubleValue(),
//											decimalStyle, productCategoryId);
//
//									matched = true;
//									break;
//								}
//							}
//
//							if (matched) {
//								break;
//							}
//						}
//
////						// fallback ? Others column
////						if (!matched) {
////							setCellValue(row, othersColumn.getNameCol(), discountName);
////							setCellValueForNumber(row, othersColumn.getValueCol(), discountAmount, decimalStyle,
////									productCategoryId);
////						}
//						// ? Collect unmatched discounts
//						if (!matched) {
//							othersTotal = othersTotal.add(discountValue);
//
//							if (othersNames.length() > 0) {
//								othersNames.append(", ");
//							}
//							othersNames.append(discountName);
//						}
//					}
//					// ? Set Others column ONCE
//					if (othersTotal.compareTo(BigDecimal.ZERO) > 0) {
////						setCellValue(row, othersColumn.getNameCol(), othersNames.toString());
//						setCellValue(row, othersColumn.getNameCol(), "Dealer Discount On Sales");
//
//						setCellValueForNumber(row, othersColumn.getValueCol(), othersTotal.doubleValue(), decimalStyle,
//								productCategoryId);
//					}
//
//				}
//			}
//
//			for (int i = 0; i < headers.length; i++) {
//				sheet.autoSizeColumn(i);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return outputstream -> {
//			try {
//				book.write(outputstream);
//			} catch (Exception e) {
//				e.printStackTrace();
//			} finally {
//				book.close();
//			}
//		};
//
//	}
//
//	public List<InvoiceDiscount> getInvoiceDiscountsByInvoiceItemId(Long invoiceItemId) {
//
//		List<InvoiceDiscount> discountDetails = invoiceDiscountRepo.findByInvoiceItemId(invoiceItemId);
//
//		for (InvoiceDiscount detail : discountDetails) {
//
//			Long requestDiscountDetailId = detail.getRequestDiscountDetailId();
//
//			// If no request discount linked, skip safely
//			if (requestDiscountDetailId == null) {
//				detail.setIncludesAllGsm("No");
//				detail.setIncludesAllProducts("No");
//				continue;
//			}
//
//			// ---------- PRODUCTS ----------
//			List<RequestDiscountProduct> reqProducts = requestDiscountProductRepo
//					.findByRequestDiscountDetailId(requestDiscountDetailId);
//
//			List<LoadOptionsDto> qualityList = new ArrayList<>();
//			for (RequestDiscountProduct product : reqProducts) {
//				LoadOptionsDto dto = new LoadOptionsDto();
//				dto.setValue(product.getProductId());
//				dto.setLabel(product.getProductMaster().getQuality());
//				qualityList.add(dto);
//			}
//
//			if (!reqProducts.isEmpty()) {
//				detail.setIncludesAllGsm(reqProducts.get(0).getRequestDiscountDetail().getIncludesAllGsm());
//				detail.setIncludesAllProducts(reqProducts.get(0).getRequestDiscountDetail().getIncludesAllProducts());
//			}
//
//			// ---------- GSM ----------
//			List<String> gsmRanges = requestDiscountGsmRepo.findByRequestDiscountDetailId(requestDiscountDetailId)
//					.stream()
//					.collect(Collectors.collectingAndThen(
//							Collectors.toMap(g -> g.getGsmFrom() + "-" + g.getGsmTo(), g -> g, (g1, g2) -> g1,
//									LinkedHashMap::new),
//							m -> m.values().stream().map(g -> g.getGsmFrom() + "-" + g.getGsmTo())
//									.collect(Collectors.toList())));
//
//			detail.setQuality(qualityList);
//			detail.setGsmRanges(gsmRanges);
//		}
//
//		return discountDetails;
//	}
//
//	public List<InvoiceHdr> getLastThreeDaysData() {
//
//		LocalDate today = LocalDate.now();
//		LocalDate lastThreeDays = today.minusDays(1); // today + 1 previous days
//
//		return invoiceHdrRepo.findLastThreeDaysDataOrderByCreatedOnDesc(lastThreeDays, today.plusDays(1));
//	}
//
//	public List<LoadOptionsStringDto> getDispatchDeliveryLocation() {
//		return dispatchDeliveryAddressRepo.findAll().stream()
//				.map(item -> new LoadOptionsStringDto(item.getAddress(), item.getAddress()))
//				.collect(Collectors.toList());
//	}
//
//	public List<LoadOptionsDto> loadVoucherTypes(String unit) {
//		return voucherTypeMasterRepo.findByUnit(unit).stream().filter(item -> "ACTIVE".equals(item.getIsActive()))
//				.map(item -> new LoadOptionsDto(item.getId(), item.getVoucherType())).collect(Collectors.toList());
//	}
//
//	public List<InvoiceHdr> getLastMonthData(InvoiceHdr invoiceHdr) {
//		LocalDate today = LocalDate.now();
//		LocalDate lastMonth = today.minusMonths(1);
//		return invoiceHdrRepo.findLastOneMonthDataOrderByInvoiceDateDesc(lastMonth, today);
//	}
//
//	public StreamingResponseBody reportForCfsInvoice(CfsInvoiceHdr cfsInvoiceHdr) {
//		try {
//			Map<String, Object> parameters = new HashMap<String, Object>();
//
//			List<CfsInvoiceHdr> cfsInv = cfsInvoiceHdrRepo
//					.findByProformaInvoiceHdrId(cfsInvoiceHdr.getProformaInvoiceHdrId());
//			List<CfsInvoiceDetail> invDets = new ArrayList<CfsInvoiceDetail>();
//			if (!cfsInv.isEmpty()) {
//				invDets = cfsInvoiceDetailRepo.findByCfsInvoiceHdrId(cfsInv.get(0).getCfsInvoiceHdrId());
//			}
//
//			InvoiceCompanyMaster invoiceCompany = invoiceCompanyRepo.findById(1).get();
//
//			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//			String EIDateFormatter = cfsInvoiceHdr.getCreatedOn().toLocalDate().format(formatter);
//			String PIDateFormatter = cfsInvoiceHdr.getProformaDate().format(formatter);
//			String PODateFormatter = cfsInvoiceHdr.getPurchaseDate().format(formatter);
//
//			String path = (invoiceCompany.getImgPath() != null && !invoiceCompany.getImgPath().isEmpty())
//					? invoiceCompany.getImgPath()
//					: getClass().getResource("/images/sripathiblacklogo.png").getPath();
//
//			String isoImgPath = getClass().getResource("/images/IsoImage.jpeg").getPath();
//
//			parameters.put("logo", path);
//			parameters.put("logo1", isoImgPath);
//
//			parameters.put("companyName", invoiceCompany.getCompanyName().toUpperCase());
//			parameters.put("invoiceNoAndDate", cfsInvoiceHdr.getInvoiceNo() + " DT. " + EIDateFormatter);
//			parameters.put("invoiceDate", " DT. " + EIDateFormatter);
//			parameters.put("proformaNoAndDate", cfsInvoiceHdr.getProformaNo() + " DT. " + PIDateFormatter);
//			parameters.put("buyerOrderNoAndDate", cfsInvoiceHdr.getPurchaseDate() + " DT. " + PODateFormatter);
//			parameters.put("paymentTerms",
//					cfsInvoiceHdr.getPaymentTerms() != null ? cfsInvoiceHdr.getPaymentTerms() : "");
//			parameters.put("incoTerms", cfsInvoiceHdr.getIncoTerms() != null ? cfsInvoiceHdr.getIncoTerms() : "");
//
//			parameters.put("preCarriageBy",
//					cfsInvoiceHdr.getModeOfTransport() == null ? "" : cfsInvoiceHdr.getModeOfTransport());
//			parameters.put("despatchDocumentNo", "");
//			parameters.put("despatchThrough", "");
//			parameters.put("finalDestination",
//					cfsInvoiceHdr.getFinalDestination() != null ? cfsInvoiceHdr.getFinalDestination() : "");
//			parameters.put("countryOfFinalDestination",
//					cfsInvoiceHdr.getCountryOfFinalDestination() != null ? cfsInvoiceHdr.getCountryOfFinalDestination()
//							: "");
//			parameters.put("flightNo", "");
//			parameters.put("placeOfReceipt",
//					cfsInvoiceHdr.getPortOfLoading() == null ? "" : cfsInvoiceHdr.getPortOfLoading());
//			parameters.put("portOfLoading",
//					cfsInvoiceHdr.getPortOfLoading() != null ? cfsInvoiceHdr.getPortOfLoading() : "");
//			parameters.put("countryOfOrigin", cfsInvoiceHdr.getCountry() != null ? cfsInvoiceHdr.getCountry() : "");
//			parameters.put("portOfDischarge",
//					cfsInvoiceHdr.getPortOfDischarge() != null ? cfsInvoiceHdr.getPortOfDischarge() : "");
////			Double totalAmt = exportInvoiceHdr.getExportInvoiceDetails().stream()
////					.mapToDouble(item -> (item.getBaseGsr() == null ? 0.0 : (item.getBaseGsr().doubleValue() / 1000))
////							* (item.getInvoicedQty() == null ? 0.0 : (item.getInvoicedQty().doubleValue() * 1000)))
////					.sum();
////
////			totalAmt = Math.round(totalAmt * 100.0) / 100.0;
////
////			// Change Here
////			parameters.put("totalAmt", totalAmt);
//			BigDecimal totalAmt = invDets.stream().map(item -> {
//				BigDecimal baseGsr = item.getBaseGsr() == null ? BigDecimal.ZERO : item.getBaseGsr();
//
//				BigDecimal qty = item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity();
//
//				// (baseGsr / 1000) * (qty * 1000)
//				return baseGsr.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP)
//						.multiply(qty.multiply(BigDecimal.valueOf(1000)));
//			}).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP); // ? 2 decimal here
//
//			// convert to Double
//			Double finalTotal = totalAmt.doubleValue();
//
//			parameters.put("totalAmt", finalTotal);
//			String amountInWords = NumberToWords.convertUSD(totalAmt.longValue());
//			parameters.put("amountInWords", amountInWords);
//
//			String unit = invDets.get(0).getUnit();
//			parameters.put("unit", unit);
//
//			StringBuilder companyAddress = new StringBuilder();
//			companyAddress.append(invoiceCompany.getCompanyName()).append("\n")
//					.append(invoiceCompany.getCompanyAddress()).append("\n").append("Ph.")
//					.append(invoiceCompany.getContactNo() != null ? invoiceCompany.getContactNo() : "").append("\n")
//					.append("State Name : ").append(invoiceCompany.getState().getStateName()).append(" Code : ")
//					.append("").append("\n").append("CIN : ")
//					.append(invoiceCompany.getCinNo() == null ? "" : invoiceCompany.getCinNo()).append("\n")
//					.append("Email : ")
//					.append(invoiceCompany.getContactEmail() != null ? invoiceCompany.getContactEmail() : "");
//
//			StringBuilder consigneeAddress = new StringBuilder();
//
////			consigneeAddress.append(cfsInvoiceHdr.getDealers().getCustomerName().toUpperCase()).append("\n")
////					.append(cfsInvoiceHdr.getDealers().getCustomerAddress()).append("\n").append("GSTIN/UIN : ")
////					.append(cfsInvoiceHdr.getDealers().getCustomerGst()).append("\n").append("URP : ");
//			consigneeAddress.append(cfsInvoiceHdr.getConsignee());
//
//			StringBuilder customerAddress = new StringBuilder();
//
//			customerAddress.append(cfsInvoiceHdr.getCustomers().getCustomerName().toUpperCase()).append("\n")
//					.append(cfsInvoiceHdr.getCustomers().getCustomerAddress());
//
//			parameters.put("companyLocation", companyAddress.toString());
//			parameters.put("consigneeAddress", consigneeAddress.toString());
//			parameters.put("customerAddress", customerAddress.toString());
//
//			parameters.put("currency", cfsInvoiceHdr.getCurrency());
//
//			parameters.put("qty", invDets.stream().map(item -> {
//				BigDecimal qty = item.getQuantity() == null ? BigDecimal.ZERO
//						: item.getQuantity().multiply(new BigDecimal("1000"));
//				return qty.setScale(2, RoundingMode.HALF_UP);
//			}).reduce(BigDecimal.ZERO, BigDecimal::add));
//
//			List<CfsInvoiceDetail> invoiceDetails = invDets;
//
//			for (CfsInvoiceDetail detail : invoiceDetails) {
//
//				String uom = detail.getUom() == null ? "" : detail.getUom();
//				BigDecimal sizeA = detail.getSizeA();
//				BigDecimal sizeB = detail.getSizeB();
//				if (uom.equalsIgnoreCase("Inch")) {
//					sizeA = detail.getSizeA1() != null
//							? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
//							: sizeA;
//					if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
//						sizeB = detail.getSizeB1() != null
//								? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
//								: sizeB;
//					}
//				}
//
//				StringBuilder desc = new StringBuilder();
//				desc.append(detail.getProductQuality() + " " + detail.getGsm() + " GSM").append("\n").append("SIZE ")
//						.append(sizeA);
//				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
//					desc.append(" X ").append(sizeB);
//				}
//				desc.append(" ").append(uom);
//
//				detail.setDescription(desc.toString());
//				BigDecimal qty = detail.getQuantity() == null ? BigDecimal.ZERO
//						: detail.getQuantity().multiply(BigDecimal.valueOf(1000));
//
//				detail.setQuantity(qty.setScale(2, RoundingMode.HALF_UP));
//				detail.setRate(detail.getBaseGsr() != null ? (detail.getBaseGsr().doubleValue() / 1000) : 0.0);
//				BigDecimal qty1 = detail.getQuantity() == null ? BigDecimal.ZERO : detail.getQuantity();
//				BigDecimal rate = detail.getRate() == null ? BigDecimal.ZERO : BigDecimal.valueOf(detail.getRate());
//
//				BigDecimal total = qty1.multiply(rate).setScale(2, RoundingMode.HALF_UP);
//
//				detail.setTotalAmt(total.doubleValue());
//				detail.setContainerNo("");
//
//				detail.setNoOfBundles("");
//			}
//
//			parameters.put("noOfBundles", "");
//
//			JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(invoiceDetails);
//			parameters.put("dataset", datasource);
//
//			JasperReport report = JasperCompileManager
//					.compileReport(getClass().getResourceAsStream("/reports/CfsInvoiceReport.jrxml"));
//
//			JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
//			byte[] pdfData = byteArrayOutputStream.toByteArray();
//			return outputStream -> outputStream.write(pdfData);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			throw new RuntimeException(e.getMessage());
//		}
//	}
//
//	@Transactional
//	public InvoicePayment updatePaymentInvoice(InvoicePayment invoicePayment) {
//		// 1?? Fetch Invoice
//		InvoiceHdr invoice = invoiceHdrRepo.findById(invoicePayment.getInvoiceId())
//				.orElseThrow(() -> new RuntimeException("Invoice not found"));
//
//		LocalDate invoiceDate = invoice.getInvoiceDate();
//		int month = invoiceDate.getMonthValue();
//		int year = invoiceDate.getYear();
//
//		// 2?? Total Paid Till Now
//		BigDecimal totalPaid = invoicePaymentRepo.getTotalPaidAmountByInvoiceId(invoicePayment.getInvoiceId());
//		if (totalPaid == null) {
//			totalPaid = BigDecimal.ZERO;
//		}
//
//		BigDecimal newTotalPaid = totalPaid.add(invoicePayment.getPaidAmount());
//
//		// 3?? Validate Full Payment
//		if (invoice.getNetAmt() == null) {
//			throw new RuntimeException("Invoice net amount is null");
//		}
//
//		if (newTotalPaid.compareTo(invoice.getNetAmt()) == 0) {
//			// 4?? Check CD Eligibility
//			LocalDate paidDate = invoicePayment.getPaidDate();
//
//			long daysBetween = ChronoUnit.DAYS.between(invoiceDate, paidDate);
//
//			boolean isEligibleForCD = false;
//			if (invoice.getCashDiscountDays() != null) {
//				isEligibleForCD = daysBetween <= invoice.getCashDiscountDays();
//			}
//
//			// 5?? Get Invoice Items
//			List<InvoiceDetail> items = invoiceDetailsRepo.findByInvoiceHdr_InvoiceId(invoicePayment.getInvoiceId());
//
//			for (InvoiceDetail item : items) {
//
//				// ?? Line Amount (IMPORTANT: choose correct field)
//				BigDecimal lineAmount = BigDecimal.valueOf(item.getTotalAmt() != null ? item.getTotalAmt() : 0.0)
//						.subtract(
//								BigDecimal.valueOf(item.getDealerDiscount() == null ? 0.0 : item.getDealerDiscount()));
//
//				// ?? Credit Note Doubt
//				BigDecimal creditNote = customerInvoiceCreditNoteRepo.getCreditNoteDiscount(
//						invoice.getDealerDirectCustomer(), invoice.getCustomer(), invoice.getInvoiceId(),
//						item.getInvoiceItemId(), month, year);
//
//				// ?? Cash Discount (Line Level)
//				BigDecimal cashDiscount = BigDecimal.ZERO;
//
//				if (isEligibleForCD) {
//					if (invoice.getCashDiscountPercentage() != null) {
//						cashDiscount = lineAmount.multiply(BigDecimal.valueOf(invoice.getCashDiscountPercentage()))
//								.divide(BigDecimal.valueOf(100));
//					}
//				}
//
//				// ?? Total Deduction
//				BigDecimal totalDeduction = creditNote.add(cashDiscount);
//
//				// ?? NSR Calculation
//				BigDecimal nsr = (lineAmount.subtract(totalDeduction)).divide(item.getInvoicedQty());
//
//				// ?? Safety: Avoid negative NSR
//				if (nsr.compareTo(BigDecimal.ZERO) < 0) {
//					nsr = BigDecimal.ZERO;
//				}
//
//				item.setNsr(nsr);
//			}
//
//			// 6?? Save Updated Items
//			invoiceDetailsRepo.saveAll(items);
//		}
//
//		invoicePayment = invoicePaymentRepo.save(invoicePayment);
//
//		// 8?? Update Invoice Paid Info
//		invoice.setPaidAmount(newTotalPaid);
//		if (newTotalPaid.compareTo(invoice.getNetAmt()) == 0) {
//			invoice.setPaidDate(invoicePayment.getPaidDate());
//		}
//
//		invoiceHdrRepo.save(invoice);
//
//		return invoicePayment;
//	}
//
//	public List<InvoiceDetail> searchInvoiceDetails(InvoiceDetail invoiceDetail) {
//
//		if (invoiceDetail == null)
//			return Collections.emptyList();
//
//		List<Specification<InvoiceDetail>> specs = new ArrayList<>();
//
//		specs.add(InvoiceDetailSpecification.rowIdNotNull());
//		specs.add(InvoiceDetailSpecification.cloneInvoiceIdNull());
//		if (invoiceDetail.getFromDate() != null || invoiceDetail.getToDate() != null) {
//			specs.add(InvoiceDetailSpecification.orderDateBetween(invoiceDetail.getFromDate(),
//					invoiceDetail.getToDate()));
//		}
//		if (invoiceDetail.getUnit() != null && !invoiceDetail.getUnit().trim().isEmpty()) {
//			specs.add(InvoiceDetailSpecification.unit(invoiceDetail.getUnit()));
//		}
//		if (invoiceDetail.getProductQuality() != null && !invoiceDetail.getProductQuality().trim().isEmpty()) {
//			specs.add(InvoiceDetailSpecification.productQuality(invoiceDetail.getProductQuality()));
//		}
//		if (invoiceDetail.getGsm() != null && invoiceDetail.getGsm().compareTo(BigDecimal.ZERO) > 0) {
//			specs.add(InvoiceDetailSpecification.gsm(invoiceDetail.getGsm()));
//		}
//
//		Specification<InvoiceDetail> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
//
//		return invoiceDetailsRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "invoiceHdr.invoiceDate"));
//	}
//
//	public StreamingResponseBody trackOrderToInvoice(InvoiceDetail invoiceDetailDto) {
//
//		List<InvoiceDetail> invoiceDetails = searchInvoiceDetails(invoiceDetailDto);
//		Workbook book = new XSSFWorkbook();
//		CellStyle headerStyle = createHeaderStyle(book);
//
//		// ? Decimal style (IMPORTANT)
//		CellStyle decimalStyle = book.createCellStyle();
//		decimalStyle.setDataFormat(book.createDataFormat().getFormat("0.00"));
//
//		CellStyle wrapStyle = book.createCellStyle();
//		wrapStyle.setWrapText(true);
//
//		CreationHelper creationHelper = book.getCreationHelper();
//		// Date only
//		CellStyle dateCellStyle = book.createCellStyle();
//		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));
//
//		// Date + Time (12-hour format)
//		CellStyle dateTimeCellStyle = book.createCellStyle();
//		dateTimeCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy hh:mm AM/PM"));
//
//		try {
//			Sheet sheet = book.createSheet("Invoice");
//			String[] headers = { "Unit", "INV No", "INV Date", "Order Id", "PO No", "PO Date", "Dealer Name",
//					"Customer Name", "Product", "GSM", "UOM", "Size A", "Size B", "Packing Type", "Order Qty",
//					"Invoiced Qty", "Balance Qty", "Status" };
//			int rowNum = 0;
//			Row rowHeader = sheet.createRow(rowNum++);
//			for (int i = 0; i < headers.length; i++) {
//				Cell cell = rowHeader.createCell(i);
//				cell.setCellValue(headers[i]);
//				cell.setCellStyle(headerStyle);
//				sheet.autoSizeColumn(i);
//			}
//
//			if (invoiceDetails != null && invoiceDetails.size() > 0) {
//
//				for (InvoiceDetail invoiceDetail : invoiceDetails) {
//
//					Row row = sheet.createRow(rowNum++);
//					Long productCategoryId = invoiceDetail.getInvoiceHdr().getProductCategoryId();
//					setCellValue(row, 0, invoiceDetail.getUnit());
//					setCellValue(row, 1, invoiceDetail.getInvoiceHdr().getInvoiceNo());
//					setCellValueForDate(row, 2, invoiceDetail.getInvoiceHdr().getInvoiceDate(), dateCellStyle,
//							dateTimeCellStyle);
//					setCellValue(row, 3, invoiceDetail.getOrderId());
//					setCellValue(row, 4, invoiceDetail.getPoNumber());
//					setCellValueForDate(row, 5, invoiceDetail.getOrderDate(), dateCellStyle, dateTimeCellStyle);
//					setCellValue(row, 6, invoiceDetail.getInvoiceHdr().getDealers().getCustomerName());
//					setCellValue(row, 7, invoiceDetail.getInvoiceHdr().getCustomers().getCustomerName());
//					setCellValue(row, 8, invoiceDetail.getProductQuality());
//
//					BigDecimal gsm = invoiceDetail.getGsm().stripTrailingZeros();
//					gsm = new BigDecimal(gsm.toPlainString());
//					setCellValue(row, 9, gsm);
//
//					String uom = (invoiceDetail.getUom() != null && !invoiceDetail.getUom().trim().isEmpty())
//							? invoiceDetail.getUom().toUpperCase()
//							: "CM";
//					setCellValue(row, 10, uom);
//					BigDecimal sizeA = getDisplaySize(invoiceDetail.getSizeA1(), invoiceDetail.getSizeA(), uom,
//							productCategoryId);
//					BigDecimal sizeB = getDisplaySize(invoiceDetail.getSizeB1(), invoiceDetail.getSizeB(), uom,
//							productCategoryId);
//
//					setCellValueForNumber(row, 11, sizeA, decimalStyle, productCategoryId);
//					setCellValueForNumber(row, 12, sizeB, decimalStyle, productCategoryId);
//					setCellValue(row, 13, invoiceDetail.getModeOfPacking());
//
//					BigDecimal Qty = invoiceDetail.getQuantity() == null ? BigDecimal.ZERO
//							: invoiceDetail.getQuantity();
//					setCellValueForNumber(row, 14, Qty, decimalStyle, productCategoryId);
//
//					BigDecimal invoicedQty = invoiceDetail.getInvoicedQty() == null ? BigDecimal.ZERO
//							: invoiceDetail.getInvoicedQty();
//					setCellValueForNumber(row, 15, invoicedQty, decimalStyle, productCategoryId);
//
//					BigDecimal balanceQty = invoiceDetail.getBalanceQty() == null ? BigDecimal.ZERO
//							: invoiceDetail.getBalanceQty();
//					setCellValueForNumber(row, 16, balanceQty, decimalStyle, productCategoryId);
//
//					String status = Qty.compareTo(invoicedQty) <= 0 ? "Closed" : "Open";
//					setCellValue(row, 17, status);
//				}
//			}
//
//			for (int i = 0; i < headers.length; i++) {
//				sheet.autoSizeColumn(i);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return outputstream -> {
//			try {
//				book.write(outputstream);
//			} catch (Exception e) {
//				e.printStackTrace();
//			} finally {
//				book.close();
//			}
//		};
//	}
//public StreamingResponseBody reportForInvoiceDiscountItemWise(InvoiceHdr invoice) throws JRException {
//	String fscDetails = fscCertificateDetailsRepo.findById(1l).get().getFscDetails().replace(", ", "\n");
//
//	List<InvoiceDetail> entries = invoice.getInvoiceDetails();
//
//	List<Long> invoiceDetailId = entries.stream().map(InvoiceDetail::getInvoiceItemId).collect(Collectors.toList());
//
//	List<InvoiceDiscount> invoiceDiscount = invoiceDiscountRepo.findByInvoiceItemIdIn(invoiceDetailId);
//
//	String hsc = productRepository.findById(entries.get(0).getProductId()).get().getHsnCode();
//
//	for (InvoiceDetail det : entries) {
//
//		StringBuilder desc = new StringBuilder();
//		if (invoice.getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
//			desc.append(det.getProductQuality());
//			det.setTotalAmt1(det.getQuantity().multiply(new BigDecimal(det.getStdPrice())).doubleValue());
//		} else {
//			String uom = (det.getUom() != null && !det.getUom().trim().isEmpty()) ? det.getUom().toUpperCase()
//					: "CM";
//			BigDecimal sizeA = getDisplaySize(det.getSizeA1(), det.getSizeA(), uom,
//					det.getInvoiceHdr().getProductCategoryId());
//			BigDecimal sizeB = getDisplaySize(det.getSizeB1(), det.getSizeB(), uom,
//					det.getInvoiceHdr().getProductCategoryId());
//			desc.append(det.getProductQuality()).append(" (").append(det.getProduct().getProductCode()).append(") ")
//					.append(det.getGsm()).append(" GSM ");
//			if (det.getSizeB() != null && det.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
//				desc.append(sizeA).append("X").append(sizeB).append(" ").append(det.getReamWeight()).append("X")
//						.append(det.getNoOfReams()).append("\n")
//						.append(det.getLotNo() != null ? det.getLotNo() : "").append(" ").append("NO OF BNDL-")
//						.append(det.getNoOfBundles());
//				if (det.getAdditionalNoOfReams() != null
//						&& (det.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
//					desc.append("+1X").append(det.getAdditionalNoOfReams());
//				}
//				desc.append("\n").append("PO No. ").append(det.getPoNumber()).append("PO Date : ")
//						.append(det.getOrderDate());
//			} else {
//				desc.append("\n").append("SIZE ").append(sizeA).append(uom).append(", ").append("TOTAL REELs: ")
//						.append(det.getNoOfreels()).append(" NOS").append("\n").append("PO No. ")
//						.append(det.getPoNumber()).append(" / PO Date : ").append(det.getOrderDate());
//			}
//			BigDecimal Qty = (det.getModeOfPacking() == null || det.getModeOfPacking().equalsIgnoreCase("Reel")
//					|| det.getModeOfPacking().isEmpty()) ? det.getReelWeight().divide(new BigDecimal("1000"))
//							: det.getLoadedWeight().divide(new BigDecimal("1000"));
//
//			det.setQuantity(Qty);
//			BigDecimal stdPrice = new BigDecimal(det.getStdPrice());
//			BigDecimal totalAmt = Qty.multiply(stdPrice);
//
//			det.setTotalAmt1(totalAmt.setScale(3, RoundingMode.DOWN).doubleValue());
//		}
//
//		det.setDescription(desc.toString());
//		det.setUom((det.getUom() == null || det.getUom().isEmpty() || det.getUom().equalsIgnoreCase("CM")
//				|| det.getUom().equalsIgnoreCase("Inches")) ? "MT" : det.getUom());
//		det.setRatePerUom(
//				(det.getStdPrice() != null && det.getStdPrice() > 0) ? det.getStdPrice().toString() : "0");
//	}
//
//	Map<String, Object> parameters = new HashMap<String, Object>();
//
//	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//
//	if (invoice.getCompanyId() == 1) {
//		String path = (invoice.getCompany().getImgPath() != null && !invoice.getCompany().getImgPath().isEmpty())
//				? invoice.getCompany().getImgPath()
//				: getClass().getResource("/images/sripathiblacklogo.png").getPath();
//
//		parameters.put("logo", path);
//	}
//	parameters.put("companyLocation", invoice.getCompanyLocation());
//	parameters.put("companyName", invoice.getCompany().getCompanyName().toUpperCase());
//
//	parameters.put("gstNo", invoice.getCompany().getGst() != null ? invoice.getCompany().getGst() : "");
//	parameters.put("panNo", invoice.getCompany().getPan() != null ? invoice.getCompany().getPan() : "");
//	parameters.put("cinNo", invoice.getCompany().getCinNo() != null ? invoice.getCompany().getCinNo() : "");
//
//	if (invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) {
//		parameters.put("customerName", invoice.getDealers().getCustomerName());
//		parameters.put("customerState", invoice.getDealers().getCustState());
//		parameters.put("customerAddress", invoice.getBillToAddr());
//		parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());
//
//		parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
//		parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
//		parameters.put("consigneeState", invoice.getCustomers().getCustState());
//		parameters.put("consigneeAddress", invoice.getDeliveryAddress());
//
//	} else {
//		if ("Self".equalsIgnoreCase(invoice.getBillTo())) {
//			parameters.put("customerName", invoice.getDealers().getCustomerName());
//			parameters.put("customerState", invoice.getDealers().getCustState());
//			parameters.put("customerAddress", invoice.getBillToAddr());
//			parameters.put("customerGstNo", invoice.getDealers().getCustomerGst());
//
//			if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
//				parameters.put("consigneeName", invoice.getConsigneeName());
//			} else {
//				if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
//					parameters.put("consigneeName", invoice.getDealers().getCustomerName());
//				} else {
//					parameters.put("consigneeName", "");
//				}
//			}
//
//			if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
//				parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
//			} else
//				parameters.put("consigneeGstNo", invoice.getDealers().getCustomerGst());
//
////			parameters.put("consigneeName", invoice.getDealers().getCustomerName());
//			parameters.put("consigneeState", invoice.getDealers().getCustState());
//			parameters.put("consigneeAddress", invoice.getDeliveryAddress());
//
//		} else {
//			parameters.put("customerName", invoice.getCustomers().getCustomerName());
//			parameters.put("customerState", invoice.getCustomers().getCustState());
//			parameters.put("customerAddress", invoice.getBillToAddr());
//			parameters.put("customerGstNo", invoice.getCustomers().getCustomerGst());
//
//			if (invoice.getConsigneeName() != null && !invoice.getConsigneeName().trim().isEmpty()) {
//				parameters.put("consigneeName", invoice.getConsigneeName());
//			} else {
//				if (invoice.getDeliveryAddress().equalsIgnoreCase(invoice.getBillToAddr())) {
//					parameters.put("consigneeName", invoice.getDealers().getCustomerName());
//				} else {
//					parameters.put("consigneeName", "");
//				}
//			}
//
////			parameters.put("consigneeName", invoice.getCustomers().getCustomerName());
//			parameters.put("consigneeState", invoice.getCustomers().getCustState());
//			parameters.put("consigneeAddress", invoice.getDeliveryAddress());
//			if (invoice.getConsigneeGstNo() != null && !invoice.getConsigneeGstNo().trim().isEmpty()) {
//				parameters.put("consigneeGstNo", invoice.getConsigneeGstNo());
//			} else
//				parameters.put("consigneeGstNo", invoice.getCustomers().getCustomerGst());
//		}
//	}
//
//	parameters.put("invoiceNo", invoice.getInvoiceNo() != null ? invoice.getInvoiceNo() : "");
//	String formattedInvoiceDate = invoice.getInvoiceDate().format(formatter);
//	parameters.put("invoiceDate", formattedInvoiceDate);
//
//	parameters.put("deliveryNoteNo", "");
//	parameters.put("deliveryNoteDate", "");
//	parameters.put("buyersOrderNo", "");
//	parameters.put("buyersOrderDate", "");
//	parameters.put("dispatchedThrough", invoice.getVehicleNo());
//	parameters.put("otherReference", invoice.getFscCertificateNo().equalsIgnoreCase("Yes") ? fscDetails : "");
//	parameters.put("tcs", invoice.getTcs());
//	parameters.put("tcsPercentage", invoice.getTcsPercentage());
//	parameters.put("productType", invoice.getProductType() != null ? invoice.getProductType() : "");
//	parameters.put("termsOfPayment", invoice.getPaymentTerms() != null ? invoice.getPaymentTerms() : "");
//	if (invoice.getCompanyId() == 2) {
//		List<InvoiceHdr> invoiceHdr = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(invoice.getInvoiceId(), 40L);
//		StringBuilder dispatchFrom = new StringBuilder("Dispatch From \n");
//		if (!invoiceHdr.isEmpty()) {
//			dispatchFrom.append("GSTIN : ")
//					.append(invoiceHdr.get(0).getCompany().getGst() == null ? ""
//							: invoiceHdr.get(0).getCompany().getGst())
//					.append("\n").append(invoiceHdr.get(0).getCompany().getCompanyName()).append("\n")
//					.append(invoiceHdr.get(0).getDispatchDeliveryAddress() != null
//							? invoiceHdr.get(0).getDispatchDeliveryAddress()
//							: "");
//		}
//		parameters.put("termsOfDelivery", dispatchFrom.toString());
//	} else if (invoice.getCompanyId() == 1)
//		parameters.put("termsOfDelivery", "");
//
//	BigDecimal totalAmt2 = BigDecimal.valueOf(invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
//																													// quantity
//			.reduce(0.0, Double::sum));
//
//	BigDecimal insuranceAmt = invoice.getInsuranceAmount() != null ? invoice.getInsuranceAmount() : BigDecimal.ZERO;
//
//	BigDecimal insuranceValue = totalAmt2.multiply(insuranceAmt.divide(new BigDecimal("100")));
//
//	parameters.put("insurance", insuranceValue.setScale(2, RoundingMode.DOWN).doubleValue());
//	parameters.put("freight", invoice.getFreightAmount() == null ? 0.0 : invoice.getFreightAmount().doubleValue());
//	BigDecimal cgst = invoice.getCgst() != null ? invoice.getCgst() : BigDecimal.ZERO;
//	BigDecimal sgst = invoice.getSgst() != null ? invoice.getSgst() : BigDecimal.ZERO;
//	BigDecimal igst = invoice.getIgst() != null ? invoice.getIgst() : BigDecimal.ZERO;
//	parameters.put("cgst", cgst);
//	parameters.put("sgst", sgst);
//	parameters.put("igst", igst);
//	Double totalAmt = invoice.getInvoiceDetails().stream().map(InvoiceDetail::getTotalAmt) // extract
//			// quantity
//			.reduce(0.0, Double::sum);
//	totalAmt = Math.floor(totalAmt * 100) / 100.0;
//	parameters.put("totalAmt", totalAmt);
//	parameters.put("totalAmt1", invoice.getTotalAmt().doubleValue());
//
//	BigDecimal totalGstAmt = cgst.add(sgst).add(igst);
//	parameters.put("totalGstAmt", totalGstAmt);
//
//	parameters.put("hsn",
//			invoice.getVoucherTypeMaster().getHsnCode() != null ? invoice.getVoucherTypeMaster().getHsnCode()
//					: hsc);
//
//	parameters.put("cgstPercentage",
//			(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
//					: invoice.getVoucherTypeMaster().getCgstPercentage() != null
//							? invoice.getVoucherTypeMaster().getCgstPercentage().toPlainString()
//							: "0.0");
//	parameters.put("sgstPercentage",
//			(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "9"
//					: invoice.getVoucherTypeMaster().getSgstPercentage() != null
//							? invoice.getVoucherTypeMaster().getSgstPercentage().toPlainString()
//							: "0.0");
//	parameters.put("igstPercentage",
//			(invoice.getCloneInvoiceId() != null && invoice.getCloneInvoiceId() > 0) ? "0"
//					: invoice.getVoucherTypeMaster().getIgstPercentage() != null
//							? invoice.getVoucherTypeMaster().getIgstPercentage().toPlainString()
//							: "0.0");
//
//	parameters.put("uom", "MT");
//	BigDecimal qty = entries.stream().map(InvoiceDetail::getQuantity) // extract quantity
//			.reduce(BigDecimal.ZERO, BigDecimal::add); // sum
//	parameters.put("quantity", qty);
//
////	Double netAmount = invoice.getNetAmt().doubleValue(); // sum
////	double decimalPart = netAmount - Math.floor(netAmount);
////	netAmount -= decimalPart;
////	decimalPart = Math.round(decimalPart * 100.0) / 100.0;
////	parameters.put("netAmount", netAmount);
////	parameters.put("roundedoff", decimalPart);
//	Double netAmount = invoice.getNetAmt().doubleValue();
//	double decimalPart = netAmount - Math.floor(netAmount);
//	double finalAmount;
//	// Apply rounding rule
//	if (decimalPart >= 0.5) {
//		finalAmount = Math.ceil(netAmount); // add 1
//	} else {
//		finalAmount = Math.floor(netAmount); // keep lower
//	}
//	// Rounded off difference
//	double roundedOff = finalAmount - netAmount;
//	// Limit to 2 decimal places
//	roundedOff = Math.round(roundedOff * 100.0) / 100.0;
//
//	parameters.put("netAmount", finalAmount);
//	parameters.put("roundedoff", roundedOff);
//
//	parameters.put("ratePerUom", ""); // Doubt
//	parameters.put("invoiceType", invoice.getInvoiceType());
//
//	String amountInWords = NumberToWords.convertAmount(netAmount);
//	parameters.put("amountInWords", amountInWords);
//
//	String amountInWordsForGst = NumberToWords.convertAmount(totalGstAmt.doubleValue());
//	parameters.put("amountInWordsForGst", amountInWordsForGst);
//
////	Map<String, BigDecimal> discountGrouped = invoiceDiscount.stream().filter(d -> d.getDiscountName() != null)
////			.collect(Collectors.groupingBy(InvoiceDiscount::getDiscountName, Collectors.reducing(BigDecimal.ZERO,
////					d -> d.getDiscountAmount() != null ? new BigDecimal(d.getDiscountAmount()) : BigDecimal.ZERO,
////					BigDecimal::add)));
////
////	for (Map.Entry<String, BigDecimal> discount : discountGrouped.entrySet()) {
////		InvoiceDetail det = new InvoiceDetail();
////		det.setDescription(discount.getKey().concat(" (-)"));
////		det.setQuantity(BigDecimal.ZERO);
////		det.setHsncode("");
////		det.setUom("");
////		det.setRatePerUom("");
////		Double totalAmt1 = (discount.getValue() != null
////				? Math.floor(discount.getValue().doubleValue() * 100) / 100.0
////				: 0.0);
////		det.setTotalAmt1(totalAmt1);
////		entries.add(det);
////	}
////
////	if (invoice.getCashDiscount() != null && invoice.getCashDiscount().compareTo(BigDecimal.ZERO) > 0
////			&& invoice.getCashDiscountPercentage() != null && invoice.getCashDiscountPercentage() > 0) {
////		InvoiceDetail det = new InvoiceDetail();
////		det.setDescription("Cash Discount - " + invoice.getCashDiscountPercentage() + " % (-)");
////		det.setQuantity(BigDecimal.ZERO);
////		det.setHsncode("");
////		det.setUom("");
////		det.setRatePerUom("");
////		Double totalAmt1 = Math.floor(invoice.getCashDiscount().doubleValue() * 100) / 100.0;
////		det.setTotalAmt1(totalAmt1);
////		entries.add(det);
////	}
////
////	JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(entries);
////
////	parameters.put("dataset", datasource);
//
//	// Create a new list for report data
//	int serialNo = 1;
//	List<InvoiceDetail> reportEntries = new ArrayList<>();
//
//	for (InvoiceDetail item : entries) {
//
//		item.setSerialNo(serialNo++);
//		// Add original invoice item
//		reportEntries.add(item);
//
//		// Get discounts for this invoice item
//		List<InvoiceDiscount> itemDiscounts = invoiceDiscount.stream()
//				.filter(d -> d.getInvoiceItemId().equals(item.getInvoiceItemId())).collect(Collectors.toList());
//
//		// Add each discount as a separate row
//		for (InvoiceDiscount discount : itemDiscounts) {
//
//			InvoiceDetail discountRow = new InvoiceDetail();
//
//			discountRow.setDescription("   " + discount.getDiscountName() + " (-)");
//			discountRow.setQuantity(BigDecimal.ZERO);
//			discountRow.setHsncode("");
//			discountRow.setUom("");
//			discountRow.setRatePerUom(
//					discount.getDiscountPerMt() != null ? discount.getDiscountPerMt().toString() : "");
//
//			Double discountAmount = discount.getDiscountAmount() != null
//					? Math.floor(discount.getDiscountAmount().doubleValue() * 100) / 100.0
//					: 0.0;
//
//			discountRow.setTotalAmt1(discountAmount);
//
//			reportEntries.add(discountRow);
//		}
//	}
//
//	// Cash Discount
//	if (invoice.getCashDiscount() != null && invoice.getCashDiscount().compareTo(BigDecimal.ZERO) > 0
//			&& invoice.getCashDiscountPercentage() != null && invoice.getCashDiscountPercentage() > 0) {
//
//		InvoiceDetail det = new InvoiceDetail();
//		det.setDescription("Cash Discount - " + invoice.getCashDiscountPercentage() + " % (-)");
//		det.setQuantity(BigDecimal.ZERO);
//		det.setHsncode("");
//		det.setUom("");
//		det.setRatePerUom("");
//
//		Double totalAmt1 = Math.floor(invoice.getCashDiscount().doubleValue() * 100) / 100.0;
//		det.setTotalAmt1(totalAmt1);
//
//		reportEntries.add(det);
//	}
//
//	// Use reportEntries instead of entries
//	JRBeanCollectionDataSource datasource = new JRBeanCollectionDataSource(reportEntries);
//
//	parameters.put("dataset", datasource);
//
//	JasperReport report = null;
//	if (invoice.getCompanyId() == 1) {
//		report = JasperCompileManager
//				.compileReport(getClass().getResourceAsStream("/reports/OrderInvoiceDiscountItemWise.jrxml"));
//	} else if (invoice.getCompanyId() == 2) {
//		report = JasperCompileManager
//				.compileReport(getClass().getResourceAsStream("/reports/PertanianOrderInvoiceDiscountItemWise.jrxml"));
//	}
//	JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
//	ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//	JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
//	byte[] pdfData = byteArrayOutputStream.toByteArray();
//	return outputStream -> outputStream.write(pdfData);
//}
//}
