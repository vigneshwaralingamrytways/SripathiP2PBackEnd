package com.rytways.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceHdr;
import com.rytways.mssql4.model.TallySalesInvoiceEntity;
import com.rytways.mssql4.model.TallySalesInvoiceItemEntity;
import com.rytways.mssql4.model.TallyUnitEntity;
import com.rytways.mssql4.repo.TallySalesInvoiceItemRepository;
import com.rytways.mssql4.repo.TallySalesInvoiceRepository;
import com.rytways.mssql4.repo.TallyUnitRepository;
import com.rytways.repository.InvoiceHdrRepo;

@Service
public class TallySyncService {

	@Autowired
	private InvoiceHdrRepo invoiceHdrRepo;

	@Autowired
	private TallySalesInvoiceRepository tallyInvoiceRepo;

	@Autowired
	private TallySalesInvoiceItemRepository tallyItemRepo;

	@Autowired
	private TallyUnitRepository tallyUnitRepo;

	public List<TallyUnitEntity> getTest() {
		return tallyUnitRepo.findAll();
	}

	public static BigDecimal getDisplaySize(BigDecimal size1, BigDecimal size, String uom, Long productCategoryId) {
		int scale = productCategoryId == 2 ? 2 : 1;
		if (uom != null && !uom.trim().isEmpty() && "INCHES".equalsIgnoreCase(uom)) {
			return size1.divide(BigDecimal.valueOf(2.54), scale, RoundingMode.HALF_UP);
		}

		return size.setScale(scale);
	}

//	@Transactional(transactionManager = "sixthTransactionManager")
	public void syncInvoicesToTallyConnect(List<Long> selectedInvoiceIds) {

		for (Long invoiceId : selectedInvoiceIds) {

			InvoiceHdr invoice = invoiceHdrRepo.findById(invoiceId).orElse(null);
			if (invoice == null) {
				continue;
			}

			if (tallyInvoiceRepo.existsById(invoice.getInvoiceId())) {
				continue;
			}

//			if (invoice.getUnit() != null) {
//				boolean unitExists = tallyUnitRepo.existsById(invoice.getInvoiceId());
//				if (!unitExists) {
//					TallyUnitEntity unitEntity = new TallyUnitEntity();
//					unitEntity.setId(invoice.getInvoiceId());
//					unitEntity.setUnitCode(invoice.getUnit());
//					unitEntity.setCreatedAt(LocalDateTime.now());
//					tallyUnitRepo.save(unitEntity);
//				}
//			}

			TallySalesInvoiceEntity tallyInvoice = new TallySalesInvoiceEntity();

			tallyInvoice.setId(invoice.getInvoiceId());

//			String unit = invoice.getUnit();
//			String[] unitArr = unit.trim().split(" ");
//			Integer unitInt = Integer.valueOf(unitArr[1].trim());
//			tallyInvoice.setUnitId(unitInt);

			String unit = invoice.getUnit();
			if (unit != null && !unit.trim().isEmpty()) {
				String[] unitArr = unit.trim().split(" ");
				if (unitArr.length > 1) {
					try {
						tallyInvoice.setUnitId(Integer.valueOf(unitArr[1].trim()));
					} catch (NumberFormatException e) {
						tallyInvoice.setUnitId(null);
					}
				}
			}
			tallyInvoice.setTallySyncStatus("New");
			tallyInvoice.setTallySyncAt(LocalDateTime.now());
			tallyInvoice.setTallySyncExceptionMessage(null);

			tallyInvoice.setInvoiceNo(invoice.getInvoiceNo() != null ? invoice.getInvoiceNo() : "");
			tallyInvoice.setInvoiceDate(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate() : LocalDate.now());
			tallyInvoice.setVoucherType(
					invoice.getVoucherMaster() != null ? invoice.getVoucherMaster().getVoucherType() : "-");

			tallyInvoice.setSalesLedger(
					invoice.getVoucherTypeMaster() != null ? invoice.getVoucherTypeMaster().getSalesLedgerName() : "-");

			tallyInvoice
					.setCustomerName(invoice.getCustomers() != null ? invoice.getCustomers().getCustomerName() : "-");
			tallyInvoice.setCustomerAddress(invoice.getBillToAddr() != null ? invoice.getBillToAddr() : "");
			tallyInvoice
					.setCustomerGst((invoice.getCustomers() != null) ? invoice.getCustomers().getCustomerGst() : null);

			tallyInvoice.setConsigneeName(invoice.getConsigneeName() != null ? invoice.getConsigneeName() : "");
			tallyInvoice.setConsigneeAddress(invoice.getDeliveryAddress() != null ? invoice.getDeliveryAddress() : "");
			tallyInvoice.setConsigneeGst(invoice.getConsigneeGstNo() != null ? invoice.getConsigneeGstNo() : "");

			tallyInvoice.setDeliveryNoteNo(invoice.getDeliveryNoteNo() != null ? invoice.getDeliveryNoteNo() : "");
			tallyInvoice.setDeliveryNoteDate(
					invoice.getDeliveryNoteDate() != null ? invoice.getDeliveryNoteDate() : LocalDate.now());
			tallyInvoice.setDespatchedThrough(invoice.getDispatchThrough() != null ? invoice.getDispatchThrough() : "");
			tallyInvoice.setOtherReference(invoice.getOtherReference() != null ? invoice.getOtherReference() : "");
			tallyInvoice.setTermsOfPayment(invoice.getPaymentTerms() != null ? invoice.getPaymentTerms() : "");
			tallyInvoice.setTermsOfDelivery(invoice.getTermsOfDelivery() != null ? invoice.getTermsOfDelivery() : "");

			if ("No".equalsIgnoreCase(invoice.getFscCertificateNo())) {
				tallyInvoice.setFscApplicable(0);
			} else {
				tallyInvoice.setFscApplicable(1);
			}

//			tallyInvoice.setFreightLedger(String.valueOf(invoice.getFreightAmount()));
			tallyInvoice.setFreightLedger("Freight");
			tallyInvoice
					.setFreightValue(invoice.getFreightAmount() != null ? invoice.getFreightAmount() : BigDecimal.ZERO);

//			tallyInvoice.setInsuranceLedger("Insurence");
			tallyInvoice.setInsuranceLedger(invoice.getInsurance());
//			tallyInvoice.setInsuranceLedger(null);

//			tallyInvoice.setInsuranceValue(
//					invoice.getInsuranceAmount() != null ? invoice.getInsuranceAmount() : BigDecimal.ZERO);

			tallyInvoice.setTcsLedger("Tcs");
//			tallyInvoice.setTcsLedger(null);
			tallyInvoice.setTcsValue(invoice.getTcs() != null ? invoice.getTcs() : BigDecimal.ZERO);

			tallyInvoice.setCgstLedger(invoice.getVoucherTypeMaster().getCgstLedgerName() != null
					? invoice.getVoucherTypeMaster().getCgstLedgerName()
					: "");
			tallyInvoice.setCgstValue(invoice.getCgst() != null ? invoice.getCgst() : BigDecimal.ZERO);

//			tallyInvoice.setSgstLedger(String.valueOf(invoice.getSgst()));
			tallyInvoice.setSgstLedger(invoice.getVoucherTypeMaster().getSgstLedgerName() != null
					? invoice.getVoucherTypeMaster().getSgstLedgerName()
					: "");
			tallyInvoice.setSgstValue(invoice.getSgst() != null ? invoice.getSgst() : BigDecimal.ZERO);

//			tallyInvoice.setIgstLedger(String.valueOf(invoice.getIgst()));
			tallyInvoice.setIgstLedger(invoice.getVoucherTypeMaster().getIgstLedgerName() != null
					? invoice.getVoucherTypeMaster().getIgstLedgerName()
					: "");

			tallyInvoice.setIgstValue(invoice.getIgst() != null ? invoice.getIgst() : BigDecimal.ZERO);

			tallyInvoice.setRoundingOff(BigDecimal.ZERO);
			tallyInvoice.setNetAmount(invoice.getNetAmt() != null ? invoice.getNetAmt() : BigDecimal.ZERO);
			tallyInvoice.setCreatedAt(invoice.getCreatedOn());
			BigDecimal insurancePercentage = invoice.getInsuranceAmount() != null ? invoice.getInsuranceAmount()
					: BigDecimal.ZERO;
			BigDecimal insuranceRupeeValue = BigDecimal.ZERO;
			if ("Yes".equalsIgnoreCase(invoice.getInsurance()) && insurancePercentage.compareTo(BigDecimal.ZERO) > 0) {
				BigDecimal totalItemsAmt = invoice.getInvoiceDetails() != null ? invoice.getInvoiceDetails().stream()
						.map(d -> d.getTotalAmt() != null ? BigDecimal.valueOf(d.getTotalAmt()) : BigDecimal.ZERO)
						.reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;

				insuranceRupeeValue = totalItemsAmt.multiply(insurancePercentage).divide(new BigDecimal("100"), 2,
						RoundingMode.HALF_UP);
			}
			tallyInvoice.setInsuranceValue(insuranceRupeeValue);
			tallyInvoiceRepo.save(tallyInvoice);

			if (invoice.getInvoiceDetails() != null && !invoice.getInvoiceDetails().isEmpty()) {
				for (InvoiceDetail detail : invoice.getInvoiceDetails()) {

					TallySalesInvoiceItemEntity tallyItem = new TallySalesInvoiceItemEntity();

					tallyItem.setId(detail.getInvoiceItemId());
					tallyItem.setSalesInvoiceId(invoice.getInvoiceId());
//					tallyItem.setItemName(detail.getProductQuality() != null ? detail.getProductQuality() : "-");
					tallyItem.setDescription(detail.getDescription() != null ? detail.getDescription() : "");
					tallyItem.setHsnSac(detail.getHsncode() != null ? detail.getHsncode() : "");
//					String uom = "";
//					if ("Manual Invoice".equalsIgnoreCase(detail.getInvoiceHdr().getInvoiceType().trim())) {
//
//						if ("MT".equalsIgnoreCase(detail.getUom())) {
////							tallyItem.setQuantity(detail.getQuantity().multiply(BigDecimal.valueOf(1000)));
//						}
//						tallyItem.setUom("Kg");
//
//					} else {
//						if ("MT".equalsIgnoreCase(detail.getUom())) {
////							tallyItem.setQuantity(detail.getQuantity().multiply(BigDecimal.valueOf(1000)));
//						}
////						tallyItem.setUom(detail.getUom() != null ? detail.getUom() : "");
//					}
//					if ("Mix".equalsIgnoreCase(detail.getInvoiceHdr().getProductType())
//							|| "Stock Lot".equalsIgnoreCase(detail.getInvoiceHdr().getProductType())) {
//						tallyItem.setUom("Kg");
//					} else
					if (detail.getUom() == null || detail.getUom().isEmpty() || "CM".equalsIgnoreCase(detail.getUom())
							|| "Inches".equalsIgnoreCase(detail.getUom())) {
						tallyItem.setUom("Kg");
					} else {
//						tallyItem.setUom(detail.getUom()); 

						tallyItem.setUom(detail.getUom() != null ? detail.getUom() : "Kg");
					}
					BigDecimal qty = BigDecimal.ZERO;
					BigDecimal stdPrice = BigDecimal.ZERO;

					if (detail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						if ("Mix".equalsIgnoreCase(detail.getInvoiceHdr().getProductType())
								|| "Stock Lot".equalsIgnoreCase(detail.getInvoiceHdr().getProductType())) {
							qty = detail.getQuantity() != null ? detail.getQuantity() : BigDecimal.ZERO;
							stdPrice = detail.getStdPrice() != null ? BigDecimal.valueOf(detail.getStdPrice())
									: BigDecimal.ZERO;
						} else {
							qty = detail.getQuantity() != null ? detail.getQuantity() : BigDecimal.ZERO;
							stdPrice = detail.getStdPrice() != null ? BigDecimal.valueOf(detail.getStdPrice())
									: BigDecimal.ZERO;
						}
					} else {
						qty = (detail.getModeOfPacking() == null || detail.getModeOfPacking().trim().isEmpty()
								|| detail.getModeOfPacking().equalsIgnoreCase("Reel"))
										? (detail.getReelWeight() != null ? detail.getReelWeight() : BigDecimal.ZERO)
										: (detail.getLoadedWeight() != null ? detail.getLoadedWeight()
												: BigDecimal.ZERO);

						stdPrice = detail.getStdPrice() != null
								? BigDecimal.valueOf(detail.getStdPrice()).divide(BigDecimal.valueOf(1000))
								: BigDecimal.ZERO;
					}
					qty = qty.setScale(2, RoundingMode.HALF_UP);
					stdPrice = stdPrice.setScale(2, RoundingMode.HALF_UP);

					// ? Total calculation with rounding
					BigDecimal total = qty.multiply(stdPrice).setScale(2, RoundingMode.HALF_UP);

////					tallyItem.setUom("Kg");
//					tallyItem.setUom(detail.getUom()!=null? detail.getUom():"Kg");
					tallyItem.setQuantity(qty != null ? qty : BigDecimal.ZERO);
//					tallyItem.setRatePerUom(detail.getRate() != null ? BigDecimal.valueOf(detail.getRate()) : BigDecimal.ZERO);
					tallyItem.setRatePerUom(stdPrice != null ? stdPrice : BigDecimal.ZERO);
					tallyItem.setAmount(total != null ? total : BigDecimal.ZERO);

					tallyItem.setBuyerOrderNo(detail.getPoNumber() != null ? detail.getPoNumber() : "");
					tallyItem
							.setBuyerOrderDate(detail.getOrderDate() != null ? detail.getOrderDate() : LocalDate.now());

					tallyItem.setDiscount1("Deleaer Discount");
					tallyItem.setDiscount1Value(
							BigDecimal.valueOf(detail.getDealerDiscount() != null ? detail.getDealerDiscount() : 0));
					tallyItem.setDiscount2("Adl Discount");
					tallyItem.setDiscount2Value(
							BigDecimal.valueOf(detail.getAddDiscount() != null ? detail.getAddDiscount() : 0));
					tallyItem.setDiscount3("Cash Discount");
					tallyItem.setDiscount3Value(
							detail.getCashDiscount() != null ? detail.getCashDiscount() : BigDecimal.ZERO);

					tallyItem.setDiscount4(null);
					tallyItem.setDiscount4Value(BigDecimal.ZERO);
					tallyItem.setDiscount5(null);
					tallyItem.setDiscount5Value(BigDecimal.ZERO);
					tallyItem.setDiscount6(null);
					tallyItem.setDiscount6Value(BigDecimal.ZERO);
					tallyItem.setDiscount7(null);
					tallyItem.setDiscount7Value(BigDecimal.ZERO);
					tallyItem.setDiscount8(null);
					tallyItem.setDiscount8Value(BigDecimal.ZERO);
					tallyItem.setDiscount9(null);
					tallyItem.setDiscount9Value(BigDecimal.ZERO);
					tallyItem.setDiscount10(null);
					tallyItem.setDiscount10Value(BigDecimal.ZERO);
					if (detail.equals(invoice.getInvoiceDetails().get(0))) {
						tallyItem.setDiscount3("Cash Discount");
						tallyItem.setDiscount3Value(
								invoice.getCashDiscount() != null ? invoice.getCashDiscount() : BigDecimal.ZERO);

//						tallyItem.setInsuranceLedger("Insurence");
//						tallyItem.setInsuranceValue(
//								invoice.getInsuranceAmount() != null ? invoice.getInsuranceAmount() : BigDecimal.ZERO);
					}
					StringBuilder desc = new StringBuilder();
					StringBuilder itemName = new StringBuilder();

					if (detail.getInvoiceHdr().getInvoiceType().equalsIgnoreCase("Manual Invoice")) {
						desc.append(detail.getProductQuality());
						itemName.append(detail.getProductQuality());
					} else {
						String uom = (detail.getUom() != null && !detail.getUom().trim().isEmpty())
								? detail.getUom().toUpperCase()
								: "CM";
						BigDecimal sizeA = getDisplaySize(detail.getSizeA1(), detail.getSizeA(), uom,
								detail.getInvoiceHdr().getProductCategoryId());
						BigDecimal sizeB = getDisplaySize(detail.getSizeB1(), detail.getSizeB(), uom,
								detail.getInvoiceHdr().getProductCategoryId());

						// Set the Product Name
						BigDecimal gsm = detail.getGsm().stripTrailingZeros();
						gsm = new BigDecimal(gsm.toPlainString());
						// -----------------------------------------------------------------------------
						itemName.append(detail.getProduct().getQuality()).append(" ");
						itemName.append(gsm).append(" GSM ");
						if (detail.getSizeB() != null && detail.getSizeB().compareTo(BigDecimal.ZERO) > 0) {
							desc.append(sizeA).append("X").append(sizeB).append(" ").append(detail.getReamWeight())
									.append("X").append(detail.getNoOfReams()).append(" ");
							if (detail.getLotNo() != null) {
								desc.append(detail.getLotNo()).append(" ");
							}
							desc.append("NO OF BNDL-").append(detail.getNoOfBundles());
							if (detail.getAdditionalNoOfReams() != null
									&& (detail.getAdditionalNoOfReams().compareTo(BigDecimal.ZERO) > 0)) {
								desc.append("+1X").append(detail.getAdditionalNoOfReams());
							}
						} else {
							desc.append("SIZE ").append(sizeA).append(uom).append(" ").append("TOTAL REELs: ")
									.append(detail.getNoOfreels()).append(" NOS");
						}

					}
					
					tallyItem.setItemName(itemName.toString());
					
					tallyItem.setDescriptionOfGoods(desc.toString());
					tallyItem.setCreatedAt(detail.getCreatedOn());

					tallyItemRepo.save(tallyItem);
				}
			}
		}
	}
}