package com.rytways.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.apache.catalina.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.PriceHistoryRequestDto;
import com.rytways.dto.PriceHistoryResponseDto;
import com.rytways.dto.PriceResponseDto;
import com.rytways.dto.PriceRevisionDTO;
import com.rytways.model.ClientUsers;
import com.rytways.model.PriceHistory;
import com.rytways.model.PriceListMasters;
import com.rytways.model.Users;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.PriceListMastersRepo;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.service.PriceListMasterService;

@RequestMapping("/priceListMaster")
@RestController
public class PriceListMasterController {

	@Autowired
	private PriceListMasterService priceListMasterService;

	@Autowired
	private PriceListMastersRepo priceListMastersRepo;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@PostMapping("/createPrice")
	public ResponseEntity<?> createAndGetProductsByGroupForGsmPrice(@RequestBody PriceListMasters request) {
		try {
			List<PriceResponseDto> result = priceListMasterService.getProductsByGroupForGsmPriceList(request);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

	@PostMapping("/getlistForApproval")
	public ResponseEntity<?> getProductsByGroupForGsmPriceApp(@RequestBody PriceListMasters request) {
		try {
			List<PriceResponseDto> result = priceListMasterService.getProductsByGroupForGsmPriceApp(request);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

	// For Update
	@PostMapping("/savePrices")
	public ResponseEntity<?> savePrices(@RequestBody PriceListMasters request) {
		try {
			priceListMasterService.savePrices(request);
			return ResponseEntity.ok("Prices saved successfully");
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

	@PostMapping("/priceListMasters")
	public ResponseEntity<List<?>> getAllPriceListMasters(@RequestBody PriceListMasters request) {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<Users> userOpt = userRepository.findByUserName(userName);
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
		List<PriceListMasters> allMasters = new ArrayList<PriceListMasters>();
		if (userOpt.isPresent())
			allMasters = priceListMasterService.priceListMastersForPriceRev();
		else {
			return ResponseEntity.ok(priceListMasterService.getPricesForCustomer(clientUserOpt.get().getCustomerId()));
		}
		return ResponseEntity.ok(allMasters);
	}

	@PostMapping("/priceListMastersForPriceRevision")
	public ResponseEntity<List<?>> priceListMastersForPriceRevision() {
		return ResponseEntity.ok(priceListMasterService.priceListMastersForPriceRevision());
	}

	@PostMapping("/priceListMastersForApproval")
	public ResponseEntity<List<?>> priceListMastersForPriceRev() {
		List<PriceListMasters> allMasters = new ArrayList<PriceListMasters>();
		allMasters = priceListMastersRepo.findAllOrderByPriceIdDesc();
		return ResponseEntity.ok(allMasters);
	}

	@PostMapping("/revise")
	public ResponseEntity<String> revisePrices(@RequestBody PriceListMasters request) {
		try {
			priceListMasterService.revisePrices(request);
			return ResponseEntity.ok("Revision applied successfully");
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("Revision failed: " + e.getMessage());
		}
	}

	@PostMapping("/revisebatch")
	public ResponseEntity<String> reviseBatch(@RequestBody List<PriceRevisionDTO> requests) {
		try {
			priceListMasterService.reviseBatchPrices(requests);
			return ResponseEntity.ok("Batch revision applied successfully");
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("Batch revision failed: " + e.getMessage());
		}
	}

	@PostMapping("/getPriceHistoryByItemId")
	public ResponseEntity<?> getPriceHistoryByItemId(@RequestBody PriceHistory request) {
		try {
			List<PriceHistory> history = priceListMasterService.getPriceHistoryByItemId(request.getNewItemId());
			return ResponseEntity.ok(history);
		} catch (Exception ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

	@PostMapping("/getPriceListHistoryByProductCategoryAndRegion")
	public ResponseEntity<?> getPriceListHistoryByProductCategoryAndRegion(
			@RequestBody PriceListMasters priceListMasters) {
		try {
			List<PriceListMasters> priceListMastersHistory = priceListMasterService
					.getPriceListHistoryByProductCategoryAndRegion(priceListMasters);
			return ResponseEntity.ok(priceListMastersHistory);
		} catch (Exception ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

	@PostMapping("/getPriceHistoryByProduct")
	public ResponseEntity<?> getPriceHistoryByProduct(@RequestBody PriceHistoryRequestDto request) {
		try {
			List<PriceHistoryResponseDto> result = priceListMasterService.getPriceHistoryByProduct(request);
			return ResponseEntity.ok(result);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

	@PostMapping("/searchPriceMaster")
	public ResponseEntity<List<PriceListMasters>> searchPriceMaster(@RequestBody PriceListMasters request) {
		return new ResponseEntity<List<PriceListMasters>>(priceListMasterService.searchPriceMaster(request),
				HttpStatus.OK);
	}

	@PostMapping("/updateStatus/{priceId}")
	public ResponseEntity<?> updateStatus(@PathVariable Long priceId) {
		try {
			String priceListMaster = priceListMasterService.updateStatus(priceId);
			return ResponseEntity.ok(priceListMaster);
		} catch (Exception ex) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Collections.singletonMap("error", ex.getMessage()));
		}
	}

//	@PostMapping("/getProductsByGroupForGsmPriceApproval")
//	public ResponseEntity<?> getProductsByGroupForGsmPriceApp(@RequestBody PriceListMaster request) {
//	    try {
//	        List<PriceResponseDto> result = priceListMasterService.getProductsByGroupForGsmPriceApp(request);
//	        return ResponseEntity.ok(result);
//	    } catch (RuntimeException ex) {
//	        return ResponseEntity
//	                .status(HttpStatus.BAD_REQUEST)
//	                .body(Collections.singletonMap("error", ex.getMessage()));
//	    }
//	}

//	 @PostMapping("/savePrices")
//	    public ResponseEntity<String> savePrices(@RequestBody List<PriceListMaster> requests) {
//	        priceListMasterService.savePrices(requests);
//	        return ResponseEntity.ok("Prices saved successfully");
//	    }

}
