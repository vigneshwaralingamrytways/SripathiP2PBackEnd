

package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.mail.internet.MimeMessage;

import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.ClientUsers;
import com.rytways.model.ComplaintWorkFlowDetail;
import com.rytways.model.CustomerMaster;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.NatureOfComplaint;
import com.rytways.model.QcComplaintDetails;
import com.rytways.model.QcComplaintHdr;
import com.rytways.model.QcComplaintStatusMaster;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.ComplaintWorkFlowDetailRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.InvoiceDetailsRepo;
import com.rytways.repository.InvoiceHdrRepo;
import com.rytways.repository.NatureOfComplaintRepo;
import com.rytways.repository.QCComplaintStatusRepo;
import com.rytways.repository.QcComplaintDetailRepo;
import com.rytways.repository.QcComplaintHdrRepo;
import com.rytways.repository.SalesExeCustMappingRepo;
import com.rytways.repository.UserDepartMapRepository;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.QCComplaintHdrSpecification;

@Service
public class ComplaintEntryService {

	@Autowired
	private QcComplaintHdrRepo complaintEntryRepo;

	@Autowired
	private QcComplaintDetailRepo qcComplaintDetailRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private InvoiceHdrRepo invoiceHdrRepo;

	@Autowired
	private NatureOfComplaintRepo natureOfComplaintRepo;

	@Autowired
	private InvoiceDetailsRepo invoiceDetailsRepo;

	@Autowired
	private ComplaintWorkFlowDetailRepo complaintWorkFlowDetailRepo;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private QCComplaintStatusRepo qCComplaintStatusRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private SalesExeCustMappingRepo salesExeCustMappingRepo;

	@Autowired
	private UserDepartMapRepository userDepartMapRepository;

//	@Scheduled(cron = "0 0 21 * * *")
	public void checkPendingComments() {

		List<Long> excluded = Arrays.asList(50L, 60L, 70L, 80L);
		Long workFlowId = Long.valueOf(10);
		List<QcComplaintHdr> complaints = complaintEntryRepo.findActiveComplaints(excluded);

		for (QcComplaintHdr hdr : complaints) {

			ComplaintWorkFlowDetail wf = complaintWorkFlowDetailRepo
					.findByShowStatusIdAndProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNo(
							hdr.getComplaintStatusId(), hdr.getInvoiceHdr().getProductCategoryId(), workFlowId);

			if (wf == null || wf.getCommentAlertDurationInHours() == null)
				continue;

			// Check if comment already entered
			boolean commentExists = qcComplaintDetailRepo.existsByComplaintEntryIdAndComplaintWorkFlowDetId(hdr.getId(),
					wf.getId());

			if (commentExists)
				continue;

			LocalDateTime alertTime = hdr.getCreatedOn().plusHours(wf.getCommentAlertDurationInHours());

			LocalDateTime now = LocalDateTime.now();

			if (now.isAfter(alertTime)) {

				boolean isAlreadySentToday = hdr.getLastCommentAlertSentOn() != null
						&& hdr.getLastCommentAlertSentOn().toLocalDate().equals(now.toLocalDate());

				if (!isAlreadySentToday) {

					sendToPendingTeam(hdr, wf);

					hdr.setLastCommentAlertSentOn(now);
					complaintEntryRepo.save(hdr);
				}

//				if (hdr.getLastCommentAlertSentOn() == null || Duration.between(hdr.getLastCommentAlertSentOn(), now)
//						.toHours() >= wf.getCommentAlertDurationInHours()) {
//
//					sendToPendingTeam(hdr, wf);
//
//					hdr.setLastCommentAlertSentOn(now);
//					complaintEntryRepo.save(hdr);
//				}
			}

		}
	}

	private <T> List<T> convertToIdList(String ids, Function<String, T> mapper) {

		if (ids == null || ids.trim().isEmpty()) {
			return Collections.emptyList();
		}

		return Arrays.stream(ids.split(",")).map(String::trim).filter(s -> !s.isEmpty()).map(mapper)
				.collect(Collectors.toList());
	}

	private List<String> getRecipients(ComplaintWorkFlowDetail wf) {

		List<String> emails = new ArrayList<>();

		if ("ROLE_WISE".equalsIgnoreCase(wf.getWorkFlowType())) { // ROLE_WISE
			List<Integer> roleIds = convertToIdList(wf.getRoleId(), Integer::valueOf);

			if (!roleIds.isEmpty()) {
				emails = userRepo.findEmailsByRoleIds(roleIds);
			}

		} else {

			List<Integer> userIds = convertToIdList(wf.getUserId(), Integer::valueOf);

			if (!userIds.isEmpty()) {
				emails = userRepo.findEmailsByUserIds(userIds);
			}

		}

		return emails.stream().distinct().collect(Collectors.toList());

	}

	private void sendToPendingTeam(QcComplaintHdr hdr, ComplaintWorkFlowDetail wf) {

		List<String> recipients = getRecipients(wf);

		if (recipients == null || recipients.isEmpty()) {
			return;
		}

		try {

			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message);

			helper.setFrom(sender, "Sripathi");
			helper.setTo(recipients.toArray(new String[0]));
			helper.setSubject("Pending Complaint - " + hdr.getComplaintId());

			String body = buildEmailBody(hdr, wf);

			helper.setText(body, true); // true = HTML email

			mailSender.send(message);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private String buildEmailBody(QcComplaintHdr complaint, ComplaintWorkFlowDetail wf) {

		StringBuilder sb = new StringBuilder();

		sb.append("<html><body>");
		sb.append("<h3>Pending Complaint Notification</h3>");
		sb.append("<table border='1' cellpadding='5' cellspacing='0'>");

		sb.append("<tr><td><b>Complaint ID</b></td><td>").append(complaint.getComplaintId()).append("</td></tr>");

		sb.append("<tr><td><b>Complaint Date</b></td><td>").append(complaint.getComplaintDate()).append("</td></tr>");

		sb.append("<tr><td><b>Invoice No</b></td><td>").append(complaint.getInvoiceHdr().getInvoiceNo())
				.append("</td></tr>");

		sb.append("<tr><td><b>Product</b></td><td>")
				.append(complaint.getProduct() != null ? complaint.getProduct().getQuality() : "").append("</td></tr>");

		sb.append("<tr><td><b>Quantity (MT)</b></td><td>").append(complaint.getQuantity()).append("</td></tr>");

		String cleanText = Jsoup.parse(complaint.getComplaintDescription()).text();

		sb.append("<tr><td><b>Description</b></td><td>").append(cleanText).append("</td></tr>");

		sb.append("</table>");

		sb.append("<br/>Please provide your comments at the earliest.");
		sb.append("<br/><br/>Regards,<br/>");
		sb.append(wf.getCommentTeam());

		sb.append("</body></html>");

		return sb.toString();
	}

	public List<LoadOptionsDto> getNatureOfComplaints() {
		return natureOfComplaintRepo.findAll().stream()
				.map(item -> new LoadOptionsDto(item.getId(), item.getNatureOfComplaint()))
				.collect(Collectors.toList());
	}

	@Transactional
	public QcComplaintHdr createComplaintEntry(QcComplaintHdr complaint) {

		try {
			if (complaint.getInvoiceId() == null) {
				throw new IllegalArgumentException("invoiceId is required");
			}
			if (complaint.getInvoiceItemId() == null) {
				throw new IllegalArgumentException("invoiceItemId is required");
			}
			if (complaint.getNatureOfComplaintId() == null) {
				throw new IllegalArgumentException("natureOfComplaintId is required");
			}
			if (complaint.getComplaintStatusId() == null) {
				throw new IllegalArgumentException("complaintStatusId is required");
			}

			InvoiceHdr invoiceHdr = invoiceHdrRepo.findById(complaint.getInvoiceId())
					.orElseThrow(() -> new IllegalArgumentException("Invoice Id Not Found"));

			if (complaint.getNatureOfComplaintId() == 0) {
				NatureOfComplaint nature = new NatureOfComplaint();
				nature.setNatureOfComplaint(complaint.getNewNatureOfComplaint());
				natureOfComplaintRepo.save(nature);
				complaint.setNatureOfComplaintId(nature.getId());
			}

//			InvoiceDetail invDet = invoiceDetailsRepo.findById(complaint.getInvoiceItemId())
//					.orElseThrow(() -> new IllegalArgumentException("Invoice Item Id Not Found"));
//			invDet.setComplaintRaised("Yes");
//			invoiceDetailsRepo.save(invDet);

			String complaintNo = orderSequenceService.getNextComplaintNo(LocalDate.now());
			complaint.setComplaintId(complaintNo);
			complaint.setUnit(invoiceHdr.getUnit());
			complaint.setInvoiceNo(invoiceHdr.getInvoiceNo());

			List<QcComplaintDetails> details = complaint.getQcComplaintDetails();
			if (details == null || details.isEmpty()) {
				throw new IllegalArgumentException("At least one invoice item is required");
			}
			complaint = complaintEntryRepo.save(complaint);
			QcComplaintHdr entry = complaintEntryRepo.findById(complaint.getId())
					.orElseThrow(() -> new IllegalArgumentException("Complaint Id Not Found"));

			BigDecimal totalClaimVal = BigDecimal.ZERO;
			BigDecimal totalConsumedQty = BigDecimal.ZERO;

			BigDecimal totalComplaintQty = BigDecimal.ZERO;

			for (QcComplaintDetails detail : details) {
				if (detail.getInvoiceItemId() == null) {
					throw new IllegalArgumentException("invoiceItemId is required for each detail");
				}
				InvoiceDetail invDet = invoiceDetailsRepo.findById(detail.getInvoiceItemId()).orElseThrow(
						() -> new IllegalArgumentException("Invoice Item Not Found: " + detail.getInvoiceItemId()));
				BigDecimal suppliedQty = invDet.getQuantity() != null ? invDet.getQuantity() : BigDecimal.ZERO;
				BigDecimal consumed = detail.getConsumedQty() != null ? detail.getConsumedQty() : BigDecimal.ZERO;
				BigDecimal complaintQty = detail.getComplaintQty() != null ? detail.getComplaintQty() : BigDecimal.ZERO;

				if (consumed.add(complaintQty).compareTo(suppliedQty) > 0) {
					throw new IllegalArgumentException("Consumed Qty (" + consumed + ") + Complaint Qty ("
							+ complaintQty + ") cannot be greater than Supplied Qty (" + suppliedQty + ") for item ID: "
							+ detail.getInvoiceItemId());
				}

				totalConsumedQty = totalConsumedQty.add(consumed);
				totalComplaintQty = totalComplaintQty.add(complaintQty);
				invDet.setComplaintRaised("Yes");
				invoiceDetailsRepo.save(invDet);
				detail.setComplaintEntryId(entry.getId());
				detail.setComplaintQty(complaint.getComplaintQty());

				detail.setInvoiceItemId(detail.getInvoiceItemId());
				detail.setComplaintQty(detail.getComplaintQty());
				detail.setConsumedQty(detail.getConsumedQty());
				detail.setCustomerClaimVal(detail.getCustomerClaimVal());
				detail.setCreditNoteAmount(detail.getCreditNoteAmount() != null ? detail.getCreditNoteAmount()
						: detail.getCustomerClaimVal());
				detail.setComment(detail.getComment());
				detail.setCommentedBy(detail.getCommentedBy());
				detail.setProcessType(detail.getProcessType());
				detail.setProcessTypeId(detail.getProcessTypeId());
				detail.setUnit(detail.getUnit());
				detail.setCreditNote(detail.getCreditNote());

				if (detail.getCustomerClaimVal() != null) {
					totalClaimVal = totalClaimVal.add(detail.getCustomerClaimVal());
				}

				qcComplaintDetailRepo.save(detail);
			}
			entry.setTotalClaimVal(totalClaimVal);
			entry.setConsumedQty(totalConsumedQty);
			entry.setComplaintQty(totalComplaintQty);
			entry.setQcComplaintDetails(details);
			entry.setCeoApproved("No");
			if (entry.getTotalClaimVal() != null && entry.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0) {
				entry.setCeoApproveNeed("Yes");
			} else {
				entry.setCeoApproveNeed("No");
			}
			entry = complaintEntryRepo.save(entry);
			String apporoval = "InvoiceComplaint";

			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
			if (approvalProcess.isPresent()) {

				int i = 0;
				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId(entry.getId());
					approvalHistory.setAuthorityId(0);
					approvalHistory.setShowApproval(0);
					approvalHistory.setIsApproved(1);
					approvalHistory.setApprovedBy(entry.getCreatedBy());

					approvalsHisRepo.save(approvalHistory);
				}
				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
				Collections.sort(authorities);
				for (ApprovalAuthorities authority : authorities) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId(entry.getId());
					approvalHistory.setAuthorityId(authority.getAuthorityId());
					if ("Parallel".equals(approvalProcess.get().getApprovalType())) {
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
			return entry;
		} catch (

		Exception e) {
			e.printStackTrace(); // ?? THIS WILL SHOW THE REAL LINE
			System.out.println("Exception type = " + e.getClass().getName());
			throw e;
		}
	}

	public QcComplaintHdr updateComplaintEntry(QcComplaintHdr complaint) {
		try {
			// 1. Fetch existing complaint
			QcComplaintHdr existingComplaint = complaintEntryRepo.findById(complaint.getId())
					.orElseThrow(() -> new IllegalArgumentException("Complaint Id Not Found"));

			// 2. Handle invoice item change
			Long oldInvoiceItemId = existingComplaint.getInvoiceItemId();
			Long newInvoiceItemId = complaint.getInvoiceItemId();

			if (!Objects.equals(oldInvoiceItemId, newInvoiceItemId)) {

				// 2.a Reset old invoice item
				if (oldInvoiceItemId != null) {
					InvoiceDetail oldItem = invoiceDetailsRepo.findById(oldInvoiceItemId)
							.orElseThrow(() -> new IllegalArgumentException("Old Invoice Item Not Found"));
					oldItem.setComplaintRaised("No");
					invoiceDetailsRepo.save(oldItem);
				}

				// 2.b Mark new invoice item
				InvoiceDetail newItem = invoiceDetailsRepo.findById(newInvoiceItemId)
						.orElseThrow(() -> new IllegalArgumentException("New Invoice Item Not Found"));
				newItem.setComplaintRaised("Yes");
				invoiceDetailsRepo.save(newItem);

				// 2.c Update complaint reference
				existingComplaint.setInvoiceItemId(newInvoiceItemId);
				existingComplaint.setOrderId(newItem.getOrderId());
				existingComplaint.setRowId(newItem.getRowId());
				existingComplaint.setOrderDate(newItem.getOrderDate());
				existingComplaint.setProductQuality(newItem.getProductQuality());
				existingComplaint.setGsm(newItem.getGsm());
				existingComplaint.setSizeA(newItem.getSizeA());
				existingComplaint.setSizeB(newItem.getSizeB());
				existingComplaint.setSizeA1(newItem.getSizeA1());
				existingComplaint.setSizeB1(newItem.getSizeB1());
				existingComplaint.setModeOfPacking(newItem.getModeOfPacking());
				existingComplaint.setQuantity(newItem.getQuantity());
				existingComplaint.setPckType(newItem.getPckType());
				existingComplaint.setStdPrice(newItem.getStdPrice());
				existingComplaint.setNewPrice(newItem.getNewPrice());
				existingComplaint.setDealerDiscount(newItem.getDealerDiscount());
				existingComplaint.setAddDiscount(newItem.getAddDiscount());
				existingComplaint.setGst(newItem.getGst());
				existingComplaint.setProductId(newItem.getProductId());
				existingComplaint.setNetAmt(newItem.getNetAmt());
				existingComplaint.setTotalAmt(newItem.getTotalAmt());
				existingComplaint.setAdditionalNoOfReams(newItem.getAdditionalNoOfReams());
				existingComplaint.setCgst(newItem.getCgst());
				existingComplaint.setSgst(newItem.getSgst());
				existingComplaint.setIgst(newItem.getIgst());
				existingComplaint.setNoOfreels(newItem.getNoOfreels());
				existingComplaint.setReelWeight(newItem.getReelWeight());
				existingComplaint.setNoOfReams(newItem.getNoOfReams());
				existingComplaint.setReamWeight(newItem.getReamWeight());
				existingComplaint.setNoOfBundles(newItem.getNoOfBundles());
				existingComplaint.setInvoicedQty(newItem.getInvoicedQty());
				existingComplaint.setBalanceQty(newItem.getBalanceQty());
				existingComplaint.setBundleWeight(newItem.getBundleWeight());
				existingComplaint.setLoadedWeight(newItem.getLoadedWeight());
				existingComplaint.setSalesLedger(newItem.getSalesLedger());
				existingComplaint.setStockItem(newItem.getStockItem());
				existingComplaint.setGodown(newItem.getGodown());
				existingComplaint.setBatchName(newItem.getBatchName());
				existingComplaint.setRate(newItem.getRate());
				existingComplaint.setTcs(newItem.getTcs());
				existingComplaint.setRo(newItem.getRo());
				existingComplaint.setLedgerName(newItem.getLedgerName());
				existingComplaint.setLedgerAmount(newItem.getLedgerAmount());
				existingComplaint.setNarration(newItem.getNarration());
				existingComplaint.setLotNo(newItem.getLotNo());
				existingComplaint.setUom(newItem.getUom());
				existingComplaint.setHsncode(newItem.getHsncode());
			}
			existingComplaint.setComplaintQty(complaint.getComplaintQty());
			existingComplaint.setConsumedQty(complaint.getConsumedQty());
			existingComplaint.setCustomerClaimVal(complaint.getCustomerClaimVal());

			// 3. Handle Nature of Complaint
			if (complaint.getNatureOfComplaintId() == 0
					&& !complaint.getNewNatureOfComplaint().equals(existingComplaint.getNewNatureOfComplaint())) {
				NatureOfComplaint nature = new NatureOfComplaint();
				nature.setNatureOfComplaint(complaint.getNewNatureOfComplaint());
				nature = natureOfComplaintRepo.save(nature);

			}
			existingComplaint.setNatureOfComplaintId(complaint.getNatureOfComplaintId());

			// 4. Update other editable fields
			existingComplaint.setComplaintDescription(complaint.getComplaintDescription());
			existingComplaint.setNewNatureOfComplaint(complaint.getNewNatureOfComplaint());
			existingComplaint.setCustomerVisit(complaint.getCustomerVisit());

			return complaintEntryRepo.save(existingComplaint);

		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	public List<QcComplaintHdr> loadComplaints(@RequestBody QcComplaintHdr hdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> userOpt = userRepo.findByUserName(userName);
		Users User = userOpt.get();
		if (hdr.getUserType() != null && !hdr.getUserType().trim().isEmpty()
				&& "ClientUser".equalsIgnoreCase(hdr.getUserType())) {
			String customerName = SecurityUtils.getCurrentUser().getUsername();
			ClientUsers clientUser = clientUserRepository.findByUserName(customerName)
					.orElseThrow(() -> new IllegalArgumentException("User Not Found"));
			return complaintEntryRepo.findByInvoiceHdr_DealerDirectCustomer(clientUser.getCustomerId());
//			return complaintEntryRepo.findByCreatedBy(clientUser.getUserId());
		} else if (userOpt.isPresent() && userOpt.get().getRoleId() != 1) {
			List<String> units = Stream.of(userOpt.get().getMachineName().split(",")).map(String::trim)
					.collect(Collectors.toList());
			return complaintEntryRepo.findByInvoiceHdr_UnitIn(units);
		} else if (hdr.getUserType() != null && !hdr.getUserType().trim().isEmpty()
				&& "Internal".equalsIgnoreCase(hdr.getUserType())) {
			int roleId = userOpt.get().getRoleId();
			int userId = User.getUserId();
			List<Long> statusIdsByRole = qCComplaintStatusRepo.findStatusIdsByRoleId(roleId);
			List<Long> statusIdsByUser = qCComplaintStatusRepo.findStatusIdsByUserId(userId);
			boolean existsUser = statusIdsByUser.contains((long) userId);
			List<QcComplaintHdr> complaints;
			if (existsUser) {
				complaints = complaintEntryRepo.findByComplaintStatusIdIn(statusIdsByUser);
			} else {
				complaints = complaintEntryRepo.findByComplaintStatusIdIn(statusIdsByRole);

			}
			return complaints;
		}

		return complaintEntryRepo.findAll();
	}

	public QcComplaintHdr updateComplaintHdr(QcComplaintHdr complaint) {
		try {
			// 1. Fetch existing complaint
			QcComplaintHdr existingComplaint = complaintEntryRepo.findById(complaint.getId())
					.orElseThrow(() -> new IllegalArgumentException("Complaint Id Not Found"));

			if (complaint.getNatureOfComplaintId() == 0
					&& !complaint.getNewNatureOfComplaint().equals(existingComplaint.getNewNatureOfComplaint())) {
				NatureOfComplaint nature = new NatureOfComplaint();
				nature.setNatureOfComplaint(complaint.getNewNatureOfComplaint());
				nature = natureOfComplaintRepo.save(nature);
			}
			existingComplaint.setNatureOfComplaintId(complaint.getNatureOfComplaintId());

			// 4. Update other editable fields
			existingComplaint.setComplaintDescription(complaint.getComplaintDescription());
			existingComplaint.setNewNatureOfComplaint(complaint.getNewNatureOfComplaint());
			existingComplaint.setCustomerVisit(complaint.getCustomerVisit());

			return complaintEntryRepo.save(existingComplaint);

		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	public ComplaintWorkFlowDetail getWorkflowDet(int departmentId, Long productCategoryId, int userId, int roleId,
			Long workFlowId, Long currentStatus) {
		System.out.println("=====dept" + departmentId + "productCategoryId" + productCategoryId + "userId" + userId
				+ "roleId" + roleId + "workFlowId" + workFlowId);
//		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
//				.findByProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNoAsc(productCategoryId, workFlowId);

		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
				.findByProductCategoryIdAndWorkFlowIdAndShowStatusIdAndActiveTrueOrderBySequenceNoAsc(productCategoryId,
						workFlowId, currentStatus);
		String deptStr = String.valueOf(departmentId);
		String roleStr = String.valueOf(roleId);
		String userStr = String.valueOf(userId);

		System.out.println("Compliant Work Det Size : " + workflows.size());
		for (ComplaintWorkFlowDetail wf : workflows) {

			// 1?? Department must match
			boolean departmentMatch = containsId(wf.getDepartmentId(), deptStr);

			if (!departmentMatch)
				continue;

			// 2?? If Role wise ? check roleId
			if ("ROLE_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {

				if (containsId(wf.getRoleId(), roleStr)) {
					return wf;
				}
			}

			// 3?? If User wise ? check userId
			if ("USER_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {

				if (containsId(wf.getUserId(), userStr)) {
					return wf;
				}
			}
		}

		throw new RuntimeException("Workflow not configured for given criteria");
	}

	public ComplaintWorkFlowDetail getWorkflowDetNew(int userId, int roleId, Long workFlowId, Long currentStatus) {
		System.out.println(
				"=====dept" + "productCategoryId" + "userId" + userId + "roleId" + roleId + "workFlowId" + workFlowId);
//		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
//				.findByProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNoAsc(productCategoryId, workFlowId);

		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
				.findByWorkFlowIdAndShowStatusIdAndActiveTrueOrderBySequenceNoAsc(workFlowId, currentStatus);
//		String deptStr = String.valueOf(departmentId);
		String roleStr = String.valueOf(roleId);
		String userStr = String.valueOf(userId);

		System.out.println("Compliant Work Det Size : " + workflows.size());
		for (ComplaintWorkFlowDetail wf : workflows) {

			// 2?? If Role wise ? check roleId
			if ("ROLE_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {

				if (containsId(wf.getRoleId(), roleStr)) {
					return wf;
				}
			}

			// 3?? If User wise ? check userId
			if ("USER_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {

				if (containsId(wf.getUserId(), userStr)) {
					return wf;
				}
			}
		}

		throw new RuntimeException("Workflow not configured for given criteria");
	}

	private boolean containsId(String dbValue, String valueToCheck) {

		if (dbValue == null || dbValue.isEmpty()) {
			return false;
		}

		return Arrays.stream(dbValue.split(",")).map(String::trim).anyMatch(id -> id.equals(valueToCheck));
	}

	@Transactional
	public QcComplaintHdr setComments(QcComplaintHdr complaint) {

		Long workFlowId = Long.valueOf(1);
		String userName = SecurityUtils.getCurrentUser().getUsername();
		try {

			Users user = userRepo.findByUserName(userName)
					.orElseThrow(() -> new IllegalArgumentException("UserName Not Found"));
			// 1. Fetch existing complaint
			QcComplaintHdr existingComplaint = complaintEntryRepo.findById(complaint.getId())
					.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
			Long currentStatus = existingComplaint.getComplaintStatusId();

//
//			ComplaintWorkFlowDetail workFlowDet = getWorkflowDet(user.getDepartmentId(),
//					existingComplaint.getInvoiceHdr().getProductCategoryId(), user.getUserId(), user.getRoleId(),
//					workFlowId);
//			ComplaintWorkFlowDetail workFlowDet = getWorkflowDet(user.getDepartmentId(),
//					existingComplaint.getInvoiceHdr().getProductCategoryId(), user.getUserId(), user.getRoleId(),
//					workFlowId, currentStatus);

			ComplaintWorkFlowDetail workFlowDet = getWorkflowDetNew(user.getUserId(), user.getRoleId(), workFlowId,
					currentStatus);
			existingComplaint.setDepartmentId(String.valueOf(workFlowDet.getId()));
			existingComplaint.setDepartmentName(workFlowDet.getCommentTeam());
			List<QcComplaintDetails> qcList = qcComplaintDetailRepo.findByComplaintEntryId(existingComplaint.getId());

			BigDecimal newTotalClaim = BigDecimal.ZERO;
			for (QcComplaintDetails d : qcList) {
				if (d.getInvoiceItemId() != null && d.getCustomerClaimVal() != null) {
					newTotalClaim = newTotalClaim.add(d.getCustomerClaimVal());
				}
			}
//			if (qcList == null || qcList.size() == 0) {
////				existingComplaint.setDepartmentId(complaint.getProcessTypeId().toString());
//			}
//			if ("No".equalsIgnoreCase(complaint.getShowInitialClose())
//					&& "Yes".equalsIgnoreCase(complaint.getInitialCancell())) {
//				existingComplaint.setComplaintStatusId(120l);
//
//			} else if ("Yes".equalsIgnoreCase(complaint.getShowInitialClose())
//					&& "No".equalsIgnoreCase(complaint.getInitialCancell())) {
//				existingComplaint.setComplaintStatusId(110l);
//			} else

//			{
//				if (existingComplaint.getComplaintStatusId() == 1l) {
//					existingComplaint.setComplaintStatusId(existingComplaint.getComplaintStatusId() + 2);
//				} else {
//				existingComplaint.setComplaintStatusId(existingComplaint.getComplaintStatusId() + 1);
//
//				}
//			}

//			if (existingComplaint.getComplaintStatusId() == 30) {
//				existingComplaint.setDepartmentName(workFlowDet.getStatus());
//			}

			String commentTeam = workFlowDet.getCommentTeam();
//			Long nextStatus = existingComplaint.getComplaintStatusId() + 1;
			Long nextStatus = existingComplaint.getComplaintStatusId() + 1;

//			if (currentStatus == 8L && workFlowDet.getShowStatusId() == 8L
//					&& Arrays.asList(7L, 8L, 9L).contains(workFlowDet.getId())) {
//
//				nextStatus = 12L;
//			}
			
			if (currentStatus == 8L) {

			    if (newTotalClaim.compareTo(new BigDecimal("500000")) > 0) {
			        nextStatus = 11L;
			    } else if (workFlowDet.getShowStatusId() == 8L
			            && Arrays.asList(7L, 8L, 9L).contains(workFlowDet.getId())) {
			        nextStatus = 12L;
			    }

			} else if (currentStatus == 11L) {

				existingComplaint.setCeoApproved("Yes");
				nextStatus = 12L;
			}

			existingComplaint.setTotalClaimVal(newTotalClaim);

			existingComplaint.setCeoApproveNeed(newTotalClaim.compareTo(new BigDecimal("500000")) > 0 ? "Yes" : "No");
			if (nextStatus == 12L && existingComplaint.getTotalClaimVal() != null
					&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
					&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
					&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {

				throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved.");
			}
//			if (currentStatus == 4L && complaint.getProcessTypeId() != null) {
//				existingComplaint.setDepartmentId(String.valueOf(complaint.getProcessTypeId()));
//
////				existingComplaint.setDepartmentId(
////						String.valueOf(existingComplaint.getInvoiceHdr().getDealers().getUser().getDepartmentId()));
//			}

			existingComplaint.setComplaintStatusId(nextStatus);

			QcComplaintDetails complaintDet = new QcComplaintDetails();
			complaintDet.setComplaintEntryId(existingComplaint.getId());
			complaintDet.setComplaintWorkFlowDetId(workFlowDet.getId());
			complaintDet.setComment(complaint.getComment());
			complaintDet.setCommentedBy(userName);
//			complaintDet.setProcessType(complaint.getProcessType());
			complaintDet.setProcessType(commentTeam);
			complaintDet.setProcessTypeId(complaint.getProcessTypeId());
			complaintDet.setUnit(complaint.getUnit());
			complaintDet.setCreditNote(complaint.getCreditNote());
			complaintDet.setCreditNoteAmount(complaint.getCreditNoteAmount());
			complaintDet = qcComplaintDetailRepo.save(complaintDet);

			existingComplaint = complaintEntryRepo.save(existingComplaint);
			existingComplaint.setComment(complaintDet.getComment());
			complaintEntryRepo.save(existingComplaint);
			return existingComplaint;

		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	public List<QcComplaintDetails> getAllCommentsByComplaintId(Long complaintEntryId) {
//		return qcComplaintDetailRepo.findByComplaintEntryId(complaintEntryId);

		return qcComplaintDetailRepo.findByComplaintEntryIdAndComplaintWorkFlowDetIdIsNotNull(complaintEntryId);
	}

	public List<LoadOptionsDto> getComplaintStatus() {
		return qCComplaintStatusRepo.findAll().stream()
				.map(item -> new LoadOptionsDto(item.getId(), item.getComplaintStatus())).collect(Collectors.toList());
	}

	public List<QcComplaintHdr> searchComplaints(QcComplaintHdr ord) {

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> userOpt = userRepo.findByUserName(userName);

		if (ord == null)
			return Collections.emptyList();

		List<Specification<QcComplaintHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(QCComplaintHdrSpecification.customer(ord.getCustomer()));
		}
		if (ord.getNatureOfComplaintId() != null && ord.getNatureOfComplaintId() > 0) {
			specs.add(QCComplaintHdrSpecification.natureOfComplaint(ord.getNatureOfComplaintId()));
		}
		if (ord.getProductId() != null && ord.getProductId() > 0) {
			specs.add(QCComplaintHdrSpecification.productId(ord.getProductId()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(QCComplaintHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getComplaintStatusId() != null) {
			specs.add(QCComplaintHdrSpecification.orderStatusId(ord.getComplaintStatusId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(QCComplaintHdrSpecification.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(QCComplaintHdrSpecification.ordTillDate(ord.getToDate()));
		}
		if (userOpt.isPresent() && userOpt.get().getRoleId() != 1) {
			List<String> units = Stream.of(userOpt.get().getMachineName().split(",")).map(String::trim)
					.collect(Collectors.toList());
			specs.add(QCComplaintHdrSpecification.unit(units));
		}

		Specification<QcComplaintHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

//		return complaintEntryRepo.findAll(combinedSpec);
		List<QcComplaintHdr> complaints = complaintEntryRepo.findAll(combinedSpec);

		if (complaints == null || complaints.isEmpty()) {
			return new ArrayList<>();
		}
		for (QcComplaintHdr c : complaints) {
			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(c.getId()).stream()
					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toList());
			c.setQcComplaintDetails(items);
		}
		return complaints;

	}

	public QcComplaintDetails updateComments(QcComplaintDetails det) {

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Long workFlowId = Long.valueOf(10);
		QcComplaintDetails existingDet = qcComplaintDetailRepo.findById(det.getComplaintDetailId())
				.orElseThrow(() -> new IllegalArgumentException("Qc Details Not Found"));

		Users user = userRepo.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("UserName Not Found"));
		// 1. Fetch existing complaint
		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(existingDet.getComplaintEntryId())
				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));

//		ComplaintWorkFlowDetail workFlowDet = getWorkflowDet(user.getDepartmentId(),
//				existingComplaint.getInvoiceHdr().getProductCategoryId(), user.getUserId(), user.getRoleId(),
//				workFlowId);
		ComplaintWorkFlowDetail workFlowDet = getWorkflowDetNew(user.getUserId(), user.getRoleId(), workFlowId,
				existingComplaint.getComplaintStatusId());

		existingComplaint.setComplaintStatusId(existingComplaint.getComplaintStatusId());
		existingComplaint.setDepartmentName(workFlowDet.getCommentTeam());

		existingComplaint.setDepartmentId(String.valueOf(workFlowDet.getId()));
//		if (existingComplaint.getComplaintStatusId() == 30) {
//			existingComplaint.setDepartmentName(workFlowDet.getStatus());
//		}
		existingDet.setComment(det.getComment());
		existingDet.setCreditNote(det.getCreditNote());
		existingDet.setCreditNoteAmount(det.getCreditNoteAmount());
		existingDet.setProcessType(det.getProcessType());
		existingDet.setProcessTypeId(det.getProcessTypeId());
		existingDet.setUnit(det.getUnit());
//		if (det.getProcessTypeId() != null && det.getProcessTypeId() > 0) {
//			existingComplaint.setDepartmentId(det.getProcessTypeId().toString());

		List<QcComplaintDetails> qcList = qcComplaintDetailRepo.findByComplaintEntryId(existingComplaint.getId());
		BigDecimal newTotalClaim = BigDecimal.ZERO;
		for (QcComplaintDetails d : qcList) {
			if (d.getInvoiceItemId() != null && d.getCustomerClaimVal() != null) {
				newTotalClaim = newTotalClaim.add(d.getCustomerClaimVal());
			}
		}
		existingComplaint.setTotalClaimVal(newTotalClaim);
		existingComplaint.setCeoApproveNeed(newTotalClaim.compareTo(new BigDecimal("500000")) > 0 ? "Yes" : "No");

		complaintEntryRepo.save(existingComplaint);
//		}
		return qcComplaintDetailRepo.save(existingDet);
	}

	public List<QcComplaintHdr> loadComplaintsByUser(QcComplaintHdr hdr) {
//7=final MT
//		if (hdr.getComplaintStatusId() == 7) {
//			return loadComplaintsByMarketingPerson(7L);
//		}
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users user = userRepo.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found"));

		String departmentId = String.valueOf(user.getDepartmentId());

//		if (user.getRoleId() == 1) {
//
//			List<Long> complaintStatusIds = Arrays.asList(10L, 20L, 30L, 40L, 50L);
//
//			return complaintEntryRepo.findByComplaintStatusIdIn(complaintStatusIds);
//
////			Set<String> depSet = userDepartMapRepository.findByUserId(user.getUserId()).stream()
////					.map(UserDeptMap::getDepartmentId).map(String::valueOf).collect(Collectors.toSet());
////
////			depSet.add(departmentId); // include current department
////
////			departmentId = String.join(",", depSet);
//
//		}
		String userId = String.valueOf(user.getUserId());
		String roleId = String.valueOf(user.getRoleId());
		String unit = user.getMachineName();

		System.out.println("Department :=========================== " + departmentId);
		System.out.println("userId : ====================" + userId);
		System.out.println("roleId : ==============" + roleId);
		System.out.println("unit : ========================" + unit);

//		return complaintEntryRepo.findAllowedComplaints(userId, roleId, unit);
		List<QcComplaintHdr> complaints = complaintEntryRepo.findAllowedComplaints(userId, roleId, unit);

//		for (QcComplaintHdr complaint : complaints) {
//			List<QcComplaintDetails> details = qcComplaintDetailRepo.findByComplaintEntryIdAndComplaintWorkFlowDetIdIsNotNull(complaint.getId());
//
//			complaint.setQcComplaintDetails(details);
//		}
		for (QcComplaintHdr complaint : complaints) {
			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(complaint.getId()).stream()
					.filter(d -> d.getInvoiceItemId() != null) // items only will show not the commensts
					.collect(Collectors.toList());
			complaint.setQcComplaintDetails(items);
		}

		return complaints;
	}

	public List<QcComplaintHdr> searchComplaintsByUser(QcComplaintHdr ord) {
		if (ord == null)
			return Collections.emptyList();

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users user = userRepo.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found"));

		String departmentId = String.valueOf(user.getDepartmentId());
		String userId = String.valueOf(user.getUserId());
		String roleId = String.valueOf(user.getRoleId());

		List<Specification<QcComplaintHdr>> specs = new ArrayList<>();

		specs.add(QCComplaintHdrSpecification.workflowAccess(departmentId, userId, roleId));

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(QCComplaintHdrSpecification.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(QCComplaintHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getComplaintStatusId() != null) {
			specs.add(QCComplaintHdrSpecification.orderStatusId(ord.getComplaintStatusId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(QCComplaintHdrSpecification.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(QCComplaintHdrSpecification.ordTillDate(ord.getToDate()));
		}

		Specification<QcComplaintHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

//		return complaintEntryRepo.findAll(combinedSpec);
		List<QcComplaintHdr> complaints = complaintEntryRepo.findAll(combinedSpec);

		if (complaints == null || complaints.isEmpty()) {
			return new ArrayList<>();
		}
		for (QcComplaintHdr c : complaints) {
			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(c.getId()).stream()
					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toList());
			c.setQcComplaintDetails(items);
		}
		return complaints;

	}

	private boolean isNumeric(String str) {
		try {
			Long.parseLong(str);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

//	public ArrayList<LoadOptionsDto> loadProcessType() {
//		return new ArrayList<LoadOptionsDto>(complaintWorkFlowDetailRepo.findByShowStatusId(4l).stream()
//				.filter(item -> isNumeric(item.getDepartmentId()))
//				.collect(Collectors.toMap(item -> item.getDepartmentId(),
//						item -> new LoadOptionsDto(Long.parseLong(item.getDepartmentId()), item.getCommentTeam()),
//						(existing, replacement) -> existing))
//				.values());
//	}
	public ArrayList<LoadOptionsDto> loadProcessType(Long currentStatus) {
		if (currentStatus == null)
			currentStatus = 4L;

		return new ArrayList<>(complaintWorkFlowDetailRepo.findByShowStatusIdAndActiveTrue(currentStatus + 1).stream()
				.collect(Collectors.toMap(item -> item.getCommentTeam(),
						item -> new LoadOptionsDto(item.getId(), item.getCommentTeam()),
						(existing, replacement) -> existing, LinkedHashMap::new))
				.values());
	}

	public QcComplaintHdr updateStatus(QcComplaintHdr hdr) {
		System.out.println("=====hdr" + hdr);
		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found :" + hdr.getId()));
		Long newStatus = existingComplaint.getComplaintStatusId() + 1;
		if (newStatus == 12 && existingComplaint.getTotalClaimVal() != null
				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {

			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
		}
		existingComplaint.setComplaintStatusId(newStatus);
		existingComplaint = complaintEntryRepo.save(existingComplaint);

		Optional<QcComplaintStatusMaster> status = qCComplaintStatusRepo.findById(hdr.getComplaintStatusId() + 1);

		if (status.isPresent())
			existingComplaint.setComplaintStatusMaster(status.get());
		return existingComplaint;
	}

	public QcComplaintHdr cancelComplaint(QcComplaintHdr hdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
		existingComplaint.setCancelledBy(userName);
		existingComplaint.setCancelledOn(LocalDateTime.now());
		Long status = 200L;
		if ("ClientUser".equalsIgnoreCase(hdr.getUserType())) {
			status = 100l;
		}
		existingComplaint.setComplaintStatusId(status);
		existingComplaint.setCancelledRemarks(hdr.getCancelledRemarks());
		return complaintEntryRepo.save(existingComplaint);
	}

	public List<QcComplaintHdr> loadComplaintsByMarketingPerson() {
//		if (status == null) {
//			status = 3L;
//		}
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Users user = userRepo.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found"));

		// Get mapped customer IDs
		Set<Long> uniqueCustomerId = salesExeCustMappingRepo.findByUserId(user.getUserId()).stream()
				.map(item -> item.getCustomerId()).collect(Collectors.toSet());

		if (uniqueCustomerId.isEmpty()) {
			return Collections.emptyList();
		}

		// ? Split comma-separated units (PM 2,PM 4)
		Set<String> units = Arrays.stream(user.getMachineName().split(",")).map(String::trim)
				.collect(Collectors.toSet());
		Set<Long> status = new HashSet<>(Arrays.asList(3L, 7L));
		List<QcComplaintHdr> complaints = complaintEntryRepo.findMarketingComplaints(uniqueCustomerId, units, status);
		for (QcComplaintHdr c : complaints) {
			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(c.getId()).stream()
					.filter(d -> d.getInvoiceItemId() != null) // items only, no comments
					.collect(Collectors.toList());
			c.setQcComplaintDetails(items);
		}
		return complaints;
	}

	public QcComplaintHdr updateStatusAck(QcComplaintHdr hdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
//		existingComplaint.setComplaintStatusId(hdr.getComplaintStatusId());
		Long newStatus = existingComplaint.getComplaintStatusId() + 1;
		if (newStatus == 12 && existingComplaint.getTotalClaimVal() != null
				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {

			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
		}
		existingComplaint.setComplaintStatusId(newStatus);
		existingComplaint.setAcknowledgedBy(userName);
		existingComplaint.setAcknowledgedOn(LocalDateTime.now());
		existingComplaint = complaintEntryRepo.save(existingComplaint);

		Optional<QcComplaintStatusMaster> status = qCComplaintStatusRepo.findById(hdr.getComplaintStatusId());
		if (status.isPresent())
			existingComplaint.setComplaintStatusMaster(status.get());
		return existingComplaint;
	}

	public QcComplaintHdr approveComplaint(QcComplaintHdr hdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
		existingComplaint.setApprovedBy(userName);
		existingComplaint.setApprovedOn(LocalDateTime.now());
		existingComplaint.setApprovalRemarks(hdr.getCancelledRemarks());
//		existingComplaint.setComplaintStatusId(hdr.getComplaintStatusId());
		Long newStatus = 12L;
		if (existingComplaint.getTotalClaimVal() != null
				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {

			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
		}
		existingComplaint.setComplaintStatusId(newStatus);
		return complaintEntryRepo.save(existingComplaint);
	}

	public QcComplaintHdr modifyStatus(QcComplaintHdr hdr) {
		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
//		existingComplaint.setComplaintStatusId(hdr.getComplaintStatusId());
		Long newStatus = hdr.getComplaintStatusId() + 1;
		if (newStatus == 12 && existingComplaint.getTotalClaimVal() != null
				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {

			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
		}
		existingComplaint.setResendReason(hdr.getResendReason());
		return complaintEntryRepo.save(existingComplaint);
	}

}

//package com.rytways.service;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashSet;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Objects;
//import java.util.Optional;
//import java.util.Set;
//import java.util.function.Function;
//import java.util.stream.Collectors;
//import java.util.stream.Stream;
//
//import javax.mail.internet.MimeMessage;
//
//import org.jsoup.Jsoup;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.MimeMessageHelper;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.bind.annotation.RequestBody;
//
//import com.rytways.Categories.ActiveStatus;
//import com.rytways.dto.LoadOptionsDto;
//import com.rytways.model.ApprovalAuthorities;
//import com.rytways.model.ApprovalProcess;
//import com.rytways.model.ApprovalsHistory;
//import com.rytways.model.ClientUsers;
//import com.rytways.model.ComplaintWorkFlowDetail;
//import com.rytways.model.CustomerMaster;
//import com.rytways.model.InvoiceDetail;
//import com.rytways.model.InvoiceHdr;
//import com.rytways.model.NatureOfComplaint;
//import com.rytways.model.QcComplaintDetails;
//import com.rytways.model.QcComplaintHdr;
//import com.rytways.model.QcComplaintStatusMaster;
//import com.rytways.model.Users;
//import com.rytways.repository.ApprovalProcessRepo;
//import com.rytways.repository.ApprovalsHistoryRepo;
//import com.rytways.repository.ClientUserRepository;
//import com.rytways.repository.ComplaintWorkFlowDetailRepo;
//import com.rytways.repository.CustomerRepository;
//import com.rytways.repository.InvoiceDetailsRepo;
//import com.rytways.repository.InvoiceHdrRepo;
//import com.rytways.repository.NatureOfComplaintRepo;
//import com.rytways.repository.QCComplaintStatusRepo;
//import com.rytways.repository.QcComplaintDetailRepo;
//import com.rytways.repository.QcComplaintHdrRepo;
//import com.rytways.repository.SalesExeCustMappingRepo;
//import com.rytways.repository.UserDepartMapRepository;
//import com.rytways.repository.UserRepository;
//import com.rytways.security.SecurityUtils;
//import com.rytways.specifications.QCComplaintHdrSpecification;
//
//@Service
//public class ComplaintEntryService {
//
//	@Autowired
//	private QcComplaintHdrRepo complaintEntryRepo;
//
//	@Autowired
//	private QcComplaintDetailRepo qcComplaintDetailRepo;
//
//	@Autowired
//	private OrderSequenceService orderSequenceService;
//
//	@Autowired
//	private InvoiceHdrRepo invoiceHdrRepo;
//
//	@Autowired
//	private NatureOfComplaintRepo natureOfComplaintRepo;
//
//	@Autowired
//	private InvoiceDetailsRepo invoiceDetailsRepo;
//
//	@Autowired
//	private ComplaintWorkFlowDetailRepo complaintWorkFlowDetailRepo;
//
//	@Autowired
//	private ApprovalProcessRepo approvalRepo;
//
//	@Autowired
//	private ApprovalsHistoryRepo approvalsHisRepo;
//
//	@Autowired
//	private UserRepository userRepo;
//
//	@Autowired
//	private QCComplaintStatusRepo qCComplaintStatusRepo;
//
//	@Autowired
//	private CustomerRepository customerRepository;
//
//	@Autowired
//	private ClientUserRepository clientUserRepository;
//
//	@Value("${spring.mail.username}")
//	private String sender;
//
//	@Autowired
//	private JavaMailSender mailSender;
//
//	@Autowired
//	private SalesExeCustMappingRepo salesExeCustMappingRepo;
//
//	@Autowired
//	private UserDepartMapRepository userDepartMapRepository;
//
////	@Scheduled(cron = "0 0 21 * * *")
//	public void checkPendingComments() {
//
//		List<Long> excluded = Arrays.asList(50L, 60L, 70L, 80L);
//		Long workFlowId = Long.valueOf(10);
//		List<QcComplaintHdr> complaints = complaintEntryRepo.findActiveComplaints(excluded);
//
//		for (QcComplaintHdr hdr : complaints) {
//
//			ComplaintWorkFlowDetail wf = complaintWorkFlowDetailRepo
//					.findByShowStatusIdAndProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNo(
//							hdr.getComplaintStatusId(), hdr.getInvoiceHdr().getProductCategoryId(), workFlowId);
//
//			if (wf == null || wf.getCommentAlertDurationInHours() == null)
//				continue;
//
//			// Check if comment already entered
//			boolean commentExists = qcComplaintDetailRepo.existsByComplaintEntryIdAndComplaintWorkFlowDetId(hdr.getId(),
//					wf.getId());
//
//			if (commentExists)
//				continue;
//
//			LocalDateTime alertTime = hdr.getCreatedOn().plusHours(wf.getCommentAlertDurationInHours());
//
//			LocalDateTime now = LocalDateTime.now();
//
//			if (now.isAfter(alertTime)) {
//
//				boolean isAlreadySentToday = hdr.getLastCommentAlertSentOn() != null
//						&& hdr.getLastCommentAlertSentOn().toLocalDate().equals(now.toLocalDate());
//
//				if (!isAlreadySentToday) {
//
//					sendToPendingTeam(hdr, wf);
//
//					hdr.setLastCommentAlertSentOn(now);
//					complaintEntryRepo.save(hdr);
//				}
//
////				if (hdr.getLastCommentAlertSentOn() == null || Duration.between(hdr.getLastCommentAlertSentOn(), now)
////						.toHours() >= wf.getCommentAlertDurationInHours()) {
////
////					sendToPendingTeam(hdr, wf);
////
////					hdr.setLastCommentAlertSentOn(now);
////					complaintEntryRepo.save(hdr);
////				}
//			}
//
//		}
//	}
//
//	private <T> List<T> convertToIdList(String ids, Function<String, T> mapper) {
//
//		if (ids == null || ids.trim().isEmpty()) {
//			return Collections.emptyList();
//		}
//
//		return Arrays.stream(ids.split(",")).map(String::trim).filter(s -> !s.isEmpty()).map(mapper)
//				.collect(Collectors.toList());
//	}
//
//	private List<String> getRecipients(ComplaintWorkFlowDetail wf) {
//
//		List<String> emails = new ArrayList<>();
//
//		if ("ROLE_WISE".equalsIgnoreCase(wf.getWorkFlowType())) { // ROLE_WISE
//			List<Integer> roleIds = convertToIdList(wf.getRoleId(), Integer::valueOf);
//
//			if (!roleIds.isEmpty()) {
//				emails = userRepo.findEmailsByRoleIds(roleIds);
//			}
//
//		} else {
//
//			List<Integer> userIds = convertToIdList(wf.getUserId(), Integer::valueOf);
//
//			if (!userIds.isEmpty()) {
//				emails = userRepo.findEmailsByUserIds(userIds);
//			}
//
//		}
//
//		return emails.stream().distinct().collect(Collectors.toList());
//
//	}
//
//	private void sendToPendingTeam(QcComplaintHdr hdr, ComplaintWorkFlowDetail wf) {
//
//		List<String> recipients = getRecipients(wf);
//
//		if (recipients == null || recipients.isEmpty()) {
//			return;
//		}
//
//		try {
//
//			MimeMessage message = mailSender.createMimeMessage();
//			MimeMessageHelper helper = new MimeMessageHelper(message);
//
//			helper.setFrom(sender, "Sripathi");
//			helper.setTo(recipients.toArray(new String[0]));
//			helper.setSubject("Pending Complaint - " + hdr.getComplaintId());
//
//			String body = buildEmailBody(hdr, wf);
//
//			helper.setText(body, true); // true = HTML email
//
//			mailSender.send(message);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//
//	private String buildEmailBody(QcComplaintHdr complaint, ComplaintWorkFlowDetail wf) {
//
//		StringBuilder sb = new StringBuilder();
//
//		sb.append("<html><body>");
//		sb.append("<h3>Pending Complaint Notification</h3>");
//		sb.append("<table border='1' cellpadding='5' cellspacing='0'>");
//
//		sb.append("<tr><td><b>Complaint ID</b></td><td>").append(complaint.getComplaintId()).append("</td></tr>");
//
//		sb.append("<tr><td><b>Complaint Date</b></td><td>").append(complaint.getComplaintDate()).append("</td></tr>");
//
//		sb.append("<tr><td><b>Invoice No</b></td><td>").append(complaint.getInvoiceHdr().getInvoiceNo())
//				.append("</td></tr>");
//
//		sb.append("<tr><td><b>Product</b></td><td>")
//				.append(complaint.getProduct() != null ? complaint.getProduct().getQuality() : "").append("</td></tr>");
//
//		sb.append("<tr><td><b>Quantity (MT)</b></td><td>").append(complaint.getQuantity()).append("</td></tr>");
//
//		String cleanText = Jsoup.parse(complaint.getComplaintDescription()).text();
//
//		sb.append("<tr><td><b>Description</b></td><td>").append(cleanText).append("</td></tr>");
//
//		sb.append("</table>");
//
//		sb.append("<br/>Please provide your comments at the earliest.");
//		sb.append("<br/><br/>Regards,<br/>");
//		sb.append(wf.getCommentTeam());
//
//		sb.append("</body></html>");
//
//		return sb.toString();
//	}
//
//	public List<LoadOptionsDto> getNatureOfComplaints() {
//		return natureOfComplaintRepo.findAll().stream()
//				.map(item -> new LoadOptionsDto(item.getId(), item.getNatureOfComplaint()))
//				.collect(Collectors.toList());
//	}
//
//	@Transactional
//	public QcComplaintHdr createComplaintEntry(QcComplaintHdr complaint) {
//
//		try {
//			if (complaint.getInvoiceId() == null) {
//				throw new IllegalArgumentException("invoiceId is required");
//			}
//			if (complaint.getInvoiceItemId() == null) {
//				throw new IllegalArgumentException("invoiceItemId is required");
//			}
//			if (complaint.getNatureOfComplaintId() == null) {
//				throw new IllegalArgumentException("natureOfComplaintId is required");
//			}
//			if (complaint.getComplaintStatusId() == null) {
//				throw new IllegalArgumentException("complaintStatusId is required");
//			}
//
//			InvoiceHdr invoiceHdr = invoiceHdrRepo.findById(complaint.getInvoiceId())
//					.orElseThrow(() -> new IllegalArgumentException("Invoice Id Not Found"));
//
//			if (complaint.getNatureOfComplaintId() == 0) {
//				NatureOfComplaint nature = new NatureOfComplaint();
//				nature.setNatureOfComplaint(complaint.getNewNatureOfComplaint());
//				natureOfComplaintRepo.save(nature);
//				complaint.setNatureOfComplaintId(nature.getId());
//			}
//
////			InvoiceDetail invDet = invoiceDetailsRepo.findById(complaint.getInvoiceItemId())
////					.orElseThrow(() -> new IllegalArgumentException("Invoice Item Id Not Found"));
////			invDet.setComplaintRaised("Yes");
////			invoiceDetailsRepo.save(invDet);
//
//			String complaintNo = orderSequenceService.getNextComplaintNo(LocalDate.now());
//			complaint.setComplaintId(complaintNo);
//			complaint.setUnit(invoiceHdr.getUnit());
//			complaint.setInvoiceNo(invoiceHdr.getInvoiceNo());
//
//			List<QcComplaintDetails> details = complaint.getQcComplaintDetails();
//			if (details == null || details.isEmpty()) {
//				throw new IllegalArgumentException("At least one invoice item is required");
//			}
//			complaint = complaintEntryRepo.save(complaint);
//			QcComplaintHdr entry = complaintEntryRepo.findById(complaint.getId())
//					.orElseThrow(() -> new IllegalArgumentException("Complaint Id Not Found"));
//
//			BigDecimal totalClaimVal = BigDecimal.ZERO;
//			BigDecimal totalConsumedQty = BigDecimal.ZERO;
//
//			BigDecimal totalComplaintQty = BigDecimal.ZERO;
//
//			for (QcComplaintDetails detail : details) {
//				if (detail.getInvoiceItemId() == null) {
//					throw new IllegalArgumentException("invoiceItemId is required for each detail");
//				}
//				InvoiceDetail invDet = invoiceDetailsRepo.findById(detail.getInvoiceItemId()).orElseThrow(
//						() -> new IllegalArgumentException("Invoice Item Not Found: " + detail.getInvoiceItemId()));
//				BigDecimal suppliedQty = invDet.getQuantity() != null ? invDet.getQuantity() : BigDecimal.ZERO;
//				BigDecimal consumed = detail.getConsumedQty() != null ? detail.getConsumedQty() : BigDecimal.ZERO;
//				BigDecimal complaintQty = detail.getComplaintQty() != null ? detail.getComplaintQty() : BigDecimal.ZERO;
//
//				if (consumed.add(complaintQty).compareTo(suppliedQty) > 0) {
//					throw new IllegalArgumentException("Consumed Qty (" + consumed + ") + Complaint Qty ("
//							+ complaintQty + ") cannot be greater than Supplied Qty (" + suppliedQty + ") for item ID: "
//							+ detail.getInvoiceItemId());
//				}
//
//				totalConsumedQty = totalConsumedQty.add(consumed);
//				totalComplaintQty = totalComplaintQty.add(complaintQty);
//				invDet.setComplaintRaised("Yes");
//				invoiceDetailsRepo.save(invDet);
//				detail.setComplaintEntryId(entry.getId());
//				detail.setComplaintQty(complaint.getComplaintQty());
//
//				detail.setInvoiceItemId(detail.getInvoiceItemId());
//				detail.setComplaintQty(detail.getComplaintQty());
//				detail.setConsumedQty(detail.getConsumedQty());
//				detail.setCustomerClaimVal(detail.getCustomerClaimVal());
//				detail.setCreditNoteAmount(detail.getCreditNoteAmount() != null ? detail.getCreditNoteAmount()
//						: detail.getCustomerClaimVal());
//				detail.setComment(detail.getComment());
//				detail.setCommentedBy(detail.getCommentedBy());
//				detail.setProcessType(detail.getProcessType());
//				detail.setProcessTypeId(detail.getProcessTypeId());
//				detail.setUnit(detail.getUnit());
//				detail.setCreditNote(detail.getCreditNote());
//
//				if (detail.getCustomerClaimVal() != null) {
//					totalClaimVal = totalClaimVal.add(detail.getCustomerClaimVal());
//				}
//
//				qcComplaintDetailRepo.save(detail);
//			}
//			entry.setTotalClaimVal(totalClaimVal);
//			entry.setConsumedQty(totalConsumedQty);
//			entry.setComplaintQty(totalComplaintQty);
//			entry.setQcComplaintDetails(details);
//			entry.setCeoApproved("No");
//			if (entry.getTotalClaimVal() != null && entry.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0) {
//				entry.setCeoApproveNeed("Yes");
//			} else {
//				entry.setCeoApproveNeed("No");
//			}
//			entry = complaintEntryRepo.save(entry);
//			String apporoval = "InvoiceComplaint";
//
//			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
//			if (approvalProcess.isPresent()) {
//
//				int i = 0;
//				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//					ApprovalsHistory approvalHistory = new ApprovalsHistory();
//					approvalHistory.setAppType(approvalProcess.get().getProcessName());
//					approvalHistory.setId(entry.getId());
//					approvalHistory.setAuthorityId(0);
//					approvalHistory.setShowApproval(0);
//					approvalHistory.setIsApproved(1);
//					approvalHistory.setApprovedBy(entry.getCreatedBy());
//
//					approvalsHisRepo.save(approvalHistory);
//				}
//				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
//				Collections.sort(authorities);
//				for (ApprovalAuthorities authority : authorities) {
//					ApprovalsHistory approvalHistory = new ApprovalsHistory();
//					approvalHistory.setAppType(approvalProcess.get().getProcessName());
//					approvalHistory.setId(entry.getId());
//					approvalHistory.setAuthorityId(authority.getAuthorityId());
//					if ("Parallel".equals(approvalProcess.get().getApprovalType())) {
//						approvalHistory.setShowApproval(1);
//					} else {
//						if (i == 0) {
//							approvalHistory.setShowApproval(1);
//						} else {
//							approvalHistory.setShowApproval(0);
//						}
//					}
//
//					approvalsHisRepo.save(approvalHistory);
//					i++;
//				}
//
//			}
//			return entry;
//		} catch (
//
//		Exception e) {
//			e.printStackTrace(); // ?? THIS WILL SHOW THE REAL LINE
//			System.out.println("Exception type = " + e.getClass().getName());
//			throw e;
//		}
//	}
//
//	public QcComplaintHdr updateComplaintEntry(QcComplaintHdr complaint) {
//		try {
//			// 1. Fetch existing complaint
//			QcComplaintHdr existingComplaint = complaintEntryRepo.findById(complaint.getId())
//					.orElseThrow(() -> new IllegalArgumentException("Complaint Id Not Found"));
//
//			// 2. Handle invoice item change
//			Long oldInvoiceItemId = existingComplaint.getInvoiceItemId();
//			Long newInvoiceItemId = complaint.getInvoiceItemId();
//
//			if (!Objects.equals(oldInvoiceItemId, newInvoiceItemId)) {
//
//				// 2.a Reset old invoice item
//				if (oldInvoiceItemId != null) {
//					InvoiceDetail oldItem = invoiceDetailsRepo.findById(oldInvoiceItemId)
//							.orElseThrow(() -> new IllegalArgumentException("Old Invoice Item Not Found"));
//					oldItem.setComplaintRaised("No");
//					invoiceDetailsRepo.save(oldItem);
//				}
//
//				// 2.b Mark new invoice item
//				InvoiceDetail newItem = invoiceDetailsRepo.findById(newInvoiceItemId)
//						.orElseThrow(() -> new IllegalArgumentException("New Invoice Item Not Found"));
//				newItem.setComplaintRaised("Yes");
//				invoiceDetailsRepo.save(newItem);
//
//				// 2.c Update complaint reference
//				existingComplaint.setInvoiceItemId(newInvoiceItemId);
//				existingComplaint.setOrderId(newItem.getOrderId());
//				existingComplaint.setRowId(newItem.getRowId());
//				existingComplaint.setOrderDate(newItem.getOrderDate());
//				existingComplaint.setProductQuality(newItem.getProductQuality());
//				existingComplaint.setGsm(newItem.getGsm());
//				existingComplaint.setSizeA(newItem.getSizeA());
//				existingComplaint.setSizeB(newItem.getSizeB());
//				existingComplaint.setSizeA1(newItem.getSizeA1());
//				existingComplaint.setSizeB1(newItem.getSizeB1());
//				existingComplaint.setModeOfPacking(newItem.getModeOfPacking());
//				existingComplaint.setQuantity(newItem.getQuantity());
//				existingComplaint.setPckType(newItem.getPckType());
//				existingComplaint.setStdPrice(newItem.getStdPrice());
//				existingComplaint.setNewPrice(newItem.getNewPrice());
//				existingComplaint.setDealerDiscount(newItem.getDealerDiscount());
//				existingComplaint.setAddDiscount(newItem.getAddDiscount());
//				existingComplaint.setGst(newItem.getGst());
//				existingComplaint.setProductId(newItem.getProductId());
//				existingComplaint.setNetAmt(newItem.getNetAmt());
//				existingComplaint.setTotalAmt(newItem.getTotalAmt());
//				existingComplaint.setAdditionalNoOfReams(newItem.getAdditionalNoOfReams());
//				existingComplaint.setCgst(newItem.getCgst());
//				existingComplaint.setSgst(newItem.getSgst());
//				existingComplaint.setIgst(newItem.getIgst());
//				existingComplaint.setNoOfreels(newItem.getNoOfreels());
//				existingComplaint.setReelWeight(newItem.getReelWeight());
//				existingComplaint.setNoOfReams(newItem.getNoOfReams());
//				existingComplaint.setReamWeight(newItem.getReamWeight());
//				existingComplaint.setNoOfBundles(newItem.getNoOfBundles());
//				existingComplaint.setInvoicedQty(newItem.getInvoicedQty());
//				existingComplaint.setBalanceQty(newItem.getBalanceQty());
//				existingComplaint.setBundleWeight(newItem.getBundleWeight());
//				existingComplaint.setLoadedWeight(newItem.getLoadedWeight());
//				existingComplaint.setSalesLedger(newItem.getSalesLedger());
//				existingComplaint.setStockItem(newItem.getStockItem());
//				existingComplaint.setGodown(newItem.getGodown());
//				existingComplaint.setBatchName(newItem.getBatchName());
//				existingComplaint.setRate(newItem.getRate());
//				existingComplaint.setTcs(newItem.getTcs());
//				existingComplaint.setRo(newItem.getRo());
//				existingComplaint.setLedgerName(newItem.getLedgerName());
//				existingComplaint.setLedgerAmount(newItem.getLedgerAmount());
//				existingComplaint.setNarration(newItem.getNarration());
//				existingComplaint.setLotNo(newItem.getLotNo());
//				existingComplaint.setUom(newItem.getUom());
//				existingComplaint.setHsncode(newItem.getHsncode());
//			}
//			existingComplaint.setComplaintQty(complaint.getComplaintQty());
//			existingComplaint.setConsumedQty(complaint.getConsumedQty());
//			existingComplaint.setCustomerClaimVal(complaint.getCustomerClaimVal());
//
//			// 3. Handle Nature of Complaint
//			if (complaint.getNatureOfComplaintId() == 0
//					&& !complaint.getNewNatureOfComplaint().equals(existingComplaint.getNewNatureOfComplaint())) {
//				NatureOfComplaint nature = new NatureOfComplaint();
//				nature.setNatureOfComplaint(complaint.getNewNatureOfComplaint());
//				nature = natureOfComplaintRepo.save(nature);
//
//			}
//			existingComplaint.setNatureOfComplaintId(complaint.getNatureOfComplaintId());
//
//			// 4. Update other editable fields
//			existingComplaint.setComplaintDescription(complaint.getComplaintDescription());
//			existingComplaint.setNewNatureOfComplaint(complaint.getNewNatureOfComplaint());
//			existingComplaint.setCustomerVisit(complaint.getCustomerVisit());
//
//			return complaintEntryRepo.save(existingComplaint);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			throw e;
//		}
//	}
//
//	public List<QcComplaintHdr> loadComplaints(@RequestBody QcComplaintHdr hdr) {
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		Optional<Users> userOpt = userRepo.findByUserName(userName);
//		Users User = userOpt.get();
//		if (hdr.getUserType() != null && !hdr.getUserType().trim().isEmpty()
//				&& "ClientUser".equalsIgnoreCase(hdr.getUserType())) {
//			String customerName = SecurityUtils.getCurrentUser().getUsername();
//			ClientUsers clientUser = clientUserRepository.findByUserName(customerName)
//					.orElseThrow(() -> new IllegalArgumentException("User Not Found"));
//			return complaintEntryRepo.findByInvoiceHdr_DealerDirectCustomer(clientUser.getCustomerId());
////			return complaintEntryRepo.findByCreatedBy(clientUser.getUserId());
//		} else if (userOpt.isPresent() && userOpt.get().getRoleId() != 1) {
//			List<String> units = Stream.of(userOpt.get().getMachineName().split(",")).map(String::trim)
//					.collect(Collectors.toList());
//			return complaintEntryRepo.findByInvoiceHdr_UnitIn(units);
//		} else if (hdr.getUserType() != null && !hdr.getUserType().trim().isEmpty()
//				&& "Internal".equalsIgnoreCase(hdr.getUserType())) {
//			int roleId = userOpt.get().getRoleId();
//			int userId = User.getUserId();
//			List<Long> statusIdsByRole = qCComplaintStatusRepo.findStatusIdsByRoleId(roleId);
//			List<Long> statusIdsByUser = qCComplaintStatusRepo.findStatusIdsByUserId(userId);
//			boolean existsUser = statusIdsByUser.contains((long) userId);
//			List<QcComplaintHdr> complaints;
//			if (existsUser) {
//				complaints = complaintEntryRepo.findByComplaintStatusIdIn(statusIdsByUser);
//			} else {
//				complaints = complaintEntryRepo.findByComplaintStatusIdIn(statusIdsByRole);
//
//			}
//			return complaints;
//		}
//
//		return complaintEntryRepo.findAll();
//	}
//
//	public QcComplaintHdr updateComplaintHdr(QcComplaintHdr complaint) {
//		try {
//			// 1. Fetch existing complaint
//			QcComplaintHdr existingComplaint = complaintEntryRepo.findById(complaint.getId())
//					.orElseThrow(() -> new IllegalArgumentException("Complaint Id Not Found"));
//
//			if (complaint.getNatureOfComplaintId() == 0
//					&& !complaint.getNewNatureOfComplaint().equals(existingComplaint.getNewNatureOfComplaint())) {
//				NatureOfComplaint nature = new NatureOfComplaint();
//				nature.setNatureOfComplaint(complaint.getNewNatureOfComplaint());
//				nature = natureOfComplaintRepo.save(nature);
//			}
//			existingComplaint.setNatureOfComplaintId(complaint.getNatureOfComplaintId());
//
//			// 4. Update other editable fields
//			existingComplaint.setComplaintDescription(complaint.getComplaintDescription());
//			existingComplaint.setNewNatureOfComplaint(complaint.getNewNatureOfComplaint());
//			existingComplaint.setCustomerVisit(complaint.getCustomerVisit());
//
//			return complaintEntryRepo.save(existingComplaint);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			throw e;
//		}
//	}
//
//	public ComplaintWorkFlowDetail getWorkflowDet(int departmentId, Long productCategoryId, int userId, int roleId,
//			Long workFlowId, Long currentStatus) {
//		System.out.println("=====dept" + departmentId + "productCategoryId" + productCategoryId + "userId" + userId
//				+ "roleId" + roleId + "workFlowId" + workFlowId);
////		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
////				.findByProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNoAsc(productCategoryId, workFlowId);
//
//		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
//				.findByProductCategoryIdAndWorkFlowIdAndShowStatusIdAndActiveTrueOrderBySequenceNoAsc(productCategoryId,
//						workFlowId, currentStatus);
//		String deptStr = String.valueOf(departmentId);
//		String roleStr = String.valueOf(roleId);
//		String userStr = String.valueOf(userId);
//
//		System.out.println("Compliant Work Det Size : " + workflows.size());
//		for (ComplaintWorkFlowDetail wf : workflows) {
//
//			// 1?? Department must match
//			boolean departmentMatch = containsId(wf.getDepartmentId(), deptStr);
//
//			if (!departmentMatch)
//				continue;
//
//			// 2?? If Role wise ? check roleId
//			if ("ROLE_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {
//
//				if (containsId(wf.getRoleId(), roleStr)) {
//					return wf;
//				}
//			}
//
//			// 3?? If User wise ? check userId
//			if ("USER_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {
//
//				if (containsId(wf.getUserId(), userStr)) {
//					return wf;
//				}
//			}
//		}
//
//		throw new RuntimeException("Workflow not configured for given criteria");
//	}
//
//	public ComplaintWorkFlowDetail getWorkflowDetNew(int userId, int roleId, Long workFlowId, Long currentStatus) {
//		System.out.println(
//				"=====dept" + "productCategoryId" + "userId" + userId + "roleId" + roleId + "workFlowId" + workFlowId);
////		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
////				.findByProductCategoryIdAndWorkFlowIdAndActiveTrueOrderBySequenceNoAsc(productCategoryId, workFlowId);
//
//		List<ComplaintWorkFlowDetail> workflows = complaintWorkFlowDetailRepo
//				.findByWorkFlowIdAndShowStatusIdAndActiveTrueOrderBySequenceNoAsc(workFlowId, currentStatus);
////		String deptStr = String.valueOf(departmentId);
//		String roleStr = String.valueOf(roleId);
//		String userStr = String.valueOf(userId);
//
//		System.out.println("Compliant Work Det Size : " + workflows.size());
//		for (ComplaintWorkFlowDetail wf : workflows) {
//
//			// 2?? If Role wise ? check roleId
//			if ("ROLE_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {
//
//				if (containsId(wf.getRoleId(), roleStr)) {
//					return wf;
//				}
//			}
//
//			// 3?? If User wise ? check userId
//			if ("USER_WISE".equalsIgnoreCase(wf.getWorkFlowType())) {
//
//				if (containsId(wf.getUserId(), userStr)) {
//					return wf;
//				}
//			}
//		}
//
//		throw new RuntimeException("Workflow not configured for given criteria");
//	}
//
//	private boolean containsId(String dbValue, String valueToCheck) {
//
//		if (dbValue == null || dbValue.isEmpty()) {
//			return false;
//		}
//
//		return Arrays.stream(dbValue.split(",")).map(String::trim).anyMatch(id -> id.equals(valueToCheck));
//	}
//
//	@Transactional
//	public QcComplaintHdr setComments(QcComplaintHdr complaint) {
//
//		Long workFlowId = Long.valueOf(1);
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		try {
//
//			Users user = userRepo.findByUserName(userName)
//					.orElseThrow(() -> new IllegalArgumentException("UserName Not Found"));
//			// 1. Fetch existing complaint
//			QcComplaintHdr existingComplaint = complaintEntryRepo.findById(complaint.getId())
//					.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
//			Long currentStatus = existingComplaint.getComplaintStatusId();
//
////
////			ComplaintWorkFlowDetail workFlowDet = getWorkflowDet(user.getDepartmentId(),
////					existingComplaint.getInvoiceHdr().getProductCategoryId(), user.getUserId(), user.getRoleId(),
////					workFlowId);
////			ComplaintWorkFlowDetail workFlowDet = getWorkflowDet(user.getDepartmentId(),
////					existingComplaint.getInvoiceHdr().getProductCategoryId(), user.getUserId(), user.getRoleId(),
////					workFlowId, currentStatus);
//
//			ComplaintWorkFlowDetail workFlowDet = getWorkflowDetNew(user.getUserId(), user.getRoleId(), workFlowId,
//					currentStatus);
//			existingComplaint.setDepartmentId(String.valueOf(workFlowDet.getId()));
//			existingComplaint.setDepartmentName(workFlowDet.getCommentTeam());
//			List<QcComplaintDetails> qcList = qcComplaintDetailRepo.findByComplaintEntryId(existingComplaint.getId());
//
//			BigDecimal newTotalClaim = BigDecimal.ZERO;
//			for (QcComplaintDetails d : qcList) {
//				if (d.getInvoiceItemId() != null && d.getCustomerClaimVal() != null) {
//					newTotalClaim = newTotalClaim.add(d.getCustomerClaimVal());
//				}
//			}
////			if (qcList == null || qcList.size() == 0) {
//////				existingComplaint.setDepartmentId(complaint.getProcessTypeId().toString());
////			}
////			if ("No".equalsIgnoreCase(complaint.getShowInitialClose())
////					&& "Yes".equalsIgnoreCase(complaint.getInitialCancell())) {
////				existingComplaint.setComplaintStatusId(120l);
////
////			} else if ("Yes".equalsIgnoreCase(complaint.getShowInitialClose())
////					&& "No".equalsIgnoreCase(complaint.getInitialCancell())) {
////				existingComplaint.setComplaintStatusId(110l);
////			} else
//
////			{
////				if (existingComplaint.getComplaintStatusId() == 1l) {
////					existingComplaint.setComplaintStatusId(existingComplaint.getComplaintStatusId() + 2);
////				} else {
////				existingComplaint.setComplaintStatusId(existingComplaint.getComplaintStatusId() + 1);
////
////				}
////			}
//
////			if (existingComplaint.getComplaintStatusId() == 30) {
////				existingComplaint.setDepartmentName(workFlowDet.getStatus());
////			}
//
//			String commentTeam = workFlowDet.getCommentTeam();
////			Long nextStatus = existingComplaint.getComplaintStatusId() + 1;
//			Long nextStatus = existingComplaint.getComplaintStatusId() + 1;
//
//			if (currentStatus == 8L && workFlowDet.getShowStatusId() == 8L
//					&& Arrays.asList(7L, 8L, 9L).contains(workFlowDet.getId())) {
//
//				nextStatus = 12L;
//			}
//
//			existingComplaint.setTotalClaimVal(newTotalClaim);
//
//			existingComplaint.setCeoApproveNeed(newTotalClaim.compareTo(new BigDecimal("500000")) > 0 ? "Yes" : "No");
//			if (nextStatus == 12L && existingComplaint.getTotalClaimVal() != null
//					&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
//					&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
//					&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {
//
//				throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved.");
//			}
////			if (currentStatus == 4L && complaint.getProcessTypeId() != null) {
////				existingComplaint.setDepartmentId(String.valueOf(complaint.getProcessTypeId()));
////
//////				existingComplaint.setDepartmentId(
//////						String.valueOf(existingComplaint.getInvoiceHdr().getDealers().getUser().getDepartmentId()));
////			}
//
//			existingComplaint.setComplaintStatusId(nextStatus);
//
//			QcComplaintDetails complaintDet = new QcComplaintDetails();
//			complaintDet.setComplaintEntryId(existingComplaint.getId());
//			complaintDet.setComplaintWorkFlowDetId(workFlowDet.getId());
//			complaintDet.setComment(complaint.getComment());
//			complaintDet.setCommentedBy(userName);
////			complaintDet.setProcessType(complaint.getProcessType());
//			complaintDet.setProcessType(commentTeam);
//			complaintDet.setProcessTypeId(complaint.getProcessTypeId());
//			complaintDet.setUnit(complaint.getUnit());
//			complaintDet.setCreditNote(complaint.getCreditNote());
//			complaintDet.setCreditNoteAmount(complaint.getCreditNoteAmount());
//			complaintDet = qcComplaintDetailRepo.save(complaintDet);
//
//			existingComplaint = complaintEntryRepo.save(existingComplaint);
//			existingComplaint.setComment(complaintDet.getComment());
//			complaintEntryRepo.save(existingComplaint);
//			return existingComplaint;
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			throw e;
//		}
//	}
//
//	public List<QcComplaintDetails> getAllCommentsByComplaintId(Long complaintEntryId) {
////		return qcComplaintDetailRepo.findByComplaintEntryId(complaintEntryId);
//
//		return qcComplaintDetailRepo.findByComplaintEntryIdAndComplaintWorkFlowDetIdIsNotNull(complaintEntryId);
//	}
//
//	public List<LoadOptionsDto> getComplaintStatus() {
//		return qCComplaintStatusRepo.findAll().stream()
//				.map(item -> new LoadOptionsDto(item.getId(), item.getComplaintStatus())).collect(Collectors.toList());
//	}
//
//	public List<QcComplaintHdr> searchComplaints(QcComplaintHdr ord) {
//
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		Optional<Users> userOpt = userRepo.findByUserName(userName);
//
//		if (ord == null)
//			return Collections.emptyList();
//
//		List<Specification<QcComplaintHdr>> specs = new ArrayList<>();
//
//		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
//			specs.add(QCComplaintHdrSpecification.customer(ord.getCustomer()));
//		}
//		if (ord.getNatureOfComplaintId() != null && ord.getNatureOfComplaintId() > 0) {
//			specs.add(QCComplaintHdrSpecification.natureOfComplaint(ord.getNatureOfComplaintId()));
//		}
//		if (ord.getProductId() != null && ord.getProductId() > 0) {
//			specs.add(QCComplaintHdrSpecification.productId(ord.getProductId()));
//		}
//		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
//			Long dealerId = ord.getDealerDirectCustomer();
//			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
//			List<Long> dealerAndSubIds = new ArrayList<>();
//			dealerAndSubIds.add(dealerId);
//			for (CustomerMaster sub : subEntities) {
//				dealerAndSubIds.add(sub.getId());
//			}
//			specs.add(QCComplaintHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
//		}
//		if (ord.getComplaintStatusId() != null) {
//			specs.add(QCComplaintHdrSpecification.orderStatusId(ord.getComplaintStatusId()));
//		}
//		if (ord.getFromDate() != null) {
//			specs.add(QCComplaintHdrSpecification.ordFromDate(ord.getFromDate()));
//		}
//		if (ord.getToDate() != null) {
//			specs.add(QCComplaintHdrSpecification.ordTillDate(ord.getToDate()));
//		}
//		if (userOpt.isPresent() && userOpt.get().getRoleId() != 1) {
//			List<String> units = Stream.of(userOpt.get().getMachineName().split(",")).map(String::trim)
//					.collect(Collectors.toList());
//			specs.add(QCComplaintHdrSpecification.unit(units));
//		}
//
//		Specification<QcComplaintHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
//
////		return complaintEntryRepo.findAll(combinedSpec);
//
//		List<QcComplaintHdr> complaints = complaintEntryRepo.findAll(combinedSpec);
//
//		if (complaints == null || complaints.isEmpty()) {
//			return new ArrayList<>();
//		}
//		for (QcComplaintHdr c : complaints) {
//			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(c.getId()).stream()
//					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toList());
//			c.setQcComplaintDetails(items);
//		}
//		return complaints;
//	}
//
//	public QcComplaintDetails updateComments(QcComplaintDetails det) {
//
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		Long workFlowId = Long.valueOf(10);
//		QcComplaintDetails existingDet = qcComplaintDetailRepo.findById(det.getComplaintDetailId())
//				.orElseThrow(() -> new IllegalArgumentException("Qc Details Not Found"));
//
//		Users user = userRepo.findByUserName(userName)
//				.orElseThrow(() -> new IllegalArgumentException("UserName Not Found"));
//		// 1. Fetch existing complaint
//		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(existingDet.getComplaintEntryId())
//				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
//
////		ComplaintWorkFlowDetail workFlowDet = getWorkflowDet(user.getDepartmentId(),
////				existingComplaint.getInvoiceHdr().getProductCategoryId(), user.getUserId(), user.getRoleId(),
////				workFlowId);
//		ComplaintWorkFlowDetail workFlowDet = getWorkflowDetNew(user.getUserId(), user.getRoleId(), workFlowId,
//				existingComplaint.getComplaintStatusId());
//
//		existingComplaint.setComplaintStatusId(existingComplaint.getComplaintStatusId());
//		existingComplaint.setDepartmentName(workFlowDet.getCommentTeam());
//
//		existingComplaint.setDepartmentId(String.valueOf(workFlowDet.getId()));
////		if (existingComplaint.getComplaintStatusId() == 30) {
////			existingComplaint.setDepartmentName(workFlowDet.getStatus());
////		}
//		existingDet.setComment(det.getComment());
//		existingDet.setCreditNote(det.getCreditNote());
//		existingDet.setCreditNoteAmount(det.getCreditNoteAmount());
//		existingDet.setProcessType(det.getProcessType());
//		existingDet.setProcessTypeId(det.getProcessTypeId());
//		existingDet.setUnit(det.getUnit());
////		if (det.getProcessTypeId() != null && det.getProcessTypeId() > 0) {
////			existingComplaint.setDepartmentId(det.getProcessTypeId().toString());
//
//		List<QcComplaintDetails> qcList = qcComplaintDetailRepo.findByComplaintEntryId(existingComplaint.getId());
//		BigDecimal newTotalClaim = BigDecimal.ZERO;
//		for (QcComplaintDetails d : qcList) {
//			if (d.getInvoiceItemId() != null && d.getCustomerClaimVal() != null) {
//				newTotalClaim = newTotalClaim.add(d.getCustomerClaimVal());
//			}
//		}
//		existingComplaint.setTotalClaimVal(newTotalClaim);
//		existingComplaint.setCeoApproveNeed(newTotalClaim.compareTo(new BigDecimal("500000")) > 0 ? "Yes" : "No");
//
//		complaintEntryRepo.save(existingComplaint);
////		}
//		return qcComplaintDetailRepo.save(existingDet);
//	}
//
//	public List<QcComplaintHdr> loadComplaintsByUser(QcComplaintHdr hdr) {
////7=final MT
////		if (hdr.getComplaintStatusId() == 7) {
////			return loadComplaintsByMarketingPerson(7L);
////		}
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		Users user = userRepo.findByUserName(userName)
//				.orElseThrow(() -> new IllegalArgumentException("User Not Found"));
//
//		String departmentId = String.valueOf(user.getDepartmentId());
//
////		if (user.getRoleId() == 1) {
////
////			List<Long> complaintStatusIds = Arrays.asList(10L, 20L, 30L, 40L, 50L);
////
////			return complaintEntryRepo.findByComplaintStatusIdIn(complaintStatusIds);
////
//////			Set<String> depSet = userDepartMapRepository.findByUserId(user.getUserId()).stream()
//////					.map(UserDeptMap::getDepartmentId).map(String::valueOf).collect(Collectors.toSet());
//////
//////			depSet.add(departmentId); // include current department
//////
//////			departmentId = String.join(",", depSet);
////
////		}
//		String userId = String.valueOf(user.getUserId());
//		String roleId = String.valueOf(user.getRoleId());
//		String unit = user.getMachineName();
//
//		System.out.println("Department :=========================== " + departmentId);
//		System.out.println("userId : ====================" + userId);
//		System.out.println("roleId : ==============" + roleId);
//		System.out.println("unit : ========================" + unit);
//
////		return complaintEntryRepo.findAllowedComplaints(userId, roleId, unit);
//		List<QcComplaintHdr> complaints = complaintEntryRepo.findAllowedComplaints(userId, roleId, unit);
//
////		for (QcComplaintHdr complaint : complaints) {
////			List<QcComplaintDetails> details = qcComplaintDetailRepo
////					.findByComplaintEntryIdAndComplaintWorkFlowDetIdIsNotNull(complaint.getId());
////
////			complaint.setQcComplaintDetails(details);
////		}
//
//		for (QcComplaintHdr complaint : complaints) {
//			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(complaint.getId()).stream()
//					.filter(d -> d.getInvoiceItemId() != null) // items only will show not the commensts
//					.collect(Collectors.toList());
//			complaint.setQcComplaintDetails(items);
//		}
//		return complaints;
//	}
//
//	public List<QcComplaintHdr> searchComplaintsByUser(QcComplaintHdr ord) {
//		if (ord == null)
//			return Collections.emptyList();
//
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		Users user = userRepo.findByUserName(userName)
//				.orElseThrow(() -> new IllegalArgumentException("User Not Found"));
//
//		String departmentId = String.valueOf(user.getDepartmentId());
//		String userId = String.valueOf(user.getUserId());
//		String roleId = String.valueOf(user.getRoleId());
//
//		List<Specification<QcComplaintHdr>> specs = new ArrayList<>();
//
//		specs.add(QCComplaintHdrSpecification.workflowAccess(departmentId, userId, roleId));
//
//		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
//			specs.add(QCComplaintHdrSpecification.customer(ord.getCustomer()));
//		}
//		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
//			Long dealerId = ord.getDealerDirectCustomer();
//			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
//			List<Long> dealerAndSubIds = new ArrayList<>();
//			dealerAndSubIds.add(dealerId);
//			for (CustomerMaster sub : subEntities) {
//				dealerAndSubIds.add(sub.getId());
//			}
//			specs.add(QCComplaintHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
//		}
//		if (ord.getComplaintStatusId() != null) {
//			specs.add(QCComplaintHdrSpecification.orderStatusId(ord.getComplaintStatusId()));
//		}
//		if (ord.getFromDate() != null) {
//			specs.add(QCComplaintHdrSpecification.ordFromDate(ord.getFromDate()));
//		}
//		if (ord.getToDate() != null) {
//			specs.add(QCComplaintHdrSpecification.ordTillDate(ord.getToDate()));
//		}
//
//		Specification<QcComplaintHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);
//
//		List<QcComplaintHdr> complaints = complaintEntryRepo.findAll(combinedSpec);
//
//		if (complaints == null || complaints.isEmpty()) {
//			return new ArrayList<>();
//		}
//		for (QcComplaintHdr c : complaints) {
//			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(c.getId()).stream()
//					.filter(d -> d.getInvoiceItemId() != null).collect(Collectors.toList());
//			c.setQcComplaintDetails(items);
//		}
//		return complaints;
//	}
//
//	private boolean isNumeric(String str) {
//		try {
//			Long.parseLong(str);
//			return true;
//		} catch (Exception e) {
//			return false;
//		}
//	}
//
////	public ArrayList<LoadOptionsDto> loadProcessType() {
////		return new ArrayList<LoadOptionsDto>(complaintWorkFlowDetailRepo.findByShowStatusId(4l).stream()
////				.filter(item -> isNumeric(item.getDepartmentId()))
////				.collect(Collectors.toMap(item -> item.getDepartmentId(),
////						item -> new LoadOptionsDto(Long.parseLong(item.getDepartmentId()), item.getCommentTeam()),
////						(existing, replacement) -> existing))
////				.values());
////	}
//	public ArrayList<LoadOptionsDto> loadProcessType(Long currentStatus) {
//		if (currentStatus == null)
//			currentStatus = 4L;
//
//		return new ArrayList<>(complaintWorkFlowDetailRepo.findByShowStatusIdAndActiveTrue(currentStatus + 1).stream()
//				.collect(Collectors.toMap(item -> item.getCommentTeam(),
//						item -> new LoadOptionsDto(item.getId(), item.getCommentTeam()),
//						(existing, replacement) -> existing, LinkedHashMap::new))
//				.values());
//	}
//
//	public QcComplaintHdr updateStatus(QcComplaintHdr hdr) {
//		System.out.println("=====hdr" + hdr);
//		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
//				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found :" + hdr.getId()));
//		Long newStatus = existingComplaint.getComplaintStatusId() + 1;
//		if (newStatus == 12 && existingComplaint.getTotalClaimVal() != null
//				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
//				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
//				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {
//
//			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
//		}
//		existingComplaint.setComplaintStatusId(newStatus);
//		existingComplaint = complaintEntryRepo.save(existingComplaint);
//
//		Optional<QcComplaintStatusMaster> status = qCComplaintStatusRepo.findById(hdr.getComplaintStatusId() + 1);
//
//		if (status.isPresent())
//			existingComplaint.setComplaintStatusMaster(status.get());
//		return existingComplaint;
//	}
//
//	public QcComplaintHdr cancelComplaint(QcComplaintHdr hdr) {
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
//				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
//		existingComplaint.setCancelledBy(userName);
//		existingComplaint.setCancelledOn(LocalDateTime.now());
//		Long status = 200L;
//		if ("ClientUser".equalsIgnoreCase(hdr.getUserType())) {
//			status = 100l;
//		}
//		existingComplaint.setComplaintStatusId(status);
//		existingComplaint.setCancelledRemarks(hdr.getCancelledRemarks());
//		return complaintEntryRepo.save(existingComplaint);
//	}
//
//	public List<QcComplaintHdr> loadComplaintsByMarketingPerson() {
////		if (status == null) {
////			status = 3L;
////		}
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//
//		Users user = userRepo.findByUserName(userName)
//				.orElseThrow(() -> new IllegalArgumentException("User Not Found"));
//
//		// Get mapped customer IDs
//		Set<Long> uniqueCustomerId = salesExeCustMappingRepo.findByUserId(user.getUserId()).stream()
//				.map(item -> item.getCustomerId()).collect(Collectors.toSet());
//
//		if (uniqueCustomerId.isEmpty()) {
//			return Collections.emptyList();
//		}
//
//		// ? Split comma-separated units (PM 2,PM 4)
//		Set<String> units = Arrays.stream(user.getMachineName().split(",")).map(String::trim)
//				.collect(Collectors.toSet());
//		Set<Long> status = new HashSet<>(Arrays.asList(3L, 7L));
//		List<QcComplaintHdr> complaints = complaintEntryRepo.findMarketingComplaints(uniqueCustomerId, units, status);
//		for (QcComplaintHdr c : complaints) {
//			List<QcComplaintDetails> items = qcComplaintDetailRepo.findByComplaintEntryId(c.getId()).stream()
//					.filter(d -> d.getInvoiceItemId() != null) // items only, no comments
//					.collect(Collectors.toList());
//			c.setQcComplaintDetails(items);
//		}
//		return complaints;
//	}
//
//	public QcComplaintHdr updateStatusAck(QcComplaintHdr hdr) {
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
//				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
////		existingComplaint.setComplaintStatusId(hdr.getComplaintStatusId());
//		Long newStatus = existingComplaint.getComplaintStatusId() + 1;
//		if (newStatus == 12 && existingComplaint.getTotalClaimVal() != null
//				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
//				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
//				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {
//
//			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
//		}
//		existingComplaint.setComplaintStatusId(newStatus);
//		existingComplaint.setAcknowledgedBy(userName);
//		existingComplaint.setAcknowledgedOn(LocalDateTime.now());
//		existingComplaint = complaintEntryRepo.save(existingComplaint);
//
//		Optional<QcComplaintStatusMaster> status = qCComplaintStatusRepo.findById(hdr.getComplaintStatusId());
//		if (status.isPresent())
//			existingComplaint.setComplaintStatusMaster(status.get());
//		return existingComplaint;
//	}
//
//	public QcComplaintHdr approveComplaint(QcComplaintHdr hdr) {
//		String userName = SecurityUtils.getCurrentUser().getUsername();
//		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
//				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
//		existingComplaint.setApprovedBy(userName);
//		existingComplaint.setApprovedOn(LocalDateTime.now());
//		existingComplaint.setApprovalRemarks(hdr.getCancelledRemarks());
////		existingComplaint.setComplaintStatusId(hdr.getComplaintStatusId());
//		Long newStatus = 12L;
//		if (existingComplaint.getTotalClaimVal() != null
//				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
//				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
//				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {
//
//			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
//		}
//		existingComplaint.setComplaintStatusId(newStatus);
//		return complaintEntryRepo.save(existingComplaint);
//	}
//
//	public QcComplaintHdr modifyStatus(QcComplaintHdr hdr) {
//		QcComplaintHdr existingComplaint = complaintEntryRepo.findById(hdr.getId())
//				.orElseThrow(() -> new IllegalArgumentException("Complaint Not Found"));
////		existingComplaint.setComplaintStatusId(hdr.getComplaintStatusId());
//		Long newStatus = hdr.getComplaintStatusId() + 1;
//		if (newStatus == 12 && existingComplaint.getTotalClaimVal() != null
//				&& existingComplaint.getTotalClaimVal().compareTo(new BigDecimal("500000")) > 0
//				&& "Yes".equalsIgnoreCase(existingComplaint.getCeoApproveNeed())
//				&& !"Yes".equalsIgnoreCase(existingComplaint.getCeoApproved())) {
//
//			throw new IllegalArgumentException("CEO Approval is required before moving to Status Approved");
//		}
//		existingComplaint.setResendReason(hdr.getResendReason());
//		return complaintEntryRepo.save(existingComplaint);
//	}
//
//}
