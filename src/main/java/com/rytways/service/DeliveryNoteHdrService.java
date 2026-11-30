package com.rytways.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.ConsolidatedDc;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;
import com.rytways.model.CustomerMaster;
import com.rytways.model.DeliveryNoteDetail;
import com.rytways.model.DeliveryNoteHdr;
import com.rytways.model.PackingListData;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProformaInvoiceDetail;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.DeliveryNoteDetailRepo;
import com.rytways.repository.DeliveryNoteHdrRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ProformaInvoiceDetailRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.DeliveryNoteHdrSpecification;

@Service
public class DeliveryNoteHdrService {

	private DeliveryNoteHdrRepo deliveryNoteHdrRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ApprovalProcessRepo approvalRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private DeliveryNoteDetailRepo deliveryNoteDetailRepo;

	@Autowired
	private ProformaInvoiceDetailRepo proformaInvoiceDetailRepo;

	public DeliveryNoteHdrService(DeliveryNoteHdrRepo deliveryNoteHdrRepo) {
		this.deliveryNoteHdrRepo = deliveryNoteHdrRepo;
	}

	public List<DeliveryNoteHdr> getAllDeliveryNote() {
//		return deliveryNoteHdrRepo.findAll(Sort.by(Sort.Direction.DESC, "deliveryNoteHdrId"));
		LocalDate today = LocalDate.now();
		LocalDate oneMonthAgo = today.minusMonths(1);

		return deliveryNoteHdrRepo.findByDeliveryDateBetweenOrderByDeliveryNoteHdrIdDesc(oneMonthAgo, today);
	}

	public DeliveryNoteHdr findByDeliveryNoteHdrId(Long deliveryNoteHdrId) {
		return deliveryNoteHdrRepo.findById(deliveryNoteHdrId)
				.orElseThrow(() -> new IllegalArgumentException("Delivery Note Hdr Id Not Found"));
	}

	@Transactional
	public DeliveryNoteHdr createDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) {
		List<ProductCatalog> products = productRepository.findAll();
		deliveryNoteHdr.setDeliveryDate(LocalDate.now());
		deliveryNoteHdr.setExportInvoiceStatusId(10l);
		deliveryNoteHdr.setStatusMaster(null);

		String tolStr = deliveryNoteHdr.getTolerance();
		String tolTypeStr = deliveryNoteHdr.getToleranceType();

		BigDecimal tolerance = BigDecimal.ZERO;

		if (tolStr != null) {
			tolStr = tolStr.trim(); // remove spaces

			if (!tolStr.isEmpty()) {
				// remove % symbol if present
				tolStr = tolStr.replace("%", "").trim();

				// now safe to convert
				tolerance = new BigDecimal(tolStr).divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
			}
		}

		for (DeliveryNoteDetail detail : deliveryNoteHdr.getDeliveryNoteDetails()) {

			detail.setDeliveryNoteHdr(deliveryNoteHdr);

			// =========================
			// 2?? DISPATCHED QTY (UI)
			// =========================
			BigDecimal orderQty = detail.getInvoicedQty(); // ?? FROM UI

			if (orderQty == null || orderQty.compareTo(BigDecimal.ZERO) <= 0) {
				throw new IllegalArgumentException("Quantity Cannot Be Less Than Or Equal To Zero");
			}

			if (detail.getPackingListData() != null && detail.getPackingListData().size() > 0) {

				for (PackingListData packing : detail.getPackingListData()) {
					packing.setDeliveryNoteDetail(detail);
				}
			}

			// =========================
			// 3?? GET TOTAL DISPATCHED
			// =========================
			BigDecimal totalDispatched = deliveryNoteDetailRepo.getTotalDispatchedQty(detail.getRowId());

			if (totalDispatched == null) {
				totalDispatched = BigDecimal.ZERO;
			}

			BigDecimal newTotal = totalDispatched.add(orderQty);

			// =========================
			// 4?? UPDATE CO DETAIL
			// =========================

			BigDecimal balanceQty = BigDecimal.ZERO;
			if (detail.getRowId() != null && detail.getRowId() > 0) {

				Optional<CoDetail> proformaDet = coDetailRepo.findById(detail.getRowId());
				if (proformaDet.isPresent()) {

					CoDetail det = proformaDet.get();

					BigDecimal orderQtyFromDb = det.getQuantity();

					BigDecimal toleranceValue = orderQtyFromDb.multiply(tolerance);

					BigDecimal minAllowedQty = orderQtyFromDb.subtract(toleranceValue);
					BigDecimal maxAllowedQty = orderQtyFromDb.add(toleranceValue);

//					if (newTotal.compareTo(det.getQuantity()) > 0) {
//						throw new IllegalArgumentException("Invoiced quantity cannot be greater than ordered quantity");
//					}
//					if (newTotal.compareTo(maxAllowedQty) > 0) {
//						throw new IllegalArgumentException("Invoiced quantity must be within tolerance range ("
//								+ minAllowedQty + " - " + maxAllowedQty + ")");
//					}

					det.setInvoicedQtyForDn(newTotal);

					balanceQty = det.getQuantity().subtract(newTotal);

					det.setBalanceQtyForDn(balanceQty);

					if ("Reel".equalsIgnoreCase(det.getModeOfPacking())) {
						if (newTotal.compareTo(det.getQuantity()) >= 0) {
							det.setStatus("Closed");
						} else {
							det.setStatus("Open");
						}
					} else {
						if (newTotal.compareTo(minAllowedQty) >= 0) {
							det.setStatus("Closed");
						} else {
							det.setStatus("Open");
						}
					}

					coDetailRepo.save(det);
				}
			}
			// DN balance = dispatched qty
			detail.setBalanceQty(balanceQty);

			// =========================
			// 5?? UPDATE ALL SPLIT LINES
			// =========================
			List<DeliveryNoteDetail> splitLines = deliveryNoteDetailRepo.findByRowId(detail.getRowId());

			if (splitLines != null && !splitLines.isEmpty()) {

				for (DeliveryNoteDetail det : splitLines) {
					det.setDispatchedQty(newTotal);
				}

				deliveryNoteDetailRepo.saveAll(splitLines);
			}

			detail.setDispatchedQty(newTotal);
		}

		// =========================
		// 6?? GENERATE DELIVERY NOTE NO
		// =========================

		Long firstProductId = deliveryNoteHdr.getDeliveryNoteDetails().get(0).getProductId();
		String unit = products.stream().filter(p -> p.getId().equals(firstProductId))
				.map(ProductCatalog::getMachineName).findFirst()
				.orElseThrow(() -> new IllegalStateException("Product not found for id: " + firstProductId));

		String deliveryNoteNo = orderSequenceService.getNextDeliveryNoteNo(LocalDate.now(), unit);
		deliveryNoteHdr.setDeliveryNoteNo(deliveryNoteNo);
		deliveryNoteHdr = deliveryNoteHdrRepo.save(deliveryNoteHdr);

		// =========================
		// 7?? CLOSE ORDER IF FULLY DISPATCHED
		// =========================

		if (deliveryNoteHdr.getRowId() != null && deliveryNoteHdr.getRowId() > 0) {

			// Proforma details
			List<CoDetail> coDetails = coDetailRepo.findByCoHdr_rowId(deliveryNoteHdr.getRowId());

//			boolean allFullyInvoiced = coDetails.stream().allMatch(pd -> {
//
//				return pd.getInvoicedQtyForDn() != null && pd.getInvoicedQtyForDn().compareTo(pd.getQuantity()) == 0;
//			});
			boolean allFullyInvoiced = coDetails.stream().allMatch(pd -> {

				return "Closed".equalsIgnoreCase(pd.getStatus());
			});

			if (allFullyInvoiced) {
				CoHdr hdr = coHdrRepo.findById(deliveryNoteHdr.getRowId())
						.orElseThrow(() -> new RuntimeException("Co header not found"));

				hdr.setDnStatus("Closed");
				coHdrRepo.save(hdr);
			} else {
				CoHdr hdr = coHdrRepo.findById(deliveryNoteHdr.getRowId())
						.orElseThrow(() -> new RuntimeException("Co header not found"));

				hdr.setDnStatus("Open");
				coHdrRepo.save(hdr);
			}
		}

		// =========================
		// 8?? Delivery Note Approval
		// =========================

//		String apporoval = "DeliveryNoteProcess";
//
//		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
//		if (approvalProcess.isPresent()) {
//
//			int i = 0;
//			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//				ApprovalsHistory approvalHistory = new ApprovalsHistory();
//				approvalHistory.setAppType(approvalProcess.get().getProcessName());
//				approvalHistory.setId(deliveryNoteHdr.getDeliveryNoteHdrId());
//				approvalHistory.setAuthorityId(0);
//				approvalHistory.setShowApproval(0);
//				approvalHistory.setIsApproved(1);
//				approvalHistory.setApprovedBy(deliveryNoteHdr.getCreatedBy());
//
//				approvalsHisRepo.save(approvalHistory);
//			}
//			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
//			Collections.sort(authorities);
//			for (ApprovalAuthorities authority : authorities) {
//				ApprovalsHistory approvalHistory = new ApprovalsHistory();
//				approvalHistory.setAppType(approvalProcess.get().getProcessName());
//				approvalHistory.setId(deliveryNoteHdr.getDeliveryNoteHdrId());
//				approvalHistory.setAuthorityId(authority.getAuthorityId());
//				if (approvalProcess.get().getApprovalType() == "Parallel") {
//					approvalHistory.setShowApproval(1);
//				} else {
//					if (i == 0) {
//						approvalHistory.setShowApproval(1);
//					} else {
//						approvalHistory.setShowApproval(0);
//					}
//				}
//
//				approvalsHisRepo.save(approvalHistory);
//				i++;
//			}
//
//		}
		String apporoval = "DeliveryNoteProcess";

		Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
		if (approvalProcess.isPresent()) {

			if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId(deliveryNoteHdr.getDeliveryNoteHdrId());
				approvalHistory.setAuthorityId(0);
				approvalHistory.setShowApproval(0);
				approvalHistory.setIsApproved(1);
				approvalHistory.setApprovedBy(deliveryNoteHdr.getCreatedBy());

				approvalsHisRepo.save(approvalHistory);
			}
			List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
			Collections.sort(authorities);

			if (!authorities.isEmpty()) {
				ApprovalAuthorities authority = authorities.get(0);

				ApprovalsHistory approvalHistory = new ApprovalsHistory();
				approvalHistory.setAppType(approvalProcess.get().getProcessName());
				approvalHistory.setId(deliveryNoteHdr.getDeliveryNoteHdrId());
				approvalHistory.setAuthorityId(authority.getAuthorityId());
				approvalHistory.setShowApproval(1);
				approvalHistory.setIsApproved(0);
				approvalHistory.setIsCancelled(0);

				approvalsHisRepo.save(approvalHistory);
			}
		}
		// ========== STEP 3: RETURN FULL INVOICE DETAILS ==========
		return deliveryNoteHdrRepo.findById(deliveryNoteHdr.getDeliveryNoteHdrId())
				.orElseThrow(() -> new RuntimeException("Delivery Note Hdr Id not found"));
	}

//	@Transactional
//	public DeliveryNoteHdr updateDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) {
//
//		List<ProductCatalog> products = productRepository.findAll();
//
//		DeliveryNoteHdr existingHdr = deliveryNoteHdrRepo.findById(deliveryNoteHdr.getDeliveryNoteHdrId())
//				.orElseThrow(() -> new IllegalArgumentException("Delivery Note Hdr Id Not Found"));
//
//		// =========================
//		// 1?? UPDATE HEADER
//		// =========================
//		existingHdr.setProformaInvoiceHdrId(deliveryNoteHdr.getProformaInvoiceHdrId());
//		existingHdr.setRowId(deliveryNoteHdr.getRowId());
//		existingHdr.setProductCategoryId(deliveryNoteHdr.getProductCategoryId());
//		existingHdr.setDealerDirectCustomer(deliveryNoteHdr.getDealerDirectCustomer());
//		existingHdr.setCustomer(deliveryNoteHdr.getCustomer());
//		existingHdr.setBillTo(deliveryNoteHdr.getBillTo());
//		existingHdr.setPaymentTerms(deliveryNoteHdr.getPaymentTerms());
//		existingHdr.setDespatchedThrough(deliveryNoteHdr.getDespatchedThrough());
//		existingHdr.setDeliveryAddress(deliveryNoteHdr.getDeliveryAddress());
//		existingHdr.setDeliveryAddress1(deliveryNoteHdr.getDeliveryAddress1());
//		existingHdr.setDestination(deliveryNoteHdr.getDestination());
//		existingHdr.setCountry(deliveryNoteHdr.getCountry());
//		existingHdr.setFlightNo(deliveryNoteHdr.getFlightNo());
//		existingHdr.setPortOfLoading(deliveryNoteHdr.getPortOfLoading());
//		existingHdr.setPortOfShipment(deliveryNoteHdr.getPortOfShipment());
//		existingHdr.setTermsOfDelivery(deliveryNoteHdr.getTermsOfDelivery());
//		existingHdr.setPortOfDischarge(deliveryNoteHdr.getPortOfDischarge());
//
//		// =========================
//		// 2?? EXISTING DETAILS MAP
//		// =========================
//		Map<Long, DeliveryNoteDetail> existingDetailMap = existingHdr.getDeliveryNoteDetails().stream()
//				.filter(d -> d.getDeliveryNoteDetailId() != null)
//				.collect(Collectors.toMap(DeliveryNoteDetail::getDeliveryNoteDetailId, d -> d));
//
//		Set<Long> incomingIds = deliveryNoteHdr.getDeliveryNoteDetails().stream()
//				.filter(d -> d.getDeliveryNoteDetailId() != null).map(DeliveryNoteDetail::getDeliveryNoteDetailId)
//				.collect(Collectors.toSet());
//
//		// =========================
//		// 3?? HANDLE DELETE ? REVOKE QTY
//		// =========================
//		// ******************************************************************************************
//		for (DeliveryNoteDetail existingDetail : existingHdr.getDeliveryNoteDetails()) {
//
//			if (existingDetail.getDeliveryNoteDetailId() != null
//					&& !incomingIds.contains(existingDetail.getDeliveryNoteDetailId())
//					&& existingDetail.getRowId() != null) {
//
//				CoDetail det = coDetailRepo.findById(existingDetail.getRowId())
//						.orElseThrow(() -> new RuntimeException("CoDetail not found"));
//
//				BigDecimal revokeQty = existingDetail.getInvoicedQty() == null ? BigDecimal.ZERO
//						: existingDetail.getInvoicedQty();
//
//				BigDecimal currentDnQty = det.getInvoicedQtyForDn() == null ? BigDecimal.ZERO
//						: det.getInvoicedQtyForDn();
//
//				BigDecimal newDnQty = currentDnQty.subtract(revokeQty);
//				if (newDnQty.compareTo(BigDecimal.ZERO) < 0) {
//					newDnQty = BigDecimal.ZERO;
//				}
//
//				det.setInvoicedQtyForDn(newDnQty);
//				det.setBalanceQtyForDn(det.getQuantity().subtract(newDnQty));
//				det.setStatus(newDnQty.compareTo(det.getQuantity()) == 0 ? "Closed" : "Open");
//
//				coDetailRepo.save(det);
//			}
//
//		}
//		// ******************************************************************************************
//
//		// =========================
//		// 4?? ADD / EDIT DN DETAILS
//		// =========================
//		List<DeliveryNoteDetail> updatedDetails = new ArrayList<>();
//
//		for (DeliveryNoteDetail incomingDetail : deliveryNoteHdr.getDeliveryNoteDetails()) {
//
//			DeliveryNoteDetail targetDetail;
//
//			if (incomingDetail.getDeliveryNoteDetailId() != null
//					&& existingDetailMap.containsKey(incomingDetail.getDeliveryNoteDetailId())) {
//
//				targetDetail = existingDetailMap.get(incomingDetail.getDeliveryNoteDetailId());
//			} else {
//				targetDetail = new DeliveryNoteDetail();
//				targetDetail.setDeliveryNoteHdr(existingHdr);
//			}
//
//			BigDecimal newLineQty = incomingDetail.getInvoicedQty() == null ? BigDecimal.ZERO
//					: incomingDetail.getInvoicedQty();
//
//			// Common fields
//			targetDetail.setRowId(incomingDetail.getRowId());
//			targetDetail.setProductQuality(incomingDetail.getProductQuality());
//			targetDetail.setProductId(incomingDetail.getProductId());
//			targetDetail.setQuantity(incomingDetail.getQuantity());
//
//			// ? DISPATCHED QTY FIX (IMPORTANT)
//			targetDetail.setDispatchedQty(newLineQty);
//
//			targetDetail.setGsm(incomingDetail.getGsm());
//			targetDetail.setSizeA(incomingDetail.getSizeA());
//			targetDetail.setSizeB(incomingDetail.getSizeB());
//			targetDetail.setModeOfPackaging(incomingDetail.getModeOfPackaging());
//			targetDetail.setNoOfBundles(incomingDetail.getNoOfBundles());
//			targetDetail.setNoOfPallet(incomingDetail.getNoOfPallet());
//			targetDetail.setNoOfReams(incomingDetail.getNoOfReams());
//			targetDetail.setNoOfReel(incomingDetail.getNoOfReel());
//			targetDetail.setReamWeight(incomingDetail.getReamWeight());
//			targetDetail.setPalletWeight(incomingDetail.getPalletWeight());
//			targetDetail.setExportInvoiceDetailId(incomingDetail.getExportInvoiceDetailId());
//			targetDetail.setProformaInvoiceDetailId(incomingDetail.getProformaInvoiceDetailId());
//
//			BigDecimal balanceQty = BigDecimal.ZERO;
//
//			// ******************************************************************************************
//			if (incomingDetail.getRowId() != null) {
//
//				CoDetail det = coDetailRepo.findById(incomingDetail.getRowId())
//						.orElseThrow(() -> new RuntimeException("CoDetail not found"));
//
//				BigDecimal existingDnQty = det.getInvoicedQtyForDn() == null ? BigDecimal.ZERO
//						: det.getInvoicedQtyForDn();
//
//				BigDecimal oldLineQty = targetDetail.getDeliveryNoteDetailId() != null
//						? (targetDetail.getInvoicedQty() != null ? targetDetail.getInvoicedQty() : BigDecimal.ZERO)
//						: BigDecimal.ZERO;
//
//				BigDecimal newTotalDnQty = existingDnQty.subtract(oldLineQty).add(newLineQty);
//
//				if (newTotalDnQty.compareTo(det.getQuantity()) > 0) {
//					throw new IllegalArgumentException(
//							"Invoiced quantity cannot be greater than ordered quantity" + det.getQuantity());
//				}
//
//				det.setInvoicedQtyForDn(newTotalDnQty);
//				System.out.println("det Qy===>" + det.getQuantity() + "===>" + existingDnQty + "==>" + newLineQty + "=="
//						+ oldLineQty + "==" + newTotalDnQty);
//				balanceQty = det.getQuantity().subtract(newTotalDnQty);
//				det.setBalanceQtyForDn(balanceQty);
//				det.setStatus(newTotalDnQty.compareTo(det.getQuantity()) == 0 ? "Closed" : "Open");
//
//				coDetailRepo.save(det);
//			}
//			// ******************************************************************************************
//
//			targetDetail.setBalanceQty(balanceQty);
//			targetDetail.setInvoicedQty(newLineQty);
//
//			// =========================
//			// PACKING LIST UPDATE
//			// =========================
//			Map<Long, PackingListData> existingPackingMap = new HashMap<>();
//
//			if (targetDetail.getPackingListData() != null) {
//
//				existingPackingMap = targetDetail.getPackingListData().stream().filter(p -> p.getId() != null)
//						.collect(Collectors.toMap(PackingListData::getId, p -> p));
//			}
//
//			List<PackingListData> updatedPacking = new ArrayList<>();
//
//			if (incomingDetail.getPackingListData() != null) {
//
//				for (PackingListData incomingPack : incomingDetail.getPackingListData()) {
//
//					PackingListData targetPack;
//
//					if (incomingPack.getId() != null && existingPackingMap.containsKey(incomingPack.getId())) {
//
//						targetPack = existingPackingMap.get(incomingPack.getId());
//
//					} else {
//
//						targetPack = new PackingListData();
//						targetPack.setDeliveryNoteDetail(targetDetail);
//					}
//
//					targetPack.setReelNo(incomingPack.getReelNo());
//					targetPack.setReelWeight(incomingPack.getReelWeight());
//
//					updatedPacking.add(targetPack);
//				}
//			}
//
//			if (targetDetail.getPackingListData() == null) {
//				targetDetail.setPackingListData(new ArrayList<>());
//			}
//
//			targetDetail.getPackingListData().clear();
//			targetDetail.getPackingListData().addAll(updatedPacking);
//
//			updatedDetails.add(targetDetail);
//		}
//
//		// =========================
//		// 5?? UPDATE CO HEADER DN STATUS
//		// =========================
//		// ******************************************************************************************
//		if (deliveryNoteHdr.getRowId() != null) {
//
//			List<CoDetail> coDetails = coDetailRepo.findByCoHdr_rowId(deliveryNoteHdr.getRowId());
//
//			boolean allClosed = coDetails.stream().allMatch(cd -> cd.getInvoicedQtyForDn() != null
//					&& cd.getInvoicedQtyForDn().compareTo(cd.getQuantity()) == 0);
//
//			CoHdr hdr = coHdrRepo.findById(deliveryNoteHdr.getRowId())
//					.orElseThrow(() -> new RuntimeException("Co header not found"));
//
//			hdr.setDnStatus(allClosed ? "Closed" : "Open");
//			coHdrRepo.save(hdr);
//		}
//		// ******************************************************************************************
//
//		// =========================
//		// 6?? FINAL SAVE
//		// =========================
//		existingHdr.getDeliveryNoteDetails().clear();
//		existingHdr.getDeliveryNoteDetails().addAll(updatedDetails);
//		existingHdr.setStatusMaster(null);
//
//		return deliveryNoteHdrRepo.save(existingHdr);
//	}

	@Transactional
	public DeliveryNoteHdr updateDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) {

		DeliveryNoteHdr existingHdr = deliveryNoteHdrRepo.findById(deliveryNoteHdr.getDeliveryNoteHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Delivery Note Hdr Id Not Found"));

		// =========================
		// 1?? UPDATE HEADER
		// =========================
		existingHdr.setProformaInvoiceHdrId(deliveryNoteHdr.getProformaInvoiceHdrId());
		existingHdr.setRowId(deliveryNoteHdr.getRowId());
		existingHdr.setProductCategoryId(deliveryNoteHdr.getProductCategoryId());
		existingHdr.setDealerDirectCustomer(deliveryNoteHdr.getDealerDirectCustomer());
		existingHdr.setCustomer(deliveryNoteHdr.getCustomer());
		existingHdr.setBillTo(deliveryNoteHdr.getBillTo());
		existingHdr.setPaymentTerms(deliveryNoteHdr.getPaymentTerms());
		existingHdr.setDespatchedThrough(deliveryNoteHdr.getDespatchedThrough());
		existingHdr.setDeliveryAddress(deliveryNoteHdr.getDeliveryAddress());
		existingHdr.setDeliveryAddress1(deliveryNoteHdr.getDeliveryAddress1());
		existingHdr.setDestination(deliveryNoteHdr.getDestination());
		existingHdr.setCountry(deliveryNoteHdr.getCountry());
		existingHdr.setFlightNo(deliveryNoteHdr.getFlightNo());
		existingHdr.setPortOfLoading(deliveryNoteHdr.getPortOfLoading());
		existingHdr.setPortOfShipment(deliveryNoteHdr.getPortOfShipment());
		existingHdr.setTermsOfDelivery(deliveryNoteHdr.getTermsOfDelivery());
		existingHdr.setPortOfDischarge(deliveryNoteHdr.getPortOfDischarge());
		existingHdr.setEwayBillDate(deliveryNoteHdr.getEwayBillDate());
		existingHdr.setEwayBillNo(deliveryNoteHdr.getEwayBillNo());

		// =========================
		// 2?? TOLERANCE
		// =========================
//		BigDecimal tolerance = (deliveryNoteHdr.getTolerance() != null && !deliveryNoteHdr.getTolerance().isEmpty())
//				? new BigDecimal(deliveryNoteHdr.getTolerance()).divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)
//				: BigDecimal.ZERO;
		String tolStr = deliveryNoteHdr.getTolerance();

		BigDecimal tolerance = BigDecimal.ZERO;

		if (tolStr != null) {
			tolStr = tolStr.trim(); // remove spaces

			if (!tolStr.isEmpty()) {
				// remove % symbol if present
				tolStr = tolStr.replace("%", "").trim();

				// now safe to convert
				tolerance = new BigDecimal(tolStr).divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
			}
		}

		// =========================
		// 3?? EXISTING MAP
		// =========================
		Map<Long, DeliveryNoteDetail> existingMap = existingHdr.getDeliveryNoteDetails().stream()
				.filter(d -> d.getDeliveryNoteDetailId() != null)
				.collect(Collectors.toMap(DeliveryNoteDetail::getDeliveryNoteDetailId, d -> d));

		List<DeliveryNoteDetail> updatedDetails = new ArrayList<>();

		// =========================
		// 4?? GROUP TOTAL BY ROW_ID (FROM REQUEST)
		// =========================
		Map<Long, BigDecimal> rowTotals = deliveryNoteHdr.getDeliveryNoteDetails().stream()
				.filter(d -> d.getRowId() != null)
				.collect(Collectors.groupingBy(DeliveryNoteDetail::getRowId,
						Collectors.mapping(d -> d.getInvoicedQty() == null ? BigDecimal.ZERO : d.getInvoicedQty(),
								Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));

		// =========================
		// 5?? VALIDATE + PROCESS EACH ROW_ID
		// =========================
		for (Map.Entry<Long, BigDecimal> entry : rowTotals.entrySet()) {

			Long rowId = entry.getKey();
			BigDecimal newTotal = entry.getValue();

			CoDetail coDetail = coDetailRepo.findById(rowId)
					.orElseThrow(() -> new RuntimeException("CoDetail not found"));

			BigDecimal orderQty = coDetail.getQuantity();

			BigDecimal toleranceValue = orderQty.multiply(tolerance).setScale(4, RoundingMode.HALF_UP);

			BigDecimal minAllowed = orderQty.subtract(toleranceValue);
			BigDecimal maxAllowed = orderQty.add(toleranceValue);

//			if (newTotal.compareTo(maxAllowed) > 0) {
//				throw new IllegalArgumentException("Invoiced quantity must be within tolerance range ("
//						+ minAllowed.setScale(2, RoundingMode.HALF_UP) + " - "
//						+ maxAllowed.setScale(2, RoundingMode.HALF_UP) + ")");
//			}

			// ? Update CO Detail
			coDetail.setInvoicedQtyForDn(newTotal);
			BigDecimal balance = orderQty.subtract(newTotal);
			coDetail.setBalanceQtyForDn(balance);
			coDetail.setStatus(newTotal.compareTo(maxAllowed) == 0 ? "Closed" : "Open");

			coDetailRepo.save(coDetail);
		}

		// =========================
		// 6?? PROCESS EACH DETAIL
		// =========================
		for (DeliveryNoteDetail incoming : deliveryNoteHdr.getDeliveryNoteDetails()) {

			DeliveryNoteDetail target;

			if (incoming.getDeliveryNoteDetailId() != null
					&& existingMap.containsKey(incoming.getDeliveryNoteDetailId())) {
				target = existingMap.get(incoming.getDeliveryNoteDetailId());
			} else {
				target = new DeliveryNoteDetail();
				target.setDeliveryNoteHdr(existingHdr);
			}

			BigDecimal lineQty = incoming.getInvoicedQty() == null ? BigDecimal.ZERO : incoming.getInvoicedQty();

			// Common fields
			target.setRowId(incoming.getRowId());
			target.setProductId(incoming.getProductId());
			target.setProductQuality(incoming.getProductQuality());
			target.setQuantity(incoming.getQuantity());
			target.setGsm(incoming.getGsm());
			target.setSizeA(incoming.getSizeA());
			target.setSizeB(incoming.getSizeB());
			target.setModeOfPackaging(incoming.getModeOfPackaging());

			target.setNoOfBundles(incoming.getNoOfBundles());
			target.setNoOfPallet(incoming.getNoOfPallet());
			target.setNoOfReams(incoming.getNoOfReams());
			target.setNoOfReel(incoming.getNoOfReel());
			target.setAdditionalReams(incoming.getAdditionalReams());

			target.setReamWeight(incoming.getReamWeight());
			target.setPalletWeight(incoming.getPalletWeight());

			target.setExportInvoiceDetailId(incoming.getExportInvoiceDetailId());
			target.setProformaInvoiceDetailId(incoming.getProformaInvoiceDetailId());

			// ? Set totals from computed map
			BigDecimal totalForRow = rowTotals.get(incoming.getRowId());
			target.setDispatchedQty(totalForRow);

			BigDecimal balanceQty = BigDecimal.ZERO;
			if (incoming.getRowId() != null) {
				CoDetail det = coDetailRepo.findById(incoming.getRowId()).get();
				balanceQty = det.getQuantity().subtract(totalForRow);
			}

			target.setBalanceQty(balanceQty);
			target.setInvoicedQty(lineQty);

			// =========================
			// PACKING LIST
			// =========================
			if (target.getPackingListData() == null) {
				target.setPackingListData(new ArrayList<>());
			}

			target.getPackingListData().clear();

			if (incoming.getPackingListData() != null) {
				for (PackingListData pack : incoming.getPackingListData()) {

					PackingListData newPack = new PackingListData();
					newPack.setDeliveryNoteDetail(target);
					newPack.setReelNo(pack.getReelNo());
					newPack.setReelWeight(pack.getReelWeight());

					target.getPackingListData().add(newPack);
				}
			}

			updatedDetails.add(target);
		}

		// =========================
		// 7?? UPDATE CO HEADER STATUS
		// =========================
		if (deliveryNoteHdr.getRowId() != null) {

			List<CoDetail> coDetails = coDetailRepo.findByCoHdr_rowId(deliveryNoteHdr.getRowId());

			boolean allClosed = coDetails.stream().allMatch(cd -> cd.getInvoicedQtyForDn() != null
					&& cd.getInvoicedQtyForDn().compareTo(cd.getQuantity()) == 0);

			CoHdr hdr = coHdrRepo.findById(deliveryNoteHdr.getRowId())
					.orElseThrow(() -> new RuntimeException("Co header not found"));

			hdr.setDnStatus(allClosed ? "Closed" : "Open");
			coHdrRepo.save(hdr);
		}

		// =========================
		// 8?? FINAL SAVE
		// =========================
		existingHdr.getDeliveryNoteDetails().clear();
		existingHdr.getDeliveryNoteDetails().addAll(updatedDetails);

		existingHdr.setStatusMaster(null);

		return deliveryNoteHdrRepo.save(existingHdr);
	}

//	@Transactional
//	public DeliveryNoteHdr updateDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) {
//
//		DeliveryNoteHdr existingHdr = deliveryNoteHdrRepo.findById(deliveryNoteHdr.getDeliveryNoteHdrId())
//				.orElseThrow(() -> new IllegalArgumentException("Delivery Note Hdr Id Not Found"));
//
//		// =========================
//		// 1?? UPDATE HEADER
//		// =========================
//		existingHdr.setProformaInvoiceHdrId(deliveryNoteHdr.getProformaInvoiceHdrId());
//		existingHdr.setRowId(deliveryNoteHdr.getRowId());
//		existingHdr.setProductCategoryId(deliveryNoteHdr.getProductCategoryId());
//		existingHdr.setDealerDirectCustomer(deliveryNoteHdr.getDealerDirectCustomer());
//		existingHdr.setCustomer(deliveryNoteHdr.getCustomer());
//		existingHdr.setBillTo(deliveryNoteHdr.getBillTo());
//		existingHdr.setPaymentTerms(deliveryNoteHdr.getPaymentTerms());
//		existingHdr.setDespatchedThrough(deliveryNoteHdr.getDespatchedThrough());
//		existingHdr.setDeliveryAddress(deliveryNoteHdr.getDeliveryAddress());
//		existingHdr.setDeliveryAddress1(deliveryNoteHdr.getDeliveryAddress1());
//		existingHdr.setDestination(deliveryNoteHdr.getDestination());
//		existingHdr.setCountry(deliveryNoteHdr.getCountry());
//		existingHdr.setFlightNo(deliveryNoteHdr.getFlightNo());
//		existingHdr.setPortOfLoading(deliveryNoteHdr.getPortOfLoading());
//		existingHdr.setPortOfShipment(deliveryNoteHdr.getPortOfShipment());
//		existingHdr.setTermsOfDelivery(deliveryNoteHdr.getTermsOfDelivery());
//		existingHdr.setPortOfDischarge(deliveryNoteHdr.getPortOfDischarge());
//
//		// =========================
//		// ? TOLERANCE (HEADER LEVEL)
//		// =========================
//		BigDecimal tolerance = (deliveryNoteHdr.getTolerance() != null && !deliveryNoteHdr.getTolerance().isEmpty())
//				? new BigDecimal(deliveryNoteHdr.getTolerance()).divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)
//				: BigDecimal.ZERO;
//
//		// =========================
//		// 2?? EXISTING DETAIL MAP
//		// =========================
//		Map<Long, DeliveryNoteDetail> existingDetailMap = existingHdr.getDeliveryNoteDetails().stream()
//				.filter(d -> d.getDeliveryNoteDetailId() != null)
//				.collect(Collectors.toMap(DeliveryNoteDetail::getDeliveryNoteDetailId, d -> d));
//
//		Set<Long> incomingIds = deliveryNoteHdr.getDeliveryNoteDetails().stream()
//				.filter(d -> d.getDeliveryNoteDetailId() != null).map(DeliveryNoteDetail::getDeliveryNoteDetailId)
//				.collect(Collectors.toSet());
//
//		// =========================
//		// 3?? HANDLE DELETE (REVOKE QTY)
//		// =========================
//		for (DeliveryNoteDetail existingDetail : existingHdr.getDeliveryNoteDetails()) {
//
//			if (existingDetail.getDeliveryNoteDetailId() != null
//					&& !incomingIds.contains(existingDetail.getDeliveryNoteDetailId())
//					&& existingDetail.getRowId() != null) {
//
//				CoDetail det = coDetailRepo.findById(existingDetail.getRowId())
//						.orElseThrow(() -> new RuntimeException("CoDetail not found"));
//
//				BigDecimal revokeQty = existingDetail.getInvoicedQty() == null ? BigDecimal.ZERO
//						: existingDetail.getInvoicedQty();
//
//				BigDecimal currentDnQty = det.getInvoicedQtyForDn() == null ? BigDecimal.ZERO
//						: det.getInvoicedQtyForDn();
//
//				BigDecimal newDnQty = currentDnQty.subtract(revokeQty);
//
//				if (newDnQty.compareTo(BigDecimal.ZERO) < 0) {
//					newDnQty = BigDecimal.ZERO;
//				}
//
//				det.setInvoicedQtyForDn(newDnQty);
//				det.setBalanceQtyForDn(det.getQuantity().subtract(newDnQty));
//				det.setStatus(newDnQty.compareTo(det.getQuantity()) == 0 ? "Closed" : "Open");
//
//				coDetailRepo.save(det);
//			}
//		}
//
//		// =========================
//		// 4?? ADD / UPDATE DETAILS
//		// =========================
//		List<DeliveryNoteDetail> updatedDetails = new ArrayList<>();
//
//		for (DeliveryNoteDetail incomingDetail : deliveryNoteHdr.getDeliveryNoteDetails()) {
//
//			DeliveryNoteDetail targetDetail;
//
//			if (incomingDetail.getDeliveryNoteDetailId() != null
//					&& existingDetailMap.containsKey(incomingDetail.getDeliveryNoteDetailId())) {
//
//				targetDetail = existingDetailMap.get(incomingDetail.getDeliveryNoteDetailId());
//
//			} else {
//
//				targetDetail = new DeliveryNoteDetail();
//				targetDetail.setDeliveryNoteHdr(existingHdr);
//			}
//
//			BigDecimal newLineQty = incomingDetail.getInvoicedQty() == null ? BigDecimal.ZERO
//					: incomingDetail.getInvoicedQty();
//
//			// =========================
//			// COMMON FIELDS
//			// =========================
//			targetDetail.setRowId(incomingDetail.getRowId());
//			targetDetail.setProductQuality(incomingDetail.getProductQuality());
//			targetDetail.setProductId(incomingDetail.getProductId());
//			targetDetail.setQuantity(incomingDetail.getQuantity());
//			targetDetail.setGsm(incomingDetail.getGsm());
//			targetDetail.setSizeA(incomingDetail.getSizeA());
//			targetDetail.setSizeB(incomingDetail.getSizeB());
//			targetDetail.setModeOfPackaging(incomingDetail.getModeOfPackaging());
//			targetDetail.setNoOfBundles(incomingDetail.getNoOfBundles());
//			targetDetail.setNoOfPallet(incomingDetail.getNoOfPallet());
//			targetDetail.setNoOfReams(incomingDetail.getNoOfReams());
//			targetDetail.setNoOfReel(incomingDetail.getNoOfReel());
//			targetDetail.setReamWeight(incomingDetail.getReamWeight());
//			targetDetail.setPalletWeight(incomingDetail.getPalletWeight());
//			targetDetail.setExportInvoiceDetailId(incomingDetail.getExportInvoiceDetailId());
//			targetDetail.setProformaInvoiceDetailId(incomingDetail.getProformaInvoiceDetailId());
//
////			// =========================
////			// CALCULATE TOTAL DISPATCHED
////			// =========================
//			BigDecimal totalDispatched = deliveryNoteDetailRepo.getTotalDispatchedQty(incomingDetail.getRowId());
//
//			if (totalDispatched == null) {
//				totalDispatched = BigDecimal.ZERO;
//			}
//
//			BigDecimal oldLineQty = targetDetail.getDeliveryNoteDetailId() != null
//					? (targetDetail.getInvoicedQty() == null ? BigDecimal.ZERO : targetDetail.getInvoicedQty())
//					: BigDecimal.ZERO;
//
//			BigDecimal newTotalDispatched = totalDispatched.subtract(oldLineQty).add(newLineQty);
//
//			// =========================
//			// UPDATE ALL SPLIT LINES
//			// =========================
//			List<DeliveryNoteDetail> splitLines = deliveryNoteDetailRepo.findByRowId(incomingDetail.getRowId());
//
//			if (splitLines != null && !splitLines.isEmpty()) {
//
//				for (DeliveryNoteDetail det : splitLines) {
//					det.setDispatchedQty(newTotalDispatched);
//				}
//
//				deliveryNoteDetailRepo.saveAll(splitLines);
//			}
//
//			targetDetail.setDispatchedQty(newTotalDispatched);
//
//			// =========================
//			// UPDATE CO DETAIL
//			// =========================
//			BigDecimal balanceQty = BigDecimal.ZERO;
//
//			if (incomingDetail.getRowId() != null) {
//
//				CoDetail det = coDetailRepo.findById(incomingDetail.getRowId())
//						.orElseThrow(() -> new RuntimeException("CoDetail not found"));
//
//				BigDecimal orderQtyFromDb = det.getQuantity();
//
//				BigDecimal toleranceValue = orderQtyFromDb.multiply(tolerance).setScale(4, RoundingMode.HALF_UP);
//
//				BigDecimal minAllowedQty = orderQtyFromDb.subtract(toleranceValue);
//				BigDecimal maxAllowedQty = orderQtyFromDb.add(toleranceValue);
//
//				if (newTotalDispatched.compareTo(minAllowedQty) < 0
//						|| newTotalDispatched.compareTo(maxAllowedQty) > 0) {
//
//					throw new IllegalArgumentException("Invoiced quantity must be within tolerance range ("
//							+ minAllowedQty.setScale(2, RoundingMode.HALF_UP) + " - "
//							+ maxAllowedQty.setScale(2, RoundingMode.HALF_UP) + ")");
//				}
//
////				if (newTotalDispatched.compareTo(det.getQuantity()) > 0) {
////
////					throw new IllegalArgumentException("Invoiced quantity cannot be greater than ordered quantity");
////				}
//
//				det.setInvoicedQtyForDn(newTotalDispatched);
//
//				balanceQty = det.getQuantity().subtract(newTotalDispatched);
//
//				det.setBalanceQtyForDn(balanceQty);
//
//				det.setStatus(newTotalDispatched.compareTo(maxAllowedQty) == 0 ? "Closed" : "Open");
//
//				coDetailRepo.save(det);
//			}
//
//			targetDetail.setBalanceQty(balanceQty);
//			targetDetail.setInvoicedQty(newLineQty);
//
//			// =========================
//			// PACKING LIST UPDATE
//			// =========================
////			List<PackingListData> updatedPacking = new ArrayList<>();
////
////			if (incomingDetail.getPackingListData() != null) {
////
////				for (PackingListData pack : incomingDetail.getPackingListData()) {
////
////					PackingListData targetPack = new PackingListData();
////
////					targetPack.setDeliveryNoteDetail(targetDetail);
////					targetPack.setReelNo(pack.getReelNo());
////					targetPack.setReelWeight(pack.getReelWeight());
////
////					updatedPacking.add(targetPack);
////				}
////			}
//
//			if (targetDetail.getPackingListData() == null) {
//				targetDetail.setPackingListData(new ArrayList<>());
//			}
//
//			// CLEAR existing (this triggers orphan removal safely)
//			targetDetail.getPackingListData().clear();
//
//			if (incomingDetail.getPackingListData() != null) {
//				for (PackingListData pack : incomingDetail.getPackingListData()) {
//
//					PackingListData targetPack = new PackingListData();
//					targetPack.setDeliveryNoteDetail(targetDetail);
//					targetPack.setReelNo(pack.getReelNo());
//					targetPack.setReelWeight(pack.getReelWeight());
//
//					targetDetail.getPackingListData().add(targetPack);
//				}
//			}
//
//			updatedDetails.add(targetDetail);
//		}
//
//		// =========================
//		// 5?? UPDATE CO HEADER STATUS
//		// =========================
//		if (deliveryNoteHdr.getRowId() != null) {
//
//			List<CoDetail> coDetails = coDetailRepo.findByCoHdr_rowId(deliveryNoteHdr.getRowId());
//
//			boolean allClosed = coDetails.stream().allMatch(cd -> cd.getInvoicedQtyForDn() != null
//					&& cd.getInvoicedQtyForDn().compareTo(cd.getQuantity()) == 0);
//
//			CoHdr hdr = coHdrRepo.findById(deliveryNoteHdr.getRowId())
//					.orElseThrow(() -> new RuntimeException("Co header not found"));
//
//			hdr.setDnStatus(allClosed ? "Closed" : "Open");
//
//			coHdrRepo.save(hdr);
//		}
//
//		// =========================
//		// 6?? FINAL SAVE
//		// =========================
//		existingHdr.getDeliveryNoteDetails().clear();
//		existingHdr.getDeliveryNoteDetails().addAll(updatedDetails);
//
//		existingHdr.setStatusMaster(null);
//
//		return deliveryNoteHdrRepo.save(existingHdr);
//	}

	public String cancelDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		DeliveryNoteHdr existingDeliveryNoteHdr = deliveryNoteHdrRepo.findById(deliveryNoteHdr.getDeliveryNoteHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Delivery Note Hdr Id Not Found"));
		existingDeliveryNoteHdr.setExportInvoiceStatusId(40l);
		existingDeliveryNoteHdr.setCancelledByForDn(userName);
		existingDeliveryNoteHdr.setCancelledDateForDn(LocalDate.now());
		existingDeliveryNoteHdr.setCancelRemarksForDn(deliveryNoteHdr.getCancelRemarksForDn());
		deliveryNoteHdrRepo.save(existingDeliveryNoteHdr);
		return "Delivery Note Cancelled Successfully";
	}

	public List<DeliveryNoteHdr> searchDeliveryNote(DeliveryNoteHdr deliveryNoteHdr) {
		boolean flag = false;

		if (deliveryNoteHdr == null)
			return Collections.emptyList();

		List<Specification<DeliveryNoteHdr>> specs = new ArrayList<>();

		if (deliveryNoteHdr.getCustomer() != null && deliveryNoteHdr.getCustomer() > 0) {
			specs.add(DeliveryNoteHdrSpecification.customer(deliveryNoteHdr.getCustomer()));
		}
		if (deliveryNoteHdr.getDealerDirectCustomer() != null && deliveryNoteHdr.getDealerDirectCustomer() > 0) {
			Long dealerId = deliveryNoteHdr.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(DeliveryNoteHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (deliveryNoteHdr.getExportInvoiceStatusId() != null && deliveryNoteHdr.getExportInvoiceStatusId() >= 0) {
			flag = deliveryNoteHdr.getExportInvoiceStatusId() == 40;
			specs.add(DeliveryNoteHdrSpecification.orderStatusId(deliveryNoteHdr.getExportInvoiceStatusId()));
		}
		if (deliveryNoteHdr.getExportOrderStatus() != null && !deliveryNoteHdr.getExportOrderStatus().isEmpty()) {
			specs.add(DeliveryNoteHdrSpecification.orderStatus(deliveryNoteHdr.getExportOrderStatus()));
		}
		if (deliveryNoteHdr.getFromDate() != null) {
			specs.add(DeliveryNoteHdrSpecification.ordFromDate(deliveryNoteHdr.getFromDate()));
		}
		if (deliveryNoteHdr.getProductCategoryId() != null) {
			specs.add(DeliveryNoteHdrSpecification.productCategry(deliveryNoteHdr.getProductCategoryId()));
		}
		if (deliveryNoteHdr.getBillTo() != null && !deliveryNoteHdr.getBillTo().isEmpty()) {
			specs.add(DeliveryNoteHdrSpecification.billTo(deliveryNoteHdr.getBillTo()));
		}
		if (deliveryNoteHdr.getToDate() != null) {
			specs.add(DeliveryNoteHdrSpecification.ordTillDate(deliveryNoteHdr.getToDate()));
		}
		if (!flag) {
			specs.add(DeliveryNoteHdrSpecification.orderStatusNotEqual(40l));
		}

		Specification<DeliveryNoteHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return deliveryNoteHdrRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "deliveryNoteHdrId"));
	}

	public List<LoadOptionsDto> loadDeliveryNoteDTO() {
		return deliveryNoteHdrRepo.findLoadOptions(30l);
	}

	public List<LoadOptionsDto> loadOrderNoDTO(Long proformaInvoiceHdrId) {
		return coHdrRepo.findByProformaInvoiceHdrId(proformaInvoiceHdrId).stream()
				.map(item -> new LoadOptionsDto(item.getRowId(), item.getOrderId())).collect(Collectors.toList());
	}

//	public List<DeliveryNoteDetail> findByProformaInvoiceHdrId(Long proformaInvoiceHdrId) {
//		return deliveryNoteDetailRepo.findByDeliveryNoteHdrProformaInvoiceHdrId(proformaInvoiceHdrId);
//	}
	public List<DeliveryNoteDetail> findByProformaInvoiceHdrId(Long proformaInvoiceHdrId) {

		List<Long> deliveryNoteHdrIds = deliveryNoteHdrRepo
				.findDeliveryNoteHdrIdByProformaInvoiceHdrIdAndExportInvoiceStatusId(proformaInvoiceHdrId, 30L);
		List<DeliveryNoteDetail> details = new ArrayList<DeliveryNoteDetail>();
		if (!deliveryNoteHdrIds.isEmpty()) {
			details = deliveryNoteDetailRepo.findByDeliveryNoteHdr_DeliveryNoteHdrIdIn(deliveryNoteHdrIds);
		}
		// Group by rowId (Co Detail Id) and merge
		Map<Long, DeliveryNoteDetail> groupedMap = new LinkedHashMap<>();

		for (DeliveryNoteDetail detail : details) {
			Long coDetailId = detail.getRowId();

			if (coDetailId == null) {
				// If no rowId, treat each as unique (use deliveryNoteDetailId as key)
				groupedMap.put(detail.getDeliveryNoteDetailId(), detail);
				continue;
			}

			if (groupedMap.containsKey(coDetailId)) {
				DeliveryNoteDetail existing = groupedMap.get(coDetailId);
				mergeDeliveryNoteDetail(existing, detail);
			} else {
				// Clone to avoid mutating the original entity
				groupedMap.put(coDetailId, detail);
			}
		}

		return new ArrayList<>(groupedMap.values());
	}

	public String addCommaSeparatedValues(String existing, String incoming) {

		existing = existing == null ? "" : existing;
		incoming = incoming == null ? "" : incoming;

		String[] existingArr = existing.isEmpty() ? new String[0] : existing.split(",");
		String[] incomingArr = incoming.isEmpty() ? new String[0] : incoming.split(",");

		StringBuilder result = new StringBuilder();

		int max = Math.max(existingArr.length, incomingArr.length);

		for (int i = 0; i < max; i++) {

			int existingVal = 0;
			int incomingVal = 0;

			if (i < existingArr.length && existingArr[i] != null && !existingArr[i].trim().isEmpty()) {
				existingVal = Integer.parseInt(existingArr[i].trim());
			}

			if (i < incomingArr.length && incomingArr[i] != null && !incomingArr[i].trim().isEmpty()) {
				incomingVal = Integer.parseInt(incomingArr[i].trim());
			}

			int sum = existingVal + incomingVal;

			if (i > 0) {
				result.append(",");
			}

			result.append(sum);
		}

		return result.toString();
	}

	public Map<String, String> mergeBundlesByReams(String existingBundles, String existingReams, String incomingBundles,
			String incomingReams) {

		Map<Integer, Integer> reamBundleMap = new LinkedHashMap<>();

		String[] existingBundleArr = existingBundles == null || existingBundles.isEmpty() ? new String[0]
				: existingBundles.split(",");

		String[] existingReamArr = existingReams == null || existingReams.isEmpty() ? new String[0]
				: existingReams.split(",");

		String[] incomingBundleArr = incomingBundles == null || incomingBundles.isEmpty() ? new String[0]
				: incomingBundles.split(",");

		String[] incomingReamArr = incomingReams == null || incomingReams.isEmpty() ? new String[0]
				: incomingReams.split(",");

		// Existing values
		for (int i = 0; i < existingReamArr.length; i++) {

			int ream = Integer.parseInt(existingReamArr[i].trim());

			int bundle = i < existingBundleArr.length ? Integer.parseInt(existingBundleArr[i].trim()) : 0;

			reamBundleMap.put(ream, bundle);
		}

		// Incoming values
		for (int i = 0; i < incomingReamArr.length; i++) {

			int ream = Integer.parseInt(incomingReamArr[i].trim());

			int bundle = i < incomingBundleArr.length ? Integer.parseInt(incomingBundleArr[i].trim()) : 0;

			reamBundleMap.put(ream, reamBundleMap.getOrDefault(ream, 0) + bundle);
		}

		StringBuilder bundleResult = new StringBuilder();
		StringBuilder reamResult = new StringBuilder();

		for (Map.Entry<Integer, Integer> entry : reamBundleMap.entrySet()) {

			if (bundleResult.length() > 0) {
				bundleResult.append(",");
				reamResult.append(",");
			}

			reamResult.append(entry.getKey());
			bundleResult.append(entry.getValue());
		}

		Map<String, String> result = new HashMap<>();
		result.put("bundles", bundleResult.toString());
		result.put("reams", reamResult.toString());

		return result;
	}

	public StreamingResponseBody writeDeliveryNoteExcel(DeliveryNoteHdr deliveryNoteHdr) {
		List<DeliveryNoteHdr> deliveryNotes = new ArrayList<>();

		if (deliveryNoteHdr.getFromDate() != null || deliveryNoteHdr.getToDate() != null
				|| deliveryNoteHdr.getCustomer() != null) {

			deliveryNotes = searchDeliveryNote(deliveryNoteHdr);

		} else {
			deliveryNotes = deliveryNoteHdrRepo.findAll();
		}

		Workbook book = new XSSFWorkbook();

		CellStyle headerStyle = book.createCellStyle();
		org.apache.poi.ss.usermodel.Font headerFont = book.createFont();
		headerFont.setBold(true);
		headerStyle.setFont(headerFont);
		headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.GREY_25_PERCENT.getIndex());
		headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

		CellStyle decimalStyle = book.createCellStyle();
		decimalStyle.setDataFormat(book.createDataFormat().getFormat("0.00"));

		CreationHelper creationHelper = book.getCreationHelper();
		CellStyle dateCellStyle = book.createCellStyle();
		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));

		try {
			Sheet sheet = book.createSheet("Delivery Note");

			String[] headers = { "Delivery Note No", "Delivery Date", "Customer Name", "Customer Address", "Consignee",
					"Despatched Through", "Destination", "Country", "Vehicle/Flight No", "Port Of Loading",
					"Port Of Discharge", "Terms Of Delivery", "Item Name", "GSM", "Size A", "Size B", "UOM", "Quantity",
					"Balance Qty", "Unit" };

			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			for (DeliveryNoteHdr hdr : deliveryNotes) {
				if (hdr.getDeliveryNoteDetails() != null) {
					for (DeliveryNoteDetail detail : hdr.getDeliveryNoteDetails()) {
						Row row = sheet.createRow(rowNum++);

						// Header Fields
						setCellValue(row, 0, hdr.getDeliveryNoteNo());
						setCellValueForDate(row, 1, hdr.getDeliveryDate(), dateCellStyle, dateCellStyle);
						setCellValue(row, 2, hdr.getCustomers() != null ? hdr.getCustomers().getCustomerName() : "");
						setCellValue(row, 3, hdr.getDeliveryAddress());
						setCellValue(row, 4, hdr.getConsignee());
						setCellValue(row, 5, hdr.getDespatchedThrough());
						setCellValue(row, 6, hdr.getDestination());
						setCellValue(row, 7, hdr.getCountry());
						setCellValue(row, 8, hdr.getFlightNo());
						setCellValue(row, 9, hdr.getPortOfLoading());
						setCellValue(row, 10, hdr.getPortOfDischarge());
						setCellValue(row, 11, hdr.getTermsOfDelivery());

						// Detail Fields
						setCellValue(row, 12, detail.getProductQuality());
						setCellValueForNumber(row, 13, detail.getGsm() != null ? detail.getGsm().doubleValue() : 0.0,
								decimalStyle, hdr.getProductCategoryId());
						setCellValueForNumber(row, 14,
								detail.getSizeA() != null ? detail.getSizeA().doubleValue() : 0.0, decimalStyle,
								hdr.getProductCategoryId());
						setCellValueForNumber(row, 15,
								detail.getSizeB() != null ? detail.getSizeB().doubleValue() : 0.0, decimalStyle,
								hdr.getProductCategoryId());
						setCellValue(row, 16, detail.getUom());
						setCellValueForNumber(row, 17,
								detail.getQuantity() != null ? detail.getQuantity().doubleValue() : 0.0, decimalStyle,
								hdr.getProductCategoryId());
						setCellValueForNumber(row, 18,
								detail.getBalanceQty() != null ? detail.getBalanceQty().doubleValue() : 0.0,
								decimalStyle, hdr.getProductCategoryId());
						setCellValue(row, 19, detail.getUnit());
					}
				}
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return outputstream -> {
			try {
				book.write(outputstream);
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				book.close();
			}
		};
	}
	private void setCellValueForNumber(Row row, int colIndex, Object value, CellStyle decimalStyle,
			Long productCategoryId) {

		Cell cell = row.createCell(colIndex);

		double number = 0.0;

		try {
			if (value == null) {
				number = 0.0;
			} else if (value instanceof BigDecimal) {
				number = ((BigDecimal) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
			} else if (value instanceof Double) {
				number = BigDecimal.valueOf((Double) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
			} else if (value instanceof Integer) {
				number = BigDecimal.valueOf((Integer) value).setScale(2, RoundingMode.HALF_UP).doubleValue();
			} else {
				number = new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP).doubleValue();
			}
		} catch (Exception e) {
			number = 0.0;
		}

		cell.setCellValue(number);
		if (productCategoryId == 2)
			cell.setCellStyle(decimalStyle); // ?? forces 2 decimal display
	}

	
	private CellStyle createHeaderStyle(Workbook book) {
		CellStyle style = book.createCellStyle();
		Font font = book.createFont();
		font.setBold(true);
		font.setColor(IndexedColors.BLACK.getIndex());
		style.setFont(font);
		style.setAlignment(HorizontalAlignment.CENTER);
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		style.setBorderBottom(BorderStyle.THIN);
		style.setBorderTop(BorderStyle.THIN);
		style.setBorderLeft(BorderStyle.THIN);
		style.setBorderRight(BorderStyle.THIN);
		return style;
	}

	private void setCellValue(Row row, int colIndex, Object value) {
		Cell cell = row.createCell(colIndex);
		if (value == null) {
			cell.setCellValue("");
		} else {
			cell.setCellValue(value.toString());
		}
	}

	private void setCellValueForDate(Row row, int colIndex, Object value, CellStyle dateCellStyle,
			CellStyle dateTimeCellStyle) {
		Cell cell = row.createCell(colIndex);

		if (value == null) {
			cell.setBlank();
			return;
		}

		if (value instanceof LocalDateTime) {
			cell.setCellValue(java.sql.Timestamp.valueOf((LocalDateTime) value));
			cell.setCellStyle(dateTimeCellStyle);
		} else if (value instanceof LocalDate) {
			cell.setCellValue(java.sql.Date.valueOf((LocalDate) value));
			cell.setCellStyle(dateCellStyle);
		} else {
			cell.setCellValue(value.toString());
		}
	}

	public Map<String, String> mergePalletsByReams(String existingPallets, String existingReams, String incomingPallets,
			String incomingReams) {

		Map<Integer, Integer> reamPalletMap = new LinkedHashMap<>();

		String[] existingPalletArr = existingPallets == null || existingPallets.isEmpty() ? new String[0]
				: existingPallets.split(",");

		String[] existingReamArr = existingReams == null || existingReams.isEmpty() ? new String[0]
				: existingReams.split(",");

		String[] incomingPalletArr = incomingPallets == null || incomingPallets.isEmpty() ? new String[0]
				: incomingPallets.split(",");

		String[] incomingReamArr = incomingReams == null || incomingReams.isEmpty() ? new String[0]
				: incomingReams.split(",");

		// Existing
		for (int i = 0; i < existingReamArr.length; i++) {

			int ream = Integer.parseInt(existingReamArr[i].trim());

			int pallet = i < existingPalletArr.length ? Integer.parseInt(existingPalletArr[i].trim()) : 0;

			reamPalletMap.put(ream, pallet);
		}

		// Incoming
		for (int i = 0; i < incomingReamArr.length; i++) {

			int ream = Integer.parseInt(incomingReamArr[i].trim());

			int pallet = i < incomingPalletArr.length ? Integer.parseInt(incomingPalletArr[i].trim()) : 0;

			reamPalletMap.put(ream, reamPalletMap.getOrDefault(ream, 0) + pallet);
		}

		StringBuilder palletResult = new StringBuilder();
		StringBuilder reamResult = new StringBuilder();

		for (Map.Entry<Integer, Integer> entry : reamPalletMap.entrySet()) {

			if (palletResult.length() > 0) {
				palletResult.append(",");
				reamResult.append(",");
			}

			reamResult.append(entry.getKey());
			palletResult.append(entry.getValue());
		}

		Map<String, String> result = new HashMap<>();
		result.put("pallets", palletResult.toString());
		result.put("reams", reamResult.toString());

		return result;
	}

	public Map<String, String> mergeBulkPallets(String existingPallets, String incomingPallets) {

		String[] existingArr = existingPallets == null || existingPallets.isEmpty() ? new String[0]
				: existingPallets.split(",");

		String[] incomingArr = incomingPallets == null || incomingPallets.isEmpty() ? new String[0]
				: incomingPallets.split(",");

		StringBuilder palletResult = new StringBuilder();

		int max = Math.max(existingArr.length, incomingArr.length);

		for (int i = 0; i < max; i++) {

			int existingVal = i < existingArr.length ? Integer.parseInt(existingArr[i].trim()) : 0;

			int incomingVal = i < incomingArr.length ? Integer.parseInt(incomingArr[i].trim()) : 0;

			int sum = existingVal + incomingVal;

			if (i > 0) {
				palletResult.append(",");
			}

			palletResult.append(sum);
		}

		Map<String, String> result = new HashMap<>();
		result.put("pallets", palletResult.toString());

		return result;
	}

	private void mergeDeliveryNoteDetail(DeliveryNoteDetail existing, DeliveryNoteDetail incoming) {
		// Sum BigDecimal fields (null-safe)
//		existing.setQuantity(safeAdd(existing.getQuantity(), incoming.getQuantity()));
//		existing.setDispatchedQty(safeAdd(existing.getDispatchedQty(), incoming.getDispatchedQty()));
		existing.setInvoicedQty(safeAdd(existing.getInvoicedQty(), incoming.getInvoicedQty()));
		existing.setBalanceQty(safeAdd(existing.getBalanceQty(), incoming.getBalanceQty()));
		if ("Bundle".equalsIgnoreCase(existing.getModeOfPackaging())) {
			Map<String, String> mergedBundles = mergeBundlesByReams(existing.getNoOfBundles(), existing.getNoOfReams(),
					incoming.getNoOfBundles(), incoming.getNoOfReams());

			existing.setNoOfBundles(mergedBundles.get("bundles"));
			existing.setNoOfReams(mergedBundles.get("reams"));
		} else if ("Pallet".equalsIgnoreCase(existing.getModeOfPackaging())) {
			Map<String, String> mergedPallets = mergePalletsByReams(existing.getNoOfPallet(), existing.getNoOfReams(),
					incoming.getNoOfPallet(), incoming.getNoOfReams());

			existing.setNoOfPallet(mergedPallets.get("pallets"));
			existing.setNoOfReams(mergedPallets.get("reams"));
		} else if ("Bulk Pallet".equalsIgnoreCase(existing.getModeOfPackaging())) {
			Map<String, String> mergedBulkPallets = mergeBulkPallets(existing.getNoOfPallet(),
					incoming.getNoOfPallet());

			existing.setNoOfPallet(mergedBulkPallets.get("pallets"));
		} else {
			existing.setNoOfBundles(addCommaSeparatedValues(existing.getNoOfBundles(), incoming.getNoOfBundles()));
			existing.setNoOfPallet(addCommaSeparatedValues(existing.getNoOfPallet(), incoming.getNoOfPallet()));
		}

//		existing.setNoOfReams(safeAdd(existing.getNoOfReams(), incoming.getNoOfReams()));
		existing.setAdditionalReams(safeAdd(existing.getAdditionalReams(), incoming.getAdditionalReams()));

		existing.setNoOfReel(safeAdd(existing.getNoOfReel(), incoming.getNoOfReel()));
//		existing.setReamWeight(safeAdd(existing.getReamWeight(), incoming.getReamWeight()));
//		existing.setPalletWeight(safeAdd(existing.getPalletWeight(), incoming.getPalletWeight()));
//		existing.setIncentiveAmount(safeAdd(existing.getIncentiveAmount(), incoming.getIncentiveAmount()));

		// Sum Double fields (null-safe)
		existing.setNetAmt(safeAddDouble(existing.getNetAmt(), incoming.getNetAmt()));
		existing.setTotalAmt(safeAddDouble(existing.getTotalAmt(), incoming.getTotalAmt()));
		existing.setOrderPrice(safeAddDouble(existing.getOrderPrice(), incoming.getOrderPrice()));

		// Merge packing list data
		if (incoming.getPackingListData() != null && !incoming.getPackingListData().isEmpty()) {
			if (existing.getPackingListData() == null) {
				existing.setPackingListData(new ArrayList<>());
			}
			existing.getPackingListData().addAll(incoming.getPackingListData());
		}
	}

//	private DeliveryNoteDetail cloneDeliveryNoteDetail(DeliveryNoteDetail source) {
//		DeliveryNoteDetail clone = new DeliveryNoteDetail();
//
//		// Identity & reference fields
//		clone.setDeliveryNoteDetailId(source.getDeliveryNoteDetailId());
//		clone.setRowId(source.getRowId());
//		clone.setProformaInvoiceDetailId(source.getProformaInvoiceDetailId());
//		clone.setExportInvoiceDetailId(source.getExportInvoiceDetailId());
//		clone.setDeliveryNoteHdr(source.getDeliveryNoteHdr());
//		clone.setProduct(source.getProduct());
//		clone.setProductId(source.getProductId());
//		clone.setSubProductId(source.getSubProductId());
//
//		// Product / spec fields (take from first occurrence)
//		clone.setProductQuality(source.getProductQuality());
//		clone.setProductCode(source.getProductCode());
//		clone.setItemCode(source.getItemCode());
//		clone.setNomenclature(source.getNomenclature());
//		clone.setHsnCode(source.getHsnCode());
//		clone.setGsm(source.getGsm());
//		clone.setSizeA(source.getSizeA());
//		clone.setSizeB(source.getSizeB());
//		clone.setSizeA1(source.getSizeA1());
//		clone.setSizeB1(source.getSizeB1());
//		clone.setGrain(source.getGrain());
//		clone.setColorShade(source.getColorShade());
//		clone.setUnit(source.getUnit());
//		clone.setUom(source.getUom());
//		clone.setModeOfPacking(source.getModeOfPacking());
//		clone.setModeOfPackaging(source.getModeOfPackaging());
//		clone.setPckType(source.getPckType());
//		clone.setNoOfSheets(source.getNoOfSheets());
//		clone.setCoreID(source.getCoreID());
//		clone.setReamOD(source.getReamOD());
//		clone.setBaseGsr(source.getBaseGsr());
//		clone.setTax(source.getTax());
//		clone.setGst(source.getGst());
//		clone.setSpecStatus(source.getSpecStatus());
//		clone.setStatus(source.getStatus());
//		clone.setConversionPoint(source.getConversionPoint());
//		clone.setLineItemNo(source.getLineItemNo());
//		clone.setComments(source.getComments());
//		clone.setSpecialInstructions(source.getSpecialInstructions());
//		clone.setCrDate(source.getCrDate());
//		clone.setCcDate(source.getCcDate());
//
//		// Pricing fields
//		clone.setExportPrice(source.getExportPrice());
//		clone.setBillingRate(source.getBillingRate());
//		clone.setStdPrice(source.getStdPrice());
//		clone.setFreightRebate(source.getFreightRebate());
//		clone.setReelRebate(source.getReelRebate());
//		clone.setDealerDiscount(source.getDealerDiscount());
//		clone.setAddDiscount(source.getAddDiscount());
//		clone.setOrderPrice(source.getOrderPrice());
//		clone.setRate(source.getRate());
//		clone.setPer(source.getPer());
//		clone.setDescription(source.getDescription());
//		clone.setDiscountPercentage(source.getDiscountPercentage());
//
//		// Summable fields  copy as-is (will be summed on merge)
//		clone.setQuantity(source.getQuantity());
//		clone.setDispatchedQty(source.getDispatchedQty());
//		clone.setInvoicedQty(source.getInvoicedQty());
//		clone.setBalanceQty(source.getBalanceQty());
//		clone.setNoOfBundles(source.getNoOfBundles());
//		clone.setNoOfReams(source.getNoOfReams());
//		clone.setAdditionalReams(source.getAdditionalReams());
//		clone.setNoOfPallet(source.getNoOfPallet());
//		clone.setNoOfReel(source.getNoOfReel());
//		clone.setReamWeight(source.getReamWeight());
//		clone.setPalletWeight(source.getPalletWeight());
//		clone.setIncentiveAmount(source.getIncentiveAmount());
//		clone.setNetAmt(source.getNetAmt());
//		clone.setTotalAmt(source.getTotalAmt());
//
//		// Packing list  shallow copy list reference
//		clone.setPackingListData(
//				source.getPackingListData() != null ? new ArrayList<>(source.getPackingListData()) : new ArrayList<>());
//
//		return clone;
//	}

	// -- Null-safe helpers ------------------------------------------------------

	private BigDecimal safeAdd(BigDecimal a, BigDecimal b) {
		if (a == null && b == null)
			return null;
		if (a == null)
			return b;
		if (b == null)
			return a;
		return a.add(b);
	}

	private Double safeAddDouble(Double a, Double b) {
		if (a == null && b == null)
			return null;
		if (a == null)
			return b;
		if (b == null)
			return a;
		return a + b;
	}

	public List<ConsolidatedDc> getConsolidatedDeliveryNote() {
		LocalDate today = LocalDate.now();
		LocalDate oneMonthAgo = today.minusMonths(1);

		List<DeliveryNoteHdr> deliveryNotes = deliveryNoteHdrRepo
				.findByDeliveryDateBetweenOrderByDeliveryNoteHdrIdDesc(oneMonthAgo, today);

		Map<Long, ConsolidatedDc> groupedMap = new LinkedHashMap<>();

		for (DeliveryNoteHdr hdr : deliveryNotes) {

			Long proformaId = hdr.getProformaInvoiceHdr().getProformaInvoiceHdrId();
			List<ProformaInvoiceDetail> proformaDet = new ArrayList<ProformaInvoiceDetail>();

			ConsolidatedDc dto = groupedMap.getOrDefault(proformaId, new ConsolidatedDc());
			proformaDet = proformaInvoiceDetailRepo.findByProformaInvoiceHdrId(proformaId);

			// Basic Details
			dto.setProformaNo(hdr.getProformaInvoiceHdr().getProformaNo());

			dto.setProformaDate(hdr.getProformaInvoiceHdr().getProformaDate());

			dto.setDealerName(hdr.getProformaInvoiceHdr().getDealers().getCustomerName());

			dto.setConsignee(hdr.getConsignee() != null ? hdr.getConsignee() : "");

			dto.setGroupName(hdr.getProductGroupMaster() != null ? hdr.getProductGroupMaster().getGroupName() : "");

			// Proforma Qty
			BigDecimal proformaQty = BigDecimal.ZERO;
//			if (dto.getProformaQty() == null) {
			proformaQty = proformaQty.add(proformaDet.size() > 0 ? proformaDet.stream()
					.map(item -> item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity())
					.reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
//			} else {
//				proformaQty = dto.getProformaQty();
//			}

			dto.setProformaQty(proformaQty);

			// Consolidated DC Qty
			BigDecimal dcQty = dto.getQuantity() == null ? BigDecimal.ZERO : dto.getQuantity();

			BigDecimal deliveryQty = hdr.getDeliveryNoteDetails().stream()
					.map(item -> item.getInvoicedQty() == null ? BigDecimal.ZERO : item.getInvoicedQty())
					.reduce(BigDecimal.ZERO, BigDecimal::add);

			dto.setQuantity(dcQty.add(deliveryQty));

			groupedMap.put(proformaId, dto);
		}

		return new ArrayList<>(groupedMap.values());
	}

	public List<ConsolidatedDc> searchConsolidatedDeliveryNote(DeliveryNoteHdr hdr) {

		Specification<DeliveryNoteHdr> spec = Specification
				.where(DeliveryNoteHdrSpecification.ordFromDate(hdr.getFromDate()))
				.and(DeliveryNoteHdrSpecification.ordTillDate(hdr.getToDate()))
				.and(DeliveryNoteHdrSpecification.UnitFind(hdr.getUnit()))
				.and(DeliveryNoteHdrSpecification.dealerDirectCustomer(hdr.getDealerDirectCustomer()))
				.and(DeliveryNoteHdrSpecification.customer(hdr.getCustomer()));

		List<DeliveryNoteHdr> deliveryNotes = deliveryNoteHdrRepo.findAll(spec);

		return deliveryNotes.stream().map(dn -> {
			ConsolidatedDc dto = new ConsolidatedDc();

			dto.setProformaNo(dn.getProformaInvoiceHdr() != null ? dn.getProformaInvoiceHdr().getProformaNo() : null);

			dto.setProformaDate(
					dn.getProformaInvoiceHdr() != null ? dn.getProformaInvoiceHdr().getProformaDate() : null);

			dto.setDealerName(dn.getDealers() != null ? dn.getDealers().getCustomerName() : null);

			dto.setConsignee(dn.getConsignee());

			dto.setGroupName(hdr.getProductGroupMaster() != null ? hdr.getProductGroupMaster().getGroupName() : "");

			dto.setQuantity(dn.getDeliveryNoteDetails() == null ? BigDecimal.ZERO
					: dn.getDeliveryNoteDetails().stream().map(DeliveryNoteDetail::getQuantity).filter(Objects::nonNull)
							.reduce(BigDecimal.ZERO, BigDecimal::add));

			dto.setProformaQty(BigDecimal.ZERO);

			return dto;
		}).collect(Collectors.toList());
	}
}
