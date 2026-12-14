package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import lombok.Data;

@Entity
@Data
public class ScanBundles extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long scanItemId;

	private Long vehicleBookingDetailsId;
	private Long vehicleBookinghdrId;
	private String dispatchNo;
	private BigDecimal doQty;
	private String invoiceNo;
	private Long coHdrId;// coHdr pk id
	private Long coDetailsId;// coDetails pk id
	private Long dispatchOrderHdrId;
	private Long dispatchOrderDetailsId;

	@Column(name = "bundle_no", unique = true, nullable = false)
	private String bundleNo;
	private BigDecimal noOfBundle;
	private BigDecimal reamInLastBundle;
	@Transient
	private String isFinalSave;

}
