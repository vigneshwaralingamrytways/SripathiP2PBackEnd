//package com.rytways.model;
//
//import java.math.BigDecimal;
//
//import javax.persistence.Column;
//import javax.persistence.Entity;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.JoinColumn;
//import javax.persistence.ManyToOne;
//
//import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//
//import lombok.Data;
//
//@Entity
//@Data
//public class ScanBundleItems extends BaseEntity {
//	@Id
//	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
//	private Long scanBundleItemsId;
//
//	private Long vehicleBookingDetailsId;
//	private Long dispatchOrderDetailsId;
//
//	@Column(name = "bundle_no", unique = true, nullable = false)
//	private String bundleNo;
//	private Long lineItemNo;// 1,2,3...
//	private BigDecimal noOfBundle;
//	private BigDecimal reelsPerBundle;
//	private BigDecimal weightPerBundle;// per bundle
//	private BigDecimal reamInLastBundle;
//
//	@ManyToOne
//	@JoinColumn(name = "scanItemId", nullable = false)
//	@JsonIgnoreProperties("scanBundleItems")
//	private ScanBundles scanBundles;
//
//}
