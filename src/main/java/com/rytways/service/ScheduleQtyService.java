package com.rytways.service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.ScheduleQtyDTO;
import com.rytways.model.CoDetail;
import com.rytways.model.CoDetailDiscount;
import com.rytways.model.CoDetailTransaction;
import com.rytways.model.CoHdr;
import com.rytways.model.CoHdrTransaction;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountGsm;
import com.rytways.model.RequestDiscountProduct;
import com.rytways.model.ScheduleQty;
import com.rytways.model.Users;
import com.rytways.repository.CoDetailDiscountRepo;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoDetailTransactionRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CoHdrTransactionRepo;
import com.rytways.repository.RequestDiscountDetailRepo;
import com.rytways.repository.RequestDiscountGsmRepo;
import com.rytways.repository.RequestDiscountProductRepo;
import com.rytways.repository.ScheduleQtyRepo;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;

@Service
public class ScheduleQtyService {

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private ScheduleQtyRepo scheduleQtyRepo;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private CoHdrTransactionRepo coHdrTransactionRepo;

	@Autowired
	private CoDetailTransactionRepo coDetailTransactionRepo;

	@Autowired
	private CoDetailDiscountRepo coDetailDiscountRepo;

	@Autowired
	private RequestDiscountGsmRepo requestDiscountGsmRepo;

	@Autowired
	private RequestDiscountProductRepo requestDiscountProductRepo;

	@Autowired
	private RequestDiscountDetailRepo requestDiscountDetailRepo;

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
	public CoHdr updateScheduleQty(ScheduleQtyDTO scheduleQty) throws UnsupportedEncodingException, MessagingException {
		if (scheduleQty.getReviewOrders() != null && !scheduleQty.getReviewOrders().isEmpty()
				&& scheduleQty.getReviewOrders().get(0) != null
				&& scheduleQty.getReviewOrders().get(0).getCoHdr() != null
				&& scheduleQty.getReviewOrders().get(0).getCoHdr().getRowId() != null) {

			// ----------------Review Transaction--------------------

			String userName = SecurityUtils.getCurrentUser().getUsername();
			Optional<Users> createdByOptinal = userRepository.findByUserName(userName);
			Optional<CoHdr> orderById = coHdrRepo.findById(scheduleQty.getReviewOrders().get(0).getCoHdr().getRowId());

			if (!orderById.isPresent()) {
				throw new RuntimeException("Order not found.");
			}

			CoHdr existingOrder = orderById.get();

			if (existingOrder.getOrderStatusId() == 4) {

				String sub = "Order Reverted: Reconfirmation Required";

				StringBuilder htmlContent = new StringBuilder();

				htmlContent
						.append("<html><body style='font-family: Arial, sans-serif; color: #333; line-height: 1.6;'>");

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

			// ------------------------------------------------------

			List<CoDetailDiscount> discountItems = scheduleQty.getCoDetailDiscount() != null
					? scheduleQty.getCoDetailDiscount()
					: Collections.emptyList();

			List<CoDetail> quantities = scheduleQty.getReviewOrders();
			for (CoDetail qty : quantities) {
				if (qty.getRowId() != null) {
					Optional<CoDetail> scheduleOpt = coDetailRepo.findById(qty.getRowId());
					if (scheduleOpt.isPresent()) {
						CoDetail schedule = scheduleOpt.get();
//						coDetailDiscountRepo.deleteByCoDetailId(schedule.getRowId()); // Remove in Live

						schedule.setUnit(qty.getUnit());
						schedule.setCcDate(qty.getCcDate());
						schedule.setFreightRebate(qty.getFreightRebate());
						schedule.setReelRebate(qty.getReelRebate());
						schedule.setDealerDiscount(qty.getDealerDiscount());
						schedule.setAddDiscount(qty.getAddDiscount());
						schedule.setOrderPrice(qty.getOrderPrice());
						schedule.setNetAmt(qty.getNetAmt());
						schedule.setStdPrice(qty.getStdPrice());
						schedule.setSpecStatus("Completed");
						schedule.setPckType(qty.getPckType());
						schedule.setColorShade(qty.getColorShade());
						schedule.setCoreID(qty.getCoreID());
						schedule.setNoOfSheets(qty.getNoOfSheets());
						schedule.setReamOD(qty.getReamOD());
						schedule.setSpecialInstructions(qty.getSpecialInstructions());
						schedule.setHsnCode(qty.getHsnCode());
						schedule.setNomenclature(qty.getNomenclature());
						schedule.setSubProductId(qty.getSubProductId());
						if (qty.getConversionPoint() != null && !qty.getConversionPoint().isEmpty()) {
							schedule.setConversionPoint(qty.getConversionPoint());
						}
						coDetailRepo.save(schedule);

						BigDecimal stdPrice = schedule.getStdPrice() == null ? BigDecimal.ZERO
								: BigDecimal.valueOf(schedule.getStdPrice());
						
						BigDecimal totalBasic = stdPrice.multiply(schedule.getQuantity());
						BigDecimal totalDiscount = BigDecimal.ZERO;

						for (CoDetailDiscount disc : discountItems) {

							if (!"Yes".equalsIgnoreCase(disc.getIsApplicable()))
								continue;

							boolean matched = false;

							if (disc.getRequestDiscountDetailId() != null) {

//								if (("Cash Discount".equalsIgnoreCase(disc.getDiscountName())
//										|| "CD".equalsIgnoreCase(disc.getDiscountName()))) {
//
//									continue; // only one CD
//								}

								Optional<RequestDiscountDetail> reqOpt = requestDiscountDetailRepo
										.findById(disc.getRequestDiscountDetailId());

								if (reqOpt.isPresent()) {

									Set<Long> validProducts = requestDiscountProductRepo
											.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId()).stream()
											.map(RequestDiscountProduct::getProductId).collect(Collectors.toSet());

									boolean productMatch = qty.getProductId() != null
											&& validProducts.contains(qty.getProductId());
									boolean gsmMatch = false;

									if (qty.getGsm() != null) {
										for (RequestDiscountGsm gsm : requestDiscountGsmRepo
												.findByRequestDiscountDetailId(disc.getRequestDiscountDetailId())) {

											BigDecimal from = BigDecimal.valueOf(gsm.getGsmFrom());
											BigDecimal to = BigDecimal.valueOf(gsm.getGsmTo());

											if (qty.getGsm().compareTo(from) >= 0 && qty.getGsm().compareTo(to) <= 0) {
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

									String detailMode = (qty.getModeOfPacking() != null
											&& !qty.getModeOfPacking().trim().isEmpty()) ? qty.getModeOfPacking()
													: qty.getSizeB().compareTo(BigDecimal.ZERO) > 0 ? "Sheet" : "Reel";

									String discountType = reqOpt.get().getRequestDiscountHeader().getDiscountType();

									if (discountType.equalsIgnoreCase("Both")
											|| discountType.equalsIgnoreCase(detailMode)) {
										matched = true;
									}

								}

							} else if ("Overall".equalsIgnoreCase(disc.getDiscountType())) {
								matched = true;
							} else if (disc.getLineItems() != null) {

								String key = qty.getProductQuality() + "-" + qty.getGsm() + "-" + qty.getSizeA() + "-"
										+ qty.getSizeB();

								matched = disc.getLineItems().stream().anyMatch(i -> i.equalsIgnoreCase(key));
							}

							if (matched) {
								CoDetailDiscount newDisc = new CoDetailDiscount();
								BeanUtils.copyProperties(disc, newDisc);
								newDisc.setId(null);
								newDisc.setCoDetailId(qty.getRowId());

								BigDecimal discount = BigDecimal.ZERO;
								if (disc.getDiscountPercentage() != null && disc.getDiscountPercentage() > 0) {
									discount = totalBasic.multiply(BigDecimal.valueOf(disc.getDiscountPercentage()))
											.divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
								} else if (disc.getDiscountPerMt() != null && disc.getDiscountPerMt() > 0) {
									discount = BigDecimal.valueOf(disc.getDiscountPerMt()).multiply(qty.getQuantity());
								}

								newDisc.setDiscountAmount(discount.doubleValue());
								coDetailDiscountRepo.save(newDisc);
								totalDiscount = totalDiscount.add(discount);
							}
						}

//						if (productId.isPresent()) {
//							schedule.setProduct(productId.get());
//						}
					}
				}
			}

			Long coHdrId = scheduleQty.getReviewOrders().get(0).getCoHdr().getRowId();
			Optional<CoHdr> coHdrOpt = coHdrRepo.findById(coHdrId);
			if (coHdrOpt.isPresent()) {
				CoHdr coHdr = coHdrOpt.get();
				coHdr.setOrderStatusId(2l);
				coHdr.setRemarks(scheduleQty.getRemarks());
				coHdr.setDeliveryTerms(scheduleQty.getDeliveryTerms());
				coHdr.setPaymentTerms(scheduleQty.getPaymentTerms());
				coHdr.setPaymentNote(scheduleQty.getPaymentNote());
				coHdr.setReviewedBy(createdByOptinal.get().getEmail());
				coHdr.setReviewedDate(LocalDate.now());
				return coHdrRepo.save(coHdr);
			}
			throw new IllegalArgumentException("Co Hdr Not Found");
		}

		throw new IllegalArgumentException("Co Hdr Id Not Found");
	}

	public List<ScheduleQty> getAllScheduleQty() {
		return scheduleQtyRepo.findAll();
	}
}
