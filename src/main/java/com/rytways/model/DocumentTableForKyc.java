package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DocumentTableForKyc extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long id;

	private Long kycDocId; // <-- FK to kyc_document_list.id

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "kycDocId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private KycDocumentList kycDocumentList;

	private Long customerId;

//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "customerId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
//	private CustomerMaster customerMaster;

//	private String customerType;
	private String originalFileName;
	private String generatedFileName;
	private String filePath;
	private String mimeType;
	private LocalDateTime createdAt = LocalDateTime.now();
	private String isMandatory;

	@Transient
	private MultipartFile file;

}