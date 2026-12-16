package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.transaction.Transactional;
import javax.validation.Validator;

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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.CustomerOrderPriceDTO;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ClientUsers;
import com.rytways.model.CoDetail;
import com.rytways.model.CoDetailTransaction;
import com.rytways.model.CoHdr;
import com.rytways.model.CoHdrTransaction;
import com.rytways.model.CustomerDeliveryAddress;
import com.rytways.model.CustomerMaster;
import com.rytways.model.DeliveryNoteDetail;
import com.rytways.model.InvoiceCompanyMaster;
import com.rytways.model.PriceListMapping;
import com.rytways.model.PriceListMasterItem;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.ProformaInvoiceDetail;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.RfqHdr;
import com.rytways.model.SoDetail;
import com.rytways.model.SoHdr;
import com.rytways.model.SoHdrOld;
import com.rytways.model.StatusMaster;
import com.rytways.model.Users;
import com.rytways.mssql2.model.TPoInput;
import com.rytways.mssql2.repo.TPoInputRepo;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoDetailTransactionRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CoHdrTransactionRepo;
import com.rytways.repository.CustomerDeliveryAddressRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.DeliveryNoteDetailRepo;
import com.rytways.repository.InvoiceCompanyRepo;
import com.rytways.repository.NewSoHdrRepo;
import com.rytways.repository.PriceListMappingRepo;
import com.rytways.repository.PriceListMasterItemRepo;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ProformaInvoiceDetailRepo;
import com.rytways.repository.ProformaInvoiceHdrRepo;
import com.rytways.repository.RfqHdrRepo;
import com.rytways.repository.SoHdrRepo;
import com.rytways.repository.StatusMasterRepository;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.CoHdrSpecification;
import com.rytways.specifications.SoHdrSpecs;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class CoHdrService {

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private SoHdrRepo orderMasterRepository;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	Validator validator;

	@Autowired
	private JavaMailSender mailSender;
	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private CoHdrTransactionRepo coHdrTransactionRepo;

	@Autowired
	private CoDetailTransactionRepo coDetailTransactionRepo;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Autowired
	private CustomerDeliveryAddressRepo customerDeliveryAddressRepo;

	@Autowired
	private SequenceNoForSoService sequenceNoForSoService;

	@Autowired
	private NewSoHdrRepo newSoHdrRepo;

	@Autowired
	private TPoInputRepo tPoInputRepo;

	@Autowired
	private StatusMasterRepository statusMasterRepository;

	@Autowired
	private PriceListMasterItemRepo priceListMasterItemRepo;

	@Autowired
	private PriceListMappingRepo priceListMappingRepo;

	@Autowired
	private ProformaInvoiceDetailRepo proformaInvoiceDetailRepo;

	@Autowired
	private ProformaInvoiceHdrRepo proformaInvoiceHdrRepo;

	@Autowired
	private InvoiceCompanyRepo invoiceCompanyRepo;

	@Autowired
	private DeliveryNoteDetailRepo deliveryNoteDetailRepo;

	@Autowired
	private NewSoHdrRepo soHdrRepo;

	@Autowired
	private RfqHdrRepo rfqHdrRepo;

	public String getIndentNo(BigDecimal sizeA) {
		if (sizeA == null || sizeA.compareTo(BigDecimal.ZERO) <= 0) {
			return "0000";
		}
		return String.format("%04d", sizeA.multiply(BigDecimal.TEN).intValue());
	}

	@Transactional
	public synchronized CoHdr saveOrder(CoHdr orderMaster) throws UnsupportedEncodingException, MessagingException {

		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
		Optional<ClientUsers> clientUsers = clientUserRepository.findByUserName(username);
		ProductGroupMaster group = productGroupMasterRepo.findById(orderMaster.getProductCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));

		int companyId = (orderMaster.getCompanyId() == null) ? 1 : orderMaster.getCompanyId().intValue();
		Optional<InvoiceCompanyMaster> companyMas = invoiceCompanyRepo.findById(companyId);
		if (companyMas.isPresent()) {
			orderMaster.setCompanyId(Long.valueOf(companyId));
			orderMaster.setCompanyLocation(companyMas.get().getCompanyAddress());
		}

		Users createdBy = null;
		ClientUsers client = null;

		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();
			int userId = createdBy.getUserId();
			orderMaster.setCreatedBy(userId);
			orderMaster.setCreateBy(createdBy.getEmail());
			orderMaster.setUserType(createdBy.getUserType());
		} else if (clientUsers.isPresent()) {
			client = clientUsers.get();
			int userId = client.getCustomerId().intValue();
			orderMaster.setCreatedBy(userId);
			orderMaster.setCreateBy(client.getCustomer().getEmailId());
			orderMaster.setUserType(client.getUserType());
		}

		orderMaster.setCreatedOn(LocalDateTime.now());

		if (orderMaster.getDeliveryAddress1().equalsIgnoreCase("Others")) {
			CustomerDeliveryAddress delivery = new CustomerDeliveryAddress();
			if (orderMaster.getBillTo().equalsIgnoreCase("Customer"))
				delivery.setCustomerId(orderMaster.getCustomer());
			else
				delivery.setCustomerId(orderMaster.getDealerDirectCustomer());
			delivery.setDeliveryAddress(orderMaster.getDeliveryAddress());
			customerDeliveryAddressRepo.save(delivery);
		}

		String orderId = "";

		boolean isNotebook = orderMaster.getCoDetails() != null && orderMaster.getCoDetails().stream()
				.anyMatch(item -> "Yes".equalsIgnoreCase(item.getIsNoteBookOrder()));

		if (isNotebook) {
			orderId = orderSequenceService.getNextNotebookOrderId(LocalDate.now());
		} else {
			orderId = orderSequenceService.getNextOrderId(group, LocalDate.now());
		}
		orderMaster.setOrderId(orderId);
		List<CoDetail> orderItems = orderMaster.getCoDetails();
		List<CoDetail> validItems = new ArrayList<CoDetail>();
		List<ProductCatalog> products = productRepository.findAll();
		if (orderItems != null) {
			int lineItemNo = 1;
			for (CoDetail orderItem : orderItems) {
				orderItem.setPurposeOfUse(orderItem.getPurposeOfUse());
				String productCode = products.stream().filter(p -> p.getQuality().equals(orderItem.getProductQuality()))
						.map(ProductCatalog::getProductCode).findFirst().orElse("");
				ProductCatalog productMaster = products.stream()
						.filter(p -> p.getQuality().equals(orderItem.getProductQuality())).findFirst().orElse(null);
				if (productMaster != null) {
					orderItem.setProductId(productMaster.getId());
					Double gst = Double.parseDouble(productMaster.getGstPercentage());
					orderItem.setGst(gst);
				}
				orderItem.setProductCode(productCode);
				orderItem.setCoHdr(orderMaster);
				orderItem.setLineItemNo(lineItemNo++);

				if (orderItem.getUom().equalsIgnoreCase("Inches")) {
					orderItem.setSizeA1(orderItem.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
					if (orderItem.getSizeB1() != null && orderItem.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
						orderItem.setSizeB1(orderItem.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
					}
				}

				BigDecimal gsm = orderItem.getGsm();
				if ("Domestic".equalsIgnoreCase(orderMaster.getOrderType())) {
					Long getDealerOrCustomerId = (orderMaster.getBillTo().equalsIgnoreCase("Self")
							? orderMaster.getDealerDirectCustomer()
							: orderMaster.getCustomer());
					Optional<CustomerMaster> getRegion = customerRepository.findById(getDealerOrCustomerId);

					Long prodId = productMaster.getId();
					Long productCategoryId = orderMaster.getProductCategoryId();

					if ("Yes".equalsIgnoreCase(orderItem.getIsNoteBookOrder())) {
						if ((orderItem.getSubProductId() != null && orderItem.getSubProductId() > 0)) {
							prodId = orderItem.getSubProductId();
							ProductCatalog subproductCatalog = productRepository.findById(prodId)
									.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
							productCategoryId = subproductCatalog.getProductCategoryId();
						} else {
							prodId = orderItem.getProductId();
							ProductCatalog productCatalog = productRepository.findById(prodId)
									.orElseThrow(() -> new RuntimeException("  Product Id Not Found"));
							productCategoryId = productCatalog.getProductCategoryId();
						}
					} else if ((orderItem.getSubProductId() != null && orderItem.getSubProductId() > 0)) {
						prodId = orderItem.getSubProductId();
						ProductCatalog subproductCatalog = productRepository.findById(prodId)
								.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
						productCategoryId = subproductCatalog.getProductCategoryId();
					} else if (orderItem.getSubProductId() == null && orderItem.getProductId() != null) {

						prodId = orderItem.getProductId();
						ProductCatalog productCatalog = productRepository.findById(prodId)
								.orElseThrow(() -> new RuntimeException("  Product Id Not Found"));
						productCategoryId = productCatalog.getProductCategoryId();

					}

					Optional<PriceListMapping> priceListMapping = priceListMappingRepo
							.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, productCategoryId);

					Double basicPrice = getBasicPrice(getRegion.get().getRegion(), prodId, gsm, priceListMapping,
							orderMaster.getPurchaseDate());

					System.out.println(
							"Basic=======>" + basicPrice + "" + getRegion.get().getRegion() + "" + prodId + "" + gsm);

					if (orderMaster.getProductCategoryId() == 3 || orderMaster.getProductCategoryId() == 4
							|| orderMaster.getProductCategoryId() == 1) {
						Double ExtraIncentiveOnlyForSheet = 0.0;
						Double topUpAmount = 0.0;
						Double ReelRebate = group.getReelRebate() == null ? 0.0 : group.getReelRebate();
						ExtraIncentiveOnlyForSheet = "Reel".equalsIgnoreCase(orderItem.getModeOfPacking()) ? ReelRebate
								: 0.0;
						if (orderMaster.getProductCategoryId() == 3
								&& orderItem.getIsNoteBookOrder().equalsIgnoreCase("Yes")) {
//							topUpAmount = orderItem.getTopUpAmount() != null ? orderItem.getTopUpAmount().doubleValue()
//									: 0.0;
							topUpAmount = productMaster.getNoteBookOrderAmount() != null
									? productMaster.getNoteBookOrderAmount().doubleValue()
									: 0.0;
							orderItem.setTopUpAmount(BigDecimal.valueOf(topUpAmount));
//							 throw new RuntimeException("Inside topUpAmount"+topUpAmount);
						}

						Double incentiveAmount = orderItem.getIncentiveAmount() != null
								? orderItem.getIncentiveAmount().doubleValue()
								: 0.0;
						System.out.println("Stsd amount==basicPrice==" + basicPrice + "======topUpAmount==="
								+ topUpAmount + "=====incentiveAmount===" + incentiveAmount
								+ "======ExtraIncentiveOnlyForSheet====" + ExtraIncentiveOnlyForSheet);
						orderItem.setStdPrice(basicPrice + topUpAmount + incentiveAmount - ExtraIncentiveOnlyForSheet);
					} else
						orderItem.setStdPrice(basicPrice);
				}

				String packingMode = "BDL";
				if ("Reel".equalsIgnoreCase(orderItem.getModeOfPacking())) {
					packingMode = "REL";
				}
				String itemCode = productCode + gsm + packingMode + getIndentNo(orderItem.getSizeA())
						+ getIndentNo(orderItem.getSizeB()) + "P";
				orderItem.setItemCode(itemCode);

				// ******************************************************************************************
				BigDecimal balanceQty = orderItem.getQuantity() != null ? orderItem.getQuantity() : BigDecimal.ZERO;
				orderItem.setInvoicedQty(BigDecimal.ZERO);
				if (orderItem.getProformaInvoiceDetailId() != null && orderItem.getProformaInvoiceDetailId() > 0) {

					Optional<ProformaInvoiceDetail> proformaDet = proformaInvoiceDetailRepo
							.findById(orderItem.getProformaInvoiceDetailId());
					if (proformaDet.isPresent()) {
						ProformaInvoiceDetail det = proformaDet.get();
						det.setInvoicedQty(det.getInvoicedQty().add(orderItem.getQuantity()));
//						if (det.getInvoicedQty().compareTo(det.getQuantity()) > 0) {
//							throw new IllegalArgumentException(
//									"Invoiced quantity cannot be greater than ordered quantity");
//						}
						balanceQty = det.getQuantity().subtract(det.getInvoicedQty());
						det.setBalanceQty(balanceQty);
						// ? Set status based on comparison
						if (det.getInvoicedQty().compareTo(det.getQuantity()) == 0) {
							det.setStatus("Closed");
						} else {
							det.setStatus("Open"); // or "Partial"
						}
						proformaInvoiceDetailRepo.save(det);
						List<CoDetail> getListCoDetails = coDetailRepo
								.findByProformaInvoiceDetailId(orderItem.getProformaInvoiceDetailId());
						if (!getListCoDetails.isEmpty()) {
							for (CoDetail co : getListCoDetails) {
								co.setBalanceQty(balanceQty);
								coDetailRepo.save(co);
							}
						}

					}
				}
				orderItem.setBalanceQty(balanceQty);
				// ******************************************************************************************
				validItems.add(orderItem);
			}
			orderMaster.setCoDetails(validItems);
		}

		// ******************************************************************************************
		if (orderMaster.getProformaInvoiceHdrId() != null && orderMaster.getProformaInvoiceHdrId() > 0)

		{

			// Proforma details
			List<ProformaInvoiceDetail> proformaDetails = proformaInvoiceDetailRepo
					.findByProformaInvoiceHdrId(orderMaster.getProformaInvoiceHdrId());

			boolean allFullyInvoiced = proformaDetails.stream().allMatch(
					pd -> pd.getInvoicedQty() != null && pd.getInvoicedQty().compareTo(pd.getQuantity()) == 0);

			// Fetch Proforma Header once
			ProformaInvoiceHdr hdr = proformaInvoiceHdrRepo.findById(orderMaster.getProformaInvoiceHdrId())
					.orElseThrow(() -> new RuntimeException("Proforma header not found"));

			if (allFullyInvoiced) {
				hdr.setOrderStatus("Closed");
			} else {
				hdr.setOrderStatus("Open");
			}
			proformaInvoiceHdrRepo.save(hdr);

			// Update RFQ status also
			Optional<RfqHdr> rfqHdrOpt = rfqHdrRepo.findById(hdr.getRfqHdrId());
			if (rfqHdrOpt.isPresent()) {
				RfqHdr rfqHdr = rfqHdrOpt.get();

				if (allFullyInvoiced) {
					rfqHdr.setOrderStatus("Closed");
				} else {
					rfqHdr.setOrderStatus("Open");
				}

				rfqHdrRepo.save(rfqHdr);
			}

		}
		// ******************************************************************************************

		orderMaster = coHdrRepo.save(orderMaster);
		orderMaster.setProductGroupMaster(group);
		for (

		CoDetail co : orderMaster.getCoDetails()) {
			ProductCatalog productMaster = products.stream().filter(p -> p.getQuality().equals(co.getProductQuality()))
					.findFirst().orElse(null);
			if (productMaster != null) {
				co.setProduct(productMaster);
			}
		}
		return orderMaster;
	}

	private Double getBasicPrice(String region, Long id, BigDecimal gsm, Optional<PriceListMapping> priceList,
			LocalDate orderDate) {

		if (!priceList.isPresent())
			return 0d;

		List<PriceListMasterItem> getBasicPriceFromPriceList = priceListMasterItemRepo
				.findByRegionNameAndProductIdAndPriceListMaster_PriceStatusAndPriceListMaster_PriceListNameIdAndPriceListMaster_ValidToGreaterThanEqual(
						region, id, "Approved", priceList.get().getPriceListNameId(), orderDate);
//		findByRegionNameAndProductIdAndPriceListMaster_PriceStatusAndPriceListMaster_PriceListNameId
//		AndPriceListMaster_ValidFromLessThanEqualAndPriceListMaster_ValidToGreaterThanEqualOrderByPriceListMaster_ValidFromDesc

		if (!getBasicPriceFromPriceList.isEmpty()) {
			for (PriceListMasterItem priceListMast : getBasicPriceFromPriceList) {
				String[] gsmRange = priceListMast.getGsmRange().split("-");
				if (gsmRange.length >= 2) {
					Double gsmFrom = Double.parseDouble(gsmRange[0]);
					Double gsmTo = Double.parseDouble(gsmRange[1]);
					if (gsmFrom <= gsm.doubleValue() && gsm.doubleValue() <= gsmTo
							&& priceListMast.getGsmRangePrice().doubleValue() > 0) {
						return priceListMast.getGsmRangePrice().doubleValue();
					}
				}
			}
		}
		return 0d;
	}

	private void sendEmail(String email, StringBuilder msg, String subject)
			throws MessagingException, UnsupportedEncodingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);

		helper.setFrom(sender, "SRIPATHI");
		helper.setTo(email);
		helper.setSubject(subject);
		helper.setText(msg.toString(), true); // Enable Html Content
		mailSender.send(message);

	}

	@Transactional
	public synchronized CoHdr updateOrder(CoHdr orderMaster) throws UnsupportedEncodingException, MessagingException {
		Optional<CoHdr> orderById = coHdrRepo.findById(orderMaster.getRowId());

		ProductGroupMaster group = productGroupMasterRepo.findById(orderMaster.getProductCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Product Group Not Found"));
		if (!orderById.isPresent()) {
			throw new RuntimeException("Order not found.");
		}

		if (orderMaster.getDeliveryAddress1().equalsIgnoreCase("Others")
				&& !orderById.get().getDeliveryAddress1().equalsIgnoreCase("Others")) {
			CustomerDeliveryAddress delivery = new CustomerDeliveryAddress();
			if (orderMaster.getBillTo().equalsIgnoreCase("Customer"))
				delivery.setCustomerId(orderMaster.getCustomer());
			else
				delivery.setCustomerId(orderMaster.getDealerDirectCustomer());
			delivery.setDeliveryAddress(orderMaster.getDeliveryAddress());
			customerDeliveryAddressRepo.save(delivery);
		}

		CoHdr existingOrder = orderById.get();

		if (existingOrder.getOrderStatusId() == 4) {

			String sub = "Order Reverted: Reconfirmation Required";

			StringBuilder htmlContent = new StringBuilder();

			htmlContent.append("<html><body style='font-family: Arial, sans-serif; color: #333; line-height: 1.6;'>");

			// Customer Name
			htmlContent.append("<p><strong>Dear User,</strong> ").append("</p>");

			// PO details
			htmlContent
					.append("<p>A Confirmed Order has been modifed for Customer : "
							+ existingOrder.getDealers().getCustomerName() + " with PO No : "
							+ existingOrder.getPoNumber() + ", please check and review again in the portal")
					.append("</p>");

			htmlContent.append(
					"<p style='margin-top: 25px;'>Regards,<br><strong>Sripathi Paper and Boards Pvt Ltd</strong></p>");
			htmlContent.append("</body></html>");

			if (!existingOrder.getCreateBy().isEmpty() && existingOrder.getCreateBy() != null)
				sendEmail(existingOrder.getCreateBy(), htmlContent, sub);
			if (!existingOrder.getReviewedBy().isEmpty() && existingOrder.getReviewedBy() != null
					&& !existingOrder.getCreateBy().trim().equalsIgnoreCase(existingOrder.getReviewedBy().trim()))
				sendEmail(existingOrder.getReviewedBy(), htmlContent, sub);
		}

		if (existingOrder.getOrderStatusId() > 1) {
			CoHdrTransaction txn = new CoHdrTransaction();

			txn.setCoHdrId(existingOrder.getRowId());
			txn.setOrderId(existingOrder.getOrderId());
			txn.setProformaInvoiceHdrId(existingOrder.getProformaInvoiceHdrId());
			txn.setCompanyId(existingOrder.getCompanyId());
			txn.setCompanyLocation(existingOrder.getCompanyLocation());
			txn.setProductCategoryId(existingOrder.getProductCategoryId());
			txn.setBillTo(existingOrder.getBillTo());
			txn.setCompany(existingOrder.getCompany());
			txn.setUnit(existingOrder.getUnit());
			txn.setPoNumber(existingOrder.getPoNumber());
			txn.setPurchaseDate(existingOrder.getPurchaseDate());
			txn.setCustomer(existingOrder.getCustomer());
			txn.setCustomers(existingOrder.getCustomers());
			txn.setAddress1(existingOrder.getAddress1());
			txn.setGstNumber1(existingOrder.getGstNumber1());
			txn.setDealerDirectCustomer(existingOrder.getDealerDirectCustomer());
			txn.setDealers(existingOrder.getDealers());
			txn.setAddress2(existingOrder.getAddress2());
			txn.setGstNumber2(existingOrder.getGstNumber2());
			txn.setDeliveryAddress(existingOrder.getDeliveryAddress());
			txn.setPaymentTerms(existingOrder.getPaymentTerms());
			txn.setInsurance(existingOrder.getInsurance());
			txn.setOrderType(existingOrder.getOrderType());
			txn.setOrderStatusId(existingOrder.getOrderStatusId());
			txn.setStatusMaster(existingOrder.getStatusMaster());
			txn.setRemarks(existingOrder.getRemarks());
			txn.setPaymentNote(existingOrder.getPaymentNote());
			txn.setDeliveryTerms(existingOrder.getDeliveryTerms());
			txn.setApprovedBy(existingOrder.getApprovedBy());
			txn.setConfirmedBy(existingOrder.getConfirmedBy());
			txn.setApprovedDate(existingOrder.getApprovedDate());
			txn.setConfirmedDate(existingOrder.getConfirmedDate());
			txn.setCancelRemarks(existingOrder.getCancelRemarks());
			txn.setTransportBy(existingOrder.getTransportBy());
			txn.setPolicyNo(existingOrder.getPolicyNo());
			txn.setCancelledBy(existingOrder.getCancelledBy());
			txn.setCancelledDate(existingOrder.getCancelledDate());
			txn.setDeliveryAddress1(existingOrder.getDeliveryAddress1());
			txn.setReviewedBy(existingOrder.getReviewedBy());
			txn.setReviewedDate(existingOrder.getReviewedDate());
			txn.setCreateBy(existingOrder.getCreateBy());
			txn.setGstNo(existingOrder.getGstNo());
			txn.setUserType(existingOrder.getUserType());
			txn.setDnStatus(existingOrder.getDnStatus());
			txn.setInvoiceStatus(existingOrder.getInvoiceStatus());

			coHdrTransactionRepo.save(txn);

			List<CoDetailTransaction> txnDetails = new ArrayList<>();
			for (CoDetail detail : existingOrder.getCoDetails()) {
				CoDetailTransaction detailTxn = new CoDetailTransaction();

				detailTxn.setCoDetId(detail.getRowId());
				detailTxn.setProductQuality(detail.getProductQuality());
				detailTxn.setGsm(detail.getGsm());
				detailTxn.setSizeA(detail.getSizeA());
				detailTxn.setSizeB(detail.getSizeB());
				detailTxn.setExportPrice(detail.getExportPrice());
				detailTxn.setGrain(detail.getGrain());
				detailTxn.setModeOfPacking(detail.getModeOfPacking());
				detailTxn.setUnit(detail.getUnit());
				detailTxn.setQuantity(detail.getQuantity());
				detailTxn.setBalanceQty(detail.getBalanceQty());
				detailTxn.setBalanceQtyForDn(detail.getBalanceQtyForDn());
				detailTxn.setBillingRate(detail.getBillingRate());
				detailTxn.setHsnCode(detail.getHsnCode());
				detailTxn.setTax(detail.getTax());
				detailTxn.setModifyRemarks(detail.getModifyRemarks());
				detailTxn.setCancelRemarks(detail.getCancelRemarks());
				detailTxn.setCancelled(detail.isCancelled());
				detailTxn.setCrDate(detail.getCrDate());
				detailTxn.setSpecialInstructions(detail.getSpecialInstructions());
				detailTxn.setColorShade(detail.getColorShade());
				detailTxn.setProductCode(detail.getProductCode());
				detailTxn.setNoOfSheets(detail.getNoOfSheets());
				detailTxn.setReamWeight(detail.getReamWeight());
				detailTxn.setCoreID(detail.getCoreID());
				detailTxn.setReamOD(detail.getReamOD());
				detailTxn.setComments(detail.getComments());
				detailTxn.setPckType(detail.getPckType());
				detailTxn.setLineItemNo(detail.getLineItemNo());
				detailTxn.setItemCode(detail.getItemCode());
				detailTxn.setCcDate(detail.getCcDate());
				detailTxn.setStdPrice(detail.getStdPrice());
				detailTxn.setFreightRebate(detail.getFreightRebate());
				detailTxn.setReelRebate(detail.getReelRebate());
				detailTxn.setDealerDiscount(detail.getDealerDiscount());
				detailTxn.setAddDiscount(detail.getAddDiscount());
				detailTxn.setOrderPrice(detail.getOrderPrice());
				detailTxn.setGst(detail.getGst());
				detailTxn.setNetAmt(detail.getNetAmt());
				detailTxn.setProductId(detail.getProductId());
				detailTxn.setSpecStatus(detail.getSpecStatus());
				detailTxn.setNomenclature(detail.getNomenclature());
				detailTxn.setConversionPoint(detail.getConversionPoint());
				detailTxn.setIncentiveAmount(detail.getIncentiveAmount());
				detailTxn.setUom(detail.getUom());
				detailTxn.setSubProductId(detail.getSubProductId());
				detailTxn.setProformaInvoiceDetailId(detail.getProformaInvoiceDetailId());
				detailTxn.setInvoicedQty(detail.getInvoicedQty());
				detailTxn.setInvoicedQtyForDn(detail.getInvoicedQtyForDn());
				detailTxn.setBaseGsr(detail.getBaseGsr());
				detailTxn.setSizeA1(detail.getSizeA1());
				detailTxn.setSizeB1(detail.getSizeB1());

				detailTxn.setCoHdr(txn);
				txnDetails.add(detailTxn);
			}
			coDetailTransactionRepo.saveAll(txnDetails);
		}

		CoHdr savedOrder = existingOrder;

		savedOrder.setProductCategoryId(orderMaster.getProductCategoryId());
		savedOrder.setBillTo(orderMaster.getBillTo());
		savedOrder.setPoNumber(orderMaster.getPoNumber());
		savedOrder.setPurchaseDate(orderMaster.getPurchaseDate());
		savedOrder.setDeliveryAddress(orderMaster.getDeliveryAddress());
		savedOrder.setDeliveryAddress1(orderMaster.getDeliveryAddress1());
		savedOrder.setCustomer(orderMaster.getCustomer());
		savedOrder.setAddress1(orderMaster.getAddress1());
		savedOrder.setGstNumber1(orderMaster.getGstNumber1());
		savedOrder.setDealerDirectCustomer(orderMaster.getDealerDirectCustomer());
		savedOrder.setAddress2(orderMaster.getAddress2());
		savedOrder.setGstNumber2(orderMaster.getGstNumber2());
		savedOrder.setOrderType(orderMaster.getOrderType());
		Long orderStatusId = orderMaster.getOrderStatusId() == 0 ? orderMaster.getOrderStatusId() : 1l;
		savedOrder.setOrderStatusId(orderStatusId);
		savedOrder.setTransportBy(orderMaster.getTransportBy());
		savedOrder.setInsurance(orderMaster.getInsurance());
		savedOrder.setPolicyNo(orderMaster.getPolicyNo());
		savedOrder.setGstNo(orderMaster.getGstNo());
		savedOrder.setProformaInvoiceHdrId(orderMaster.getProformaInvoiceHdrId());
		savedOrder.setIsNoteBookOrder(orderMaster.getIsNoteBookOrder());
		List<CoDetail> existingItems = savedOrder.getCoDetails();
		List<CoDetail> updatedItems = orderMaster.getCoDetails();

		Map<Long, CoDetail> existingMap = existingItems.stream().filter(i -> i.getRowId() != null)
				.collect(Collectors.toMap(CoDetail::getRowId, i -> i));

		existingItems.removeIf(existingItem -> updatedItems.stream().noneMatch(
				updated -> updated.getRowId() != null && updated.getRowId().equals(existingItem.getRowId())));

		int lineItemNo = existingItems.stream().mapToInt(CoDetail::getLineItemNo).max().orElse(0) + 1;
		List<ProductCatalog> products = productRepository.findAll();
		for (CoDetail item : updatedItems) {

			if (item.getRowId() == null) {
				item.setLineItemNo(lineItemNo++);
				String productCode = products.stream()
						.filter(p -> p.getQuality().equalsIgnoreCase(item.getProductQuality())).findFirst()
						.map(ProductCatalog::getProductCode)
						.orElseThrow(() -> new RuntimeException("Product not found"));
				item.setProductCode(productCode);
				ProductCatalog productMaster = products.stream()
						.filter(p -> p.getQuality().equals(item.getProductQuality())).findFirst().orElse(null);
				if (productMaster != null) {
					item.setProductId(productMaster.getId());
					Double gst = Double.parseDouble(productMaster.getGstPercentage());
					item.setGst(gst);
				}

				BigDecimal gsm = item.getGsm();
				if ("Domestic".equalsIgnoreCase(orderMaster.getOrderType())) {
					Long getDealerOrCustomerId = (orderMaster.getBillTo().equalsIgnoreCase("Self")
							? orderMaster.getDealerDirectCustomer()
							: orderMaster.getCustomer());
					Optional<CustomerMaster> getRegion = customerRepository.findById(getDealerOrCustomerId);

//					Long prodId = productMaster.getId();
//					if ("Yes".equalsIgnoreCase(item.getIsNoteBookOrder())
//							|| (item.getSubProductId() != null && item.getSubProductId() > 0)) {
//
//						prodId = item.getSubProductId();
//						System.out.println("is note book is Yes" + prodId);
////						 throw new RuntimeException("Inside Notebook IF");
//					}
					Long prodId = productMaster.getId();
					Long productCategoryId = orderMaster.getProductCategoryId();

//					if ("Yes".equalsIgnoreCase(item.getIsNoteBookOrder())) {
//						if ((item.getSubProductId() != null && item.getSubProductId() > 0)) {
//							prodId = item.getSubProductId();
//							ProductCatalog subproductCatalog = productRepository.findById(prodId)
//									.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
//							productCategoryId = subproductCatalog.getProductCategoryId();
//						}
//					} else if ((item.getSubProductId() != null && item.getSubProductId() > 0)) {
//						prodId = item.getSubProductId();
//						ProductCatalog subproductCatalog = productRepository.findById(prodId)
//								.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
//						productCategoryId = subproductCatalog.getProductCategoryId();
//					}
					if ("Yes".equalsIgnoreCase(item.getIsNoteBookOrder())) {
						if ((item.getSubProductId() != null && item.getSubProductId() > 0)) {
							prodId = item.getSubProductId();
							ProductCatalog subproductCatalog = productRepository.findById(prodId)
									.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
							productCategoryId = subproductCatalog.getProductCategoryId();
						} else {
							prodId = item.getProductId();
							ProductCatalog productCatalog = productRepository.findById(prodId)
									.orElseThrow(() -> new RuntimeException("  Product Id Not Found"));
							productCategoryId = productCatalog.getProductCategoryId();
						}
					} else if ((item.getSubProductId() != null && item.getSubProductId() > 0)) {
						prodId = item.getSubProductId();
						ProductCatalog subproductCatalog = productRepository.findById(prodId)
								.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
						productCategoryId = subproductCatalog.getProductCategoryId();
					} else if (item.getSubProductId() == null && item.getProductId() != null) {

						prodId = item.getProductId();
						ProductCatalog productCatalog = productRepository.findById(prodId)
								.orElseThrow(() -> new RuntimeException("  Product Id Not Found"));
						productCategoryId = productCatalog.getProductCategoryId();

					}

					Optional<PriceListMapping> priceListMapping = priceListMappingRepo
							.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, productCategoryId);
					Double basicPrice = getBasicPrice(getRegion.get().getRegion(), prodId, gsm, priceListMapping,
							orderMaster.getPurchaseDate());
					if (savedOrder.getProductCategoryId() == 3 || savedOrder.getProductCategoryId() == 4
							|| savedOrder.getProductCategoryId() == 1) {

						Double ExtraIncentiveOnlyForSheet = 0.0;
						Double topUpAmount = 0.0;
//						if (savedOrder.getProductCategoryId() == 4) {
						Double ReelRebate = group.getReelRebate() == null ? 0.0 : group.getReelRebate();
						ExtraIncentiveOnlyForSheet = "Reel".equalsIgnoreCase(item.getModeOfPacking()) ? ReelRebate
								: 0.0;
//						}
						ExtraIncentiveOnlyForSheet = "Reel".equalsIgnoreCase(item.getModeOfPacking()) ? ReelRebate
								: 0.0;
						if (orderMaster.getProductCategoryId() == 3
								&& item.getIsNoteBookOrder().equalsIgnoreCase("Yes")) {
//							topUpAmount = orderItem.getTopUpAmount() != null ? orderItem.getTopUpAmount().doubleValue()
//									: 0.0;
							topUpAmount = productMaster.getNoteBookOrderAmount() != null
									? productMaster.getNoteBookOrderAmount().doubleValue()
									: 0.0;
							item.setTopUpAmount(BigDecimal.valueOf(topUpAmount));
							System.out.println("testings update====== " + topUpAmount);
//							throw new RuntimeException("Inside topUpAmount" + topUpAmount);
						}
						Double incentiveAmount = item.getIncentiveAmount() != null
								? item.getIncentiveAmount().doubleValue()
								: 0.0;

//						item.setStdPrice(basicPrice + incentiveAmount - ExtraIncentiveOnlyForSheet);
						System.out.println("Stsd amount==basicPrice==" + basicPrice + "======topUpAmount==="
								+ topUpAmount + "=====incentiveAmount===" + incentiveAmount
								+ "======ExtraIncentiveOnlyForSheet====" + ExtraIncentiveOnlyForSheet);
						item.setStdPrice(basicPrice + topUpAmount + incentiveAmount - ExtraIncentiveOnlyForSheet);
					} else
						item.setStdPrice(basicPrice);
				}

				String mode = "BDL";
				if ("Reel".equalsIgnoreCase(item.getModeOfPacking())) {
					mode = "REL";
				}
				if (item.getUom().equalsIgnoreCase("Inches")) {
					item.setSizeA1(item.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
					if (item.getSizeB1() != null && item.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
						item.setSizeB1(item.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
					}
				}
				String itemCode = productCode + item.getGsm() + mode + getIndentNo(item.getSizeA())
						+ getIndentNo(item.getSizeB()) + "P";
				item.setItemCode(itemCode);
				item.setCoHdr(savedOrder);
				item.setBalanceQty(item.getQuantity());
				item.setInvoicedQty(BigDecimal.ZERO);
				savedOrder.getCoDetails().add(item);
			} else {
				CoDetail coDetail = existingMap.get(item.getRowId());
				if (coDetail != null) {
					coDetail.setPurposeOfUse(item.getPurposeOfUse());

					BigDecimal currentAlreadyInvoiced = deliveryNoteDetailRepo.sumInvoicedQtyByRowId(item.getRowId());
					if (currentAlreadyInvoiced == null) {
						currentAlreadyInvoiced = BigDecimal.ZERO;
					}

//					if (item.getQuantity().compareTo(currentAlreadyInvoiced) < 0) {
//						throw new IllegalArgumentException(
//								"Order quantity cannot be less than already invoiced quantity: "
//										+ currentAlreadyInvoiced);
//					}

					BigDecimal balQty = item.getQuantity().subtract(currentAlreadyInvoiced);
//					if (balQty.compareTo(BigDecimal.ZERO) < 0) {
//						throw new IllegalArgumentException("Balance quantity cannot be less than zero.");
//					}
					coDetail.setBalanceQty(balQty);
					coDetail.setInvoicedQty(currentAlreadyInvoiced);

					coDetail.setProductQuality(item.getProductQuality());
					coDetail.setPckType(item.getPckType());
					coDetail.setCrDate(item.getCrDate());
					coDetail.setColorShade(item.getColorShade());
					coDetail.setCoreID(item.getCoreID());
					coDetail.setGrain(item.getGrain());
					coDetail.setGsm(item.getGsm());
					coDetail.setModeOfPacking(item.getModeOfPacking());
					coDetail.setNoOfSheets(item.getNoOfSheets());
					coDetail.setQuantity(item.getQuantity());
					coDetail.setReamOD(item.getReamOD());
					coDetail.setReamWeight(item.getReamWeight());
					coDetail.setSizeA(item.getSizeA());
					coDetail.setSizeB(item.getSizeB());
					coDetail.setSpecialInstructions(item.getSpecialInstructions());
					coDetail.setUnit(item.getUnit());
					coDetail.setHsnCode(item.getHsnCode());
					coDetail.setSpecStatus(item.getSpecStatus());
					coDetail.setNomenclature(item.getNomenclature());
					coDetail.setIncentiveAmount(item.getIncentiveAmount());
					coDetail.setUom(item.getUom());
					coDetail.setSubProductId(item.getSubProductId());
					coDetail.setProformaInvoiceDetailId(item.getProformaInvoiceDetailId());

					if (coDetail.getUom().equalsIgnoreCase("Inches")) {
						coDetail.setSizeA1(item.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
						if (item.getSizeB1() != null && item.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
							coDetail.setSizeB1(item.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
						}
					}

					String productCode = products.stream()
							.filter(p -> p.getQuality().equalsIgnoreCase(item.getProductQuality())).findFirst()
							.map(ProductCatalog::getProductCode)
							.orElseThrow(() -> new RuntimeException("Product not found"));
					ProductCatalog productMaster = products.stream()
							.filter(p -> p.getQuality().equals(item.getProductQuality())).findFirst().orElse(null);
					if (productMaster != null) {
						coDetail.setProductId(productMaster.getId());
						Double gst = Double.parseDouble(productMaster.getGstPercentage());
						coDetail.setGst(gst);
					}
					BigDecimal gsm = coDetail.getGsm();

					if ("Domestic".equalsIgnoreCase(orderMaster.getOrderType())) {
						Long getDealerOrCustomerId = (orderMaster.getBillTo().equalsIgnoreCase("Self")
								? orderMaster.getDealerDirectCustomer()
								: orderMaster.getCustomer());
						Optional<CustomerMaster> getRegion = customerRepository.findById(getDealerOrCustomerId);

						Long prodId = productMaster.getId();
						Long productCategoryId = orderMaster.getProductCategoryId();

						if ("Yes".equalsIgnoreCase(coDetail.getIsNoteBookOrder())) {
							if ((coDetail.getSubProductId() != null && coDetail.getSubProductId() > 0)) {
								prodId = coDetail.getSubProductId();
								ProductCatalog subproductCatalog = productRepository.findById(prodId)
										.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
								productCategoryId = subproductCatalog.getProductCategoryId();
							}
						} else if ((coDetail.getSubProductId() != null && coDetail.getSubProductId() > 0)) {
							prodId = coDetail.getSubProductId();
							ProductCatalog subproductCatalog = productRepository.findById(prodId)
									.orElseThrow(() -> new RuntimeException("Sub Product Id Not Found"));
							productCategoryId = subproductCatalog.getProductCategoryId();
						}

						Optional<PriceListMapping> priceListMapping = priceListMappingRepo
								.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, productCategoryId);
						Double basicPrice = getBasicPrice(getRegion.get().getRegion(), prodId, gsm, priceListMapping,
								existingOrder.getCreatedOn().toLocalDate());
						if (savedOrder.getProductCategoryId() == 3 || savedOrder.getProductCategoryId() == 4
								|| savedOrder.getProductCategoryId() == 1) {
							Double ExtraIncentiveOnlyForSheet = 0.0;
//							if (savedOrder.getProductCategoryId() == 4) {
							Double topUpAmount = 0.0;
							Double ReelRebate = group.getReelRebate() == null ? 0.0 : group.getReelRebate();
							ExtraIncentiveOnlyForSheet = "Reel".equalsIgnoreCase(coDetail.getModeOfPacking())
									? ReelRebate
									: 0.0;
//							}
//							if (orderMaster.getProductCategoryId() == 3
//									&& coDetail.getIsNoteBookOrder().equalsIgnoreCase("Yes")) {
////								topUpAmount = orderItem.getTopUpAmount() != null ? orderItem.getTopUpAmount().doubleValue()
////										: 0.0;
//								topUpAmount = coDetail.getProduct().getNoteBookOrderAmount() != null
//										? coDetail.getProduct().getNoteBookOrderAmount().doubleValue()
//										: 0.0;
//								coDetail.setTopUpAmount(BigDecimal.valueOf(topUpAmount));
//							}

							if (savedOrder.getProductCategoryId() == 3
									&& coDetail.getIsNoteBookOrder().equalsIgnoreCase("Yes")) {
//								topUpAmount = orderItem.getTopUpAmount() != null ? orderItem.getTopUpAmount().doubleValue()
//										: 0.0;
								topUpAmount = productMaster.getNoteBookOrderAmount() != null
										? productMaster.getNoteBookOrderAmount().doubleValue()
										: 0.0;
								coDetail.setTopUpAmount(BigDecimal.valueOf(topUpAmount));
								System.out.println("testings update==old upadates==== " + topUpAmount);
//								 throw new RuntimeException("old update"+topUpAmount);
							}
							Double incentiveAmount = coDetail.getIncentiveAmount() != null
									? coDetail.getIncentiveAmount().doubleValue()
									: 0.0;
//							coDetail.setStdPrice(basicPrice + incentiveAmount - ExtraIncentiveOnlyForSheet);
							coDetail.setStdPrice(
									basicPrice + topUpAmount + incentiveAmount - ExtraIncentiveOnlyForSheet);
							System.out.println("Stsd amount==basicPrice==" + basicPrice + "======topUpAmount==="
									+ topUpAmount + "=====incentiveAmount===" + incentiveAmount
									+ "======ExtraIncentiveOnlyForSheet====" + ExtraIncentiveOnlyForSheet
									+ "BasicPrice===>" + coDetail.getStdPrice());
//							 throw new RuntimeException("old update"+topUpAmount);
						} else
							coDetail.setStdPrice(basicPrice);
					}

					coDetail.setProductCode(productCode);

					String mode = "BDL";
					if ("Reel".equalsIgnoreCase(item.getModeOfPacking())) {
						mode = "REL";
					}
					String itemCode = productCode + item.getGsm() + mode + getIndentNo(item.getSizeA())
							+ getIndentNo(item.getSizeB()) + "P";

					// ******************************************************************************************
					BigDecimal balanceQty = BigDecimal.ZERO;
					if (item.getProformaInvoiceDetailId() != null && item.getProformaInvoiceDetailId() > 0) {
						ProformaInvoiceDetail det = proformaInvoiceDetailRepo
								.findById(item.getProformaInvoiceDetailId())
								.orElseThrow(() -> new RuntimeException("Proforma detail not found"));

						BigDecimal balanceQty1 = det.getBalanceQty().add(coDetail.getInvoicedQty());
						BigDecimal orderedQty = det.getQuantity();
						BigDecimal newInvoicedQty = det.getInvoicedQty().subtract(coDetail.getInvoicedQty())
								.add(item.getQuantity()); // incoming value

						BigDecimal alreadyInvoicedQty = BigDecimal.ZERO;

						alreadyInvoicedQty = deliveryNoteDetailRepo.sumInvoicedQtyByRowId(item.getRowId());
						if (alreadyInvoicedQty == null)
							alreadyInvoicedQty = BigDecimal.ZERO;
						else {
							BigDecimal newProformaQty = item.getQuantity();

//							if (newProformaQty.compareTo(alreadyInvoicedQty) < 0) {
//								throw new IllegalArgumentException(
//										"Co quantity cannot be less than already invoiced quantity: "
//												+ alreadyInvoicedQty);
//							}
							coDetail.setBalanceQtyForDn(item.getQuantity().subtract(alreadyInvoicedQty));
//							if (item.getBalanceQtyForDn() != null
//									&& item.getBalanceQtyForDn().compareTo(BigDecimal.ZERO) == 0)
//								coDetail.setStatus("Closed");
//							else
//								coDetail.setStatus("Open");
						}

						// ?? HARD RESTRICTION
						System.out.println("CoDe==>" + coDetail.getInvoicedQty() + "=>" + balanceQty1 + "===>"
								+ alreadyInvoicedQty);
//						if (item.getQuantity().compareTo(balanceQty1) > 0) {
//							throw new IllegalArgumentException(
//									"Invoiced quantity cannot be greater than ordered quantity" + balanceQty1);
//						}

						// ? Safe to update now
						det.setInvoicedQty(newInvoicedQty);
						balanceQty = orderedQty.subtract(det.getInvoicedQty());
						det.setBalanceQty(balanceQty);
						// ? Set status based on comparison
						if (det.getInvoicedQty().compareTo(orderedQty) == 0) {
							det.setStatus("Closed");
						} else {
							det.setStatus("Open"); // or "Partial"
						}
						proformaInvoiceDetailRepo.save(det);
						List<CoDetail> getListCoDetails = coDetailRepo
								.findByProformaInvoiceDetailId(coDetail.getProformaInvoiceDetailId());
						if (!getListCoDetails.isEmpty()) {
							for (CoDetail co : getListCoDetails) {
								co.setBalanceQty(balanceQty);
								coDetailRepo.save(co);
							}
						}

						List<DeliveryNoteDetail> getListDeliveryNoteDetails = deliveryNoteDetailRepo
								.findByRowId(item.getRowId());
						if (!getListDeliveryNoteDetails.isEmpty()) {
							for (DeliveryNoteDetail co : getListDeliveryNoteDetails) {
								co.setBalanceQty(item.getQuantity().subtract(alreadyInvoicedQty));
								deliveryNoteDetailRepo.save(co);
							}
						}

					}
//					coDetail.setInvoicedQty(item.getInvoicedQty());
//					coDetail.setBalanceQty(balanceQty);
					coDetail.setInvoicedQty(item.getInvoicedQty());
					if (item.getProformaInvoiceDetailId() == null || item.getProformaInvoiceDetailId() <= 0) {
						coDetail.setBalanceQty(balQty);
					} else {
						coDetail.setBalanceQty(balanceQty);
					}
					// ******************************************************************************************
					coDetail.setItemCode(itemCode);
				}
			}

		}

		// ******************************************************************************************
		if (savedOrder.getProformaInvoiceHdrId() != null && savedOrder.getProformaInvoiceHdrId() > 0) {

//			// Proforma details
//			List<ProformaInvoiceDetail> proformaDetails = proformaInvoiceDetailRepo
//					.findByProformaInvoiceHdr_ProformaInvoiceHdrId(orderMaster.getProformaInvoiceHdrId());
//
//			boolean allFullyInvoiced = proformaDetails.stream().allMatch(pd -> {
//
//				return pd.getInvoicedQty() != null && pd.getInvoicedQty().compareTo(pd.getQuantity()) == 0;
//			});
//
//			if (allFullyInvoiced) {
//				ProformaInvoiceHdr hdr = proformaInvoiceHdrRepo.findById(orderMaster.getProformaInvoiceHdrId())
//						.orElseThrow(() -> new RuntimeException("Proforma header not found"));
//
//				hdr.setOrderStatus("Closed");
//				proformaInvoiceHdrRepo.save(hdr);
//			} else {
//				ProformaInvoiceHdr hdr = proformaInvoiceHdrRepo.findById(orderMaster.getProformaInvoiceHdrId())
//						.orElseThrow(() -> new RuntimeException("Proforma header not found"));
//
//				hdr.setOrderStatus("Open");
//				proformaInvoiceHdrRepo.save(hdr);
//			}

			// Proforma details
			List<ProformaInvoiceDetail> proformaDetails = proformaInvoiceDetailRepo
					.findByProformaInvoiceHdrId(orderMaster.getProformaInvoiceHdrId());

			boolean allFullyInvoiced = proformaDetails.stream().allMatch(
					pd -> pd.getInvoicedQty() != null && pd.getInvoicedQty().compareTo(pd.getQuantity()) == 0);

			// Fetch Proforma Header once
			ProformaInvoiceHdr hdr = proformaInvoiceHdrRepo.findById(orderMaster.getProformaInvoiceHdrId())
					.orElseThrow(() -> new RuntimeException("Proforma header not found"));

			if (allFullyInvoiced) {
				hdr.setOrderStatus("Closed");
			} else {
				hdr.setOrderStatus("Open");
			}
			proformaInvoiceHdrRepo.save(hdr);

			// Update RFQ status also
			Optional<RfqHdr> rfqHdrOpt = rfqHdrRepo.findById(hdr.getRfqHdrId());
			if (rfqHdrOpt.isPresent()) {
				RfqHdr rfqHdr = rfqHdrOpt.get();

				if (allFullyInvoiced) {
					rfqHdr.setOrderStatus("Closed");
				} else {
					rfqHdr.setOrderStatus("Open");
				}

				rfqHdrRepo.save(rfqHdr);
			}
		}
		// ******************************************************************************************
		savedOrder = coHdrRepo.save(savedOrder);
		// ******************************************************************************************
		if (savedOrder.getRowId() != null && savedOrder.getRowId() > 0) {

			// Proforma details
			List<DeliveryNoteDetail> proformaDetails = deliveryNoteDetailRepo.findByRowIdIn(
					savedOrder.getCoDetails().stream().map(CoDetail::getRowId).collect(Collectors.toList()));

			if (!proformaDetails.isEmpty()) {
				boolean allFullyInvoiced = proformaDetails.stream().allMatch(pd -> {

					return pd.getInvoicedQty() != null && pd.getInvoicedQty().compareTo(pd.getQuantity()) == 0;
				});

				if (allFullyInvoiced) {
					CoHdr hdr = coHdrRepo.findById(savedOrder.getRowId())
							.orElseThrow(() -> new RuntimeException("Co header not found"));

					hdr.setDnStatus("Closed");
					coHdrRepo.save(hdr);
				} else {
					CoHdr hdr = coHdrRepo.findById(savedOrder.getRowId())
							.orElseThrow(() -> new RuntimeException("Co header not found"));

					hdr.setDnStatus("Open");
					coHdrRepo.save(hdr);
				}
			}
		}
		// ******************************************************************************************

		savedOrder.setProductGroupMaster(group);
		List<CoDetail> coDetailDto = new ArrayList<CoDetail>();
		for (CoDetail co : savedOrder.getCoDetails()) {
			ProductCatalog productMaster = products.stream().filter(p -> p.getQuality().equals(co.getProductQuality()))
					.findFirst().orElse(null);
			if (productMaster != null) {
				co.setProduct(productMaster);
				coDetailDto.add(co);
			}
		}
		return savedOrder;
	}

	public CoHdr approveOrder(CoHdr cohdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users createdByOptinal = userRepository.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found!"));
		CoHdr existingCoHdr = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));
		existingCoHdr.setApprovedBy(createdByOptinal.getEmail());
		existingCoHdr.setApprovedDate(LocalDate.now());
		existingCoHdr.setOrderStatusId(3l);
		existingCoHdr = coHdrRepo.save(existingCoHdr);
		return existingCoHdr;
	}

	public CoHdr confirmOrder(CoHdr cohdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users createdByOptinal = userRepository.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found!"));
		CoHdr existingCoHdr = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));
		existingCoHdr.setConfirmedBy(createdByOptinal.getEmail());
		existingCoHdr.setConfirmedDate(LocalDate.now());
		existingCoHdr.setOrderStatusId(4l);

		if (!cohdr.getCoDetails().isEmpty() && cohdr.getCoDetails() != null) {
			for (CoDetail updatedDetail : cohdr.getCoDetails()) {
				existingCoHdr.getCoDetails().stream().filter(d -> d.getRowId().equals(updatedDetail.getRowId()))
						.findFirst().ifPresent(d -> {
							d.setConversionPoint(updatedDetail.getConversionPoint());
							d.setStatus("Open");
						});
			}
		}
		existingCoHdr = coHdrRepo.save(existingCoHdr);
		return existingCoHdr;
	}

	@Transactional
	public CoHdr cancelOrder(CoHdr cohdr) throws UnsupportedEncodingException, MessagingException {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		CoHdr existingCoHdr = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));

//		if (existingCoHdr.getOrderStatusId() == 7) {
//			throw new IllegalStateException(
//					"This order has already been moved to Production. Please refresh the page and verify the status.");
//		}
		if ("Export".equalsIgnoreCase(existingCoHdr.getOrderType())) {
			System.out.println("======================================== This is Export");
			Optional<ProformaInvoiceHdr> piHdrOpt = proformaInvoiceHdrRepo.findById(existingCoHdr.getProformaInvoiceHdrId());

			if (piHdrOpt.isPresent()) {
				System.out.println("======================================== This   PIHDR is present");
				
				ProformaInvoiceHdr piHdr = piHdrOpt.get(); 
				
				piHdr.setExportInvoiceCreated("No");
				piHdr.setOrderStatus("Open");
				piHdr.setExportInvoiceStatusId(30L);
				proformaInvoiceHdrRepo.save(piHdr);
			}

		}

		if (cohdr.getOrderStatusId() != null && cohdr.getOrderStatusId() == 1) {
			existingCoHdr.setOrderStatusId(1l);
		} else {
			if (existingCoHdr.getOrderStatusId() == 3 || existingCoHdr.getOrderStatusId() == 4
					|| existingCoHdr.getOrderStatusId() == 7) {

				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
				String poDate = existingCoHdr.getPurchaseDate().format(formatter);

				StringBuilder htmlContent = new StringBuilder();

				htmlContent
						.append("<html><body style='font-family: Arial, sans-serif; color: #333; line-height: 1.6;'>");

				htmlContent.append("<p>Dear User,</p>");

				htmlContent.append(
						"<p>An Order has been <strong>Cancelled</strong>. Please find the Cancellation details below.</p>");

				htmlContent.append("<p>");
				htmlContent.append("PO No : " + existingCoHdr.getPoNumber() + "<br>");
				htmlContent.append("PO Date : " + poDate + "<br>");
				htmlContent.append("Customer Name : " + existingCoHdr.getDealers().getCustomerName() + "<br>");
				htmlContent.append("Cancelled By : " + userName + "<br>");
				htmlContent.append("Remarks : " + cohdr.getCancelRemarks() + "<br>");
				htmlContent.append("</p>");

				htmlContent.append("<p>Regards,<br>");
				htmlContent.append("<strong>Sripathi Paper and Boards Pvt Ltd.</strong></p>");

				htmlContent.append("</body></html>");

				String sub = "Order Cancelled - Customer : " + existingCoHdr.getDealers().getCustomerName()
						+ " PO NO : " + existingCoHdr.getPoNumber();
				if (existingCoHdr.getCreateBy() != null && !existingCoHdr.getCreateBy().isEmpty())
					sendEmail(existingCoHdr.getCreateBy(), htmlContent, sub);
				if (existingCoHdr.getReviewedBy() != null && !existingCoHdr.getReviewedBy().isEmpty()
						&& !existingCoHdr.getCreateBy().trim().equalsIgnoreCase(existingCoHdr.getReviewedBy().trim()))
					sendEmail(existingCoHdr.getReviewedBy(), htmlContent, sub);
			}

			Optional<Users> createdByOptinal = userRepository.findByUserName(userName);
			Optional<ClientUsers> clientUsers = clientUserRepository.findByUserName(userName);

			Users createdBy = null;
			ClientUsers client = null;

			if (createdByOptinal.isPresent()) {
				createdBy = createdByOptinal.get();
				existingCoHdr.setCancelledBy(createdBy.getEmail());
			} else if (clientUsers.isPresent()) {
				client = clientUsers.get();
				existingCoHdr.setCancelledBy(client.getCustomer().getEmailId());
			}

			existingCoHdr.setCancelRemarks(cohdr.getCancelRemarks());
			existingCoHdr.setCancelledDate(LocalDate.now());
			existingCoHdr.setCancelledBy(userName);

			existingCoHdr.setOrderStatusId(5l);
			existingCoHdr.getCoDetails().forEach(det -> det.setStatus("Cancelled"));

			List<SoHdr> soHdrs = newSoHdrRepo.findByCoHdrId(existingCoHdr.getRowId());
			if (soHdrs != null && !soHdrs.isEmpty()) {
				for (SoHdr soHdr : soHdrs) {
					soHdr.setCancelRemarks(cohdr.getCancelRemarks());
					soHdr.setCancelledDate(LocalDate.now());
					soHdr.setCancelledBy(userName);

					soHdr.setOrderStatusId(5l);
					soHdr.getSoDetails().forEach(det -> det.setStatus("Cancelled"));
					newSoHdrRepo.save(soHdr);
				}
			}
		}
		return coHdrRepo.save(existingCoHdr);
	}

	@Transactional
	public SoHdr SoCancelOrder(SoHdr sohdr) throws UnsupportedEncodingException, MessagingException {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		SoHdr existingSoHdr = newSoHdrRepo.findById(sohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));

		CoHdr existingCoHdr = coHdrRepo.findById(existingSoHdr.getCoHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Order Id Not Found!"));

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		String poDate = existingCoHdr.getPurchaseDate().format(formatter);

		StringBuilder htmlContent = new StringBuilder();

		htmlContent.append("<html><body style='font-family: Arial, sans-serif; color: #333; line-height: 1.6;'>");

		htmlContent.append("<p>Dear User,</p>");

		htmlContent.append(
				"<p>An Order has been <strong>Cancelled</strong>. Please find the Cancellation details below.</p>");

		htmlContent.append("<p>");
		htmlContent.append("PO No : " + existingCoHdr.getPoNumber() + "<br>");
		htmlContent.append("PO Date : " + poDate + "<br>");
		htmlContent.append("Customer Name : " + existingCoHdr.getDealers().getCustomerName() + "<br>");
		htmlContent.append("Cancelled By : " + userName + "<br>");
		htmlContent.append("Remarks : " + sohdr.getCancelRemarks() + "<br>");
		htmlContent.append("</p>");

		htmlContent.append("<p>Regards,<br>");
		htmlContent.append("<strong>Sripathi Paper and Boards Pvt Ltd.</strong></p>");

		htmlContent.append("</body></html>");

		String sub = "Order Cancelled - Customer : " + existingCoHdr.getDealers().getCustomerName() + " PO NO : "
				+ existingCoHdr.getPoNumber();
		if (existingCoHdr.getCreateBy() != null && !existingCoHdr.getCreateBy().isEmpty())
			sendEmail(existingCoHdr.getCreateBy(), htmlContent, sub);
		if (existingCoHdr.getReviewedBy() != null && !existingCoHdr.getReviewedBy().isEmpty()
				&& !existingCoHdr.getCreateBy().trim().equalsIgnoreCase(existingCoHdr.getReviewedBy().trim()))
			sendEmail(existingCoHdr.getReviewedBy(), htmlContent, sub);

		Optional<Users> createdByOptinal = userRepository.findByUserName(userName);
		Users createdBy = null;
		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();
			existingSoHdr.setCancelledBy(createdBy.getEmail());
		}

		existingSoHdr.setCancelRemarks(sohdr.getCancelRemarks());
		existingSoHdr.setCancelledDate(LocalDate.now());
		existingSoHdr.setOrderStatusId(5l);
		existingSoHdr.getSoDetails().forEach(det -> det.setStatus("Cancelled"));

		existingSoHdr = newSoHdrRepo.save(existingSoHdr);

		// Find all SOs belonging to this CO
		List<SoHdr> soHdrList = newSoHdrRepo.findByCoHdrId(existingCoHdr.getRowId());

		boolean allCancelled = soHdrList.stream().allMatch(so -> Long.valueOf(5L).equals(so.getOrderStatusId()));

		if (allCancelled) {

			// Only if ALL split SOs are cancelled
			if (createdByOptinal.isPresent()) {
				createdBy = createdByOptinal.get();
				existingCoHdr.setCancelledBy(createdBy.getEmail());
			}
			existingCoHdr.setCancelRemarks(sohdr.getCancelRemarks());
			existingCoHdr.setCancelledDate(LocalDate.now());
			existingCoHdr.setOrderStatusId(5L);

			existingCoHdr.getCoDetails().forEach(det -> det.setStatus("Cancelled"));

		} else {

			// Cancel only CO lines mapped to this SO

			Set<Long> cancelledCoDetailIds = existingSoHdr.getSoDetails().stream().map(SoDetail::getRowId)
					.collect(Collectors.toSet());

			existingCoHdr.getCoDetails().forEach(coDet -> {

				if (cancelledCoDetailIds.contains(coDet.getRowId())) {
					coDet.setStatus("Cancelled");
				}
			});
		}

		coHdrRepo.save(existingCoHdr);

		return existingSoHdr;
	}

	public CoHdr updateOrderStatus(CoHdr updatedOrderDetails) {
		CoHdr existingOrderOptional = coHdrRepo.findById(updatedOrderDetails.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Co Hdr Id Not Found"));
		existingOrderOptional.setOrderStatusId(updatedOrderDetails.getOrderStatusId());
		existingOrderOptional = coHdrRepo.save(existingOrderOptional);
		Optional<StatusMaster> stats = statusMasterRepository.findById(existingOrderOptional.getOrderStatusId());
		if (stats.isPresent())
			existingOrderOptional.setStatusMaster(stats.get());
		return existingOrderOptional;
	}

	@Transactional
	public CoHdr readyForProduction(CoHdr cohdr) {
		CoHdr existingOrderOptional = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Co Hdr Id Not Found"));
		existingOrderOptional.setOrderStatusId(cohdr.getOrderStatusId());

		Map<String, List<CoDetail>> groupedDetails = existingOrderOptional.getCoDetails().stream()
				.collect(Collectors.groupingBy(detail -> detail.getUnit() + "_" + detail.getCcDate()));

		for (List<CoDetail> group : groupedDetails.values()) {
			SoHdr soHdr = new SoHdr();
			String soNo = sequenceNoForSoService.getNextOrderId(LocalDate.now());
			String prefixName = getPrefixName(existingOrderOptional.getOrderType(),
					existingOrderOptional.getDealers().getCustomerType());
			soHdr.setSoNo(prefixName + "-" + soNo);
			soHdr.setOrderId(existingOrderOptional.getOrderId());
			soHdr.setProductCategoryId(existingOrderOptional.getProductCategoryId());
			soHdr.setBillTo(existingOrderOptional.getBillTo());
			soHdr.setCompany(existingOrderOptional.getCompany());
			soHdr.setPoNumber(existingOrderOptional.getPoNumber());
			soHdr.setPurchaseDate(existingOrderOptional.getPurchaseDate());
			soHdr.setCustomer(existingOrderOptional.getCustomer());
			soHdr.setCustomers(existingOrderOptional.getCustomers());
			soHdr.setAddress1(existingOrderOptional.getAddress1());
			soHdr.setGstNumber1(existingOrderOptional.getGstNumber1());
			soHdr.setDealerDirectCustomer(existingOrderOptional.getDealerDirectCustomer());
			soHdr.setDealers(existingOrderOptional.getDealers());
			soHdr.setAddress2(existingOrderOptional.getAddress2());
			soHdr.setGstNumber2(existingOrderOptional.getGstNumber2());
			soHdr.setDeliveryAddress(existingOrderOptional.getDeliveryAddress());
			soHdr.setPaymentTerms(existingOrderOptional.getPaymentTerms());
			soHdr.setInsurance(existingOrderOptional.getInsurance());
			soHdr.setOrderType(existingOrderOptional.getOrderType());
			soHdr.setOrderStatusId(existingOrderOptional.getOrderStatusId());
			soHdr.setStatusMaster(existingOrderOptional.getStatusMaster());
			soHdr.setRemarks(existingOrderOptional.getRemarks());
			soHdr.setPaymentNote(existingOrderOptional.getPaymentNote());
			soHdr.setDeliveryTerms(existingOrderOptional.getDeliveryTerms());
			soHdr.setApprovedBy(existingOrderOptional.getApprovedBy());
			soHdr.setConfirmedBy(existingOrderOptional.getConfirmedBy());
			soHdr.setApprovedDate(existingOrderOptional.getApprovedDate());
			soHdr.setConfirmedDate(existingOrderOptional.getConfirmedDate());
			soHdr.setCancelRemarks(existingOrderOptional.getCancelRemarks());
			soHdr.setTransportBy(existingOrderOptional.getTransportBy());
			soHdr.setPolicyNo(existingOrderOptional.getPolicyNo());
			soHdr.setCancelledBy(existingOrderOptional.getCancelledBy());
			soHdr.setCancelledDate(existingOrderOptional.getCancelledDate());
			soHdr.setDeliveryAddress1(existingOrderOptional.getDeliveryAddress1());
			soHdr.setReviewedBy(existingOrderOptional.getReviewedBy());
			soHdr.setReviewedDate(existingOrderOptional.getReviewedDate());
			soHdr.setCreateBy(existingOrderOptional.getCreateBy());
			soHdr.setUnit(group.get(0).getUnit());
			soHdr.setCcDate(group.get(0).getCcDate());
			soHdr.setCoHdrId(cohdr.getRowId());

			List<SoDetail> soDetails = new ArrayList<>();
			int lineItemNo = 1;
			for (CoDetail coDetail : group) {
				SoDetail soDetail = new SoDetail();

				soDetail.setCoDetId(coDetail.getRowId());
				soDetail.setLineItemNo(lineItemNo++);
				soDetail.setProductQuality(coDetail.getProductQuality());
				soDetail.setGsm(coDetail.getGsm());
				soDetail.setSizeA(coDetail.getSizeA());
				soDetail.setSizeB(coDetail.getSizeB());
				soDetail.setGrain(coDetail.getGrain());
				soDetail.setModeOfPacking(coDetail.getModeOfPacking());
				soDetail.setUnit(coDetail.getUnit());
				soDetail.setQuantity(coDetail.getQuantity());
				soDetail.setBillingRate(coDetail.getBillingRate());
				soDetail.setHsnCode(coDetail.getHsnCode());
				soDetail.setTax(coDetail.getTax());
				soDetail.setCrDate(coDetail.getCrDate());
				soDetail.setSpecialInstructions(coDetail.getSpecialInstructions());
				soDetail.setColorShade(coDetail.getColorShade());
				soDetail.setProductCode(coDetail.getProductCode());
				soDetail.setNoOfSheets(coDetail.getNoOfSheets());
				soDetail.setReamWeight(coDetail.getReamWeight());
				soDetail.setCoreID(coDetail.getCoreID());
				soDetail.setReamOD(coDetail.getReamOD());
				soDetail.setComments(coDetail.getComments());
				soDetail.setPckType(coDetail.getPckType());
				soDetail.setItemCode(coDetail.getItemCode());
				soDetail.setCcDate(coDetail.getCcDate());
				soDetail.setStdPrice(coDetail.getStdPrice());
				soDetail.setFreightRebate(coDetail.getFreightRebate());
				soDetail.setReelRebate(coDetail.getReelRebate());
				soDetail.setDealerDiscount(coDetail.getDealerDiscount());
				soDetail.setAddDiscount(coDetail.getAddDiscount());
				soDetail.setOrderPrice(coDetail.getOrderPrice());
				soDetail.setGst(coDetail.getGst());
				soDetail.setNetAmt(coDetail.getNetAmt());
				soDetail.setProductId(coDetail.getProductId());
				soDetail.setSpecStatus(coDetail.getSpecStatus());
				soDetail.setNomenclature(coDetail.getNomenclature());
				soDetail.setStatus(coDetail.getStatus());

				soDetail.setSoHdr(soHdr);
				soDetails.add(soDetail);
			}

			soHdr.setSoDetails(soDetails);
			newSoHdrRepo.save(soHdr);
		}

		return coHdrRepo.save(existingOrderOptional);
	}

	private String getPrefixName(String orderType, String customerType) {
		String prefix = customerType.equalsIgnoreCase("Dealer") ? "D" : "C";
		if (orderType.equalsIgnoreCase("Domestic")) {
			return prefix + "D";
		} else if (orderType.equalsIgnoreCase("Export")) {
			return prefix + "E";
		}
		return "";
	}

	// -----------------------------------------------------------------

	@Transactional
	public Optional<SoHdrOld> getOrderById(Long orderId) {
		return orderMasterRepository.findById(orderId);
	}

	@Transactional
	public List<SoHdrOld> getAllOrders() {
		return orderMasterRepository.findByMachineName();
	}

	@Transactional
	public List<SoHdrOld> fetchAllOrders() {
		return orderMasterRepository.findOrders();
	}

	public List<SoHdrOld> getOrderDetails(SoHdrOld ord, Integer createdBy) {
		Specification<SoHdrOld> spec1 = SoHdrSpecs.ordFromDate(ord.getFromDate());
		Specification<SoHdrOld> spec2 = SoHdrSpecs.ordTillDate(ord.getToDate());
		if (createdBy != null) {
			return orderMasterRepository.findAll(Specification.where(spec1).and(spec2));
		} else {
			return orderMasterRepository.findAll(Specification.where(spec1).and(spec2));
		}
	}

	@Transactional
	public List<SoHdrOld> getOrdersByMachineNames(List<String> machineNames) {
		return orderMasterRepository.findByMachineNameIn(machineNames);
	}

	public List<SoHdrOld> getOrdersByUser() {
		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
		Users createdBy = null;
		List<SoHdrOld> orderMasterList = null;
		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();
		}
		int userId = createdBy.getUserId();
		int roleId = createdBy.getRoleId();
		String orderType = "Export";
		if (roleId == 12) {
			orderMasterList = orderMasterRepository.findOrdersByUserAndOrderType(userId, orderType);
		} else {
			orderMasterList = orderMasterRepository.findOrdersByUser(userId);
		}
		return orderMasterList;
	}

	public byte[] reportForOrderPreview(CoHdr s) throws JRException {
		try {
			Long coHdrId = s.getRowId() != null ? s.getRowId() : null;
			CoHdr coHdr = coHdrRepo.findById(coHdrId)
					.orElseThrow(() -> new RuntimeException("Order not found with id: " + coHdrId));

			List<CoDetail> coDetails = coHdr.getCoDetails();

			JRBeanCollectionDataSource tableDataSource = new JRBeanCollectionDataSource(
					coDetails.stream().map(detail -> {
						Map<String, Object> map = new HashMap<>();
						map.put("product", detail.getProductQuality());
						map.put("gsm", String.valueOf(detail.getGsm()));
						map.put("uom", detail.getUom());
						map.put("sizeA", String.valueOf(detail.getSizeA()));
						map.put("sizeB", String.valueOf(detail.getSizeB()));
						map.put("quantity", String.valueOf(detail.getQuantity()));
						map.put("crdd", detail.getCrDate() != null ? detail.getCrDate().toString() : "");
						map.put("ccDate", detail.getCcDate() != null ? detail.getCcDate().toString() : "");
						map.put("remarks", detail.getSpecialInstructions());
						map.put("basicPrice", String.valueOf(detail.getStdPrice()));
						map.put("unit", detail.getUnit());
						return map;
					}).collect(Collectors.toList()));

			Map<String, Object> parameters = new HashMap<>();
			parameters.put("orderType", coHdr.getOrderType());
			parameters.put("poNo", coHdr.getPoNumber());
			parameters.put("orderId", coHdr.getOrderId());
			parameters.put("productCategory",
					coHdr.getProductGroupMaster() != null ? coHdr.getProductGroupMaster().getGroupName() : "");
			parameters.put("poDate", coHdr.getPurchaseDate());
			parameters.put("dealerName", coHdr.getDealers() != null ? coHdr.getDealers().getCustomerName() : "");
			parameters.put("dealerGstNo", coHdr.getGstNumber2());
			parameters.put("insurance", coHdr.getInsurance());
			parameters.put("billTo", coHdr.getBillTo());
			parameters.put("dealerAddress", coHdr.getAddress2());
			parameters.put("transportBy", coHdr.getTransportBy());
			parameters.put("deliveryTerms", coHdr.getDeliveryTerms());
			parameters.put("paymentsTerms", coHdr.getPaymentTerms());
			parameters.put("deliveryAddress", coHdr.getDeliveryAddress());
			parameters.put("tableData", tableDataSource);

			InputStream jrxmlInput = getClass().getClassLoader()
					.getResourceAsStream("reports/OrderInvoicePreview.jrxml");
			JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlInput);
			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
			return byteArrayOutputStream.toByteArray();
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(
					"Error generating OrderPreviewPdf for rowId=" + s.getRowId() + ": " + e.getMessage(), e);
		}
	}
	public List<CoHdr> searchOrderDetailsForCustomer(CoHdr ord) {

		boolean flag = false;

		if (ord == null)
			return Collections.emptyList();

		List<Specification<CoHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(CoHdrSpecification.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(CoHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getOrderStatusId() != null && ord.getOrderStatusId() >= 0) {
			flag = ord.getOrderStatusId() == 5;
			specs.add(CoHdrSpecification.orderStatusId(ord.getOrderStatusId()));
		}
		if (ord.getProductCategoryId() != null && ord.getProductCategoryId() >= 0) {
			specs.add(CoHdrSpecification.productCategory(ord.getProductCategoryId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(CoHdrSpecification.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(CoHdrSpecification.ordTillDate(ord.getToDate()));
		}
		if (ord.getUnit() != null && !ord.getUnit().isEmpty()) {
			specs.add(CoHdrSpecification.unit(ord.getUnit()));
		}
		if (ord.getUserType() != null && !ord.getUserType().isEmpty()) {
			specs.add(CoHdrSpecification.userType(ord.getUserType()));
		}
		if (ord.getOrderType() != null && !ord.getOrderType().isEmpty()) {
			specs.add(CoHdrSpecification.orderType(ord.getOrderType()));
		}
		if (!flag) {
			specs.add(CoHdrSpecification.orderStatusNotEqual(5l));
		}

		Specification<CoHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		List<CoHdr> res = coHdrRepo.findAll(combinedSpec);

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
		if (clientUserOpt.isPresent()) {
			Long customerId = clientUserOpt.get().getCustomerId();
			return res.stream().filter(r -> Objects.equals(r.getDealerDirectCustomer(), customerId))
					.collect(Collectors.toList());
		}

		if (ord.isViewAllOrders())
			return res;

		Optional<Users> userOpt = userRepository.findByUserName(userName);
		if (userOpt.isPresent()) {
			Users user = userOpt.get();
			if (user.getRoleId() != 1) { // Non-admin user

				// ? New logic: Use the correct mapping query (no cross-mix)
				List<CoHdr> allowedCoHdrs = coHdrRepo.findOrdersByCustomerAndProductCategory(user.getUserId(),
						ord.getOrderStatusId());

				// Extract allowed order IDs
				Set<Long> allowedIds = allowedCoHdrs.stream().map(CoHdr::getRowId).collect(Collectors.toSet());

				// Filter search results based on allowed orders only
				return res.stream().filter(r -> allowedIds.contains(r.getRowId())).collect(Collectors.toList());
			}
		}

		return res;
	}

	@Transactional
	public synchronized CoHdr sendToProduction(CoHdr cohdr) {

		CoHdr existingOrderOptional = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Co Hdr Id Not Found"));
		existingOrderOptional.setOrderStatusId(cohdr.getOrderStatusId());

		Map<String, List<CoDetail>> groupedDetails = existingOrderOptional.getCoDetails().stream()
				.collect(Collectors.groupingBy(detail -> detail.getUnit() + "_" + detail.getCcDate()));

		for (List<CoDetail> group : groupedDetails.values()) {

			String unit = group.get(0).getUnit();
			LocalDate ccDate = group.get(0).getCcDate();

			Optional<SoHdr> existingSoHdrOpt = newSoHdrRepo.findByCoHdrIdAndUnitAndCcDate(cohdr.getRowId(), unit,
					ccDate);
			if (existingSoHdrOpt.isPresent()) {
				continue; // Skip this group entirely
			}
			SoHdr soHdr = new SoHdr();
			String soNo = sequenceNoForSoService.getNextOrderId(LocalDate.now());
			soHdr.setSoNo("SP" + "-" + soNo);
			soHdr.setOrderId(existingOrderOptional.getOrderId());
			soHdr.setProductCategoryId(existingOrderOptional.getProductCategoryId());
			soHdr.setBillTo(existingOrderOptional.getBillTo());
			soHdr.setCompany(existingOrderOptional.getCompany());
			soHdr.setPoNumber(existingOrderOptional.getPoNumber());
			soHdr.setPurchaseDate(existingOrderOptional.getPurchaseDate());
			soHdr.setCustomer(existingOrderOptional.getCustomer());
			soHdr.setCustomers(existingOrderOptional.getCustomers());
			soHdr.setAddress1(existingOrderOptional.getAddress1());
			soHdr.setGstNumber1(existingOrderOptional.getGstNumber1());
			soHdr.setDealerDirectCustomer(existingOrderOptional.getDealerDirectCustomer());
			soHdr.setDealers(existingOrderOptional.getDealers());
			soHdr.setAddress2(existingOrderOptional.getAddress2());
			soHdr.setGstNumber2(existingOrderOptional.getGstNumber2());
			soHdr.setDeliveryAddress(existingOrderOptional.getDeliveryAddress());
			soHdr.setPaymentTerms(existingOrderOptional.getPaymentTerms());
			soHdr.setInsurance(existingOrderOptional.getInsurance());
			soHdr.setOrderType(existingOrderOptional.getOrderType());
			soHdr.setOrderStatusId(existingOrderOptional.getOrderStatusId());
			soHdr.setStatusMaster(existingOrderOptional.getStatusMaster());
			soHdr.setRemarks(existingOrderOptional.getRemarks());
			soHdr.setPaymentNote(existingOrderOptional.getPaymentNote());
			soHdr.setDeliveryTerms(existingOrderOptional.getDeliveryTerms());
			soHdr.setApprovedBy(existingOrderOptional.getApprovedBy());
			soHdr.setConfirmedBy(existingOrderOptional.getConfirmedBy());
			soHdr.setApprovedDate(existingOrderOptional.getApprovedDate());
			soHdr.setConfirmedDate(existingOrderOptional.getConfirmedDate());
			soHdr.setCancelRemarks(existingOrderOptional.getCancelRemarks());
			soHdr.setTransportBy(existingOrderOptional.getTransportBy());
			soHdr.setPolicyNo(existingOrderOptional.getPolicyNo());
			soHdr.setCancelledBy(existingOrderOptional.getCancelledBy());
			soHdr.setCancelledDate(existingOrderOptional.getCancelledDate());
			soHdr.setDeliveryAddress1(existingOrderOptional.getDeliveryAddress1());
			soHdr.setReviewedBy(existingOrderOptional.getReviewedBy());
			soHdr.setReviewedDate(existingOrderOptional.getReviewedDate());
			soHdr.setCreateBy(existingOrderOptional.getCreateBy());
			soHdr.setUnit(group.get(0).getUnit());
			soHdr.setCcDate(group.get(0).getCcDate());
			soHdr.setCoHdrId(cohdr.getRowId());
			soHdr.setUserType(existingOrderOptional.getUserType());

			List<SoDetail> soDetails = new ArrayList<>();
			int lineItemNo = 1;
			for (CoDetail coDetail : group) {
				SoDetail soDetail = new SoDetail();
				soDetail.setLineItemNo(lineItemNo++);
				soDetail.setCoDetId(coDetail.getRowId());
				soDetail.setProductQuality(coDetail.getProductQuality());
				soDetail.setGsm(coDetail.getGsm());
				soDetail.setSizeA(coDetail.getSizeA());
				soDetail.setSizeB(coDetail.getSizeB());
				soDetail.setGrain(coDetail.getGrain());
				soDetail.setModeOfPacking(coDetail.getModeOfPacking());
				soDetail.setUnit(coDetail.getUnit());
				soDetail.setQuantity(coDetail.getQuantity());
				soDetail.setBillingRate(coDetail.getBillingRate());
				soDetail.setHsnCode(coDetail.getHsnCode());
				soDetail.setTax(coDetail.getTax());
				soDetail.setCrDate(coDetail.getCrDate());
				soDetail.setSpecialInstructions(coDetail.getSpecialInstructions());
				soDetail.setColorShade(coDetail.getColorShade());
				soDetail.setProductCode(coDetail.getProductCode());
				soDetail.setNoOfSheets(coDetail.getNoOfSheets());
				soDetail.setReamWeight(coDetail.getReamWeight());
				soDetail.setCoreID(coDetail.getCoreID());
				soDetail.setReamOD(coDetail.getReamOD());
				soDetail.setComments(coDetail.getComments());
				soDetail.setPckType(coDetail.getPckType());
				soDetail.setItemCode(coDetail.getItemCode());
				soDetail.setCcDate(coDetail.getCcDate());
				soDetail.setStdPrice(coDetail.getStdPrice());
				soDetail.setFreightRebate(coDetail.getFreightRebate());
				soDetail.setReelRebate(coDetail.getReelRebate());
				soDetail.setDealerDiscount(coDetail.getDealerDiscount());
				soDetail.setAddDiscount(coDetail.getAddDiscount());
				soDetail.setOrderPrice(coDetail.getOrderPrice());
				soDetail.setGst(coDetail.getGst());
				soDetail.setNetAmt(coDetail.getNetAmt());
				soDetail.setProductId(coDetail.getProductId());
				soDetail.setSpecStatus(coDetail.getSpecStatus());
				soDetail.setNomenclature(coDetail.getNomenclature());
				soDetail.setConversionPoint(coDetail.getConversionPoint());
				soDetail.setStatus(coDetail.getStatus());
				soDetail.setUom(coDetail.getUom());
				soDetail.setProformaInvoiceDetailId(coDetail.getProformaInvoiceDetailId());
				soDetail.setInvoicedQty(coDetail.getInvoicedQty());
				soDetail.setInvoicedQtyForDn(coDetail.getInvoicedQtyForDn());
				soDetail.setSubProductId(coDetail.getSubProductId());
				soDetail.setBaseGsr(coDetail.getBaseGsr());
				soDetail.setIncentiveAmount(coDetail.getIncentiveAmount());

				soDetail.setSoHdr(soHdr);
				soDetails.add(soDetail);
			}

			soHdr.setSoDetails(soDetails);
			soHdr = newSoHdrRepo.save(soHdr);

			SoHdr soHdrOpt = newSoHdrRepo.findById(soHdr.getRowId())
					.orElseThrow(() -> new IllegalArgumentException("So Hdr ID Not Found"));
			soHdrOpt.setOrderStatusId(7l);

			if (soHdrOpt.getUnit().equalsIgnoreCase("PM 2") || soHdrOpt.getUnit().equalsIgnoreCase("PM 4")) {
				List<TPoInput> pos = new ArrayList<TPoInput>();
				for (SoDetail soDetail : soHdrOpt.getSoDetails()) {
					Optional<TPoInput> getExistPo = tPoInputRepo.findByIndentNoAndLineNo(soHdrOpt.getSoNo(),
							soDetail.getLineItemNo());
					if (getExistPo.isPresent())
						continue;
					TPoInput po = new TPoInput();
					po.setIndentNo(soHdrOpt.getSoNo());
					po.setLineNo(soDetail.getLineItemNo());
					po.setIndentDate(soHdrOpt.getPurchaseDate().atStartOfDay());
					Integer gsm = soDetail.getGsm().intValue();
					po.setGsm(gsm.toString());
					po.setMaterial(soDetail.getItemCode());
					po.setItemCode(soDetail.getProductCode());
					String itemName = ((soDetail.getProductQuality() != null
							&& !soDetail.getProductQuality().trim().isEmpty()) ? soDetail.getProductQuality() : "");
					po.setItemName(itemName != null && itemName.length() > 50 ? itemName.substring(0, 50) : itemName);
					po.setLength(soDetail.getSizeB());
					po.setWidth(soDetail.getSizeA()); // Doubt
					if (soDetail.getGrain() != null && !soDetail.getGrain().isEmpty()) {
						po.setGrain(soDetail.getGrain().substring(0, 1));
					} else
						po.setGrain(soDetail.getGrain());
					if (soDetail.getModeOfPacking().equalsIgnoreCase("Reel")) {
						po.setPackingType(soDetail.getModeOfPacking());
					} else {
						po.setPackingType(soDetail.getPckType());
					}

					po.setOrderQty(soDetail.getQuantity());
					po.setMillCode(soHdrOpt.getUnit());

					String customerCode = ((soHdrOpt.getCustomers() != null
							&& soHdrOpt.getCustomers().getCustomerCode() != null
							&& !soHdrOpt.getCustomers().getCustomerCode().trim().isEmpty())
									? soHdrOpt.getCustomers().getCustomerCode()
									: "");
					po.setCustomerCode(customerCode); // Doubt

					String customerName = ((soHdrOpt.getCustomers() != null
							&& soHdrOpt.getCustomers().getCustomerName() != null
							&& !soHdrOpt.getCustomers().getCustomerName().trim().isEmpty())
									? soHdrOpt.getCustomers().getCustomerName()
									: "");
					po.setCustomerName(
							customerName != null && customerName.length() > 150 ? customerName.substring(0, 150)
									: customerName);

					String supplierCode = ((soHdrOpt.getDealers() != null
							&& soHdrOpt.getDealers().getCustomerCode() != null
							&& !soHdrOpt.getDealers().getCustomerCode().trim().isEmpty())
									? soHdrOpt.getDealers().getCustomerCode()
									: "");
					po.setSupplierCode(supplierCode);

					String supplierName = ((soHdrOpt.getDealers() != null
							&& soHdrOpt.getDealers().getCustomerName() != null
							&& !soHdrOpt.getDealers().getCustomerName().trim().isEmpty())
									? soHdrOpt.getDealers().getCustomerName()
									: "");
					po.setSupplierName(
							supplierName != null && supplierName.length() > 150 ? supplierName.substring(0, 150)
									: supplierName);

					po.setOrderType(soHdrOpt.getOrderType());
					po.setScheduleDate(soHdrOpt.getConfirmedDate().atStartOfDay()); // Doubt
					po.setReamWt(soDetail.getReamWeight());
					po.setNoOfSheets(soDetail.getNoOfSheets());
					po.setPoNo(soHdrOpt.getPoNumber());
					po.setPoDate(soHdrOpt.getPurchaseDate().atStartOfDay());
					po.setCoreId(soDetail.getCoreID());
					po.setReelOd(soDetail.getReamOD());

					String remarks1 = (soHdrOpt.getRemarks() != null ? soHdrOpt.getRemarks() : "");
					po.setRemarks1(remarks1.length() > 250 ? remarks1.substring(0, 250) : remarks1); // Doubt

					Optional<ProductGroupMaster> prodCat = productGroupMasterRepo
							.findById(soHdrOpt.getProductCategoryId());
					if (prodCat.isPresent())
						po.setProductType(prodCat.get().getGroupName()); // Doubt
					LocalDateTime createdOn = soDetail.getCreatedOn() != null ? soDetail.getCreatedOn()
							: LocalDateTime.now();
					po.setCreatedDate(createdOn);
					po.setColor(soDetail.getColorShade());
					po.setBilltoCode(soHdrOpt.getBillTo());

					LocalDate ccDate1 = soDetail.getCcDate();
					po.setDeliveryDate(ccDate1 != null ? ccDate1.toString() : null);

					DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");

					StringBuilder remarksBuilder = new StringBuilder("");

					// Append special instructions (if any)
					if (soDetail.getSpecialInstructions() != null && !soDetail.getSpecialInstructions().isEmpty()) {
						remarksBuilder.append(soDetail.getSpecialInstructions());
					}

					// Append delivery address
					String baseAddress = soHdrOpt.getDeliveryAddress1().equalsIgnoreCase("Others")
							? soHdrOpt.getDeliveryAddress()
							: soHdrOpt.getDeliveryAddress1();
					if (remarksBuilder.length() > 0)
						remarksBuilder.append(", "); // separator
					remarksBuilder.append(baseAddress);

					// Append CC date (if available)
					if (ccDate1 != null) {
						String strDate = ccDate1.format(dateFormat);
						remarksBuilder.append(", DLY-").append(strDate);
					}

					// Set concatenated remarks to PO
					po.setRemarks(remarksBuilder.toString().length() > 250 ? remarksBuilder.toString().substring(0, 250)
							: remarksBuilder.toString());

					// Optionally, if you want city separately (without remarks)
					String city = baseAddress + (ccDate1 != null ? ", DLY-" + ccDate1.format(dateFormat) : "");
					po.setCity(city.length() > 250 ? city.substring(0, 250) : city);
					po.setCutter(soDetail.getConversionPoint());
					pos.add(po);
				}
				tPoInputRepo.saveAll(pos);
			}
		}

		return coHdrRepo.save(existingOrderOptional);
	}

	public CoHdr updateOrderNo(CoHdr cohdr) {
		CoHdr hdr = coHdrRepo.findById(cohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("Co Hdr Id Not Found"));

		hdr.setOrderId(cohdr.getOrderId());
		return coHdrRepo.save(hdr);
	}

	public List<LoadOptionsDto> getOrderStatus() {
		return statusMasterRepository.findAll().stream()
				.map(p -> new LoadOptionsDto(p.getStatusId(), p.getStatusName())).collect(Collectors.toList());
	}

	public List<CoHdr> getOrderByUserIdAndDateRange(Long orderStatusId, LocalDate lastWeekDate, LocalDate today) {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);
		if (clientUser.isPresent()) {
			return coHdrRepo.findByDealerDirectCustomerAndPurchaseDateBetweenOrderByRowIdDesc(
					clientUser.get().getCustomerId(), lastWeekDate, today);
		}

		Optional<Users> user = userRepository.findByUserName(userName);
		if (user.isPresent() && user.get().getRoleId() != 1) {
			return coHdrRepo.findOrdersByCustomerAndProductCategoryAndDate(user.get().getUserId(), orderStatusId,
					lastWeekDate, today);
		}

		if (orderStatusId != null && orderStatusId >= 0) {
			return coHdrRepo.findByOrderStatusIdNotAndPurchaseDateBetweenOrderByRowIdDesc(orderStatusId, lastWeekDate,
					today);
		}

		return coHdrRepo.findAllByPurchaseDateBetweenOrderByRowIdDesc(lastWeekDate, today);
	}

	public List<CoHdr> getOrderByUserId(Long orderStatusId) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
//		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);
//		if (clientUser.isPresent()) {
//			return coHdrRepo.findByDealerDirectCustomerOrderByRowIdDesc(clientUser.get().getCustomerId());
//		}
		LocalDate sevenDaysAgo = LocalDate.now().minusDays(3);

		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);

		if (clientUser.isPresent()) {
			return coHdrRepo.findByDealerDirectCustomerAndPurchaseDateGreaterThanEqualOrderByRowIdDesc(
					clientUser.get().getCustomerId(), sevenDaysAgo);
		}

		Optional<Users> user = userRepository.findByUserName(userName);
		if (user.isPresent() && user.get().getRoleId() != 1) {
			return coHdrRepo.findOrdersByCustomerAndProductCategory(user.get().getUserId(), orderStatusId);
		}

		if (orderStatusId != null && orderStatusId >= 0) {
			return coHdrRepo.findByOrderStatusIdOrderByRowIdDesc(orderStatusId);
		}

		return coHdrRepo.findAllByOrderByRowIdDesc();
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

	public StreamingResponseBody writeExcel(CoHdr coHdr) {
		List<Long> customerOrderIds = new ArrayList<Long>();
		if (coHdr.getFromDate() != null) {
			customerOrderIds = searchOrderDetailsForCustomer(coHdr).stream().map(item -> item.getRowId())
					.collect(Collectors.toList());
		} else {
			customerOrderIds = coHdrRepo.findByOrderStatusIdNot(5l).stream().map(item -> item.getRowId())
					.collect(Collectors.toList());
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
			Sheet sheet = book.createSheet("Order Register");
			String[] headers = { "Po Date", "Po No", "Dealer's Name", "Dealer's Addr.", "Dealer's Gst No",
					"Customer's Name", "Customer's Addr.", "Customer's Gst No", "Delivery Addr.", "Gst No",
					"Order Type", "Product Category", "Order Id", "Bill To", "Transport By", "Insurance", "Policy No",
					"Order Status", "Payment Terms", "Delivery Terms", "Review Remarks", "Created By", "Created On",
					"Reviewed By", "Reviewed On", "Confirmed By", "Confirmed On", "Cancelled By", "Cancelled On",
					"Cancel Remarks", "Unit", "Product", "Packing Type", "GSM", "Size A", "Size B", "Quantity",
					"CR Date", "Grain", "No Of Sheet", "Ream Weight", "Mode Of Packing", "Core Internal Dia.",
					"Reel Outer Dia. (CM)", "Special Instruction", "CC Date", "Item Code", "Product Code", "Gst",
					"Basic Price", "Line Item No", "Conversion Point", "Color Shade", "Nomenclature", "HSN CODE",
					"SO NO" };
			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
				sheet.autoSizeColumn(i);
			}
			System.out.println("Length of COHdr id===>" + customerOrderIds.size());
			if (customerOrderIds.size() > 0) {
				List<CoDetail> coDetails = coDetailRepo.findByCoHdr_RowIdIn(new HashSet<>(customerOrderIds));
				for (CoDetail coDetail : coDetails) {
					Row row = sheet.createRow(rowNum++);
					setCellValueForDate(row, 0, coDetail.getCoHdr().getPurchaseDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 1, coDetail.getCoHdr().getPoNumber());
					setCellValue(row, 2, coDetail.getCoHdr().getDealers().getCustomerName());
					setCellValue(row, 3, coDetail.getCoHdr().getDealers().getCustomerAddress());
					setCellValue(row, 4, coDetail.getCoHdr().getDealers().getCustomerGst());
					setCellValue(row, 5, coDetail.getCoHdr().getCustomers().getCustomerName());
					setCellValue(row, 6, coDetail.getCoHdr().getCustomers().getCustomerAddress());
					setCellValue(row, 7, coDetail.getCoHdr().getCustomers().getCustomerGst());
					setCellValue(row, 8,
							"Others".equalsIgnoreCase(coDetail.getCoHdr().getDeliveryAddress1())
									? coDetail.getCoHdr().getDeliveryAddress()
									: coDetail.getCoHdr().getDeliveryAddress1());
					setCellValue(row, 9, coDetail.getCoHdr().getGstNo());
					setCellValue(row, 10, coDetail.getCoHdr().getOrderType());
					setCellValue(row, 11, coDetail.getCoHdr().getProductGroupMaster().getGroupName());
					setCellValue(row, 12, coDetail.getCoHdr().getOrderId());
					setCellValue(row, 13, coDetail.getCoHdr().getBillTo());
					setCellValue(row, 14, coDetail.getCoHdr().getTransportBy());
					setCellValue(row, 15, coDetail.getCoHdr().getInsurance());
					setCellValue(row, 16, coDetail.getCoHdr().getPolicyNo());
					setCellValue(row, 17, coDetail.getCoHdr().getStatusMaster().getStatusName());
					setCellValue(row, 18, coDetail.getCoHdr().getPaymentTerms());
					setCellValue(row, 19, coDetail.getCoHdr().getDeliveryTerms());
					setCellValue(row, 20, coDetail.getCoHdr().getRemarks());
					setCellValue(row, 21, coDetail.getCoHdr().getCreateBy());
					setCellValueForDate(row, 22, coDetail.getCoHdr().getCreatedOn(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 23, coDetail.getCoHdr().getReviewedBy());
					setCellValueForDate(row, 24, coDetail.getCoHdr().getReviewedDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 25, coDetail.getCoHdr().getConfirmedBy());
					setCellValueForDate(row, 26, coDetail.getCoHdr().getConfirmedDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 27, coDetail.getCoHdr().getCancelledBy());
					setCellValueForDate(row, 28, coDetail.getCoHdr().getCancelledDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 29, coDetail.getCoHdr().getCancelledBy());
					setCellValue(row, 30, coDetail.getUnit());
					setCellValue(row, 31, coDetail.getProduct().getQuality());
					setCellValue(row, 32, coDetail.getModeOfPacking());
					setCellValueForNumber(row, 33, coDetail.getGsm().doubleValue());
					setCellValueForNumber(row, 34, coDetail.getSizeA().doubleValue());
					setCellValueForNumber(row, 35,
							(coDetail.getSizeB() != null ? coDetail.getSizeB().doubleValue() : 0));
					setCellValueForNumber(row, 36, coDetail.getQuantity().doubleValue());
					setCellValueForDate(row, 37, coDetail.getCrDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 38, coDetail.getGrain());
					setCellValueForNumber(row, 39, coDetail.getNoOfSheets());
					setCellValueForNumber(row, 40, coDetail.getReamWeight());
					setCellValue(row, 41, coDetail.getPckType());
					setCellValueForNumber(row, 42, coDetail.getCoreID());
					setCellValueForNumber(row, 43, coDetail.getReamOD());
					setCellValue(row, 44, coDetail.getSpecialInstructions());
					setCellValueForDate(row, 45, coDetail.getCcDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 46, coDetail.getItemCode());
					setCellValue(row, 47, coDetail.getProductCode());
					setCellValueForNumber(row, 48, coDetail.getGst());
					setCellValueForNumber(row, 49, coDetail.getStdPrice());
					setCellValueForNumber(row, 50, coDetail.getLineItemNo());
					setCellValue(row, 51, coDetail.getConversionPoint());
					setCellValue(row, 52, coDetail.getColorShade());
					setCellValue(row, 53, coDetail.getNomenclature());
					setCellValue(row, 54, coDetail.getHsnCode());
					if (coDetail.getCoHdr().getOrderStatusId() == 7
							&& coDetail.getCoHdr().getProductCategoryId() == 1) {
						setCellValue(row, 55, getFirstSoNo(coDetail.getCoHdr().getRowId(), coDetail.getItemCode(),
								coDetail.getCrDate()));
					} else {
						setCellValue(row, 55, "");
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

	public String getFirstSoNo(Long coHdrId, String itemCode, LocalDate crDate) {
		return soHdrRepo.findSoNosByCoHdrIdAndItemCodeAndCrDate(coHdrId, itemCode, crDate).stream().findFirst()
				.orElse("");
	}

	public List<CoHdr> getUnitWiseOrderForCustomer(Long orderStatusId) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);
		if (clientUser.isPresent()) {
			return new ArrayList<CoHdr>();
		}

		Optional<Users> user = userRepository.findByUserName(userName);
		if (user.isPresent() && user.get().getRoleId() != 1) {

			List<String> machines = Arrays.stream(user.get().getMachineName().split(",")).map(String::trim)
					.collect(Collectors.toList());

			return coHdrRepo.findByOrderStatusAndMachines(orderStatusId, machines);

		}

		if (orderStatusId != null && orderStatusId >= 0) {
			return coHdrRepo.findByOrderStatusIdOrderByRowIdDesc(orderStatusId);
		}

		return coHdrRepo.findAllByOrderByRowIdDesc();
	}

	public List<CoHdr> searchUnitWiseOrderDetailsForCustomer(CoHdr ord) {

		boolean flag = false;

		if (ord == null)
			return Collections.emptyList();

		List<Specification<CoHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(CoHdrSpecification.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(CoHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getOrderStatusId() != null && ord.getOrderStatusId() >= 0) {
			flag = ord.getOrderStatusId() == 5;
			specs.add(CoHdrSpecification.orderStatusId(ord.getOrderStatusId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(CoHdrSpecification.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(CoHdrSpecification.ordTillDate(ord.getToDate()));
		}
		if (ord.getUnit() != null && !ord.getUnit().isEmpty()) {
			specs.add(CoHdrSpecification.unit(ord.getUnit()));
		}
		if (ord.getUserType() != null && !ord.getUserType().isEmpty()) {
			specs.add(CoHdrSpecification.userType(ord.getUserType()));
		}
		if (!flag) {
			specs.add(CoHdrSpecification.orderStatusNotEqual(5l));
		}

		Specification<CoHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		List<CoHdr> res = coHdrRepo.findAll(combinedSpec);

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
		if (clientUserOpt.isPresent()) {
			return new ArrayList<CoHdr>();
		}

		Optional<Users> userOpt = userRepository.findByUserName(userName);
		if (userOpt.isPresent() && userOpt.get().getRoleId() != 1) {
			Users user = userOpt.get();
			List<String> machines = Arrays.stream(user.getMachineName().split(",")).map(String::trim)
					.collect(Collectors.toList());

			List<CoHdr> allowedHdrs = coHdrRepo.findByOrderStatusAndMachines(ord.getOrderStatusId(), machines);

			Set<Long> allowedIds = allowedHdrs.stream().map(CoHdr::getRowId).collect(Collectors.toSet());

			return res.stream().filter(r -> allowedIds.contains(r.getRowId())).collect(Collectors.toList());
		}

		return res;
	}

	public List<CoDetail> getBasicPriceForOrder(CustomerOrderPriceDTO dto) {
		String region = dto.getBillTo().equalsIgnoreCase("Self")
				? customerRepository.findById(dto.getDealerDirectCustomer()).get().getRegion()
				: customerRepository.findById(dto.getCustomer()).get().getRegion();

		Long getDealerOrCustomerId = dto.getBillTo().equalsIgnoreCase("Self") ? dto.getDealerDirectCustomer()
				: dto.getCustomer();

		Optional<PriceListMapping> priceListMapping = priceListMappingRepo
				.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, dto.getProductCategoryId());

		for (CoDetail codetail : dto.getCoDetails()) {
			ProductCatalog product = productRepository.findAll().stream()
					.filter(p -> p.getQuality().equals(codetail.getProductQuality())).findFirst()
					.orElseThrow(() -> new IllegalArgumentException("Product Id Not Found"));

			LocalDate purchaseDate = (codetail.getCoHdr() != null && codetail.getCoHdr().getPurchaseDate() != null)
					? codetail.getCoHdr().getPurchaseDate()
					: LocalDate.now();

			Double stdPrice = getBasicPrice(region, product.getId(), codetail.getGsm(), priceListMapping, purchaseDate);
//			Double stdPriceSivakasi = getBasicPrice(region, product.getId(), codetail.getGsm(), priceListMapping, purchaseDate);
//			codetail.setStdPrice(50d);

			codetail.setStdPrice(stdPrice);
			codetail.setGst(Double.parseDouble(product.getGstPercentage()));
			codetail.setQuantity1(codetail.getQuantity());
		}
		return dto.getCoDetails();
	}

	public CoHdr findByCoHdrId(Long rowId) {
		return coHdrRepo.findById(rowId).orElseThrow(() -> new IllegalArgumentException("Co Hdr Id Not Found"));
	}

	public List<CoHdr> getExportOrder(String orderType, String dnStatus) {
		return coHdrRepo.findByOrderTypeAndDnStatusOrderByRowIdDesc(orderType, dnStatus);
	}

	public List<CoHdr> getConfirmedAndStpData(List<Long> orderStatusIds) {
		LocalDate endDate = LocalDate.now(); // today
		LocalDate startDate = endDate.minusDays(7); // last 7 days
		return coHdrRepo.findByOrderStatusIdInAndPurchaseDateBetweenOrderByPurchaseDateDesc(orderStatusIds, startDate,
				endDate);
	}

	public List<CoHdr> searchConfirmedAndStpData(CoHdr ord) {

		if (ord == null)
			return Collections.emptyList();

		List<Specification<CoHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(CoHdrSpecification.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(CoHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getOrderStatusIds() != null && ord.getOrderStatusIds().size() > 0) {
			specs.add(CoHdrSpecification.orderStatusIds(ord.getOrderStatusIds()));
		}
		if (ord.getFromDate() != null) {
			specs.add(CoHdrSpecification.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(CoHdrSpecification.ordTillDate(ord.getToDate()));
		}
		if (ord.getUnit() != null && !ord.getUnit().isEmpty()) {
			specs.add(CoHdrSpecification.unit(ord.getUnit()));
		}

		Specification<CoHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return coHdrRepo.findAll(combinedSpec);
	}

	public CoHdr updateOrderHdr(CoHdr orderMaster) {
		try {
			Optional<CoHdr> orderById = coHdrRepo.findById(orderMaster.getRowId());

			CoHdr existingOrder = orderById.get();
			CoHdrTransaction txn = new CoHdrTransaction();

			txn.setCoHdrId(existingOrder.getRowId());
			txn.setOrderId(existingOrder.getOrderId());
			txn.setProformaInvoiceHdrId(existingOrder.getProformaInvoiceHdrId());
			txn.setCompanyId(existingOrder.getCompanyId());
			txn.setCompanyLocation(existingOrder.getCompanyLocation());
			txn.setProductCategoryId(existingOrder.getProductCategoryId());
			txn.setBillTo(existingOrder.getBillTo());
			txn.setCompany(existingOrder.getCompany());
			txn.setUnit(existingOrder.getUnit());
			txn.setPoNumber(existingOrder.getPoNumber());
			txn.setPurchaseDate(existingOrder.getPurchaseDate());
			txn.setCustomer(existingOrder.getCustomer());
			txn.setAddress1(existingOrder.getAddress1());
			txn.setGstNumber1(existingOrder.getGstNumber1());
			txn.setDealerDirectCustomer(existingOrder.getDealerDirectCustomer());
			txn.setAddress2(existingOrder.getAddress2());
			txn.setGstNumber2(existingOrder.getGstNumber2());
			txn.setDeliveryAddress(existingOrder.getDeliveryAddress());
			txn.setPaymentTerms(existingOrder.getPaymentTerms());
			txn.setInsurance(existingOrder.getInsurance());
			txn.setOrderType(existingOrder.getOrderType());
			txn.setOrderStatusId(existingOrder.getOrderStatusId());
			txn.setRemarks(existingOrder.getRemarks());
			txn.setPaymentNote(existingOrder.getPaymentNote());
			txn.setDeliveryTerms(existingOrder.getDeliveryTerms());
			txn.setApprovedBy(existingOrder.getApprovedBy());
			txn.setConfirmedBy(existingOrder.getConfirmedBy());
			txn.setApprovedDate(existingOrder.getApprovedDate());
			txn.setConfirmedDate(existingOrder.getConfirmedDate());
			txn.setCancelRemarks(existingOrder.getCancelRemarks());
			txn.setTransportBy(existingOrder.getTransportBy());
			txn.setPolicyNo(existingOrder.getPolicyNo());
			txn.setCancelledBy(existingOrder.getCancelledBy());
			txn.setCancelledDate(existingOrder.getCancelledDate());
			txn.setDeliveryAddress1(existingOrder.getDeliveryAddress1());
			txn.setReviewedBy(existingOrder.getReviewedBy());
			txn.setReviewedDate(existingOrder.getReviewedDate());
			txn.setCreateBy(existingOrder.getCreateBy());
			txn.setGstNo(existingOrder.getGstNo());
			txn.setUserType(existingOrder.getUserType());
			txn.setDnStatus(existingOrder.getDnStatus());
			txn.setInvoiceStatus(existingOrder.getInvoiceStatus());

			coHdrTransactionRepo.save(txn);

			List<CoDetailTransaction> txnDetails = new ArrayList<>();
			for (CoDetail detail : existingOrder.getCoDetails()) {
				CoDetailTransaction detailTxn = new CoDetailTransaction();

				detailTxn.setCoDetId(detail.getRowId());
				detailTxn.setProductQuality(detail.getProductQuality());
				detailTxn.setGsm(detail.getGsm());
				detailTxn.setSizeA(detail.getSizeA());
				detailTxn.setSizeB(detail.getSizeB());
				detailTxn.setExportPrice(detail.getExportPrice());
				detailTxn.setGrain(detail.getGrain());
				detailTxn.setModeOfPacking(detail.getModeOfPacking());
				detailTxn.setUnit(detail.getUnit());
				detailTxn.setQuantity(detail.getQuantity());
				detailTxn.setBalanceQty(detail.getBalanceQty());
				detailTxn.setBalanceQtyForDn(detail.getBalanceQtyForDn());
				detailTxn.setBillingRate(detail.getBillingRate());
				detailTxn.setHsnCode(detail.getHsnCode());
				detailTxn.setTax(detail.getTax());
				detailTxn.setCrDate(detail.getCrDate());
				detailTxn.setSpecialInstructions(detail.getSpecialInstructions());
				detailTxn.setColorShade(detail.getColorShade());
				detailTxn.setProductCode(detail.getProductCode());
				detailTxn.setNoOfSheets(detail.getNoOfSheets());
				detailTxn.setReamWeight(detail.getReamWeight());
				detailTxn.setCoreID(detail.getCoreID());
				detailTxn.setReamOD(detail.getReamOD());
				detailTxn.setComments(detail.getComments());
				detailTxn.setPckType(detail.getPckType());
				detailTxn.setLineItemNo(detail.getLineItemNo());
				detailTxn.setItemCode(detail.getItemCode());
				detailTxn.setCcDate(detail.getCcDate());
				detailTxn.setStdPrice(detail.getStdPrice());
				detailTxn.setFreightRebate(detail.getFreightRebate());
				detailTxn.setReelRebate(detail.getReelRebate());
				detailTxn.setDealerDiscount(detail.getDealerDiscount());
				detailTxn.setAddDiscount(detail.getAddDiscount());
				detailTxn.setOrderPrice(detail.getOrderPrice());
				detailTxn.setGst(detail.getGst());
				detailTxn.setNetAmt(detail.getNetAmt());
				detailTxn.setProductId(detail.getProductId());
				detailTxn.setSpecStatus(detail.getSpecStatus());
				detailTxn.setNomenclature(detail.getNomenclature());
				detailTxn.setConversionPoint(detail.getConversionPoint());
				detailTxn.setIncentiveAmount(detail.getIncentiveAmount());
				detailTxn.setUom(detail.getUom());
				detailTxn.setSubProductId(detail.getSubProductId());
				detailTxn.setProformaInvoiceDetailId(detail.getProformaInvoiceDetailId());
				detailTxn.setInvoicedQty(detail.getInvoicedQty());
				detailTxn.setInvoicedQtyForDn(detail.getInvoicedQtyForDn());
				detailTxn.setBaseGsr(detail.getBaseGsr());
				detailTxn.setSizeA1(detail.getSizeA1());
				detailTxn.setSizeB1(detail.getSizeB1());

				detailTxn.setCoHdr(txn);
				txnDetails.add(detailTxn);

			}
			coDetailTransactionRepo.saveAll(txnDetails);

			// ================= UPDATE HEADER (NEW LOGIC) =================
			existingOrder.setDealerDirectCustomer(orderMaster.getDealerDirectCustomer());
			existingOrder.setCustomer(orderMaster.getCustomer());
			existingOrder.setBillTo(orderMaster.getBillTo());
			existingOrder.setDeliveryAddress(orderMaster.getDeliveryAddress());
			existingOrder.setDeliveryAddress1(orderMaster.getDeliveryAddress1());

			existingOrder.setCustomers(null);
			existingOrder.setDealers(null);
			existingOrder.setStatusMaster(null);
			existingOrder.setIsNoteBookOrder(orderMaster.getIsNoteBookOrder());

			if (orderMaster.getDeliveryAddress1().equalsIgnoreCase("Others")) {
				CustomerDeliveryAddress delivery = new CustomerDeliveryAddress();
				if (orderMaster.getBillTo().equalsIgnoreCase("Customer"))
					delivery.setCustomerId(orderMaster.getCustomer());
				else
					delivery.setCustomerId(orderMaster.getDealerDirectCustomer());
				delivery.setDeliveryAddress(orderMaster.getDeliveryAddress());
				customerDeliveryAddressRepo.save(delivery);
			}

			coHdrRepo.save(existingOrder);

			List<SoHdr> soHdrs = newSoHdrRepo.findByCoHdrId(existingOrder.getRowId());
			if (soHdrs != null && !soHdrs.isEmpty()) {
				for (SoHdr soHdr : soHdrs) {
					soHdr.setDealerDirectCustomer(orderMaster.getDealerDirectCustomer());
					soHdr.setCustomer(orderMaster.getCustomer());
					soHdr.setBillTo(orderMaster.getBillTo());
					soHdr.setDeliveryAddress(orderMaster.getDeliveryAddress());
					soHdr.setDeliveryAddress1(orderMaster.getDeliveryAddress1());

					soHdr.setCustomers(null);
					soHdr.setDealers(null);
					soHdr.setStatusMaster(null);
					newSoHdrRepo.save(soHdr);
				}
			}

			return coHdrRepo.findById(existingOrder.getRowId())
					.orElseThrow(() -> new IllegalArgumentException("Co Hdr Id Not Found"));
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Failed To Update"+e.getMessage());
		}
	}

//	public CoHdr updateOrderDetail(CoHdr orderMaster) {
//		List<ProductCatalog> products = productRepository.findAll();
//		List<SoHdr> soHdrByCoHdrId = newSoHdrRepo.findByCoHdrId(orderMaster.getRowId());
//		
//		Map<Long, CoDetail> coDetailMap = orderMaster.getCoDetails().stream().filter(sd -> sd.getRowId() != null)
//				.collect(Collectors.toMap(CoDetail::getRowId, Function.identity()));
//
//		Map<String, CoDetail> coDetailMap1 = orderMaster.getCoDetails().stream()
//				.collect(Collectors.toMap(
//						detail -> detail.getItemCode() + "-" + detail.getCcDate() + "-" + detail.getUnit(),
//						Function.identity()));
//
//		List<CoDetail> deletedCoDet = new ArrayList<CoDetail>();
//
//		Optional<CoHdr> orderById = coHdrRepo.findById(orderMaster.getRowId());
//
//		CoHdr existingOrder = orderById.get();
//		CoHdrTransaction txn = new CoHdrTransaction();
//
//		txn.setCoHdrId(existingOrder.getRowId());
//		txn.setOrderId(existingOrder.getOrderId());
//		txn.setProformaInvoiceHdrId(existingOrder.getProformaInvoiceHdrId());
//		txn.setCompanyId(existingOrder.getCompanyId());
//		txn.setCompanyLocation(existingOrder.getCompanyLocation());
//		txn.setProductCategoryId(existingOrder.getProductCategoryId());
//		txn.setBillTo(existingOrder.getBillTo());
//		txn.setCompany(existingOrder.getCompany());
//		txn.setUnit(existingOrder.getUnit());
//		txn.setPoNumber(existingOrder.getPoNumber());
//		txn.setPurchaseDate(existingOrder.getPurchaseDate());
//		txn.setCustomer(existingOrder.getCustomer());
//		txn.setAddress1(existingOrder.getAddress1());
//		txn.setGstNumber1(existingOrder.getGstNumber1());
//		txn.setDealerDirectCustomer(existingOrder.getDealerDirectCustomer());
//		txn.setAddress2(existingOrder.getAddress2());
//		txn.setGstNumber2(existingOrder.getGstNumber2());
//		txn.setDeliveryAddress(existingOrder.getDeliveryAddress());
//		txn.setPaymentTerms(existingOrder.getPaymentTerms());
//		txn.setInsurance(existingOrder.getInsurance());
//		txn.setOrderType(existingOrder.getOrderType());
//		txn.setOrderStatusId(existingOrder.getOrderStatusId());
//		txn.setRemarks(existingOrder.getRemarks());
//		txn.setPaymentNote(existingOrder.getPaymentNote());
//		txn.setDeliveryTerms(existingOrder.getDeliveryTerms());
//		txn.setApprovedBy(existingOrder.getApprovedBy());
//		txn.setConfirmedBy(existingOrder.getConfirmedBy());
//		txn.setApprovedDate(existingOrder.getApprovedDate());
//		txn.setConfirmedDate(existingOrder.getConfirmedDate());
//		txn.setCancelRemarks(existingOrder.getCancelRemarks());
//		txn.setTransportBy(existingOrder.getTransportBy());
//		txn.setPolicyNo(existingOrder.getPolicyNo());
//		txn.setCancelledBy(existingOrder.getCancelledBy());
//		txn.setCancelledDate(existingOrder.getCancelledDate());
//		txn.setDeliveryAddress1(existingOrder.getDeliveryAddress1());
//		txn.setReviewedBy(existingOrder.getReviewedBy());
//		txn.setReviewedDate(existingOrder.getReviewedDate());
//		txn.setCreateBy(existingOrder.getCreateBy());
//		txn.setGstNo(existingOrder.getGstNo());
//		txn.setUserType(existingOrder.getUserType());
//		txn.setDnStatus(existingOrder.getDnStatus());
//		txn.setInvoiceStatus(existingOrder.getInvoiceStatus());
//
//		coHdrTransactionRepo.save(txn);
//
//
//		List<CoDetailTransaction> txnDetails = new ArrayList<>();
//		for (CoDetail detail : existingOrder.getCoDetails()) {
//
//			CoDetail coDetail = coDetailMap.get(detail.getRowId());
//
//			CoDetail coDetail1 = coDetailMap1
//					.get(detail.getItemCode() + "-" + detail.getCrDate() + "-" + detail.getUnit());
//
//			if (coDetail == null && coDetail1 == null)
//				continue;
//
//			CoDetailTransaction detailTxn = new CoDetailTransaction();
//
//			detailTxn.setCoDetId(detail.getRowId());
//			detailTxn.setProductQuality(detail.getProductQuality());
//			detailTxn.setGsm(detail.getGsm());
//			detailTxn.setSizeA(detail.getSizeA());
//			detailTxn.setSizeB(detail.getSizeB());
//			detailTxn.setExportPrice(detail.getExportPrice());
//			detailTxn.setGrain(detail.getGrain());
//			detailTxn.setModeOfPacking(detail.getModeOfPacking());
//			detailTxn.setUnit(detail.getUnit());
//			detailTxn.setQuantity(detail.getQuantity());
//			detailTxn.setBalanceQty(detail.getBalanceQty());
//			detailTxn.setBalanceQtyForDn(detail.getBalanceQtyForDn());
//			detailTxn.setBillingRate(detail.getBillingRate());
//			detailTxn.setHsnCode(detail.getHsnCode());
//			detailTxn.setTax(detail.getTax());
//			detailTxn.setCrDate(detail.getCrDate());
//			detailTxn.setSpecialInstructions(detail.getSpecialInstructions());
//			detailTxn.setColorShade(detail.getColorShade());
//			detailTxn.setProductCode(detail.getProductCode());
//			detailTxn.setNoOfSheets(detail.getNoOfSheets());
//			detailTxn.setReamWeight(detail.getReamWeight());
//			detailTxn.setCoreID(detail.getCoreID());
//			detailTxn.setReamOD(detail.getReamOD());
//			detailTxn.setComments(detail.getComments());
//			detailTxn.setPckType(detail.getPckType());
//			detailTxn.setLineItemNo(detail.getLineItemNo());
//			detailTxn.setItemCode(detail.getItemCode());
//			detailTxn.setCcDate(detail.getCcDate());
//			detailTxn.setStdPrice(detail.getStdPrice());
//			detailTxn.setFreightRebate(detail.getFreightRebate());
//			detailTxn.setReelRebate(detail.getReelRebate());
//			detailTxn.setDealerDiscount(detail.getDealerDiscount());
//			detailTxn.setAddDiscount(detail.getAddDiscount());
//			detailTxn.setOrderPrice(detail.getOrderPrice());
//			detailTxn.setGst(detail.getGst());
//			detailTxn.setNetAmt(detail.getNetAmt());
//			detailTxn.setProductId(detail.getProductId());
//			detailTxn.setSpecStatus(detail.getSpecStatus());
//			detailTxn.setNomenclature(detail.getNomenclature());
//			detailTxn.setConversionPoint(detail.getConversionPoint());
//			detailTxn.setIncentiveAmount(detail.getIncentiveAmount());
//			detailTxn.setUom(detail.getUom());
//			detailTxn.setSubProductId(detail.getSubProductId());
//			detailTxn.setProformaInvoiceDetailId(detail.getProformaInvoiceDetailId());
//			detailTxn.setInvoicedQty(detail.getInvoicedQty());
//			detailTxn.setInvoicedQtyForDn(detail.getInvoicedQtyForDn());
//			detailTxn.setBaseGsr(detail.getBaseGsr());
//			detailTxn.setSizeA1(detail.getSizeA1());
//			detailTxn.setSizeB1(detail.getSizeB1());
//
////			detailTxn.setSoNo(sohdr.getSoNo());
//			if (coDetail != null) {
//				detailTxn.setModifyRemarks(coDetail.getModifyRemarks());
//				detailTxn.setCancelRemarks(coDetail.getCancelRemarks());
//				detailTxn.setCancelled(coDetail.isCancelled());
//
//				detail.setProductQuality(coDetail.getProductQuality());
//				detail.setGsm(coDetail.getGsm());
//				detail.setSizeA(coDetail.getSizeA());
//				detail.setSizeB(coDetail.getSizeB());
//				detail.setQuantity(coDetail.getQuantity());
//				detail.setReamWeight(coDetail.getReamWeight());
//				detail.setModifyRemarks(coDetail.getModifyRemarks());
//				if (coDetail.isCancelled()) {
//					deletedCoDet.add(detail);
//				}
//
//			} else if (coDetail1 != null) {
//				detailTxn.setModifyRemarks(coDetail1.getModifyRemarks());
//				detailTxn.setCancelRemarks(coDetail1.getCancelRemarks());
//				detailTxn.setCancelled(coDetail1.isCancelled());
//
//				detail.setProductQuality(coDetail1.getProductQuality());
//				detail.setGsm(coDetail1.getGsm());
//				detail.setSizeA(coDetail1.getSizeA());
//				detail.setSizeB(coDetail1.getSizeB());
//				detail.setQuantity(coDetail1.getQuantity());
//				detail.setReamWeight(coDetail1.getReamWeight());
//				detail.setModifyRemarks(coDetail1.getModifyRemarks());
//				if (coDetail1.isCancelled()) {
//					deletedCoDet.add(detail);
//				}
//
//			}
//
//			detailTxn.setCoHdr(txn);
//			txnDetails.add(detailTxn);
//
//		}
//		coDetailTransactionRepo.saveAll(txnDetails);
//
////		existingOrder.getCoDetails().removeAll(deletedCoDet);
//		for (CoDetail d : deletedCoDet) {
////			d.setCoHdr(null); // break relation explicitly
//			existingOrder.getCoDetails().remove(d);
//		}
//
////		int lineItemNo1 = 1;
//		for (CoDetail d : existingOrder.getCoDetails()) {
//
////			ProductCatalog productMaster = products.stream().filter(p -> p.getQuality().equals(d.getProductQuality()))
////					.findFirst().orElse(null);
//			ProductCatalog productMaster = null;
//
//			LocalDate orderDate = LocalDate.now();
//			if (d.getProductQuality() != null) {
//				productMaster = products.stream().filter(p -> d.getProductQuality().equals(p.getQuality())).findFirst()
//						.orElse(null);
//			}
//
//			if (productMaster == null && d.getProductId() != null) {
//				productMaster = products.stream().filter(p -> d.getProductId().equals(p.getId())).findFirst()
//						.orElse(null);
//				d.setProductQuality(productMaster.getQuality());
//			}
//
//			String productCode = "";
//			if (productMaster != null) {
//				d.setProductId(productMaster.getId());
//				productCode = productMaster.getProductCode();
//				d.setProductCode(productCode);
//			}
////			d.setLineItemNo(lineItemNo1++);
//
//			Long getDealerOrCustomerId = (orderMaster.getBillTo().equalsIgnoreCase("Self") ? orderMaster.getDealerDirectCustomer()
//					: orderMaster.getCustomer());
//			Optional<CustomerMaster> getRegion = customerRepository.findById(getDealerOrCustomerId);
//
//			Optional<PriceListMapping> priceListMapping = priceListMappingRepo
//					.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, orderMaster.getProductCategoryId());
//
//			BigDecimal gsm = d.getGsm();
//
//			if (d.getRowId() != null) {
//				orderDate = d.getCreatedOn() != null ? d.getCreatedOn().toLocalDate() : LocalDate.now();
//			}
//
//			Double basicPrice = getBasicPrice(getRegion.get().getRegion(), productMaster.getId(), gsm, priceListMapping,
//					orderDate);
//			d.setStdPrice(basicPrice);
//
//			String packingMode = "BDL";
//			if ("Reel".equalsIgnoreCase(d.getModeOfPacking())) {
//				packingMode = "REL";
//			}
//			String itemCode = productCode + gsm.longValue() + packingMode + getIndentNo(d.getSizeA())
//					+ getIndentNo(d.getSizeB()) + "P";
//			d.setItemCode(itemCode);
//
//		}
//
//		coHdrRepo.save(existingOrder);
//
////		existingSoHdr.getSoDetails().clear();
//		Map<Long, SoDetail> existingSoDetailMap = existingSoHdr.getSoDetails().stream()
//				.collect(Collectors.toMap(SoDetail::getRowId, Function.identity()));
//		List<SoDetail> cancelledSoDetails = new ArrayList<>();
//		List<SoDetail> updatedSo = new ArrayList<SoDetail>();
////		int lineItemNo = 1;
//		for (SoDetail d : sohdr.getSoDetails()) {
//
//			LocalDate orderDate = LocalDate.now();
//
//			SoDetail so = existingSoDetailMap.get(d.getRowId());
//			if (so == null) {
//				throw new IllegalArgumentException("SoDetail not found: " + d.getRowId());
//			}
//
//			if (d.isCancelled()) {
//				cancelledSoDetails.add(so);
//				continue;
//			}
//
//			so.setProductQuality(d.getProductQuality());
//			so.setGsm(d.getGsm());
//			so.setSizeA(d.getSizeA());
//			so.setSizeB(d.getSizeB());
//			so.setQuantity(d.getQuantity());
//			so.setReamWeight(d.getReamWeight());
//
//			String productCode = "";
//			ProductCatalog productMaster = null;
//
//			if (d.getProductQuality() != null) {
//				productMaster = products.stream().filter(p -> so.getProductQuality().equals(p.getQuality())).findFirst()
//						.orElse(null);
//			}
//
//			if (productMaster == null && d.getProductId() != null) {
//				productMaster = products.stream().filter(p -> d.getProductId().equals(p.getId())).findFirst()
//						.orElse(null);
//				d.setProductQuality(productMaster.getQuality());
//			}
//			if (productMaster != null) {
//				so.setProductId(productMaster.getId());
//				productCode = productMaster.getProductCode();
//				so.setProductCode(productCode);
//				so.setProductQuality(productMaster.getQuality());
//			}
////			d.setLineItemNo(lineItemNo++);
//
//			Long getDealerOrCustomerId = (sohdr.getBillTo().equalsIgnoreCase("Self") ? sohdr.getDealerDirectCustomer()
//					: sohdr.getCustomer());
//			Optional<CustomerMaster> getRegion = customerRepository.findById(getDealerOrCustomerId);
//
//			Optional<PriceListMapping> priceListMapping = priceListMappingRepo
//					.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, sohdr.getProductCategoryId());
//
//			BigDecimal gsm = d.getGsm();
//
//			if (d.getRowId() != null) {
//				orderDate = d.getCreatedOn() != null ? d.getCreatedOn().toLocalDate() : LocalDate.now();
//			}
//
//			Double basicPrice = getBasicPrice(getRegion.get().getRegion(), productMaster.getId(), gsm, priceListMapping,
//					orderDate);
//
//			so.setStdPrice(basicPrice);
//
//			String packingMode = "BDL";
//			if ("Reel".equalsIgnoreCase(d.getModeOfPacking())) {
//				packingMode = "REL";
//			}
//			String itemCode = productCode + gsm.longValue() + packingMode + getIndentNo(d.getSizeA())
//					+ getIndentNo(d.getSizeB()) + "P";
//			so.setItemCode(itemCode);
//
//			updatedSo.add(so);
//		}
//
//		existingSoHdr.getSoDetails().clear();
//		existingSoHdr.getSoDetails().addAll(updatedSo);
//		existingSoHdr = newSoHdrRepo.save(existingSoHdr);
//
//		return newSoHdrRepo.findById(sohdr.getRowId())
//				.orElseThrow(() -> new IllegalArgumentException("So Hdr Id Not Found"));
//	}

	@Transactional
	public CoHdr updateOrderDetail(CoHdr orderMaster) {

		// ?? Fetch existing CO
		CoHdr existingOrder = coHdrRepo.findById(orderMaster.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("CO Hdr Not Found"));

		ProductGroupMaster group = productGroupMasterRepo.findById(existingOrder.getProductCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));

		List<ProductCatalog> products = productRepository.findAll();

		// =========================================================
		// ?? STEP 1: IDENTIFY DELETED CoDetails (FIXED)
		// =========================================================

		Set<Long> deletedIds = orderMaster.getCoDetails().stream().filter(CoDetail::isCancelled).map(CoDetail::getRowId)
				.filter(Objects::nonNull).collect(Collectors.toSet());

		// =========================================================
		// ?? STEP 2: REMOVE FROM SO DETAILS
		// =========================================================

		List<SoHdr> soHdrList = newSoHdrRepo.findByCoHdrId(existingOrder.getRowId());

		for (SoHdr soHdr : soHdrList) {

			Iterator<SoDetail> iterator = soHdr.getSoDetails().iterator();

			while (iterator.hasNext()) {
				SoDetail soDetail = iterator.next();

				if (deletedIds.contains(soDetail.getCoDetId())) {
					iterator.remove(); // ?? safe removal
				}
			}

			newSoHdrRepo.save(soHdr);
		}

		// =========================================================
		// ?? STEP 3: REMOVE FROM CO DETAILS (FIXED)
		// =========================================================

		existingOrder.getCoDetails().removeIf(d -> deletedIds.contains(d.getRowId()));

		// =========================================================
		// ?? STEP 4: MAP UPDATED DETAILS
		// =========================================================

		Map<Long, CoDetail> coDetailMap = orderMaster.getCoDetails().stream().filter(d -> d.getRowId() != null)
				.collect(Collectors.toMap(CoDetail::getRowId, Function.identity()));

		// =========================================================
		// ?? STEP 5: HEADER TRANSACTION LOG
		// =========================================================

		CoHdrTransaction txn = new CoHdrTransaction();
		txn.setCoHdrId(existingOrder.getRowId());
		txn.setOrderId(existingOrder.getOrderId());
		txn.setProformaInvoiceHdrId(existingOrder.getProformaInvoiceHdrId());
		txn.setCompanyId(existingOrder.getCompanyId());
		txn.setCompanyLocation(existingOrder.getCompanyLocation());
		txn.setProductCategoryId(existingOrder.getProductCategoryId());
		txn.setBillTo(existingOrder.getBillTo());
		txn.setCompany(existingOrder.getCompany());
		txn.setUnit(existingOrder.getUnit());
		txn.setPoNumber(existingOrder.getPoNumber());
		txn.setPurchaseDate(existingOrder.getPurchaseDate());
		txn.setCustomer(existingOrder.getCustomer());
		txn.setAddress1(existingOrder.getAddress1());
		txn.setGstNumber1(existingOrder.getGstNumber1());
		txn.setDealerDirectCustomer(existingOrder.getDealerDirectCustomer());
		txn.setAddress2(existingOrder.getAddress2());
		txn.setGstNumber2(existingOrder.getGstNumber2());
		txn.setDeliveryAddress(existingOrder.getDeliveryAddress());
		txn.setPaymentTerms(existingOrder.getPaymentTerms());
		txn.setInsurance(existingOrder.getInsurance());
		txn.setOrderType(existingOrder.getOrderType());
		txn.setOrderStatusId(existingOrder.getOrderStatusId());
		txn.setRemarks(existingOrder.getRemarks());
		txn.setPaymentNote(existingOrder.getPaymentNote());
		txn.setDeliveryTerms(existingOrder.getDeliveryTerms());
		txn.setApprovedBy(existingOrder.getApprovedBy());
		txn.setConfirmedBy(existingOrder.getConfirmedBy());
		txn.setApprovedDate(existingOrder.getApprovedDate());
		txn.setConfirmedDate(existingOrder.getConfirmedDate());
		txn.setCancelRemarks(existingOrder.getCancelRemarks());
		txn.setTransportBy(existingOrder.getTransportBy());
		txn.setPolicyNo(existingOrder.getPolicyNo());
		txn.setCancelledBy(existingOrder.getCancelledBy());
		txn.setCancelledDate(existingOrder.getCancelledDate());
		txn.setDeliveryAddress1(existingOrder.getDeliveryAddress1());
		txn.setReviewedBy(existingOrder.getReviewedBy());
		txn.setReviewedDate(existingOrder.getReviewedDate());
		txn.setCreateBy(existingOrder.getCreateBy());
		txn.setGstNo(existingOrder.getGstNo());
		txn.setUserType(existingOrder.getUserType());
		txn.setDnStatus(existingOrder.getDnStatus());
		txn.setInvoiceStatus(existingOrder.getInvoiceStatus());

		coHdrTransactionRepo.save(txn);
		// =========================================================
		// ?? STEP 6: UPDATE CoDetails + DETAIL TRANSACTION
		// =========================================================

		List<CoDetailTransaction> txnDetails = new ArrayList<>();

		for (CoDetail existingDetail : existingOrder.getCoDetails()) {

			CoDetail updatedDetail = coDetailMap.get(existingDetail.getRowId());
			if (updatedDetail == null)
				continue;

			// ?? Transaction log
			CoDetailTransaction detailTxn = new CoDetailTransaction();
			BeanUtils.copyProperties(existingDetail, detailTxn);
			detailTxn.setCoDetId(existingDetail.getRowId());
			detailTxn.setCoHdr(txn);
			detailTxn.setModifyRemarks(updatedDetail.getModifyRemarks());
			detailTxn.setCancelRemarks(updatedDetail.getCancelRemarks());
			detailTxn.setCancelled(updatedDetail.isCancelled());
			txnDetails.add(detailTxn);

			// ?? Update CoDetail
			existingDetail.setProductQuality(updatedDetail.getProductQuality());
			existingDetail.setGsm(updatedDetail.getGsm());
			existingDetail.setSizeA(updatedDetail.getSizeA());
			existingDetail.setSizeB(updatedDetail.getSizeB());

			BigDecimal currentAlreadyInvoiced = deliveryNoteDetailRepo.sumInvoicedQtyByRowId(existingDetail.getRowId());
			if (currentAlreadyInvoiced == null) {
				currentAlreadyInvoiced = BigDecimal.ZERO;
			}

			if (updatedDetail.getQuantity().compareTo(currentAlreadyInvoiced) < 0) {
				throw new IllegalArgumentException(
						"Order quantity cannot be less than already invoiced quantity: " + currentAlreadyInvoiced);
			}
			BigDecimal newBalanceQty = updatedDetail.getQuantity().subtract(currentAlreadyInvoiced);
//			if (newBalanceQty.compareTo(BigDecimal.ZERO) < 0) {
//				throw new IllegalArgumentException("Balance quantity cannot be less than zero.");
//			}
//			existingDetail.setQuantity(updatedDetail.getQuantity());

			existingDetail.setQuantity(updatedDetail.getQuantity());
			existingDetail.setInvoicedQty(currentAlreadyInvoiced);
			existingDetail.setBalanceQty(newBalanceQty);
			existingDetail.setStatus(newBalanceQty.compareTo(BigDecimal.ZERO) > 0 ? "Open" : "Closed");
			existingDetail.setReamWeight(updatedDetail.getReamWeight());
			existingDetail.setModifyRemarks(updatedDetail.getModifyRemarks());
			existingDetail.setCancelled(updatedDetail.isCancelled());

			if ("Inches".equalsIgnoreCase(updatedDetail.getUom())) {
				existingDetail.setSizeA1(updatedDetail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
				if (updatedDetail.getSizeB1() != null && updatedDetail.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
					existingDetail.setSizeB1(updatedDetail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
				}
			} else {
				existingDetail.setSizeA1(updatedDetail.getSizeA1());
				existingDetail.setSizeB1(updatedDetail.getSizeB1());
			}

			existingDetail.setNoOfSheets(updatedDetail.getNoOfSheets());
			existingDetail.setSpecialInstructions(updatedDetail.getSpecialInstructions());
			existingDetail.setPckType(updatedDetail.getPckType());
			existingDetail.setCrDate(updatedDetail.getCrDate());
			existingDetail.setModeOfPacking(updatedDetail.getModeOfPacking());
			existingDetail.setUom(updatedDetail.getUom());
			existingDetail.setIncentiveAmount(updatedDetail.getIncentiveAmount());
			existingDetail.setIsNoteBookOrder(updatedDetail.getIsNoteBookOrder());
			// ?? Product mapping
			ProductCatalog product = products.stream()
					.filter(p -> p.getQuality().equals(existingDetail.getProductQuality())).findFirst().orElse(null);

			if (product == null)
				continue;

			existingDetail.setProductId(product.getId());
			existingDetail.setProductCode(product.getProductCode());

			// ?? Price calculation
			Long customerId = existingOrder.getBillTo().equalsIgnoreCase("Self")
					? existingOrder.getDealerDirectCustomer()
					: existingOrder.getCustomer();

			Optional<CustomerMaster> customer = customerRepository.findById(customerId);
			if (!customer.isPresent())
				continue;

			Optional<PriceListMapping> priceListMapping = priceListMappingRepo
					.findByCustomerIdAndProductCategoryId(customerId, existingOrder.getProductCategoryId());

			LocalDate orderDate = existingDetail.getCreatedOn() != null ? existingDetail.getCreatedOn().toLocalDate()
					: LocalDate.now();

			Double price = getBasicPrice(customer.get().getRegion(), product.getId(), existingDetail.getGsm(),
					priceListMapping, orderDate);

			if (existingOrder.getProductCategoryId() == 3 || existingOrder.getProductCategoryId() == 4
					|| existingOrder.getProductCategoryId() == 1) {
				Double ExtraIncentiveOnlyForSheet = 0.0;
//				if (orderMaster.getProductCategoryId() == 4) {
				Double ReelRebate = group.getReelRebate() == null ? 0.0 : group.getReelRebate();
				ExtraIncentiveOnlyForSheet = "Reel".equalsIgnoreCase(existingDetail.getModeOfPacking()) ? ReelRebate
						: 0.0;
//				}

				Double incentiveAmount = existingDetail.getIncentiveAmount() != null
						? existingDetail.getIncentiveAmount().doubleValue()
						: 0.0;
				existingDetail.setStdPrice(price + incentiveAmount - ExtraIncentiveOnlyForSheet);
			} else
				existingDetail.setStdPrice(price);

			// ?? Item code
			String packingMode = "Reel".equalsIgnoreCase(existingDetail.getModeOfPacking()) ? "REL" : "BDL";

			String itemCode = product.getProductCode() + existingDetail.getGsm().longValue() + packingMode
					+ getIndentNo(existingDetail.getSizeA()) + getIndentNo(existingDetail.getSizeB()) + "P";

			existingDetail.setItemCode(itemCode);
		}

		coDetailTransactionRepo.saveAll(txnDetails);

		// ?? Save CO
		boolean allClosed = existingOrder.getCoDetails().stream()
		        .allMatch(d -> "Closed".equalsIgnoreCase(d.getStatus()));
		existingOrder.setInvoiceStatus(allClosed ? "Closed" : "Open");
		coHdrRepo.save(existingOrder);

		// =========================================================
		// ?? STEP 7: UPDATE SO DETAILS
		// =========================================================

		for (SoHdr soHdr : soHdrList) {

			for (SoDetail soDetail : soHdr.getSoDetails()) {

				CoDetail updatedCoDetail = coDetailMap.get(soDetail.getCoDetId());
				if (updatedCoDetail == null)
					continue;

				if (updatedCoDetail.isCancelled()) {
					soDetail.setCancelled(true);
					continue;
				}

				soDetail.setProductQuality(updatedCoDetail.getProductQuality());
				soDetail.setGsm(updatedCoDetail.getGsm());
				soDetail.setSizeA(updatedCoDetail.getSizeA());
				soDetail.setSizeB(updatedCoDetail.getSizeB());
				soDetail.setQuantity(updatedCoDetail.getQuantity());
				soDetail.setReamWeight(updatedCoDetail.getReamWeight());
//				soDetail.setSizeA1(updatedCoDetail.getSizeA1());
//				soDetail.setSizeB1(updatedCoDetail.getSizeB1());
				soDetail.setNoOfSheets(updatedCoDetail.getNoOfSheets());
				soDetail.setSpecialInstructions(updatedCoDetail.getSpecialInstructions());
				soDetail.setPckType(updatedCoDetail.getPckType());
				soDetail.setCrDate(updatedCoDetail.getCrDate());
				soDetail.setModeOfPacking(updatedCoDetail.getModeOfPacking());
				soDetail.setUom(updatedCoDetail.getUom());
				soDetail.setIncentiveAmount(updatedCoDetail.getIncentiveAmount());

				ProductCatalog product = products.stream()
						.filter(p -> p.getQuality().equals(updatedCoDetail.getProductQuality())).findFirst()
						.orElse(null);

				if (product == null)
					continue;

				soDetail.setProductId(product.getId());
				soDetail.setProductCode(product.getProductCode());

				Long customerId = soHdr.getBillTo().equalsIgnoreCase("Self") ? soHdr.getDealerDirectCustomer()
						: soHdr.getCustomer();

				Optional<CustomerMaster> customer = customerRepository.findById(customerId);
				if (!customer.isPresent())
					continue;

				Optional<PriceListMapping> priceListMapping = priceListMappingRepo
						.findByCustomerIdAndProductCategoryId(customerId, soHdr.getProductCategoryId());

				LocalDate orderDate = soDetail.getCreatedOn() != null ? soDetail.getCreatedOn().toLocalDate()
						: LocalDate.now();

				Double price = getBasicPrice(customer.get().getRegion(), product.getId(), soDetail.getGsm(),
						priceListMapping, orderDate);

				if (soHdr.getProductCategoryId() == 3 || soHdr.getProductCategoryId() == 4
						|| soHdr.getProductCategoryId() == 1) {
					Double ExtraIncentiveOnlyForSheet = 0.0;
//					if (orderMaster.getProductCategoryId() == 4) {
					Double ReelRebate = group.getReelRebate() == null ? 0.0 : group.getReelRebate();
					ExtraIncentiveOnlyForSheet = "Reel".equalsIgnoreCase(soDetail.getModeOfPacking()) ? ReelRebate
							: 0.0;
//					}

					Double incentiveAmount = soDetail.getIncentiveAmount() != null
							? soDetail.getIncentiveAmount().doubleValue()
							: 0.0;
					soDetail.setStdPrice(price + incentiveAmount - ExtraIncentiveOnlyForSheet);
				} else
					soDetail.setStdPrice(price);

				String packingMode = "Reel".equalsIgnoreCase(soDetail.getModeOfPacking()) ? "REL" : "BDL";

				String itemCode = product.getProductCode() + soDetail.getGsm().longValue() + packingMode
						+ getIndentNo(soDetail.getSizeA()) + getIndentNo(soDetail.getSizeB()) + "P";

				soDetail.setItemCode(itemCode);
			}

			newSoHdrRepo.save(soHdr);
		}

		return existingOrder;
	}

}