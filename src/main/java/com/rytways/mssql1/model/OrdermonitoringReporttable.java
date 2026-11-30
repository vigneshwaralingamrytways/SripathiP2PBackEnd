package com.rytways.mssql1.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ordermonitoringReporttable",schema = "Report")
@Getter
@Setter
public class OrdermonitoringReporttable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Equivalent to IDENTITY(1,1)
	@Column(name = "Autoid", nullable = false)
	private Integer Autoid;
	
	@Column(name = "MAUID", length = 100)
	private String MAUID;
	
	@Column(name = "MANO", length = 100)
	private String MANO;
	
	@Column(name = "QLTY", length = 100)
	private String QLTY;
	
	@Column(name = "GSM", length = 100)
	private String GSM;
	
	@Column(name = "SIZEA", length = 100)
	private String SIZEA;
	
	@Column(name = "SIZEB", length = 100)
	private String SIZEB;
	
	@Column(name = "GRAIN", length = 100)
	private String GRAIN;
	
	@Column(name = "ORDEREDQTY", length = 100)
	private String ORDEREDQTY;
	
	@Column(name = "INDENTNO", length = 100)
	private String INDENTNO;
	
	@Column(name = "SALEORDERID", length = 100)
	private String SALEORDERID;
	
	@Column(name = "ITEMNO", length = 100)
	private String ITEMNO;
	
	@Column(name = "WD", length = 100)
	private String WD;
	
	@Column(name = "CONSIGNEE", length = 100)
	private String CONSIGNEE;
	
	@Column(name = "DESTINATION", length = 100)
	private String DESTINATION;
	
	@Column(name = "LOTNO", length = 100)
	private String LOTNO;
	
	@Column(name = "MRFDQTY", length = 100)
	private String MRFDQTY;
	
	@Column(name = "MRFDATE", length = 100)
	private String MRFDATE;
	
	@Column(name = "WOUNDQTY", length = 100)
	private String WOUNDQTY;
	
	@Column(name = "WOUNDDATE", length = 100)
	private String WOUNDDATE;
	
	@Column(name = "REJECTEDQTY", length = 100)
	private String REJECTEDQTY;
	
	@Column(name = "REJECTEDDATE", length = 100)
	private String REJECTEDDATE;
	
	@Column(name = "REASON", length = 100)
	private String REASON;
	
	@Column(name = "DELIVEREDQTY", length = 100)
	private String DELIVEREDQTY;
	
	@Column(name = "DELIVEREDDATE", length = 100)
	private String DELIVEREDDATE;
	
	@Column(name = "DESPQTY", length = 100)
	private String DESPQTY;
	
	@Column(name = "DESPDATE", length = 100)
	private String DESPDATE;
	
	@Column(name = "REMARKS", length = 100)
	private String REMARKS;
	
	@Column(name = "BALANCEFORDELIVERY", length = 100)
	private String BALANCEFORDELIVERY;
	
	@Column(name = "SHEETEDQTY", length = 100)
	private String SHEETEDQTY;
	
	@Column(name = "SHEETEDDATE", length = 50)
	private String SHEETEDDATE;
	
	@Column(name = "ORDERTYPE", length = 50)
	private String ORDERTYPE;
	
	@Column(name = "TOTALDCK", length = 50)
	private String TOTALDCK;
	
}
