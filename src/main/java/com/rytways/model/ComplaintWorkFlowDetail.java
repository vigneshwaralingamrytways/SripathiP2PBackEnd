package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ComplaintWorkFlowDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long id;

	private Long workFlowId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "workFlowId", referencedColumnName = "id", nullable = false, updatable = false, insertable = false)
	private ComplaintWorkFlowHdr complaintWorkFlowHdr;

	private String workFlowType;

	private String commentTeam;

	private String roleId;

	private String userId;

	private Long setStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "setStatusId", referencedColumnName = "id", nullable = false, updatable = false, insertable = false)
	private QcComplaintStatusMaster complaintStatusMaster;

	private Long showStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "showStatusId", referencedColumnName = "id", nullable = false, updatable = false, insertable = false)
	private QcComplaintStatusMaster complaintStatusMaster1;

	private int sequenceNo;

	private String departmentId;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductGroupMaster productGroupMaster;

	private boolean active = true;
	
	private String status;

	private Integer commentAlertDurationInHours;
}
