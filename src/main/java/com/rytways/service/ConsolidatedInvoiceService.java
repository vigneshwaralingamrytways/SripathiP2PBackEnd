package com.rytways.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.ConsolidatedInvoiceDTO;
import com.rytways.model.ConsolidatedInvoiceDetail;
import com.rytways.model.CustomerMonthlyCreditNote;
import com.rytways.model.CustomerMonthlyCreditNoteDiscountDetail;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.ProductCatalog;
import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountGsm;
import com.rytways.model.RequestDiscountHeader;
import com.rytways.model.RequestDiscountProduct;
import com.rytways.model.RequestDiscountSlab;
import com.rytways.repository.ConsolidatedInvoiceDetailRepo;
import com.rytways.repository.CustomerMonthlyCreditNoteDiscountDetailRepo;
import com.rytways.repository.CustomerMonthlyCreditNoteRepo;
import com.rytways.repository.InvoiceHdrRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RequestDiscountDetailRepo;
import com.rytways.repository.RequestDiscountGsmRepo;
import com.rytways.repository.RequestDiscountHdrRepo;
import com.rytways.repository.RequestDiscountProductRepo;
import com.rytways.repository.RequestDiscountSlabRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsolidatedInvoiceService {

	private final ConsolidatedInvoiceDetailRepo consolidatedRepo;
	private final InvoiceHdrRepo invoiceHdrRepo;
	private final RequestDiscountHdrRepo headerRepo;
	private final RequestDiscountDetailRepo detailRepo;
	private final RequestDiscountProductRepo productRepo;
	private final RequestDiscountGsmRepo gsmRepo;
	private final RequestDiscountSlabRepo slabRepo;
	private final ProductRepository prodMasterRepo;
	private final CustomerMonthlyCreditNoteRepo monthlyRepo;
	private final CustomerMonthlyCreditNoteDiscountDetailRepo detailCreditRepo;

	@Transactional
	public void generateStagingData(LocalDate startDate, LocalDate endDate) {

		int month = startDate.getMonthValue();
		int year = startDate.getYear();

		// ? Step 1: Delete old staging data
		consolidatedRepo.deleteByMonthAndYear(month, year);

		// ? Step 2: Fetch aggregated data
		List<ConsolidatedInvoiceDTO> dataList = invoiceHdrRepo.getConsolidatedData(startDate, endDate);

		// ? Step 3: Convert DTO ? Entity
		List<ConsolidatedInvoiceDetail> entities = dataList.stream().map(dto -> {

			ConsolidatedInvoiceDetail entity = new ConsolidatedInvoiceDetail();

			entity.setMonth(month);
			entity.setYear(year);
			entity.setDealerDirectCustomer(dto.getDealerDirectCustomer());
			entity.setCustomer(dto.getCustomer());
			entity.setRegion(dto.getRegion());
			entity.setProductId(dto.getProductId());
			entity.setGsm(dto.getGsm());
			entity.setPackingType(dto.getPackingType());
			entity.setTotalQty(dto.getTotalQty());
			entity.setUnit(dto.getUnit());

			return entity;

		}).collect(Collectors.toList());

		// ? Step 4: Bulk save
		consolidatedRepo.saveAll(entities);
	}

	@Transactional
	public void generateMonthlyCreditNote(int month, int year) {

		LocalDate fromDate = LocalDate.of(year, month, 1);

		LocalDate toDate = fromDate.withDayOfMonth(fromDate.lengthOfMonth());

		// ================= GET OLD MONTHLY IDS =================
		List<Long> oldMonthlyIds = monthlyRepo.findIdsByMonthAndYear(month, year);

		// ================= DELETE OLD DETAILS =================
		if (!oldMonthlyIds.isEmpty()) {

			detailCreditRepo.deleteByCustomerMonthlyCreditNote_IdIn(oldMonthlyIds);
		}

		monthlyRepo.deleteByMonthAndYear(month, year);

		// ================= GET INVOICES =================
		List<InvoiceHdr> invoices = invoiceHdrRepo.findByInvoiceDateBetween(fromDate, toDate);

		// ================= GROUP CUSTOMER =================
		Map<String, List<InvoiceHdr>> customerMap = invoices.stream().collect(Collectors.groupingBy(inv -> {

			/*
			 * SELF CUSTOMER dealer == customer calculate one time
			 */
			Long groupDealerId;

			if (inv.getDealerDirectCustomer() != null && inv.getDealerDirectCustomer().equals(inv.getCustomer())) {

				groupDealerId = inv.getCustomer();

			} else {

				/*
				 * END CUSTOMER CASE
				 */
				groupDealerId = inv.getDealerDirectCustomer();
			}

			return groupDealerId + "-" + inv.getCustomer();

		}));

		// ================= CUSTOMER LOOP =================
		for (Map.Entry<String, List<InvoiceHdr>> customerEntry : customerMap.entrySet()) {

			List<InvoiceHdr> customerInvoices = customerEntry.getValue();

			// ================= GET ALL ITEMS =================
			List<InvoiceDetail> allItems = customerInvoices.stream().flatMap(h -> h.getInvoiceDetails().stream())
					.collect(Collectors.toList());

			// ================= PRODUCT + GSM GROUPING =================
			Map<String, List<InvoiceDetail>> productMap = allItems.stream().collect(Collectors.groupingBy(item -> {

				Long productId = item.getProductId();

				Integer gsm = item.getGsm() != null ? item.getGsm().intValue() : 0;

				return productId + "-" + gsm;

			}));

			// ================= PRODUCT LOOP =================
			for (Map.Entry<String, List<InvoiceDetail>> productEntry : productMap.entrySet()) {

				List<InvoiceDetail> items = productEntry.getValue();

				if (items.isEmpty()) {
					continue;
				}

				InvoiceDetail firstItem = items.get(0);

				InvoiceHdr hdr = firstItem.getInvoiceHdr();

				Long customerId = hdr.getCustomer();

				Long dealerId = hdr.getDealerDirectCustomer();

				Long productId = firstItem.getProductId();

				BigDecimal gsm = firstItem.getGsm() != null ? firstItem.getGsm() : BigDecimal.ZERO;

				// ================= TOTAL QTY =================
				BigDecimal totalQty = items.stream()
						.map(i -> i.getInvoicedQty() == null ? BigDecimal.ZERO : i.getInvoicedQty())
						.reduce(BigDecimal.ZERO, BigDecimal::add);

				totalQty = totalQty.setScale(3, RoundingMode.HALF_UP);

				// ================= TOTAL AMOUNT =================
				BigDecimal totalAmount = items.stream()
						.map(i -> BigDecimal.valueOf(i.getTotalAmt() == null ? 0 : i.getTotalAmt()))
						.reduce(BigDecimal.ZERO, BigDecimal::add);

				totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);

				// ================= CREATE MONTHLY =================
				CustomerMonthlyCreditNote monthly = new CustomerMonthlyCreditNote();

				monthly.setCustomerId(customerId);

				monthly.setDealerId(dealerId);

				monthly.setProductId(productId);

				monthly.setGsm(gsm);

				monthly.setTotalQty(totalQty);

				monthly.setTotalAmount(totalAmount);

				monthly.setMonth(month);

				monthly.setYear(year);

				BigDecimal totalDiscountAmount = BigDecimal.ZERO;

				// ================= GET DISCOUNTS =================
				List<RequestDiscountHeader> headers = headerRepo.findActiveDiscounts(customerId, dealerId, fromDate,
						toDate);

				// ================= DISCOUNT HEADER LOOP =================
				for (RequestDiscountHeader header : headers) {

					List<RequestDiscountDetail> discountDetails = detailRepo
							.findByRequestDiscountId(header.getRequestDiscountId());

					// ================= DETAIL LOOP =================
					for (RequestDiscountDetail detail : discountDetails) {

						/*
						 * YOUR OLD BUSINESS LOGIC START
						 */

						// ================= PRODUCT FILTER =================
						List<RequestDiscountProduct> requestDiscountProducts = productRepo
								.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

						List<Long> productIds;

						if ("Yes".equalsIgnoreCase(detail.getIncludesAllProducts())) {

							productIds = prodMasterRepo
									.findByProductCategoryIdAndStatusAndProductTypeOrderByOrderSequence(
											header.getProductCategoryId(), "Active", "Prime")
									.stream().map(ProductCatalog::getId).collect(Collectors.toList());

						} else {

							productIds = requestDiscountProducts.stream().map(RequestDiscountProduct::getProductId)
									.collect(Collectors.toList());
						}

						// ================= PRODUCT CHECK =================
						if (!productIds.isEmpty() && !productIds.contains(productId)) {
							continue;
						}

						// ================= GSM FILTER =================
						List<RequestDiscountGsm> gsmList = gsmRepo
								.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

						Map<Long, List<RequestDiscountGsm>> gsmMap = gsmList.stream()
								.collect(Collectors.groupingBy(RequestDiscountGsm::getRequestDiscountProductId));

						Map<Long, Long> productToRequestDiscountProductMap = requestDiscountProducts.stream().collect(
								Collectors.toMap(RequestDiscountProduct::getProductId, RequestDiscountProduct::getId));

						if (!gsmMap.isEmpty()) {

							Long reqProdId = productToRequestDiscountProductMap.get(productId);

							if (reqProdId == null) {
								continue;
							}

							List<RequestDiscountGsm> productGsmList = gsmMap.get(reqProdId);

							if (productGsmList == null || productGsmList.isEmpty()) {
								continue;
							}

							boolean gsmMatch = productGsmList.stream()
									.anyMatch(g -> gsm.intValue() >= g.getGsmFrom() && gsm.intValue() <= g.getGsmTo());

							if (!gsmMatch) {
								continue;
							}
						}

						/*
						 * YOUR OLD BUSINESS LOGIC END
						 */

						BigDecimal discountAmount = BigDecimal.ZERO;

						// ================= PERCENTAGE =================
						if (detail.getDiscountPercentage() != null) {

							discountAmount = totalAmount.multiply(BigDecimal.valueOf(detail.getDiscountPercentage()))
									.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
						}

						// ================= PER MT =================
						else if (detail.getDiscountPerMt() != null) {

							discountAmount = totalQty.multiply(BigDecimal.valueOf(detail.getDiscountPerMt()))
									.setScale(2, RoundingMode.HALF_UP);
						}

						// ================= SLAB =================
						else if (detail.getDiscountTypeId() != null && detail.getDiscountTypeId() == 3) {

							List<RequestDiscountSlab> slabs = slabRepo
									.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

							slabs.sort(Comparator.comparing(RequestDiscountSlab::getSlabFrom));

							// ================= CUMULATIVE =================
							if ("Cumulative".equalsIgnoreCase(detail.getSlabType())) {

								for (RequestDiscountSlab slab : slabs) {

									BigDecimal from = BigDecimal.valueOf(slab.getSlabFrom());

									BigDecimal to = BigDecimal.valueOf(slab.getSlabTo());

									if (totalQty.compareTo(from) > 0) {

										BigDecimal upper = totalQty.min(to);

										BigDecimal qty = upper.subtract(from);

										if (qty.compareTo(BigDecimal.ZERO) > 0) {

											BigDecimal slabDiscount = qty
													.multiply(BigDecimal.valueOf(slab.getRatePerMt()));

											discountAmount = discountAmount.add(slabDiscount);
										}
									}
								}
							}

							// ================= INCREMENTAL =================
							else {

								for (RequestDiscountSlab slab : slabs) {

									BigDecimal from = BigDecimal.valueOf(slab.getSlabFrom());

									BigDecimal to = BigDecimal.valueOf(slab.getSlabTo());

									if (totalQty.compareTo(from) >= 0 && totalQty.compareTo(to) <= 0) {

										discountAmount = totalQty.multiply(BigDecimal.valueOf(slab.getRatePerMt()));

										break;
									}
								}
							}
						}

						discountAmount = discountAmount.setScale(2, RoundingMode.HALF_UP);

						// ================= SKIP ZERO =================
						if (discountAmount.compareTo(BigDecimal.ZERO) <= 0) {
							continue;
						}

						totalDiscountAmount = totalDiscountAmount.add(discountAmount);

						// ================= SAVE DETAIL =================
						CustomerMonthlyCreditNoteDiscountDetail discountDetail = new CustomerMonthlyCreditNoteDiscountDetail();

						discountDetail.setCustomerMonthlyCreditNote(monthly);

						discountDetail.setDiscountId(detail.getRequestDiscountDetailId());

						String discountName = "Others".equalsIgnoreCase(header.getDiscountName())
								? header.getDiscountName1()
								: header.getDiscountName();

						discountDetail.setDiscountName(discountName);

						discountDetail.setDiscountAmount(discountAmount);

						detailCreditRepo.save(discountDetail);
					}
				}

				// ================= FINAL =================
				monthly.setTotalDiscountAmount(totalDiscountAmount.setScale(2, RoundingMode.HALF_UP));

				BigDecimal nsr = totalAmount.subtract(totalDiscountAmount);

				monthly.setNsr(nsr.setScale(2, RoundingMode.HALF_UP));

				monthlyRepo.save(monthly);
			}
		}
	}

//	@Transactional
//	public void generateMonthlyCreditNote(int month, int year) {
//
//		LocalDate startDate = LocalDate.of(year, month, 1);
//		LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
//
//		List<InvoiceHdr> invoices = invoiceHdrRepo.findByInvoiceDateBetween(startDate, endDate);
//
//		Map<String, List<InvoiceHdr>> grouped = invoices.stream()
//				.collect(Collectors.groupingBy(h -> h.getCustomer() + "-" + h.getDealerDirectCustomer()));
//
//		for (List<InvoiceHdr> customerInvoices : grouped.values()) {
//
//			Long customerId = customerInvoices.get(0).getCustomer();
//			Long dealerId = customerInvoices.get(0).getDealerDirectCustomer();
//
//			// DELETE OLD DATA
//			lineRepo.deleteByCustomerIdAndDealerIdAndMonthAndYear(customerId, dealerId, month, year);
//			monthlyRepo.deleteByCustomerIdAndDealerIdAndMonthAndYear(customerId, dealerId, month, year);
//
//			BigDecimal monthlyQty = consolidatedInvoiceDetailRepo.getMonthlyQty(customerId, dealerId, month, year);
//
//			List<RequestDiscountHeader> headers = headerRepo.findActiveDiscounts(customerId, dealerId, startDate,
//					endDate);
//
//			BigDecimal totalMonthlyDiscount = BigDecimal.ZERO;
//			List<CustomerInvoiceCreditNote> batchList = new ArrayList<>();
//
//			for (RequestDiscountHeader header : headers) {
//
//				List<RequestDiscountDetail> details = detailRepo.findByRequestDiscountId(header.getRequestDiscountId());
//
//				for (RequestDiscountDetail detail : details) {
//
//					// TARGET CHECK
//					Double targetQty = detail.getMinimumMonthlyQty();
//					String discountName = "Others".equalsIgnoreCase(detail.getRequestDiscountHeader().getDiscountName())
//							? detail.getRequestDiscountHeader().getDiscountName1()
//							: detail.getRequestDiscountHeader().getDiscountName();
//					if ((targetQty != null && monthlyQty.compareTo(BigDecimal.valueOf(targetQty)) < 0)
//							|| (("Cash Discount".equalsIgnoreCase(discountName))
//									|| "CD".equalsIgnoreCase(discountName))) {
//						continue;
//					}
//
//					// PRODUCT FILTER
//					List<RequestDiscountProduct> requestDiscountProducts = productRepo
//							.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());
//
//					List<Long> productIds;
//
//					if ("Yes".equalsIgnoreCase(detail.getIncludesAllProducts())) {
//
//						productIds = prodMasterRepo
//								.findByProductCategoryIdAndStatusAndProductTypeOrderByOrderSequence(
//										header.getProductCategoryId(), "Active", "Prime")
//								.stream().map(p -> p.getId()).collect(Collectors.toList());
//
//					} else {
//
//						productIds = requestDiscountProducts.stream().map(RequestDiscountProduct::getProductId)
//								.collect(Collectors.toList());
//					}
//
//					// GSM
//					List<RequestDiscountGsm> gsmList = gsmRepo
//							.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());
//
//					Map<Long, List<RequestDiscountGsm>> gsmMap = gsmList.stream()
//							.collect(Collectors.groupingBy(RequestDiscountGsm::getRequestDiscountProductId));
//
//					Map<Long, Long> productToRequestDiscountProductMap = requestDiscountProducts.stream().collect(
//							Collectors.toMap(RequestDiscountProduct::getProductId, RequestDiscountProduct::getId));
//
//					List<InvoiceDetail> filteredItems = new ArrayList<>();
//
//					// FILTERING
//					for (InvoiceHdr hdr : customerInvoices) {
//						for (InvoiceDetail item : hdr.getInvoiceDetails()) {
//
//							boolean match = true;
//
//							if (!productIds.isEmpty() && !productIds.contains(item.getProductId())) {
//								match = false;
//							}
//
//							// GSM FILTER
//							if (!gsmMap.isEmpty()) {
//
//								Long reqProdId = productToRequestDiscountProductMap.get(item.getProductId());
//
//								if (reqProdId == null) {
//									match = false;
//								} else {
//
//									List<RequestDiscountGsm> productGsmList = gsmMap.get(reqProdId);
//
//									if (productGsmList == null) {
//										match = false;
//									} else {
//
//										int gsm = item.getGsm().intValue();
//
//										boolean gsmMatch = productGsmList.stream()
//												.anyMatch(g -> gsm >= g.getGsmFrom() && gsm <= g.getGsmTo());
//
//										if (!gsmMatch) {
//											match = false;
//										}
//									}
//								}
//							}
//
//							// MODE FILTER
//							String detailMode = (item.getModeOfPacking() != null
//									&& !item.getModeOfPacking().trim().isEmpty())
//											? item.getModeOfPacking()
//											: (item.getSizeB() != null
//													&& item.getSizeB().compareTo(BigDecimal.ZERO) > 0) ? "Sheet"
//															: "Reel";
//
//							if (!header.getDiscountType().equalsIgnoreCase("Both")
//									&& !header.getDiscountType().equalsIgnoreCase(detailMode)) {
//								match = false;
//							}
//
//							if (match)
//								filteredItems.add(item);
//						}
//					}
//
//					if (filteredItems.isEmpty())
//						continue;
//
//					// CALCULATIONS
//					BigDecimal totalEligibleAmount = filteredItems.stream()
//							.map(i -> BigDecimal.valueOf(i.getTotalAmt())).reduce(BigDecimal.ZERO, BigDecimal::add);
//
//					BigDecimal filteredQty = filteredItems.stream()
//							.map(i -> i.getInvoicedQty() == null ? BigDecimal.ZERO : i.getInvoicedQty())
//							.reduce(BigDecimal.ZERO, BigDecimal::add);
//
//					BigDecimal discountAmount = BigDecimal.ZERO;
//
//					// SLAB
//					if (3 == detail.getDiscountTypeId()) {
//
//						List<RequestDiscountSlab> slabs = slabRepo
//								.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());
//
//						slabs.sort(Comparator.comparing(RequestDiscountSlab::getSlabFrom));
//
//						if ("Cumulative".equalsIgnoreCase(detail.getSlabType())) {
//
//							for (RequestDiscountSlab slab : slabs) {
//
//								BigDecimal from = BigDecimal.valueOf(slab.getSlabFrom());
//								BigDecimal to = BigDecimal.valueOf(slab.getSlabTo());
//
//								if (filteredQty.compareTo(from) > 0) {
//
//									BigDecimal upper = filteredQty.min(to);
//									BigDecimal qty = upper.subtract(from);
//
//									if (qty.compareTo(BigDecimal.ZERO) > 0) {
//
//										BigDecimal slabDiscount = qty.multiply(BigDecimal.valueOf(slab.getRatePerMt()));
//
//										discountAmount = discountAmount.add(slabDiscount);
//									}
//								}
//							}
//						} else {
//
//							for (RequestDiscountSlab slab : slabs) {
//
//								BigDecimal from = BigDecimal.valueOf(slab.getSlabFrom());
//								BigDecimal to = BigDecimal.valueOf(slab.getSlabTo());
//
//								if (filteredQty.compareTo(from) >= 0 && filteredQty.compareTo(to) <= 0) {
//
//									discountAmount = filteredQty.multiply(BigDecimal.valueOf(slab.getRatePerMt()));
//
//									break;
//								}
//							}
//						}
//					}
//
//					// PERCENTAGE
//					else if (detail.getDiscountPercentage() != null) {
//
//						discountAmount = totalEligibleAmount
//								.multiply(BigDecimal.valueOf(detail.getDiscountPercentage()))
//								.divide(BigDecimal.valueOf(100));
//					}
//
//					// PER MT
//					else if (detail.getDiscountPerMt() != null) {
//
//						discountAmount = filteredQty.multiply(BigDecimal.valueOf(detail.getDiscountPerMt()));
//					}
//
//					// ================= DISTRIBUTION =================
//					for (InvoiceDetail item : filteredItems) {
//
//						BigDecimal itemDiscount = BigDecimal.ZERO;
//
//						// AMOUNT BASED
//						if (detail.getDiscountTypeId() == 1 && detail.getDiscountBasisId() == 1) {
//
//							BigDecimal itemAmount = BigDecimal.valueOf(item.getTotalAmt());
//
//							if (totalEligibleAmount.compareTo(BigDecimal.ZERO) > 0) {
//								itemDiscount = itemAmount.divide(totalEligibleAmount, 6, RoundingMode.HALF_UP)
//										.multiply(discountAmount);
//							}
//						}
//
//						// QTY BASED
//						else {
//
//							BigDecimal itemQty = item.getInvoicedQty() == null ? BigDecimal.ZERO
//									: item.getInvoicedQty();
//
//							if (filteredQty.compareTo(BigDecimal.ZERO) > 0) {
//								itemDiscount = itemQty.divide(filteredQty, 6, RoundingMode.HALF_UP)
//										.multiply(discountAmount);
//							}
//						}
//
//						CustomerInvoiceCreditNote line = new CustomerInvoiceCreditNote();
//
//						line.setCustomerId(customerId);
//						line.setDealerId(dealerId);
//						line.setInvoiceId(item.getInvoiceHdr().getInvoiceId());
//						line.setItemId(item.getInvoiceItemId());
//						line.setDiscountId(detail.getRequestDiscountDetailId());
//						line.setDiscountAmount(itemDiscount.setScale(2, RoundingMode.HALF_UP));
//						line.setMonth(month);
//						line.setYear(year);
//
//						batchList.add(line);
//					}
//
//					totalMonthlyDiscount = totalMonthlyDiscount.add(discountAmount);
//				}
//			}
//
//			lineRepo.saveAll(batchList);
//
//			CustomerMonthlyCreditNote monthly = new CustomerMonthlyCreditNote();
//			monthly.setCustomerId(customerId);
//			monthly.setDealerId(dealerId);
//			monthly.setMonth(month);
//			monthly.setYear(year);
//			monthly.setTotalDiscountAmount(totalMonthlyDiscount);
//
//			monthlyRepo.save(monthly);
//		}
//	}

}