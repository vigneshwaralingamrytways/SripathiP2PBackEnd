package com.rytways.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PriceResponseDto {
	
	private Long groupId;
    private String groupName;
    private List<String> gsmRanges;
    private List<ProductPriceDto> products;
    
    // Add header info
//    private String regionName;
    private String priceListName;
    private LocalDate validFrom;
    private LocalDate validTo;
    private Long productCategoryId;
    private String priceListRemarks;

}
