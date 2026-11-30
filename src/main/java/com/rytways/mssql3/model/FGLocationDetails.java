package com.rytways.mssql3.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "FGLocationDetails",schema = "Allocation")
@Getter
@Setter
public class FGLocationDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Equivalent to IDENTITY(1,1)
	@Column(name = "AutoId", nullable = false)
	private Integer AutoId;
	
	@Column(name = "ModeOfPacking", length = 50)
	private String ModeOfPacking;
	
	@Column(name = "ItemCode", length = 50)
	private String ItemCode;
	
	@Column(name = "SequenceNumber", length = 50)
	private String SequenceNumber;
	
	@Column(name = "SequenceDate")
	private LocalDateTime SequenceDate;
	
	@Column(name = "Weight", precision = 18, scale = 3)
	private BigDecimal Weight;
	
	@Column(name = "Location", length = 50)
	private String Location;
	
	@Column(name = "RackId", length = 50)
	private String RackId;
	
	@Column(name = "FGDate")
	private LocalDateTime FGDate;
	
	@Column(name = "Status", length = 50)
	private String Status;
	
	@Column(name = "CreatedBy", length = 100)
	private String CreatedBy;

	@Column(name = "CreatedOn")
	private LocalDateTime CreatedOn;

	@Column(name = "ModifiedBy", length = 100)
	private String ModifiedBy;

	@Column(name = "ModifiedOn")
	private LocalDateTime ModifiedOn;
	
	@Column(name = "DispatchNumber", length = 50)
	private String DispatchNumber;
	
	@Column(name = "salesreturnstatus", length = 50)
	private String salesreturnstatus;
	
	@Column(name = "salesreturndate")
	private LocalDateTime salesreturndate;
	
	@Column(name = "warehouserejectionstatus", length = 50)
	private String warehouserejectionstatus;
	
	@Column(name = "warehouserrejectiodate")
	private LocalDateTime warehouserrejectiodate;
	
	@Column(name = "salesreturnby", length = 50)
	private String salesreturnby;
	
	@Column(name = "warehouserejectionsby", length = 50)
	private String warehouserejectionsby;
	
	@Column(name = "dispatchstatus", length = 50)
	private String dispatchstatus;
	
	@Column(name = "dispatchdate")
	private LocalDateTime dispatchdate;
	
	@Column(name = "LotNo", length = 50)
	private String LotNo;
	
	@Column(name = "Dispatchby", length = 50)
	private String Dispatchby;
	
	@Column(name = "AllocateStatus", length = 50)
	private String AllocateStatus;
	
	@Column(name = "ProductDescription", length = 100)
	private String ProductDescription;
	
	@Column(name = "OLDSTOCK", length = 50)
	private String OLDSTOCK;
	
	@Column(name = "OLDLOCATION", length = 50)
	private String OLDLOCATION;
	
	@Column(name = "REEMQTY", precision = 18, scale = 2)
	private BigDecimal REEMQTY;
	
	@Column(name = "MAUID", length = 50)
	private String MAUID;
	
	@Column(name = "MANO", length = 50)
	private String MANO;
	
	@Column(name = "ordernumber", length = 50)
	private String ordernumber;
	
	@Column(name = "Customername") //Max length
	@Lob
	private String Customername;
	
	@Column(name = "outerdia", length = 50)
	private String outerdia;
	
	@Column(name = "innerdia", length = 50)
	private String innerdia;
	
	@Column(name = "reamweight", length = 50)
	private String reamweight;
	
	@Column(name = "noofreams", length = 50)
	private String noofreams;
	
	@Column(name = "noofbundle", length = 50)
	private String noofbundle;
	
	@Column(name = "noofsheets", length = 50)
	private String noofsheets;
	
	@Column(name = "ReamPerBundle")
	private Integer ReamPerBundle;
	
	@Column(name = "Groupingid", length = 50)
	private String Groupingid;
}
