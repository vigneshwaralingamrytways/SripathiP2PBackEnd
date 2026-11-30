package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class QcComplaintStatusMaster extends BaseEntity{

	@Id
    @GeneratedValue(strategy= GenerationType.AUTO,generator="native")
    @GenericGenerator(name = "native",strategy = "native")
    private Long id;
	
	private String complaintStatus;
//	 p .cust sttaus | isFinalApproval |roles(to show whisc roles)
	 
	 private String processCustomerStatus;
	 private String isFinalApproval;
	 private String roles;
	 private String userIds;
	 
}
