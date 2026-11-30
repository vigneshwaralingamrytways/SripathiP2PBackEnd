package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.QcComplaintDetails;

@Repository
public interface QcComplaintDetailRepo
		extends JpaRepository<QcComplaintDetails, Long>, JpaSpecificationExecutor<QcComplaintDetails> {

	List<QcComplaintDetails> findByComplaintEntryId(Long complaintEntryId);

	boolean existsByComplaintEntryIdAndComplaintWorkFlowDetId(Long id, Long id2);

//	List<QcComplaintDetails> findByComplaintEntryIdAndComplaintDetailIdIsNotNull(Long complaintEntryId);

	List<QcComplaintDetails> findByComplaintEntryIdAndComplaintWorkFlowDetIdIsNotNull(Long complaintEntryId);

}
