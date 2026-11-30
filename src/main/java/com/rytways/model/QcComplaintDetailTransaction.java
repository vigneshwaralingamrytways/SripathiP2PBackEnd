package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class QcComplaintDetailTransaction extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private Long complaintDetailId; // To Find which QC Detail

	private Long complaintEntryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "complaintEntryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
//	@JsonIgnoreProperties("qcComplaintDetails")
	private QcComplaintHdrTransaction qcComplaintHdrTransaction;

	private Long complaintWorkFlowDetId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "complaintWorkFlowDetId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ComplaintWorkFlowDetail complaintWorkFlowDetail;

	@Lob
	private String comment;

	private String commentedBy;

	private String processType;
	
	private Long processTypeId;

	private String unit;

	private String creditNote;

	@Column(precision = 10, scale = 2)
	private BigDecimal creditNoteAmount;
}
