package com.rytways.dto;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.rytways.model.ContainerMaster;
import com.rytways.model.ExportInvoiceDetail;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ContainerDetailDTO {

	private Long id;

	private String containerNo;

	private String sealNo;

	private String containerNoAndSealNo;

	private BigDecimal noOfPacking; // Bundle or Pallet or Bulk Pallet

	private String reelNo;
	
	private BigDecimal noOfReams;

	private BigDecimal reelWeight;

	private BigDecimal additionalReams;
	
	private BigDecimal originalReelWeight;

	private ExportInvoiceDetail exportInvoiceDetail;
}
