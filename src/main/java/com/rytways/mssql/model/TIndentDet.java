package com.rytways.mssql.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.persistence.Transient;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@IdClass(MyCompositeKey.class)
@Table(name = "t_indent_det")
public class TIndentDet {

	@Id
	@Column(name = "indent_no", length = 50, columnDefinition = "NVARCHAR(50)",nullable = false)
    private String indentNo;
	
	@Id
	@Column(name="Line_no",nullable = false)
    private short LineNo;
	
	@Column(name = "item_code", length = 100, columnDefinition = "NVARCHAR(100)")
    private String itemCode;
	
	@Column(name = "gsm", length = 10, columnDefinition = "NVARCHAR(10)")
    private String gsm;
	
	@Column(name="S_Length",nullable = false)
    private double SLength;
	
	@Column(name="S_Breath")
    private Double SBreath;
	
	@Column(name = "G_Direction", length = 1, columnDefinition = "NVARCHAR(1)")
    private String GDirection;
	
	@Column(name = "Color", length = 20, columnDefinition = "NVARCHAR(20)")
    private String Color;
	
	@Column(name = "indent_date")
	private LocalDateTime indentDate;
	
	@Column(name="Reel_OD")
    private Double ReelOD;
	
	@Column(name="Core_ID")
    private Double CoreID;
	
	@Column(name="Neg_tole")
    private Double NegTole;
	
	@Column(name="Pos_tole")
    private Double PosTole;
	
	private Double qty;
	
	@Column(name="Ach_qty")
    private Double AchQty;
	
	@Column(name="No_Of_Reels")
    private Integer NoOfReels;
	
	@Column(name="No_Of_Reels_Ach")
    private Double NoOfReelsAch;
	
	@Column(name="no_of_reams")
	private Double noOfReams;
	
	@Column(name="no_of_bundles")
	private Double noOfBundles;
	
	@Column(name="ream_weight")
	private Double reamWeight;
	
	@Column(name="No_Of_Sheets")
	private Short NoOfSheets;
	
	@Column(name="Stock_Qty")
    private Double StockQty;
	
	@Column(name="Rate")
    private Double Rate;
	
	@Column(name = "Schedule_date")
	private LocalDateTime ScheduleDate;
	
	@Column(name = "Luser", length = 15, columnDefinition = "NVARCHAR(15)")
    private String Luser;
	
	@Column(name = "Lmodified")
	private LocalDateTime Lmodified;
	
	@Column(name = "godown_code", length = 15, columnDefinition = "NVARCHAR(15)")
    private String godownCode;
	
	@Column(name = "company_code", length = 15, columnDefinition = "NVARCHAR(15)")
    private String companyCode;
	
	@Column(name = "Mfg_code", length = 30, columnDefinition = "NVARCHAR(30)")
    private String MfgCode;
	
	@Column(name="Release_No")
    private Integer ReleaseNo;
	
	@Column(name="P_No")
    private Integer PNo;
	
	@Column(name = "Trans_ID", length = 50, columnDefinition = "NVARCHAR(50)")
    private String TransID;
	
	@Column(name = "Remarks", length = 250, columnDefinition = "NVARCHAR(250)")
    private String Remarks;
	
	@Column(name="Plan_Tag")
    private Integer PlanTag;
	
	@Column(name="Already_Erp_Ach_Qty")
    private Double AlreadyErpAchQty;
	
	@Column(name = "Bust_Factor", length = 50, columnDefinition = "NVARCHAR(50)")
    private String BustFactor;
	
	@Column(name="Clear_Indent_Tag")
    private Integer ClearIndentTag;
	
	@Column(name = "Plant", length = 150, columnDefinition = "NVARCHAR(150)")
    private String Plant;
	
	@Column(name="No_Of_Reels1")
    private Integer NoOfReels1;
	
	@Column(name = "Remarks1", length = 255, columnDefinition = "NVARCHAR(255)")
    private String Remarks1;
	
	@Column(name = "P_R", length = 50, columnDefinition = "NVARCHAR(50)")
    private String PR;
	
	@Column(name="Process_state")
    private Integer Process_state;
	
	@Column(name = "OrderStatus", length = 50, columnDefinition = "NVARCHAR(50)")
    private String OrderStatus;
	
	@Column(name = "ordertype", length = 50, columnDefinition = "NVARCHAR(50)")
    private String ordertype;
	
	@Column(name = "ScheduledQty", precision = 18, scale = 2)
	private BigDecimal ScheduledQty;
	
	@Transient
	private String newItemCode;
}
