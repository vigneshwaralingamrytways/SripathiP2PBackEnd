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

@Getter
@Setter
@Entity
public class ProductCatalog extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;
	
	private String tallyName;

	private String machineName;

	private String machineName2;

	private String colorShade;

	private String productCode;

	private String quality;

	private String gstPercentage;

	private String hsnCode;

	private Boolean isEqualSheetnReel;

	private Float gsmMin;

	private Float gsmMax;

	private Float sizeaMin;

	private Float sizeaMax;
	private Float sizeaMinReel;

	private Float sizeaMaxReel;

//	    private Float sizeaMinSheet;

//	    private Float sizeaMaxSheet;

	private Float sizebMin;

	private Float sizebMax;

	private Float minReelQty;
	private Float minSheetQty;
	private Float adlSheetPrice;

	private String colors;

	private String status = "Active";

	private Long productCategoryId;

	private String gsmValues;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
	private ProductGroupMaster productGroup;

	private String gsmGroupName;

	private Long groupId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "groupId", insertable = false, updatable = false)
	private GroupMaster Group;

	private Integer orderSequence;

	private String uom;

	private Long subProductCategoryId;
	
	private String productType;
	private BigDecimal noteBookOrderAmount;
	private String isNoteBookOrderApplicable;// Yes Or No

//	private Long gsmGroupId;
//
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "gsmGroupId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
//	private GsmPriceGroupMaster gsmPriceGroupMaster;

}

//package com.rytways.model;
//
//import java.util.List;
//
//import javax.persistence.CascadeType;
//import javax.persistence.Entity;
//import javax.persistence.FetchType;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.OneToMany;
//
//import org.hibernate.annotations.GenericGenerator;
//
//import com.fasterxml.jackson.annotation.JsonManagedReference;
//
//import lombok.Getter;
//import lombok.Setter;
//
//@Getter
//@Setter
//@Entity
//public class ProductMaster extends BaseEntity {
//
//		@Id
//		@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
//		@GenericGenerator(name = "native", strategy = "native")
//	    private Long id;
//		
//		private String machineName;
//		
//		private String colorShade;
//		
//	    private String productCode;
//	    
//	    private String quality;
//	    
//	    private String gstPercentage;
//	    
//	    private String hsnCode;
//	    
//	    private Boolean isEqualSheetnReel;
//	    
//	    private Float gsmMin;
//	    
//	    private Float gsmMax;
//	    
//	    private Float sizeaMin;
//	    
//	    private Float sizeaMax;
//	    private Float sizeaMinReel;
//	    
//	    private Float sizeaMaxReel;
//	    
//	    private Float sizeaMinSheet;
//	    
//	    private Float sizeaMaxSheet;
// 
//	    
//	    private Float sizebMin;
//	    
//	    private Float sizebMax;
//	    
//	    private Float minReelQty;
//	    private Float minSheetQty;
//	    private Float adlSheetPrice;
//	    
//	    
//	    
//	   /* @OneToMany(mappedBy = "products", cascade = CascadeType.ALL,fetch=FetchType.EAGER)
//	    @JsonManagedReference
//	    private List<RegionRate> regionProductRates;*/
//	    
//	    	
//	 /*   private String gsm; // to be deleted
//	    private String gsmFrom; // to be deleted
//	    private String gsmTo; // to be deleted
//*/	    
//	   /* @ManyToMany(fetch = FetchType.EAGER)
//	    @JoinTable(
//	            name = "product_unit",
//	            joinColumns = @JoinColumn(name = "product_id"),
//	            inverseJoinColumns = @JoinColumn(name = "unit_group_id"))
//	    private Set<UnitGroup> units;
//	    */
//	    
//	   /* @ManyToMany(fetch = FetchType.EAGER)
//	    @JoinTable(
//	            name = "product_region_rate",
//	            joinColumns = @JoinColumn(name = "product_id"),
//	            inverseJoinColumns = @JoinColumn(name = "region_rate_id"))
//	    private Set<RegionRate> regionRates;*/
//}
