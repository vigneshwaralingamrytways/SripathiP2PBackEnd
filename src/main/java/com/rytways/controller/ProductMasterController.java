package com.rytways.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.ProductCatalog;
import com.rytways.model.RegionRate;
import com.rytways.repository.ProductRepository;
import com.rytways.service.ProductMasterService;
import com.rytways.service.RegionRateService;

@RestController
@RequestMapping("/productMaster")
public class ProductMasterController {

	@Autowired
	private ProductRepository prodMasterRepo;

	private final ProductMasterService prodMasterService;

	@Autowired
	private RegionRateService rateService;

	@Autowired
	public ProductMasterController(ProductMasterService prodMasterService) {
		this.prodMasterService = prodMasterService;
	}

	@PostMapping("/create")
	public ResponseEntity<ProductCatalog> createProduct(@RequestBody ProductCatalog product) {

		product = prodMasterService.saveProductDetails(product);

		return new ResponseEntity<>(product, HttpStatus.OK);
	}

	@GetMapping("/productMaster")
	public ResponseEntity<List<ProductCatalog>> listProducts() {

		List<ProductCatalog> products = prodMasterRepo.findAll();

		return new ResponseEntity<>(products, HttpStatus.OK);
	}

	@GetMapping("/{Id}")
	public ResponseEntity<Optional<ProductCatalog>> getRegionRateById(@PathVariable Long Id) {

		Optional<ProductCatalog> product = prodMasterRepo.findById(Id);

		return new ResponseEntity<>(product, HttpStatus.OK);
	}

	@GetMapping("/listQualityByUnit/{unitName}")
	public ResponseEntity<List<LoadOptionsStringDto>> listQualityUnit(@PathVariable String unitName) {

		List<ProductCatalog> listQualityByUnit = prodMasterRepo.listQualityByUnitOrderByOrderSequence(unitName);
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		if (!listQualityByUnit.isEmpty()) {
			for (ProductCatalog productQuality : listQualityByUnit) {
				LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

				loadDto.setLabel(productQuality.getQuality());
				loadDto.setValue(productQuality.getQuality());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}

		return new ResponseEntity<>(dtoList, HttpStatus.OK);
	}

	@GetMapping("/listQualityByUnitIdValue/{unitName}")
	public ResponseEntity<List<LoadOptionsDto>> listQualityUnitId(@PathVariable String unitName) {

		List<ProductCatalog> listQualityByUnit = prodMasterRepo.listQualityByUnitOrderByOrderSequence(unitName);
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!listQualityByUnit.isEmpty()) {
			for (ProductCatalog productQuality : listQualityByUnit) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

				loadDto.setLabel(productQuality.getQuality());
				loadDto.setValue(productQuality.getId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}

		return new ResponseEntity<>(dtoList, HttpStatus.OK);
	}

	@GetMapping("/loadQualityOptions")
	public ResponseEntity<List<LoadOptionsStringDto>> loadProductQualityOptions() {

		List<LoadOptionsStringDto> PayTerms = prodMasterService.loadProductQualityOptions();

		return new ResponseEntity<>(PayTerms, HttpStatus.OK);
	}
	
	@GetMapping("/loadQualityOptionsDTO")
	public ResponseEntity<List<LoadOptionsDto>> loadQualityOptionsDTO() {

		List<LoadOptionsDto> PayTerms = prodMasterService.loadQualityOptionsDTO();

		return new ResponseEntity<>(PayTerms, HttpStatus.OK);
	}

	/*
	 * @PostMapping("/mapProductUnit/{productId}") public ProductMaster
	 * mapProductUnit(@PathVariable Long productId, @RequestBody UnitMaster
	 * unitMaster) { return prodMasterService.mapProductUnit(productId, unitMaster);
	 * }
	 */ // completed sir

	/*
	 * @PostMapping("/mapProductUnits/{productId}") public ProductMaster
	 * mapProductUnit(@PathVariable Long productId, @RequestBody Set<UnitGroup>
	 * unitGroups) { return prodMasterService.mapProductUnits(productId,
	 * unitGroups); }
	 * 
	 * 
	 * @PostMapping("/mapProductRegions/{productId}") public ProductMaster
	 * mapProductRegionsRate(@PathVariable Long productId, @RequestBody
	 * Set<RegionRate> regionRates) { return
	 * prodMasterService.mapProductRegionRates(productId, regionRates); }
	 */

	/*
	 * @GetMapping("/gsmListByQuality/{quality}") public List<String>
	 * getGsmListByQuality(@PathVariable String quality) { return
	 * prodMasterService.getGsmListByQuality(quality); }
	 * 
	 * @GetMapping("/productsByQualityAndGsm") public Optional<ProductMaster>
	 * getProductsByQualityAndGsm(String quality, String gsm) { return
	 * prodMasterService.getProductsByQualityAndGsm(quality, gsm); }
	 * 
	 * @GetMapping("/productsPriceByQualityAndGsm") public Optional<Double>
	 * getProductspriceByQualityAndGsm(String quality, String gsm,String regionName)
	 * { return prodMasterService.getProductspriceByQualityAndGsm(quality,
	 * gsm,regionName); }
	 * 
	 * 
	 * @GetMapping("/getProductRegions/{productId}") public Set<RegionRate>
	 * getProductRegionsRateById(@PathVariable Long productId) { return
	 * prodMasterService.getProductRegionRatesById(productId); }
	 */

	@PostMapping("/listRegionRates")
	public ResponseEntity<List<RegionRate>> listRegionRates(@RequestBody RegionRate regionRate) {

		List<RegionRate> regionRateList = rateService.getRateList(regionRate.getProductMaster().getId());

		return new ResponseEntity<>(regionRateList, HttpStatus.OK);
	}

	@GetMapping("/productsByQualityAndGsm")
	public Optional<ProductCatalog> getProductsByQualityAndGsm(String quality, String gsm, String colorShade) {
		return prodMasterService.getProductsByQualityAndGsm(quality, gsm, colorShade);
	}

	/*
	 * @PostMapping("/listByMachineName") public ResponseEntity<List<Object[]>>
	 * listByMachineName(@RequestBody ProductMaster productMaster) { String
	 * machineName = productMaster.getMachineName(); // Assuming machineName is a
	 * field in ProductMaster List<Object[]> productDetails =
	 * prodMasterService.findDetailByMachineName(machineName); return new
	 * ResponseEntity<>(productDetails, HttpStatus.OK); }
	 */

	@PostMapping("/listByMachineName")
	public ResponseEntity<List<ProductCatalog>> listByMachineName(@RequestBody ProductCatalog productMaster) {
		String machineName = productMaster.getMachineName();
		List<ProductCatalog> productDetailsList = prodMasterService.findByMachineName(machineName);
		return new ResponseEntity<>(productDetailsList, HttpStatus.OK);
	}

	@PostMapping("/listQualityByProductCategoryId/{productCategoryId}")
	public ResponseEntity<List<LoadOptionsStringDto>> listQualityByProductCategoryId(
			@PathVariable Long productCategoryId) {
		return new ResponseEntity<List<LoadOptionsStringDto>>(
				prodMasterService.listQualityByProductCategoryId(productCategoryId), HttpStatus.OK);
	}

	@PostMapping("/listOfQualityByProductCategoryId/{productCategoryId}")
	public ResponseEntity<List<LoadOptionsDto>> listOfQualityByProductCategoryId(@PathVariable Long productCategoryId) {
		return new ResponseEntity<List<LoadOptionsDto>>(
				prodMasterService.listOfQualityByProductCategoryId(productCategoryId), HttpStatus.OK);
	}
	
	@PostMapping("/listOfQualityByProductCategoryIdAndProductType/{productCategoryId}")
	public ResponseEntity<List<LoadOptionsStringDto>> listOfQualityByProductCategoryIdAndProductType(@PathVariable Long productCategoryId,@RequestParam String productType) {
		return new ResponseEntity<List<LoadOptionsStringDto>>(
				prodMasterService.listOfQualityByProductCategoryIdAndProductType(productCategoryId,productType), HttpStatus.OK);
	}

	@PostMapping("/search")
	public ResponseEntity<List<ProductCatalog>> searchProduct(@RequestBody ProductCatalog productMaster) {
		List<ProductCatalog> productDetailsList = prodMasterService.searchProduct(productMaster);
		return new ResponseEntity<>(productDetailsList, HttpStatus.OK);
	}

	@PostMapping("/listOfQualityDTOByProductCategoryId/{productCategoryId}")
	public ResponseEntity<List<LoadOptionsStringDto>> listOfQualityDTOByProductCategoryId(
			@PathVariable Long productCategoryId) {
		return new ResponseEntity<List<LoadOptionsStringDto>>(
				prodMasterService.listOfQualityDTOByProductCategoryId(productCategoryId), HttpStatus.OK);
	}

	@PostMapping("/getProductGsmGroup/{id}")
	public ResponseEntity<?> getProductGsmGroup(@PathVariable Long id) {
		try {
			Object savedPO = prodMasterService.getProductGsmGroup(id);

			return ResponseEntity.ok(savedPO);

		} catch (IllegalArgumentException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));

		} catch (Exception ex) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Collections.singletonMap("error", "Failed to Get Gsm Range: " + ex.getMessage()));
		}
	}
	
	@PostMapping("/getMultipleProductGroups")
	public ResponseEntity<?> getMultipleProductGroups(@RequestBody List<Long> productIds) {
		try {
			Object savedPO = prodMasterService.getMultipleProductGroups(productIds);

			return ResponseEntity.ok(savedPO);

		} catch (IllegalArgumentException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));

		} catch (Exception ex) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Collections.singletonMap("error", "Failed to Get Gsm Range: " + ex.getMessage()));
		}
	}

	@PostMapping("/listAllProuctOptions")
	public ResponseEntity<List<LoadOptionsDto>> listQualityByProductCategory(
			@RequestBody ProductCatalog productMaster) {
		return new ResponseEntity<List<LoadOptionsDto>>(
				prodMasterService.listQualityByProductCategory(productMaster.getProductCategoryId()), HttpStatus.OK);
	}
	@GetMapping("/noteBookOrder/{productCategoryId}")
	public ResponseEntity<List<ProductCatalog>> listProductsNoteBook(@PathVariable Long productCategoryId) {

		List<ProductCatalog> products = prodMasterRepo.findByProductCategoryId(productCategoryId);

		return new ResponseEntity<>(products, HttpStatus.OK);
	}
}