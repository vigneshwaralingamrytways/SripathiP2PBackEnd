package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.rytways.model.ComplaintWorkFlowHdr;

public interface ComplaintWorkFlowHdrRepo
		extends JpaRepository<ComplaintWorkFlowHdr, Long>, JpaSpecificationExecutor<ComplaintWorkFlowHdr> {

}
