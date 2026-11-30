package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomerDeliveryAddress extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private Long customerId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customerId", referencedColumnName = "id", insertable = false, updatable = false, nullable = false)
	private CustomerMaster customer;

	private String deliveryAddress;

	private String tallyName1;

	private String tallyName2;

	private String tallyName3;

	private String tallyName4;

	private String tallyName5;

	private String state;

	private String pincode;
	
	@Transient
	private String unit;
}
