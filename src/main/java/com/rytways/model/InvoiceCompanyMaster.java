package com.rytways.model;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.ActiveStatusConvertor;
import com.rytways.Categories.CustomerCategory;
import com.rytways.Categories.CustomerCategoryConvertor;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class InvoiceCompanyMaster extends BaseEntity{

	@Id
    @GeneratedValue(strategy= GenerationType.AUTO,generator="native")
    @GenericGenerator(name = "native",strategy = "native")
    private int companyId;
	
    private String companyName;
    
    private String companyAddress;
    
    private String gst;
    
    private String contactNo;
    
 	private String contactEmail;
 	
 	private String pan;
 	
 	private String cinNo;
	
	@Column(name="category")
	@Convert(converter = CustomerCategoryConvertor.class)
	private CustomerCategory category;
		
	@Convert(converter = ActiveStatusConvertor.class)
	private ActiveStatus status;
	
	private int stateId;
	
	@ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, targetEntity = State.class)
	@JoinColumn(name = "stateId",nullable = false,insertable =  false, updatable = false)
 	private State state; 
	
	private String imgPath;
	
}
