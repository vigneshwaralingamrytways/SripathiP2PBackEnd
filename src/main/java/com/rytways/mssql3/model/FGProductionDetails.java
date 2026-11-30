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
import javax.persistence.Version;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "FGProductionDetails",schema = "Production")
@Getter
@Setter
public class FGProductionDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Equivalent to IDENTITY(1,1)
	@Column(name = "FGId", nullable = false)
	private Integer FGId;
	
	@Column(name = "PackingAdviceNumber", length = 20,nullable = false)
	private String PackingAdviceNumber;
	
	@Column(name = "ItemCode", length = 30,nullable = false)
	private String ItemCode;
	
	@Column(name = "ModifiedItemCode", length = 30)
	private String ModifiedItemCode;
	
	@Column(name = "FGDate",nullable= false)
	private LocalDateTime FGDate;
	
	@Column(name = "ReelNumber", length = 50,nullable = false)
	private String ReelNumber;
	
	@Column(name = "ManufacturingAdviceNumber", length = 20,nullable = false)
	private String ManufacturingAdviceNumber;
	
	@Column(name = "Shift", length = 20,nullable = false)
	private String Shift;
	
	@Column(name = "OperatorName", length = 50)
	private String OperatorName;
	
	@Column(name = "PalletNumber", length = 50,nullable = false)
	private String PalletNumber;
	
	@Column(name = "TotalReam", length = 50)
	private String TotalReam;
	
	@Column(name = "SheeterNumber", length = 50)
	private String SheeterNumber;
	
	@Column(name = "ModeOfPacking", length = 50,nullable = false)
	private String ModeOfPacking;
	
	@Column(name = "Side", length = 50)
	private String Side;
	
	@Column(name = "TotalNoOfSheets", length = 50)
	private String TotalNoOfSheets;
	
	@Column(name = "ChoppingMachineSpeed", length = 50)
	private String ChoppingMachineSpeed;
	
	@Column(name = "ActualSpeed", length = 50)
	private String ActualSpeed;
	
	@Column(name = "Length", precision = 18, scale = 2)
	private BigDecimal Length;
	
	@Column(name = "Width", precision = 18, scale = 2)
	private BigDecimal Width;
	
	@Column(name = "Quantity", precision = 18, scale = 2)
	private BigDecimal Quantity;
	
	@Column(name = "MRP", precision = 18, scale = 2)
	private BigDecimal MRP;
	
	@Column(name = "GSM", precision = 18, scale = 0)
	private BigDecimal GSM;
	
	@Column(name = "LotNumber", length = 20)
	private String LotNumber;
	
	@Column(name = "FGStatus", length = 50,nullable = false)
	private String FGStatus;
	
	@Column(name = "PalletStatus", length = 50,nullable = false)
	private String PalletStatus;
	
	@Column(name = "ReamPrint", length = 50,nullable = false)
	private String ReamPrint;
	
	@Column(name = "BulkPrintStatus", length = 50)
	private String BulkPrintStatus;
	
	@Column(name = "BundlePrintStatus", length = 50)
	private String BundlePrintStatus;
	
	@Column(name = "CreatedBy", length = 50,nullable = false)
	private String CreatedBy;

	@Column(name = "CreatedOn",nullable = false)
	private LocalDateTime CreatedOn;

	@Column(name = "ModifiedBy", length = 50,nullable = false)
	private String ModifiedBy;

	@Column(name = "ModifiedOn",nullable = false)
	private LocalDateTime ModifiedOn;
	
	@Version
	@Column(name = "RecordAccessedTime", columnDefinition = "ROWVERSION", nullable = false)
	private byte[] RecordAccessedTime;
	
	@Column(name = "AcceptedQuantity", precision = 18, scale = 3)
	private BigDecimal AcceptedQuantity;
	
	@Column(name = "AcceptedNoofSheets", precision = 18, scale = 0)
	private BigDecimal AcceptedNoofSheets;
	
	@Column(name = "NewPANo", length = 20)
	private String NewPANo;
	
	@Column(name = "NewID")
	private Integer NewID;
	
	@Column(name = "DispatchReams", precision = 18, scale = 2)
	private BigDecimal DispatchReams;
	
	@Column(name = "PalletWeight", precision = 18, scale = 2)
	private BigDecimal PalletWeight;
	
	@Column(name = "BalanceReams", length = 50)
	private String BalanceReams;
	
	@Column(name = "MaNo", length = 20)
	private String MaNo;
	
	@Column(name = "LotNo", length = 20)
	private String LotNo;
	
	@Column(name = "MAUID")
	private Integer MAUID;
	
	@Column(name = "MALINENO", length = 50)
	private String MALINENO;
	
	@Column(name = "ORDERTYPE", length = 50)
	private String ORDERTYPE;
	
	@Column(name = "MAORDERNUMBER", length = 50)
	private String MAORDERNUMBER;
	
	@Column(name = "REFITEMCODE", length = 50)
	private String REFITEMCODE;
	
	@Column(name = "REFMANO", length = 50)
	private String REFMANO;
	
	@Column(name = "REFMAUID", length = 50)
	private String REFMAUID;
	
	@Column(name = "REFMALINENO", length = 50)
	private String REFMALINENO;
	
	@Column(name = "REFMAORDERNUMBER", length = 50)
	private String REFMAORDERNUMBER;
	
	@Column(name = "REFORDERTYPE", length = 50)
	private String REFORDERTYPE;
	
	@Column(name = "REFORDERNUMBER", length = 50)
	private String REFORDERNUMBER;
	
	@Column(name = "Remarks") //Max length
	@Lob
	private String Remarks;
	
	@Column(name = "Reampersheet")
	private Integer Reampersheet;
	
	@Column(name = "ReelOrderType", length = 50)
	private String ReelOrderType;
}


