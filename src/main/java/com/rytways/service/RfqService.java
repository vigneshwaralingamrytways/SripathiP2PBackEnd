package com.rytways.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.Categories.ActiveStatus;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.dto.RfqPriceWorkingDto;
import com.rytways.model.ApprovalAuthorities;
import com.rytways.model.ApprovalProcess;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.ApprovalsHistoryBackups;
import com.rytways.model.ApprovalsHistoryBackupsNew;
import com.rytways.model.ApprovalsHistoryNew;
import com.rytways.model.CustomerMaster;
import com.rytways.model.ExportInvoiceStatusMaster;
import com.rytways.model.InvoiceCompanyMaster;
import com.rytways.model.InvoiceMenu;
import com.rytways.model.InvoiceMenuData;
import com.rytways.model.InvoiceMenuDataBackups;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.ProformaInvoiceDetail;
import com.rytways.model.ProformaInvoiceDetailBackups;
import com.rytways.model.ProformaInvoiceHdr;
import com.rytways.model.ProformaInvoiceHdrBackups;
import com.rytways.model.RfqDetail;
import com.rytways.model.RfqDetailBackups;
import com.rytways.model.RfqHdr;
import com.rytways.model.RfqHdrBackups;
import com.rytways.repository.ApprovalProcessRepo;
import com.rytways.repository.ApprovalsHistoryBackupsNewRepo;
import com.rytways.repository.ApprovalsHistoryBackupsRepo;
import com.rytways.repository.ApprovalsHistoryNewRepo;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.ExportInvoiceStatusMasterRepo;
import com.rytways.repository.IncoTermsRepo;
import com.rytways.repository.InvoiceCompanyRepo;
import com.rytways.repository.InvoiceMenuDataBackupsRepo;
import com.rytways.repository.InvoiceMenuDataRepo;
import com.rytways.repository.InvoiceMenuRepo;
import com.rytways.repository.ModeOfPackagingRepo;
import com.rytways.repository.OrderSpecificationBackupsRepository;
import com.rytways.repository.OrderSpecificationRepo;
import com.rytways.repository.PortOfDischargeRepo;
import com.rytways.repository.PortOfLoadingRepo;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ProformaInvoiceDetailBackupsRepository;
import com.rytways.repository.ProformaInvoiceDetailRepo;
import com.rytways.repository.ProformaInvoiceHdrBackupsRepository;
import com.rytways.repository.ProformaInvoiceHdrRepo;
import com.rytways.repository.RfqDetailBackupsRepository;
import com.rytways.repository.RfqDetailRepo;
import com.rytways.repository.RfqHdrBackupsRepository;
import com.rytways.repository.RfqHdrRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.RfqHdrSpecification;

@Service
public class RfqService {
	private static final Long STATUS_REQUESTED = 10L;
	private static final Long STATUS_MODIFIED = 20L;
	@Autowired
	private RfqHdrRepo rfqHdrRepo;
	@Autowired
	private ApprovalsHistoryBackupsRepo approvalsHisBackupsRepo;
	@Autowired
	private ProformaInvoiceHdrRepo proformaInvoiceHdrRepo;

	@Autowired
	private ProformaInvoiceDetailRepo proformaInvoiceDetailRepo;
	@Autowired
	private ProformaInvoiceHdrBackupsRepository proformaInvoiceHdrBackupsRepo;
	@Autowired
	private ProformaInvoiceDetailBackupsRepository proformaInvoiceDetailBackupsRepo;

	@Autowired
	private RfqDetailRepo rfqDetailRepo;

	@Autowired
	private OrderSequenceService orderSequenceService;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Autowired
	private ExportInvoiceStatusMasterRepo exportInvoiceStatusMasterRepo;

	@Autowired
	private ApprovalProcessRepo approvalRepo;
	@Autowired
	private OrderSpecificationBackupsRepository orderSpecificationBackupsRepo;

	@Autowired
	private OrderSpecificationRepo orderSpecificationRepo;
	@Autowired
	private ApprovalsHistoryRepo approvalsHisRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private InvoiceCompanyRepo invoiceCompanyRepo;

	@Autowired
	private IncoTermsRepo incoTermsRepo;

	@Autowired
	private ModeOfPackagingRepo modeOfPackagingRepo;

	@Autowired
	private InvoiceMenuRepo invoiceMenuRepo;

	@Autowired
	private InvoiceMenuDataRepo invoiceMenuDataRepo;
	@Autowired
	private InvoiceMenuDataBackupsRepo invoiceMenuDataBackupsRepo;

	@Autowired
	private ApprovalsHistoryNewRepo approvalsHisNewRepo;

	@Autowired
	private ApprovalsHistoryBackupsNewRepo approvalsHisBackupsNewRepo;

	@Autowired
	private PortOfLoadingRepo portOfLoadingRepo;

	@Autowired
	private PortOfDischargeRepo portOfDischargeRepo;
	@Autowired
	private RfqHdrBackupsRepository rfqHdrBackupsRepo;
	@Autowired
	private RfqDetailBackupsRepository rfqDetailBackupsRepo;

	private boolean isRfqHdrChanged(RfqHdr existing, RfqHdr updated) {

		return !Objects.equals(existing.getRfqType(), updated.getRfqType())
				|| !Objects.equals(existing.getRfqNo(), updated.getRfqNo())
				|| !Objects.equals(existing.getRfqDate(), updated.getRfqDate())
				|| !Objects.equals(existing.getProductCategoryId(), updated.getProductCategoryId())
				|| existing.getCompanyId() != updated.getCompanyId()
				|| !Objects.equals(existing.getCompanyLocation(), updated.getCompanyLocation())
				|| !Objects.equals(existing.getUnit(), updated.getUnit())
				|| !Objects.equals(existing.getCustomer(), updated.getCustomer())
				|| !Objects.equals(existing.getDealerDirectCustomer(), updated.getDealerDirectCustomer())
				|| !Objects.equals(existing.getPaymentTerms(), updated.getPaymentTerms())
				|| !Objects.equals(existing.getCountry(), updated.getCountry())
				|| !Objects.equals(existing.getIncoTerms(), updated.getIncoTerms())
				|| !Objects.equals(existing.getModeOfTransport(), updated.getModeOfTransport())
				|| !Objects.equals(existing.getPortOfLoading(), updated.getPortOfLoading())
				|| !Objects.equals(existing.getPortOfDischarge(), updated.getPortOfDischarge())
				|| !Objects.equals(existing.getFinalDestination(), updated.getFinalDestination())
				|| !Objects.equals(existing.getModeOfPackaging(), updated.getModeOfPackaging())
				|| !Objects.equals(existing.getCurrency(), updated.getCurrency())
				|| !Objects.equals(existing.getExportInvoiceStatusId(), updated.getExportInvoiceStatusId())
				|| !Objects.equals(existing.getProformaStatus(), updated.getProformaStatus())
				|| !Objects.equals(existing.getProformaCreated(), updated.getProformaCreated())
				|| !Objects.equals(existing.getRemarks(), updated.getRemarks())
				|| !Objects.equals(existing.getOrderType(), updated.getOrderType())
				|| !Objects.equals(existing.getOrderStatus(), updated.getOrderStatus())
				|| !Objects.equals(existing.getDeliveryNoteStatus(), updated.getDeliveryNoteStatus())
				|| !Objects.equals(existing.getInoviceStatus(), updated.getInoviceStatus());
	}

	private boolean isRfqDetailsChangedList(List<RfqDetail> existingDetails, List<RfqDetail> updatedDetails) {

		if (existingDetails == null) {
			existingDetails = Collections.emptyList();
		}

		if (updatedDetails == null) {
			updatedDetails = Collections.emptyList();
		}

		if (existingDetails.size() != updatedDetails.size()) {
			return true;
		}

		List<RfqDetail> unmatchedUpdated = new ArrayList<>(updatedDetails);

		for (RfqDetail existing : existingDetails) {
			boolean matched = false;

			for (int i = 0; i < unmatchedUpdated.size(); i++) {
				if (!isRfqDetailChanged(existing, unmatchedUpdated.get(i))) {
					unmatchedUpdated.remove(i);
					matched = true;
					break;
				}
			}

			if (!matched) {
				return true;
			}
		}

		return false;
	}

	private boolean isRfqDetailChanged(RfqDetail existing, RfqDetail updated) {

		return !Objects.equals(existing.getProductQuality(), updated.getProductQuality())
				|| !Objects.equals(existing.getGsm(), updated.getGsm())
				|| !Objects.equals(existing.getSizeA(), updated.getSizeA())
				|| !Objects.equals(existing.getSizeB(), updated.getSizeB())
				|| !Objects.equals(existing.getSizeA1(), updated.getSizeA1())
				|| !Objects.equals(existing.getSizeB1(), updated.getSizeB1())
				|| !Objects.equals(existing.getGrain(), updated.getGrain())
				|| !Objects.equals(existing.getModeOfPacking(), updated.getModeOfPacking())
				|| !Objects.equals(existing.getUnit(), updated.getUnit())
				|| !Objects.equals(existing.getQuantity(), updated.getQuantity())
				|| !Objects.equals(existing.getBalanceQty(), updated.getBalanceQty())
				|| !Objects.equals(existing.getNoOfSheets(), updated.getNoOfSheets())
				|| !Objects.equals(existing.getReamWeight(), updated.getReamWeight())
				|| !Objects.equals(existing.getCoreID(), updated.getCoreID())
				|| !Objects.equals(existing.getReamOD(), updated.getReamOD())
				|| !Objects.equals(existing.getPckType(), updated.getPckType())
				|| !Objects.equals(existing.getProductId(), updated.getProductId())
				|| !Objects.equals(existing.getStdPrice(), updated.getStdPrice())
				|| !Objects.equals(existing.getNetAmt(), updated.getNetAmt())
				|| !Objects.equals(existing.getSpecStatus(), updated.getSpecStatus())
				|| !Objects.equals(existing.getStatus(), updated.getStatus())
				|| !Objects.equals(existing.getInvoicedQty(), updated.getInvoicedQty())
				|| !Objects.equals(existing.getIncentiveAmount(), updated.getIncentiveAmount())
				|| !Objects.equals(existing.getUom(), updated.getUom())
				|| !Objects.equals(existing.getSubProductId(), updated.getSubProductId())
				|| !Objects.equals(existing.getBaseGsr(), updated.getBaseGsr())
				|| !Objects.equals(existing.getExportPrice(), updated.getExportPrice());
	}

	public List<RfqHdr> getAllRfq() {
		LocalDate today = LocalDate.now();
		LocalDate oneMonthAgo = today.minusMonths(6);// 1 month to 2 months changed .. 2 to 6 months changed

		return rfqHdrRepo.findByRfqDateBetweenOrderByRfqHdrIdDesc(oneMonthAgo, today);
	}

	public RfqHdr findByRfqHdrId(Long rfqHdrId) {
		return rfqHdrRepo.findById(rfqHdrId).orElseThrow(null);
	}

	public List<RfqPriceWorkingDto> getPriceWorkingDataFromBackup(List<Long> rfqDetBackupIds) {

		// 1?? Fetch all menu data
		List<InvoiceMenuDataBackups> menuDataList = invoiceMenuDataBackupsRepo.findRfqPriceWorkingData("RFQ",
				rfqDetBackupIds);

		// 2?? Fetch all RFQ Details in one shot
		List<RfqDetailBackups> details = rfqDetailBackupsRepo.findAllById(rfqDetBackupIds);

		Map<Long, RfqDetailBackups> detailMap = details.stream()
				.collect(Collectors.toMap(RfqDetailBackups::getRfqDetBackupId, d -> d));

		// 3?? Create structure:
		// Map<Particular, Map<Product_GSM, Value>>
		Map<String, Map<String, String>> pivotMap = new LinkedHashMap<>();

		for (InvoiceMenuDataBackups data : menuDataList) {

			if (!"Yes".equalsIgnoreCase(data.getInvoiceMenu().getShowPreview())) {
				continue;
			}

			String particular = data.getInvoiceMenu().getTitle();

			RfqDetailBackups detail = detailMap.get(data.getReferenceId());

			if (detail == null)
				continue;

			StringBuilder columnKey = new StringBuilder();

			String uom = detail.getUom() == null ? "" : detail.getUom();
			BigDecimal sizeA = detail.getSizeA();
			BigDecimal sizeB = detail.getSizeB();
			if (uom.equalsIgnoreCase("Inch")) {
				sizeA = detail.getSizeA1() != null
						? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
						: sizeA;
				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
					sizeB = detail.getSizeB1() != null
							? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
							: sizeB;
				}
			}
			columnKey.append(detail.getProductQuality()).append("_").append(detail.getGsm()).append(" GSM ").append("(")
					.append(detail.getQuantity().doubleValue()).append("MT) ").append(sizeA);
			if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
				columnKey.append("X").append(sizeB);
			}
			columnKey.append(" ").append(uom);

			pivotMap.putIfAbsent(particular, new LinkedHashMap<>());

			pivotMap.get(particular).put(columnKey.toString(), data.getValue());
		}

		// 4?? Convert to DTO list
		List<RfqPriceWorkingDto> response = new ArrayList<>();

		for (Map.Entry<String, Map<String, String>> entry : pivotMap.entrySet()) {

			RfqPriceWorkingDto row = new RfqPriceWorkingDto();
			row.setParticular(entry.getKey());
			row.setValues(entry.getValue());

			response.add(row);
		}

		return response;
	}

	public List<RfqPriceWorkingDto> getPriceWorkingData(List<Long> rfqDetailIds) {

		// 1?? Fetch all menu data
		List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo.findRfqPriceWorkingData("RFQ", rfqDetailIds);

		// 2?? Fetch all RFQ Details in one shot
		List<RfqDetail> details = rfqDetailRepo.findAllById(rfqDetailIds);

		Map<Long, RfqDetail> detailMap = details.stream().collect(Collectors.toMap(RfqDetail::getRfqDetId, d -> d));

		// 3?? Create structure:
		// Map<Particular, Map<Product_GSM, Value>>
		Map<String, Map<String, String>> pivotMap = new LinkedHashMap<>();

		for (InvoiceMenuData data : menuDataList) {

			if (!"Yes".equalsIgnoreCase(data.getInvoiceMenu().getShowPreview())) {
				continue;
			}

			String particular = data.getInvoiceMenu().getTitle();

			RfqDetail detail = detailMap.get(data.getReferenceId());

			if (detail == null)
				continue;

			StringBuilder columnKey = new StringBuilder();

			String uom = detail.getUom() == null ? "" : detail.getUom();
			BigDecimal sizeA = detail.getSizeA();
			BigDecimal sizeB = detail.getSizeB();
			if (uom.equalsIgnoreCase("Inch")) {
				sizeA = detail.getSizeA1() != null
						? detail.getSizeA1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
						: sizeA;
				if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
					sizeB = detail.getSizeB1() != null
							? detail.getSizeB1().divide(BigDecimal.valueOf(2.54), 1, RoundingMode.HALF_UP)
							: sizeB;
				}
			}
			columnKey.append(detail.getProduct().getQuality()).append("_").append(detail.getGsm()).append(" GSM ")
					.append("(").append(detail.getQuantity().doubleValue()).append("MT) ").append(sizeA);
			if (sizeB != null && sizeB.compareTo(BigDecimal.ZERO) > 0) {
				columnKey.append("X").append(sizeB);
			}
			columnKey.append(" ").append(uom);

			pivotMap.putIfAbsent(particular, new LinkedHashMap<>());

			pivotMap.get(particular).put(columnKey.toString(), data.getValue());
		}

		// 4?? Convert to DTO list
		List<RfqPriceWorkingDto> response = new ArrayList<>();

		for (Map.Entry<String, Map<String, String>> entry : pivotMap.entrySet()) {

			RfqPriceWorkingDto row = new RfqPriceWorkingDto();
			row.setParticular(entry.getKey());
			row.setValues(entry.getValue());

			response.add(row);
		}

		return response;
	}

	@Transactional
	public RfqHdr createRfq(RfqHdr rfqHdr) {

		try {
			String rfqNo = orderSequenceService.getNextRfqNo(LocalDate.now());
			List<ProductCatalog> products = productRepository.findAll();
			rfqHdr.setRfqNo(rfqNo);
			if (rfqHdr.getRfqDate() != null) {
				rfqHdr.setRfqDate(rfqHdr.getRfqDate());
			} else
				rfqHdr.setRfqDate(LocalDate.now());
			rfqHdr.setExportInvoiceStatusId(10l);
			rfqHdr.setProformaStatus("Open");
			rfqHdr.setProformaCreated("No");
			int companyId = 1;
			rfqHdr.setCompanyId(companyId);
			Optional<InvoiceCompanyMaster> companyMas = invoiceCompanyRepo.findById(companyId);
			if (companyMas.isPresent())
				rfqHdr.setCompanyLocation(companyMas.get().getCompanyAddress());

			String unit = rfqHdr.getRfqDetails().get(0).getUnit();
			rfqHdr.setUnit(unit);

			Optional<CustomerMaster> custMast = customerRepository.findById(rfqHdr.getCustomer());
			CustomerMaster cust = custMast.get();
			if ("Customer".equalsIgnoreCase(cust.getCustomerType())) {
				rfqHdr.setCustomer(rfqHdr.getCustomer());
				rfqHdr.setDealerDirectCustomer(cust.getDealerId());
			} else {
				rfqHdr.setCustomer(rfqHdr.getCustomer());
				rfqHdr.setDealerDirectCustomer(rfqHdr.getCustomer());
			}
			rfqHdr = rfqHdrRepo.save(rfqHdr);

			for (RfqDetail detail : rfqHdr.getRfqDetails()) {

				ProductCatalog productCatalog = products.stream()
						.filter(p -> p.getQuality().equals(detail.getProductQuality())).findFirst()
						.orElseThrow(() -> new IllegalArgumentException("Product Not Found"));

				detail.setProductId(productCatalog.getId());
				detail.setBalanceQty(detail.getQuantity());

				if ("Inch".equalsIgnoreCase(detail.getUom())) {
					detail.setSizeA1(detail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
					if (detail.getSizeB1() != null && detail.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
						detail.setSizeB1(detail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
					}
				}
				detail.setRfqHdrId(rfqHdr.getRfqHdrId());
				RfqDetail savedDetail = rfqDetailRepo.save(detail);

				if (detail.getDynamicFields() != null && !detail.getDynamicFields().isEmpty()) {

					for (Map.Entry<String, String> entry : detail.getDynamicFields().entrySet()) {

						InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());

						if (menu != null) {

							InvoiceMenuData data = new InvoiceMenuData();
							data.setReferenceId(savedDetail.getRfqDetId());
							data.setInvoiceMenuId(menu.getId());
							data.setValue(entry.getValue());
							data.setReferenceType("RFQ");

							invoiceMenuDataRepo.save(data);
						}
					}
				}
			}

//			String apporoval = "RFQProcess";
//
//			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
//			if (approvalProcess.isPresent()) {
//
//				int i = 0;
//				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
//					ApprovalsHistory approvalHistory = new ApprovalsHistory();
//					approvalHistory.setAppType(approvalProcess.get().getProcessName());
//					approvalHistory.setId(rfqHdr.getRfqHdrId());
//					approvalHistory.setAuthorityId(0);
//					approvalHistory.setShowApproval(0);
//					approvalHistory.setIsApproved(1);
//					approvalHistory.setApprovedBy(rfqHdr.getCreatedBy());
//
//					approvalsHisRepo.save(approvalHistory);
//				}
//				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
//				Collections.sort(authorities);
//				for (ApprovalAuthorities authority : authorities) {
//					ApprovalsHistory approvalHistory = new ApprovalsHistory();
//					approvalHistory.setAppType(approvalProcess.get().getProcessName());
//					approvalHistory.setId(rfqHdr.getRfqHdrId());
//					approvalHistory.setAuthorityId(authority.getAuthorityId());
//					if (approvalProcess.get().getApprovalType() == "Parallel") {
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
			String apporoval = "RFQProcess";

			Optional<ApprovalProcess> approvalProcess = approvalRepo.findByProcessName(apporoval);
			if (approvalProcess.isPresent()) {

				if (approvalProcess.get().getIncludeCreator() == ActiveStatus.Yes) {
					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId(rfqHdr.getRfqHdrId());
					approvalHistory.setAuthorityId(0);
					approvalHistory.setShowApproval(0);
					approvalHistory.setIsApproved(1);
					approvalHistory.setApprovedBy(rfqHdr.getCreatedBy());

					approvalsHisRepo.save(approvalHistory);
				}

				List<ApprovalAuthorities> authorities = approvalProcess.get().getAuthorities();
				Collections.sort(authorities);

				if (!authorities.isEmpty()) {
					ApprovalAuthorities authority = authorities.get(0);

					ApprovalsHistory approvalHistory = new ApprovalsHistory();
					approvalHistory.setAppType(approvalProcess.get().getProcessName());
					approvalHistory.setId(rfqHdr.getRfqHdrId());
					approvalHistory.setAuthorityId(authority.getAuthorityId());
					approvalHistory.setShowApproval(1);
					approvalHistory.setIsApproved(0);
					approvalHistory.setIsCancelled(0);

					approvalsHisRepo.save(approvalHistory);
				}
			}
			// ========== STEP 3: RETURN FULL INVOICE DETAILS ==========
			RfqHdr updatedHdr = rfqHdrRepo.findById(rfqHdr.getRfqHdrId())
					.orElseThrow(() -> new RuntimeException("RFQ not found"));

			Optional<ProductGroupMaster> productGroupOpt = productGroupMasterRepo
					.findById(rfqHdr.getProductCategoryId());
			Optional<CustomerMaster> customerMasterOpt = customerRepository.findById(rfqHdr.getDealerDirectCustomer());
			Optional<ExportInvoiceStatusMaster> status = exportInvoiceStatusMasterRepo
					.findById(rfqHdr.getExportInvoiceStatusId());
			if (productGroupOpt.isPresent())
				updatedHdr.setProductGroupMaster(productGroupOpt.get());

			if (status.isPresent())
				updatedHdr.setStatusMaster(status.get());

			if (customerMasterOpt.isPresent())
				updatedHdr.setDealers(customerMasterOpt.get());

			List<RfqDetail> dets = rfqDetailRepo.findByRfqHdrId(updatedHdr.getRfqHdrId());
			for (RfqDetail det : dets) {
				List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
						.findByReferenceIdAndReferenceType(det.getRfqDetId(), "RFQ");
				Map<String, String> dynamicFields = new HashMap<>();

				for (InvoiceMenuData data : menuDataList) {

					InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);

					if (menu != null) {
						dynamicFields.put(menu.getMenuVariable(), data.getValue());
					}
				}

				det.setDynamicFields(dynamicFields); // IMPORTANT
				det.setRfqHdr(updatedHdr);
			}
			updatedHdr.setRfqDetails(dets);
			return updatedHdr;
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	public void setTheValuesInPIHdr(ProformaInvoiceHdr piHdr, RfqHdr rfqHdr) {

		piHdr.setRfqType(rfqHdr.getRfqType());
		piHdr.setProductCategoryId(rfqHdr.getProductCategoryId());
		piHdr.setBillTo(rfqHdr.getBillTo());
		piHdr.setCompanyId(rfqHdr.getCompanyId());
		piHdr.setCompanyLocation(rfqHdr.getCompanyLocation());
		piHdr.setUnit(rfqHdr.getUnit());
		piHdr.setCustomer(rfqHdr.getCustomer());
		piHdr.setDealerDirectCustomer(rfqHdr.getDealerDirectCustomer());
		piHdr.setPaymentTerms(rfqHdr.getPaymentTerms());
		piHdr.setCountry(rfqHdr.getCountry());
		piHdr.setIncoTerms(rfqHdr.getIncoTerms());
		piHdr.setModeOfTransport(rfqHdr.getModeOfTransport());
		piHdr.setPortOfLoading(rfqHdr.getPortOfLoading());
		piHdr.setPortOfDischarge(rfqHdr.getPortOfDischarge());
		piHdr.setFinalDestination(rfqHdr.getFinalDestination());
		piHdr.setModeOfPackaging(rfqHdr.getModeOfPackaging());
		piHdr.setCurrency(rfqHdr.getCurrency());
		piHdr.setExportInvoiceStatusId(rfqHdr.getExportInvoiceStatusId());
		piHdr.setRemarks(rfqHdr.getRemarks());
		piHdr.setOrderType(rfqHdr.getOrderType());
		piHdr.setOrderStatus(rfqHdr.getOrderStatus());
	}

	public void settheValuesInPIDetails(ProformaInvoiceDetail piDetail, RfqDetail rfqDetail) {

		piDetail.setProductQuality(rfqDetail.getProductQuality());
		piDetail.setGsm(rfqDetail.getGsm());
		piDetail.setSizeA(rfqDetail.getSizeA());
		piDetail.setSizeB(rfqDetail.getSizeB());
		piDetail.setSizeA1(rfqDetail.getSizeA1());
		piDetail.setSizeB1(rfqDetail.getSizeB1());
		piDetail.setGrain(rfqDetail.getGrain());
		piDetail.setModeOfPacking(rfqDetail.getModeOfPacking());
		piDetail.setUnit(rfqDetail.getUnit());
		piDetail.setQuantity(rfqDetail.getQuantity());
		piDetail.setBalanceQty(rfqDetail.getBalanceQty());
		piDetail.setNoOfSheets(rfqDetail.getNoOfSheets());
		piDetail.setReamWeight(rfqDetail.getReamWeight());
		piDetail.setCoreID(rfqDetail.getCoreID());
		piDetail.setReamOD(rfqDetail.getReamOD());
		piDetail.setPckType(rfqDetail.getPckType());
		piDetail.setStdPrice(rfqDetail.getStdPrice());
		piDetail.setProductId(rfqDetail.getProductId());
		piDetail.setNetAmt(rfqDetail.getNetAmt());
		piDetail.setSpecStatus(rfqDetail.getSpecStatus());
		piDetail.setInvoicedQty(rfqDetail.getInvoicedQty());
		piDetail.setIncentiveAmount(rfqDetail.getIncentiveAmount());
		piDetail.setUom(rfqDetail.getUom());
		piDetail.setSubProductId(rfqDetail.getSubProductId());
		piDetail.setBaseGsr(rfqDetail.getBaseGsr());
		piDetail.setExportPrice(rfqDetail.getExportPrice());
		piDetail.setDynamicFields(rfqDetail.getDynamicFields());
		Map<String, String> dyn = rfqDetail.getDynamicFields();
	    if (dyn != null) {

	        String hsn = dyn.get("hsnCode");
	        if (hsn == null) hsn = dyn.get("hsCode");
	        if (hsn == null) hsn = dyn.get("hsn_code");
	        if (hsn != null && !hsn.trim().equalsIgnoreCase("Select")) {
	            piDetail.setHsnCode(hsn);
	        } else {
	            piDetail.setHsnCode("");
	        }

	        String nomenclature = dyn.get("nomenclature");
	        if (nomenclature != null) {
	            piDetail.setNomenclature(nomenclature);
	        } else {
	            piDetail.setNomenclature("");
	        }

	        String specialInstructions = dyn.get("specialInstructions");
	        if (specialInstructions != null) {
	            piDetail.setSpecialInstructions(specialInstructions);
	        } else {
	            piDetail.setSpecialInstructions("");
	        }
	    } else {
	        piDetail.setHsnCode("");
	        piDetail.setNomenclature("");
	        piDetail.setSpecialInstructions("");
	    }

	    if (piDetail.getProductPrice() == null) {
	        piDetail.setProductPrice(Double.valueOf(0));
	    }

	    if (piDetail.getStatus() == null) {
	        piDetail.setStatus("Open");
	    }
	}

	@Transactional
	public RfqHdr updateRfqNew(RfqHdr rfqHdr) {

		try {
			List<ProductCatalog> products = productRepository.findAll();

			RfqHdr existingRfqHdr = rfqHdrRepo.findById(rfqHdr.getRfqHdrId())
					.orElseThrow(() -> new IllegalArgumentException("Rfq Hdr Id Not Found"));

			RfqHdrBackups rfqHdrBackups = new RfqHdrBackups();
			Long originalStatusId = existingRfqHdr.getExportInvoiceStatusId();
			String originalProformaStatus = existingRfqHdr.getProformaStatus();
			String originalProformaCreated = existingRfqHdr.getProformaCreated();
//			existingRfqHdr.setExportInvoiceStatusId(50l);

			Long nextVersion = 1L;
			Optional<RfqHdrBackups> latestOpt = rfqHdrBackupsRepo
					.findLatestBackupsByRfqHdrId(existingRfqHdr.getRfqHdrId());

			if (latestOpt.isPresent() && latestOpt.get().getVersion() != null) {
				nextVersion = latestOpt.get().getVersion() + 1;
			}

			rfqHdrBackups.setVersion(nextVersion);
			rfqHdrBackups.setRfqHdrId(existingRfqHdr.getRfqHdrId());

			rfqHdrBackups.setRfqType(existingRfqHdr.getRfqType());
			rfqHdrBackups.setRfqNo(existingRfqHdr.getRfqNo());
			rfqHdrBackups.setRfqDate(existingRfqHdr.getRfqDate());
			rfqHdrBackups.setProductCategoryId(existingRfqHdr.getProductCategoryId());

			rfqHdrBackups.setBillTo(existingRfqHdr.getBillTo());
			rfqHdrBackups.setCompanyId(existingRfqHdr.getCompanyId());
			rfqHdrBackups.setCompanyLocation(existingRfqHdr.getCompanyLocation());
			rfqHdrBackups.setUnit(existingRfqHdr.getUnit());

			rfqHdrBackups.setCustomer(existingRfqHdr.getCustomer());
			rfqHdrBackups.setDealerDirectCustomer(existingRfqHdr.getDealerDirectCustomer());

			rfqHdrBackups.setPaymentTerms(existingRfqHdr.getPaymentTerms());
			rfqHdrBackups.setCountry(existingRfqHdr.getCountry());
			rfqHdrBackups.setIncoTerms(existingRfqHdr.getIncoTerms());
			rfqHdrBackups.setModeOfTransport(existingRfqHdr.getModeOfTransport());

			rfqHdrBackups.setPortOfLoading(existingRfqHdr.getPortOfLoading());
			rfqHdrBackups.setPortOfDischarge(existingRfqHdr.getPortOfDischarge());
			rfqHdrBackups.setFinalDestination(existingRfqHdr.getFinalDestination());
			rfqHdrBackups.setModeOfPackaging(existingRfqHdr.getModeOfPackaging());
			rfqHdrBackups.setCurrency(existingRfqHdr.getCurrency());

			rfqHdrBackups.setExportInvoiceStatusId(existingRfqHdr.getExportInvoiceStatusId());
			rfqHdrBackups.setProformaStatus(existingRfqHdr.getProformaStatus());
			rfqHdrBackups.setProformaCreated(existingRfqHdr.getProformaCreated());
			rfqHdrBackups.setRemarks(existingRfqHdr.getRemarks());

			rfqHdrBackups.setApprovedByForRfq(existingRfqHdr.getApprovedByForRfq());
			rfqHdrBackups.setApprovedDateForRfq(existingRfqHdr.getApprovedDateForRfq());

			rfqHdrBackups.setCancelRemarksForRfq(existingRfqHdr.getCancelRemarksForRfq());
			rfqHdrBackups.setCancelledByForRfq(existingRfqHdr.getCancelledByForRfq());
			rfqHdrBackups.setCancelledDateForRfq(existingRfqHdr.getCancelledDateForRfq());

			rfqHdrBackups.setOrderType(existingRfqHdr.getOrderType());
			rfqHdrBackups.setOrderStatus(existingRfqHdr.getOrderStatus());
			rfqHdrBackups.setDeliveryNoteStatus(existingRfqHdr.getDeliveryNoteStatus());
			rfqHdrBackups.setInoviceStatus(existingRfqHdr.getInoviceStatus());

			RfqHdrBackups savedHdrBackup = rfqHdrBackupsRepo.save(rfqHdrBackups);
			List<RfqDetail> existingDetailsList = rfqDetailRepo.findByRfqHdrId(existingRfqHdr.getRfqHdrId());

			for (RfqDetail rfqExistingDetails : existingDetailsList) {

				RfqDetailBackups rfqDetailsBackups = new RfqDetailBackups();

				rfqDetailsBackups.setProductId(rfqExistingDetails.getProductId());

				rfqDetailsBackups.setBalanceQty(rfqExistingDetails.getQuantity());
				rfqDetailsBackups.setProductQuality(rfqExistingDetails.getProductQuality());
				rfqDetailsBackups.setGsm(rfqExistingDetails.getGsm());
				rfqDetailsBackups.setQuantity(rfqExistingDetails.getQuantity());

				rfqDetailsBackups.setSizeA(rfqExistingDetails.getSizeA());
				rfqDetailsBackups.setSizeB(rfqExistingDetails.getSizeB());
				rfqDetailsBackups.setSizeA1(rfqExistingDetails.getSizeA1());
				rfqDetailsBackups.setSizeB1(rfqExistingDetails.getSizeB1());
				rfqDetailsBackups.setGrain(rfqExistingDetails.getGrain());
				rfqDetailsBackups.setModeOfPacking(rfqExistingDetails.getModeOfPacking());
				rfqDetailsBackups.setUnit(rfqExistingDetails.getUnit());
				rfqDetailsBackups.setBalanceQty(rfqExistingDetails.getBalanceQty());
				rfqDetailsBackups.setNoOfSheets(rfqExistingDetails.getNoOfSheets());
				rfqDetailsBackups.setReamWeight(rfqExistingDetails.getReamWeight());
				rfqDetailsBackups.setCoreID(rfqExistingDetails.getCoreID());
				rfqDetailsBackups.setReamOD(rfqExistingDetails.getReamOD());
				rfqDetailsBackups.setPckType(rfqExistingDetails.getPckType());
				rfqDetailsBackups.setStdPrice(rfqExistingDetails.getStdPrice());
				rfqDetailsBackups.setNetAmt(rfqExistingDetails.getNetAmt());
				rfqDetailsBackups.setSpecStatus(rfqExistingDetails.getSpecStatus());
				rfqDetailsBackups.setStatus(rfqExistingDetails.getStatus());
				rfqDetailsBackups.setInvoicedQty(rfqExistingDetails.getInvoicedQty());
				rfqDetailsBackups.setIncentiveAmount(rfqExistingDetails.getIncentiveAmount());
				rfqDetailsBackups.setUom(rfqExistingDetails.getUom());
				rfqDetailsBackups.setSubProductId(rfqExistingDetails.getSubProductId());
				rfqDetailsBackups.setBaseGsr(rfqExistingDetails.getBaseGsr());
				rfqDetailsBackups.setExportPrice(rfqExistingDetails.getExportPrice());
				rfqDetailsBackups.setRfqHdrId(existingRfqHdr.getRfqHdrId());
				rfqDetailsBackups.setRfqDetId(rfqExistingDetails.getRfqDetId());

				rfqDetailsBackups.setRfqHdrBackupId(savedHdrBackup.getRfqHdrBackupId());
				rfqDetailsBackups.setVersion(savedHdrBackup.getVersion());
				RfqDetailBackups savedDetail = rfqDetailBackupsRepo.save(rfqDetailsBackups);

				List<InvoiceMenuData> existingMenuDataList = invoiceMenuDataRepo
						.findByReferenceIdAndReferenceType(rfqExistingDetails.getRfqDetId(), "RFQ");

				for (InvoiceMenuData existingData : existingMenuDataList) {
					InvoiceMenuDataBackups dataBackup = new InvoiceMenuDataBackups();
					dataBackup.setReferenceId(savedDetail.getRfqDetBackupId());
					dataBackup.setInvoiceMenuId(existingData.getInvoiceMenuId());
					dataBackup.setValue(existingData.getValue());
					dataBackup.setReferenceType(existingData.getReferenceType());
					dataBackup.setBackupedOn(LocalDateTime.now());
					dataBackup.setCreatedBy(existingData.getCreatedBy());
					dataBackup.setCreatedOn(existingData.getCreatedOn());
					dataBackup.setInvoiceMenuDataId(existingData.getInvoiceMenuDataId());
					dataBackup.setUpdatedBy(existingData.getUpdatedBy());
					dataBackup.setUpdatedOn(existingData.getUpdatedOn());

					List<InvoiceMenuDataBackups> imDBackups = invoiceMenuDataBackupsRepo
							.findByReferenceIdAndReferenceType(savedDetail.getRfqDetBackupId(), "RFQ");
					Long imDVersion = 1L;
					if (!imDBackups.isEmpty()) {
						dataBackup.setVersion(imDBackups.get(0).getVersion() + 1);
					}
					dataBackup.setVersion(imDVersion);
					invoiceMenuDataBackupsRepo.save(dataBackup);
				}
			}
			List<ApprovalsHistory> approvalHist =
			        approvalsHisRepo.findByAppTypeAndId(
			                "RFQProcess", existingRfqHdr.getRfqHdrId());

			for (ApprovalsHistory h : approvalHist) {
			    ApprovalsHistoryBackups backup = new ApprovalsHistoryBackups();

			    backup.setOriginalApprovalHistoryId(h.getApprovalHistoryId());
			    backup.setApprover(h.getApprover());
			    backup.setApproverRemarks(h.getApproverRemarks());
			    backup.setAuthorityId(h.getAuthorityId());
			    backup.setId(h.getId());
			    backup.setAppType(h.getAppType());
			    backup.setShowApproval(h.getShowApproval());
			    backup.setIsApproved(h.getIsApproved());
			    backup.setIsCancelled(h.getIsCancelled());
			    backup.setApprovedBy(h.getApprovedBy());
			    backup.setDepartmentId(h.getDepartmentId());
			    backup.setBackedUpOn(LocalDateTime.now());

			    approvalsHisBackupsRepo.save(backup);
			}

			approvalsHisRepo.deleteByIdAndAppType(existingRfqHdr.getRfqHdrId(), "RFQProcess");

			Optional<ApprovalProcess> approvalProcessOpt =
			        approvalRepo.findByProcessName("RFQProcess");

			if (approvalProcessOpt.isPresent()) {
			    ApprovalProcess approvalProcess = approvalProcessOpt.get();

			    if (approvalProcess.getIncludeCreator() == ActiveStatus.Yes) {
			        ApprovalsHistory creatorHistory = new ApprovalsHistory();
			        creatorHistory.setAppType(approvalProcess.getProcessName());
			        creatorHistory.setId(existingRfqHdr.getRfqHdrId());
			        creatorHistory.setAuthorityId(0);
			        creatorHistory.setShowApproval(0);
			        creatorHistory.setIsApproved(1);
			        creatorHistory.setIsCancelled(0);
			        creatorHistory.setApprovedBy(rfqHdr.getCreatedBy());

			        approvalsHisRepo.save(creatorHistory);
			    }

			    List<ApprovalAuthorities> authorities =
			            new ArrayList<>(approvalProcess.getAuthorities());

			    Collections.sort(authorities);

			    if (!authorities.isEmpty()) {
			        ApprovalAuthorities authority = authorities.get(0);

			        ApprovalsHistory newHistory = new ApprovalsHistory();
			        newHistory.setAppType(approvalProcess.getProcessName());
			        newHistory.setId(existingRfqHdr.getRfqHdrId());
			        newHistory.setAuthorityId(authority.getAuthorityId());
			        newHistory.setShowApproval(1);
			        newHistory.setIsApproved(0);
			        newHistory.setIsCancelled(0);

			        approvalsHisRepo.save(newHistory);
			    }
			}
//			List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("RFQProcess",
//					existingRfqHdr.getRfqHdrId());
//
//			for (ApprovalsHistory h : approvalHist) {
//
//				ApprovalsHistoryBackups backup = new ApprovalsHistoryBackups();
//
//				backup.setOriginalApprovalHistoryId(h.getApprovalHistoryId());
//				backup.setApprover(h.getApprover());
//				backup.setApproverRemarks(h.getApproverRemarks());
//				backup.setAuthorityId(h.getAuthorityId());
//				backup.setId(h.getId());
//				backup.setAppType(h.getAppType());
//				backup.setShowApproval(h.getShowApproval());
//				backup.setIsApproved(h.getIsApproved());
//				backup.setIsCancelled(h.getIsCancelled());
//				backup.setApprovedBy(h.getApprovedBy());
//				backup.setDepartmentId(h.getDepartmentId());
//				backup.setBackedUpOn(LocalDateTime.now());
//
//				approvalsHisBackupsRepo.save(backup);
//			}
//
//			for (int i = 0; i < approvalHist.size(); i++) {
//				ApprovalsHistory h = approvalHist.get(i);
//				if (i == 0) {
//					h.setApprovedBy(rfqHdr.getCreatedBy());
//					h.setUpdatedOn(LocalDateTime.now());
//					h.setApproverRemarks("NA");
//					h.setIsApproved(1);
//					h.setIsCancelled(0);
//					h.setShowApproval(0);
//				} else if (i == 1) {
//					h.setApprovedBy(0);
//					h.setApproverRemarks("");
//					h.setIsApproved(0);
//					h.setIsCancelled(0);
//					h.setShowApproval(1);
//				}
//			}
//			if (!approvalHist.isEmpty()) {
//				approvalsHisRepo.saveAll(approvalHist);
//			}
//			existingRfqHdr.setExportInvoiceStatusId(10l);
			existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);

//			boolean shouldBackupPi = !"Open".equalsIgnoreCase(originalProformaStatus)
//					&& !"No".equalsIgnoreCase(originalProformaCreated) && originalStatusId != null
//					&& originalStatusId.equals(30L);
			boolean shouldBackupPi = !"Open".equalsIgnoreCase(originalProformaStatus)
			        && !"No".equalsIgnoreCase(originalProformaCreated);
			if (shouldBackupPi) {

				Optional<ProformaInvoiceHdr> piHdrOpt = proformaInvoiceHdrRepo
						.findByRfqHdrId(existingRfqHdr.getRfqHdrId());

				if (piHdrOpt.isPresent()) {
					ProformaInvoiceHdr piHdr = piHdrOpt.get();

					ProformaInvoiceHdrBackups piHdrBackups = new ProformaInvoiceHdrBackups();

					piHdrBackups.setProformaInvoiceHdrId(piHdr.getProformaInvoiceHdrId());

					piHdrBackups.setRfqType(piHdr.getRfqType());
					piHdrBackups.setConsignee(piHdr.getConsignee());
					piHdrBackups.setProformaNo(piHdr.getProformaNo());
					piHdrBackups.setInvoiceNo(piHdr.getInvoiceNo());
					piHdrBackups.setProformaDate(piHdr.getProformaDate());
					piHdrBackups.setProductCategoryId(piHdr.getProductCategoryId());
					piHdrBackups.setLcTerms(piHdr.getLcTerms());

					piHdrBackups.setBillTo(piHdr.getBillTo());
					piHdrBackups.setCompanyId(piHdr.getCompanyId());
					piHdrBackups.setCompanyLocation(piHdr.getCompanyLocation());
					piHdrBackups.setUnit(piHdr.getUnit());

					piHdrBackups.setBankDetailId(piHdr.getBankDetailId());
					piHdrBackups.setHsnCode(piHdr.getHsnCode() != null ? piHdr.getHsnCode() : "");
					piHdrBackups.setPoNumber(piHdr.getPoNumber());
					piHdrBackups.setPurchaseDate(piHdr.getPurchaseDate());

					piHdrBackups.setCustomer(piHdr.getCustomer());
					piHdrBackups.setDealerDirectCustomer(piHdr.getDealerDirectCustomer());

					piHdrBackups.setDeliveryAddress(piHdr.getDeliveryAddress());
					piHdrBackups.setPaymentTerms(piHdr.getPaymentTerms());
					piHdrBackups.setCountry(piHdr.getCountry());
					piHdrBackups.setIncoTerms(piHdr.getIncoTerms());
					piHdrBackups.setModeOfTransport(piHdr.getModeOfTransport());
					piHdrBackups.setShipmentDate(piHdr.getShipmentDate());
					piHdrBackups.setToleranceType(piHdr.getToleranceType());
					piHdrBackups.setTolerance(piHdr.getTolerance());
					piHdrBackups.setPacking(piHdr.getPacking());
					piHdrBackups.setPiValidity(piHdr.getPiValidity());

					piHdrBackups.setPortOfLoading(piHdr.getPortOfLoading());
					piHdrBackups.setModeOfPackaging(piHdr.getModeOfPackaging());
					piHdrBackups.setCurrency(piHdr.getCurrency());
					piHdrBackups.setPortOfDischarge(piHdr.getPortOfDischarge());

					piHdrBackups.setExportInvoiceStatusId(piHdr.getExportInvoiceStatusId());
					piHdrBackups.setRemarks(piHdr.getRemarks());
					piHdrBackups.setRfqHdrId(piHdr.getRfqHdrId());

					piHdrBackups.setApprovedByForPi(piHdr.getApprovedByForPi());
					piHdrBackups.setApprovedDateForPi(piHdr.getApprovedDateForPi());

					piHdrBackups.setFinalDestination(piHdr.getFinalDestination());
					piHdrBackups.setCountryOfFinalDestination(piHdr.getCountryOfFinalDestination());
					piHdrBackups.setOrderType(piHdr.getOrderType());

					piHdrBackups.setCancelRemarksForPi(piHdr.getCancelRemarksForPi());
					piHdrBackups.setCancelledByForPi(piHdr.getCancelledByForPi());
					piHdrBackups.setCancelledDateForPi(piHdr.getCancelledDateForPi());

					piHdrBackups.setDeliveryAddress1(piHdr.getDeliveryAddress1());
					piHdrBackups.setOrderStatus(piHdr.getOrderStatus());
					piHdrBackups.setExportInvoiceCreated(piHdr.getExportInvoiceCreated());
					piHdrBackups.setCfsGenerated(piHdr.getCfsGenerated());
					piHdrBackups.setSpecialInstructions(piHdr.getSpecialInstructions());
					piHdrBackups.setBackedUpOn(LocalDateTime.now());

					Optional<ProformaInvoiceHdrBackups> pihdrBackupOpt = proformaInvoiceHdrBackupsRepo
							.findLatestBackupsByRfqHdrId(existingRfqHdr.getRfqHdrId());
					Long pihdrVersion = 1L;
					if (pihdrBackupOpt.isPresent() && pihdrBackupOpt.get().getVersion() != null) {
						pihdrVersion = pihdrBackupOpt.get().getVersion() + 1;
					}
					piHdrBackups.setVersion(pihdrVersion);
					proformaInvoiceHdrBackupsRepo.save(piHdrBackups);
					setTheValuesInPIHdr(piHdr, rfqHdr);
//					proformaInvoiceHdrRepo.save(piHdr);
					piHdr.setExportInvoiceStatusId(50L);
					proformaInvoiceHdrRepo.save(piHdr);

					List<ProformaInvoiceDetail> piDetails = proformaInvoiceDetailRepo
							.findByProformaInvoiceHdrId(piHdr.getProformaInvoiceHdrId());

					for (ProformaInvoiceDetail piDet : piDetails) {

						ProformaInvoiceDetailBackups detBackup = new ProformaInvoiceDetailBackups();

						detBackup.setProformaInvoiceDetailId(piDet.getProformaInvoiceDetailId());
						detBackup.setProformaInvoiceHdrBackupsId(piHdrBackups.getProformaInvoiceHdrBackupsId());
						detBackup.setProductQuality(piDet.getProductQuality());
						detBackup.setGsm(piDet.getGsm());
						detBackup.setSizeA(piDet.getSizeA());
						detBackup.setSizeB(piDet.getSizeB());
						detBackup.setSizeA1(piDet.getSizeA1());
						detBackup.setSizeB1(piDet.getSizeB1());
						detBackup.setGrain(piDet.getGrain());
						detBackup.setModeOfPacking(piDet.getModeOfPacking());
						detBackup.setHsnCode(piDet.getHsnCode() != null ? piDet.getHsnCode() : "");
						detBackup.setSpecialInstructions(piDet.getSpecialInstructions());
						detBackup.setUnit(piDet.getUnit());
						detBackup.setQuantity(piDet.getQuantity());
						detBackup.setNoOfSheets(piDet.getNoOfSheets());
						detBackup.setReamWeight(piDet.getReamWeight());
						detBackup.setCoreID(piDet.getCoreID());
						detBackup.setReamOD(piDet.getReamOD());
						detBackup.setPckType(piDet.getPckType());

						detBackup.setRfqDetId(piDet.getRfqDetId());
						detBackup.setProformaInvoiceHdrId(piDet.getProformaInvoiceHdrId());

						detBackup.setStdPrice(piDet.getStdPrice());
						detBackup.setProductPrice(piDet.getProductPrice());
						detBackup.setProductId(piDet.getProductId());
						detBackup.setNetAmt(piDet.getNetAmt());
						detBackup.setSpecStatus(piDet.getSpecStatus());
						detBackup.setNomenclature(piDet.getNomenclature());
						detBackup.setStatus(piDet.getStatus());
						detBackup.setInvoicedQty(piDet.getInvoicedQty());
						detBackup.setBalanceQty(piDet.getBalanceQty());
						detBackup.setIncentiveAmount(piDet.getIncentiveAmount());
						detBackup.setUom(piDet.getUom());
						detBackup.setSubProductId(piDet.getSubProductId());
						detBackup.setBaseGsr(piDet.getBaseGsr());
						detBackup.setExportPrice(piDet.getExportPrice());
						detBackup.setVersion(piHdrBackups.getVersion());

						proformaInvoiceDetailBackupsRepo.save(detBackup);
					}
					proformaInvoiceDetailRepo.deleteByProformaInvoiceHdrIdId(piHdr.getProformaInvoiceHdrId());
				}
			}

			existingRfqHdr.setCompanyId(rfqHdr.getCompanyId());
			existingRfqHdr.setCompanyLocation(rfqHdr.getCompanyLocation());
			existingRfqHdr.setProductCategoryId(rfqHdr.getProductCategoryId());
			existingRfqHdr.setDealerDirectCustomer(rfqHdr.getDealerDirectCustomer());
			existingRfqHdr.setCustomer(rfqHdr.getCustomer());
			existingRfqHdr.setBillTo(rfqHdr.getBillTo());
			existingRfqHdr.setPaymentTerms(rfqHdr.getPaymentTerms());
			existingRfqHdr.setPortOfLoading(rfqHdr.getPortOfLoading());
			existingRfqHdr.setPortOfDischarge(rfqHdr.getPortOfDischarge());
			existingRfqHdr.setFinalDestination(rfqHdr.getFinalDestination());
			existingRfqHdr.setModeOfTransport(rfqHdr.getModeOfTransport());
			existingRfqHdr.setModeOfPackaging(rfqHdr.getModeOfPackaging());
			existingRfqHdr.setIncoTerms(rfqHdr.getIncoTerms());
			existingRfqHdr.setCountry(rfqHdr.getCountry());
			existingRfqHdr.setCurrency(rfqHdr.getCurrency());
			existingRfqHdr.setRfqType(rfqHdr.getRfqType());
			if (rfqHdr.getRfqDate() != null) {
				existingRfqHdr.setRfqDate(rfqHdr.getRfqDate());
			} else {
				existingRfqHdr.setRfqDate(LocalDate.now());
			}

			Optional<CustomerMaster> custMast = customerRepository.findById(rfqHdr.getCustomer());
			CustomerMaster cust = custMast.get();
			if ("Customer".equalsIgnoreCase(cust.getCustomerType())) {
				existingRfqHdr.setCustomer(rfqHdr.getCustomer());
				existingRfqHdr.setDealerDirectCustomer(cust.getDealerId());
			} else {
				existingRfqHdr.setCustomer(rfqHdr.getCustomer());
				existingRfqHdr.setDealerDirectCustomer(rfqHdr.getCustomer());
			}

			existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);

			List<Long> rfqDetilIds = rfqDetailRepo.findByRfqHdrId(existingRfqHdr.getRfqHdrId()).stream()
					.map(item -> item.getRfqDetId()).collect(Collectors.toList());

			invoiceMenuDataRepo.deleteByReferenceIdInAndReferenceType(rfqDetilIds, "RFQ");
			rfqDetailRepo.deleteByRfqHdrId(existingRfqHdr.getRfqHdrId());

			if (rfqHdr.getRfqDetails() != null && !rfqHdr.getRfqDetails().isEmpty()) {
				for (RfqDetail detail : rfqHdr.getRfqDetails()) {

					ProductCatalog productCatalog = products.stream()
							.filter(p -> p.getQuality().equals(detail.getProductQuality())).findFirst()
							.orElseThrow(() -> new IllegalArgumentException("Product Not Found"));

					detail.setProductId(productCatalog.getId());
					detail.setBalanceQty(detail.getQuantity());

					if ("Inch".equalsIgnoreCase(detail.getUom())) {
						detail.setSizeA1(detail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
						if (detail.getSizeB1() != null && detail.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
							detail.setSizeB1(detail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
						}
					}
					detail.setRfqHdrId(existingRfqHdr.getRfqHdrId());
					detail.setRfqDetId(null);
					RfqDetail savedDetail = rfqDetailRepo.save(detail);

					if (detail.getDynamicFields() != null && !detail.getDynamicFields().isEmpty()) {
						for (Map.Entry<String, String> entry : detail.getDynamicFields().entrySet()) {
							InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());
							if (menu != null) {
								InvoiceMenuData data = new InvoiceMenuData();
								data.setReferenceId(savedDetail.getRfqDetId());
								data.setInvoiceMenuId(menu.getId());
								data.setValue(entry.getValue());
								data.setReferenceType("RFQ");
								invoiceMenuDataRepo.save(data);
							}
						}
					}
					if (shouldBackupPi) {
						Optional<ProformaInvoiceHdr> piHdrOpt = proformaInvoiceHdrRepo
								.findByRfqHdrId(existingRfqHdr.getRfqHdrId());
						if (piHdrOpt.isPresent()) {
							ProformaInvoiceDetail piDetail = new ProformaInvoiceDetail();
							settheValuesInPIDetails(piDetail, savedDetail);
							piDetail.setProformaInvoiceHdrId(piHdrOpt.get().getProformaInvoiceHdrId());
							piDetail.setRfqDetId(savedDetail.getRfqDetId());
							proformaInvoiceDetailRepo.save(piDetail);
						}
					}
				}
			}

			if (originalStatusId != null && (originalStatusId.equals(30L) ||originalStatusId.equals(50L))) {
//			if (shouldBackupPi) {
				List<ApprovalsHistory> approvalHistReset = approvalsHisRepo.findByAppTypeAndId("ProformaInvoiceProcess",
						existingRfqHdr.getRfqHdrId());

				for (ApprovalsHistory h : approvalHistReset) {

					ApprovalsHistoryBackups backup = new ApprovalsHistoryBackups();

					backup.setOriginalApprovalHistoryId(h.getApprovalHistoryId());
					backup.setApprover(h.getApprover());
					backup.setApproverRemarks(h.getApproverRemarks());
					backup.setAuthorityId(h.getAuthorityId());
					backup.setId(h.getId());
					backup.setAppType(h.getAppType());
					backup.setShowApproval(h.getShowApproval());
					backup.setIsApproved(h.getIsApproved());
					backup.setIsCancelled(h.getIsCancelled());
					backup.setApprovedBy(h.getApprovedBy());
					backup.setDepartmentId(h.getDepartmentId());
					backup.setBackedUpOn(LocalDateTime.now());

					approvalsHisBackupsRepo.save(backup);
				}

				for (int i = 0; i < approvalHistReset.size(); i++) {
					ApprovalsHistory h = approvalHistReset.get(i);
					if (i == 0) {
						h.setApprovedBy(rfqHdr.getCreatedBy());
						h.setUpdatedOn(LocalDateTime.now());
						h.setApproverRemarks("NA");
						h.setIsApproved(1);
						h.setIsCancelled(0);
						h.setShowApproval(0);
					} else if (i == 1) {
						h.setApprovedBy(0);
						h.setApproverRemarks("");
						h.setIsApproved(0);
						h.setIsCancelled(0);
						h.setShowApproval(1);
					}
				}
				if (!approvalHistReset.isEmpty()) {
					approvalsHisRepo.saveAll(approvalHistReset);
				}
//				existingRfqHdr.setExportInvoiceStatusId(10l);
//				existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);
			}

			if (originalStatusId != null && (originalStatusId.equals(30L) ||originalStatusId.equals(50L))) {
			    if ("Closed".equalsIgnoreCase(originalProformaStatus)) {
			        existingRfqHdr.setExportInvoiceStatusId(50L);
			    } else if ("Open".equalsIgnoreCase(originalProformaStatus)) {
			        existingRfqHdr.setExportInvoiceStatusId(10L);
			    }

			    existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);
			}

			RfqHdr updatedHdr = rfqHdrRepo.findById(existingRfqHdr.getRfqHdrId())
					.orElseThrow(() -> new RuntimeException("RFQ not found"));

			List<RfqDetail> dets = rfqDetailRepo.findByRfqHdrId(updatedHdr.getRfqHdrId());

			for (RfqDetail det : dets) {

				List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
						.findByReferenceIdAndReferenceType(det.getRfqDetId(), "RFQ");

				Map<String, String> dynamicFields = new HashMap<>();

				for (InvoiceMenuData data : menuDataList) {
					InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);
					if (menu != null) {
						dynamicFields.put(menu.getMenuVariable(), data.getValue());
					}
				}

				det.setDynamicFields(dynamicFields);
				det.setRfqHdr(updatedHdr);
			}

			updatedHdr.setRfqDetails(dets);

			return updatedHdr;

		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	@Transactional
	public RfqHdr updateRfqNewSocEditedOnlyBackups(RfqHdr rfqHdr) {

		try {
			List<ProductCatalog> products = productRepository.findAll();

			RfqHdr existingRfqHdr = rfqHdrRepo.findById(rfqHdr.getRfqHdrId())
					.orElseThrow(() -> new IllegalArgumentException("Rfq Hdr Id Not Found"));

			if (!"Open".equalsIgnoreCase(existingRfqHdr.getProformaStatus())
					&& !"No".equalsIgnoreCase(existingRfqHdr.getProformaCreated())
					&& existingRfqHdr.getExportInvoiceStatusId().equals(30l)) {
				existingRfqHdr.setExportInvoiceStatusId(50l);// modified

				RfqHdrBackups rfqHdrBackups = new RfqHdrBackups();
				Long nextVersion = 1L;
//				Optional<List<RfqHdrBackups>> rfqBackupListOpt = rfqHdrBackupsRepo
//						.findByRfqHdrId(existingRfqHdr.getRfqHdrId());
				Optional<RfqHdrBackups> latestOpt = rfqHdrBackupsRepo
						.findLatestBackupsByRfqHdrId(existingRfqHdr.getRfqHdrId());

				if (latestOpt.isPresent() && latestOpt.get().getVersion() != null) {
					nextVersion = latestOpt.get().getVersion() + 1;
				}

				rfqHdrBackups.setVersion(nextVersion);
				rfqHdrBackups.setRfqHdrId(existingRfqHdr.getRfqHdrId());

				rfqHdrBackups.setRfqType(existingRfqHdr.getRfqType());
				rfqHdrBackups.setRfqNo(existingRfqHdr.getRfqNo());
				rfqHdrBackups.setRfqDate(existingRfqHdr.getRfqDate());
				rfqHdrBackups.setProductCategoryId(existingRfqHdr.getProductCategoryId());

				rfqHdrBackups.setBillTo(existingRfqHdr.getBillTo());
				rfqHdrBackups.setCompanyId(existingRfqHdr.getCompanyId());
				rfqHdrBackups.setCompanyLocation(existingRfqHdr.getCompanyLocation());
				rfqHdrBackups.setUnit(existingRfqHdr.getUnit());

				rfqHdrBackups.setCustomer(existingRfqHdr.getCustomer());
				rfqHdrBackups.setDealerDirectCustomer(existingRfqHdr.getDealerDirectCustomer());

				rfqHdrBackups.setPaymentTerms(existingRfqHdr.getPaymentTerms());
				rfqHdrBackups.setCountry(existingRfqHdr.getCountry());
				rfqHdrBackups.setIncoTerms(existingRfqHdr.getIncoTerms());
				rfqHdrBackups.setModeOfTransport(existingRfqHdr.getModeOfTransport());

				rfqHdrBackups.setPortOfLoading(existingRfqHdr.getPortOfLoading());
				rfqHdrBackups.setPortOfDischarge(existingRfqHdr.getPortOfDischarge());
				rfqHdrBackups.setFinalDestination(existingRfqHdr.getFinalDestination());
				rfqHdrBackups.setModeOfPackaging(existingRfqHdr.getModeOfPackaging());
				rfqHdrBackups.setCurrency(existingRfqHdr.getCurrency());

				rfqHdrBackups.setExportInvoiceStatusId(existingRfqHdr.getExportInvoiceStatusId());
				rfqHdrBackups.setProformaStatus(existingRfqHdr.getProformaStatus());
				rfqHdrBackups.setProformaCreated(existingRfqHdr.getProformaCreated());
				rfqHdrBackups.setRemarks(existingRfqHdr.getRemarks());

				rfqHdrBackups.setApprovedByForRfq(existingRfqHdr.getApprovedByForRfq());
				rfqHdrBackups.setApprovedDateForRfq(existingRfqHdr.getApprovedDateForRfq());

				rfqHdrBackups.setCancelRemarksForRfq(existingRfqHdr.getCancelRemarksForRfq());
				rfqHdrBackups.setCancelledByForRfq(existingRfqHdr.getCancelledByForRfq());
				rfqHdrBackups.setCancelledDateForRfq(existingRfqHdr.getCancelledDateForRfq());

				rfqHdrBackups.setOrderType(existingRfqHdr.getOrderType());
				rfqHdrBackups.setOrderStatus(existingRfqHdr.getOrderStatus());
				rfqHdrBackups.setDeliveryNoteStatus(existingRfqHdr.getDeliveryNoteStatus());
				rfqHdrBackups.setInoviceStatus(existingRfqHdr.getInoviceStatus());

				RfqHdrBackups savedHdrBackup = rfqHdrBackupsRepo.save(rfqHdrBackups);
				List<RfqDetail> existingDetailsList = rfqDetailRepo.findByRfqHdrId(existingRfqHdr.getRfqHdrId());

				for (RfqDetail rfqExistingDetails : existingDetailsList) {

					RfqDetailBackups rfqDetailsBackups = new RfqDetailBackups();

					rfqDetailsBackups.setProductId(rfqExistingDetails.getProductId());

					rfqDetailsBackups.setBalanceQty(rfqExistingDetails.getQuantity());
					rfqDetailsBackups.setProductQuality(rfqExistingDetails.getProductQuality());
					rfqDetailsBackups.setGsm(rfqExistingDetails.getGsm());
					rfqDetailsBackups.setQuantity(rfqExistingDetails.getQuantity());
//					if ("Inch".equalsIgnoreCase(rfqExistingDetails.getUom())) {
//						rfqDetailsBackups.setSizeA1(rfqExistingDetails.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
//						if (rfqExistingDetails.getSizeB1() != null
//								&& rfqExistingDetails.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
//							rfqDetailsBackups
//									.setSizeB1(rfqExistingDetails.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
//						}
//					}
					rfqDetailsBackups.setSizeA(rfqExistingDetails.getSizeA());
					rfqDetailsBackups.setSizeB(rfqExistingDetails.getSizeB());
					rfqDetailsBackups.setSizeA1(rfqExistingDetails.getSizeA1()); // already CM ? direct copy ?
					rfqDetailsBackups.setSizeB1(rfqExistingDetails.getSizeB1());
					rfqDetailsBackups.setGrain(rfqExistingDetails.getGrain());
					rfqDetailsBackups.setModeOfPacking(rfqExistingDetails.getModeOfPacking());
					rfqDetailsBackups.setUnit(rfqExistingDetails.getUnit());
					rfqDetailsBackups.setBalanceQty(rfqExistingDetails.getBalanceQty());
					rfqDetailsBackups.setNoOfSheets(rfqExistingDetails.getNoOfSheets());
					rfqDetailsBackups.setReamWeight(rfqExistingDetails.getReamWeight());
					rfqDetailsBackups.setCoreID(rfqExistingDetails.getCoreID());
					rfqDetailsBackups.setReamOD(rfqExistingDetails.getReamOD());
					rfqDetailsBackups.setPckType(rfqExistingDetails.getPckType());
					rfqDetailsBackups.setStdPrice(rfqExistingDetails.getStdPrice());
					rfqDetailsBackups.setNetAmt(rfqExistingDetails.getNetAmt());
					rfqDetailsBackups.setSpecStatus(rfqExistingDetails.getSpecStatus());
					rfqDetailsBackups.setStatus(rfqExistingDetails.getStatus());
					rfqDetailsBackups.setInvoicedQty(rfqExistingDetails.getInvoicedQty());
					rfqDetailsBackups.setIncentiveAmount(rfqExistingDetails.getIncentiveAmount());
					rfqDetailsBackups.setUom(rfqExistingDetails.getUom());
					rfqDetailsBackups.setSubProductId(rfqExistingDetails.getSubProductId());
					rfqDetailsBackups.setBaseGsr(rfqExistingDetails.getBaseGsr());
					rfqDetailsBackups.setExportPrice(rfqExistingDetails.getExportPrice());
					rfqDetailsBackups.setRfqHdrId(existingRfqHdr.getRfqHdrId());
					rfqDetailsBackups.setRfqDetId(rfqExistingDetails.getRfqDetId());

					rfqDetailsBackups.setRfqHdrBackupId(savedHdrBackup.getRfqHdrBackupId());
					rfqDetailsBackups.setVersion(savedHdrBackup.getVersion());
					RfqDetailBackups savedDetail = rfqDetailBackupsRepo.save(rfqDetailsBackups);

					List<InvoiceMenuData> existingMenuDataList = invoiceMenuDataRepo
							.findByReferenceIdAndReferenceType(rfqExistingDetails.getRfqDetId(), "RFQ");

					for (InvoiceMenuData existingData : existingMenuDataList) {
						InvoiceMenuDataBackups dataBackup = new InvoiceMenuDataBackups();
						dataBackup.setReferenceId(savedDetail.getRfqDetBackupId());
						dataBackup.setInvoiceMenuId(existingData.getInvoiceMenuId());
						dataBackup.setValue(existingData.getValue());
						dataBackup.setReferenceType(existingData.getReferenceType());
						dataBackup.setBackupedOn(LocalDateTime.now());
						dataBackup.setCreatedBy(existingData.getCreatedBy());
						dataBackup.setCreatedOn(existingData.getCreatedOn());
						dataBackup.setInvoiceMenuDataId(existingData.getInvoiceMenuDataId());
						dataBackup.setUpdatedBy(existingData.getUpdatedBy());
						dataBackup.setUpdatedOn(existingData.getUpdatedOn());

						List<InvoiceMenuDataBackups> imDBackups = invoiceMenuDataBackupsRepo
								.findByReferenceIdAndReferenceType(savedDetail.getRfqDetBackupId(), "RFQ");
						Long imDVersion = 1L;
						if (!imDBackups.isEmpty()) {
//							dataBackup.setVersion(imDBackups.get(0).getVersion() + 1);
						    imDVersion = imDBackups.get(0).getVersion() + 1;
						}
						dataBackup.setVersion(imDVersion);
						invoiceMenuDataBackupsRepo.save(dataBackup);
					}
				}

//				if (existingRfqHdr.getExportInvoiceStatusId() == 30) {
				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("RFQProcess",
						existingRfqHdr.getRfqHdrId());
				for (ApprovalsHistory h : approvalHist) {

					ApprovalsHistoryBackups backup = new ApprovalsHistoryBackups();

					backup.setOriginalApprovalHistoryId(h.getApprovalHistoryId());
					backup.setApprover(h.getApprover());
					backup.setApproverRemarks(h.getApproverRemarks());
					backup.setAuthorityId(h.getAuthorityId());
					backup.setId(h.getId());
					backup.setAppType(h.getAppType());
					backup.setShowApproval(h.getShowApproval());
					backup.setIsApproved(h.getIsApproved());
					backup.setIsCancelled(h.getIsCancelled());
					backup.setApprovedBy(h.getApprovedBy());
					backup.setDepartmentId(h.getDepartmentId());
					backup.setBackedUpOn(LocalDateTime.now());

					approvalsHisBackupsRepo.save(backup);
				}
				for (int i = 0; i < approvalHist.size(); i++) {
					ApprovalsHistory h = approvalHist.get(i);
//					if (i == 0) {
//						h.setApprovedBy(rfqHdr.getCreatedBy());
//						h.setUpdatedOn(LocalDateTime.now());
//						h.setApproverRemarks("NA");
//						h.setIsApproved(1);
//						h.setIsCancelled(0);
//						h.setShowApproval(i == 1 ? 1 : 0);
//					} else {
//						h.setApprovedBy(0);
//						h.setApproverRemarks("");
//						h.setIsApproved(0);
//						h.setIsCancelled(0);
//						h.setShowApproval(i == 1 ? 1 : 0);
//					}
					if (i == 0) {
						h.setApprovedBy(rfqHdr.getCreatedBy());
						h.setUpdatedOn(LocalDateTime.now());
						h.setApproverRemarks("NA");
						h.setIsApproved(1);
						h.setIsCancelled(0);
						h.setShowApproval(0);
					} else if (i == 1) {
						h.setApprovedBy(0);
						h.setApproverRemarks("");
						h.setIsApproved(0);
						h.setIsCancelled(0);
						h.setShowApproval(1);
					}
//					approvalsHisRepo.save(h);
				}
				if (!approvalHist.isEmpty()) {
					approvalsHisRepo.saveAll(approvalHist);
				}
				existingRfqHdr.setExportInvoiceStatusId(10l);
				existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);
//				}

				///////////////
				///
				///
				Optional<ProformaInvoiceHdr> piHdrOpt = proformaInvoiceHdrRepo
						.findByRfqHdrId(existingRfqHdr.getRfqHdrId());
				if (piHdrOpt.isPresent()) {
					ProformaInvoiceHdr piHdr = piHdrOpt.get();

					ProformaInvoiceHdrBackups piHdrBackups = new ProformaInvoiceHdrBackups();

					piHdrBackups.setProformaInvoiceHdrId(piHdr.getProformaInvoiceHdrId());

					piHdrBackups.setRfqType(piHdr.getRfqType());
					piHdrBackups.setConsignee(piHdr.getConsignee());
					piHdrBackups.setProformaNo(piHdr.getProformaNo());
					piHdrBackups.setInvoiceNo(piHdr.getInvoiceNo());
					piHdrBackups.setProformaDate(piHdr.getProformaDate());
					piHdrBackups.setProductCategoryId(piHdr.getProductCategoryId());
					piHdrBackups.setLcTerms(piHdr.getLcTerms());

					piHdrBackups.setBillTo(piHdr.getBillTo());
					piHdrBackups.setCompanyId(piHdr.getCompanyId());
					piHdrBackups.setCompanyLocation(piHdr.getCompanyLocation());
					piHdrBackups.setUnit(piHdr.getUnit());

					piHdrBackups.setBankDetailId(piHdr.getBankDetailId());
					piHdrBackups.setHsnCode(piHdr.getHsnCode() != null ? piHdr.getHsnCode() : "");
					piHdrBackups.setPoNumber(piHdr.getPoNumber());
					piHdrBackups.setPurchaseDate(piHdr.getPurchaseDate());

					piHdrBackups.setCustomer(piHdr.getCustomer());
					piHdrBackups.setDealerDirectCustomer(piHdr.getDealerDirectCustomer());

					piHdrBackups.setDeliveryAddress(piHdr.getDeliveryAddress());
					piHdrBackups.setPaymentTerms(piHdr.getPaymentTerms());
					piHdrBackups.setCountry(piHdr.getCountry());
					piHdrBackups.setIncoTerms(piHdr.getIncoTerms());
					piHdrBackups.setModeOfTransport(piHdr.getModeOfTransport());
					piHdrBackups.setShipmentDate(piHdr.getShipmentDate());
					piHdrBackups.setToleranceType(piHdr.getToleranceType());
					piHdrBackups.setTolerance(piHdr.getTolerance());
					piHdrBackups.setPacking(piHdr.getPacking());
					piHdrBackups.setPiValidity(piHdr.getPiValidity());

					piHdrBackups.setPortOfLoading(piHdr.getPortOfLoading());
					piHdrBackups.setModeOfPackaging(piHdr.getModeOfPackaging());
					piHdrBackups.setCurrency(piHdr.getCurrency());
					piHdrBackups.setPortOfDischarge(piHdr.getPortOfDischarge());

					piHdrBackups.setExportInvoiceStatusId(piHdr.getExportInvoiceStatusId());
					piHdrBackups.setRemarks(piHdr.getRemarks());
					piHdrBackups.setRfqHdrId(piHdr.getRfqHdrId());

					piHdrBackups.setApprovedByForPi(piHdr.getApprovedByForPi());
					piHdrBackups.setApprovedDateForPi(piHdr.getApprovedDateForPi());

					piHdrBackups.setFinalDestination(piHdr.getFinalDestination());
					piHdrBackups.setCountryOfFinalDestination(piHdr.getCountryOfFinalDestination());
					piHdrBackups.setOrderType(piHdr.getOrderType());

					piHdrBackups.setCancelRemarksForPi(piHdr.getCancelRemarksForPi());
					piHdrBackups.setCancelledByForPi(piHdr.getCancelledByForPi());
					piHdrBackups.setCancelledDateForPi(piHdr.getCancelledDateForPi());

					piHdrBackups.setDeliveryAddress1(piHdr.getDeliveryAddress1());
					piHdrBackups.setOrderStatus(piHdr.getOrderStatus());
					piHdrBackups.setExportInvoiceCreated(piHdr.getExportInvoiceCreated());
					piHdrBackups.setCfsGenerated(piHdr.getCfsGenerated());
					piHdrBackups.setSpecialInstructions(piHdr.getSpecialInstructions());
					piHdrBackups.setBackedUpOn(LocalDateTime.now());

//					Optional<List<RfqHdrBackups>> rfqBackupListOpt = rfqHdrBackupsRepo
//							.findByRfqHdrId(existingRfqHdr.getRfqHdrId());
					Optional<ProformaInvoiceHdrBackups> pihdrBackupOpt = proformaInvoiceHdrBackupsRepo
							.findLatestBackupsByRfqHdrId(existingRfqHdr.getRfqHdrId());
					Long pihdrVersion = 1L;
					if (pihdrBackupOpt.isPresent() && pihdrBackupOpt.get().getVersion() != null) {
						pihdrVersion = pihdrBackupOpt.get().getVersion() + 1;
					}
					piHdrBackups.setVersion(pihdrVersion);
					proformaInvoiceHdrBackupsRepo.save(piHdrBackups);

					List<ProformaInvoiceDetail> piDetails = proformaInvoiceDetailRepo
							.findByProformaInvoiceHdrId(piHdr.getProformaInvoiceHdrId());

					for (ProformaInvoiceDetail piDet : piDetails) {

						ProformaInvoiceDetailBackups detBackup = new ProformaInvoiceDetailBackups();

						detBackup.setProformaInvoiceDetailId(piDet.getProformaInvoiceDetailId());
						detBackup.setProformaInvoiceHdrBackupsId(piHdrBackups.getProformaInvoiceHdrBackupsId());
						detBackup.setProductQuality(piDet.getProductQuality());
						detBackup.setGsm(piDet.getGsm());
						detBackup.setSizeA(piDet.getSizeA());
						detBackup.setSizeB(piDet.getSizeB());
						detBackup.setSizeA1(piDet.getSizeA1());
						detBackup.setSizeB1(piDet.getSizeB1());
						detBackup.setGrain(piDet.getGrain());
						detBackup.setModeOfPacking(piDet.getModeOfPacking());
						detBackup.setHsnCode(piDet.getHsnCode() != null ? piDet.getHsnCode() : "");
						detBackup.setSpecialInstructions(piDet.getSpecialInstructions());
						detBackup.setUnit(piDet.getUnit());
						detBackup.setQuantity(piDet.getQuantity());
						detBackup.setNoOfSheets(piDet.getNoOfSheets());
						detBackup.setReamWeight(piDet.getReamWeight());
						detBackup.setCoreID(piDet.getCoreID());
						detBackup.setReamOD(piDet.getReamOD());
						detBackup.setPckType(piDet.getPckType());

						detBackup.setRfqDetId(piDet.getRfqDetId());
						detBackup.setProformaInvoiceHdrId(piDet.getProformaInvoiceHdrId());

						detBackup.setStdPrice(piDet.getStdPrice());
						detBackup.setProductPrice(piDet.getProductPrice());
						detBackup.setProductId(piDet.getProductId());
						detBackup.setNetAmt(piDet.getNetAmt());
						detBackup.setSpecStatus(piDet.getSpecStatus());
						detBackup.setNomenclature(piDet.getNomenclature());
						detBackup.setStatus(piDet.getStatus());
						detBackup.setInvoicedQty(piDet.getInvoicedQty());
						detBackup.setBalanceQty(piDet.getBalanceQty());
						detBackup.setIncentiveAmount(piDet.getIncentiveAmount());
						detBackup.setUom(piDet.getUom());
						detBackup.setSubProductId(piDet.getSubProductId());
						detBackup.setBaseGsr(piDet.getBaseGsr());
						detBackup.setExportPrice(piDet.getExportPrice());
						detBackup.setVersion(piHdrBackups.getVersion());

//						detBackup.setVersion(piHdrBackups.getVersion());
						ProformaInvoiceDetailBackups savedDetBackup = proformaInvoiceDetailBackupsRepo.save(detBackup);

					}
				}

//				return rfqHdrRepo.save(existingRfqHdr);

			}

			////////////////////// backup is end
//			else {
			existingRfqHdr.setCompanyId(rfqHdr.getCompanyId());
			existingRfqHdr.setCompanyLocation(rfqHdr.getCompanyLocation());
			existingRfqHdr.setProductCategoryId(rfqHdr.getProductCategoryId());
			existingRfqHdr.setDealerDirectCustomer(rfqHdr.getDealerDirectCustomer());
			existingRfqHdr.setCustomer(rfqHdr.getCustomer());
			existingRfqHdr.setBillTo(rfqHdr.getBillTo());
			existingRfqHdr.setPaymentTerms(rfqHdr.getPaymentTerms());
			existingRfqHdr.setPortOfLoading(rfqHdr.getPortOfLoading());
			existingRfqHdr.setPortOfDischarge(rfqHdr.getPortOfDischarge());
			existingRfqHdr.setFinalDestination(rfqHdr.getFinalDestination());
			existingRfqHdr.setModeOfTransport(rfqHdr.getModeOfTransport());
			existingRfqHdr.setModeOfPackaging(rfqHdr.getModeOfPackaging());
			existingRfqHdr.setIncoTerms(rfqHdr.getIncoTerms());
			existingRfqHdr.setCountry(rfqHdr.getCountry());
			existingRfqHdr.setCurrency(rfqHdr.getCurrency());
			existingRfqHdr.setRfqType(rfqHdr.getRfqType());
			if (rfqHdr.getRfqDate() != null) {
				existingRfqHdr.setRfqDate(rfqHdr.getRfqDate());
			} else
				existingRfqHdr.setRfqDate(LocalDate.now());

			Optional<CustomerMaster> custMast = customerRepository.findById(rfqHdr.getCustomer());
			CustomerMaster cust = custMast.get();
			if ("Customer".equalsIgnoreCase(cust.getCustomerType())) {
				existingRfqHdr.setCustomer(rfqHdr.getCustomer());
				existingRfqHdr.setDealerDirectCustomer(cust.getDealerId());
			} else {
				existingRfqHdr.setCustomer(rfqHdr.getCustomer());
				existingRfqHdr.setDealerDirectCustomer(rfqHdr.getCustomer());
			}

			existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);

			List<Long> rfqDetilIds = rfqDetailRepo.findByRfqHdrId(existingRfqHdr.getRfqHdrId()).stream()
					.map(item -> item.getRfqDetId()).collect(Collectors.toList());

			invoiceMenuDataRepo.deleteByReferenceIdInAndReferenceType(rfqDetilIds, "RFQ");

			rfqDetailRepo.deleteByRfqHdrId(existingRfqHdr.getRfqHdrId());
			if (rfqHdr.getRfqDetails() != null && !rfqHdr.getRfqDetails().isEmpty()) {
				for (RfqDetail detail : rfqHdr.getRfqDetails()) {

					ProductCatalog productCatalog = products.stream()
							.filter(p -> p.getQuality().equals(detail.getProductQuality())).findFirst()
							.orElseThrow(() -> new IllegalArgumentException("Product Not Found"));

					detail.setProductId(productCatalog.getId());
					detail.setBalanceQty(detail.getQuantity());
					if ("Inch".equalsIgnoreCase(detail.getUom())) {
						detail.setSizeA1(detail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
						if (detail.getSizeB1() != null && detail.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
							detail.setSizeB1(detail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
						}
					}
					detail.setRfqHdrId(existingRfqHdr.getRfqHdrId());
					detail.setRfqDetId(null);
					RfqDetail savedDetail = rfqDetailRepo.save(detail);

					if (detail.getDynamicFields() != null && !detail.getDynamicFields().isEmpty()) {

						for (Map.Entry<String, String> entry : detail.getDynamicFields().entrySet()) {

							InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());

							if (menu != null) {

								InvoiceMenuData data = new InvoiceMenuData();
								data.setReferenceId(savedDetail.getRfqDetId());
								data.setInvoiceMenuId(menu.getId());
								data.setValue(entry.getValue());
								data.setReferenceType("RFQ");

								invoiceMenuDataRepo.save(data);
							}
						}
					}
				}
			}

			// Corrected

			if (existingRfqHdr.getExportInvoiceStatusId() == 30) {
				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("RFQProcess",
						existingRfqHdr.getRfqHdrId());
				for (ApprovalsHistory h : approvalHist) {

					ApprovalsHistoryBackups backup = new ApprovalsHistoryBackups();

					backup.setOriginalApprovalHistoryId(h.getApprovalHistoryId());
					backup.setApprover(h.getApprover());
					backup.setApproverRemarks(h.getApproverRemarks());
					backup.setAuthorityId(h.getAuthorityId());
					backup.setId(h.getId());
					backup.setAppType(h.getAppType());
					backup.setShowApproval(h.getShowApproval());
					backup.setIsApproved(h.getIsApproved());
					backup.setIsCancelled(h.getIsCancelled());
					backup.setApprovedBy(h.getApprovedBy());
					backup.setDepartmentId(h.getDepartmentId());
					backup.setBackedUpOn(LocalDateTime.now());

					approvalsHisBackupsRepo.save(backup);
				}
				for (int i = 0; i < approvalHist.size(); i++) {
					ApprovalsHistory h = approvalHist.get(i);
//					if (i == 0) {
//						h.setApprovedBy(rfqHdr.getCreatedBy());
//						h.setUpdatedOn(LocalDateTime.now());
//						h.setApproverRemarks("NA");
//						h.setIsApproved(1);
//						h.setIsCancelled(0);
//						h.setShowApproval(i == 1 ? 1 : 0);
//					} else {
//						h.setApprovedBy(0);
//						h.setApproverRemarks("");
//						h.setIsApproved(0);
//						h.setIsCancelled(0);
//						h.setShowApproval(i == 1 ? 1 : 0);
//					}
					if (i == 0) {
						h.setApprovedBy(rfqHdr.getCreatedBy());
						h.setUpdatedOn(LocalDateTime.now());
						h.setApproverRemarks("NA");
						h.setIsApproved(1);
						h.setIsCancelled(0);
						h.setShowApproval(0);
					} else if (i == 1) {
						h.setApprovedBy(0);
						h.setApproverRemarks("");
						h.setIsApproved(0);
						h.setIsCancelled(0);
						h.setShowApproval(1);
					}
//					approvalsHisRepo.save(h);
				}
				if (!approvalHist.isEmpty()) {
					approvalsHisRepo.saveAll(approvalHist);
				}
				existingRfqHdr.setExportInvoiceStatusId(50L);
				existingRfqHdr.setProformaStatus("Modified");
				existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);
			}

			RfqHdr updatedHdr = rfqHdrRepo.findById(existingRfqHdr.getRfqHdrId())
					.orElseThrow(() -> new RuntimeException("RFQ not found"));

			List<RfqDetail> dets = rfqDetailRepo.findByRfqHdrId(updatedHdr.getRfqHdrId());

			for (RfqDetail det : dets) {

				List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
						.findByReferenceIdAndReferenceType(det.getRfqDetId(), "RFQ");

				Map<String, String> dynamicFields = new HashMap<>();

				for (InvoiceMenuData data : menuDataList) {

					InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);

					if (menu != null) {
						dynamicFields.put(menu.getMenuVariable(), data.getValue());
					}
				}

				det.setDynamicFields(dynamicFields);
				det.setRfqHdr(updatedHdr);
			}

			updatedHdr.setRfqDetails(dets);

			return updatedHdr;
//			}
		} catch (

		Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

//	private void saveRfqDynamicFields(Long rfqDetId, Map<String, String> dynamicFields) {
//		if (dynamicFields == null || dynamicFields.isEmpty())
//			return;
//		for (Map.Entry<String, String> entry : dynamicFields.entrySet()) {
//			InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());
//			if (menu != null && entry.getValue() != null) {
//				InvoiceMenuData data = new InvoiceMenuData();
//				data.setReferenceId(rfqDetId);
//				data.setInvoiceMenuId(menu.getId());
//				data.setValue(entry.getValue());
//				data.setReferenceType("RFQ");
//				invoiceMenuDataRepo.save(data);
//			}
//		}
//	}
//
//	private void copyRfqDetailToPiDetail(RfqDetail src, ProformaInvoiceDetail tgt) {
//		tgt.setProductId(src.getProductId());
//		tgt.setProductQuality(src.getProductQuality());
//		tgt.setGsm(src.getGsm());
//		tgt.setSizeA(src.getSizeA());
//		tgt.setSizeB(src.getSizeB());
//		tgt.setSizeA1(src.getSizeA1());
//		tgt.setSizeB1(src.getSizeB1());
//		tgt.setGrain(src.getGrain());
//		tgt.setModeOfPacking(src.getModeOfPacking());
//		tgt.setUom(src.getUom());
//		tgt.setBaseGsr(src.getBaseGsr());
//		tgt.setStdPrice(src.getStdPrice());
//		tgt.setExportPrice(src.getExportPrice());
//		tgt.setIncentiveAmount(src.getIncentiveAmount());
//		tgt.setNoOfSheets(src.getNoOfSheets());
//		tgt.setReamWeight(src.getReamWeight());
//		tgt.setCoreID(src.getCoreID());
//		tgt.setReamOD(src.getReamOD());
//		tgt.setPckType(src.getPckType());
//		tgt.setSubProductId(src.getSubProductId());
//		tgt.setUnit(src.getUnit());
//		tgt.setSpecStatus(src.getSpecStatus());
//
//		// Quantity ? protect invoiced qty
//		BigDecimal already = tgt.getInvoicedQty() != null ? tgt.getInvoicedQty() : BigDecimal.ZERO;
//		if (src.getQuantity().compareTo(already) < 0) {
//			throw new IllegalArgumentException("PI qty cannot be less than invoiced: " + already);
//		}
//		tgt.setQuantity(src.getQuantity());
//		tgt.setBalanceQty(src.getQuantity().subtract(already));
//		tgt.setStatus(tgt.getBalanceQty().compareTo(BigDecimal.ZERO) == 0 ? "Closed" : "Open");
//	}

	@Transactional
	public RfqHdr updateRfq(RfqHdr rfqHdr) {

		try {
			List<ProductCatalog> products = productRepository.findAll();

			RfqHdr existingRfqHdr = rfqHdrRepo.findById(rfqHdr.getRfqHdrId())
					.orElseThrow(() -> new IllegalArgumentException("Rfq Hdr Id Not Found"));

			existingRfqHdr.setCompanyId(rfqHdr.getCompanyId());
			existingRfqHdr.setCompanyLocation(rfqHdr.getCompanyLocation());
			existingRfqHdr.setProductCategoryId(rfqHdr.getProductCategoryId());
			existingRfqHdr.setDealerDirectCustomer(rfqHdr.getDealerDirectCustomer());
			existingRfqHdr.setCustomer(rfqHdr.getCustomer());
			existingRfqHdr.setBillTo(rfqHdr.getBillTo());
			existingRfqHdr.setPaymentTerms(rfqHdr.getPaymentTerms());
			existingRfqHdr.setPortOfLoading(rfqHdr.getPortOfLoading());
			existingRfqHdr.setPortOfDischarge(rfqHdr.getPortOfDischarge());
			existingRfqHdr.setFinalDestination(rfqHdr.getFinalDestination());
			existingRfqHdr.setModeOfTransport(rfqHdr.getModeOfTransport());
			existingRfqHdr.setModeOfPackaging(rfqHdr.getModeOfPackaging());
			existingRfqHdr.setIncoTerms(rfqHdr.getIncoTerms());
			existingRfqHdr.setCountry(rfqHdr.getCountry());
			existingRfqHdr.setCurrency(rfqHdr.getCurrency());
			existingRfqHdr.setRfqType(rfqHdr.getRfqType());
			if (rfqHdr.getRfqDate() != null) {
				existingRfqHdr.setRfqDate(rfqHdr.getRfqDate());
			} else
				existingRfqHdr.setRfqDate(LocalDate.now());

			Optional<CustomerMaster> custMast = customerRepository.findById(rfqHdr.getCustomer());
			CustomerMaster cust = custMast.get();
			if ("Customer".equalsIgnoreCase(cust.getCustomerType())) {
				existingRfqHdr.setCustomer(rfqHdr.getCustomer());
				existingRfqHdr.setDealerDirectCustomer(cust.getDealerId());
			} else {
				existingRfqHdr.setCustomer(rfqHdr.getCustomer());
				existingRfqHdr.setDealerDirectCustomer(rfqHdr.getCustomer());
			}

			existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);

			List<Long> rfqDetilIds = rfqDetailRepo.findByRfqHdrId(existingRfqHdr.getRfqHdrId()).stream()
					.map(item -> item.getRfqDetId()).collect(Collectors.toList());

			invoiceMenuDataRepo.deleteByReferenceIdInAndReferenceType(rfqDetilIds, "RFQ");

			rfqDetailRepo.deleteByRfqHdrId(existingRfqHdr.getRfqHdrId());

			for (RfqDetail detail : rfqHdr.getRfqDetails()) {

				ProductCatalog productCatalog = products.stream()
						.filter(p -> p.getQuality().equals(detail.getProductQuality())).findFirst()
						.orElseThrow(() -> new IllegalArgumentException("Product Not Found"));

				detail.setProductId(productCatalog.getId());
				detail.setBalanceQty(detail.getQuantity());
				if ("Inch".equalsIgnoreCase(detail.getUom())) {
					detail.setSizeA1(detail.getSizeA1().multiply(BigDecimal.valueOf(2.54)));
					if (detail.getSizeB1() != null && detail.getSizeB1().compareTo(BigDecimal.ZERO) > 0) {
						detail.setSizeB1(detail.getSizeB1().multiply(BigDecimal.valueOf(2.54)));
					}
				}
				detail.setRfqHdrId(existingRfqHdr.getRfqHdrId());
				detail.setRfqDetId(null);
				RfqDetail savedDetail = rfqDetailRepo.save(detail);

				if (detail.getDynamicFields() != null && !detail.getDynamicFields().isEmpty()) {

					for (Map.Entry<String, String> entry : detail.getDynamicFields().entrySet()) {

						InvoiceMenu menu = invoiceMenuRepo.findByMenuVariable(entry.getKey());

						if (menu != null) {

							InvoiceMenuData data = new InvoiceMenuData();
							data.setReferenceId(savedDetail.getRfqDetId());
							data.setInvoiceMenuId(menu.getId());
							data.setValue(entry.getValue());
							data.setReferenceType("RFQ");

							invoiceMenuDataRepo.save(data);
						}
					}
				}
			}

			// Corrected

			if (existingRfqHdr.getExportInvoiceStatusId() == 30) {
				List<ApprovalsHistory> approvalHist = approvalsHisRepo.findByAppTypeAndId("RFQProcess",
						existingRfqHdr.getRfqHdrId());
				for (ApprovalsHistory h : approvalHist) {

					ApprovalsHistoryBackups backup = new ApprovalsHistoryBackups();

					backup.setOriginalApprovalHistoryId(h.getApprovalHistoryId());
					backup.setApprover(h.getApprover());
					backup.setApproverRemarks(h.getApproverRemarks());
					backup.setAuthorityId(h.getAuthorityId());
					backup.setId(h.getId());
					backup.setAppType(h.getAppType());
					backup.setShowApproval(h.getShowApproval());
					backup.setIsApproved(h.getIsApproved());
					backup.setIsCancelled(h.getIsCancelled());
					backup.setApprovedBy(h.getApprovedBy());
					backup.setDepartmentId(h.getDepartmentId());
					backup.setBackedUpOn(LocalDateTime.now());

					approvalsHisBackupsRepo.save(backup);
				}
				for (int i = 0; i < approvalHist.size(); i++) {
					ApprovalsHistory h = approvalHist.get(i);
//					if (i == 0) {
//						h.setApprovedBy(rfqHdr.getCreatedBy());
//						h.setUpdatedOn(LocalDateTime.now());
//						h.setApproverRemarks("NA");
//						h.setIsApproved(1);
//						h.setIsCancelled(0);
//						h.setShowApproval(i == 1 ? 1 : 0);
//					} else {
//						h.setApprovedBy(0);
//						h.setApproverRemarks("");
//						h.setIsApproved(0);
//						h.setIsCancelled(0);
//						h.setShowApproval(i == 1 ? 1 : 0);
//					}
					if (i == 0) {
						h.setApprovedBy(rfqHdr.getCreatedBy());
						h.setUpdatedOn(LocalDateTime.now());
						h.setApproverRemarks("NA");
						h.setIsApproved(1);
						h.setIsCancelled(0);
						h.setShowApproval(0);
					} else if (i == 1) {
						h.setApprovedBy(0);
						h.setApproverRemarks("");
						h.setIsApproved(0);
						h.setIsCancelled(0);
						h.setShowApproval(1);
					}
//					approvalsHisRepo.save(h);
				}
				if (!approvalHist.isEmpty()) {
					approvalsHisRepo.saveAll(approvalHist);
				}
				existingRfqHdr.setExportInvoiceStatusId(10l);
				existingRfqHdr = rfqHdrRepo.save(existingRfqHdr);
			}

			RfqHdr updatedHdr = rfqHdrRepo.findById(existingRfqHdr.getRfqHdrId())
					.orElseThrow(() -> new RuntimeException("RFQ not found"));

			List<RfqDetail> dets = rfqDetailRepo.findByRfqHdrId(updatedHdr.getRfqHdrId());

			for (RfqDetail det : dets) {

				List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
						.findByReferenceIdAndReferenceType(det.getRfqDetId(), "RFQ");

				Map<String, String> dynamicFields = new HashMap<>();

				for (InvoiceMenuData data : menuDataList) {

					InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);

					if (menu != null) {
						dynamicFields.put(menu.getMenuVariable(), data.getValue());
					}
				}

				det.setDynamicFields(dynamicFields);
				det.setRfqHdr(updatedHdr);
			}

			updatedHdr.setRfqDetails(dets);

			return updatedHdr;
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	public RfqHdrBackups getRfqHdrHistory(Long rfqHdrId) {
		RfqHdrBackups hdr = rfqHdrBackupsRepo.findLatestBackupsByRfqHdrId(rfqHdrId)
				.orElseThrow(() -> new RuntimeException("RFQ not found"));

		List<RfqDetailBackups> detailBackup = rfqDetailBackupsRepo.findByRfqHdrId(hdr.getRfqHdrId())
				.orElse(Collections.emptyList());
		for (RfqDetailBackups det : detailBackup) {

			List<InvoiceMenuDataBackups> menuDataList = invoiceMenuDataBackupsRepo
					.findByReferenceIdAndReferenceType(det.getRfqDetBackupId(), "RFQ");

			Map<String, String> dynamicFields = new HashMap<>();

			for (InvoiceMenuDataBackups data : menuDataList) {

				InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);

				if (menu != null) {
					dynamicFields.put(menu.getMenuVariable(), data.getValue());
				}
			}

			det.setDynamicFields(dynamicFields);
			det.setRfqHdrBackup(hdr);
		}
		hdr.setRfqDetailBackups(detailBackup);

		return hdr;
	}

	public RfqHdr getRfqById(Long rfqHdrId) {

		RfqHdr hdr = rfqHdrRepo.findById(rfqHdrId).orElseThrow(() -> new RuntimeException("RFQ not found"));

		List<RfqDetail> details = rfqDetailRepo.findByRfqHdrId(hdr.getRfqHdrId());
		for (RfqDetail det : details) {

			List<InvoiceMenuData> menuDataList = invoiceMenuDataRepo
					.findByReferenceIdAndReferenceType(det.getRfqDetId(), "RFQ");

			Map<String, String> dynamicFields = new HashMap<>();

			for (InvoiceMenuData data : menuDataList) {

				InvoiceMenu menu = invoiceMenuRepo.findById(data.getInvoiceMenuId()).orElse(null);

				if (menu != null) {
					dynamicFields.put(menu.getMenuVariable(), data.getValue());
				}
			}

			det.setDynamicFields(dynamicFields);
			det.setRfqHdr(hdr);
		}
		hdr.setRfqDetails(details);
		return hdr;
	}

	public List<LoadOptionsDto> getAllExportInvoiceStatus() {
		return exportInvoiceStatusMasterRepo.findAll().stream()
				.map(item -> new LoadOptionsDto(item.getId(), item.getStatusName())).collect(Collectors.toList());
	}

	public String cancelRfq(RfqHdr rfqHdr) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		RfqHdr existingRfqHdr = rfqHdrRepo.findById(rfqHdr.getRfqHdrId())
				.orElseThrow(() -> new IllegalArgumentException("Rfq Hdr Id Not Found"));
		existingRfqHdr.setExportInvoiceStatusId(40l);
		existingRfqHdr.setCancelledByForRfq(userName);
		existingRfqHdr.setCancelledDateForRfq(LocalDate.now());
		existingRfqHdr.setCancelRemarksForRfq(rfqHdr.getCancelRemarksForRfq());
		rfqHdrRepo.save(existingRfqHdr);
		return "Price Approval Request Cancelled Successfully";
	}

	public List<RfqHdr> searchRfq(RfqHdr rfqHdr) {
		boolean flag = false;

		if (rfqHdr == null)
			return Collections.emptyList();

		List<Specification<RfqHdr>> specs = new ArrayList<>();

		if (rfqHdr.getCustomer() != null && rfqHdr.getCustomer() > 0) {
			specs.add(RfqHdrSpecification.customer(rfqHdr.getCustomer()));
		}
		if (rfqHdr.getDealerDirectCustomer() != null && rfqHdr.getDealerDirectCustomer() > 0) {
			Long dealerId = rfqHdr.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(RfqHdrSpecification.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (rfqHdr.getExportInvoiceStatusId() != null && rfqHdr.getExportInvoiceStatusId() >= 0) {
			flag = rfqHdr.getExportInvoiceStatusId() == 40;
			specs.add(RfqHdrSpecification.orderStatusId(rfqHdr.getExportInvoiceStatusId()));
		}
		if (rfqHdr.getFromDate() != null) {
			specs.add(RfqHdrSpecification.ordFromDate(rfqHdr.getFromDate()));
		}
		if (rfqHdr.getToDate() != null) {
			specs.add(RfqHdrSpecification.ordTillDate(rfqHdr.getToDate()));
		}
		if (rfqHdr.getUnit() != null && !rfqHdr.getUnit().trim().isEmpty()) {
			specs.add(RfqHdrSpecification.unit(rfqHdr.getUnit()));
		}
		if (!flag) {
			specs.add(RfqHdrSpecification.orderStatusNotEqual(40l));
		}

		Specification<RfqHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return rfqHdrRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "rfqHdrId"));
	}

	public List<LoadOptionsDto> loadRfqDTO() {
		return rfqHdrRepo.findLoadOptions(30l);
	}

	public List<LoadOptionsStringDto> loadIncoTerms() {
		return incoTermsRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getIncoTerms(), item.getIncoTerms()))
				.collect(Collectors.toList());
	}

	public List<LoadOptionsStringDto> loadModeOfPackaging() {
		return modeOfPackagingRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getModeOfPackaging(), item.getModeOfPackaging()))
				.collect(Collectors.toList());
	}

	public List<LoadOptionsStringDto> loadPortOfLoading() {
		return portOfLoadingRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getPortOfLoading(), item.getPortOfLoading()))
				.collect(Collectors.toList());
	}

	public List<LoadOptionsStringDto> loadPortOfDischarge() {
		return portOfDischargeRepo.findAll().stream()
				.map(item -> new LoadOptionsStringDto(item.getPortOfDischarge(), item.getPortOfDischarge()))
				.collect(Collectors.toList());
	}

	public StreamingResponseBody writeRfqExcel(RfqHdr rfqHdr) {

		Workbook book = new XSSFWorkbook();

		try {
			Sheet sheet = book.createSheet("EPA Register");

			CellStyle headerStyle = createHeaderStyle(book);

			CreationHelper creationHelper = book.getCreationHelper();
			CellStyle dateCellStyle = book.createCellStyle();
			dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-MM-yyyy"));

			String[] headers = { "S.No", "EPA No", "EPA Date", "Unit", "Customer Name", "Order Type",
					"Product Category", "Status", "Product", "GSM ", "MOP", "UOM", "Size A ", "Size B", "Quantity (MT)",
					"Base Price" };

			int rowNum = 0;
			Row headerRow = sheet.createRow(rowNum++);

			for (int i = 0; i < headers.length; i++) {
				Cell cell = headerRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			List<RfqHdr> rfqList = rfqHdrRepo.findAll();

			for (RfqHdr rfq : rfqList) {

				if (rfqHdr.getFromDate() != null && rfq.getRfqDate() != null
						&& rfq.getRfqDate().isBefore(rfqHdr.getFromDate())) {
					continue;
				}

				if (rfqHdr.getToDate() != null && rfq.getRfqDate() != null
						&& rfq.getRfqDate().isAfter(rfqHdr.getToDate())) {
					continue;
				}
//				Row row = sheet.createRow(rowNum);
//
//				setCellValue(row, 0, rowNum);
//				setCellValue(row, 1, rfq.getRfqNo());
//
//				if (rfq.getRfqDate() != null) {
//					Cell dateCell = row.createCell(2);
//					dateCell.setCellValue(java.sql.Date.valueOf(rfq.getRfqDate()));
//					dateCell.setCellStyle(dateCellStyle);
//				}
//
//				setCellValue(row, 3, rfq.getUnit());
//
//				String customerName = "";
//
//				if (rfq.getCustomers() != null) {
//					customerName = rfq.getCustomers().getCustomerName();
//				} else if (rfq.getDealers() != null) {
//					customerName = rfq.getDealers().getCustomerName();
//				}
//
//				setCellValue(row, 4, customerName);
//				setCellValue(row, 5, rfq.getOrderType());
//
//				setCellValue(row, 6,
//						rfq.getProductGroupMaster() != null ? rfq.getProductGroupMaster().getGroupName() : "");
//
//				setCellValue(row, 7, rfq.getProformaStatus());

				// "Product", "GSM ", "MOP", "UOM", "Size A ", "Size B", "Quantity (MT)",
//			"Base Price" };
//				List<RfqDetail> rfqDetails =rfqDetailRepo.findByRfqHdrId(rfq.getRfqHdrId());
//				for (RfqDetail rfqDetail:rfqDetails) {
//					setCellValue(row, 8, rfqDetail.getProductQuality());
//					setCellValue(row, 9, rfqDetail.getGsm());
//					setCellValue(row, 10, rfqDetail.getModeOfPacking());
//					setCellValue(row, 11, rfqDetail.getUom());
//					setCellValue(row, 12, rfqDetail.getSizeA1());
//					setCellValue(row, 13, rfqDetail.getSizeB1());
//					setCellValue(row, 14, rfqDetail.getQuantity());
//					setCellValue(row, 15, rfqDetail.getBaseGsr());	
//				}

				List<RfqDetail> rfqDetails = rfqDetailRepo.findByRfqHdrId(rfq.getRfqHdrId());

				for (RfqDetail rfqDetail : rfqDetails) {

					Row row = sheet.createRow(rowNum);

					setCellValue(row, 0, rowNum);
					setCellValue(row, 1, rfq.getRfqNo());

					if (rfq.getRfqDate() != null) {
						Cell dateCell = row.createCell(2);
						dateCell.setCellValue(java.sql.Date.valueOf(rfq.getRfqDate()));
						dateCell.setCellStyle(dateCellStyle);
					}

					setCellValue(row, 3, rfq.getUnit());

					String customerName = "";

					if (rfq.getCustomers() != null) {
						customerName = rfq.getCustomers().getCustomerName();
					} else if (rfq.getDealers() != null) {
						customerName = rfq.getDealers().getCustomerName();
					}

					setCellValue(row, 4, customerName);
					setCellValue(row, 5, rfq.getOrderType());

					setCellValue(row, 6,
							rfq.getProductGroupMaster() != null ? rfq.getProductGroupMaster().getGroupName() : "");

					setCellValue(row, 7, rfq.getProformaStatus());

					// Detail columns
					setCellValue(row, 8, rfqDetail.getProductQuality());
					setCellValue(row, 9, rfqDetail.getGsm());
					setCellValue(row, 10, rfqDetail.getModeOfPacking());
					setCellValue(row, 11, rfqDetail.getUom());
					setCellValue(row, 12, rfqDetail.getSizeA1());
					setCellValue(row, 13, rfqDetail.getSizeB1());
					setCellValue(row, 14, rfqDetail.getQuantity());
					setCellValue(row, 15, rfqDetail.getBaseGsr());

					rowNum++;
				}

//				rowNum++;
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}

		} catch (Exception e) {
			try {
				book.close();
			} catch (Exception ignored) {
			}
			throw new RuntimeException("Failed to generate EPA Excel report", e);
		}

		return outputStream -> {
			try (Workbook workbook = book) {
				workbook.write(outputStream);
			}
		};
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

	private void setCellValueForNumber(Row row, int colIndex, Object value) {
		Cell cell = row.createCell(colIndex);
		if (value == null)
			cell.setCellValue(0);
		else if (value instanceof Number)
			cell.setCellValue(((Number) value).doubleValue());
		else {
			try {
				cell.setCellValue(Double.parseDouble(value.toString()));
			} catch (NumberFormatException e) {
				cell.setCellValue(0); // fallback if parsing fails
			}
		}
	}

}
