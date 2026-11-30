package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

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
public class PriceRevisionDTO {
	private Long productCategoryId;
    private LocalDate validFrom;
    private LocalDate validTo;
    private LocalDate oldValidFrom;
    private Long priceListNameId;
    private LocalDate oldValidTo;
    private String regionName;
    private Long productId;
    private String revisionType;   // "increment" or "decrement"
    private BigDecimal price;      // row-level price delta
    private String priceListRemarks;
    private Integer createUserId;
}
