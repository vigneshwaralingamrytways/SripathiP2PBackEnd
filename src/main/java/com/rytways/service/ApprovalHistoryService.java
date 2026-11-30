package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.Categories.ActiveStatus;
import com.rytways.Categories.InvoiceStatus;
import com.rytways.Categories.PoMasterStatus;
import com.rytways.Categories.PurReqStatus;
import com.rytways.Categories.StoresReqStatus;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.BudgetAmount;
import com.rytways.model.CoDetail;
import com.rytways.model.CustomerMaster;
import com.rytways.model.DeliveryNoteHdr;
import com.rytways.model.ExportInvoiceHdr;
import com.rytways.model.Invoice;
import com.rytways.model.InvoiceDetail;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.MaterialRequestItems;
import com.rytways.model.PoItems;
import com.rytways.model.PoMaster;
import com.rytways.model.PoPrMap;
import com.rytways.model.PriceListMapping;
import com.rytways.model.PriceListMasters;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.PurchaseRequest;
import com.rytways.model.QcComplaintDetailTransaction;
import com.rytways.model.QcComplaintDetails;
import com.rytways.model.QcComplaintHdr;
import com.rytways.model.QcComplaintHdrTransaction;
import com.rytways.model.RfqHdr;
import com.rytways.model.StoresRequest;
import com.rytways.model.StoresRequestItems;
import com.rytways.model.Users;
import com.rytways.model.WeighBridgeDetails;
import com.rytways.repository.ApprovalAuthoritiesRepo;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.DeliveryNoteHdrRepo;
import com.rytways.repository.ExportInvoiceHdrRepo;
import com.rytways.repository.InvoiceHdrRepo;
import com.rytways.repository.InvoiceRepository;
import com.rytways.repository.MaterialRequestItemsRepo;
import com.rytways.repository.PoItemsRepository;
import com.rytways.repository.PoMasterRepository;
import com.rytways.repository.PoPrMapRepo;
import com.rytways.repository.PriceListMappingRepo;
import com.rytways.repository.PriceListMastersRepo;
import com.rytways.repository.ProformaInvoiceHdrRepo;
import com.rytways.repository.PurchaseRequestRepo;
import com.rytways.repository.QcComplaintDetailRepo;
import com.rytways.repository.QcComplaintDetailTransactionRepo;
import com.rytways.repository.QcComplaintHdrRepo;
import com.rytways.repository.QcComplaintHdrTransactionRepo;
import com.rytways.repository.RfqHdrRepo;
import com.rytways.repository.StoresRequestItemsRepo;
import com.rytways.repository.StoresRequestRepo;
import com.rytways.repository.UserRepository;
import com.rytways.repository.WeighBridgeDetailsRepo;
import com.rytways.security.SecurityUtils;

@Component
@Service
@Transactional
public class ApprovalHistoryService {
	@Autowired
	private ApprovalsHistoryRepo approvalHistRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private PurchaseRequestService purchaseReqService;

	@Autowired
	private PurchaseRequestRepo purchaseReqRepo;

	@Autowired
	private ApprovalAuthoritiesRepo approvalAuthRepo;

	@Autowired
	private ApprovalProcessRepo appProcessRepo;

	@Autowired
	private RgpService rgpService;

	@Autowired
	private VisitorsPassService visitorsService;

	@Autowired
	private DispatchPassService dispatchService;

	@Autowired
	private ScrapPassService scrapService;

	@Autowired
	private PoMasterRepository poRepo;

	@Autowired
	private InvoiceRepository invoiceRepo;

	@Autowired
	private MaterialRequestItemsRepo materialPrItemsRepo;

	@Autowired
	private StoresRequestRepo storesRepo;

	@Autowired
	private StoresRequestItemsRepo storesItemsRepo;

	@Autowired
	private PoItemsRepository poItemsRepo;

	@Autowired
	private PoPrMapRepo poPrMapRepo;

	@Autowired
	private StoresRequestRepo storesRequestRepo;

	@Autowired
	private StoresRequestItemsRepo storesReqItemsRepo;

	@Autowired
	private RequestDiscountHdrService requestDiscountHdrService;

	@Autowired
	private PriceListMastersRepo priceListMastersRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private InvoiceHdrRepo invoiceHdrRepo;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private PriceListMappingRepo priceListMappingRepository;

	@Autowired
	private RfqHdrRepo rfqHdrRepo;

	@Autowired
	private ProformaInvoiceHdrRepo proformaInvoiceHdrRepo;

	@Autowired
	private DeliveryNoteHdrRepo deliveryNoteHdrRepo;

	@Autowired
	private WeighBridgeDetailsRepo weighBridgeDetailsRepo;

	@Autowired
	private ExportInvoiceHdrRepo exportInvoiceHdrRepo;

	@Autowired
	private QcComplaintHdrRepo qcComplaintHdrRepo;

	@Autowired
	private QcComplaintDetailRepo qcComplaintDetailRepo;

	@Autowired
	private QcComplaintHdrTransactionRepo qcComplaintHdrTransactionRepo;

	@Autowired
	private QcComplaintDetailTransactionRepo qcComplaintDetailTransactionRepo;

	Map map = new HashMap();

//	 public void updateCancelPo (int id, PoMaster po) {
//		 
//		 List<PoItems> poItems = null;
//		 poItems = poItemsRepo.findByPoId(id);
//		 
//		 
//		 
//		 for (PoItems poItem : poItems) {
//				if (poItem.getIsRequest() == ActiveStatus.Yes) {
//					Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
//					if (poPr.isPresent()) {
//						for (PoPrMap poMap : poPr.get()) {
//							materialPrItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,PurReqStatus.Approved, poMap.getPrItemsId(),
//									poMap.getQty());
//							poPrMapRepo.deleteById(poMap.getPoPrMapId());
//						}
//					}
//				}
//			}
//	 }
//	 

	public void updateCancelPo(int id, PoMaster po) throws Exception {
		List<PoItems> poItems = poItemsRepo.findByPoId(id);

		for (PoItems poItem : poItems) {
			if (poItem.getIsRequest() == ActiveStatus.Yes) {
				Optional<List<PoPrMap>> poPr = poPrMapRepo.findByPoItemsId(poItem.getPoItemsId());
				if (poPr.isPresent()) {
					for (PoPrMap poMap : poPr.get()) {
						int updated = materialPrItemsRepo.updateStatusAndPoQtyById(PurReqStatus.PO_Generated,
								PurReqStatus.Approved, poMap.getPrItemsId(), poMap.getQty());

						if (updated <= 0) {
							throw new Exception("Failed to update PR item " + poMap.getPrItemsId());
						}

						poPrMapRepo.deleteById(poMap.getPoPrMapId());
					}
				}
			}
		}
	}

	@Transactional(rollbackFor = Exception.class)
	public Map saveHistoryApproval(ApprovalsHistory approvalHist) {
		String entryStatus = null;
		String isSaved = null;
		String statusName = null;
		int status = 0;
		try {
			Optional<ApprovalsHistory> appHistFromDb = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
			Optional<ApprovalAuthorities> approvalAuth = approvalAuthRepo
					.findById(appHistFromDb.get().getAuthorityId());
			if (appHistFromDb.isPresent()) {
				appHistFromDb.get().setIsApproved(approvalHist.getIsApproved());
				appHistFromDb.get().setIsCancelled(approvalHist.getIsCancelled());
				appHistFromDb.get().setApproverRemarks(approvalHist.getApproverRemarks());
				appHistFromDb.get().setApprovedBy(approvalHist.getApprovedBy());
				appHistFromDb.get().setUpdatedOn(LocalDateTime.now());
				approvalHist = approvalHistRepo.save(appHistFromDb.get());
				if (approvalHist.getIsCancelled() == 1) {
					approvalHistRepo.updateShowApproval(appHistFromDb.get().getAppType(), appHistFromDb.get().getId());
					entryStatus = "Cancelled";
					// Start

//				if(appHistFromDb.get().getAppType().equals("Purchase Order")) {
					if ("Purchase Order".equals(appHistFromDb.get().getAppType())
							|| "CEO Purchase Order".equals(appHistFromDb.get().getAppType())) {
						// Type Cast Long to Int
						Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());

						poMaster.get().setStatus(PoMasterStatus.Rejected);
						poMaster.get().setCanceledRemarks(approvalHist.getApproverRemarks());
						statusName = "Rejected";
						poMaster.get().setUpdatedOn(LocalDateTime.now());
						poRepo.save(poMaster.get());
						updateCancelPo(approvalHist.getId().intValue(), poMaster.get());
						map.put("updatedItem", poMaster.get());
					} else if (appHistFromDb.get().getAppType().equals("Invoice")) {
						Optional<Invoice> invoice = invoiceRepo.findById(approvalHist.getId().intValue());
						invoice.get().setStatus(InvoiceStatus.Rejected);
						invoiceRepo.save(invoice.get());
						statusName = "Rejected";
					} else if (appHistFromDb.get().getAppType().equals("Purchase Request")) {

						Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
								.findById(approvalHist.getId().intValue());

						if (purchaseRequest.get().getBudgetId() != null && purchaseRequest.get().getBudgetId() > 0) {
							// Revert Budget Amount
							BudgetAmount saved = purchaseReqService.handleRejectedStatus(purchaseRequest.get());

							if (saved == null) {
								throw new IllegalStateException("Budget amount was not saved successfully.");
							}
						}
						PurReqStatus OldPrStatus = purchaseRequest.get().getStatus();
						purchaseRequest.get().setStatus(PurReqStatus.Rejected);
						purchaseRequest.get().setCancelledRemarks(approvalHist.getApproverRemarks());
						purchaseRequest.get().setLatestApprovalDate(LocalDate.now());
						purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
						purchaseReqRepo.save(purchaseRequest.get());

						List<MaterialRequestItems> matPrItems = null;
						matPrItems = materialPrItemsRepo
								.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
						if (!matPrItems.isEmpty()) {
							for (MaterialRequestItems matReqItems : matPrItems) {
								matReqItems.setPurchaseRequest(null);

								if (OldPrStatus == PurReqStatus.Requested) {
									matReqItems.setVerifiedQty(BigDecimal.ZERO);
								}

								matReqItems.setMaterialQty(BigDecimal.ZERO);
								matReqItems.setStatus(
										matReqItems.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled
												: PurReqStatus.Rejected);
								matReqItems.setPoQty(BigDecimal.ZERO);
								materialPrItemsRepo.save(matReqItems);
							}
						}
						statusName = "Cancelled";
						map.put("updatedItem", purchaseRequest.get());
						status = 1;
					} else if (appHistFromDb.get().getAppType().equals("Purchase Request Stores")) {
						Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
								.findById(approvalHist.getId().intValue());
						purchaseRequest.get().setStatus(PurReqStatus.Cancelled);
						purchaseRequest.get().setCancelledRemarks(approvalHist.getApproverRemarks());
						List<MaterialRequestItems> matPrItems = null;
						matPrItems = materialPrItemsRepo
								.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
						if (!matPrItems.isEmpty()) {
							for (MaterialRequestItems matReqItems : matPrItems) {
								matReqItems.setPurchaseRequest(null);
								matReqItems.setStatus(PurReqStatus.Cancelled);
								matReqItems.setPoQty(BigDecimal.ZERO);
								materialPrItemsRepo.save(matReqItems);
							}
						}
						purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
						purchaseReqRepo.save(purchaseRequest.get());
						map.put("updatedItem", purchaseRequest.get());
						statusName = "Cancelled";
					} else if (appHistFromDb.get().getAppType().equals("Store Request")) {
						Optional<StoresRequest> storeRequest = storesRequestRepo
								.findById(approvalHist.getId().intValue());
						StoresReqStatus OldPrStatus = storeRequest.get().getStatus();
						storeRequest.get().setStatus(StoresReqStatus.Rejected);
						storeRequest.get().setCancelledRemarks(approvalHist.getApproverRemarks());
						storeRequest.get().setLatestApprovalDate(LocalDate.now());
						storeRequest.get().setUpdatedOn(LocalDateTime.now());
						storesRequestRepo.save(storeRequest.get());

						List<StoresRequestItems> matPrItems = null;
						matPrItems = storesReqItemsRepo.findByStoresRequestId(approvalHist.getId().intValue());
						if (!matPrItems.isEmpty()) {
							for (StoresRequestItems matReqItems : matPrItems) {
								matReqItems.setStoresRequest(null);

								matReqItems.setStatus(matReqItems.getStatus().equals(StoresReqStatus.Cancelled)
										? StoresReqStatus.Cancelled
										: StoresReqStatus.Rejected);

								storesReqItemsRepo.save(matReqItems);
							}
						}
						statusName = "Cancelled";
						map.put("updatedItem", storeRequest.get());
					} else if (appHistFromDb.get().getAppType().equals("Request Discount")) {
						List<ApprovalsHistory> approvalHistories = approvalHistRepo
								.findByAppTypeAndIdOrderByApprovalHistoryId(approvalHist.getAppType(),
										approvalHist.getId());
						if (!approvalHistories.isEmpty()) {
							for (ApprovalsHistory appHist : approvalHistories) {
								if (appHist.getIsApproved() == 1 || appHist.getIsCancelled() == 1) {
									Optional<Users> user = userRepo.findById(appHist.getApprovedBy());
									if (user.isPresent()) {
										appHist.setApprovalPerson(user.get());
									}
								}
							}
							map.put("history", approvalHistories);
						}
						requestDiscountHdrService.updateApprovalStatus(approvalHist.getId(), 40l);
					}
					/*
					 * else if(appHistFromDb.get().getAppType().equals("Store Request")) {
					 * Optional<StoresRequest> storeReq =
					 * storesRepo.findById(approvalHist.getId().intValue());
					 * storeReq.get().setStatus(StoresReqStatus.); storesRepo.save(storeReq.get());
					 * }
					 */
					// End
				}
				if (approvalHist.getIsCancelled() == 0) {
					// List<ApprovalsHistory> appHistList =
					// approvalHistRepo.findByIsApprovedAndAppTypeAndId(0,appHistFromDb.get().getAppType(),appHistFromDb.get().getId());
					entryStatus = approvalHist.getAuthoriy().getApprovalName();

					// Start

					List<ApprovalsHistory> appHistList = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0,
							appHistFromDb.get().getAppType(), appHistFromDb.get().getId());

					if (appHistList.size() == 0) {
						if (appHistFromDb.get().getAppType().equals("Purchase Request")) {
							PurchaseRequest matPr = null;

							// Type Cast Long to Int

							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
									.findById(approvalHist.getId().intValue());

							if (purchaseRequest.isPresent()) {
								matPr = purchaseRequest.get();
							}
							matPr.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
							matPr.setStatus(matPr.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled
									: matPr.getStatus().equals(PurReqStatus.Rejected) ? PurReqStatus.Rejected
											: PurReqStatus.Approved);
							matPr.setLatestApprovalDate(LocalDate.now());
							purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
							matPr = purchaseReqRepo.save(matPr);
							List<MaterialRequestItems> matPrItems = null;
							matPrItems = materialPrItemsRepo
									.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
							if (!matPrItems.isEmpty()) {
								for (MaterialRequestItems matReqItems : matPrItems) {
									matReqItems.setPurchaseRequest(null);
									// PurReqStatus.Approved
//								matReqItems.setStatus(PurReqStatus.Approved);
									matReqItems.setStatus(matReqItems.getStatus().equals(PurReqStatus.Cancelled)
											? PurReqStatus.Cancelled
											: matReqItems.getStatus().equals(PurReqStatus.Rejected)
													? PurReqStatus.Rejected
													: PurReqStatus.Approved);
									matReqItems.setPoQty(BigDecimal.ZERO);

									materialPrItemsRepo.save(matReqItems);
								}
							}

							if (matPr.getBudgetId() != null && matPr.getBudgetId() > 0) {
								if (matPr.getStatus().equals(PurReqStatus.Approved)) {
									purchaseReqService.saveBudget(matPr);
								}
							}
							map.put("updatedItem", matPr);
						} else if (appHistFromDb.get().getAppType().equals("Store Request")) {
							StoresRequest StoresReq = null;

							// Type Cast Long to Int

							Optional<StoresRequest> storeRequest = storesRequestRepo
									.findById(approvalHist.getId().intValue());

							if (storeRequest.isPresent()) {
								StoresReq = storeRequest.get();
							}
							StoresReq.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
							StoresReq.setStatus(
									StoresReq.getStatus().equals(StoresReqStatus.Cancelled) ? StoresReqStatus.Cancelled
											: StoresReq.getStatus().equals(StoresReqStatus.Rejected)
													? StoresReqStatus.Rejected
													: StoresReqStatus.Approved);
							StoresReq.setLatestApprovalDate(LocalDate.now());
							storeRequest.get().setUpdatedOn(LocalDateTime.now());
							StoresReq = storesRequestRepo.save(StoresReq);
							List<StoresRequestItems> matPrItems = null;
							matPrItems = storesReqItemsRepo.findByStoresRequestId(approvalHist.getId().intValue());
							if (!matPrItems.isEmpty()) {
								for (StoresRequestItems storeReqItems : matPrItems) {
									storeReqItems.setStoresRequest(null);
									// PurReqStatus.Approved
//								matReqItems.setStatus(PurReqStatus.Approved);
									// storeReqItems.setStatus(null);
									storeReqItems.setStatus(storeReqItems.getStatus().equals(StoresReqStatus.Cancelled)
											? StoresReqStatus.Cancelled
											: storeReqItems.getStatus().equals(StoresReqStatus.Rejected)
													? StoresReqStatus.Rejected
													: StoresReqStatus.Approved);

									storesReqItemsRepo.save(storeReqItems);
								}
							}

							map.put("updatedItem", StoresReq);
						} else if (appHistFromDb.get().getAppType().equals("Purchase Request Stores")) {
							PurchaseRequest matPr = null;

							// Type Cast Long to Int

							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
									.findById(approvalHist.getId().intValue());

							if (purchaseRequest.isPresent()) {
								matPr = purchaseRequest.get();
							}
							matPr.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
							matPr.setHodRemarks(appHistFromDb.get().getApproverRemarks());
							matPr.setStatus(PurReqStatus.Approved);
							matPr.setLatestApprovalDate(LocalDate.now());
							purchaseRequest.get().setUpdatedOn(LocalDateTime.now());
							matPr = purchaseReqRepo.save(matPr);
							List<MaterialRequestItems> matPrItems = null;
							matPrItems = materialPrItemsRepo
									.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
							if (!matPrItems.isEmpty()) {
								for (MaterialRequestItems matReqItems : matPrItems) {
									matReqItems.setPurchaseRequest(null);
									matReqItems.setStatus(PurReqStatus.Approved);
									matReqItems.setPoQty(BigDecimal.ZERO);
									materialPrItemsRepo.save(matReqItems);
								}
							}

							map.put("updatedItem", matPr);
						} else if ("Purchase Order".equals(appHistFromDb.get().getAppType())) {
//					else if(appHistFromDb.get().getAppType().equals("Purchase Order")) {

							// Type Cast Long to Int

							Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());
							poMaster.get().setStatus(PoMasterStatus.HO_Approved);
							poMaster.get().setUpdatedOn(LocalDateTime.now());
							poRepo.save(poMaster.get());
							map.put("updatedItem", poMaster.get());
						} else if ("CEO Purchase Order".equals(appHistFromDb.get().getAppType())) {
//						else if(appHistFromDb.get().getAppType().equals("Purchase Order")) {

							// Type Cast Long to Int

							Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());
							poMaster.get().setStatus(PoMasterStatus.CEO_Approved);
							poMaster.get().setUpdatedOn(LocalDateTime.now());
							poRepo.save(poMaster.get());
							map.put("updatedItem", poMaster.get());
						} else if (appHistFromDb.get().getAppType().equals("Invoice")) {

							// Type Cast Long to Int

							Optional<Invoice> invoice = invoiceRepo.findById(approvalHist.getId().intValue());
							invoice.get().setStatus(InvoiceStatus.Not_Paid);
							invoiceRepo.save(invoice.get());
							map.put("updatedItem", invoice.get());
						} else if (appHistFromDb.get().getAppType().equals("Store Request")) {

							StoresRequest storeRequestDb = null;

							Optional<StoresRequest> matOptional = storesRepo.findById(approvalHist.getId().intValue());
							if (matOptional.isPresent()) {
								storeRequestDb = matOptional.get();
							}
							storeRequestDb.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
							storeRequestDb.setStatus(StoresReqStatus.Approved);
							storeRequestDb.setApprovedBy(approvalHist.getApprovedBy());
							storeRequestDb = storesRepo.save(storeRequestDb);

							List<StoresRequestItems> storesItems = null;
							storesItems = storesItemsRepo
									.findstoreRequestItemsWithStoresRequestId(approvalHist.getId().intValue());
							if (!storesItems.isEmpty()) {
								for (StoresRequestItems matReqItems : storesItems) {
									matReqItems.setStoresRequest(null);
									matReqItems.setStatus(StoresReqStatus.Approved);
									storesItemsRepo.save(matReqItems);
								}
							}

						} else {

						}
					} else {
						appHistList.get(0).setShowApproval(1);
						approvalHistRepo.save(appHistList.get(0));
						if (appHistFromDb.get().getAppType().equals("Purchase Request")) {
							PurchaseRequest matPr = null;

							Optional<PurchaseRequest> purchaseRequest = purchaseReqRepo
									.findById(approvalHist.getId().intValue());
							Optional<Users> user = userRepo.findById(purchaseRequest.get().getUserId());
							if (purchaseRequest.isPresent()) {
								matPr = purchaseRequest.get();
							}

							matPr.setApprovalRemarks(appHistFromDb.get().getApproverRemarks());
							if (appHistList.size() == 1) {
								matPr.setStatus(
										matPr.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled
												: matPr.getStatus().equals(PurReqStatus.Rejected)
														? PurReqStatus.Rejected
														: PurReqStatus.Verified);

							} else {
								matPr.setHodRemarks(appHistFromDb.get().getApproverRemarks());
								matPr.setStatus(
										matPr.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled
												: matPr.getStatus().equals(PurReqStatus.Rejected)
														? PurReqStatus.Rejected
														: PurReqStatus.Verified);
							}
							matPr.setLatestApprovalDate(LocalDate.now());
							matPr.setUpdatedOn(LocalDateTime.now());

							matPr = purchaseReqRepo.save(matPr);

							List<MaterialRequestItems> matPrItems = null;
							matPrItems = materialPrItemsRepo
									.findMaterialPRItemsWithPurchaseRequestId(approvalHist.getId().intValue());
							if (!matPrItems.isEmpty()) {
								for (MaterialRequestItems matReqItems : matPrItems) {
									matReqItems.setPurchaseRequest(null);
									if (appHistList.size() == 1) {
//								matReqItems.setStatus(PurReqStatus.Verified);
										matReqItems.setStatus(matReqItems.getStatus().equals(PurReqStatus.Cancelled)
												? PurReqStatus.Cancelled
												: matReqItems.getStatus().equals(PurReqStatus.Rejected)
														? PurReqStatus.Rejected
														: PurReqStatus.Verified);

									} else {
//									matReqItems.setStatus(PurReqStatus.Verified);
										matReqItems.setStatus(matReqItems.getStatus().equals(PurReqStatus.Cancelled)
												? PurReqStatus.Cancelled
												: matReqItems.getStatus().equals(PurReqStatus.Rejected)
														? PurReqStatus.Rejected
														: PurReqStatus.Verified);

									}
									matReqItems.setPoQty(BigDecimal.ZERO);
									materialPrItemsRepo.save(matReqItems);
								}
							}
							if (matPr.getBudgetId() != null && matPr.getBudgetId() > 0) {
								if (matPr.getStatus().equals(PurReqStatus.Verified)) {
									purchaseReqService.saveBudget(matPr);
								}
							}
							matPr.setMaterialRequests(matPrItems);
							map.put("updatedItem", matPr);

						} else if (appHistFromDb.isPresent()) {
							String appType = appHistFromDb.get().getAppType();
							String approvalName = appHistFromDb.get().getAuthoriy().getApprovalName();

							if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {

								Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());

								if (poMaster.isPresent()) {
									PoMaster po = poMaster.get();

									if ("Commercial And Purchase".equals(approvalName)) {
										po.setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
									} else if ("Head Operations".equals(approvalName)) {
										po.setStatus(PoMasterStatus.HO_Approved);
									}
//					            else if ("CEO Purchase Order".equals(approvalName)) {
//					                po.setStatus(PoMasterStatus.CEO_Approved);
//					            }

									po.setUpdatedOn(LocalDateTime.now());
									poRepo.save(po);
									map.put("updatedItem", po);
								}
							}
						}

//					else if(appHistFromDb.get().getAppType().equals("Purchase Order") || 
//							appHistFromDb.get().getAppType().equals("CEO")) {
////						System.out.println(appHistFromDb.get().getAuthoriy().getApprovalName() + "entry status ====>"+entryStatus);
//						Optional<PoMaster> poMaster = poRepo.findById(approvalHist.getId().intValue());
//						if(appHistFromDb.get().getAuthoriy().getApprovalName().equals("Commercial And Purchase")) {
//						poMaster.get().setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
//						}else if(appHistFromDb.get().getAuthoriy().getApprovalName().equals("Head Operations")) {
//							poMaster.get().setStatus(PoMasterStatus.HO_Approved);
//							}else if(appHistFromDb.get().getAuthoriy().getApprovalName().equals("CEO")) {
//								poMaster.get().setStatus(PoMasterStatus.CEO_Approved);
//								}
//						poMaster.get().setUpdatedOn(LocalDateTime.now());
//						 poRepo.save(poMaster.get());
//						 map.put("updatedItem", poMaster.get());
//					}

					}
					if (approvalHist.getAppType().equals("Request Discount")) {
						List<ApprovalsHistory> approvalHistories = approvalHistRepo
								.findByAppTypeAndIdOrderByApprovalHistoryId(approvalHist.getAppType(),
										approvalHist.getId());
						if (!approvalHistories.isEmpty()) {
							boolean AllApproved = true;
							for (ApprovalsHistory appHist : approvalHistories) {
								if (appHist.getIsApproved() == 1 || appHist.getIsCancelled() == 1) {
									Optional<Users> user = userRepo.findById(appHist.getApprovedBy());
									if (user.isPresent()) {
										appHist.setApprovalPerson(user.get());
									}
								}
							}
							for (ApprovalsHistory hist : approvalHistories) {
								if (hist.getIsApproved() != 1) {
									requestDiscountHdrService.updateApprovalStatus(approvalHist.getId(), 20l);
									AllApproved = false;
									break;
								}
							}
							if (AllApproved) {
								requestDiscountHdrService.updateApprovalStatus(approvalHist.getId(), 30l);
							}
							map.put("history", approvalHistories);
						}
					}
					// End
				}
				System.out.println(entryStatus);
				if (approvalHist.getAppType().equals("Dispatch Entry")) {
					dispatchService.updateStatus(appHistFromDb.get().getId(), entryStatus);
				} else if (approvalHist.getAppType().equals("Scrap Entry")) {
					scrapService.updateStatus(appHistFromDb.get().getId(), entryStatus);
				} else if (approvalHist.getAppType().equals("Rgp Entry")) {
					rgpService.updateStatus(appHistFromDb.get().getId(), entryStatus);
				} else if (approvalHist.getAppType().equals("Visitor Entry")) {
					visitorsService.updateStatus(appHistFromDb.get().getId(), entryStatus);
				}
				isSaved = "Approved Successfully";
				status = 1;
			} else {
				throw new Exception("Unable to save");
			}

		} catch (Exception e) {
			e.printStackTrace();
			isSaved = "Failed to Approve";
			status = 0;
		}
		map.put("message", isSaved);
		map.put("status", status);
		Map retValues = new HashMap();
		;
		retValues.put("retValues", map);
		return retValues;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> saveHistoryApprovals(ApprovalsHistory approvalHist) {
		Map<String, Object> map = new HashMap<>();
		String isSaved = "Failed to Approve";
		int status = 0;

		try {
			Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
			if (!appHistOpt.isPresent())
				throw new Exception("Approval history not found");

			ApprovalsHistory appHistFromDb = appHistOpt.get();
			String appType = appHistFromDb.getAppType();
			Long entityId = appHistFromDb.getId();

			// Update approval history fields
			appHistFromDb.setIsApproved(approvalHist.getIsApproved());
			appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
			appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
			appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
			appHistFromDb.setUpdatedOn(LocalDateTime.now());
			appHistFromDb = approvalHistRepo.save(appHistFromDb);

			// If Cancelled
			if (approvalHist.getIsCancelled() == 1) {
				approvalHistRepo.updateShowApproval(appType, entityId);
				if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {
					PoMaster po = poRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PoMaster not found"));
					po.setStatus(PoMasterStatus.Rejected);
					po.setCanceledRemarks(approvalHist.getApproverRemarks());
					po.setUpdatedOn(LocalDateTime.now());
					poRepo.save(po);
					updateCancelPo(entityId.intValue(), po);
					map.put("updatedItem", po);
				} else if ("Purchase Request".equals(appType)) {
					PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PurchaseRequest not found"));
					PurReqStatus OldPrStatus = pr.getStatus();
					// Budget revert if needed
					if (pr.getBudgetId() != null && pr.getBudgetId() > 0) {
						BudgetAmount saved = purchaseReqService.handleRejectedStatus(pr);
						if (saved == null)
							throw new IllegalStateException("Budget revert failed");
					}

					pr.setStatus(PurReqStatus.Rejected);
					pr.setCancelledRemarks(approvalHist.getApproverRemarks());
					pr.setLatestApprovalDate(LocalDate.now());
					pr.setUpdatedOn(LocalDateTime.now());
					purchaseReqRepo.save(pr);

					List<MaterialRequestItems> prItems = materialPrItemsRepo
							.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
					if (prItems == null || prItems.isEmpty()) {
						throw new IllegalStateException(
								"MaterialRequestItems not found for PurchaseRequest ID: " + entityId);
					}

					for (MaterialRequestItems item : prItems) {
						item.setPurchaseRequest(null);
//	                    item.setVerifiedQty(BigDecimal.ZERO);
						if (OldPrStatus == PurReqStatus.Requested) {
							item.setVerifiedQty(BigDecimal.ZERO);
						}
						item.setMaterialQty(BigDecimal.ZERO);
						item.setStatus(item.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled
								: PurReqStatus.Rejected);
						item.setPoQty(BigDecimal.ZERO);
						materialPrItemsRepo.save(item);
					}

					map.put("updatedItem", pr);
				}

				isSaved = "Rejected Successfully";
				status = 1;
			}

			// If Approved
			else if (approvalHist.getIsCancelled() == 0) {
				List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
						entityId);

				if (pendingApprovals.isEmpty()) {
					// Final approval
					if ("Purchase Request".equals(appType)) {
						PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
								.orElseThrow(() -> new Exception("PurchaseRequest not found"));

						pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
						if (!pr.getStatus().equals(PurReqStatus.Cancelled)
								&& !pr.getStatus().equals(PurReqStatus.Rejected)) {
							pr.setStatus(PurReqStatus.Approved);
						}
						pr.setLatestApprovalDate(LocalDate.now());
						pr.setUpdatedOn(LocalDateTime.now());
						purchaseReqRepo.save(pr);

						List<MaterialRequestItems> prItems = materialPrItemsRepo
								.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
						for (MaterialRequestItems item : prItems) {
							item.setPurchaseRequest(null);
							if (!item.getStatus().equals(PurReqStatus.Cancelled)
									&& !item.getStatus().equals(PurReqStatus.Rejected)) {
								item.setStatus(PurReqStatus.Approved);
							}
							item.setPoQty(BigDecimal.ZERO);
							materialPrItemsRepo.save(item);
						}

						if (pr.getBudgetId() != null && pr.getBudgetId() > 0
								&& pr.getStatus() == PurReqStatus.Approved) {
							purchaseReqService.saveBudget(pr);
						}

						map.put("updatedItem", pr);
					} else if ("Purchase Order".equals(appType)) {
						PoMaster po = poRepo.findById(entityId.intValue())
								.orElseThrow(() -> new Exception("PoMaster not found"));
						po.setStatus(PoMasterStatus.HO_Approved);
						po.setUpdatedOn(LocalDateTime.now());
						poRepo.save(po);
						map.put("updatedItem", po);
					} else if ("CEO Purchase Order".equals(appType)) {
						PoMaster po = poRepo.findById(entityId.intValue())
								.orElseThrow(() -> new Exception("PoMaster not found"));
						po.setStatus(PoMasterStatus.CEO_Approved);
						po.setUpdatedOn(LocalDateTime.now());
						poRepo.save(po);
						map.put("updatedItem", po);
					}
				} else {
					// Intermediate approval
					ApprovalsHistory nextApproval = pendingApprovals.get(0);
					nextApproval.setShowApproval(1);
					approvalHistRepo.save(nextApproval);

					String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
					if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {
						PoMaster po = poRepo.findById(entityId.intValue())
								.orElseThrow(() -> new Exception("PoMaster not found"));

						if ("Commercial And Purchase".equals(approvalName)) {
							po.setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
						} else if ("Head Operations".equals(approvalName)) {
							po.setStatus(PoMasterStatus.HO_Approved);
						}

						po.setUpdatedOn(LocalDateTime.now());
						poRepo.save(po);
						map.put("updatedItem", po);
					} else if ("Purchase Request".equals(appType)) {
						PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
								.orElseThrow(() -> new Exception("PurchaseRequest not found"));

						pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
						if (pendingApprovals.size() == 1) {
							pr.setStatus(PurReqStatus.Verified);
						} else {
							pr.setHodRemarks(appHistFromDb.getApproverRemarks());
							pr.setStatus(PurReqStatus.Verified);
						}
						pr.setLatestApprovalDate(LocalDate.now());
						pr.setUpdatedOn(LocalDateTime.now());
						purchaseReqRepo.save(pr);

						List<MaterialRequestItems> prItems = materialPrItemsRepo
								.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
						for (MaterialRequestItems item : prItems) {
							item.setPurchaseRequest(null);
							item.setStatus(PurReqStatus.Verified);
							item.setPoQty(BigDecimal.ZERO);
							materialPrItemsRepo.save(item);
						}

						if (pr.getBudgetId() != null && pr.getBudgetId() > 0
								&& pr.getStatus().equals(PurReqStatus.Verified)) {
							purchaseReqService.saveBudget(pr);
						}

						map.put("updatedItem", pr);
					}
				}

				isSaved = "Approved Successfully";
				status = 1;
			}

		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Error occurred while saving approval history: " + e.getMessage());
		}

		map.put("message", isSaved);
		map.put("status", status);
		return Collections.singletonMap("retValues", map);
	}

	public List<ApprovalsHistory> listHistoryApprovals(ApprovalProcess appPro) {
		String isSaved = "";
		int status = 0;
		List<ApprovalsHistory> appHists = approvalHistRepo
				.findByAppTypeAndIdOrderByApprovalHistoryId(appPro.getProcessName(), appPro.getApprovalProcessId());

		try {
			for (ApprovalsHistory appHist : appHists) {
				if (appHist.getIsApproved() == 1 || appHist.getIsCancelled() == 1) {
					Optional<Users> user = userRepo.findById(appHist.getApprovedBy());
					if (user.isPresent()) {
						appHist.setApprovalPerson(user.get());
					}
				}
			}
//			if ("RFQProcess".equals(appPro.getProcessName()) && appHists != null && appHists.size() > 1) {
//				appHists = appHists.subList(0, 1);
//			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return appHists;
	}

	@Transactional(rollbackFor = Exception.class)
	public PurchaseRequest saveHistoryApprovalIndent(ApprovalsHistory approvalHist) throws Exception {

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("Purchase Request".equals(appType)) {
				PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
						.orElseThrow(() -> new Exception("PurchaseRequest not found"));
				PurReqStatus OldPrStatus = pr.getStatus();
				// Budget revert if needed
				if (pr.getBudgetId() != null && pr.getBudgetId() > 0) {
					BudgetAmount saved = purchaseReqService.handleRejectedStatus(pr);
					if (saved == null)
						throw new IllegalStateException("Budget revert failed");
				}

				pr.setStatus(PurReqStatus.Rejected);
				pr.setCancelledRemarks(approvalHist.getApproverRemarks());
				pr.setLatestApprovalDate(LocalDate.now());
				pr.setUpdatedOn(LocalDateTime.now());
				purchaseReqRepo.save(pr);

				List<MaterialRequestItems> prItems = materialPrItemsRepo
						.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
				if (prItems == null || prItems.isEmpty()) {
					throw new IllegalStateException(
							"MaterialRequestItems not found for PurchaseRequest ID: " + entityId);
				}

				for (MaterialRequestItems item : prItems) {
					item.setPurchaseRequest(null);
//		                    item.setVerifiedQty(BigDecimal.ZERO);
					if (OldPrStatus == PurReqStatus.Requested) {
						item.setVerifiedQty(BigDecimal.ZERO);
					}
					item.setMaterialQty(BigDecimal.ZERO);
					item.setStatus(item.getStatus().equals(PurReqStatus.Cancelled) ? PurReqStatus.Cancelled
							: PurReqStatus.Rejected);
					item.setPoQty(BigDecimal.ZERO);
					materialPrItemsRepo.save(item);
				}

				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("Purchase Request".equals(appType)) {
					PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PurchaseRequest not found"));

					pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
					if (!pr.getStatus().equals(PurReqStatus.Cancelled)
							&& !pr.getStatus().equals(PurReqStatus.Rejected)) {
						pr.setStatus(PurReqStatus.Approved);
					}
					pr.setLatestApprovalDate(LocalDate.now());
					pr.setUpdatedOn(LocalDateTime.now());
					purchaseReqRepo.save(pr);

					List<MaterialRequestItems> prItems = materialPrItemsRepo
							.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
					for (MaterialRequestItems item : prItems) {
						item.setPurchaseRequest(null);
						if (!item.getStatus().equals(PurReqStatus.Cancelled)
								&& !item.getStatus().equals(PurReqStatus.Rejected)) {
							item.setStatus(PurReqStatus.Approved);
						}
						item.setPoQty(BigDecimal.ZERO);
						materialPrItemsRepo.save(item);
					}

					if (pr.getBudgetId() != null && pr.getBudgetId() > 0 && pr.getStatus() == PurReqStatus.Approved) {
						purchaseReqService.saveBudget(pr);
					}

					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
				if ("Purchase Request".equals(appType)) {
					PurchaseRequest pr = purchaseReqRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PurchaseRequest not found"));

					pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());
					if (pendingApprovals.size() == 1) {
						pr.setStatus(PurReqStatus.Verified);
					} else {
						pr.setHodRemarks(appHistFromDb.getApproverRemarks());
						pr.setStatus(PurReqStatus.Verified);
					}
					pr.setLatestApprovalDate(LocalDate.now());
					pr.setUpdatedOn(LocalDateTime.now());
					purchaseReqRepo.save(pr);

					List<MaterialRequestItems> prItems = materialPrItemsRepo
							.findMaterialPRItemsWithPurchaseRequestId(entityId.intValue());
					for (MaterialRequestItems item : prItems) {
						item.setPurchaseRequest(null);
						if (!item.getStatus().equals(PurReqStatus.Cancelled)
								&& !item.getStatus().equals(PurReqStatus.Rejected)) {
							item.setStatus(PurReqStatus.Verified);
						}
						item.setPoQty(BigDecimal.ZERO);
						materialPrItemsRepo.save(item);
					}

					if (pr.getBudgetId() != null && pr.getBudgetId() > 0
							&& pr.getStatus().equals(PurReqStatus.Verified)) {
						purchaseReqService.saveBudget(pr);
					}

					return pr;
				}
			}

		}

		// If not purchase request or unhandled case
		throw new Exception("Approval update failed or unsupported type.");

	}

	@Transactional(rollbackFor = Exception.class)
	public PoMaster saveHistoryApprovalPo(ApprovalsHistory approvalHist) throws Exception {

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent())
			throw new Exception("Approval history not found");

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)
					|| "PO RM CHM PAK".equals(appType) || "NEW Purchase Order".equals(appType)
					|| "NEW CEO Purchase Order".equals(appType)) {
				PoMaster po = poRepo.findById(entityId.intValue())
						.orElseThrow(() -> new Exception("PoMaster not found"));
				po.setStatus(PoMasterStatus.Rejected);
				po.setCanceledRemarks(approvalHist.getApproverRemarks());
				po.setUpdatedOn(LocalDateTime.now());
				poRepo.save(po);
				updateCancelPo(entityId.intValue(), po);

				return po;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("Purchase Order".equals(appType)) {
					PoMaster po = poRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PoMaster not found"));
					po.setStatus(PoMasterStatus.HO_Approved);
					po.setUpdatedOn(LocalDateTime.now());
					poRepo.save(po);
					return po;
				} else if ("CEO Purchase Order".equals(appType)) {
					PoMaster po = poRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PoMaster not found"));
					po.setStatus(PoMasterStatus.CEO_Approved);
					po.setUpdatedOn(LocalDateTime.now());
					poRepo.save(po);
					return po;
				} else if ("PO RM CHM PAK".equals(appType) || "NEW Purchase Order".equals(appType)
						|| "NEW CEO Purchase Order".equals(appType)) {
					PoMaster po = poRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PoMaster not found"));
					po.setStatus(PoMasterStatus.Approved);
					po.setUpdatedOn(LocalDateTime.now());
					poRepo.save(po);
					return po;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
				if ("Purchase Order".equals(appType) || "CEO Purchase Order".equals(appType)) {
					PoMaster po = poRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PoMaster not found"));

					if ("Commercial And Purchase".equals(approvalName)) {
						po.setStatus(PoMasterStatus.Commercial_And_Purchase_Approved);
					} else if ("Head Operations".equals(approvalName)) {
						po.setStatus(PoMasterStatus.HO_Approved);
					}

					po.setUpdatedOn(LocalDateTime.now());
					poRepo.save(po);
					return po;
				} else if ("PO RM CHM PAK".equals(appType) || "NEW Purchase Order".equals(appType)
						|| "NEW CEO Purchase Order".equals(appType)) {

					PoMaster po = poRepo.findById(entityId.intValue())
							.orElseThrow(() -> new Exception("PoMaster not found"));

					if ("Purchase Approval".equals(approvalName)) {
						po.setStatus(PoMasterStatus.Purchase_Approved);
					} else if ("Commercial Approval".equals(approvalName)) {
						po.setStatus(PoMasterStatus.Commercial_Approved);
					} else if ("Head Operations".equals(approvalName)) {
						po.setStatus(PoMasterStatus.HO_Approved);
					} else if ("Finance Approval".equals(approvalName)) {
						po.setStatus(PoMasterStatus.Finance_Approved);
					}

					po.setUpdatedOn(LocalDateTime.now());
					poRepo.save(po);
					return po;

				}
			}

		}

		// If not purchase request or unhandled case
		throw new Exception("Approval update failed or unsupported type.");

	}

	@Transactional(rollbackFor = Exception.class)
	public PriceListMasters saveHistoryApprovalPrice(ApprovalsHistory approvalHist) throws Exception {

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("PriceRequest".equals(appType)) {
				PriceListMasters pr = priceListMastersRepo.findById(entityId)
						.orElseThrow(() -> new Exception("Price Master not found"));

				pr.setPriceStatus("Rejected");
				pr.setCancelledRemarks(approvalHist.getApproverRemarks());
				pr.setLatestApprovalDate(LocalDate.now());
				pr.setUpdatedOn(LocalDateTime.now());
				priceListMastersRepo.save(pr);

				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("PriceRequest".equals(appType)) {
					PriceListMasters pr = priceListMastersRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Price Master not found"));

					pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());

					pr.setPriceStatus("Approved");

					pr.setLatestApprovalDate(LocalDate.now());
					pr.setUpdatedOn(LocalDateTime.now());
					priceListMastersRepo.save(pr);

					List<String> customerTypes = Arrays.asList("Dealer", "Direct Customer");
					List<CustomerMaster> getCustomerByRegion = customerRepository
							.findByRegionAndCustomerTypeIn(pr.getRegionName(), customerTypes);
					System.out.println("length of the price===============>" + getCustomerByRegion.size());
					for (CustomerMaster cust : getCustomerByRegion) {
						Long customerId = cust.getId();

						// 2?? Fetch mapping entries from pricelistmapping table
						List<PriceListMapping> mappings = priceListMappingRepository.findByCustomerId(customerId);

						if (mappings == null || mappings.isEmpty()) {
							continue; // skip if no mapping exists
						}

						for (PriceListMapping map : mappings) {

							// 3?? Match productCategoryId AND priceListNameId
							boolean isMatching = pr.getProductCategoryId().equals(map.getProductCategoryId())
									&& pr.getPriceListNameId().equals(map.getPriceListNameId());

							// 4?? When matching ? update priceList = "No"
							if (isMatching) {
								cust.setPriceList("No");
								System.out.println("Updated customer: " + cust.getId());
								customerRepository.save(cust);
								break; // no need to loop more mappings
							}
						}
					}
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
				if ("PriceRequest".equals(appType)) {
					PriceListMasters pr = priceListMastersRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Price Master not found"));

					pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());

					pr.setPriceStatus("Verified");
					;
					pr.setApprovalRemarks(appHistFromDb.getApproverRemarks());

					pr.setLatestApprovalDate(LocalDate.now());
					pr.setUpdatedOn(LocalDateTime.now());
					priceListMastersRepo.save(pr);

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");

	}

	public InvoiceHdr updateInvoiceApproval(ApprovalsHistory approvalHist) throws Exception {

		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("InvoiceProcess".equals(appType)) {
				InvoiceHdr pr = invoiceHdrRepo.findById(entityId)
						.orElseThrow(() -> new Exception("Invoice Module not found"));

				pr.setStatusId(50l);
				pr.setCancelRemarks(approvalHist.getApproverRemarks());
				pr.setCancelledBy(userName);
				pr.setCancelledDate(LocalDate.now());
//				
				for (InvoiceDetail detail : pr.getInvoiceDetails()) {

					if (detail.getRowId() == null)
						continue;

					CoDetail coDetail = coDetailRepo.findById(detail.getRowId())
							.orElseThrow(() -> new RuntimeException("CO Detail not found"));

					BigDecimal cancelledQty = detail.getInvoicedQty() == null ? BigDecimal.ZERO
							: detail.getInvoicedQty();

					BigDecimal currentInvoiced = coDetail.getInvoicedQty() == null ? BigDecimal.ZERO
							: coDetail.getInvoicedQty();

					BigDecimal newInvoiced = currentInvoiced.subtract(cancelledQty);

					if (newInvoiced.compareTo(BigDecimal.ZERO) < 0)
						newInvoiced = BigDecimal.ZERO;

					coDetail.setInvoicedQty(newInvoiced);
					coDetail.setBalanceQty(coDetail.getQuantity().subtract(newInvoiced));

					coDetail.setStatus(newInvoiced.compareTo(coDetail.getQuantity()) >= 0 ? "Closed" : "Open");

					coDetailRepo.save(coDetail);
				}

				invoiceHdrRepo.save(pr);

				List<InvoiceHdr> invoiceHdrCloneList = invoiceHdrRepo.findByCloneInvoiceIdAndStatusId(pr.getInvoiceId(),
						40L);
				if (invoiceHdrCloneList != null && invoiceHdrCloneList.size() > 0) {
					InvoiceHdr invoiceHdrClone = invoiceHdrCloneList.get(0);
					invoiceHdrClone.setCancelledBy(userName);
					invoiceHdrClone.setCancelledDate(LocalDate.now());
					invoiceHdrClone.setCancelRemarks(approvalHist.getApproverRemarks());
					invoiceHdrClone.setStatusId(50L);
					invoiceHdrRepo.save(invoiceHdrClone);
				}
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("InvoiceProcess".equals(appType)) {
					InvoiceHdr pr = invoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Invoice Module not found"));

					pr.setApprovalRemarks(approvalHist.getApproverRemarks());
					pr.setStatusId(40l);
					pr.setApprovedBy(userName);
					pr.setApprovedDate(LocalDate.now());
					invoiceHdrRepo.save(pr);
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				String approvalName = appHistFromDb.getAuthoriy().getApprovalName();
				if ("InvoiceProcess".equals(appType)) {
					InvoiceHdr pr = invoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Invoice Module not found"));

					pr.setStatusId(30l);
					invoiceHdrRepo.save(pr);

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

	public RfqHdr updateRfqApproval(ApprovalsHistory approvalHist) throws Exception {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("RFQProcess".equals(appType)) {
				RfqHdr pr = rfqHdrRepo.findById(entityId).orElseThrow(() -> new Exception("Rfq Module not found"));

				pr.setExportInvoiceStatusId(40l);
				pr.setCancelRemarksForRfq(approvalHist.getApproverRemarks());
				pr.setCancelledByForRfq(userName);
				pr.setCancelledDateForRfq(LocalDate.now());
				rfqHdrRepo.save(pr);
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
//			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
//					entityId);

//			if (pendingApprovals.isEmpty()) {
//				// Final approval
//				if ("RFQProcess".equals(appType)) {
//					RfqHdr pr = rfqHdrRepo.findById(entityId).orElseThrow(() -> new Exception("RFQ Module not found"));
//
//					pr.setExportInvoiceStatusId(30l);
//					pr.setApprovedByForRfq(userName);
//					pr.setApprovedDateForRfq(LocalDate.now());
//					rfqHdrRepo.save(pr);
//					return pr;
//				}
//			} else {
//				// Intermediate approval
//				ApprovalsHistory nextApproval = pendingApprovals.get(0);
//				nextApproval.setShowApproval(1);
//				approvalHistRepo.save(nextApproval);
//
//				if ("RFQProcess".equals(appType)) {
//					RfqHdr pr = rfqHdrRepo.findById(entityId).orElseThrow(() -> new Exception("RFQ Module not found"));
//
//					pr.setExportInvoiceStatusId(20l);
//					rfqHdrRepo.save(pr);
//
//					return pr;
//				}
//			}

			if ("RFQProcess".equals(appType)) {
				RfqHdr pr = rfqHdrRepo.findById(entityId).orElseThrow(() -> new Exception("RFQ Module not found"));

				pr.setExportInvoiceStatusId(30l); // Approved Status
				pr.setApprovedByForRfq(userName);
				pr.setApprovedDateForRfq(LocalDate.now());
				rfqHdrRepo.save(pr);
				return pr;
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

	public ProformaInvoiceHdr updateProformaInvoiceApproval(ApprovalsHistory approvalHist) throws Exception {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// if re requested
//		if (approvalHist.getIsCancelled() == 1) {
//			approvalHistRepo.updateShowApproval(appType, entityId);
//			if ("ProformaInvoiceProcess".equals(appType)) {
//				ProformaInvoiceHdr pr = proformaInvoiceHdrRepo.findById(entityId)
//						.orElseThrow(() -> new Exception("Proforma Invoice Module not found"));
//
//				pr.setExportInvoiceStatusId(40l);
//				pr.setCancelRemarksForPi(approvalHist.getApproverRemarks());
//				pr.setCancelledByForPi(userName);
//				pr.setCancelledDateForPi(LocalDate.now());
//				proformaInvoiceHdrRepo.save(pr);
//				return pr;
//			}
//
//		}
		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("ProformaInvoiceProcess".equals(appType)) {
				ProformaInvoiceHdr pr = proformaInvoiceHdrRepo.findById(entityId)
						.orElseThrow(() -> new Exception("Proforma Invoice Module not found"));

				pr.setExportInvoiceStatusId(40l);
				pr.setCancelRemarksForPi(approvalHist.getApproverRemarks());
				pr.setCancelledByForPi(userName);
				pr.setCancelledDateForPi(LocalDate.now());
				proformaInvoiceHdrRepo.save(pr);
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("ProformaInvoiceProcess".equals(appType)) {
					ProformaInvoiceHdr pr = proformaInvoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Proforma Invoice Module not found"));

					pr.setExportInvoiceStatusId(30l);
					pr.setApprovedByForPi(userName);
					pr.setApprovedDateForPi(LocalDate.now());
					proformaInvoiceHdrRepo.save(pr);
					RfqHdr rfqHdr = rfqHdrRepo.findById(pr.getRfqHdrId())
							.orElseThrow(() -> new IllegalArgumentException("Rfq HDR ID Not Found"));
					rfqHdr.setProformaStatus("Closed");
					rfqHdrRepo.save(rfqHdr);
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				if ("ProformaInvoiceProcess".equals(appType)) {
					ProformaInvoiceHdr pr = proformaInvoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Proforma Invoice Module not found"));

					pr.setExportInvoiceStatusId(20l);
					proformaInvoiceHdrRepo.save(pr);

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

	public DeliveryNoteHdr updateDeliveryNoteApproval(ApprovalsHistory approvalHist) throws Exception {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("DeliveryNoteProcess".equals(appType)) {
				DeliveryNoteHdr pr = deliveryNoteHdrRepo.findById(entityId)
						.orElseThrow(() -> new Exception("Delivery Note Module not found"));

				pr.setExportInvoiceStatusId(40l);
				pr.setCancelRemarksForDn(approvalHist.getApproverRemarks());
				pr.setCancelledByForDn(userName);
				pr.setCancelledDateForDn(LocalDate.now());
				deliveryNoteHdrRepo.save(pr);
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("DeliveryNoteProcess".equals(appType)) {
					DeliveryNoteHdr pr = deliveryNoteHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Delivery Note Module not found"));

					pr.setExportInvoiceStatusId(30l);
					pr.setApprovedByForDn(userName);
					pr.setApprovedDateForDn(LocalDate.now());
					deliveryNoteHdrRepo.save(pr);
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				if ("DeliveryNoteProcess".equals(appType)) {
					DeliveryNoteHdr pr = deliveryNoteHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Delivery Note Module not found"));

					pr.setExportInvoiceStatusId(20l);
					deliveryNoteHdrRepo.save(pr);

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

	public WeighBridgeDetails updateWeighBridgeApproval(ApprovalsHistory approvalHist) throws Exception {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("WeighBridgeProcess".equals(appType)) {
				WeighBridgeDetails pr = weighBridgeDetailsRepo.findById(entityId)
						.orElseThrow(() -> new Exception("Weigh Bridge Module not found"));

				pr.setStatusId(40l);
				pr.setCancelRemarks(approvalHist.getApproverRemarks());
				pr.setCancelledBy(userName);
				pr.setCancelledDate(LocalDate.now());
				weighBridgeDetailsRepo.save(pr);
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("WeighBridgeProcess".equals(appType)) {
					WeighBridgeDetails pr = weighBridgeDetailsRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Weigh Bridge Module not found"));

					pr.setStatusId(30l);
					pr.setApprovedBy(userName);
					pr.setApprovedOn(LocalDate.now());
					weighBridgeDetailsRepo.save(pr);
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				if ("WeighBridgeProcess".equals(appType)) {
					WeighBridgeDetails pr = weighBridgeDetailsRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Weigh Bridge Module not found"));

					pr.setStatusId(20l);
					weighBridgeDetailsRepo.save(pr);

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

	public ExportInvoiceHdr updateExportInvoiceProcessApproval(ApprovalsHistory approvalHist) throws Exception {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("ExportInvoiceProcess".equals(appType)) {
				ExportInvoiceHdr pr = exportInvoiceHdrRepo.findById(entityId)
						.orElseThrow(() -> new Exception("Delivery Note Module not found"));

				pr.setExportInvoiceStatusId(40l);
				pr.setCancelRemarksForEi(approvalHist.getApproverRemarks());
				pr.setCancelledByForEi(userName);
				pr.setCancelledDateForEi(LocalDate.now());
				exportInvoiceHdrRepo.save(pr);
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("ExportInvoiceProcess".equals(appType)) {
					ExportInvoiceHdr pr = exportInvoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Delivery Note Module not found"));

					pr.setExportInvoiceStatusId(30l);
					pr.setApprovedByForEi(userName);
					pr.setApprovedDateForEi(LocalDate.now());
					exportInvoiceHdrRepo.save(pr);
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				if ("ExportInvoiceProcess".equals(appType)) {
					ExportInvoiceHdr pr = exportInvoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Delivery Note Module not found"));

					pr.setExportInvoiceStatusId(20l);
					exportInvoiceHdrRepo.save(pr);

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

	@Transactional
	public QcComplaintHdr updateInvoiceComplaintApproval(ApprovalsHistory approvalHist) throws Exception {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("InvoiceComplaint".equals(appType)) {
				QcComplaintHdr pr = qcComplaintHdrRepo.findById(entityId)
						.orElseThrow(() -> new Exception("QC Complaint Hdr not found"));

				QcComplaintHdrTransaction hdrTran = new QcComplaintHdrTransaction();
				BeanUtils.copyProperties(pr, hdrTran, "id", "natureOfComplaint", "invoiceHdr", "complaintStatusMaster",
						"product");
				hdrTran.setQcComplaintHdrId(pr.getId());

				hdrTran = qcComplaintHdrTransactionRepo.save(hdrTran);

				List<QcComplaintDetails> qcDets = qcComplaintDetailRepo.findByComplaintEntryId(pr.getId());
				for (QcComplaintDetails det : qcDets) {
					QcComplaintDetailTransaction qcDetTrans = new QcComplaintDetailTransaction();
					BeanUtils.copyProperties(det, qcDetTrans, "complaintEntryId", "qcComplaintHdr",
							"complaintWorkFlowDetail");
					qcDetTrans.setComplaintDetailId(det.getComplaintDetailId());
					qcDetTrans.setComplaintEntryId(hdrTran.getId());
					qcComplaintDetailTransactionRepo.save(qcDetTrans);
				}

				// delete all details after copying
				qcComplaintDetailRepo.deleteAll(qcDets);

				String apporoval = "InvoiceComplaint";

				Optional<ApprovalProcess> approvalProcess = appProcessRepo.findByProcessName(apporoval);
				if (approvalProcess.isPresent()) {

					int i = 0;
//					if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//						ApprovalsHistory approvalHistory = new ApprovalsHistory();
//						approvalHistory.setAppType(approvalProcess.get().getProcessName());
//						approvalHistory.setId(entry.getId());
//						approvalHistory.setAuthorityId(0);
//						approvalHistory.setShowApproval(0);
//						approvalHistory.setIsApproved(1);
//						approvalHistory.setApprovedBy(entry.getCreatedBy());
//
//						approvalsHisRepo.save(approvalHistory);
//					}
					List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
					Collections.sort(authorities);
					for (ApprovalAuthorities authority : authorities) {
						ApprovalsHistory approvalHistory = new ApprovalsHistory();
						approvalHistory.setAppType(approvalProcess.get().getProcessName());
						approvalHistory.setId(pr.getId());
						approvalHistory.setAuthorityId(authority.getAuthorityId());
						if (approvalProcess.get().getApprovalType() == "Parallel") {
							approvalHistory.setShowApproval(1);
						} else {
							if (i == 0) {
								approvalHistory.setShowApproval(1);
							} else {
								approvalHistory.setShowApproval(0);
							}
						}

						approvalHistRepo.save(approvalHistory);
						i++;
					}

				}

				pr.setComplaintStatusId(110l);
				pr.setDepartmentId(null);
				pr.setDepartmentName(null);
				qcComplaintHdrRepo.save(pr);
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("InvoiceComplaint".equals(appType)) {
					QcComplaintHdr pr = qcComplaintHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("QC Complaint Hdr not found"));

					pr.setApprovalRemarks(approvalHist.getApproverRemarks());
					pr.setComplaintStatusId(70l);
					pr.setApprovedBy(userName);
					pr.setApprovedOn(LocalDateTime.now());
					qcComplaintHdrRepo.save(pr);
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				if ("InvoiceComplaint".equals(appType)) {
					QcComplaintHdr pr = qcComplaintHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("QC Complaint Hdr not found"));

					pr.setComplaintStatusId(60l);
					qcComplaintHdrRepo.save(pr);

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

	@Transactional
	public ExportInvoiceHdr updateCfaInvoiceStockApproval(ApprovalsHistory approvalHist) throws Exception {
		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ApprovalsHistory> appHistOpt = approvalHistRepo.findById(approvalHist.getApprovalHistoryId());
		if (!appHistOpt.isPresent()) {
			throw new IllegalStateException("Approval history not found");
		}

		ApprovalsHistory appHistFromDb = appHistOpt.get();
		String appType = appHistFromDb.getAppType();
		Long entityId = appHistFromDb.getId();

		// Update approval history fields
		appHistFromDb.setIsApproved(approvalHist.getIsApproved());
		appHistFromDb.setIsCancelled(approvalHist.getIsCancelled());
		appHistFromDb.setApproverRemarks(approvalHist.getApproverRemarks());
		appHistFromDb.setApprovedBy(approvalHist.getApprovedBy());
		appHistFromDb.setUpdatedOn(LocalDateTime.now());
		appHistFromDb = approvalHistRepo.save(appHistFromDb);

		// If Cancelled
		if (approvalHist.getIsCancelled() == 1) {
			approvalHistRepo.updateShowApproval(appType, entityId);
			if ("CfaStockInvoiceProcess".equals(appType)) {
				ExportInvoiceHdr pr = exportInvoiceHdrRepo.findById(entityId)
						.orElseThrow(() -> new Exception("Export Invoice Module not found"));

				pr.setCfaStockApproval(false);
				pr.setCfaStockCancelledRemarks(approvalHist.getApproverRemarks());
				pr.setCfaStockCancelledBy(userName);
				pr.setCfaStockCancelledDate(LocalDate.now());
				exportInvoiceHdrRepo.save(pr);
				return pr;
			}

		}

		// If Approved
		else if (approvalHist.getIsCancelled() == 0) {
			List<ApprovalsHistory> pendingApprovals = approvalHistRepo.findByIsApprovedAndAppTypeAndId(0, appType,
					entityId);

			if (pendingApprovals.isEmpty()) {
				// Final approval
				if ("CfaStockInvoiceProcess".equals(appType)) {
					ExportInvoiceHdr pr = exportInvoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Export Invoice Module not found"));

					pr.setCfaStockApproval(false);
					pr.setCfaStockApprovalRemarks(approvalHist.getApproverRemarks());
					pr.setCfaStockApprovedBy(userName);
					pr.setCfaStockApprovedDate(LocalDate.now());
					exportInvoiceHdrRepo.save(pr);
					return pr;
				}
			} else {
				// Intermediate approval
				ApprovalsHistory nextApproval = pendingApprovals.get(0);
				nextApproval.setShowApproval(1);
				approvalHistRepo.save(nextApproval);

				if ("CfaStockInvoiceProcess".equals(appType)) {
					ExportInvoiceHdr pr = exportInvoiceHdrRepo.findById(entityId)
							.orElseThrow(() -> new Exception("Export Invoice Module not found"));

					return pr;
				}
			}

		}

		// If not PriceRequest or unhandled case
		throw new Exception("Approval update failed or unsupported type.");
	}

}