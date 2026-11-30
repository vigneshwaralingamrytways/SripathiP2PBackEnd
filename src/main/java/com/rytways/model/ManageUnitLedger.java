package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ManageUnitLedger extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private String salesLedgerName;

	private String cgstLedgerName;
	private BigDecimal cgstPercentage;

	private String igstLedgerName;
	private BigDecimal igstPercentage;

	private String sgstLedgerName;
	private BigDecimal sgstPercentage;

	private Long voucherId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "voucherId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private VoucherTypeMaster voucherTypeMaster;

	private String invoiceType;
	
	private String hsnCode;
}
