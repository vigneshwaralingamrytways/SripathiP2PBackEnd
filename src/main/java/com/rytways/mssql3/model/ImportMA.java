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
@Table(name = "ImportMA",schema = "Production")
@Getter
@Setter
public class ImportMA {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Equivalent to IDENTITY(1,1)
	@Column(name = "AUTOID", nullable = false)
	private Integer AUTOID;
	
	@Column(name = "MANUFACTURINGADVICENO", length = 50)
	private String MANUFACTURINGADVICENO;
	
	@Column(name = "MANUFACTURINGADVICEDATE")
	private LocalDateTime MANUFACTURINGADVICEDATE;
	
	@Column(name = "QUALITY", length = 50)
	private String QUALITY;
	
	@Column(name = "ITEMCODE", length = 50)
	private String ITEMCODE;
	
	@Column(name = "GSM", precision = 18, scale = 0)
	private BigDecimal GSM;
	
	@Column(name = "SIZEA", precision = 18, scale = 2)
	private BigDecimal SIZEA;
	
	@Column(name = "SIZEB", precision = 18, scale = 2)
	private BigDecimal SIZEB;
	
	@Column(name = "UOM", length = 50)
	private String UOM;
	
	@Column(name = "SecQuantity", length = 50)
	private String SecQuantity;
	
	@Column(name = "MODEOFPACKING", length = 50)
	private String MODEOFPACKING;
	
	@Column(name = "GRAIN", length = 100)
	private String GRAIN;
	
	@Column(name = "REAMWEIGHT", precision = 18, scale = 3)
	private BigDecimal REAMWEIGHT;
	
	@Column(name = "NOOFREAMS", precision = 18, scale = 2)
	private BigDecimal NOOFREAMS;
	
	@Column(name = "WEIGHTMT", precision = 18, scale = 3)
	private BigDecimal WEIGHTMT;
	
	@Column(name = "DESTINATION", length = 50)
	private String DESTINATION;
	
	@Column(name = "CONSIGNEENAME", length = 300)
	private String CONSIGNEENAME;
	
	@Column(name = "WHOLESALE", length = 300)
	private String WHOLESALE;
	
	@Column(name = "ORDERNUMBER", length = 50)
	private String ORDERNUMBER;
	
	@Column(name = "LINENUMBER", length = 10)
	private String LINENUMBER;
	
	@Column(name = "RECORDSTATUS", length = 50)
	private String RECORDSTATUS;
	
	@Column(name = "CREATEDBY", length = 100)
	private String CREATEDBY;

	@Column(name = "CREATEDON")
	private LocalDateTime CREATEDON;

	@Column(name = "MODIFIEDBY", length = 100)
	private String MODIFIEDBY;

	@Column(name = "MODIFIEDON")
	private LocalDateTime MODIFIEDON;
	
	@Version
	@Column(name = "RECORDACCESSEDTIME", columnDefinition = "ROWVERSION", nullable = false)
	private byte[] RECORDACCESSEDTIME;
	
	@Column(name = "ActiveStatus", length = 50)
	private String ActiveStatus;
	
	@Column(name = "PACKINGSTATUS", length = 50)
	private String PACKINGSTATUS;
	
	@Column(name = "JumboStatus", length = 50)
	private String JumboStatus;
	
	@Column(name = "Product", length = 50)
	private String Product;
	
	@Column(name = "MASTATUS", length = 50)
	private String MASTATUS;
	
	@Column(name = "NOOFSHEETS")
	private Integer NOOFSHEETS;
	
	@Column(name = "ORDERTYPE", length = 20)
	private String ORDERTYPE;
	
	@Column(name = "ProductDes", length = 100)
	private String ProductDes;
	
	@Column(name = "BPOrderNo", length = 50)
	private String BPOrderNo;
	
	@Column(name = "BeforePolyItemCode", length = 50)
	private String BeforePolyItemCode;
	
	@Column(name = "PolyUpdateStatus", length = 50)
	private String PolyUpdateStatus;
	
	@Column(name = "CoreID", length = 50)
	private String CoreID;
	
	@Column(name = "ReelOD", length = 50)
	private String ReelOD;
	
	@Column(name = "Deckle") //Max length
	@Lob
	private String Deckle;
	
	@Column(name = "combinationdetail") //Max length
	@Lob
	private String combinationdetail;
	
	@Column(name = "orderreel")
	private Integer orderreel;

	@Column(name = "TOTALDCK", length = 50)
	private String TOTALDCK;
	
	@Column(name = "MARunningStatus", length = 50)
	private String MARunningStatus;
}
