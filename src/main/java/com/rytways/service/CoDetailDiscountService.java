package com.rytways.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.CoDetailDiscount;
import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountHeader;
import com.rytways.repository.CoDetailDiscountRepo;
import com.rytways.repository.RequestDiscountGsmRepo;
import com.rytways.repository.RequestDiscountProductRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CoDetailDiscountService {

	private final CoDetailDiscountRepo coDetailDiscountRepo;
	private final RequestDiscountHdrService requestDiscountHdrService;
	private final RequestDiscountGsmRepo requestDiscountGsmRepo;
	private final RequestDiscountProductRepo requestDiscountProductRepo;

	public List<CoDetailDiscount> getDiscounts(RequestDiscountHeader hdr) {

		if (hdr.getCoDetailIds() == null || hdr.getCoDetailIds().isEmpty()) {
			return new ArrayList<>();
		}
		// 1?? Load all invoice discounts once
		List<CoDetailDiscount> coDetailDiscounts = coDetailDiscountRepo.findByCoDetailIdIn(hdr.getCoDetailIds());

		// 2?? Separate request-based and manual discounts
		Map<Long, CoDetailDiscount> requestBasedMap = coDetailDiscounts.stream()
				.filter(d -> d.getRequestDiscountDetailId() != null).collect(Collectors.toMap(
						CoDetailDiscount::getRequestDiscountDetailId, d -> d, (existing, replacement) -> existing));

		List<CoDetailDiscount> manualDiscounts = coDetailDiscounts.stream()
				.filter(d -> d.getRequestDiscountDetailId() == null).collect(Collectors.toList());

		// 4?? Get all applicable request discounts
		List<RequestDiscountDetail> allDiscounts = requestDiscountHdrService.getDiscountByCustomers(hdr);

		List<CoDetailDiscount> finalList = new ArrayList<>();

		// 5?? Match RequestDiscountDetail with InvoiceDiscount
		for (RequestDiscountDetail discount : allDiscounts) {

			Long requestDetailId = discount.getRequestDiscountDetailId();
			CoDetailDiscount coDisc;

			String disName = discount.getRequestDiscountHeader().getDiscountName().equalsIgnoreCase("Others")
					? discount.getRequestDiscountHeader().getDiscountName1()
					: discount.getRequestDiscountHeader().getDiscountName();

			if (requestBasedMap.containsKey(requestDetailId)) {

				// ? Already applied in invoice
				coDisc = requestBasedMap.get(requestDetailId);
				coDisc.setIsApplicable("Yes");

			} else {

				// ? Not applied yet
				coDisc = new CoDetailDiscount();
				coDisc.setRequestDiscountDetailId(requestDetailId);
				coDisc.setDiscountName(disName);
				coDisc.setDiscountPercentage(discount.getDiscountPercentage());
				coDisc.setDiscountPerMt(discount.getDiscountPerMt());
				coDisc.setIsApplicable("Yes");
			}

			coDisc.setIncludesAllGsm(discount.getIncludesAllGsm());
			coDisc.setIncludesAllProducts(discount.getIncludesAllProducts());
			coDisc.setRequestDiscountDetail(discount);

			// Load quality
			List<LoadOptionsDto> qualityOptions = requestDiscountProductRepo
					.findByRequestDiscountDetailId(requestDetailId).stream().map(p -> {
						LoadOptionsDto dto = new LoadOptionsDto();
						dto.setValue(p.getProductId());
						dto.setLabel(p.getProductMaster().getQuality());
						return dto;
					}).collect(Collectors.toList());

			// Load GSM ranges
			List<String> gsmRanges = requestDiscountGsmRepo.findByRequestDiscountDetailId(requestDetailId).stream()
					.map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct().collect(Collectors.toList());

			coDisc.setQuality(qualityOptions);
			coDisc.setGsmRanges(gsmRanges);

			finalList.add(coDisc);
		}

		// 6?? Add manual invoice discounts (no requestDiscountDetailId)
		for (CoDetailDiscount manual : manualDiscounts) {

			String disName = manual.getDiscountName();

			boolean alreadyExists = finalList.stream().anyMatch(
					d -> d.getRequestDiscountDetailId() == null && Objects.equals(d.getDiscountName(), disName)
							&& Objects.equals(d.getDiscountPercentage(), manual.getDiscountPercentage())
							&& Objects.equals(d.getDiscountPerMt(), manual.getDiscountPerMt()));

			if (!alreadyExists) {
				manual.setIsApplicable("Yes");
				finalList.add(manual);
			}
		}

		return finalList;
	}

}
