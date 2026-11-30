package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class QcComplaintDocument extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long docId;
	
	private String fileName;

    private String type;
    
    private String filePath;
    
    private Long complaintEntryId;
    
    private String entryType;

	private String remarks;
	
	private String updateBy;
    
    @Transient
    private MultipartFile[] files;

}
