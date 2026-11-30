package com.rytways.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KycDocsWithUploadDTO {

	private Long kycDocId; 
	private String fileName;
	private Long uploadedDocumentId; 
	private String generatedFileName;
	private String filePath;
	private String mimeType;
	private LocalDateTime uploadedOn;
	private String isMandatory;
}
