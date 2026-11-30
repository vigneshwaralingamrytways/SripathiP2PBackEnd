package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomerPriceAck extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private Long customerId;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "customerId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private CustomerMaster customerMaster;

	private Long priceId;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "priceId", nullable = false, insertable = false, updatable = false)
	private PriceListMasters priceListMasters;

	private String acknowledgedBy;

	private LocalDateTime acknowledgedOn;
}
