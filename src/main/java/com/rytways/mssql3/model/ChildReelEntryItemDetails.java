package com.rytways.mssql3.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ChildReelEntryItemDetails",schema = "Production")
@Getter
@Setter
public class ChildReelEntryItemDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Equivalent to IDENTITY(1,1)
	@Column(name = "ItemId", nullable = false)
	private Integer ItemId;
	
	@Column(name = "ParentRollNumber", length = 20, nullable = false)
	private String ParentRollNumber;
	
	@Column(name = "ItemCode", length = 50, nullable = false)
	private String ItemCode;
	
	@Column(name = "ReelNumber", length = 50, nullable = false)
	private String ReelNumber;
	
	@Column(name = "Status", length = 50, nullable = false)
	private String Status;
	
	@Column(name = "SETNO", length = 50)
	private String SETNO;
	
	@Column(name = "ORDERNO", length = 50)
	private String ORDERNO;
	
	@Column(name = "ReelPrintStatus", length = 50)
	private String ReelPrintStatus;
	
	@Column(name = "RECORDSTATUS", length = 50)
	private String RECORDSTATUS;
	
	@Column(name = "CREATEDBY", length = 50)
	private String CREATEDBY;

	@Column(name = "CREATEDON")
	private LocalDateTime CREATEDON;

	@Column(name = "MODIFIEDBY", length = 50)
	private String MODIFIEDBY;

	@Column(name = "MODIFIEDON")
	private LocalDateTime MODIFIEDON;
	
	@Version
	@Column(name = "RECORDACCESSEDTIME", columnDefinition = "ROWVERSION", nullable = false)
	private byte[] RECORDACCESSEDTIME;
	
	@Column(name = "NoOfReel",nullable = false)
	private Integer NoOfReel;
	
	@Column(name = "ReelWeight", precision = 18, scale = 2,nullable = false)
	private BigDecimal ReelWeight;
	
	@Column(name = "PAStatus", length = 50)
	private String PAStatus;
	
	@Column(name = "Position",nullable = false)
	private Integer Position;
	
	@Column(name = "WIPRemoveStatus", length = 50)
	private String WIPRemoveStatus;
	
	@Column(name = "ChildReelId")
	private Integer ChildReelId;
	
	@Column(name = "MAUID")
	private Integer MAUID;
	
	@Column(name = "MALINENO", length = 50)
	private String MALINENO;
	
	@Column(name = "ORDERTYPE", length = 50)
	private String ORDERTYPE;
	
	@Column(name = "MAORDERNUMBER", length = 50)
	private String MAORDERNUMBER;
	
	@Column(name = "WIPREPORTSTATUS", length = 20)
	private String WIPREPORTSTATUS;
	
	@Column(name = "SystemReelNumberFlag", length = 20)
	private String SystemReelNumberFlag;
	
	@Column(name = "ManualReelNumberFlag", length = 20)
	private String ManualReelNumberFlag;
	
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
	
	@Column(name = "WipRemoveStatusOct", length = 50)
	private String WipRemoveStatusOct;
	
	@Column(name = "WIPREPORTSTATUSOCT", length = 50)
	private String WIPREPORTSTATUSOCT;
	
	@Column(name = "SystemReelNumberFlagOCT", length = 20)
	private String SystemReelNumberFlagOCT;
	
	@Column(name = "ManualReelNumberFlagOCT", length = 20)
	private String ManualReelNumberFlagOCT;
	
	@Column(name = "ReelType", length = 20)
	private String ReelType;
	
	@Column(name = "ReelTypeStatus", length = 20)
	private String ReelTypeStatus;
	
	@Column(name = "BeforePolyItemCode", length = 150)
	private String BeforePolyItemCode;
	
	@Column(name = "PolyUpdateStatus", length = 50)
	private String PolyUpdateStatus;
	
	@Column(name = "PolyReelWeight", precision = 18, scale = 2)
	private BigDecimal PolyReelWeight;
	
	@Column(name = "REFPANO", length = 50)
	private String REFPANO;
	
	@Column(name = "GUIDItemCode", length = 100)
	private String GUIDItemCode;
	
	@Column(name = "itemcodepaguid", length = 100)
	private String itemcodepaguid;
	
	@Column(name = "itemchangedate")
	private LocalDateTime itemchangedate;
	
	@Column(name = "StackCardStatus", length = 50)
	private String StackCardStatus;
	
	@Column(name = "WipLocation", length = 100)
	private String WipLocation;
	
	@Column(name = "NOOFREAMS", length = 50)
	private String NOOFREAMS;
	
	@Column(name = "PALLETNUMBER", length = 50)
	private String PALLETNUMBER;
	
	@Column(name = "TotalSize", length = 50)
	private String TotalSize;
	
	@Column(name = "ReelOrderType", length = 50)
	private String ReelOrderType;
	
	@Column(name = "MANO", length = 50)
	private String MANO;
	
	@Column(name = "jumboid", length = 50)
	private String jumboid;
	
	@Column(name = "ChildReelDate")
	private LocalDateTime ChildReelDate;
	
	@Column(name = "Shift", length = 50)
	private String Shift;
	
	@Column(name = "SHEETERNUMBER", length = 50)
	private String SHEETERNUMBER;
	
	@Column(name = "LOTNUMBER", length = 50)
	private String LOTNUMBER;
	
	@Column(name = "Wiplocations", length = 50)
	private String Wiplocations;
}
