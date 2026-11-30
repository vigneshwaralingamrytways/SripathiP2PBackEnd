package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PaymentTermsForCO extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long id;

    private String paymentTerms;
    
//    private Long productCategoryId;
//    
//    @ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "productCategoryId",referencedColumnName = "id",nullable = false,insertable = false,updatable = false)
//	private ProductGroupMaster productGroupMaster;
    
    private String orderType;
}
