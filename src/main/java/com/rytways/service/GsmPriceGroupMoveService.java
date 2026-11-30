package com.rytways.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.GsmDestinationGroupDto;
import com.rytways.dto.GsmMoveRequest;
import com.rytways.dto.GsmSourceGroupDto;
import com.rytways.model.GroupMaster;
import com.rytways.model.PriceListMasterItem;
import com.rytways.model.PriceListMasters;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProductGroupMoveLog;
import com.rytways.repository.GroupMasterRepository;
import com.rytways.repository.GsmPriceGroupMasterRepo;
import com.rytways.repository.PriceListMasterItemRepo;
import com.rytways.repository.PriceListMastersRepo;
import com.rytways.repository.ProductGroupMoveLogRepo;
import com.rytways.repository.ProductRepository;

@Service
@Transactional
public class GsmPriceGroupMoveService {

	@Autowired
	private PriceListMasterItemRepo itemRepo;
	@Autowired
	private PriceListMastersRepo priceListMastersRepo;
	@Autowired
	private ProductRepository productRepo;
	@Autowired
	private GsmPriceGroupMasterRepo gsmRepo;
	@Autowired
	private GroupMasterRepository groupRepo;
	@Autowired
	private ProductGroupMoveLogRepo moveLogRepo;

	@Transactional(readOnly = true)
	public GsmSourceGroupDto getSourceGroupDetails(Long sourceGroupId) {

		GroupMaster group = groupRepo.findById(sourceGroupId)
				.orElseThrow(() -> new RuntimeException("Group not found: " + sourceGroupId));

		GsmSourceGroupDto dto = new GsmSourceGroupDto();
		dto.setGroupId(sourceGroupId);
		dto.setGroupName(group.getGroupName());
		dto.setGsmRanges(expandGsm(gsmRepo.findGsmRangesByGroupId(sourceGroupId)));

		List<ProductCatalog> products = productRepo.findByGroupIdAndStatus(sourceGroupId, "Active");

		List<GsmSourceGroupDto.Product> productDtos = new ArrayList<>();
		for (ProductCatalog p : products) {

			GsmSourceGroupDto.Product pd = new GsmSourceGroupDto.Product();
			pd.setProductId(p.getId());
			pd.setQuality(p.getQuality());
			pd.setProductCode(p.getProductCode());

			List<PriceListMasterItem> items = itemRepo.findByProductIdWithMaster(p.getId());

			Set<String> gsms = items.stream().filter(i -> Objects.equals(i.getGroupId(), sourceGroupId))
					.map(PriceListMasterItem::getGsmRange).filter(Objects::nonNull)
					.collect(Collectors.toCollection(LinkedHashSet::new));

			if (gsms.isEmpty()) {
				gsms.addAll(dto.getGsmRanges());
			}
			pd.setGsmRanges(new ArrayList<>(gsms));

			PriceListMasters latest = items.stream().map(PriceListMasterItem::getPriceListMaster)
					.filter(Objects::nonNull)
					.max(Comparator
							.comparing(PriceListMasters::getValidTo, Comparator.nullsLast(Comparator.naturalOrder()))
							.thenComparing(PriceListMasters::getPriceId))
					.orElse(null);

			if (latest != null) {
				pd.setCurrentPriceStatus(latest.getPriceStatus());
			}

			for (PriceListMasterItem i : items) {
				if (!Objects.equals(i.getGroupId(), sourceGroupId))
					continue;
				PriceListMasters m = i.getPriceListMaster();
//				if (m != null && "Approved".equalsIgnoreCase(m.getPriceStatus())) {
//					pd.setBlockingReason("Id of PriceListMaster is:"+m.getPriceId()+"Already approved in region '" + m.getRegionName() + "' (valid "
//							+ m.getValidFrom() + " to " + m.getValidTo() + ")  cannot be moved. Price lIst Name is -"+m.getPriceListNameMaster().getPriceListName());
//					break;
//				}
				if (m != null) {
					String status = m.getPriceStatus();
//					boolean isAllowed = "Created".equalsIgnoreCase(status) || "Verified".equalsIgnoreCase(status)
//							|| "Rejected".equalsIgnoreCase(status);
					boolean isAllowed = "Approved".equalsIgnoreCase(status);
					if (!isAllowed) {
						pd.setBlockingReason(
//								"Id of PriceListMaster is: " + m.getPriceId() + 
								" Status is '" + status
								+ "'in region '" + m.getRegionName() + "' (valid " + m.getValidFrom() + " to "
								+ m.getValidTo() + ") cannot be moved. Only Approved is Allowed");
						break;
					}
				}
			}
//			List<PriceListMasters> priceLists = priceListMastersRepo
//					.findPriceListsByProductCategoryId(p.getProductCategoryId());
//
//			for (PriceListMasters m : priceLists) {
//				 if (m == null) continue;
//				if ("Approved".equalsIgnoreCase(m.getPriceStatus())) {
//
//					pd.setBlockingReason("Id of PriceListMaster is: " + m.getPriceId() + " Already approved in region '"
//							+ m.getRegionName() + "' (valid " + m.getValidFrom() + " to " + m.getValidTo()
//							+ ") cannot be moved. Price List Name is - "
//							+ (m.getPriceListNameMaster() != null ? m.getPriceListNameMaster().getPriceListName()
//									: ""));
//					break;
//				}
//			}

			productDtos.add(pd);
		}
		dto.setProducts(productDtos);
		return dto;
	}

	@Transactional(readOnly = true)
	public List<GsmDestinationGroupDto> getEligibleDestinations(Long sourceGroupId) {

		List<Long> candidateIds = itemRepo.findAllDistinctGroupIds();
		List<GsmDestinationGroupDto> result = new ArrayList<>();

		for (Long gId : candidateIds) {
			if (Objects.equals(gId, sourceGroupId))
				continue;

			List<PriceListMasterItem> items = itemRepo.findByGroupIdWithMaster(gId);
			if (items.isEmpty())
				continue;

			PriceListMasters latest = items.stream().map(PriceListMasterItem::getPriceListMaster)
					.filter(Objects::nonNull)
					.max(Comparator
							.comparing(PriceListMasters::getValidTo, Comparator.nullsLast(Comparator.naturalOrder()))
							.thenComparing(PriceListMasters::getPriceId))
					.orElse(null);

			if (latest == null)
				continue;
			if (!"Approved".equalsIgnoreCase(latest.getPriceStatus()))
				continue;

			GroupMaster gm = groupRepo.findById(gId).orElse(null);
			if (gm == null)
				continue;

			GsmDestinationGroupDto d = new GsmDestinationGroupDto();
			d.setGroupId(gId);
			d.setGroupName(gm.getGroupName());
			d.setGsmRanges(expandGsm(gsmRepo.findGsmRangesByGroupId(gId)));
			d.setProductCount(items.stream().map(PriceListMasterItem::getProductId).distinct().count());
			d.setLatestPriceStatus(latest.getPriceStatus());
			result.add(d);
		}
		return result;
	}

	@Transactional(readOnly = true)
	public void validateMove(GsmMoveRequest req) {

		if (req.getSourceGroupId() == null || req.getDestinationGroupId() == null) {
			throw new RuntimeException("Source and destination groups are required");
		}
		if (Objects.equals(req.getSourceGroupId(), req.getDestinationGroupId())) {
			throw new RuntimeException("Source and destination group cannot be the same");
		}
		if (req.getProductIds() == null || req.getProductIds().isEmpty()) {
			throw new RuntimeException("Select at least one product to move");
		}

		List<PriceListMasterItem> destItems = itemRepo.findByGroupIdWithMaster(req.getDestinationGroupId());
		PriceListMasters destLatest = destItems.stream().map(PriceListMasterItem::getPriceListMaster)
				.filter(Objects::nonNull)
				.max(Comparator.comparing(PriceListMasters::getValidTo, Comparator.nullsLast(Comparator.naturalOrder()))
						.thenComparing(PriceListMasters::getPriceId))
				.orElse(null);

		if (destLatest == null) {
			throw new RuntimeException("Destination group has no price setup cannot receive products");
		}
		if (!"Approved".equalsIgnoreCase(destLatest.getPriceStatus())) {
			throw new RuntimeException("Destination group's latest status is '" + destLatest.getPriceStatus()
					+ "'  only 'Approved' allowed");
		}
		 

		for (Long pId : req.getProductIds()) {

			ProductCatalog p = productRepo.findById(pId)
					.orElseThrow(() -> new RuntimeException("Product not found: " + pId));

			if (!Objects.equals(p.getGroupId(), req.getSourceGroupId())) {
				throw new RuntimeException("Product '" + p.getQuality() + "' does not belong to source group");
			}

			List<PriceListMasterItem> srcItems = itemRepo.findByProductIdWithMaster(pId);
			for (PriceListMasterItem i : srcItems) {
				if (!Objects.equals(i.getGroupId(), req.getSourceGroupId()))
					continue;

				PriceListMasters m = i.getPriceListMaster();
				if (m == null)
					continue;

//				if ("Approved".equalsIgnoreCase(m.getPriceStatus())) {
//					throw new RuntimeException(
//							"Product '" + p.getQuality() + "' is Approved in region '" + m.getRegionName() + "' (valid "
//									+ m.getValidFrom() + " ? " + m.getValidTo() + ")  cannot be moved");
//				}Destination group's
				if (!"Approved".equalsIgnoreCase(m.getPriceStatus())) {
					throw new RuntimeException("Product '" + p.getQuality() + "' Status is '" + m.getPriceStatus()
							+ "' in region '" + m.getRegionName() + "' cannot be moved. Only Approved allowed.");
				}
			}
		}
	}

	@Transactional
	public int moveProducts(GsmMoveRequest req) {

		validateMove(req);

		GroupMaster srcGroup = groupRepo.findById(req.getSourceGroupId()).orElse(null);
		GroupMaster destGroup = groupRepo.findById(req.getDestinationGroupId()).orElse(null);

		int moved = 0;
		for (Long pId : req.getProductIds()) {

			ProductCatalog p = productRepo.findById(pId).orElse(null);
			if (p == null)
				continue;
			if (!Objects.equals(p.getGroupId(), req.getSourceGroupId()))
				continue;

			p.setGroupId(req.getDestinationGroupId());
			productRepo.save(p);

			ProductGroupMoveLog log = new ProductGroupMoveLog();
			log.setProductId(p.getId());
			log.setProductCode(p.getProductCode());
			log.setProductName(p.getQuality());
			log.setSourceGroupId(req.getSourceGroupId());
			log.setSourceGroupName(srcGroup != null ? srcGroup.getGroupName() : null);
			log.setDestinationGroupId(req.getDestinationGroupId());
			log.setDestinationGroupName(destGroup != null ? destGroup.getGroupName() : null);
//            log.setMovedBy(userId);
//            log.setMovedByName(userName);
			log.setMovedAt(LocalDateTime.now());
			log.setRemarks(req.getRemarks());
			moveLogRepo.save(log);

			moved++;
		}
		return moved;
	}

	private List<String> expandGsm(List<String> raw) {
		if (raw == null)
			return Collections.emptyList();
		return raw.stream().filter(Objects::nonNull).flatMap(r -> Arrays.stream(r.split(","))).map(String::trim)
				.filter(s -> !s.isEmpty()).distinct().collect(Collectors.toList());
	}
}