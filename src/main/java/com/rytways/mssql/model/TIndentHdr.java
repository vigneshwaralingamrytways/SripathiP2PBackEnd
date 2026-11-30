package com.rytways.mssql.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "t_indent_hdr")
public class TIndentHdr {

	@Id
	@Column(name = "indent_no", length = 55, columnDefinition = "NVARCHAR(55)",nullable = false)
    private String indentNo;
	
	@Column(name = "indent_date")
	private LocalDateTime indentDate;
	
	@Column(name = "indent_type")
	private Float indentType;
	
	@Column(name = "Status", length = 1, columnDefinition = "NVARCHAR(1)")
    private String Status;
	
	@Column(name = "po_no", length = 50, columnDefinition = "NVARCHAR(50)")
    private String poNo;
	
	@Column(name = "po_date")
	private LocalDateTime poDate;
	
	@Column(name = "carrier_code", length = 15, columnDefinition = "NVARCHAR(15)")
    private String carrierCode;
	
	@Column(name = "company_code", length = 10, columnDefinition = "NVARCHAR(10)")
    private String companyCode;
	
	@Column(name = "customer_code", length = 15, columnDefinition = "NVARCHAR(15)")
    private String customerCode;
	
	@Column(name = "supplier_code", length = 15, columnDefinition = "NVARCHAR(15)")
    private String supplierCode;
	
	@Column(name = "mill_code", length = 10, columnDefinition = "NVARCHAR(10)")
    private String millCode;
	
	@Column(name = "excise_modvat", length = 1, columnDefinition = "NVARCHAR(1)")
    private String exciseModvat;
	
	@Column(name = "price_list_code", length = 10, columnDefinition = "NVARCHAR(10)")
    private String priceListCode;
	
	@Column(name = "pay_term_code", length = 10, columnDefinition = "NVARCHAR(10)")
    private String payTermCode;
	
	@Column(name = "Cre_term_code", length = 100, columnDefinition = "NVARCHAR(100)")
    private String CreTermCode;
	
	@Column(name = "shipment_code", length = 100, columnDefinition = "NVARCHAR(100)")
    private String shipmentCode;
	
	@Column(name = "Form_code", length = 100, columnDefinition = "NVARCHAR(100)")
    private String FormCode;
	
	@Column(name = "Cancel_reason", length = 50, columnDefinition = "NVARCHAR(50)")
    private String CancelReason;
	
	@Column(name = "Cancel_date")
	private LocalDateTime CancelDate;
	
	@Column(name = "basic_amount")
	private Integer basicAmount;
	
	@Column(name = "tax_amount")
	private Integer taxAmount;
	
	@Column(name = "charges_amount")
	private Integer chargesAmount;
	
	@Column(name = "discount_amount")
	private Integer discountAmount;
	
	@Column(name = "Net_weight")
	private Integer NetWeight;
	
	@Column(name = "Net_value")
	private Integer NetValue;
	
	@Column(name = "Remarks", length = 250, columnDefinition = "NVARCHAR(250)")
    private String Remarks;
	
	@Column(name = "ref_no", length = 50, columnDefinition = "NVARCHAR(50)")
    private String refNo;
	
	@Column(name = "document_thru", length = 20, columnDefinition = "NVARCHAR(20)")
    private String documentThru;
	
	@Column(name = "sp_code", length = 250, columnDefinition = "NVARCHAR(250)")
    private String spCode;
	
	@Column(name = "ship_cust_code", length = 10, columnDefinition = "NVARCHAR(10)")
    private String shipCustCode;
	
	@Column(name = "ship_cust_name", length = 30, columnDefinition = "NVARCHAR(30)")
    private String shipCustName;
	
	@Column(name = "Luser", length = 15, columnDefinition = "NVARCHAR(15)")
    private String Luser;
	
	@Column(name = "Lmodified")
	private LocalDateTime Lmodified;
	
	@Column(name = "doc_seq", length = 15, columnDefinition = "NVARCHAR(15)")
    private String docSeq;
	
	@Column(name = "Clear_Indent_Tag")
    private Integer ClearIndentTag;
	
	@Column(name = "Plant", length = 150, columnDefinition = "NVARCHAR(150)")
    private String Plant;
	
	@Column(name = "TestReport", length = 150, columnDefinition = "NVARCHAR(150)")
    private String TestReport;
	
	@Column(name = "DeliveryAddress", length = 250, columnDefinition = "NVARCHAR(250)")
    private String DeliveryAddress;
	
	@Column(name = "destination", length = 250, columnDefinition = "NVARCHAR(250)")
    private String destination;
	
	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;
}
