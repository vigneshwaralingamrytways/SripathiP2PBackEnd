package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PriceListMaster extends BaseEntity{

	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private long priceId;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate validFrom;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate validTo;
	
	private String regionName;
	
	private String gsmRange;
	
	private BigDecimal gsmRangePrice;

    private long productId;

    
    @ManyToOne(fetch = FetchType.EAGER)
	 @JoinColumn(name = "productId",nullable = true,insertable =  false, updatable = false)
	 private ProductCatalog product;
	
    
    private Long groupId;
    
    
    @ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "groupId",insertable = false,nullable = false,updatable = false)
	private GroupMaster Group;
    
    private Long productCategoryId;
    
   
    @ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId",referencedColumnName = "id",insertable = false,nullable = false,updatable = false)
	private ProductGroupMaster productGroup;
	
    
    private Integer createUserId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "createUserId", nullable = false, insertable = false, updatable = false)
    private Users createdUser;
    
    private Integer approveUserId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approveUserId", nullable = false, insertable = false, updatable = false)
    private Users approveUser;
	
	
}