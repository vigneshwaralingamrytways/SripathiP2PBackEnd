package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.PriceHistoryRequestDto;
import com.rytways.dto.PriceHistoryResponseDto;
import com.rytways.dto.PriceResponseDto;
import com.rytways.dto.PriceRevisionDTO;
import com.rytways.dto.ProductPriceDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.ClientUsers;
import com.rytways.model.CustomerMaster;
import com.rytways.model.CustomerPriceAck;
import com.rytways.model.PriceHistory;
import com.rytways.model.PriceListMapping;
import com.rytways.model.PriceListMasterItem;
import com.rytways.model.PriceListMasters;
import com.rytways.model.PriceListNameMaster;
import com.rytways.model.ProductCatalog;
import com.rytways.model.Region;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CustomerPriceAckRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.GsmPriceGroupMasterRepo;
import com.rytways.repository.PriceHistoryRepo;
import com.rytways.repository.PriceListMappingRepo;
import com.rytways.repository.PriceListMasterItemRepo;
import com.rytways.repository.PriceListMastersRepo;
import com.rytways.repository.PriceListNameRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RegionRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.PriceListMasterSpecification;

@Component
@Service
@Transactional
public class PriceListMasterService {

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private GsmPriceGroupMasterRepo gsmPriceGroupMasterRepo;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private PriceListMasterItemRepo priceListMasterItemRepo;

	@Autowired
	private PriceListMastersRepo priceListMastersRepo;

	@Autowired
	private RegionRepository regtMasterRepo;

	@Autowired
	private PriceHistoryRepo priceHistoryRepo;
	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private CustomerPriceAckRepo customerPriceAckRepo;

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private PriceListNameRepo priceListNameRepo;

	@Autowired
	private PriceListMappingRepo priceListMappingRepo;

	@Transactional
	public void savePrices(PriceListMasters req) {

		Optional<PriceListMasters> headerOpt = priceListMastersRepo.findOverlappingPriceList(req.getProductCategoryId(),
				req.getPriceListNameId(), req.getValidFrom(), req.getValidTo());
		PriceListMasters header;

		if (headerOpt.isPresent()) {
			// use existing header
			header = headerOpt.get();
		} else {
			// create new header
			PriceListMasters newHeader = new PriceListMasters();
			newHeader.setProductCategoryId(req.getProductCategoryId());
			newHeader.setRegionName(req.getRegionName());
			newHeader.setValidFrom(req.getValidFrom());
			newHeader.setValidTo(req.getValidTo());
			newHeader.setPriceListRemarks(req.getPriceListRemarks());
			newHeader.setPriceListNameId(req.getPriceListNameId());
			newHeader.setPriceStatus("Created");
			newHeader.setCreateUserId(req.getCreateUserId());

			header = priceListMastersRepo.save(newHeader);

			String apporoval = "PriceRequest";

			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
			if (approvalProcess.isPresent()) {

				int i = 0;
				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) header.getPriceId());
					approvalHistory.setAuthorityId(0);
					approvalHistory.setShowApproval(0);
					approvalHistory.setIsApproved(1);
					approvalHistory.setApprovedBy(header.getCreateUserId());

					approvalsHisRepo.save(approvalHistory);
				}
				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
				Collections.sort(authorities);
				for (ApprovalAuthorities authority : authorities) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) header.getPriceId());
					approvalHistory.setAuthorityId(authority.getAuthorityId());
					if ("Parallel".equalsIgnoreCase(approvalProcess.get().getApprovalType())) {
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

		// 2. Save or update items
		if (req.getItems() != null) {
			for (PriceListMasterItem itemReq : req.getItems()) {
				Optional<PriceListMasterItem> existing = priceListMasterItemRepo.findByPriceIdAndProductIdAndGsmRange(
						header.getPriceId(), itemReq.getProductId(), itemReq.getGsmRange());

				if (existing.isPresent()) {
					// update existing item
					PriceListMasterItem entity = existing.get();
					entity.setGsmRangePrice(itemReq.getGsmRangePrice());
					priceListMasterItemRepo.save(entity);
				} else {
					// create new item
					itemReq.setPriceId(header.getPriceId());
					itemReq.setRegionName(header.getRegionName());
					priceListMasterItemRepo.save(itemReq);
				}
			}
		}
	}

	@Transactional
	public List<PriceResponseDto> getProductsByGroupForGsmPriceList(PriceListMasters req) {

		Optional<PriceListMasters> headerOpt = priceListMastersRepo.findOverlappingPriceList(req.getProductCategoryId(),
				req.getPriceListNameId(), req.getValidFrom(), req.getValidTo());
		PriceListMasters header;

		if (headerOpt.isPresent()) {
			// use existing header
			header = headerOpt.get();
		} else {
			// create new header
			PriceListMasters newHeader = new PriceListMasters();
			newHeader.setProductCategoryId(req.getProductCategoryId());
			newHeader.setPriceListNameId(req.getPriceListNameId());
			newHeader.setValidFrom(req.getValidFrom());
			newHeader.setValidTo(req.getValidTo());
			newHeader.setPriceListRemarks(req.getPriceListRemarks());
			newHeader.setRegionName(req.getRegionName());
			newHeader.setPriceStatus("Created");
			newHeader.setCreateUserId(req.getCreateUserId());

			header = priceListMastersRepo.save(newHeader);

			String apporoval = "PriceRequest";

			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
			if (approvalProcess.isPresent()) {

				int i = 0;
				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) header.getPriceId());
					approvalHistory.setAuthorityId(0);
					approvalHistory.setShowApproval(0);
					approvalHistory.setIsApproved(1);
					approvalHistory.setApprovedBy(header.getCreateUserId());

					approvalsHisRepo.save(approvalHistory);
				}
				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
				Collections.sort(authorities);
				for (ApprovalAuthorities authority : authorities) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) header.getPriceId());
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

		// 2. Fetch products by category
		List<ProductCatalog> products = productRepository
				.findByProductCategoryIdAndStatusOrderByOrderSequence(header.getProductCategoryId(), "Active");

		// 3. Group products by groupId
		Map<Long, List<ProductCatalog>> grouped = products.stream().filter(s -> s.getGroupId() != null)
				.collect(Collectors.groupingBy(ProductCatalog::getGroupId));

		List<PriceResponseDto> result = new ArrayList<>();

		for (Map.Entry<Long, List<ProductCatalog>> entry : grouped.entrySet()) {
			Long groupId = entry.getKey();
			List<ProductCatalog> groupProducts = entry.getValue();

			// 4. Fetch GSM ranges for the group
			List<String> gsmRanges = gsmPriceGroupMasterRepo.findGsmRangesByGroupId(groupId);
			List<String> expandedGsmRanges = gsmRanges.stream().filter(Objects::nonNull)
					.flatMap(r -> Arrays.stream(r.split(","))).map(String::trim).filter(s -> !s.isEmpty())
					.collect(Collectors.toList());

			// 5. Prepare DTO
			PriceResponseDto groupDto = new PriceResponseDto();
			groupDto.setGroupId(groupId);
			groupDto.setGroupName(groupProducts.get(0).getGroup().getGroupName());
			groupDto.setGsmRanges(expandedGsmRanges);

			// Set header info
			Optional<PriceListNameMaster> priceListNameOpt = priceListNameRepo.findById(req.getPriceListNameId());
			if (priceListNameOpt.isPresent())
				groupDto.setPriceListName(priceListNameOpt.get().getPriceListName());
			groupDto.setValidFrom(header.getValidFrom());
			groupDto.setValidTo(header.getValidTo());
			groupDto.setProductCategoryId(header.getProductCategoryId());
			groupDto.setPriceListRemarks(header.getPriceListRemarks());

			// 6. Prepare product prices
			List<ProductPriceDto> productDtos = new ArrayList<>();
			for (ProductCatalog pm : groupProducts) {
				ProductPriceDto pDto = new ProductPriceDto();
				pDto.setProductId(pm.getId());
				pDto.setProductName(pm.getQuality());

				Map<String, BigDecimal> priceMap = new LinkedHashMap<>();
				for (String gsm : expandedGsmRanges) {
					String gsmKey = gsm.trim();

					Optional<PriceListMasterItem> existing = priceListMasterItemRepo
							.findByPriceIdAndProductIdAndGsmRange(header.getPriceId(), pm.getId(), gsmKey);

					PriceListMasterItem entity;
					if (existing.isPresent()) {
						entity = existing.get();
					} else {
						entity = new PriceListMasterItem();
						entity.setProductId(pm.getId());
						entity.setPriceId(header.getPriceId());
						entity.setGsmRange(gsmKey);
						entity.setGroupId(pm.getGroupId());
						entity.setGsmRangePrice(BigDecimal.ZERO);
						entity.setRegionName(header.getRegionName());
						entity = priceListMasterItemRepo.save(entity);

					}

					priceMap.put(gsmKey,
							entity.getGsmRangePrice() != null ? entity.getGsmRangePrice() : BigDecimal.ZERO);
				}

				pDto.setPrices(priceMap);
				pDto.setRegionName(header.getRegionName());
				pDto.setValidFrom(header.getValidFrom());
				pDto.setValidTo(header.getValidTo());
				productDtos.add(pDto);
			}

			groupDto.setProducts(productDtos);
			result.add(groupDto);
		}

		return result;
	}

	@Transactional(readOnly = true)
	public List<PriceResponseDto> getProductsByGroupForGsmPriceApp(PriceListMasters req) {

		// 1. Fetch products by category
		List<ProductCatalog> products = productRepository
				.findByProductCategoryIdAndStatusOrderByOrderSequence(req.getProductCategoryId(), "Active");

		// 2. Group by groupId
		Map<Long, List<ProductCatalog>> grouped = products.stream().filter(s -> s.getGroupId() != null)
				.collect(Collectors.groupingBy(ProductCatalog::getGroupId));

		List<PriceResponseDto> result = new ArrayList<>();

		for (Map.Entry<Long, List<ProductCatalog>> entry : grouped.entrySet()) {
			Long groupId = entry.getKey();
			List<ProductCatalog> groupProducts = entry.getValue();

			List<PriceListMasterItem> existingItems = priceListMasterItemRepo.findByPriceIdAndGroupId(req.getPriceId(),
					groupId);

			if (existingItems.isEmpty())
				continue;

			PriceResponseDto groupDto = new PriceResponseDto();
			groupDto.setGroupId(groupId);
			groupDto.setGroupName(groupProducts.get(0).getGroup().getGroupName());

			List<String> gsmRanges = existingItems.stream().map(PriceListMasterItem::getGsmRange).distinct()
					.collect(Collectors.toList());
			groupDto.setGsmRanges(gsmRanges);

			List<ProductPriceDto> productDtos = new ArrayList<>();

			for (ProductCatalog product : groupProducts) {
				List<PriceListMasterItem> productItems = existingItems.stream()
						.filter(i -> i.getProductId() == product.getId()) // primitive long fix
						.collect(Collectors.toList());

				if (productItems.isEmpty())
					continue;

				ProductPriceDto pDto = new ProductPriceDto();
				pDto.setProductId(product.getId());
				pDto.setProductName(product.getQuality());

				Map<String, BigDecimal> priceMap = new LinkedHashMap<>();
				Map<String, BigDecimal> oldPriceMap = new LinkedHashMap<>();
				Map<String, ProductPriceDto.OldPriceDto> oldPriceDetails = new LinkedHashMap<>();

				for (PriceListMasterItem item : productItems) {
					priceMap.put(item.getGsmRange(),
							item.getGsmRangePrice() != null ? item.getGsmRangePrice() : BigDecimal.ZERO);

					// fetch last history for this item
					Optional<PriceHistory> lastHistory = priceHistoryRepo
							.findTopByNewItemIdOrderByRevisedAtDesc(item.getPriceItemId());

					if (lastHistory.isPresent()) {
						oldPriceMap.put(item.getGsmRange(), lastHistory.get().getOldPrice());

						oldPriceDetails.put(item.getGsmRange(), new ProductPriceDto.OldPriceDto(
								lastHistory.get().getOldPrice(), lastHistory.get().getNewItemId()));
					}
				}

				pDto.setPrices(priceMap);
				pDto.setOldPrices(oldPriceMap);
				pDto.setOldPriceDetails(oldPriceDetails);
				productDtos.add(pDto);
			}

			if (!productDtos.isEmpty()) {
				groupDto.setProducts(productDtos);
				result.add(groupDto);
			}
		}

		return result;
	}

	@Transactional
	public void revisePrices(PriceListMasters req) {
		// 1. Get all regions
		List<String> allRegions = regtMasterRepo.findAll().stream().map(r -> r.getRegionName())
				.collect(Collectors.toList());

		// 2. Decide based on revisionType
		String revisionType = req.getRevisionType(); // transient field from frontend
		if (revisionType == null) {
			throw new RuntimeException("Revision type is required");
		}

		switch (revisionType) {
		case "Increament":
			applyIncrementOrDecrement(req, allRegions, true);
			break;

		case "Decreament":
			applyIncrementOrDecrement(req, allRegions, false);
			break;

		case "DefaultRange":
			applyThisItemChangeAllRegions(req, allRegions);
			break;

		// you can add more cases here later
		default:
			throw new RuntimeException("Unsupported revision type: " + revisionType);
		}
	}

	@Transactional
	private void applyIncrementOrDecrement(PriceListMasters req, List<String> allRegions, boolean isIncrement) {
		// 1. Find old master for base region
		Optional<PriceListMasters> srcOpt = priceListMastersRepo
				.findByProductCategoryIdAndRegionNameAndValidFromAndValidTo(req.getProductCategoryId(),
						req.getRegionName(), req.getOldValidFrom(), req.getOldValidTo());

//		if (!srcOpt.isPresent()) {
//			throw new RuntimeException("Source old master not found for selected region");
//		}

		if (!srcOpt.isPresent() || !"Approved".equalsIgnoreCase(srcOpt.get().getPriceStatus())) {
			throw new RuntimeException("Source old master not found or not approved for selected region");
		}
		PriceListMasters srcMaster = srcOpt.get();

		// 2. Validate dates
		if (req.getOldValidTo().isBefore(req.getValidFrom())) {
			throw new RuntimeException("Please select correct from date. New valid-from should be <= old valid-to.");
		}

		// 3. Adjust old valid-to
		LocalDate adjustedValidTo = req.getValidFrom().minusDays(1);
		priceListMastersRepo.updateValidToByProductCategoryAndDates(req.getProductCategoryId(), req.getOldValidFrom(),
				req.getOldValidTo(), adjustedValidTo);

		// 4. Load old items
		List<PriceListMasterItem> srcItems = priceListMasterItemRepo.findByPriceId(srcMaster.getPriceId());

		// 5. Fetch all products by category
		List<ProductCatalog> products = productRepository
				.findByProductCategoryIdAndStatusOrderByOrderSequence(req.getProductCategoryId(), "Active");
		Map<Long, List<ProductCatalog>> grouped = products.stream()
				.collect(Collectors.groupingBy(ProductCatalog::getGroupId));

		// 6. Iterate regions
		for (String region : allRegions) {
			PriceListMasters newMaster = new PriceListMasters();
			newMaster.setProductCategoryId(req.getProductCategoryId());
			newMaster.setRegionName(region);
			newMaster.setValidFrom(req.getValidFrom());
			newMaster.setValidTo(req.getValidTo());
			newMaster.setPriceListRemarks(req.getPriceListRemarks());
			newMaster.setCreateUserId(req.getCreateUserId());
			newMaster.setPriceStatus("Created");
			PriceListMasters savedMaster = priceListMastersRepo.save(newMaster);

			// Approval Process Created

			String apporoval = "PriceRequest";

			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
			if (approvalProcess.isPresent()) {

				int i = 0;
				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) savedMaster.getPriceId());
					approvalHistory.setAuthorityId(0);
					approvalHistory.setShowApproval(0);
					approvalHistory.setIsApproved(1);
					approvalHistory.setApprovedBy(savedMaster.getCreateUserId());

					approvalsHisRepo.save(approvalHistory);
				}
				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
				Collections.sort(authorities);
				for (ApprovalAuthorities authority : authorities) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId((long) savedMaster.getPriceId());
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

			List<PriceListMasterItem> newItems = new ArrayList<>();

			for (Map.Entry<Long, List<ProductCatalog>> entry : grouped.entrySet()) {
				Long groupId = entry.getKey();
				List<ProductCatalog> groupProducts = entry.getValue();

				// get GSM ranges
				List<String> gsmRanges = gsmPriceGroupMasterRepo.findGsmRangesByGroupId(groupId);
				List<String> expandedGsmRanges = gsmRanges.stream().flatMap(r -> Arrays.stream(r.split(",")))
						.map(String::trim).collect(Collectors.toList());

				for (ProductCatalog product : groupProducts) {
					for (String gsm : expandedGsmRanges) {
						Optional<PriceListMasterItem> oldItemOpt = srcItems.stream()
								.filter(i -> i.getProductId() == product.getId() && i.getGsmRange().equals(gsm))
								.findFirst();

						BigDecimal base = oldItemOpt.map(PriceListMasterItem::getGsmRangePrice).orElse(BigDecimal.ZERO);

						// ? Fixed condition: empty/null lists mean "apply to all"
						boolean regionMatch = (req.getRegionNames() == null || req.getRegionNames().isEmpty()
								|| req.getRegionNames().contains(region));
						boolean productMatch = (req.getProductIds() == null || req.getProductIds().isEmpty()
								|| req.getProductIds().contains(product.getId()));

						BigDecimal newPrice;
						if (regionMatch && productMatch) {
							BigDecimal delta = req.getPrice() == null ? BigDecimal.ZERO : req.getPrice();
							newPrice = isIncrement ? base.add(delta) : base.subtract(delta);
						} else {
							newPrice = base;
						}

						// Save new item
						PriceListMasterItem newItem = new PriceListMasterItem();
						newItem.setPriceId(savedMaster.getPriceId());
						newItem.setProductId(product.getId());
						newItem.setGroupId(groupId);
						newItem.setGsmRange(gsm);
						newItem.setGsmRangePrice(newPrice);
						newItem.setRegionName(savedMaster.getRegionName());
						PriceListMasterItem savedItem = priceListMasterItemRepo.save(newItem);
						newItems.add(savedItem);

						// Save history if price changed
						if (base.compareTo(newPrice) != 0) {
							PriceHistory history = new PriceHistory();
							history.setProductId(product.getId());
							history.setGroupId(groupId);
							history.setRegionName(region);
							history.setGsmRange(gsm);
							history.setOldPrice(base);
							history.setNewPrice(newPrice);
							history.setNewItemId(savedItem.getPriceItemId()); // link PK
							history.setValidFrom(req.getValidFrom());
							history.setValidTo(req.getValidTo());
							history.setRevisedBy(req.getCreateUserId());
							history.setRevisedAt(LocalDateTime.now());
							history.setRemarks(req.getPriceListRemarks());
							priceHistoryRepo.save(history);
						}
					}
				}
			}

			priceListMasterItemRepo.saveAll(newItems);
		}
	}

	private void applyThisItemChangeAllRegions(PriceListMasters req, List<String> allRegions) {
		// frontend passes edited items in request
		List<PriceListMasterItem> srcItems = req.getItems();
		if (srcItems == null || srcItems.isEmpty()) {
			throw new RuntimeException("No items provided for ThisItemChangeApplyOnAllRegion");
		}

		// Adjust old valid-to
		LocalDate adjustedValidTo = req.getValidFrom().minusDays(1);
		priceListMastersRepo.updateValidToByProductCategoryAndDates(req.getProductCategoryId(), req.getOldValidFrom(),
				req.getOldValidTo(), adjustedValidTo);

		// Fetch all products for category
		List<ProductCatalog> products = productRepository
				.findByProductCategoryIdAndStatusOrderByOrderSequence(req.getProductCategoryId(), "Active");
		Map<Long, List<ProductCatalog>> grouped = products.stream()
				.collect(Collectors.groupingBy(ProductCatalog::getGroupId));

		for (String region : allRegions) {
			PriceListMasters newMaster = new PriceListMasters();
			newMaster.setProductCategoryId(req.getProductCategoryId());
			newMaster.setRegionName(region);
			newMaster.setValidFrom(req.getValidFrom());
			newMaster.setValidTo(req.getValidTo());
			newMaster.setPriceListRemarks(req.getPriceListRemarks());
			newMaster.setCreateUserId(req.getCreateUserId());
			newMaster = priceListMastersRepo.save(newMaster);

			List<PriceListMasterItem> newItems = new ArrayList<>();

			for (Map.Entry<Long, List<ProductCatalog>> entry : grouped.entrySet()) {
				Long groupId = entry.getKey();
				List<ProductCatalog> groupProducts = entry.getValue();

				// fetch GSM ranges for this group
				List<String> gsmRanges = gsmPriceGroupMasterRepo.findGsmRangesByGroupId(groupId);
				List<String> expandedGsmRanges = gsmRanges.stream().flatMap(r -> Arrays.stream(r.split(",")))
						.map(String::trim).collect(Collectors.toList());

				for (ProductCatalog product : groupProducts) {
					for (String gsm : expandedGsmRanges) {
						// find if user provided edited item
						Optional<PriceListMasterItem> editedItemOpt = srcItems.stream()
								.filter(i -> i.getProductId() == product.getId() // works for long
										&& i.getGsmRange().equals(gsm))
								.findFirst();

						PriceListMasterItem newItem = new PriceListMasterItem();
						newItem.setPriceId(newMaster.getPriceId());
						newItem.setProductId(product.getId());
						newItem.setGroupId(groupId);
						newItem.setGsmRange(gsm);

						if (editedItemOpt.isPresent()) {
							newItem.setGsmRangePrice(editedItemOpt.get().getGsmRangePrice());
						} else {
							// If missing, initialize with 0
							newItem.setGsmRangePrice(BigDecimal.ZERO);
						}

						newItems.add(newItem);
					}
				}
			}

			// save in batch
			priceListMasterItemRepo.saveAll(newItems);
		}
	}

	public List<PriceHistory> getPriceHistoryByItemId(Long priceItemId) {
		return priceHistoryRepo.findByNewItemId(priceItemId);
	}

	@Transactional(readOnly = true)
	public List<PriceHistoryResponseDto> getPriceHistoryByProduct(PriceHistoryRequestDto req) {

		// 1. Filter PriceListMasters by region and validFrom/validTo
		List<PriceListMasters> priceLists = priceListMastersRepo.findAll().stream()
				.filter(p -> p.getPriceStatus().equalsIgnoreCase("Approved"))
				.filter(p -> p.getRegionName().equals(req.getRegionName())
						&& p.getPriceListNameId().equals(req.getPriceListNameId())
						&& !p.getValidFrom().isAfter(req.getValidFrom()) && !p.getValidTo().isAfter(req.getValidTo()))
				.collect(Collectors.toList());

		System.out.println("pr9ce========?" + req.getPriceListNameId());
		if (priceLists.isEmpty())
			return Collections.emptyList();

		List<PriceHistoryResponseDto> historyList = new ArrayList<>();

		// 2. For each PriceListMasters, fetch items for this product
		for (PriceListMasters master : priceLists) {
			List<PriceListMasterItem> items = priceListMasterItemRepo.findByPriceIdAndProductId(master.getPriceId(),
					req.getProductId());

			if (items.isEmpty())
				continue;

			Map<String, BigDecimal> prices = new LinkedHashMap<>();
			for (PriceListMasterItem item : items) {
				prices.put(item.getGsmRange(), item.getGsmRangePrice());
			}

			PriceHistoryResponseDto dto = new PriceHistoryResponseDto();
			dto.setValidFrom(master.getValidFrom());
			dto.setValidTo(master.getValidTo());
			dto.setProductName(items.get(0).getProduct().getQuality());
			dto.setPrices(prices);

			historyList.add(dto);
		}

		return historyList;
	}

	@Transactional
	public void reviseBatchPrices(List<PriceRevisionDTO> requests) {

		if (requests == null || requests.isEmpty()) {
			throw new RuntimeException("No revision requests provided");
		}

		for (PriceRevisionDTO dto : requests) {
			Long categoryId = dto.getProductCategoryId();
			String regionName = dto.getRegionName();

			// ?? Step 2: Get all PriceListMasters for that category & region
			List<PriceListMasters> masters = priceListMastersRepo
					.findByProductCategoryIdAndRegionNameAndPriceListNameId(categoryId, regionName,
							dto.getPriceListNameId());

			if (masters.isEmpty()) {
				continue;
			}

			// it will check all prices
			LocalDate newFrom = dto.getValidFrom();
			LocalDate newTo = dto.getValidTo();
			LocalDate oldFrom = dto.getOldValidFrom();
			LocalDate oldTo = dto.getOldValidTo();

			for (PriceListMasters existing : masters) {
				if (!"Approved".equalsIgnoreCase(existing.getPriceStatus())) {
					continue;
				}
				// ? Skip the record being revised
				if (existing.getValidFrom() != null && existing.getValidTo() != null
						&& existing.getValidFrom().equals(oldFrom) && existing.getValidTo().equals(oldTo)) {
					continue;
				}

				// ?? UNIVERSAL OVERLAP CHECK
				if (existing.getValidFrom() != null && existing.getValidTo() != null && newFrom != null && newTo != null
						&& !newTo.isBefore(existing.getValidFrom()) && // newTo >= existingFrom
						!newFrom.isAfter(existing.getValidTo())) { // newFrom <= existingTo

					throw new RuntimeException("Date range overlaps with existing record: [" + existing.getValidFrom()
							+ " to " + existing.getValidTo() + "] for region: " + regionName);
				}
			}

			int unapprovedCount = 0;

			// ?? Step 3: Check approval status for each master
			for (PriceListMasters master : masters) {
				List<ApprovalsHistory> approvals = approvalsHisRepo.findByIsApprovedAndAppTypeAndId(0, "PriceRequest",
						master.getPriceId());

				if (approvals != null && !approvals.isEmpty()) {
					unapprovedCount += 1;
				}
			}

			// ?? Step 4: Throw error if more than one unapproved record exists
			if (unapprovedCount > 1) {
				throw new RuntimeException("Multiple unapproved price lists found for this region: " + regionName);
			}
		}

		// Extract general info from the first row
		Long categoryId = requests.get(0).getProductCategoryId();
		LocalDate validFrom = requests.get(0).getValidFrom();
		LocalDate validTo = requests.get(0).getValidTo();
		LocalDate oldValidFrom = requests.get(0).getOldValidFrom() != null ? requests.get(0).getOldValidFrom()
				: requests.get(0).getValidFrom();
		LocalDate oldValidTo = requests.get(0).getOldValidTo() != null ? requests.get(0).getOldValidTo()
				: requests.get(0).getValidTo();
		Integer userId = requests.get(0).getCreateUserId();
		String remarks = requests.get(0).getPriceListRemarks();

		// Detect if applyAll is requested
		boolean applyAll = false;
		for (PriceRevisionDTO r : requests) {
			if (r.getProductId() == null) {
				applyAll = true;
				break;
			}
		}

		// Fetch all regions and products
		List<String> allRegions = new ArrayList<String>();
		for (Region r : regtMasterRepo.findAll()) {
			allRegions.add(r.getRegionName());
		}

		List<ProductCatalog> allProducts = productRepository
				.findByProductCategoryIdAndStatusOrderByOrderSequence(categoryId, "Active");
		Map<Long, List<ProductCatalog>> grouped = new HashMap<Long, List<ProductCatalog>>();
		for (ProductCatalog p : allProducts) {
			if (!grouped.containsKey(p.getGroupId())) {
				grouped.put(p.getGroupId(), new ArrayList<ProductCatalog>());
			}
			grouped.get(p.getGroupId()).add(p);
		}

		// Group by region for normal mode
		Map<String, List<PriceRevisionDTO>> byRegion = new HashMap<String, List<PriceRevisionDTO>>();
		for (PriceRevisionDTO r : requests) {
			if (r.getRegionName() != null) {
				if (!byRegion.containsKey(r.getRegionName())) {
					byRegion.put(r.getRegionName(), new ArrayList<PriceRevisionDTO>());
				}
				byRegion.get(r.getRegionName()).add(r);
			}
		}

		Set<String> requestedRegions = requests.stream().map(PriceRevisionDTO::getRegionName).filter(Objects::nonNull)
				.collect(Collectors.toSet());

		// group incoming requests by priceListNameId
		Map<Long, List<PriceRevisionDTO>> byPriceListNameId = new HashMap<>();
		for (PriceRevisionDTO r : requests) {
			if (r.getPriceListNameId() != null) {
				byPriceListNameId.computeIfAbsent(r.getPriceListNameId(), k -> new ArrayList<>()).add(r);
			}
		}

		Set<Long> requestedPriceListNameIds = byPriceListNameId.keySet();

		for (String region : requestedRegions) {
			for (Long priceListNameIdKey : requestedPriceListNameIds) {
				// 1. Create new master per region
				PriceListMasters newMaster = new PriceListMasters();
				newMaster.setPriceListNameId(priceListNameIdKey);
				newMaster.setProductCategoryId(categoryId);
				newMaster.setRegionName(region);
				newMaster.setValidFrom(validFrom);
				newMaster.setValidTo(validTo);
				newMaster.setPriceListRemarks(remarks);
				newMaster.setCreateUserId(userId);
				newMaster.setPriceStatus("Created");

				PriceListMasters savedMaster = priceListMastersRepo.save(newMaster);
				createApproval(savedMaster);

				// 2. Product overrides for this region
				Map<Long, PriceRevisionDTO> productOverrides = new HashMap<Long, PriceRevisionDTO>();
				List<PriceRevisionDTO> regionDtos = byRegion.get(region);
				if (regionDtos != null) {
					for (PriceRevisionDTO dto : regionDtos) {
						if (dto.getProductId() != null) {
							productOverrides.put(dto.getProductId(), dto);
						}
					}
				}

				List<PriceListMasterItem> newItems = new ArrayList<PriceListMasterItem>();

				for (Map.Entry<Long, List<ProductCatalog>> entry : grouped.entrySet()) {
					Long groupId = entry.getKey();
					List<ProductCatalog> groupProducts = entry.getValue();

					List<String> gsmRanges = gsmPriceGroupMasterRepo.findGsmRangesByGroupId(groupId);
					List<String> expandedGsmRanges = new ArrayList<String>();
					for (String r : gsmRanges) {
						String[] split = r.split(",");
						for (String s : split) {
							expandedGsmRanges.add(s.trim());
						}
					}

					for (ProductCatalog product : groupProducts) {
						for (String gsm : expandedGsmRanges) {
							// 3. Get old base price
							BigDecimal base = getOldPrice(categoryId, region, priceListNameIdKey, product.getId(), gsm,
									oldValidFrom, oldValidTo);
							BigDecimal newPrice = base;

							if (applyAll) {
								for (PriceRevisionDTO dto : requests) {
									boolean isApplicable = (dto.getProductId() == null && dto.getRegionName() == null)
											|| (dto.getProductId() != null
													&& dto.getProductId().equals(product.getId()))
											|| (dto.getRegionName() != null && dto.getRegionName().equals(region));
									if (!isApplicable)
										continue;

									boolean isIncrement;
									String revType = dto.getRevisionType().trim().toLowerCase();
									switch (revType) {
									case "increment":
									case "increament":
										isIncrement = true;
										break;
									case "decrement":
									case "decreament":
										isIncrement = false;
										break;
									default:
										throw new RuntimeException(
												"Unsupported revision type: " + dto.getRevisionType());
									}
									BigDecimal delta = dto.getPrice() == null ? BigDecimal.ZERO : dto.getPrice();
									newPrice = isIncrement ? newPrice.add(delta) : newPrice.subtract(delta);
								}
							} else {
								PriceRevisionDTO override = productOverrides.get(product.getId());
								if (override != null) {
									boolean isIncrement;
									String revType = override.getRevisionType().trim().toLowerCase();
									switch (revType) {
									case "increment":
									case "increament":
										isIncrement = true;
										break;
									case "decrement":
									case "decreament":
										isIncrement = false;
										break;
									default:
										throw new RuntimeException(
												"Unsupported revision type: " + override.getRevisionType());
									}
									BigDecimal delta = override.getPrice() == null ? BigDecimal.ZERO
											: override.getPrice();
									newPrice = isIncrement ? base.add(delta) : base.subtract(delta);
								}
							}

							// 4. Save item
							PriceListMasterItem newItem = new PriceListMasterItem();
							newItem.setPriceId(savedMaster.getPriceId());
							newItem.setRegionName(savedMaster.getRegionName());
							newItem.setProductId(product.getId());
							newItem.setGroupId(groupId);
							newItem.setGsmRange(gsm);
							newItem.setGsmRangePrice(newPrice);
							PriceListMasterItem savedItem = priceListMasterItemRepo.save(newItem);
							newItems.add(savedItem);

							// 5. Save history only if changed
							if (base.compareTo(newPrice) != 0) {
								PriceHistory history = new PriceHistory();
								history.setProductId(product.getId());
								history.setGroupId(groupId);
								history.setRegionName(region);
								history.setGsmRange(gsm);
								history.setOldPrice(base);
								history.setNewPrice(newPrice);
								history.setNewItemId(savedItem.getPriceItemId());
								history.setValidFrom(validFrom);
								history.setValidTo(validTo);
								history.setRevisedBy(userId);
								history.setRevisedAt(LocalDateTime.now());
								history.setRemarks(remarks);
								priceHistoryRepo.save(history);
							}
						}
					}

				}
				priceListMasterItemRepo.saveAll(newItems);
			}
		}
		LocalDate adjustedValidTo = requests.get(0).getValidFrom().minusDays(1);
		priceListMastersRepo.updateValidToByProductCategoryAndDatesAndPriceListNameIdIn(
				requests.get(0).getProductCategoryId(), requests.get(0).getOldValidFrom(),
				requests.get(0).getOldValidTo(), adjustedValidTo, requestedPriceListNameIds);
	}

	private BigDecimal getOldPrice(Long categoryId, String region, Long priceListNameId, Long productId, String gsm,
			LocalDate oldFrom, LocalDate oldTo) {

//		Optional<PriceListMasters> srcOpt = priceListMastersRepo
//				.findByProductCategoryIdAndRegionNameAndPriceListNameIdAndValidFromAndValidTo(categoryId, region,
//						priceListNameId, oldFrom, oldTo);

	    Optional<PriceListMasters> srcOpt = priceListMastersRepo
	            .findByProductCategoryIdAndRegionNameAndPriceListNameIdAndValidFromAndValidToAndPriceStatusOrderByPriceIdDesc(
	                    categoryId, region, priceListNameId, oldFrom, oldTo, "Approved");
		if (!srcOpt.isPresent()) {
			return BigDecimal.ZERO;
		}

		List<PriceListMasterItem> srcItems = priceListMasterItemRepo.findByPriceId(srcOpt.get().getPriceId());
		if (!srcOpt.isPresent() || !"Approved".equalsIgnoreCase(srcOpt.get().getPriceStatus())) {
			return BigDecimal.ZERO;
		}
		return srcItems.stream().filter(i -> i.getProductId() == productId && gsm.equals(i.getGsmRange()))
				.map(PriceListMasterItem::getGsmRangePrice).findFirst().orElse(BigDecimal.ZERO);

	}

	private void createApproval(PriceListMasters savedMaster) {
		String processName = "PriceRequest";

		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(processName);
		if (approvalProcess.isPresent()) {
			int i = 0;
			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long) savedMaster.getPriceId());
				approvalHistory.setAuthorityId(0);
				approvalHistory.setShowApproval(0);
				approvalHistory.setIsApproved(1);
				approvalHistory.setApprovedBy(savedMaster.getCreateUserId());
				approvalsHisRepo.save(approvalHistory);
			}

			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
			Collections.sort(authorities);
			for (ApprovalAuthorities authority : authorities) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId((long) savedMaster.getPriceId());
				approvalHistory.setAuthorityId(authority.getAuthorityId());

				if ("Parallel".equalsIgnoreCase(approvalProcess.get().getApprovalType())) {
					approvalHistory.setShowApproval(1);
				} else {
					approvalHistory.setShowApproval(i == 0 ? 1 : 0);
				}

				approvalsHisRepo.save(approvalHistory);
				i++;
			}
		}
	}

	public List<PriceListMasters> searchPriceMaster(PriceListMasters request) {

		List<Specification<PriceListMasters>> specs = new ArrayList<Specification<PriceListMasters>>();

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);
		System.out.println(
				"client users==========================================" + clientUser.isPresent() + "===============");

		if (request.getProductCategoryId() != null && request.getProductCategoryId() > 0) {
			specs.add(PriceListMasterSpecification.productCategoryId(request.getProductCategoryId()));
		}
		if (request.getRegionName() != null && !request.getRegionName().isEmpty()) {
			specs.add(PriceListMasterSpecification.regionName(request.getRegionName()));
		}
		if (request.getFromDate() != null) {
			specs.add(PriceListMasterSpecification.fromDate(request.getFromDate()));
		}
		if (request.getToDate() != null) {
			specs.add(PriceListMasterSpecification.toDate(request.getToDate()));
		}
		if (request.getPriceStatus() != null && !request.getPriceStatus().isEmpty()) {
			specs.add(PriceListMasterSpecification.priceStatus(request.getPriceStatus()));
		}
		if (clientUser.isPresent()) {
			specs.add(PriceListMasterSpecification.regionName(clientUser.get().getCustomer().getRegion()));

		}
		specs.add(PriceListMasterSpecification.priceStatusNotEqual("Rejected"));
		Specification<PriceListMasters> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		List<PriceListMasters> prices = priceListMastersRepo.findAll(combinedSpec);

		if (request.isPriceRevision()) {
			if (!clientUser.isPresent()) {
				// ? Filter only latest approved per productCategoryId + regionName
				Map<String, PriceListMasters> latestPriceMap = new HashMap<>();
				for (PriceListMasters price : prices) {
					if ("Rejected".equalsIgnoreCase(price.getPriceStatus())) {
						continue;
					}
					String key = price.getProductCategoryId() + "_" + price.getRegionName() + "_"
							+ price.getPriceListNameId();

					PriceListMasters existing = latestPriceMap.get(key);

					if (existing == null) {
						latestPriceMap.put(key, price);
						continue;
					}

					// Pick the one with latest 'validTo' date
					if (price.getValidTo() != null && existing.getValidTo() != null
							&& price.getValidTo().isAfter(existing.getValidTo())) {
						latestPriceMap.put(key, price);
					}
				}

				prices = new ArrayList<>(latestPriceMap.values());
			}
		} else if (!clientUser.isPresent()) {

//			LocalDate today = LocalDate.now();
//
//			Map<String, PriceListMasters> currentPriceMap = new HashMap<>();
//
//			for (PriceListMasters price : prices) {
//
////				// ? Only Approved
////				if (!"Approved".equalsIgnoreCase(price.getPriceStatus())) {
////					continue;
////				}
////
//				String key = price.getProductCategoryId() + "_" + price.getRegionName() + "_"
//						+ price.getPriceListNameId();
////
////				// ? Check CURRENT (today-based)
////				if (price.getValidFrom() != null && price.getValidTo() != null && !today.isBefore(price.getValidFrom())
////						&& !today.isAfter(price.getValidTo())) {
////
////					PriceListMasters existing = currentPriceMap.get(key);
////
////					// Handle multiple active (just in case)
////					if (existing == null || price.getValidTo().isAfter(existing.getValidTo())) {
////						currentPriceMap.put(key, price);
////					}
////				}
//
//				if ("Approved".equalsIgnoreCase(price.getPriceStatus()) && price.getValidFrom() != null
//						&& price.getValidTo() != null && !today.isBefore(price.getValidFrom())
//						&& !today.isAfter(price.getValidTo())) {
//					currentPriceMap.put(key, price);
//					continue;
//				}
//
//				if (price.getValidTo() != null && price.getValidTo().isBefore(today))
//					currentPriceMap.put(key, price);
//			}
//
			LocalDate today = LocalDate.now();

			Map<String, PriceListMasters> currentPriceMap = new HashMap<>();

			for (PriceListMasters price : prices) {
				 

				String key = price.getProductCategoryId() + "_" + price.getRegionName() + "_"
						+ price.getPriceListNameId();

				PriceListMasters existing = currentPriceMap.get(key);

				boolean isApprovedActive = "Approved".equalsIgnoreCase(price.getPriceStatus())
						&& price.getValidFrom() != null && price.getValidTo() != null
						&& !today.isBefore(price.getValidFrom()) && !today.isAfter(price.getValidTo());

				boolean isExpired = price.getValidTo() != null && price.getValidTo().isBefore(today);

				if (existing == null) {
					currentPriceMap.put(key, price);
					continue;
				}

				boolean existingApprovedActive = "Approved".equalsIgnoreCase(existing.getPriceStatus())
						&& existing.getValidFrom() != null && existing.getValidTo() != null
						&& !today.isBefore(existing.getValidFrom()) && !today.isAfter(existing.getValidTo());

				// 1?? Priority: Approved + Active
				if (!existingApprovedActive && isApprovedActive) {
					currentPriceMap.put(key, price);
				}

				// 2?? If both same type ? pick latest
				else if (existingApprovedActive == isApprovedActive) {

					if (price.getValidTo() != null && existing.getValidTo() != null
							&& price.getValidTo().isAfter(existing.getValidTo())) {
						currentPriceMap.put(key, price);
					}
				}

				// 3?? Fallback: expired only if no active exists
				else if (!existingApprovedActive && isExpired) {

					if (existing.getValidTo() == null || price.getValidTo().isAfter(existing.getValidTo())) {
						currentPriceMap.put(key, price);
					}
				}
			}
			prices = new ArrayList<>(currentPriceMap.values());
		} else {

			List<Long> priceListNameIds = priceListMappingRepo.findByCustomerId(clientUser.get().getCustomerId())
					.stream().map(item -> item.getPriceListNameId()).collect(Collectors.toList());

			List<PriceListMasters> filteredPrices = prices.stream()
					.filter(item -> priceListNameIds.contains(item.getPriceListNameId())).collect(Collectors.toList());

			return filteredPrices.stream().map(price -> {
				entityManager.detach(price);

				Optional<CustomerPriceAck> ack = customerPriceAckRepo
						.findByCustomerIdAndPriceId(clientUser.get().getCustomerId(), price.getPriceId());

				// ? Override priceStatus before returning
				if (ack.isPresent() && ack.get().getAcknowledgedBy() != null) {
					price.setPriceStatus("Acknowledged");
				} else {
					price.setPriceStatus("Pending");
				}

				return price;
			}).collect(Collectors.toList());
		}

		return prices;
	}

	public String updateStatus(Long priceId) {

		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> userOpt = clientUserRepository.findByUserName(userName);
		if (!userOpt.isPresent())
			return "User not found";

		CustomerMaster customer = userOpt.get().getCustomer();

		// Step 1: Save acknowledgement for the given priceId
		Optional<PriceListMasters> priceOpt = priceListMastersRepo.findById(priceId);
		if (!priceOpt.isPresent())
			return "Price not found";

		PriceListMasters price = priceOpt.get();

		Optional<CustomerPriceAck> existingAck = customerPriceAckRepo.findByCustomerIdAndPriceId(customer.getId(),
				price.getPriceId());
		if (!existingAck.isPresent()) {
			CustomerPriceAck ack = new CustomerPriceAck();
			ack.setCustomerId(customer.getId());
			ack.setPriceId(price.getPriceId());
			ack.setAcknowledgedBy(userName);
			ack.setAcknowledgedOn(LocalDateTime.now());
			customerPriceAckRepo.saveAndFlush(ack);
		}

		// Step 2: Get mapped (productCategoryId + priceListNameId) for this customer
		List<PriceListMapping> mappings = priceListMappingRepo.findByCustomerId(customer.getId());

		List<Long> mappedCategoryIds = mappings.stream().map(PriceListMapping::getProductCategoryId).distinct()
				.collect(Collectors.toList());

		List<Long> mappedPriceListNameIds = mappings.stream().map(PriceListMapping::getPriceListNameId).distinct()
				.collect(Collectors.toList());

		// Step 3: Fetch ALL APPROVED prices that belong to mapping
//		List<Long> allMappedPriceIds = priceListMastersRepo
//				.findByProductCategoryIdInAndPriceListNameIdInAndPriceStatus(mappedCategoryIds, mappedPriceListNameIds,
//						"Approved")
//				.stream().map(PriceListMasters::getPriceId).collect(Collectors.toList());

		LocalDate today = LocalDate.now();

		// Fetch only Active + Future Approved Price Lists
		List<Long> pendingPriceIds = priceListMastersRepo.findPendingAcknowledgementPriceIds(mappedCategoryIds,
				mappedPriceListNameIds, today);

		// Step 3: Update CustomerMaster flag
		if (pendingPriceIds.isEmpty()) {
			customer.setPriceList("Yes");
		} else {

			long acknowledgedCount = customerPriceAckRepo.countByCustomerIdAndPriceIdIn(customer.getId(),
					pendingPriceIds);

			customer.setPriceList(acknowledgedCount == pendingPriceIds.size() ? "Yes" : "No");
		}

		customerRepository.save(customer);

		return "Acknowledged";

	}

//	public List<PriceListMasters> getPricesForCustomer(Long customerId) {
//
//		CustomerMaster getCust = customerRepository.findById(customerId)
//				.orElseThrow(() -> new IllegalArgumentException("Customer Id Not Found"));
//
//		List<Long> priceListNameIds = priceListMappingRepo.findByCustomerId(customerId).stream()
//				.map(item -> item.getPriceListNameId()).collect(Collectors.toList());
//
//		List<PriceListMasters> prices = priceListMastersRepo
//				.findByRegionNameAndPriceStatusAndPriceListNameIdIn(getCust.getRegion(), "Approved", priceListNameIds);
//
//		return prices.stream().map(price -> {
//			entityManager.detach(price);
//
//			Optional<CustomerPriceAck> ack = customerPriceAckRepo.findByCustomerIdAndPriceId(customerId,
//					price.getPriceId());
//
//			// ? Override priceStatus before returning
//			if (ack.isPresent() && ack.get().getAcknowledgedBy() != null) {
//				price.setPriceStatus("Acknowledged");
//			} else {
//				price.setPriceStatus("Pending");
//			}
//
//			return price;
//		}).collect(Collectors.toList());
//	}
	public List<PriceListMasters> getPricesForCustomer(Long customerId) {

		CustomerMaster getCust = customerRepository.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Customer Id Not Found"));

		List<Long> priceListNameIds = priceListMappingRepo.findByCustomerId(customerId).stream()
				.map(item -> item.getPriceListNameId()).collect(Collectors.toList());

		List<PriceListMasters> allPrices = priceListMastersRepo
				.findByRegionNameAndPriceListNameIdIn(getCust.getRegion(), priceListNameIds);

		LocalDate today = LocalDate.now();

		// Grouping key
		Map<String, List<PriceListMasters>> grouped = allPrices.stream().collect(Collectors
				.groupingBy(p -> p.getProductCategoryId() + "_" + p.getRegionName() + "_" + p.getPriceListNameId()));

		List<PriceListMasters> finalList = new ArrayList<>();

		for (List<PriceListMasters> list : grouped.values()) {

			// 1?? Approved + Active
			Optional<PriceListMasters> approvedActive = list.stream()
					.filter(p -> "Approved".equalsIgnoreCase(p.getPriceStatus()))
					.filter(p -> p.getValidFrom() != null && p.getValidTo() != null)
					.filter(p -> !today.isBefore(p.getValidFrom()) && !today.isAfter(p.getValidTo()))
					.max(Comparator.comparing(PriceListMasters::getValidTo));

			PriceListMasters selected;

			if (approvedActive.isPresent()) {
				selected = approvedActive.get();
			} else {
				// 2?? Fallback ? latest previous (any status)
				selected = list.stream().filter(p -> p.getValidTo() != null && p.getValidTo().isBefore(today))
						.max(Comparator.comparing(PriceListMasters::getValidTo)).orElse(null);
			}

			if (selected != null) {
				entityManager.detach(selected);

				Optional<CustomerPriceAck> ack = customerPriceAckRepo.findByCustomerIdAndPriceId(customerId,
						selected.getPriceId());

				// 3?? Override status for UI
				if (ack.isPresent() && ack.get().getAcknowledgedBy() != null) {
					selected.setPriceStatus("Acknowledged");
				} else {
					selected.setPriceStatus("Pending");
				}

				finalList.add(selected);
			}
		}

		return finalList;
	}

	public List<PriceListMasters> priceListMastersForPriceRevision() {
		List<PriceListMasters> allPriceLists = priceListMastersRepo.findAll();

		// Map to hold only one price list per productCategoryId + regionName
		Map<String, PriceListMasters> latestPriceMap = new HashMap<>();

		for (PriceListMasters price : allPriceLists) {
			if (!"Approved".equalsIgnoreCase(price.getPriceStatus())) {
				continue;
			}

			String key = price.getProductCategoryId() + "_" + price.getRegionName() + "_" + price.getPriceListNameId();

			PriceListMasters existing = latestPriceMap.get(key);

			// If none exists yet, put directly
			if (existing == null) {
				latestPriceMap.put(key, price);
				continue;
			}

			boolean isExistingApproved = "Approved".equalsIgnoreCase(existing.getPriceStatus());
			boolean isCurrentApproved = "Approved".equalsIgnoreCase(price.getPriceStatus());

			if (!isExistingApproved && isCurrentApproved) {
				// Replace unapproved with approved
				latestPriceMap.put(key, price);
			} else if (isExistingApproved == isCurrentApproved) {
				// Both same status ? choose latest by validFrom (or validTo)
				if (price.getValidTo().isAfter(existing.getValidTo())) {
					latestPriceMap.put(key, price);
				}
			}
		}

		return new ArrayList<>(latestPriceMap.values());
	}

//	public List<PriceListMasters> priceListMastersForPriceRev() {
//
//		List<PriceListMasters> allPriceLists = priceListMastersRepo.findAll();
//
//		LocalDate today = LocalDate.now();
//
//		// ? Step 1: Filter only Approved
//		List<PriceListMasters> approvedList = allPriceLists.stream()
//				.filter(p -> "Approved".equalsIgnoreCase(p.getPriceStatus())).collect(Collectors.toList());
//
//		// Map to hold CURRENT price per key
//		Map<String, PriceListMasters> currentPriceMap = new HashMap<>();
//
//		for (PriceListMasters price : approvedList) {
//
//			String key = price.getProductCategoryId() + "_" + price.getRegionName() + "_" + price.getPriceListNameId();
//
//			// ? Step 2: Check if CURRENT (today-based)
//			if (price.getValidFrom() != null && price.getValidTo() != null && !today.isBefore(price.getValidFrom())
//					&& !today.isAfter(price.getValidTo())) {
//
//				PriceListMasters existing = currentPriceMap.get(key);
//
//				// Optional: if multiple active (bad data), pick latest validTo
//				if (existing == null || price.getValidTo().isAfter(existing.getValidTo())) {
//					currentPriceMap.put(key, price);
//				}
//			}
//		}
//
//		return new ArrayList<>(currentPriceMap.values());
//	}
	public List<PriceListMasters> priceListMastersForPriceRev() {

		List<PriceListMasters> allPriceLists = priceListMastersRepo.findAll();

		LocalDate today = LocalDate.now();

		Map<String, PriceListMasters> finalMap = new HashMap<>();

		// Group by key
		Map<String, List<PriceListMasters>> grouped = allPriceLists.stream()
				.filter(p -> !"Rejected".equalsIgnoreCase(p.getPriceStatus())).collect(Collectors.groupingBy(
						p -> p.getProductCategoryId() + "_" + p.getRegionName() + "_" + p.getPriceListNameId()));
//		Map<String, List<PriceListMasters>> grouped = allPriceLists.stream().collect(Collectors
//				.groupingBy(p -> p.getProductCategoryId() + "_" + p.getRegionName() + "_" + p.getPriceListNameId()));

		for (Map.Entry<String, List<PriceListMasters>> entry : grouped.entrySet()) {

			List<PriceListMasters> list = entry.getValue();

			// 1?? Try Approved + Active
			Optional<PriceListMasters> approvedActive = list.stream()
					.filter(p -> "Approved".equalsIgnoreCase(p.getPriceStatus()))
					.filter(p -> p.getValidFrom() != null && p.getValidTo() != null)
					.filter(p -> !today.isBefore(p.getValidFrom()) && !today.isAfter(p.getValidTo()))
					.max(Comparator.comparing(PriceListMasters::getValidTo));

			if (approvedActive.isPresent()) {
				finalMap.put(entry.getKey(), approvedActive.get());
				continue;
			}
			Optional<PriceListMasters> futureApproved = list.stream().filter(p -> p.getValidFrom() != null)
					.filter(p -> p.getValidFrom().isAfter(today))
					.min(Comparator.comparing(PriceListMasters::getValidFrom));

			if (futureApproved.isPresent()) {
				finalMap.put(entry.getKey(), futureApproved.get());
				continue;
			}
			// 2?? Fallback ? Latest previous (even not approved)
			Optional<PriceListMasters> fallback = list.stream().filter(p -> p.getValidTo() != null)
					.filter(p -> p.getValidTo().isBefore(today)) // previous
					.max(Comparator.comparing(PriceListMasters::getValidTo));

			fallback.ifPresent(price -> finalMap.put(entry.getKey(), price));
		}

		return new ArrayList<>(finalMap.values());
	}

	public List<PriceListMasters> getPriceListHistoryByProductCategoryAndRegion(PriceListMasters priceListMasters) {

		List<PriceListMasters> getPriceListHistoryByProductCategoryAndRegion = priceListMastersRepo
				.findByProductCategoryIdAndRegionNameAndPriceListNameId(priceListMasters.getProductCategoryId(),
						priceListMasters.getRegionName(), priceListMasters.getPriceListNameId());
		// Map to hold only one price list per productCategoryId + regionName
		Map<String, PriceListMasters> latestPriceMap = new HashMap<>();

		for (PriceListMasters price : getPriceListHistoryByProductCategoryAndRegion) {
			String key = price.getProductCategoryId() + "_" + price.getRegionName() + "_" + price.getPriceListNameId();

			PriceListMasters existing = latestPriceMap.get(key);

			// If none exists yet, put directly
			if (existing == null) {
				latestPriceMap.put(key, price);
				continue;
			}

			boolean isExistingApproved = "Approved".equalsIgnoreCase(existing.getPriceStatus());
			boolean isCurrentApproved = "Approved".equalsIgnoreCase(price.getPriceStatus());

			if (!isExistingApproved && isCurrentApproved) {
				// Replace unapproved with approved
				latestPriceMap.put(key, price);
			} else if (isExistingApproved == isCurrentApproved) {
				// Both same status ? choose latest by validFrom (or validTo)
				if (price.getValidTo().isAfter(existing.getValidTo())) {
					latestPriceMap.put(key, price);
				}
			}
		}

		// Filter out the latest price from the full list
		List<PriceListMasters> historyPrices = getPriceListHistoryByProductCategoryAndRegion.stream().filter(price -> {
			String key = price.getProductCategoryId() + "_" + price.getRegionName() + "_" + price.getPriceListNameId();
			PriceListMasters latest = latestPriceMap.get(key);
			// Exclude the latest
			return price.getPriceId() != latest.getPriceId();
		}).filter(price -> "Approved".equalsIgnoreCase(price.getPriceStatus())).collect(Collectors.toList());

		return historyPrices;
	}

}
