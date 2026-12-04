package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class ScanBundles extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long scanItemId;
	private String bundleNo;
	private Long vehicleBookingDetailsId;

	private String dispatchNo;
	private BigDecimal plannedQty;
	private String invoiceNo;
	private Long coHdrId;// coHdr pk id
	private Long coDetailsId;// coDetails pk id
	private Long dispatchOrderHdrId;
	private Long dispatchOrderDetailsId;
	private BigDecimal noOfBundle;
	private BigDecimal reamInLastBundle;

}
