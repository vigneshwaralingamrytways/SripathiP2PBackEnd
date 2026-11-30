package com.rytways.mssql4.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sales_invoice_items")
@Getter
@Setter
public class TallySalesInvoiceItemEntity {

	@Id
	private Long id;

	private Long salesInvoiceId;
	private String itemName;
	private String descriptionOfGoods;

	@Column(columnDefinition = "TEXT")
	private String description;

	private String hsnSac;
	private String uom;

	@Column(precision = 18, scale = 3)
	private BigDecimal quantity;

	@Column(precision = 18, scale = 2)
	private BigDecimal ratePerUom;

	@Column(precision = 18, scale = 2)
	private BigDecimal amount;

	private String buyerOrderNo;
	private LocalDate buyerOrderDate;

	// Discounts 1 to 10
	private String discount1;
	@Column(name = "discount1_value", precision = 18, scale = 2)
	private BigDecimal discount1Value;

	private String discount2;
	@Column(name = "discount2_value", precision = 18, scale = 2)
	private BigDecimal discount2Value;

	private String discount3;
	@Column(name = "discount3_value", precision = 18, scale = 2)
	private BigDecimal discount3Value;

	private String discount4;
	@Column(name = "discount4_value", precision = 18, scale = 2)
	private BigDecimal discount4Value;

	private String discount5;
	@Column(name = "discount5_value", precision = 18, scale = 2)
	private BigDecimal discount5Value;

	private String discount6;
	@Column(name = "discount6_value", precision = 18, scale = 2)
	private BigDecimal discount6Value;

	private String discount7;
	@Column(name = "discount7_value", precision = 18, scale = 2)
	private BigDecimal discount7Value;

	private String discount8;
	@Column(name = "discount8_value", precision = 18, scale = 2)
	private BigDecimal discount8Value;

	private String discount9;
	@Column(name = "discount9_value", precision = 18, scale = 2)
	private BigDecimal discount9Value;

	private String discount10;
	@Column(name = "discount10_value", precision = 18, scale = 2)
	private BigDecimal discount10Value;

	private LocalDateTime createdAt;
}