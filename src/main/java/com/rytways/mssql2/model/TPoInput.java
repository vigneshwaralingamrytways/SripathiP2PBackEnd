package com.rytways.mssql2.model;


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

@Getter
@Setter
@Entity
@Table(name = "t_po_input")
public class TPoInput {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID",nullable = false)
    private Integer id;

    @Column(name = "indent_no", nullable = false, length = 16,columnDefinition = "NVARCHAR(16)")
    private String indentNo;

    @Column(name = "line_no", nullable = false)
    private Integer lineNo;

    @Column(name = "indent_date", nullable = false)
    private LocalDateTime indentDate;

    @Column(nullable = false, length = 10,columnDefinition = "NVARCHAR(10)")
    private String gsm;
    
    @Column(name = "item_code", nullable = false, length = 50,columnDefinition = "NVARCHAR(50)")
    private String itemCode;

    @Column(name = "item_name", nullable = false, length = 50,columnDefinition = "NVARCHAR(50)")
    private String itemName;

    @Column(length = 50,columnDefinition = "NVARCHAR(50)")
    private String bf;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal width;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal length;

    @Column(length = 11,columnDefinition = "NVARCHAR(11)")
    private String grain;

    @Column(name = "packing_type", length = 50,columnDefinition = "NVARCHAR(50)")
    private String packingType;

    @Column(name = "order_qty", precision = 18, scale = 3)
    private BigDecimal orderQty;

    @Column(name = "mill_code", length = 10,columnDefinition = "NVARCHAR(10)")
    private String millCode;

    @Column(name = "mill_name", length = 50,columnDefinition = "NVARCHAR(50)")
    private String millName;

    @Column(name = "delivery_date", length = 50,columnDefinition = "NVARCHAR(50)")
    private String deliveryDate;

    @Column(name = "customer_code", nullable = false, length = 20,columnDefinition = "NVARCHAR(20)")
    private String customerCode;

    @Column(name = "customer_name", nullable = false, length = 150,columnDefinition = "NVARCHAR(150)")
    private String customerName;

    @Column(name = "supplier_code", length = 20,columnDefinition = "NVARCHAR(20)")
    private String supplierCode;

    @Column(name = "supplier_name", length = 150,columnDefinition = "NVARCHAR(150)")
    private String supplierName;

    @Column(name = "order_type", length = 50,columnDefinition = "NVARCHAR(50)")
    private String orderType;

    @Column(length = 250,columnDefinition = "NVARCHAR(250)")
    private String city;

    @Column(length = 50,columnDefinition = "NVARCHAR(50)")
    private String brand;

    @Column(name = "schedule_date")
    private LocalDateTime scheduleDate;

    @Column(name = "ream_wt", precision = 18, scale = 3)
    private BigDecimal reamWt;

    @Column(name = "no_of_sheets")
    private Integer noOfSheets;

    @Column(name = "po_no", length = 100,columnDefinition = "NVARCHAR(100)")
    private String poNo;

    @Column(name = "po_date")
    private LocalDateTime poDate;

    @Column(name = "reel_od", precision = 18, scale = 2)
    private BigDecimal reelOd;

    @Column(name = "core_id", precision = 18, scale = 2)
    private BigDecimal coreId;

    @Column(precision = 18, scale = 2)
    private BigDecimal tolerance = BigDecimal.ZERO;

    @Column(length = 50,columnDefinition = "NVARCHAR(50)")
    private String zone;

    @Column(length = 50,columnDefinition = "NVARCHAR(50)")
    private String phase = "NA";
    
    @Column(length = 250,columnDefinition = "NVARCHAR(250)")
    private String remarks;
    
    @Column(length = 50,columnDefinition = "NVARCHAR(50)")
    private String grade;
    
    @Column(name= "product_type",length = 50,columnDefinition = "NVARCHAR(50)")
    private String productType;

    @Column(name= "orderstatus",nullable = false, length = 10,columnDefinition = "NVARCHAR(10)")
    private String orderstatus = "N";

    @Lob
    @Column(name= "shortcloseremarks",columnDefinition = "nvarchar(max)")
    private String shortcloseremarks;
    
    @Column(length = 250,columnDefinition = "NVARCHAR(250)")
    private String remarks1;

    @Lob
    @Column(name = "OptrimRemarks",columnDefinition = "nvarchar(max)")
    private String optrimRemarks;

    @Column(name = "CreatedDate", nullable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = "LastUpdatedDate")
    private LocalDateTime lastUpdatedDate;

    @Column(name = "LastUpdatedBy", length = 50,columnDefinition = "NVARCHAR(50)")
    private String lastUpdatedBy;

    @Column(name = "plant_id", nullable = false)
    private Short plantId = 0;

    @Column(length = 10,columnDefinition = "NVARCHAR(10)")
    private String color = "NA";

    @Column(name = "FSC", length = 10,columnDefinition = "NVARCHAR(10)")
    private String fsc = "NA";

    @Column(length = 50,columnDefinition = "NVARCHAR(50)")
    private String material = "NA";

    @Column(length = 50,columnDefinition = "NVARCHAR(50)")
    private String description = "NA";

    @Column(name = "billto_code", length = 20,columnDefinition = "NVARCHAR(20)")
    private String billtoCode;

    @Column(name = "billto_name", length = 150,columnDefinition = "NVARCHAR(150)")
    private String billtoName;
    
    @Column(name="order_reels")
    private short orderReels;
    
    @Column(name = "machine", length = 50,columnDefinition = "NVARCHAR(50)")
    private String machine;
    
    @Column(name = "cutter", length = 50,columnDefinition = "NVARCHAR(50)")
    private String cutter;
    
    @Column(name = "order_reel_length", precision = 18, scale = 3)
    private BigDecimal orderReelLength;
    
    @Column(name="size_unit",length = 10,columnDefinition = "NVARCHAR(10)")
    private String sizeUnit;
    
    @Column(name = "stock_qty", precision = 18, scale = 3)
    private BigDecimal stockQty;
    
    @Column(name = "deckle_plan_id", length = 100,columnDefinition = "NVARCHAR(100)")
    private String decklePlanId;
    
//    @Lob
//    @Column(name= "specialInstruction",columnDefinition = "nvarchar(max)")
//    private String specialInstruction;
//    
//    @Lob
//    @Column(name= "deliveryAddress",columnDefinition = "nvarchar(max)")
//    private String deliveryAddress;
    
}
