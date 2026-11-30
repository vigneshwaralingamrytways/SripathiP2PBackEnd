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
public class PriceListMasterItem extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private long priceItemId;

	private String regionName;

	private String gsmRange;

	private BigDecimal gsmRangePrice = BigDecimal.ZERO;

	private Long groupId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "groupId", insertable = false, nullable = false, updatable = false)
	private GroupMaster Group;

	private long productId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId", nullable = true, insertable = false, updatable = false)
	private ProductCatalog product;

	private Long priceId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "priceId", insertable = false, updatable = false)
	private PriceListMasters priceListMaster;

}
