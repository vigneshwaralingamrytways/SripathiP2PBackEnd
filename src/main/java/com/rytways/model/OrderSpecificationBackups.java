package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderSpecificationBackups extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long orderSpecBackupId;
	private Long orderSpecId;
	private String orderType;
	private Long productCategoryId;
	private String modeOfPacking;
	private String pckType;
	private String noOfSheets;
	private String reamWeight;
	private String coreID;
	private String reamOD;
	private String hsnCode;
	private String nomenclature;
	private String grain;
	private String showSubProduct;
	private String subProductIds;

}
