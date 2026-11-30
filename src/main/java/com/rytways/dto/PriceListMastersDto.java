package com.rytways.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PriceListMastersDto {

	private Long id;
    private String regionName;
    private LocalDate validFrom;
    private LocalDate validTo;
    private String priceListRemarks;
    private String status;       // backend approval status (Approved/Reject etc.)
    private String priceStatus;  // "Acknowledged" or "Pending"
    private String productGroupName;
}
