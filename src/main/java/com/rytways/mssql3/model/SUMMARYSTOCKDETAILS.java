package com.rytways.mssql3.model;


import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "SUMMARYSTOCKDETAILS", schema = "dbo")
@Getter
@Setter
public class SUMMARYSTOCKDETAILS {

	@Id
	@Column(name = "SequenceNumber", length = 50)
	private String SequenceNumber;

	@Column(name = "SequenceDate", length = 30)
	private String SequenceDate;

	@Column(name = "RackId", length = 50)
	private String RackId;

	@Column(name = "ItemCode", length = 50)
	private String ItemCode;

	@Column(name = "ProductDescription", length = 100)
	private String ProductDescription;

	@Column(name = "GSM", length = 3)
	private String GSM;

	@Column(name = "WIDTH", precision = 18, scale = 1)
	private BigDecimal WIDTH;

	@Column(name = "LENGTH", precision = 18, scale = 1)
	private BigDecimal LENGTH;

	@Column(name = "Reams", length = 50)
	private String Reams;

	@Column(name = "Weight", precision = 18, scale = 3)
	private BigDecimal Weight;

	@Column(name = "Quality", length = 3)
	private String Quality;

	@Column(name = "ordernumber", length = 50)
	private String ordernumber;

	@Column(name = "Customername",columnDefinition = "NVARCHAR(MAX)")
	private String Customername; // Change

	@Column(name = "outerdia", length = 50)
	private String outerdia;

	@Column(name = "innerdia", length = 50)
	private String innerdia;

	@Column(name = "reamweight", length = 50)
	private String reamweight;

	@Column(name = "noofbundle", length = 50)
	private String noofbundle;

	@Column(name = "noofreams", length = 50)
	private String noofreams;

	@Column(name = "noofsheets", length = 50)
	private String noofsheets;
}
