package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ApprovalsHistoryBackupsNew {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long approvalsHistoryBackupsNewId;

	private Long backupId;

	private int originalApprovalHistoryId;

	private String approver;
	private String approverRemarks;
	private int authorityId;
	private Long id;
	private String appType;
	private int showApproval;
	private int isApproved;
	private int isCancelled;
	private int approvedBy;
	private int departmentId;

	private LocalDateTime backedUpOn;
}
