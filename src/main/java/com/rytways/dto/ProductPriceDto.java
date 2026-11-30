package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;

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
public class ProductPriceDto {

//	private Long productId;
//    private String productName;
//    private Map<String, BigDecimal> prices;
//    private String regionName;
//	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
//    private LocalDate validFrom;
//	
//	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
//    private LocalDate validTo;
//	
//	private Long productCategoryId;
//	
//	 private String approvedRemarks;
//	    private LocalDate approvedOn;
//	    private String approvedUserName;
//	    private Map<String, BigDecimal> oldPrices;
//	    
//	    @Data
//	    @AllArgsConstructor
//	    @NoArgsConstructor
//	    public static class OldPriceDto {
//	        private BigDecimal price;      // old price
//	        private Long priceItemId;      // PriceListMasterItem id
//	    }
//    
	
	private Long productId;
    private String productName;
    private Map<String, BigDecimal> prices;
    private String regionName;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate validFrom;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate validTo;

    private Long productCategoryId;

    private String approvedRemarks;
    private LocalDate approvedOn;
    private String approvedUserName;

    private Map<String, BigDecimal> oldPrices;

    
    private Map<String, OldPriceDto> oldPriceDetails;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OldPriceDto {
        private BigDecimal price;      // old price
        private Long priceItemId;      // PriceListMasterItem id
    }
}
