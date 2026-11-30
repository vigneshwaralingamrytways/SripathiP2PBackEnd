package com.rytways.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ComplaintWorkFlowDetail;

@Repository
public interface ComplaintWorkFlowDetailRepo
		extends JpaRepository<ComplaintWorkFlowDetail, Long>, JpaSpecificationExecutor<ComplaintWorkFlowDetail> {

	Optional<ComplaintWorkFlowDetail> findByWorkFlowIdAndProductCategoryIdAndDepartmentId(Long workFlowId, Long productCategoryId,
			int departmentId);

	List<ComplaintWorkFlowDetail> findByProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNoAsc(
			Long productCategoryId, Long workFlowId);
	List<ComplaintWorkFlowDetail> findByProductCategoryIdAndWorkFlowIdAndShowStatusIdAndActiveTrueOrderBySequenceNoAsc(
		    Long productCategoryId, Long workFlowId, Long showStatusId);

	ComplaintWorkFlowDetail findByShowStatusIdAndProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNo(
			Long complaintStatusId, Long productCategoryId, Long workFlowId);

	List<ComplaintWorkFlowDetail> findByShowStatusId(Long showStatusId);

	List<ComplaintWorkFlowDetail> findByShowStatusIdAndActiveTrue(Long curentStatus);

	List<ComplaintWorkFlowDetail> findByWorkFlowIdAndShowStatusIdAndActiveTrueOrderBySequenceNoAsc(Long workFlowId,
			Long currentStatus);

}
