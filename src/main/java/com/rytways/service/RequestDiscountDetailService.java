package com.rytways.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.GsmPriceGroupMaster;
import com.rytways.model.ProductCatalog;
import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountDetailTransaction;
import com.rytways.model.RequestDiscountGsm;
import com.rytways.model.RequestDiscountGsmTransaction;
import com.rytways.model.RequestDiscountHeader;
import com.rytways.model.RequestDiscountHeaderTransaction;
import com.rytways.model.RequestDiscountProduct;
import com.rytways.model.RequestDiscountProductTransaction;
import com.rytways.model.RequestDiscountSlab;
import com.rytways.model.RequestDiscountSlabTransaction;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.GsmPriceGroupMasterRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RequestDiscountDetailRepo;
import com.rytways.repository.RequestDiscountDetailTransactionRepo;
import com.rytways.repository.RequestDiscountGsmRepo;
import com.rytways.repository.RequestDiscountGsmTransactionRepo;
import com.rytways.repository.RequestDiscountHdrRepo;
import com.rytways.repository.RequestDiscountHdrTransactionRepo;
import com.rytways.repository.RequestDiscountProductRepo;
import com.rytways.repository.RequestDiscountProductTransactionRepo;
import com.rytways.repository.RequestDiscountSlabRepo;
import com.rytways.repository.RequestDiscountSlabTransactionRepo;

@Service
public class RequestDiscountDetailService {

	@Autowired
	private RequestDiscountDetailRepo requestDiscountDetailRepo;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private RequestDiscountHdrRepo requestDiscountHdrRepo;

	@Autowired
	private RequestDiscountProductRepo requestDiscountProductRepo;

	@Autowired
	private RequestDiscountGsmRepo requestDiscountGsmRepo;

	@Autowired
	private RequestDiscountSlabRepo requestDiscountSlabRepo;

	@Autowired
	private RequestDiscountSlabService requestDiscountSlabService;

	@Autowired
	private RequestDiscountHdrService requestDiscountHdrService;

	@Autowired
	private GsmPriceGroupMasterRepo gsmPriceGroupMasterRepo;

	@Autowired
	private RequestDiscountHdrTransactionRepo requestDiscountHdrTransactionRepo;

	@Autowired
	private RequestDiscountDetailTransactionRepo requestDiscountDetailTransactionRepo;

	@Autowired
	private RequestDiscountProductTransactionRepo requestDiscountProductTransactionRepo;

	@Autowired
	private RequestDiscountGsmTransactionRepo requestDiscountGsmTransactionRepo;

	@Autowired
	private RequestDiscountSlabTransactionRepo requestDiscountSlabTransactionRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHistoryRepo;

	public List<RequestDiscountDetail> getDiscountDetail(Long requestDiscountId) {

		List<RequestDiscountDetail> discountDetails = requestDiscountDetailRepo
				.findByRequestDiscountId(requestDiscountId);
		if (discountDetails.size() > 0) {
			for (RequestDiscountDetail detail : discountDetails) {

				List<RequestDiscountProduct> reqproduct = requestDiscountProductRepo
						.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

				List<LoadOptionsDto> item = new ArrayList<LoadOptionsDto>();
				for (RequestDiscountProduct product : reqproduct) {
					LoadOptionsDto dto = new LoadOptionsDto();
					dto.setValue(product.getProductId());
					dto.setLabel(product.getProductMaster().getQuality());
					item.add(dto);
				}

//				List<RequestDiscountGsm> reqGsm = requestDiscountGsmRepo
//						.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

				List<RequestDiscountGsm> uniqueGsmList = requestDiscountGsmRepo
						.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId()).stream()
						.collect(Collectors.collectingAndThen(Collectors.toMap(g -> g.getGsmFrom() + "-" + g.getGsmTo(), // unique
																															// key
								g -> g, (g1, g2) -> g1, // keep the FIRST one
								LinkedHashMap::new), m -> new ArrayList<>(m.values())));

				List<String> gsmValues = new ArrayList<String>();
				for (RequestDiscountGsm gsmValue : uniqueGsmList) {
					gsmValues.add(gsmValue.getGsmFrom() + "-" + gsmValue.getGsmTo());
				}

				if (detail.getDiscountTypeMaster().getDiscountTypeId() == 3) {
					List<RequestDiscountSlab> reqSlab = requestDiscountSlabRepo
							.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

					List<String> slabValues = new ArrayList<String>();
					for (RequestDiscountSlab slabValue : reqSlab) {
						slabValues.add(slabValue.getSlabFrom() + "MT-"
								+ (slabValue.getSlabTo() == 10000 ? "& Above" : slabValue.getSlabTo() + "MT") + "-"
								+ slabValue.getRatePerMt());
					}
					detail.setSlabEntries(slabValues);
				}

				detail.setQuality(item);
				detail.setGsmRanges(gsmValues);
			}
		}
		return discountDetails;
	}

	@Transactional
	public RequestDiscountDetail create(RequestDiscountDetail detail) {

		boolean conflict = false;
		String conflictReason = "";

		// Determine discount name
		String discountName = detail.getRequestDiscountHeader().getDiscountName().equalsIgnoreCase("Others")
				? detail.getRequestDiscountHeader().getDiscountName1()
				: detail.getRequestDiscountHeader().getDiscountName();

		// Find potential duplicates
		List<RequestDiscountDetail> duplicates = requestDiscountDetailRepo.findPotentialDuplicates(
				detail.getRequestDiscountHeader().getCustomer(),
				detail.getRequestDiscountHeader().getDealerDirectCustomer(),
				detail.getRequestDiscountHeader().getProductCategoryId(), discountName);

		/*
		 * --------------------------------------------------------- EXPAND PRODUCTS
		 * ---------------------------------------------------------
		 */
		List<Long> newProductIds = new ArrayList<>();

		if (detail.getQuality() != null && !detail.getQuality().isEmpty()) {

			Long first = detail.getQuality().get(0).getValue();

			if (first == 1000) { // ALL PRODUCTS
				newProductIds = productRepository
						.findByProductCategoryIdAndStatus(detail.getRequestDiscountHeader().getProductCategoryId(),
								"Active")
						.stream().map(ProductCatalog::getId).collect(Collectors.toList());
			} else {
				newProductIds = detail.getQuality().stream().map(LoadOptionsDto::getValue).collect(Collectors.toList());
			}
		}

		/*
		 * --------------------------------------------------------- EXPAND GSM RANGES
		 * (PRODUCT-WISE) ---------------------------------------------------------
		 */
		List<String> newGsmRanges = new ArrayList<>();

		if (detail.getGsmRanges() != null && !detail.getGsmRanges().isEmpty()) {

			boolean allRanges = "All Ranges".equalsIgnoreCase(detail.getGsmRanges().get(0));

			if (allRanges) {

				Set<String> mergedRanges = new LinkedHashSet<>();

				List<ProductCatalog> products = productRepository.findAllById(newProductIds);

				for (ProductCatalog p : products) {
					GsmPriceGroupMaster gsm = gsmPriceGroupMasterRepo.findByGroupName(p.getGsmGroupName());
					if (gsm != null) {
						Arrays.stream(gsm.getGsmRange().split(",")).map(String::trim).forEach(mergedRanges::add);
					}
				}

				newGsmRanges = new ArrayList<>(mergedRanges);

			} else {
				newGsmRanges = detail.getGsmRanges();
			}
		}

		/*
		 * --------------------------------------------------------- DUPLICATE CHECK
		 * ---------------------------------------------------------
		 */
		for (RequestDiscountDetail existing : duplicates) {

			List<Long> existingProducts = requestDiscountProductRepo
					.findProductIdsByRequestDiscountDetailId(existing.getRequestDiscountDetailId());

			List<String> existingGsmRanges = requestDiscountGsmRepo
					.findByRequestDiscountDetailId(existing.getRequestDiscountDetailId()).stream()
					.map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).collect(Collectors.toList());

			boolean productOverlap = existingProducts.stream().anyMatch(newProductIds::contains);
			boolean gsmOverlap = existingGsmRanges.stream().anyMatch(newGsmRanges::contains);

			if (productOverlap && gsmOverlap) {
				conflict = true;
				conflictReason = "Selected products and GSM ranges already exist for this dealer/customer.";
				break;
			}
		}

		if (conflict) {
			throw new IllegalArgumentException(conflictReason);
		}

		/*
		 * --------------------------------------------------------- SAVE HEADER +
		 * DETAIL ---------------------------------------------------------
		 */
		RequestDiscountHeader reqHdr = requestDiscountHdrService.create(detail.getRequestDiscountHeader());

		detail.setRequestDiscountId(reqHdr.getRequestDiscountId());
		if (detail.getQuality() != null && !detail.getQuality().isEmpty()) {
			if (detail.getQuality().get(0).getValue() == 1000) {
				detail.setIncludesAllProducts("Yes");
			} else {
				detail.setIncludesAllProducts("No");
			}
		}
		if (detail.getGsmRanges() != null && !detail.getGsmRanges().isEmpty()) {
			if ("All Ranges".equalsIgnoreCase(detail.getGsmRanges().get(0))) {
				detail.setIncludesAllGsm("Yes");
			} else {
				detail.setIncludesAllGsm("No");
			}
		}
		detail = requestDiscountDetailRepo.save(detail);

		/*
		 * --------------------------------------------------------- SAVE PRODUCTS
		 * ---------------------------------------------------------
		 */
		List<RequestDiscountProduct> savedProducts = new ArrayList<>();

		for (Long pid : newProductIds) {
			RequestDiscountProduct p = new RequestDiscountProduct();
			p.setProductId(pid);
			p.setRequestDiscountDetailId(detail.getRequestDiscountDetailId());
			savedProducts.add(requestDiscountProductRepo.save(p));
		}

		/*
		 * --------------------------------------------------------- SAVE GSM RANGES
		 * (WITH requestDiscountProductId)
		 * ---------------------------------------------------------
		 */
		for (RequestDiscountProduct prod : savedProducts) {

			Long productId = prod.getProductId();
			Long rdpId = prod.getId();

			// GSM values applicable for this product only
			List<String> gsmForProduct = new ArrayList<>();

			ProductCatalog p = productRepository.findById(productId).orElse(null);
			if (p != null) {
				GsmPriceGroupMaster gsm = gsmPriceGroupMasterRepo.findByGroupName(p.getGsmGroupName());
				if (gsm != null) {
					gsmForProduct = Arrays.stream(gsm.getGsmRange().split(",")).map(String::trim)
							.collect(Collectors.toList());
				}
			}

			// Filter only those GSM ranges applicable to this product
			for (String range : newGsmRanges) {

				if (!gsmForProduct.contains(range))
					continue;

				String[] parts = range.split("-");
				if (parts.length < 2)
					continue;

				int from = Integer.parseInt(parts[0].trim());
				int to = Integer.parseInt(parts[1].trim());

				RequestDiscountGsm gsm = new RequestDiscountGsm();
				gsm.setGsmFrom(from);
				gsm.setGsmTo(to);
				gsm.setRequestDiscountDetailId(detail.getRequestDiscountDetailId());
				gsm.setRequestDiscountProductId(rdpId); // <<<<<< ADDED HERE
				requestDiscountGsmRepo.save(gsm);
			}
		}

		/*
		 * --------------------------------------------------------- SAVE SLABS
		 * ---------------------------------------------------------
		 */
		if (detail.getSlabEntries() != null) {
			for (String slab : detail.getSlabEntries()) {

				String[] slabParts = slab.replace("MT", "").split("-");
				if (slabParts.length < 3)
					continue;

				double from = Double.parseDouble(slabParts[0].trim());
				double to = slabParts[1].trim().equalsIgnoreCase("& Above") ? 10000
						: Double.parseDouble(slabParts[1].trim());
				double rate = Double.parseDouble(slabParts[2].trim());

				RequestDiscountSlab s = new RequestDiscountSlab();
				s.setSlabFrom(from);
				s.setSlabTo(to);
				s.setRatePerMt(rate);
				s.setRequestDiscountDetailId(detail.getRequestDiscountDetailId());
				requestDiscountSlabService.create(s);
			}
		}

		/*
		 * --------------------------------------------------------- RESPONSE FORMAT
		 * ---------------------------------------------------------
		 */
		detail.setQuality(productRepository.findAllById(newProductIds).stream()
				.map(p -> new LoadOptionsDto(p.getId(), p.getQuality())).collect(Collectors.toList()));

		detail.setGsmRanges(newGsmRanges);

		return detail;
	}

	@Transactional
	public RequestDiscountDetail update(RequestDiscountDetail detail) {
		boolean conflict = false;
		String conflictReason = "";

		// Normalize discountName (handle "Others")
		String discountName = detail.getRequestDiscountHeader().getDiscountName().equalsIgnoreCase("Others")
				? detail.getRequestDiscountHeader().getDiscountName1()
				: detail.getRequestDiscountHeader().getDiscountName();

		// Potential duplicates for conflict checking
		List<RequestDiscountDetail> duplicates = requestDiscountDetailRepo.findPotentialDuplicates(
				detail.getRequestDiscountHeader().getCustomer(),
				detail.getRequestDiscountHeader().getDealerDirectCustomer(),
				detail.getRequestDiscountHeader().getProductCategoryId(), discountName);

		// Expand productIds and GSM ranges (handling All Products / All Ranges)
		List<Long> expandedProductIds = new ArrayList<>();
		List<String> expandedGsmRanges = new ArrayList<>();

		List<LoadOptionsDto> incomingProducts = Optional.ofNullable(detail.getQuality())
				.orElse(Collections.emptyList());
		List<String> incomingGsmRanges = Optional.ofNullable(detail.getGsmRanges()).orElse(Collections.emptyList());

		// Expand products
		if (!incomingProducts.isEmpty()) {
			if (incomingProducts.get(0).getValue() == 1000) {
				expandedProductIds = productRepository
						.findByProductCategoryIdAndStatus(detail.getRequestDiscountHeader().getProductCategoryId(),
								"Active")
						.stream().map(ProductCatalog::getId).collect(Collectors.toList());
			} else {
				expandedProductIds = incomingProducts.stream().map(LoadOptionsDto::getValue)
						.collect(Collectors.toList());
			}
		}

		// Expand GSM ranges
		if (!incomingGsmRanges.isEmpty()) {

			String first = incomingGsmRanges.get(0);

			if ("All Ranges".equalsIgnoreCase(first)) {

				// MAKE IT FINAL
				final Set<String> groupNames = new LinkedHashSet<>();

				if (!expandedProductIds.isEmpty()) {

					// DO NOT REASSIGN groupNames  just addAll
					Set<String> temp = productRepository.findAllById(expandedProductIds).stream()
							.map(ProductCatalog::getGsmGroupName).filter(Objects::nonNull)
							.collect(Collectors.toCollection(LinkedHashSet::new));

					groupNames.addAll(temp);

				}
//				else if (!incomingProducts.isEmpty()) {
//
//					Long pid = incomingProducts.get(0).getValue();
//
//					productRepository.findById(pid).ifPresent(p -> {
//						if (p.getGsmGroupName() != null) {
//							groupNames.add(p.getGsmGroupName()); // SAFE
//						}
//					});
//				}

				if (!groupNames.isEmpty()) {

					List<GsmPriceGroupMaster> gsmGroups = gsmPriceGroupMasterRepo.findByGroupNameIn(groupNames);

					expandedGsmRanges = gsmGroups.stream()
							.flatMap(g -> Arrays.stream(Optional.ofNullable(g.getGsmRange()).orElse("").split(",")))
							.map(String::trim).filter(s -> !s.isEmpty())
							.collect(Collectors.toCollection(LinkedHashSet::new)).stream().collect(Collectors.toList());
				}

			} else {
				// explicit ranges provided
				expandedGsmRanges = incomingGsmRanges.stream().map(String::trim).filter(s -> !s.isEmpty())
						.collect(Collectors.toCollection(LinkedHashSet::new)).stream().collect(Collectors.toList());
				for(String s : expandedGsmRanges)
				  System.out.println("Explicity==================>"+s);
			}
		}

		// Conflict detection vs existing records
		for (RequestDiscountDetail existing : duplicates) {
			if (existing.getRequestDiscountDetailId().equals(detail.getRequestDiscountDetailId()))
				continue;

			List<Long> existingProducts = requestDiscountProductRepo
					.findProductIdsByRequestDiscountDetailId(existing.getRequestDiscountDetailId());

			List<RequestDiscountGsm> existingGsmEntities = requestDiscountGsmRepo
					.findByRequestDiscountDetailId(existing.getRequestDiscountDetailId());
			Set<String> existingGsmRanges = existingGsmEntities.stream().map(g -> g.getGsmFrom() + "-" + g.getGsmTo())
					.collect(Collectors.toSet());

			boolean productOverlap = existingProducts.stream().anyMatch(expandedProductIds::contains);
			boolean gsmOverlap = expandedGsmRanges.stream().anyMatch(existingGsmRanges::contains);

			if (productOverlap && gsmOverlap) {
				conflict = true;
				conflictReason = "The selected products and GSM ranges already exist for this dealer/customer.";
				break;
			}
		}

		if (conflict) {
			throw new IllegalArgumentException(conflictReason);
		}

		// Header history / approval handling (keeps your original behavior)

		RequestDiscountHeader reqHdr = requestDiscountHdrRepo.findById(detail.getRequestDiscountId())
				.orElseThrow(() -> new IllegalArgumentException("Request Discount Id Not Found"));

		if (reqHdr.getRequestDiscountApprovalStatusId() >= 30) {

			Optional<RequestDiscountHeader> getExistOpt = requestDiscountHdrRepo
					.findById(reqHdr.getRequestDiscountId());

			if (getExistOpt.isPresent()) {

				RequestDiscountHeader getExist = getExistOpt.get();

				int version = (detail.getRequestDiscountHeader() != null
						&& detail.getRequestDiscountHeader().getVersion() > 0)
								? detail.getRequestDiscountHeader().getVersion()
								: 1;

				// Check existing header history
				RequestDiscountHeaderTransaction existingHdrHistory = requestDiscountHdrTransactionRepo
						.findByRequestDiscountIdAndVersion(getExist.getRequestDiscountId(), version);

				if (existingHdrHistory == null) {

					/*
					 * --------------------------------------------------------- SAVE HEADER HISTORY
					 * ---------------------------------------------------------
					 */
					RequestDiscountHeaderTransaction history = new RequestDiscountHeaderTransaction();
					history.setCustomer(getExist.getCustomer());
					history.setDealerDirectCustomer(getExist.getDealerDirectCustomer());
					history.setProductCategoryId(getExist.getProductCategoryId());
					history.setDiscountName(getExist.getDiscountName());
					history.setDiscountName1(getExist.getDiscountName1());
					history.setApplicableFromDate(getExist.getApplicableFromDate());
					history.setApplicableToDate(getExist.getApplicableToDate());
					history.setRequestDate(getExist.getRequestDate());
					history.setReasonForTheDiscount(getExist.getReasonForTheDiscount());
					history.setRequestDiscountStatusId(getExist.getRequestDiscountStatusId());
					history.setRequestDiscountApprovalStatusId(getExist.getRequestDiscountApprovalStatusId());
					history.setApprovedBy(getExist.getApprovedBy());
					history.setApprovedOn(getExist.getApprovedOn());
					history.setPublishedBy(getExist.getPublishedBy());
					history.setPublishedOn(getExist.getPublishedOn());
					history.setAcknowledgedBy(getExist.getAcknowledgedBy());
					history.setAcknowledgedOn(getExist.getAcknowledgedOn());
					history.setFormNo(getExist.getFormNo());
					history.setRequestDiscountId(getExist.getRequestDiscountId());
					history.setVersion(version);
					history.setDispatchLocationGroupId(getExist.getDispatchLocationGroupId());
					history.setDiscountType(getExist.getDiscountType());
					history = requestDiscountHdrTransactionRepo.save(history);

					/*
					 * --------------------------------------------------------- RESET APPROVALS
					 * (keeps first approver active)
					 * ---------------------------------------------------------
					 */
					List<ApprovalsHistory> approvalHist = approvalsHistoryRepo.findByAppTypeAndId("Request Discount",
							getExist.getRequestDiscountId());

					for (int i = 1; i < approvalHist.size(); i++) {
						ApprovalsHistory h = approvalHist.get(i);
						h.setApprovedBy(0);
						h.setApproverRemarks("");
						h.setIsApproved(0);
						h.setIsCancelled(0);
						h.setShowApproval(i == 1 ? 1 : 0);
						approvalsHistoryRepo.save(h);
					}

					/*
					 * --------------------------------------------------------- FETCH EXISTING
					 * DETAIL ---------------------------------------------------------
					 */
					List<RequestDiscountDetail> existDetails = requestDiscountDetailRepo
							.findByRequestDiscountId(getExist.getRequestDiscountId());

					if (!existDetails.isEmpty()) {

						RequestDiscountDetail existDetail = existDetails.get(0);

						/*
						 * --------------------------------------------------------- SAVE DETAIL HISTORY
						 * ---------------------------------------------------------
						 */
						RequestDiscountDetailTransaction detailHistory = new RequestDiscountDetailTransaction();

						detailHistory.setDiscountBasisId(existDetail.getDiscountBasisId());
						detailHistory.setDiscountTypeId(existDetail.getDiscountTypeId());
						detailHistory.setDiscountPercentage(existDetail.getDiscountPercentage());
						detailHistory.setSpecificVolumeLimit(existDetail.getSpecificVolumeLimit());
						detailHistory.setDiscountMode(existDetail.getDiscountMode());
						detailHistory.setDiscountPerMt(existDetail.getDiscountPerMt());
						detailHistory.setMinimumMonthlyQty(existDetail.getMinimumMonthlyQty());
						detailHistory.setSlabType(existDetail.getSlabType());
						detailHistory.setNextReviewDate(existDetail.getNextReviewDate());
						detailHistory.setRequestDiscountTransactionId(history.getRequestDiscountTransactionId());
						detailHistory.setVersion(version);
						detailHistory.setRemarks(existDetail.getRemarks());
						detailHistory.setIncludesAllGsm(existDetail.getIncludesAllGsm());
						detailHistory.setIncludesAllProducts(existDetail.getIncludesAllProducts());
						detailHistory = requestDiscountDetailTransactionRepo.save(detailHistory);

						/*
						 * --------------------------------------------------------- PRODUCT HISTORY
						 * (Correct) ---------------------------------------------------------
						 */
						List<RequestDiscountProduct> existProds = requestDiscountProductRepo
								.findByRequestDiscountDetailId(existDetail.getRequestDiscountDetailId());

						for (RequestDiscountProduct p : existProds) {

							RequestDiscountProductTransaction pHist = new RequestDiscountProductTransaction();

							pHist.setProductId(p.getProductId());
							pHist.setRequestDiscountDetailTransactionId(
									detailHistory.getRequestDiscountDetailTransactionId());
							pHist.setVersion(version);

							// Save transaction + capture transaction ID for GSM
							pHist = requestDiscountProductTransactionRepo.save(pHist);

							/*
							 * --------------------------------------------------------- GSM HISTORY PER
							 * PRODUCT (Correctly linked)
							 * ---------------------------------------------------------
							 */
							List<RequestDiscountGsm> existGsms = requestDiscountGsmRepo
									.findByRequestDiscountProductId(p.getId());

							for (RequestDiscountGsm g : existGsms) {

								RequestDiscountGsmTransaction gHist = new RequestDiscountGsmTransaction();

								gHist.setGsmFrom(g.getGsmFrom());
								gHist.setGsmTo(g.getGsmTo());

								// IMPORTANT: Save under product transaction ID
								gHist.setRequestDiscountProductTransactionId(pHist.getId());

								gHist.setVersion(version);

								requestDiscountGsmTransactionRepo.save(gHist);
							}
						}

						/*
						 * --------------------------------------------------------- SLAB HISTORY
						 * ---------------------------------------------------------
						 */
						List<RequestDiscountSlab> existSlabs = requestDiscountSlabRepo
								.findByRequestDiscountDetailId(existDetail.getRequestDiscountDetailId());

						for (RequestDiscountSlab s : existSlabs) {

							RequestDiscountSlabTransaction sHist = new RequestDiscountSlabTransaction();

							sHist.setSlabFrom(s.getSlabFrom());
							sHist.setSlabTo(s.getSlabTo());
							sHist.setRatePerMt(s.getRatePerMt());
							sHist.setRequestDiscountDetailTransactionId(
									detailHistory.getRequestDiscountDetailTransactionId());
							sHist.setVersion(version);

							requestDiscountSlabTransactionRepo.save(sHist);
						}
					}
				}

				reqHdr.setRequestDiscountApprovalStatusId(10L);
			}
		}

		// ---------------Added new-------------------------------------------removed
		
		requestDiscountHdrRepo.save(reqHdr);

		// Load existing children
		List<RequestDiscountProduct> existingProducts = requestDiscountProductRepo
				.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());
		List<RequestDiscountGsm> existingGsms = requestDiscountGsmRepo
				.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());
		List<String> slabEntries = Optional.ofNullable(detail.getSlabEntries()).orElse(Collections.emptyList());

		// Set includesAll flags
		if (!incomingProducts.isEmpty()) {
			detail.setIncludesAllProducts(incomingProducts.get(0).getValue() == 1000 ? "Yes" : "No");
		} else {
			detail.setIncludesAllProducts("No");
		}
		if (!incomingGsmRanges.isEmpty()) {
			detail.setIncludesAllGsm("All Ranges".equalsIgnoreCase(incomingGsmRanges.get(0)) ? "Yes" : "No");
		} else {
			detail.setIncludesAllGsm("No");
		}

		// Save detail
		detail = requestDiscountDetailRepo.save(detail);

		// ----------------------------
		// PRODUCTS: Sync products and collect mapping productId ->
		// requestDiscountProductId
		// ----------------------------
		// Build incoming product id set (expanded)
		Set<Long> incomingProductSet = new LinkedHashSet<>(expandedProductIds);

		// Delete products that were removed
		Set<Long> existingProductIds = existingProducts.stream().map(RequestDiscountProduct::getProductId)
				.collect(Collectors.toSet());
		for (RequestDiscountProduct ep : existingProducts) {
			if (!incomingProductSet.contains(ep.getProductId())) {
				// delete this product row (and its gsm children)
				// first delete GSM rows linked to this product
				requestDiscountGsmRepo.deleteByRequestDiscountProductId(ep.getId());
				ep.setRequestDiscountDetail(null);
				requestDiscountProductRepo.delete(ep);
			}
		}

		// Refresh existingProducts after possible deletes
		existingProducts = requestDiscountProductRepo
				.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

		// Build productId -> requestDiscountProductId map from existing
		Map<Long, Long> productToReqProdId = new LinkedHashMap<>();
		for (RequestDiscountProduct ep : existingProducts) {
			productToReqProdId.put(ep.getProductId(), ep.getId());
		}

		// Add new products that don't exist yet
		for (Long pid : incomingProductSet) {
			if (!productToReqProdId.containsKey(pid)) {
				RequestDiscountProduct newProd = new RequestDiscountProduct();
				newProd.setRequestDiscountDetailId(detail.getRequestDiscountDetailId());
				newProd.setProductId(pid);
				RequestDiscountProduct savedProd = requestDiscountProductRepo.save(newProd);
				// map productId -> saved PK (requestDiscountProductId)
				productToReqProdId.put(pid, savedProd.getId());
			}
		}

		// ----------------------------
		// GSMS: Create GSM rows per product based on product's own GSM group only
		// ----------------------------

		// Delete all existing GSMs
		if (!existingGsms.isEmpty()) {
			for (RequestDiscountGsm eg : existingGsms) {
				eg.setRequestDiscountDetail(null);
				requestDiscountGsmRepo.delete(eg);
			}
		}

		// Build GSM ranges product-wise
		for (Map.Entry<Long, Long> entry : productToReqProdId.entrySet()) {

			Long productId = entry.getKey();
			Long requestDiscountProductId = entry.getValue();

			// Get product
			ProductCatalog product = productRepository.findById(productId).orElse(null);
			if (product == null)
				continue;

			// Get GSM group for product
			String groupName = product.getGsmGroupName();
			if (groupName == null || groupName.trim().isEmpty())
				continue;

			// Fetch GSM ranges only for this group's name
			List<GsmPriceGroupMaster> gsmGroups = gsmPriceGroupMasterRepo
					.findByGroupNameIn(Collections.singleton(groupName));

			// Extract ranges
			List<String> productGsmRanges = new ArrayList<String>();
			if("All Ranges".equalsIgnoreCase(incomingGsmRanges.get(0)))
				productGsmRanges = gsmGroups.stream()
					.flatMap(g -> Arrays.stream(Optional.ofNullable(g.getGsmRange()).orElse("").split(",")))
					.map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
			else {
				productGsmRanges = incomingGsmRanges;
			}

			// Now insert only these ranges for this product
			for (String gsmRange : productGsmRanges) {
				try {
					String[] parts = gsmRange.split("-");
					if (parts.length < 2)
						continue;

					int from = Integer.parseInt(parts[0].trim());
					int to = Integer.parseInt(parts[1].trim());

					RequestDiscountGsm newGsm = new RequestDiscountGsm();
					newGsm.setRequestDiscountDetailId(detail.getRequestDiscountDetailId());
					newGsm.setRequestDiscountProductId(requestDiscountProductId);
					newGsm.setGsmFrom(from);
					newGsm.setGsmTo(to);

					requestDiscountGsmRepo.save(newGsm);

				} catch (Exception ignored) {
				}
			}
		}

		// ----------------------------
		// SLABS: remove/create as per discountTypeId (keeps original behavior)
		// ----------------------------
		if (detail.getDiscountTypeId() == null || detail.getDiscountTypeId() != 3) {
			List<RequestDiscountSlab> getSlabs = requestDiscountSlabRepo
					.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());
			if (!getSlabs.isEmpty()) {
				requestDiscountSlabRepo.deleteAll(getSlabs);
			}
		} else if (detail.getDiscountTypeId() == 3 && !slabEntries.isEmpty()) {
			// remove old and create new
			List<RequestDiscountSlab> getSlabs = requestDiscountSlabRepo
					.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());
			if (!getSlabs.isEmpty()) {
				requestDiscountSlabRepo.deleteAll(getSlabs);
			}
			for (String slab : slabEntries) {
				String cleaned = slab.replaceAll("MT", "").trim();
				String[] slabRanges = cleaned.split("-");
				if (slabRanges.length < 3)
					continue;
				try {
					double slabFrom = Double.parseDouble(slabRanges[0].trim());
					double slabTo = "& Above".equalsIgnoreCase(slabRanges[1].trim()) ? 10000d
							: Double.parseDouble(slabRanges[1].trim());
					double ratePerMt = Double.parseDouble(slabRanges[2].trim());

					RequestDiscountSlab reqSlab = new RequestDiscountSlab();
					reqSlab.setSlabFrom(slabFrom);
					reqSlab.setSlabTo(slabTo);
					reqSlab.setRatePerMt(ratePerMt);
					reqSlab.setRequestDiscountDetailId(detail.getRequestDiscountDetailId());
					requestDiscountSlabService.create(reqSlab);
				} catch (NumberFormatException nfe) {
					// skip
				}
			}
			detail.setSlabEntries(slabEntries);
		}

		// Return the freshly loaded detail
		return detail;
	}

	// ---------------Comment By Lokesh-----------------------------
}
