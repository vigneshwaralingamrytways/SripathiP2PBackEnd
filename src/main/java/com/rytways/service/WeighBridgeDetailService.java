package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.Categories.ActiveStatus;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.WeighBridgeDetails;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.WeighBridgeDetailsRepo;
import com.rytways.specifications.WeighBridgeSpecification;

@Service
public class WeighBridgeDetailService {

	@Autowired
	private WeighBridgeDetailsRepo weighBridgeDetailsRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	public List<WeighBridgeDetails> loadInitialData() {
		return weighBridgeDetailsRepo.findAll();
	}

	public WeighBridgeDetails createWeighBridgeDetails(WeighBridgeDetails weighBridgeDetails) {
		boolean isApprovalRequired = false;
		if (weighBridgeDetails.getId() != null) {
			WeighBridgeDetails existingWeighBridgeDetails = weighBridgeDetailsRepo.findById(weighBridgeDetails.getId())
					.orElseThrow(() -> new IllegalArgumentException("Weight Bridge Id Not Found"));
			existingWeighBridgeDetails.setRefNo(weighBridgeDetails.getRefNo());
			existingWeighBridgeDetails.setInvoiceNo(weighBridgeDetails.getInvoiceNo());
			existingWeighBridgeDetails.setLorryNo(weighBridgeDetails.getLorryNo());
			existingWeighBridgeDetails.setSupplierName(weighBridgeDetails.getSupplierName());
			existingWeighBridgeDetails.setMaterial(weighBridgeDetails.getMaterial());
			existingWeighBridgeDetails.setEmptyWeight(weighBridgeDetails.getEmptyWeight());
			existingWeighBridgeDetails.setLoadedWeight(weighBridgeDetails.getLoadedWeight());
			existingWeighBridgeDetails.setNetWeight(weighBridgeDetails.getNetWeight());
			existingWeighBridgeDetails.setInvoiceWeight(weighBridgeDetails.getInvoiceWeight());
			existingWeighBridgeDetails.setExcessVariation(weighBridgeDetails.getExcessVariation());
			if (weighBridgeDetails.getExcessVariation().abs().compareTo(BigDecimal.valueOf(3)) > 0) {
				isApprovalRequired = true;
				existingWeighBridgeDetails.setIsApprovalRequired("Yes");
			} else {
				isApprovalRequired = false;
				existingWeighBridgeDetails.setIsApprovalRequired("No");
			}
			weighBridgeDetailsRepo.save(existingWeighBridgeDetails);
		} else {
			String weighBridgeNo = orderSequenceService.getNextWeighBridgeNo(LocalDate.now());
			weighBridgeDetails.setSerialNo(weighBridgeNo);
			if (weighBridgeDetails.getExcessVariation().abs().compareTo(BigDecimal.valueOf(3)) > 0) {
				isApprovalRequired = true;
				weighBridgeDetails.setIsApprovalRequired("Yes");
			} else {
				isApprovalRequired = false;
				weighBridgeDetails.setIsApprovalRequired("No");
			}
			weighBridgeDetails = weighBridgeDetailsRepo.save(weighBridgeDetails);
		}

		if (isApprovalRequired) {
			List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("WeighBridgeProcess",
					weighBridgeDetails.getId());
			if (approvalHist.isEmpty()) {
				String apporoval = "WeighBridgeProcess";

				Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
				if (approvalProcess.isPresent()) {

					int i = 0;
					if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
						ApprovalsHistory approvalHistory = new ApprovalsHistory();
						approvalHistory.setAppType(approvalProcess.get().getProcessName());
						approvalHistory.setId(weighBridgeDetails.getId());
						approvalHistory.setAuthorityId(0);
						approvalHistory.setShowApproval(0);
						approvalHistory.setIsApproved(1);
						approvalHistory.setApprovedBy(weighBridgeDetails.getCreatedBy());

						approvalsHisRepo.save(approvalHistory);
					}
					List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
					Collections.sort(authorities);
					for (ApprovalAuthorities authority : authorities) {
						ApprovalsHistory approvalHistory = new ApprovalsHistory();
						approvalHistory.setAppType(approvalProcess.get().getProcessName());
						approvalHistory.setId(weighBridgeDetails.getId());
						approvalHistory.setAuthorityId(authority.getAuthorityId());
						if (approvalProcess.get().getApprovalType().equalsIgnoreCase("Parallel")) {
							approvalHistory.setShowApproval(1);
						} else {
							if (i == 0) {
								approvalHistory.setShowApproval(1);
							} else {
								approvalHistory.setShowApproval(0);
							}
						}

						approvalsHisRepo.save(approvalHistory);
						i++;
					}

				}
			} else {
				for (int i = 0; i < approvalHist.size(); i++) {
					ApprovalsHistory h = approvalHist.get(i);
					if (i == 0) {
						h.setApprovedBy(weighBridgeDetails.getCreatedBy());
						h.setApproverRemarks("NA");
						h.setIsApproved(1);
						h.setIsCancelled(0);
						h.setShowApproval(i == 1 ? 1 : 0);
					} else {
						h.setApprovedBy(0);
						h.setApproverRemarks("");
						h.setIsApproved(0);
						h.setIsCancelled(0);
						h.setShowApproval(i == 1 ? 1 : 0);
					}
					approvalsHisRepo.save(h);
				}
			}
		}
		return weighBridgeDetailsRepo.findById(weighBridgeDetails.getId())
				.orElseThrow(() -> new IllegalArgumentException("Weight Bridge Id Not Found"));
	}

	public List<WeighBridgeDetails> searchWeighBridgeDetails(WeighBridgeDetails weighBridgeDetails) {

		List<Specification<WeighBridgeDetails>> specs = new ArrayList<>();
		if (weighBridgeDetails.getInvoiceNo() != null && !weighBridgeDetails.getInvoiceNo().isEmpty()) {
			specs.add(WeighBridgeSpecification.invoiceNoLike(weighBridgeDetails.getInvoiceNo()));
		}

		Specification<WeighBridgeDetails> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
		return weighBridgeDetailsRepo.findAll(combinedSpec);
	}
}
