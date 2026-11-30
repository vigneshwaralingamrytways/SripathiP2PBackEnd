package com.rytways.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.GroupMaster;
import com.rytways.model.OrderSpecification;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.RegionRate;
import com.rytways.repository.GroupMasterRepository;
import com.rytways.repository.GsmPriceGroupMasterRepo;
import com.rytways.repository.OrderSpecificationRepo;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RegionRateRepository;
import com.rytways.repository.UnitGroupRepository;
import com.rytways.repository.UnitRepository;
import com.rytways.specifications.ProductMasterSpecification;

@Service
@Transactional
public class ProductMasterService {

	@Autowired
	private ProductRepository prodMasterRepo;

	@Autowired
	private UnitRepository unitMasterRepository;

	@Autowired
	UnitGroupRepository unitGroupRepository;

	@Autowired
	private RegionRateRepository regionRateRepository;

	@Autowired
	private GsmPriceGroupMasterRepo gsmPriceGroupMasterRepo;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Autowired
	private GroupMasterRepository groupMasterRepository;

	@Autowired
	private OrderSpecificationRepo orderSpecificationRepo;

	public ProductCatalog saveProductDetails(ProductCatalog product) {

		if (product.getGroupId() != null) {
			Optional<GroupMaster> getGroupMaster = groupMasterRepository.findById(product.getGroupId());
			if (getGroupMaster.isPresent())
				product.setGsmGroupName(getGroupMaster.get().getGroupName());
		} else {
			product.setGroupId(null);
			product.setGsmGroupName(null);
		}
		if (product.getHsnCode() == null || product.getHsnCode().isEmpty())
			product.setHsnCode(null);

		if (product.getMachineName2() == null || product.getMachineName2().isEmpty())
			product.setMachineName2(null);
		product.setIsNoteBookOrderApplicable("No");		
		product = prodMasterRepo.save(product);

//		if (product.getSubProductCategoryId() != null) {
//
//			List<OrderSpecification> orderSpecs = orderSpecificationRepo.findByOrderTypeAndProductCategoryId("Domestic",
//					product.getProductCategoryId());
//
//			if (!orderSpecs.isEmpty()) {
//
//				for (OrderSpecification spec : orderSpecs) {
//
//					spec.setShowSubProduct("YES");
//
//					String existingIds = spec.getSubProductIds();
//
//					StringBuilder subProductIds = new StringBuilder(existingIds != null ? existingIds : "");
//
//					if (subProductIds.length() == 0) {
//						subProductIds.append(product.getId());
//					} else {
//						subProductIds.append(",").append(product.getId());
//					}
//
//					spec.setSubProductIds(subProductIds.toString());
//
//					orderSpecificationRepo.save(spec);
//				}
//			}
//		} else {
//			List<OrderSpecification> orderSpecs = orderSpecificationRepo.findByOrderTypeAndProductCategoryId("Domestic",
//					product.getProductCategoryId());
//			if (!orderSpecs.isEmpty()) {
//				for (OrderSpecification spec : orderSpecs) {
//					spec.setShowSubProduct(null);
//					spec.setSubProductIds(null);
//					orderSpecificationRepo.save(spec);
//				}
//			}
//		}
		if (product.getSubProductCategoryId() != null) {

			List<OrderSpecification> orderSpecs = orderSpecificationRepo.findByOrderTypeAndProductCategoryId("Domestic",
					product.getProductCategoryId());

			if (!orderSpecs.isEmpty()) {

				for (OrderSpecification spec : orderSpecs) {

					spec.setShowSubProduct("YES");

					List<String> ids = spec.getSubProductIds() != null && !spec.getSubProductIds().isEmpty()
							? new ArrayList<>(Arrays.asList(spec.getSubProductIds().split(",")))
							: new ArrayList<>();

					String productId = product.getId().toString();

					if (!ids.contains(productId)) {
						ids.add(productId);
					}

					spec.setSubProductIds(String.join(",", ids));

					orderSpecificationRepo.save(spec);
				}
			}

		} else {

			List<OrderSpecification> orderSpecs = orderSpecificationRepo.findByOrderTypeAndProductCategoryId("Domestic",
					product.getProductCategoryId());

			if (!orderSpecs.isEmpty()) {

				for (OrderSpecification spec : orderSpecs) {

					List<String> ids = spec.getSubProductIds() != null && !spec.getSubProductIds().isEmpty()
							? new ArrayList<>(Arrays.asList(spec.getSubProductIds().split(",")))
							: new ArrayList<>();

					ids.remove(product.getId().toString());

					if (ids.isEmpty()) {
						spec.setShowSubProduct(null);
						spec.setSubProductIds(null);
					} else {
						spec.setSubProductIds(String.join(",", ids));
					}

					orderSpecificationRepo.save(spec);
				}
			}
		}

		Optional<ProductGroupMaster> productCatalog = productGroupMasterRepo.findById(product.getProductCategoryId());
		if (productCatalog.isPresent())
			product.setProductGroup(productCatalog.get());
		return product;
	}

	public List<LoadOptionsStringDto> loadProductQualityOptions() {
		List<ProductCatalog> prodQualityList = prodMasterRepo.findByStatusAndProductTypeOrderByOrderSequence("Active",
				"Prime");
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		if (!prodQualityList.isEmpty()) {
			for (ProductCatalog productQuality : prodQualityList) {
				LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

				loadDto.setLabel(productQuality.getQuality());
				loadDto.setValue(productQuality.getQuality());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;
	}

	/*
	 * @Transactional public ProductMaster mapProductUnit(Long productId, UnitMaster
	 * unitMaster) { // Retrieve the ProductMaster ProductMaster productMaster =
	 * prodMasterRepo.findById(productId) .orElseThrow(() -> new
	 * EntityNotFoundException("ProductMaster not found with id: " + productId));
	 * 
	 * // Save or update the associated UnitMaster entity before mapping UnitMaster
	 * savedUnitMaster = unitMasterRepository.save(unitMaster);
	 * 
	 * // Add the UnitMaster to the ProductMaster's units set
	 * productMaster.getUnits().add(savedUnitMaster);
	 * 
	 * // Save the updated ProductMaster return prodMasterRepo.save(productMaster);
	 * }
	 */
	/*
	 * @Transactional public ProductMaster mapProductUnits(Long productId,
	 * Set<UnitGroup> unitGroups) { // Retrieve the ProductMaster ProductMaster
	 * productMaster = prodMasterRepo.findById(productId) .orElseThrow(() -> new
	 * EntityNotFoundException("ProductMaster not found with id: " + productId));
	 * 
	 * System.out.println("UNitMasters==>>"+unitGroups.size()); // Save or update
	 * the associated UnitMaster entities before mapping for (UnitGroup unit :
	 * unitGroups) { System.out.println("UNitMaster==>>"+unit); UnitGroup savedUnits
	 * = unitGroupRepository.save(unit); productMaster.getUnits().add(savedUnits); }
	 * 
	 * // Save the updated ProductMaster return prodMasterRepo.save(productMaster);
	 * }
	 */

	/*
	 * @Transactional public ProductMaster mapProductRegionRates(Long productId,
	 * Set<RegionRate> regionRates) {
	 * 
	 * // Retrieve the ProductMaster ProductMaster productMaster =
	 * prodMasterRepo.findById(productId) .orElseThrow(() -> new
	 * EntityNotFoundException("ProductMaster not found with id: " + productId));
	 * 
	 * // Save or update the associated UnitMaster entities before mapping for
	 * (RegionRate regionRate : regionRates) { RegionRate savedRegionRate =
	 * regionRateRepository.save(regionRate);
	 * productMaster.getRegionRates().add(savedRegionRate); }
	 * 
	 * // Save the updated ProductMaster return prodMasterRepo.save(productMaster);
	 * }
	 */

	public List<String> getGsmListByQuality(String quality) {
		return prodMasterRepo.findDistinctGsmByQuality(quality);
	}

	public Optional<ProductCatalog> getProductsByQualityAndGsm(String quality, String gsm, String colorShade) {

		return prodMasterRepo.findByQualityAndGsm(quality, gsm, colorShade);
	}

	public Optional<Double> getProductspriceByQualityAndGsm(String quality, String gsm, String regionName) {

		return prodMasterRepo.findPriceByQualityAndGsmAndRegionName(quality, gsm, regionName);
	}

	public Set<RegionRate> getProductRegionRatesById(Long productId) {

		return regionRateRepository.getProductRegionRatesById(productId);
	}

	/*
	 * public List<Object[]> findDetailByMachineName(String machineName) {
	 * 
	 * return prodMasterRepo.findDetailByMachineName(machineName); }
	 */

	public List<ProductCatalog> findByMachineName(String machineName) {
		return prodMasterRepo.findByMachineName(machineName);
	}

	public List<LoadOptionsStringDto> listQualityByProductCategoryId(Long productCategoryId) {
		List<ProductCatalog> products = prodMasterRepo
				.findByProductCategoryIdAndStatusAndProductTypeOrderByOrderSequence(productCategoryId, "Active",
						"Prime");
		Set<String> uniqueQualities = new HashSet<String>();

		return products.stream().filter(p -> uniqueQualities.add(p.getQuality()))
				.map(p -> new LoadOptionsStringDto(p.getQuality(), p.getQuality())).collect(Collectors.toList());
	}

	public List<LoadOptionsDto> listOfQualityByProductCategoryId(Long productCategoryId) {
		List<ProductCatalog> products = prodMasterRepo
				.findByProductCategoryIdAndStatusAndProductTypeOrderByOrderSequence(productCategoryId, "Active",
						"Prime");
		Set<String> uniqueQualities = new HashSet<String>();

		return products.stream().filter(p -> uniqueQualities.add(p.getQuality()))
				.map(p -> new LoadOptionsDto(p.getId(), p.getQuality())).collect(Collectors.toList());
	}

	public List<ProductCatalog> searchProduct(ProductCatalog productMaster) {

		List<Specification<ProductCatalog>> specs = new ArrayList<>();

		if (productMaster.getMachineName() != null && productMaster.getMachineName() != "") {
			specs.add(ProductMasterSpecification.unit(productMaster.getMachineName()));
		}
		if (productMaster.getProductCode() != null && productMaster.getProductCode() != "") {
			specs.add(ProductMasterSpecification.productCode(productMaster.getProductCode()));
		}

		Specification<ProductCatalog> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return prodMasterRepo.findAll(combinedSpec);
	}

	public List<LoadOptionsStringDto> listOfQualityDTOByProductCategoryId(Long productCategoryId) {
		List<ProductCatalog> products = prodMasterRepo
				.findByProductCategoryIdAndStatusOrderByOrderSequence(productCategoryId, "Active");
		Set<String> uniqueQualities = new HashSet<String>();

		return products.stream().filter(p -> uniqueQualities.add(p.getQuality()))
				.map(p -> new LoadOptionsStringDto(p.getQuality(), p.getQuality())).collect(Collectors.toList());
	}

	public Object getMultipleProductGroups(List<Long> ids) {
		Map<String, Object> retValues = new HashMap<>();
		Map<String, Object> map = new HashMap<>();

		try {
			List<ProductCatalog> products = prodMasterRepo.findAllById(ids);

			if (products.isEmpty()) {
				map.put("products", Collections.emptyList());
				map.put("gsmRanges", Collections.emptyList());
				map.put("multipleGroups", false);
				map.put("status", 0);
				retValues.put("retValues", map);
				return retValues;
			}

			// Extract distinct group names
			Set<String> groupNames = products.stream().map(ProductCatalog::getGsmGroupName).filter(Objects::nonNull)
					.collect(Collectors.toSet());

			boolean multipleGroups = groupNames.size() > 1;

			// Load all products from same groups (for frontend dropdown)
			List<LoadOptionsDto> allProducts = products.stream().map(p -> new LoadOptionsDto(p.getId(), p.getQuality()))
					.collect(Collectors.toList());

			// GSM ranges
			List<LoadOptionsStringDto> gsmRanges = new ArrayList<>();

			if (!multipleGroups) {
				String groupName = groupNames.iterator().next();
				String rangeStr = gsmPriceGroupMasterRepo.findByGroupName(groupName).getGsmRange();
				gsmRanges = Arrays.stream(rangeStr.split(",")).map(r -> new LoadOptionsStringDto(r.trim(), r.trim()))
						.collect(Collectors.toList());
			}

			map.put("products", allProducts);
			map.put("gsmRanges", gsmRanges);
			map.put("multipleGroups", multipleGroups);
			map.put("status", 1);
			retValues.put("retValues", map);
		} catch (Exception e) {
			e.printStackTrace();
			map.put("products", Collections.emptyList());
			map.put("gsmRanges", Collections.emptyList());
			map.put("multipleGroups", false);
			map.put("status", 0);
			retValues.put("retValues", map);
		}

		return retValues;
	}

	public Object getProductGsmGroup(Long id) {
		Map<String, Object> retValues = new HashMap<>();
		Map<String, Object> map = new HashMap<>();

		try {
			return prodMasterRepo.findById(id).map(prod -> {
				List<LoadOptionsDto> products = prodMasterRepo.findByGsmGroupName(prod.getGsmGroupName()).stream()
						.map(p -> new LoadOptionsDto(p.getId(), p.getQuality())).collect(Collectors.toList());

				List<LoadOptionsStringDto> gsmRanges = Arrays.stream(
						gsmPriceGroupMasterRepo.findByGroupName(prod.getGsmGroupName()).getGsmRange().split(","))
						.map(r -> new LoadOptionsStringDto(r, r)).collect(Collectors.toList());

				map.put("products", products);
				map.put("gsmRanges", gsmRanges);
				map.put("status", 1);

				retValues.put("retValues", map);
				return retValues;
			}).orElseThrow(() -> new IllegalArgumentException("Product Id Not Found"));
		} catch (Exception e) {
			map.put("products", Collections.emptyList());
			map.put("gsmRanges", Collections.emptyList());
			map.put("status", 0);

			retValues.put("retValues", map);
			return retValues;
		}
	}

	public List<LoadOptionsDto> listQualityByProductCategory(Long productCategoryId) {
		// TODO Auto-generated method stub
		List<ProductCatalog> products = prodMasterRepo.findByProductCategoryIdAndStatus(productCategoryId, "Active");
		Set<String> uniqueQualities = new HashSet<String>();

		return products.stream().filter(p -> uniqueQualities.add(p.getQuality()))
				.map(p -> new LoadOptionsDto(p.getId(), p.getQuality())).collect(Collectors.toList());
	}

	public List<LoadOptionsStringDto> listOfQualityByProductCategoryIdAndProductType(Long productCategoryId,
			String productType) {
		List<ProductCatalog> products = prodMasterRepo
				.findByProductCategoryIdAndStatusAndProductTypeOrderByOrderSequence(productCategoryId, "Active",
						productType);
		Set<String> uniqueQualities = new HashSet<String>();

		return products.stream().filter(p -> uniqueQualities.add(p.getQuality()))
				.map(p -> new LoadOptionsStringDto(p.getQuality(), p.getQuality())).collect(Collectors.toList());
	}

	public List<LoadOptionsDto> loadQualityOptionsDTO() {
		List<ProductCatalog> prodQualityList = prodMasterRepo.findByStatusAndProductTypeOrderByOrderSequence("Active",
				"Prime");
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!prodQualityList.isEmpty()) {
			for (ProductCatalog productQuality : prodQualityList) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

				loadDto.setValue(productQuality.getId());
				loadDto.setLabel(productQuality.getQuality());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;
	}

}