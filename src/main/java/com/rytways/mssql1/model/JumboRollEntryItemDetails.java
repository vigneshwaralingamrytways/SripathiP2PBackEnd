package com.rytways.mssql1.model;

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
@Table(name = "JumboRollEntryItemDetails",schema = "Production")
@Getter
@Setter
public class JumboRollEntryItemDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Equivalent to IDENTITY(1,1)
	@Column(name = "AUTOID", nullable = false)
	private Integer AUTOID;

	@Column(name = "ITEMID")
	private Integer ITEMID;

	@Column(name = "PARENTROLLNUMBER", length = 20)
	private String PARENTROLLNUMBER;

	@Column(name = "ITEMCODE", length = 50)
	private String ITEMCODE;

	@Column(name = "CUSTOMERNAME", length = 300)
	private String CUSTOMERNAME;

	@Column(name = "ORDERNO", length = 50)
	private String ORDERNO;

	@Column(name = "MAAUTOID")
	private Integer MAAUTOID;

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

//	@Column(name = "RECORDACCESSEDTIME", nullable = false)
//	 private Timestamp RECORDACCESSEDTIME;

	@Column(name = "SETNO", length = 50)
	private String SETNO;

	@Column(name = "REELWEIGTH", precision = 18, scale = 2)
	private BigDecimal REELWEIGTH;

	@Column(name = "MAUID")
	private Integer MAUID;

	@Column(name = "MALINENO", length = 50)
	private String MALINENO;

	@Column(name = "ORDERTYPE", length = 50)
	private String ORDERTYPE;

	@Column(name = "MAORDERNUMBER", length = 50)
	private String MAORDERNUMBER;

	@Column(name = "BeforePolyItemCode", length = 100)
	private String BeforePolyItemCode;

	@Column(name = "PolyUpdateStatus", length = 100)
	private String PolyUpdateStatus;

	@Column(name = "RMSTATUS", length = 50)
	private String RMSTATUS;

	@Column(name = "MANO", length = 50)
	private String MANO;
}
