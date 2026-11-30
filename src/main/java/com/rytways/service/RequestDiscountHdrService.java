package com.rytways.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.RequestDiscountDetailTransactionDTO;
import com.rytways.model.ApprovalsHistory;
import com.rytways.model.ClientUsers;
import com.rytways.model.CustomerMaster;
import com.rytways.model.DiscountNameMaster;
import com.rytways.model.DispatchLocationGroupMaster;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.RequestDiscountApprovalStatus;
import com.rytways.model.RequestDiscountDetail;
import com.rytways.model.RequestDiscountDetailTransaction;
import com.rytways.model.RequestDiscountGsm;
import com.rytways.model.RequestDiscountGsmTransaction;
import com.rytways.model.RequestDiscountHeader;
import com.rytways.model.RequestDiscountHeaderTransaction;
import com.rytways.model.RequestDiscountProduct;
import com.rytways.model.RequestDiscountProductTransaction;
import com.rytways.model.RequestDiscountSlab;
import com.rytways.model.RequestDiscountSlabTransaction;
import com.rytways.model.RequestDiscountStatus;
import com.rytways.model.Users;
import com.rytways.repository.ApprovalsHistoryRepo;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.DispatchLocationGroupRepo;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.RequestDiscountApprovalStatusRepo;
import com.rytways.repository.RequestDiscountDetailRepo;
import com.rytways.repository.RequestDiscountDetailTransactionRepo;
import com.rytways.repository.RequestDiscountGsmRepo;
import com.rytways.repository.RequestDiscountGsmTransactionRepo;
import com.rytways.repository.RequestDiscountHdrRepo;
import com.rytways.repository.RequestDiscountHdrTransactionRepo;
import com.rytways.repository.RequestDiscountProductRepo;
import com.rytways.repository.RequestDiscountProductTransactionRepo;
import com.rytways.repository.RequestDiscountSlabRepo;
import com.rytways.repository.RequestDiscountSlabTransactionRepo;
import com.rytways.repository.RequestDiscountStatusRepo;
import com.rytways.repository.SalesExeCustMappingRepo;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.RequestDiscountHdrSpecification;

@Service
public class RequestDiscountHdrService {

	@Autowired
	private RequestDiscountHdrRepo requestDiscountHdrRepo;

	@Autowired
	private RequestDiscountDetailRepo requestDiscountDetailRepo;

	@Autowired
	private ApprovalsHistoryRepo approvalsHistoryRepo;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Autowired
	private DiscountNameService discountNameService;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private RequestDiscountStatusRepo requestDiscountStatusRepo;

	@Autowired
	private RequestDiscountApprovalStatusRepo requestDiscountApprovalStatusRepo;

	@Autowired
	private ApprovalProcessService approvalService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private RequestDiscountProductRepo requestDiscountProductRepo;

	@Autowired
	private RequestDiscountGsmRepo requestDiscountGsmRepo;

	@Autowired
	private RequestDiscountSlabRepo requestDiscountSlabRepo;

	@Autowired
	private RequestDiscountHdrTransactionRepo requestDiscountHdrTransactionRepo;

	@Autowired
	private RequestDiscountDetailTransactionRepo requestDiscountDetailTransactionRepo;

	@Autowired
	private RequestDiscountProductTransactionRepo requestDiscountProductTransactionRepo;

	@Autowired
	private RequestDiscountGsmTransactionRepo requestDiscountGsmTransactionRepo;

	@Autowired
	private RequestDiscountSlabTransactionRepo requestDiscountSlabTransactionRepo;

	@Autowired
	private SalesExeCustMappingRepo salesExeCustMappingRepo;

	@Autowired
	private DispatchLocationGroupRepo dispatchLocationGroupRepo;

	public List<RequestDiscountHeader> loadAllData() {
		return requestDiscountHdrRepo.findAll();
//		String username = SecurityUtils.getCurrentUser().getUsername();
//
//		Optional<Users> userData = userRepository.findByUserName(username);
//		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(username);
//		if (userData.isPresent()) {
//			Users createdBy = userData.get();
//			Set<Long> salesExeIds = salesExeCustMappingRepo.findByUserId(createdBy.getUserId()).stream()
//					.map(item -> item.getCustomerId()).collect(Collectors.toSet());
//			if (createdBy.getRoleId() == 1) {
//				return requestDiscountHdrRepo.findByRequestDiscountStatusId(10l);
//			} else {
//				return requestDiscountHdrRepo.findByRequestDiscountStatusId(10l).stream()
//						.filter(p -> salesExeIds.contains(p.getDealerDirectCustomer())).collect(Collectors.toList());
//			}
//		} else if (clientUser.isPresent()) {
//			ClientUsers client = clientUser.get();
//			return requestDiscountHdrRepo.findByDealerDirectCustomerAndRequestDiscountStatusId(client.getCustomerId(),
//					10l);
//		}
//
//		return requestDiscountHdrRepo.findByRequestDiscountStatusId(10l);

	}

	public List<RequestDiscountHeader> loadData() {
		String username = SecurityUtils.getCurrentUser().getUsername();

		Optional<Users> userData = userRepository.findByUserName(username);
		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(username);
		if (userData.isPresent()) {
			Users createdBy = userData.get();

			if (createdBy.getRoleId() == 1 || createdBy.getRoleId() == 29) {
				return requestDiscountHdrRepo.findByRequestDiscountStatusId(10l);
			} else {
				Set<Long> salesExeIds = salesExeCustMappingRepo.findByUserId(createdBy.getUserId()).stream()
						.map(item -> item.getCustomerId()).collect(Collectors.toSet());
				return requestDiscountHdrRepo.findByRequestDiscountStatusId(10l).stream()
						.filter(p -> salesExeIds.contains(p.getDealerDirectCustomer())).collect(Collectors.toList());
			}
		} else if (clientUser.isPresent()) {
			ClientUsers client = clientUser.get();
			return requestDiscountHdrRepo.findByDealerDirectCustomerAndRequestDiscountStatusId(client.getCustomerId(),
					10l);
		}

		return requestDiscountHdrRepo.findByRequestDiscountStatusId(10l);

	}

	@Scheduled(cron = "0 1 0 * * *")
	@Transactional
	public void generateReport() {
		requestDiscountHdrRepo.markExpired(LocalDate.now());
	}

	@Scheduled(cron = "0 5 0 * * *")
	@Transactional
	public void resetDiscountFlagForInactiveCustomers() {
		customerRepository.resetDiscountFlagForInactiveCustomers();
	}

	@Transactional
	public RequestDiscountHeader create(RequestDiscountHeader requestDiscountHeader) {

		String userName = SecurityUtils.getCurrentUser().getUsername();
		int departmentId = 1;
		Optional<Users> userOpt = userRepository.findByUserName(userName);
		if (userOpt.isPresent()) {
			requestDiscountHeader.setUpdatedBy(userOpt.get().getUserId());
//			departmentId = userOpt.get().getDepartmentId();
		}

		ProductGroupMaster productType = productGroupMasterRepo.findById(requestDiscountHeader.getProductCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));

		String formNo = generateFormNo(productType, LocalDate.now());
		requestDiscountHeader.setFormNo(formNo);
		productType.setSequenceNo((productType.getSequenceNo() > 0 ? productType.getSequenceNo() : 1) + 1);
		productType = productGroupMasterRepo.save(productType);

		if (requestDiscountHeader.getDiscountName().equals("Others")
				&& requestDiscountHeader.getDiscountName1() != null) {
			DiscountNameMaster discountName = new DiscountNameMaster();
			discountName.setDiscountName(requestDiscountHeader.getDiscountName1());
			discountNameService.create(discountName);
		}
		requestDiscountHeader.setRequestDiscountStatusId(10l);
		requestDiscountHeader.setRequestDiscountApprovalStatusId(10l);

		requestDiscountHeader = requestDiscountHdrRepo.save(requestDiscountHeader);

		// ------Create Multi Level Approval-------------

		approvalService.createApporvalHistory("Request Discount", requestDiscountHeader.getRequestDiscountId(),
				requestDiscountHeader.getUpdatedBy(), departmentId);

		requestDiscountHeader.setProductGroupMaster(productType);

		CustomerMaster dealer = customerRepository.findById(requestDiscountHeader.getDealerDirectCustomer())
				.orElseThrow(() -> new IllegalArgumentException("Dealer Customer Id Not Found"));
		requestDiscountHeader.setDealers(dealer);

		CustomerMaster customer = customerRepository.findById(requestDiscountHeader.getCustomer())
				.orElseThrow(() -> new IllegalArgumentException("Customer Id Not Found"));
		requestDiscountHeader.setCustomers(customer);

		RequestDiscountStatus reqDiscountStatus = requestDiscountStatusRepo
				.findById(requestDiscountHeader.getRequestDiscountStatusId())
				.orElseThrow(() -> new IllegalArgumentException("Request Discount Status Id Not Found"));
		requestDiscountHeader.setRequestDiscountStatus(reqDiscountStatus);

		RequestDiscountApprovalStatus reqDiscountApprovalStatus = requestDiscountApprovalStatusRepo
				.findById(requestDiscountHeader.getRequestDiscountApprovalStatusId())
				.orElseThrow(() -> new IllegalArgumentException("Request Discount Approval Status Id Not Found"));
		requestDiscountHeader.setRequestDiscountApprovalStatus(reqDiscountApprovalStatus);

		DispatchLocationGroupMaster dispatchLocationGroupMaster = dispatchLocationGroupRepo
				.findById(requestDiscountHeader.getDispatchLocationGroupId())
				.orElseThrow(() -> new IllegalArgumentException("Dispatch Location Group Master Id Not Found"));
		requestDiscountHeader.setDispatchLocationGroupMaster(dispatchLocationGroupMaster);

		return requestDiscountHeader;
	}

	private String generateFormNo(ProductGroupMaster productType, LocalDate date) {

		int year = date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
		int nextYear = year + 1;

		String fyStart = String.format("%02d", year % 100);
		String fyEnd = String.format("%02d", nextYear % 100);
		return String.format("%s-%s/%s-%04d", productType.getShortName(), fyStart, fyEnd,
				(productType.getSequenceNo() > 0 ? productType.getSequenceNo() : 1));
	}

	@Transactional
	public RequestDiscountHeader update(RequestDiscountHeader requestDiscountHeader) {
		Optional<RequestDiscountHeader> getExistOpt = requestDiscountHdrRepo
				.findById(requestDiscountHeader.getRequestDiscountId());
		if (requestDiscountHeader.getRequestDiscountApprovalStatusId() >= 30) {

			if (getExistOpt.isPresent()) {

				RequestDiscountHeader getExist = getExistOpt.get();

				RequestDiscountHeaderTransaction history = new RequestDiscountHeaderTransaction();
				history.setCustomer(getExist.getCustomer());
				history.setDealerDirectCustomer(getExist.getDealerDirectCustomer());
				history.setProductCategoryId(getExist.getProductCategoryId());
				history.setDiscountName(getExist.getDiscountName());
				history.setDiscountName1(getExist.getDiscountName1());
				history.setApplicableFromDate(getExist.getApplicableFromDate());
				history.setApplicableToDate(getExist.getApplicableToDate());
				history.setRequestDate(getExist.getRequestDate());
				history.setReasonForTheDiscount(getExist.getReasonForTheDiscount());
				history.setRequestDiscountStatusId(getExist.getRequestDiscountStatusId());
				history.setRequestDiscountApprovalStatusId(getExist.getRequestDiscountApprovalStatusId());
				history.setApprovedBy(getExist.getApprovedBy());
				history.setApprovedOn(getExist.getApprovedOn());
				history.setPublishedBy(getExist.getPublishedBy());
				history.setPublishedOn(getExist.getPublishedOn());
				history.setAcknowledgedBy(getExist.getAcknowledgedBy());
				history.setAcknowledgedOn(getExist.getAcknowledgedOn());
				history.setFormNo(getExist.getFormNo());
				history.setRequestDiscountId(getExist.getRequestDiscountId());
				history.setVersion(requestDiscountHeader.getVersion());
				history.setDispatchLocationGroupId(requestDiscountHeader.getDispatchLocationGroupId());
				history.setDiscountType(getExist.getDiscountType());
				history = requestDiscountHdrTransactionRepo.save(history);

				List<RequestDiscountDetail> getExistDetailList = requestDiscountDetailRepo
						.findByRequestDiscountId(getExist.getRequestDiscountId());
				if (getExistDetailList.size() > 0) {
					RequestDiscountDetail getExistDetail = getExistDetailList.get(0);

					RequestDiscountDetailTransaction detailHistory = new RequestDiscountDetailTransaction();
					detailHistory.setDiscountBasisId(getExistDetail.getDiscountBasisId());
					detailHistory.setDiscountTypeId(getExistDetail.getDiscountTypeId());
					detailHistory.setDiscountPercentage(getExistDetail.getDiscountPercentage());
					detailHistory.setSpecificVolumeLimit(getExistDetail.getSpecificVolumeLimit());
					detailHistory.setDiscountMode(getExistDetail.getDiscountMode());
					detailHistory.setDiscountPerMt(getExistDetail.getDiscountPerMt());
					detailHistory.setMinimumMonthlyQty(getExistDetail.getMinimumMonthlyQty());
					detailHistory.setSlabType(getExistDetail.getSlabType());
					detailHistory.setNextReviewDate(getExistDetail.getNextReviewDate());
					detailHistory.setRequestDiscountTransactionId(history.getRequestDiscountTransactionId());
					detailHistory.setVersion(requestDiscountHeader.getVersion());
					detailHistory.setRemarks(getExistDetail.getRemarks());
					detailHistory.setIncludesAllGsm(getExistDetail.getIncludesAllGsm());
					detailHistory.setIncludesAllProducts(getExistDetail.getIncludesAllProducts());

					detailHistory = requestDiscountDetailTransactionRepo.save(detailHistory);

					List<RequestDiscountProduct> existProds = requestDiscountProductRepo
							.findByRequestDiscountDetailId(getExistDetail.getRequestDiscountDetailId());

					for (RequestDiscountProduct p : existProds) {

						RequestDiscountProductTransaction pHist = new RequestDiscountProductTransaction();

						pHist.setProductId(p.getProductId());
						pHist.setRequestDiscountDetailTransactionId(
								detailHistory.getRequestDiscountDetailTransactionId());
						pHist.setVersion(requestDiscountHeader.getVersion());

						// Save transaction + capture transaction ID for GSM
						pHist = requestDiscountProductTransactionRepo.save(pHist);

						/*
						 * --------------------------------------------------------- GSM HISTORY PER
						 * PRODUCT (Correctly linked)
						 * ---------------------------------------------------------
						 */
						List<RequestDiscountGsm> existGsms = requestDiscountGsmRepo
								.findByRequestDiscountProductId(p.getId());

						for (RequestDiscountGsm g : existGsms) {

							RequestDiscountGsmTransaction gHist = new RequestDiscountGsmTransaction();

							gHist.setGsmFrom(g.getGsmFrom());
							gHist.setGsmTo(g.getGsmTo());

							// IMPORTANT: Save under product transaction ID
							gHist.setRequestDiscountProductTransactionId(pHist.getId());

							gHist.setVersion(requestDiscountHeader.getVersion());

							requestDiscountGsmTransactionRepo.save(gHist);
						}
					}

					List<RequestDiscountSlab> getExistSlabs = requestDiscountSlabRepo
							.findByRequestDiscountDetailId(getExistDetail.getRequestDiscountDetailId());
					for (RequestDiscountSlab slab : getExistSlabs) {

						RequestDiscountSlabTransaction slabHistory = new RequestDiscountSlabTransaction();
						slabHistory.setSlabFrom(slab.getSlabFrom());
						slabHistory.setSlabTo(slab.getSlabTo());
						slabHistory.setRatePerMt(slab.getRatePerMt());
						slabHistory.setRequestDiscountDetailTransactionId(
								detailHistory.getRequestDiscountDetailTransactionId());
						slabHistory.setVersion(requestDiscountHeader.getVersion());

						requestDiscountSlabTransactionRepo.save(slabHistory);
					}
				}

				List<ApprovalsHistory> getApprovalHist = approvalsHistoryRepo.findByAppTypeAndId("Request Discount",
						requestDiscountHeader.getRequestDiscountId());
				for (int i = 0; i < getApprovalHist.size(); i++) {
					ApprovalsHistory hist = getApprovalHist.get(i);
					if (i == 0) {
						approvalsHistoryRepo.save(hist);
					} else {
						hist.setApprovedBy(0);
						hist.setApproverRemarks("");
						hist.setIsApproved(0);
						hist.setIsCancelled(0);
						if (i == 1) {
							hist.setShowApproval(1);
						} else {
							hist.setShowApproval(0);
						}
						approvalsHistoryRepo.save(hist);
					}

				}

			}
			requestDiscountHeader.setRequestDiscountApprovalStatusId(10l);
		}
		if (requestDiscountHeader.getDiscountName().equals("Others") && requestDiscountHeader.getDiscountName1() != null
				&& !requestDiscountHeader.getDiscountName1().isEmpty()) {
			if (getExistOpt.isPresent()) {
				if (!getExistOpt.get().getDiscountName1().trim()
						.equalsIgnoreCase(requestDiscountHeader.getDiscountName1().trim())) {
					DiscountNameMaster discountName = new DiscountNameMaster();
					discountName.setDiscountName(requestDiscountHeader.getDiscountName1());
					discountNameService.create(discountName);
				}
			}
		}
		// Added new----------------------------------------Removed
		if (getExistOpt.isPresent())
			requestDiscountHeader.setVersion(getExistOpt.get().getVersion());

		if (requestDiscountHeader.getApplicableToDate() != null
				&& requestDiscountHeader.getApplicableToDate().isBefore(LocalDate.now())) {
			requestDiscountHeader.setRequestDiscountStatusId(20l);
		} else {
			requestDiscountHeader.setRequestDiscountStatusId(10l);
		}

		requestDiscountHeader = requestDiscountHdrRepo.save(requestDiscountHeader);

		Optional<RequestDiscountApprovalStatus> stats = requestDiscountApprovalStatusRepo
				.findById(requestDiscountHeader.getRequestDiscountApprovalStatusId());
		if (stats.isPresent())
			requestDiscountHeader.setRequestDiscountApprovalStatus(stats.get());

		Optional<DispatchLocationGroupMaster> dispatchLocationGroupMaster = dispatchLocationGroupRepo
				.findById(requestDiscountHeader.getDispatchLocationGroupId());
		if (dispatchLocationGroupMaster.isPresent())
			requestDiscountHeader.setDispatchLocationGroupMaster(dispatchLocationGroupMaster.get());
		return requestDiscountHeader;
	}

	public List<RequestDiscountHeader> SearchDynamically(RequestDiscountHeader hdr, boolean allDisc) {
		if (hdr == null)
			return Collections.emptyList();

		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> userData = userRepository.findByUserName(username);

		List<Specification<RequestDiscountHeader>> specs = new ArrayList<>();

		if (hdr.getCustomer() != null && hdr.getCustomer() > 0) {
			specs.add(RequestDiscountHdrSpecification.customer(hdr.getCustomer()));
		}
		if (hdr.getDealerDirectCustomer() != null && hdr.getDealerDirectCustomer() > 0) {
			specs.add(RequestDiscountHdrSpecification.dealerDirectCustomer(hdr.getDealerDirectCustomer()));
		}
		if (hdr.getRequestDiscountStatusId() != null && hdr.getRequestDiscountStatusId() > 0) {
			specs.add(RequestDiscountHdrSpecification.discountStatus(hdr.getRequestDiscountStatusId()));
		}
		if (hdr.getRequestDiscountApprovalStatusId() != null && hdr.getRequestDiscountApprovalStatusId() > 0) {
			specs.add(RequestDiscountHdrSpecification.discountApprovalStatus(hdr.getRequestDiscountApprovalStatusId()));
		}
		if (hdr.getProductCategoryId() != null && hdr.getProductCategoryId() > 0) {
			specs.add(RequestDiscountHdrSpecification.productCategory(hdr.getProductCategoryId()));
		}
		if (hdr.getFromDate() != null) {
			specs.add(RequestDiscountHdrSpecification.ordFromDate(hdr.getFromDate()));
		}
		if (hdr.getToDate() != null) {
			specs.add(RequestDiscountHdrSpecification.ordTillDate(hdr.getToDate()));
		}
		if (hdr.getOrderDates() != null && !hdr.getOrderDates().isEmpty()) {
			specs.add(RequestDiscountHdrSpecification.validForOrderDates(hdr.getOrderDates()));
		}
		if (hdr.getApplicableToDate() != null) {
			specs.add(RequestDiscountHdrSpecification.validBasedOnToDate(hdr.getApplicableToDate()));
		}
		if (!allDisc && userData.isPresent() && userData.get().getRoleId() != 1 && userData.get().getRoleId() != 29) {
			Users createdBy = userData.get();
			Set<Long> salesExeIds = salesExeCustMappingRepo.findByUserId(createdBy.getUserId()).stream()
					.map(item -> item.getCustomerId()).collect(Collectors.toSet());
			specs.add(RequestDiscountHdrSpecification.CustomerIdIn(salesExeIds));
		}

		Specification<RequestDiscountHeader> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return requestDiscountHdrRepo.findAll(combinedSpec);
	}

	public List<RequestDiscountHeader> search(RequestDiscountHeader hdr) {
		return SearchDynamically(hdr, false);
	}

	public List<RequestDiscountHeader> searchForAllDiscounts(RequestDiscountHeader hdr) {
		return SearchDynamically(hdr, true);
	}

	public List<LoadOptionsDto> loadReqDiscountStatus() {
		return requestDiscountStatusRepo.findAll().stream().map(p -> new LoadOptionsDto(p.getId(), p.getStatusName()))
				.collect(Collectors.toList());
	}

	public List<LoadOptionsDto> loadReqDiscountApprovalStatus() {
		return requestDiscountApprovalStatusRepo.findAll().stream()
				.map(p -> new LoadOptionsDto(p.getId(), p.getStatusName())).collect(Collectors.toList());
	}

	public void updateApprovalStatus(Long id, Long approvalStatus) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<RequestDiscountHeader> header = requestDiscountHdrRepo.findById(id);
		if (header.isPresent()) {
			header.get().setRequestDiscountApprovalStatusId(approvalStatus);
			if (approvalStatus == 30) {
				header.get().setApprovedBy(userName);
				header.get().setApprovedOn(LocalDateTime.now());
			}
			requestDiscountHdrRepo.save(header.get());
		}
	}

	public List<RequestDiscountHeader> getAvailableDiscountForDealer(Long dealerDirectCustomer) {
		List<RequestDiscountHeader> hdr = requestDiscountHdrRepo
				.findByDealerDirectCustomerAndRequestDiscountApprovalStatusIdAndRequestDiscountStatusId(
						dealerDirectCustomer, 50l, 10l);
		return hdr;
	}

	public RequestDiscountHeader updateStatus(Long requestDiscountId) {

		String userName = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> getCustId = clientUserRepository.findByUserName(userName);

		RequestDiscountHeader hdr = requestDiscountHdrRepo.findById(requestDiscountId)
				.orElseThrow(() -> new IllegalArgumentException("Request Discount Not Found"));

		hdr.setAcknowledgedBy(userName);
		hdr.setAcknowledgedOn(LocalDateTime.now());
		hdr.setRequestDiscountApprovalStatusId(60l);
		hdr = requestDiscountHdrRepo.save(hdr);

		List<RequestDiscountHeader> getReqHdrByCustId = requestDiscountHdrRepo
				.findByDealerDirectCustomerAndRequestDiscountApprovalStatusIdAndRequestDiscountStatusId(
						getCustId.get().getCustomerId(), 50l, 10l);
		if (getReqHdrByCustId.size() > 0) {
			hdr.setIsAllApproved("No");
			Optional<CustomerMaster> cust = customerRepository.findById(getCustId.get().getCustomerId());
			if (cust.isPresent()) {
				cust.get().setDiscountStructure("No");
				customerRepository.save(cust.get());
			}
		} else {
			hdr.setIsAllApproved("Yes");
			Optional<CustomerMaster> cust = customerRepository.findById(getCustId.get().getCustomerId());
			if (cust.isPresent()) {
				cust.get().setDiscountStructure("Yes");
				customerRepository.save(cust.get());
			}
		}
		return hdr;
	}

	public RequestDiscountHeader publishDiscount(RequestDiscountHeader hdr) {

		String userName = SecurityUtils.getCurrentUser().getUsername();

		RequestDiscountHeader getHdr = requestDiscountHdrRepo.findById(hdr.getRequestDiscountId())
				.orElseThrow(() -> new IllegalArgumentException("Request Discount Hdr Id Not Found"));

		if (hdr.getRequestDiscountApprovalStatusId() == 50) {
			getHdr.setPublishedBy(userName);
			getHdr.setPublishedOn(LocalDateTime.now());
			getHdr.setRequestDiscountApprovalStatusId(50l);
			Optional<CustomerMaster> getCust = customerRepository.findById(getHdr.getDealerDirectCustomer());
			if (getCust.isPresent()) {
				getCust.get().setDiscountStructure("No");
				customerRepository.save(getCust.get());
			}
		}
		getHdr = requestDiscountHdrRepo.save(getHdr);
		Optional<RequestDiscountApprovalStatus> getStats = requestDiscountApprovalStatusRepo
				.findById(getHdr.getRequestDiscountApprovalStatusId());
		if (getStats.isPresent()) {
			getHdr.setRequestDiscountApprovalStatus(getStats.get());
		}
		return getHdr;
	}

	public String getDiscountAndPriceValid(Long customerId) {

//		List<InvoiceHdr> invHdr = invoiceHdrRepo.findByDealerDirectCustomer(customerId).stream()
//				.filter(item->item.getStatusId().equals(40l))
//				.collect(Collectors.toList());

//		System.out.println("InvHdr size=============>"+invHdr.size());
		CustomerMaster custMaster = customerRepository.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Customer Id Not Found"));
		if (custMaster.getPriceList().equalsIgnoreCase("No")) {
//			return "Kindly acknowledge the Price list structure before placing new orders";
			return "Please check whether an active price list is available for your account. If an active price list is available, kindly acknowledge it before placing a new order.";
		} else if (custMaster.getDiscountStructure().equalsIgnoreCase("No")) {
			return "Kindly acknowledge the Discount Structure before placing new orders";
		}
//		else if(invHdr.size()>0) {
//			return "Your previous invoice is not yet acknowledged. Please acknowledge the invoice to proceed.";
//		}

		return "";
	}

	public List<RequestDiscountDetailTransaction> getReqDiscountHistory(Long requestDiscountId) {

		RequestDiscountHeaderTransaction hdr = requestDiscountHdrTransactionRepo
				.findTopByRequestDiscountIdOrderByVersionDesc(requestDiscountId);
		if (hdr == null)
			return new ArrayList<RequestDiscountDetailTransaction>();
		List<RequestDiscountDetailTransaction> details = requestDiscountDetailTransactionRepo
				.findByRequestDiscountTransactionIdOrderByVersionDesc(hdr.getRequestDiscountTransactionId());

		if (details.size() == 0) {
			return new ArrayList<RequestDiscountDetailTransaction>();
		}
		for (RequestDiscountDetailTransaction detail : details) {

			List<RequestDiscountProductTransaction> reqproduct = requestDiscountProductTransactionRepo
					.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());

			List<LoadOptionsDto> item = new ArrayList<LoadOptionsDto>();
			for (RequestDiscountProductTransaction product : reqproduct) {
				LoadOptionsDto dto = new LoadOptionsDto();
				dto.setValue(product.getProductId());
				dto.setLabel(product.getProductMaster().getQuality());
				item.add(dto);
			}

//			List<RequestDiscountGsmTransaction> reqGsm = requestDiscountGsmTransactionRepo
//					.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());
//
//			List<String> gsmValues = new ArrayList<String>();
//			for (RequestDiscountGsmTransaction gsmValue : reqGsm) {
//				gsmValues.add(gsmValue.getGsmFrom() + "-" + gsmValue.getGsmTo());
//			}

			List<RequestDiscountGsmTransaction> reqGsm = requestDiscountGsmTransactionRepo
					.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId()).stream()
					.collect(Collectors.collectingAndThen(Collectors.toMap(g -> g.getGsmFrom() + "-" + g.getGsmTo(), // unique
																														// key
							g -> g, (g1, g2) -> g1, // keep the FIRST one
							LinkedHashMap::new), m -> new ArrayList<>(m.values())));

			List<String> gsmValues = new ArrayList<String>();
			for (RequestDiscountGsmTransaction gsmValue : reqGsm) {
				gsmValues.add(gsmValue.getGsmFrom() + "-" + gsmValue.getGsmTo());
			}

			if (detail.getDiscountTypeMaster().getDiscountTypeId() == 3) {
				List<RequestDiscountSlabTransaction> reqSlab = requestDiscountSlabTransactionRepo
						.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());

				List<String> slabValues = new ArrayList<String>();
				for (RequestDiscountSlabTransaction slabValue : reqSlab) {
					slabValues.add(slabValue.getSlabFrom() + "MT-"
							+ (slabValue.getSlabTo() == 1000 ? "& Above" : slabValue.getSlabTo() + "MT") + "-"
							+ slabValue.getRatePerMt());
				}
				detail.setSlabEntries(slabValues);
			}

			detail.setQuality(item);
			detail.setGsmRanges(gsmValues);
		}
		return details;
	}

	public List<RequestDiscountDetailTransaction> getAllReqDiscountHistoryByRequestDiscountId(Long requestDiscountId) {
		List<RequestDiscountHeaderTransaction> hdr = requestDiscountHdrTransactionRepo
				.findByRequestDiscountIdOrderByVersionDesc(requestDiscountId);
		if (hdr.size() == 0)
			return new ArrayList<RequestDiscountDetailTransaction>();

		List<RequestDiscountDetailTransaction> details = requestDiscountDetailTransactionRepo
				.findByRequestDiscountTransactionIdInOrderByVersionDesc(
						hdr.stream().map(RequestDiscountHeaderTransaction::getRequestDiscountTransactionId)
								.collect(Collectors.toList()));

		if (details.size() == 0) {
			return new ArrayList<RequestDiscountDetailTransaction>();
		}
		for (RequestDiscountDetailTransaction detail : details) {

			List<RequestDiscountProductTransaction> reqproduct = requestDiscountProductTransactionRepo
					.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());

			List<LoadOptionsDto> item = new ArrayList<LoadOptionsDto>();
			for (RequestDiscountProductTransaction product : reqproduct) {
				LoadOptionsDto dto = new LoadOptionsDto();
				dto.setValue(product.getProductId());
				dto.setLabel(product.getProductMaster().getQuality());
				item.add(dto);
			}

			List<RequestDiscountGsmTransaction> reqGsm = requestDiscountGsmTransactionRepo
					.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId()).stream()
					.collect(Collectors.collectingAndThen(Collectors.toMap(g -> g.getGsmFrom() + "-" + g.getGsmTo(), // unique
							// key
							g -> g, (g1, g2) -> g1, // keep the FIRST one
							LinkedHashMap::new), m -> new ArrayList<>(m.values())));

			List<String> gsmValues = new ArrayList<String>();
			for (RequestDiscountGsmTransaction gsmValue : reqGsm) {
				gsmValues.add(gsmValue.getGsmFrom() + "-" + gsmValue.getGsmTo());
			}

			if (detail.getDiscountTypeMaster().getDiscountTypeId() == 3) {
				List<RequestDiscountSlabTransaction> reqSlab = requestDiscountSlabTransactionRepo
						.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());

				List<String> slabValues = new ArrayList<String>();
				for (RequestDiscountSlabTransaction slabValue : reqSlab) {
					slabValues.add(slabValue.getSlabFrom() + "MT-"
							+ (slabValue.getSlabTo() == 1000 ? "& Above" : slabValue.getSlabTo() + "MT") + "-"
							+ slabValue.getRatePerMt());
				}
				detail.setSlabEntries(slabValues);
			}

			detail.setQuality(item);
			detail.setGsmRanges(gsmValues);
		}
		return details;
	}

	// --------------------------------For Discount
	// History----------------------------------------------------

	private String getModifiedBy(int userId) {
		if (userId == 0)
			return "";

		return userRepository.findById(userId).map(Users::getUserName).orElse("");
	}

	public List<RequestDiscountDetailTransactionDTO> getAllReqDiscountHistoryForDiscountApprovalByRequestDiscountId(
//			Long requestDiscountId
			RequestDiscountDetail reqDetail, RequestDiscountDetailTransaction reqDetailHist) {

		List<RequestDiscountDetailTransactionDTO> dtoList = new ArrayList<>();

		dtoList.addAll(compareHeaderToTransaction(reqDetailHist.getRequestDiscountHeaderTransaction(),
				reqDetail.getRequestDiscountHeader()));

		dtoList.addAll(compareDetailToTransaction(reqDetailHist, reqDetail));

		// ===== SORT BY DATE & TIME =====
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");

		dtoList.sort(Comparator.<RequestDiscountDetailTransactionDTO, LocalDate>comparing(
				RequestDiscountDetailTransactionDTO::getChangedOn).thenComparing(dto -> {
					if (dto.getChangedTime() == null)
						return LocalTime.MIN;
					return LocalTime.parse(dto.getChangedTime(), formatter);
				}).reversed());

		return dtoList;
	}

	private List<RequestDiscountDetailTransactionDTO> compareDetailToTransaction(
			RequestDiscountDetailTransaction oldTxn, RequestDiscountDetail currentDetail) {

		List<RequestDiscountDetailTransactionDTO> changes = new ArrayList<>();
		if (oldTxn == null && currentDetail == null)
			return changes;

		LocalDateTime changedOnTime = (oldTxn != null && oldTxn.getRequestDiscountHeaderTransaction() != null
				&& oldTxn.getRequestDiscountHeaderTransaction().getApprovedOn() != null)
						? oldTxn.getRequestDiscountHeaderTransaction().getApprovedOn()
						: LocalDateTime.now();
		String changedTime = changedOnTime.toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"));
		LocalDate changedOn = changedOnTime.toLocalDate();

		// Compare only required fields
		if (!Objects.equals(oldTxn.getDiscountBasisId(),
				currentDetail != null ? currentDetail.getDiscountBasisId() : null)) {
			changes.add(buildDTO("Discount Basis",
					oldTxn.getRequestDiscountBasis() != null ? oldTxn.getRequestDiscountBasis().getDiscountBasis()
							: null,
					currentDetail != null && currentDetail.getRequestDiscountBasis() != null
							? currentDetail.getRequestDiscountBasis().getDiscountBasis()
							: null,
					changedOn, changedTime, getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountTypeId(),
				currentDetail != null ? currentDetail.getDiscountTypeId() : null)) {
			changes.add(buildDTO("Discount Type",
					oldTxn.getDiscountTypeMaster() != null ? oldTxn.getDiscountTypeMaster().getDiscountType() : null,
					currentDetail != null && currentDetail.getDiscountTypeMaster() != null
							? currentDetail.getDiscountTypeMaster().getDiscountType()
							: null,
					changedOn, changedTime, getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountPercentage(),
				currentDetail != null ? currentDetail.getDiscountPercentage() : null)) {
			changes.add(buildDTO("Discount %", oldTxn.getDiscountPercentage(),
					currentDetail != null ? currentDetail.getDiscountPercentage() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getSpecificVolumeLimit(),
				currentDetail != null ? currentDetail.getSpecificVolumeLimit() : null)) {
			changes.add(buildDTO("Specific Volume Limit", oldTxn.getSpecificVolumeLimit(),
					currentDetail != null ? currentDetail.getSpecificVolumeLimit() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountMode(), currentDetail != null ? currentDetail.getDiscountMode() : null)) {
			changes.add(buildDTO("Discount Mode", oldTxn.getDiscountMode(),
					currentDetail != null ? currentDetail.getDiscountMode() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountPerMt(),
				currentDetail != null ? currentDetail.getDiscountPerMt() : null)) {
			changes.add(buildDTO("Discount Per MT", oldTxn.getDiscountPerMt(),
					currentDetail != null ? currentDetail.getDiscountPerMt() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getMinimumMonthlyQty(),
				currentDetail != null ? currentDetail.getMinimumMonthlyQty() : null)) {
			changes.add(buildDTO("Minimum Monthly Qty", oldTxn.getMinimumMonthlyQty(),
					currentDetail != null ? currentDetail.getMinimumMonthlyQty() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getSlabType(), currentDetail != null ? currentDetail.getSlabType() : null)) {
			changes.add(buildDTO("Slab Type", oldTxn.getSlabType(),
					currentDetail != null ? currentDetail.getSlabType() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getNextReviewDate(),
				currentDetail != null ? currentDetail.getNextReviewDate() : null)) {
			changes.add(buildDTO("Next Review Date", oldTxn.getNextReviewDate(),
					currentDetail != null ? currentDetail.getNextReviewDate() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getRemarks(), currentDetail != null ? currentDetail.getRemarks() : null)) {
			changes.add(
					buildDTO("Remarks", oldTxn.getRemarks(), currentDetail != null ? currentDetail.getRemarks() : null,
							changedOn, changedTime, getModifiedBy(currentDetail.getUpdatedBy())));
		}

		// Handle GSM, Products, Slabs separately as lists
		if (!Objects.equals(oldTxn.getGsmRanges(), currentDetail != null ? currentDetail.getGsmRanges() : null)) {
			Object oldValue = oldTxn.getIncludesAllGsm() != null && oldTxn.getIncludesAllGsm().equalsIgnoreCase("Yes")
					? "All GSM"
					: oldTxn.getGsmRanges();
			Object newValue = currentDetail != null && "Yes".equalsIgnoreCase(currentDetail.getIncludesAllGsm())
					? "All GSM"
					: (currentDetail != null ? currentDetail.getGsmRanges() : null);

			changes.add(buildDTO("GSM Ranges", oldValue, newValue, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		// Handle Products separately
		if (!Objects.equals(oldTxn.getQuality(), currentDetail != null ? currentDetail.getQuality() : null)) {
			Object oldValue = oldTxn.getIncludesAllProducts() != null
					&& oldTxn.getIncludesAllProducts().equalsIgnoreCase("Yes") ? "All Products" : oldTxn.getQuality();
			Object newValue = currentDetail != null && "Yes".equalsIgnoreCase(currentDetail.getIncludesAllProducts())
					? "All Products"
					: (currentDetail != null ? currentDetail.getQuality() : null);

			changes.add(buildDTO("Quality", oldValue, newValue, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getSlabEntries(), currentDetail != null ? currentDetail.getSlabEntries() : null)) {
			changes.add(buildDTO("Slab Entries", oldTxn.getSlabEntries(),
					currentDetail != null ? currentDetail.getSlabEntries() : null, changedOn, changedTime,
					getModifiedBy(currentDetail.getUpdatedBy())));
		}

		return changes;
	}

	private RequestDiscountDetailTransactionDTO buildDTO(String field, Object oldValue, Object newValue,
			LocalDate changedOn, String changedTime, String modifiedBy) {
		RequestDiscountDetailTransactionDTO dto = new RequestDiscountDetailTransactionDTO();
		dto.setField(field);
		dto.setOldValue(oldValue);
		dto.setNewValue(newValue);
		dto.setChangedOn(changedOn);
		dto.setChangedTime(changedTime);
		dto.setModifiedBy(modifiedBy);
		return dto;
	}

	private List<RequestDiscountDetailTransactionDTO> compareHeaderToTransaction(
			RequestDiscountHeaderTransaction oldTxn, RequestDiscountHeader currentHeader) {

		List<RequestDiscountDetailTransactionDTO> changes = new ArrayList<>();
		if (oldTxn == null && currentHeader == null)
			return changes;

		LocalDateTime changedOnTime = (oldTxn != null && oldTxn.getApprovedOn() != null) ? oldTxn.getApprovedOn()
				: LocalDateTime.now();
		String changedTime = changedOnTime.toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"));
		LocalDate changedOn = changedOnTime.toLocalDate();

		// Compare selected fields only
		if (!Objects.equals(oldTxn.getCustomer(), currentHeader != null ? currentHeader.getCustomer() : null)) {
			changes.add(
					buildDTO("Customer", oldTxn.getCustomers() != null ? oldTxn.getCustomers().getCustomerName() : null,
							currentHeader != null && currentHeader.getCustomers() != null
									? currentHeader.getCustomers().getCustomerName()
									: null,
							changedOn, changedTime, getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDealerDirectCustomer(),
				currentHeader != null ? currentHeader.getDealerDirectCustomer() : null)) {
			changes.add(buildDTO("Dealer", oldTxn.getDealers() != null ? oldTxn.getDealers().getCustomerName() : null,
					currentHeader != null && currentHeader.getDealers() != null
							? currentHeader.getDealers().getCustomerName()
							: null,
					changedOn, changedTime, getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getProductCategoryId(),
				currentHeader != null ? currentHeader.getProductCategoryId() : null)) {
			changes.add(buildDTO("Product Category",
					oldTxn.getProductGroupMaster() != null ? oldTxn.getProductGroupMaster().getGroupName() : null,
					currentHeader != null && currentHeader.getProductGroupMaster() != null
							? currentHeader.getProductGroupMaster().getGroupName()
							: null,
					changedOn, changedTime, getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountName(), currentHeader != null ? currentHeader.getDiscountName() : null)) {
			changes.add(buildDTO("Discount Name", oldTxn.getDiscountName(),
					currentHeader != null ? currentHeader.getDiscountName() : null, changedOn, changedTime,
					getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountName1(),
				currentHeader != null ? currentHeader.getDiscountName1() : null)) {
			changes.add(buildDTO("Discount Name1", oldTxn.getDiscountName1(),
					currentHeader != null ? currentHeader.getDiscountName1() : null, changedOn, changedTime,
					getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountType(), currentHeader != null ? currentHeader.getDiscountType() : null)) {
			changes.add(buildDTO("Discount Type", oldTxn.getDiscountType(),
					currentHeader != null ? currentHeader.getDiscountType() : null, changedOn, changedTime,
					getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDispatchLocationGroupId(),
				currentHeader != null ? currentHeader.getDispatchLocationGroupId() : null)) {
			changes.add(buildDTO("Dispatch Location",
					oldTxn.getDispatchLocationGroupMaster() != null
							? oldTxn.getDispatchLocationGroupMaster().getGroupName()
							: "",
					(currentHeader != null && currentHeader.getDispatchLocationGroupMaster() != null)
							? currentHeader.getDispatchLocationGroupMaster().getGroupName()
							: null,
					changedOn, changedTime, getModifiedBy(currentHeader.getUpdatedBy())));
		}
		if (!Objects.equals(oldTxn.getApplicableFromDate(),
				currentHeader != null ? currentHeader.getApplicableFromDate() : null)) {
			changes.add(buildDTO("Applicable From Date", oldTxn.getApplicableFromDate(),
					currentHeader != null ? currentHeader.getApplicableFromDate() : null, changedOn, changedTime,
					getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getApplicableToDate(),
				currentHeader != null ? currentHeader.getApplicableToDate() : null)) {
			changes.add(buildDTO("Applicable To Date", oldTxn.getApplicableToDate(),
					currentHeader != null ? currentHeader.getApplicableToDate() : null, changedOn, changedTime,
					getModifiedBy(currentHeader.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getReasonForTheDiscount(),
				currentHeader != null ? currentHeader.getReasonForTheDiscount() : null)) {
			changes.add(buildDTO("Reason For Discount", oldTxn.getReasonForTheDiscount(),
					currentHeader != null ? currentHeader.getReasonForTheDiscount() : null, changedOn, changedTime,
					getModifiedBy(currentHeader.getUpdatedBy())));
		}

		return changes;
	}

	public List<RequestDiscountDetailTransactionDTO> getAllReqDiscountHistoryForDiscountApprovalByRequestDiscountId(
			Long requestDiscountId) {

		List<RequestDiscountDetailTransactionDTO> dtoList = new ArrayList<>();

		// ===== Get Current Detail and History List =====
		List<RequestDiscountDetail> reqDetail = requestDiscountDetailRepo.findByRequestDiscountId(requestDiscountId);
		List<RequestDiscountDetailTransaction> historyList = requestDiscountDetailTransactionRepo
				.findByRequestDiscountHeaderTransaction_RequestDiscountId(requestDiscountId);

		if (reqDetail == null || reqDetail.isEmpty() || historyList == null || historyList.isEmpty()) {
			return dtoList; // No current detail found
		}

		if (reqDetail.size() > 0) {
			for (RequestDiscountDetail detail : reqDetail) {

				List<RequestDiscountProduct> reqproduct = requestDiscountProductRepo
						.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

				List<LoadOptionsDto> item = new ArrayList<LoadOptionsDto>();
				for (RequestDiscountProduct product : reqproduct) {
					LoadOptionsDto dto = new LoadOptionsDto();
					dto.setValue(product.getProductId());
					dto.setLabel(product.getProductMaster().getQuality());
					item.add(dto);
				}

				List<RequestDiscountGsm> reqGsm = requestDiscountGsmRepo
						.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

				List<String> gsmValues = reqGsm.stream().map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct()
						.collect(Collectors.toList());

				if (detail.getDiscountTypeMaster().getDiscountTypeId() == 3) {
					List<RequestDiscountSlab> reqSlab = requestDiscountSlabRepo
							.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

					List<String> slabValues = new ArrayList<String>();
					for (RequestDiscountSlab slabValue : reqSlab) {
						slabValues.add(slabValue.getSlabFrom() + "MT-"
								+ (slabValue.getSlabTo() == 1000 ? "& Above" : slabValue.getSlabTo() + "MT") + "-"
								+ slabValue.getRatePerMt());
					}
					detail.setSlabEntries(slabValues);
				}

				detail.setQuality(item);
				detail.setGsmRanges(gsmValues);
			}
		}

		if (historyList.size() > 0) {
			for (RequestDiscountDetailTransaction detail : historyList) {

				List<RequestDiscountProductTransaction> reqproduct = requestDiscountProductTransactionRepo
						.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());

				List<LoadOptionsDto> item = new ArrayList<LoadOptionsDto>();
				for (RequestDiscountProductTransaction product : reqproduct) {
					LoadOptionsDto dto = new LoadOptionsDto();
					dto.setValue(product.getProductId());
					dto.setLabel(product.getProductMaster().getQuality());
					item.add(dto);
				}

				List<RequestDiscountGsmTransaction> reqGsm = requestDiscountGsmTransactionRepo
						.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());

				List<String> gsmValues = reqGsm.stream().map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct()
						.collect(Collectors.toList());

				if (detail.getDiscountTypeMaster().getDiscountTypeId() == 3) {
					List<RequestDiscountSlabTransaction> reqSlab = requestDiscountSlabTransactionRepo
							.findByRequestDiscountDetailTransactionId(detail.getRequestDiscountDetailTransactionId());

					List<String> slabValues = new ArrayList<String>();
					for (RequestDiscountSlabTransaction slabValue : reqSlab) {
						slabValues.add(slabValue.getSlabFrom() + "MT-"
								+ (slabValue.getSlabTo() == 1000 ? "& Above" : slabValue.getSlabTo() + "MT") + "-"
								+ slabValue.getRatePerMt());
					}
					detail.setSlabEntries(slabValues);
				}

				detail.setQuality(item);
				detail.setGsmRanges(gsmValues);
			}
		}

		// Sort histories in ascending order (oldest ? newest)
		historyList.sort(Comparator.comparing(RequestDiscountDetailTransaction::getCreatedOn));

		if (historyList.size() == 1) {
			// ? Only one history  compare with current detail
			RequestDiscountDetailTransaction hist = historyList.get(0);

			dtoList.addAll(compareHeaderToTransaction(hist.getRequestDiscountHeaderTransaction(),
					reqDetail.get(0).getRequestDiscountHeader()));

			dtoList.addAll(compareDetailToTransaction(hist, reqDetail.get(0)));

		} else {
			// ? More than one history
			for (int i = 1; i < historyList.size(); i++) {
				RequestDiscountDetailTransaction prev = historyList.get(i - 1);
				RequestDiscountDetailTransaction curr = historyList.get(i);

				// Compare header changes between two history records (if available)
				if (prev.getRequestDiscountHeaderTransaction() != null
						&& curr.getRequestDiscountHeaderTransaction() != null) {

					dtoList.addAll(compareHeaderTransactionToTransaction(prev.getRequestDiscountHeaderTransaction(),
							curr.getRequestDiscountHeaderTransaction()));
				}

				// Compare detail changes between two history records
				dtoList.addAll(compareDetailTransactionToTransaction(prev, curr));
			}

			// ? Finally, compare latest history with the current detail
			RequestDiscountDetailTransaction latestHistory = historyList.get(historyList.size() - 1);

			dtoList.addAll(compareHeaderToTransaction(latestHistory.getRequestDiscountHeaderTransaction(),
					reqDetail.get(0).getRequestDiscountHeader()));

			dtoList.addAll(compareDetailToTransaction(latestHistory, reqDetail.get(0)));
		}

		// ===== SORT BY DATE & TIME =====
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");

		dtoList.sort(Comparator.<RequestDiscountDetailTransactionDTO, LocalDate>comparing(
				RequestDiscountDetailTransactionDTO::getChangedOn).thenComparing(dto -> {
					if (dto.getChangedTime() == null)
						return LocalTime.MIN;
					return LocalTime.parse(dto.getChangedTime(), formatter);
				}).reversed());

		return dtoList;
	}

	private List<RequestDiscountDetailTransactionDTO> compareDetailTransactionToTransaction(
			RequestDiscountDetailTransaction oldTxn, RequestDiscountDetailTransaction newTxn) {

		List<RequestDiscountDetailTransactionDTO> changes = new ArrayList<>();
		if (oldTxn == null && newTxn == null)
			return changes;

		LocalDateTime changedOnTime = (oldTxn != null && oldTxn.getRequestDiscountHeaderTransaction() != null
				&& oldTxn.getRequestDiscountHeaderTransaction().getApprovedOn() != null)
						? oldTxn.getRequestDiscountHeaderTransaction().getApprovedOn()
						: LocalDateTime.now();
		String changedTime = changedOnTime.toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"));
		LocalDate changedOn = changedOnTime.toLocalDate();

		// === Compare Detail Fields ===
		if (!Objects.equals(oldTxn.getDiscountBasisId(), newTxn.getDiscountBasisId())) {
			changes.add(buildDTO("Discount Basis",
					oldTxn.getRequestDiscountBasis() != null ? oldTxn.getRequestDiscountBasis().getDiscountBasis()
							: null,
					newTxn.getRequestDiscountBasis() != null ? newTxn.getRequestDiscountBasis().getDiscountBasis()
							: null,
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountTypeId(), newTxn.getDiscountTypeId())) {
			changes.add(buildDTO("Discount Type",
					oldTxn.getDiscountTypeMaster() != null ? oldTxn.getDiscountTypeMaster().getDiscountType() : null,
					newTxn.getDiscountTypeMaster() != null ? newTxn.getDiscountTypeMaster().getDiscountType() : null,
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountPercentage(), newTxn.getDiscountPercentage())) {
			changes.add(buildDTO("Discount %", oldTxn.getDiscountPercentage(), newTxn.getDiscountPercentage(),
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getSpecificVolumeLimit(), newTxn.getSpecificVolumeLimit())) {
			changes.add(buildDTO("Specific Volume Limit", oldTxn.getSpecificVolumeLimit(),
					newTxn.getSpecificVolumeLimit(), changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountMode(), newTxn.getDiscountMode())) {
			changes.add(buildDTO("Discount Mode", oldTxn.getDiscountMode(), newTxn.getDiscountMode(), changedOn,
					changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountPerMt(), newTxn.getDiscountPerMt())) {
			changes.add(buildDTO("Discount Per MT", oldTxn.getDiscountPerMt(), newTxn.getDiscountPerMt(), changedOn,
					changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getMinimumMonthlyQty(), newTxn.getMinimumMonthlyQty())) {
			changes.add(buildDTO("Minimum Monthly Qty", oldTxn.getMinimumMonthlyQty(), newTxn.getMinimumMonthlyQty(),
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getSlabType(), newTxn.getSlabType())) {
			changes.add(buildDTO("Slab Type", oldTxn.getSlabType(), newTxn.getSlabType(), changedOn, changedTime,
					getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getNextReviewDate(), newTxn.getNextReviewDate())) {
			changes.add(buildDTO("Next Review Date", oldTxn.getNextReviewDate(), newTxn.getNextReviewDate(), changedOn,
					changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getRemarks(), newTxn.getRemarks())) {
			changes.add(buildDTO("Remarks", oldTxn.getRemarks(), newTxn.getRemarks(), changedOn, changedTime,
					getModifiedBy(newTxn.getUpdatedBy())));
		}

		// === GSM Comparison ===
		if (!Objects.equals(oldTxn.getGsmRanges(), newTxn.getGsmRanges())
				|| !Objects.equals(oldTxn.getIncludesAllGsm(), newTxn.getIncludesAllGsm())) {

			Object oldValue = "Yes".equalsIgnoreCase(oldTxn.getIncludesAllGsm()) ? "All GSM" : oldTxn.getGsmRanges();
			Object newValue = "Yes".equalsIgnoreCase(newTxn.getIncludesAllGsm()) ? "All GSM" : newTxn.getGsmRanges();

			changes.add(buildDTO("GSM Ranges", oldValue, newValue, changedOn, changedTime,
					getModifiedBy(newTxn.getUpdatedBy())));
		}

		// === Product Comparison ===
		if (!Objects.equals(oldTxn.getQuality(), newTxn.getQuality())
				|| !Objects.equals(oldTxn.getIncludesAllProducts(), newTxn.getIncludesAllProducts())) {

			Object oldValue = "Yes".equalsIgnoreCase(oldTxn.getIncludesAllProducts()) ? "All Products"
					: oldTxn.getQuality();
			Object newValue = "Yes".equalsIgnoreCase(newTxn.getIncludesAllProducts()) ? "All Products"
					: newTxn.getQuality();

			changes.add(buildDTO("Quality", oldValue, newValue, changedOn, changedTime,
					getModifiedBy(newTxn.getUpdatedBy())));
		}

		// === Slab Entries ===
		if (!Objects.equals(oldTxn.getSlabEntries(), newTxn.getSlabEntries())) {
			changes.add(buildDTO("Slab Entries", oldTxn.getSlabEntries(), newTxn.getSlabEntries(), changedOn,
					changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		return changes;
	}

	private List<RequestDiscountDetailTransactionDTO> compareHeaderTransactionToTransaction(
			RequestDiscountHeaderTransaction oldTxn, RequestDiscountHeaderTransaction newTxn) {

		List<RequestDiscountDetailTransactionDTO> changes = new ArrayList<>();
		if (oldTxn == null && newTxn == null)
			return changes;

		LocalDateTime changedOnTime = (oldTxn != null && oldTxn.getApprovedOn() != null) ? oldTxn.getApprovedOn()
				: LocalDateTime.now();
		String changedTime = changedOnTime.toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"));
		LocalDate changedOn = changedOnTime.toLocalDate();

		// Compare Header fields between two transactions
		if (!Objects.equals(oldTxn.getCustomer(), newTxn.getCustomer())) {
			changes.add(
					buildDTO("Customer", oldTxn.getCustomers() != null ? oldTxn.getCustomers().getCustomerName() : null,
							newTxn.getCustomers() != null ? newTxn.getCustomers().getCustomerName() : null, changedOn,
							changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDealerDirectCustomer(), newTxn.getDealerDirectCustomer())) {
			changes.add(buildDTO("Dealer", oldTxn.getDealers() != null ? oldTxn.getDealers().getCustomerName() : null,
					newTxn.getDealers() != null ? newTxn.getDealers().getCustomerName() : null, changedOn, changedTime,
					getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getProductCategoryId(), newTxn.getProductCategoryId())) {
			changes.add(buildDTO("Product Category",
					oldTxn.getProductGroupMaster() != null ? oldTxn.getProductGroupMaster().getGroupName() : null,
					newTxn.getProductGroupMaster() != null ? newTxn.getProductGroupMaster().getGroupName() : null,
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountName(), newTxn.getDiscountName())) {
			changes.add(buildDTO("Discount Name", oldTxn.getDiscountName(), newTxn.getDiscountName(), changedOn,
					changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountName1(), newTxn.getDiscountName1())) {
			changes.add(buildDTO("Discount Name1", oldTxn.getDiscountName1(), newTxn.getDiscountName1(), changedOn,
					changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDiscountType(), newTxn.getDiscountType())) {
			changes.add(buildDTO("Discount Type", oldTxn.getDiscountType(), newTxn.getDiscountType(), changedOn,
					changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getDispatchLocationGroupId(), newTxn.getDispatchLocationGroupId())) {
			changes.add(buildDTO("Dispatch Location",
					oldTxn.getDispatchLocationGroupMaster() != null
							? oldTxn.getDispatchLocationGroupMaster().getGroupName()
							: null,
					newTxn.getDispatchLocationGroupMaster() != null
							? newTxn.getDispatchLocationGroupMaster().getGroupName()
							: null,
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getApplicableFromDate(), newTxn.getApplicableFromDate())) {
			changes.add(buildDTO("Applicable From Date", oldTxn.getApplicableFromDate(), newTxn.getApplicableFromDate(),
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getApplicableToDate(), newTxn.getApplicableToDate())) {
			changes.add(buildDTO("Applicable To Date", oldTxn.getApplicableToDate(), newTxn.getApplicableToDate(),
					changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		if (!Objects.equals(oldTxn.getReasonForTheDiscount(), newTxn.getReasonForTheDiscount())) {
			changes.add(buildDTO("Reason For Discount", oldTxn.getReasonForTheDiscount(),
					newTxn.getReasonForTheDiscount(), changedOn, changedTime, getModifiedBy(newTxn.getUpdatedBy())));
		}

		return changes;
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

	public StreamingResponseBody writeExcel(RequestDiscountHeader reqHdr) {
		List<RequestDiscountHeader> reqHdrs = new ArrayList<RequestDiscountHeader>();
		if (reqHdr.getFromDate() != null) {
			reqHdrs = SearchDynamically(reqHdr, true);
		} else {
			reqHdrs = requestDiscountHdrRepo.findByRequestDiscountStatusIdAndRequestDiscountApprovalStatusIdNot(10l,
					40l);
		}
		Workbook book = new XSSFWorkbook();
		CellStyle headerStyle1 = createHeaderStyle(book);
		CellStyle wrapStyle = book.createCellStyle();
		wrapStyle.setWrapText(true);

		CreationHelper creationHelper = book.getCreationHelper();
		// Date only
		CellStyle dateCellStyle = book.createCellStyle();
		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));

		// Date + Time (12-hour format)
		CellStyle dateTimeCellStyle = book.createCellStyle();
		dateTimeCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy hh:mm AM/PM"));

		Sheet sheet = book.createSheet("Discount List");
		String[] headers = { "Form No", "Delaer's Name", "Customer's Name", "Product Category", "Discount Name",
				"Request Date", "App. From Date", "App. To Date", "Reason", "Approval Status", "Disc. Status",
				"Approved By", "Approved On", "Published By", "Published On", "Acknowledged By", "Acknowledged On",
				"Disc. Type", "Disc. Basis", "Disc. Mode", "Disc. Per MT", "Disc. %", "Min. Monthly Qty",
				"Specific Vol. Limit", "Slab Type", "Products", "Gsm Ranges", "Slab Entries", "Next Review Date",
				"Remarks", "Discount Type", "Dispatch Location" };
		int rowNum = 0;
		Row rowHeader = sheet.createRow(rowNum++);
		for (int i = 0; i < headers.length; i++) {
			Cell cell = rowHeader.createCell(i);
			cell.setCellValue(headers[i]);
			cell.setCellStyle(headerStyle1);
			sheet.autoSizeColumn(i);
		}

		try {
			if (reqHdrs.size() > 0) {
				List<Long> reqHdrIds = reqHdrs.stream().map(item -> item.getRequestDiscountId())
						.collect(Collectors.toList());
				List<RequestDiscountDetail> reqDetails = requestDiscountDetailRepo.findByRequestDiscountIdIn(reqHdrIds);

				for (RequestDiscountDetail det : reqDetails) {
					Row row = sheet.createRow(rowNum++);
					setCellValue(row, 0, det.getRequestDiscountHeader().getFormNo());
					setCellValue(row, 1, det.getRequestDiscountHeader().getDealers().getCustomerName());
					setCellValue(row, 2, det.getRequestDiscountHeader().getCustomers().getCustomerName());
					setCellValue(row, 3, det.getRequestDiscountHeader().getProductGroupMaster().getGroupName());
					setCellValue(row, 4,
							"Others".equalsIgnoreCase(det.getRequestDiscountHeader().getDiscountName())
									? det.getRequestDiscountHeader().getDiscountName1()
									: det.getRequestDiscountHeader().getDiscountName());
					setCellValueForDate(row, 5, det.getRequestDiscountHeader().getRequestDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValueForDate(row, 6, det.getRequestDiscountHeader().getApplicableFromDate(), dateCellStyle,
							dateTimeCellStyle);
					setCellValueForDate(row, 7, det.getRequestDiscountHeader().getApplicableToDate(), dateCellStyle,
							dateTimeCellStyle);

					if (det.getRequestDiscountHeader() != null
							&& det.getRequestDiscountHeader().getReasonForTheDiscount() != null) {
						if (det.getRequestDiscountHeader().getReasonForTheDiscount().length() > 30) {
							String reasonForTheDiscount = wrapTextByWords(
									det.getRequestDiscountHeader().getReasonForTheDiscount(), 30);
							Cell remarksCell = row.createCell(8);
							remarksCell.setCellValue(reasonForTheDiscount);
							remarksCell.setCellStyle(wrapStyle);
						} else {
							setCellValue(row, 8, det.getRequestDiscountHeader().getReasonForTheDiscount());
						}
					}

					setCellValue(row, 9,
							det.getRequestDiscountHeader().getRequestDiscountApprovalStatus().getStatusName());
					setCellValue(row, 10, det.getRequestDiscountHeader().getRequestDiscountStatus().getStatusName());
					setCellValue(row, 11, det.getRequestDiscountHeader().getApprovedBy());
					setCellValueForDate(row, 12, det.getRequestDiscountHeader().getApprovedOn(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 13, det.getRequestDiscountHeader().getPublishedBy());
					setCellValueForDate(row, 14, det.getRequestDiscountHeader().getPublishedOn(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 15, det.getRequestDiscountHeader().getAcknowledgedBy());
					setCellValueForDate(row, 16, det.getRequestDiscountHeader().getAcknowledgedOn(), dateCellStyle,
							dateTimeCellStyle);
					setCellValue(row, 17, det.getDiscountTypeMaster().getDiscountType());
					setCellValue(row, 18, det.getRequestDiscountBasis().getDiscountBasis());
					setCellValue(row, 19, det.getDiscountMode());
					setCellValueForNumber(row, 20, det.getDiscountPerMt());
					setCellValueForNumber(row, 21, det.getDiscountPercentage());
					setCellValueForNumber(row, 22, det.getMinimumMonthlyQty());
					setCellValueForNumber(row, 23, det.getSpecificVolumeLimit());
					setCellValue(row, 24, det.getSlabType());

					String products = "";
					if (det.getIncludesAllProducts().equalsIgnoreCase("Yes")) {
						products = "All Products";
					} else {
						products = requestDiscountProductRepo
								.findByRequestDiscountDetailId(det.getRequestDiscountDetailId()).stream()
								.map(item -> item.getProductMaster().getQuality()).filter(Objects::nonNull)
								.collect(Collectors.joining(", "));
					}
					setCellValue(row, 25, products);

					String gsmRanges = "";
					if (det.getIncludesAllGsm().equalsIgnoreCase("Yes")) {
						gsmRanges = "All Ranges";
					} else {
						gsmRanges = requestDiscountGsmRepo
								.findByRequestDiscountDetailId(det.getRequestDiscountDetailId()).stream()
								.map(item -> item.getGsmFrom() + "-" + item.getGsmTo()).filter(Objects::nonNull)
								.collect(Collectors.toCollection(LinkedHashSet::new)) // removes duplicates + kee //
																						// order
								.stream().collect(Collectors.joining(", "));

					}

					setCellValue(row, 26, gsmRanges);

					String slab = "";
					if (det.getDiscountTypeId() == 3) {
						slab = requestDiscountSlabRepo.findByRequestDiscountDetailId(det.getRequestDiscountDetailId())
								.stream().map(item -> {
									String slabFrom = item.getSlabFrom() + "MT";
									String slabTo = (item.getSlabTo() == 10000) ? "& Above" : item.getSlabTo() + "MT";
									double rate = item.getRatePerMt();
									return slabFrom + "-" + slabTo + "-" + rate; // no MT
								}).filter(Objects::nonNull).collect(Collectors.joining(", "));
					}

					setCellValue(row, 27, slab);

					setCellValueForDate(row, 28, det.getNextReviewDate(), dateCellStyle, dateTimeCellStyle);
					String remarks = wrapTextByWords(det.getRemarks(), 30);
					Cell remarksCell = row.createCell(29);
					setCellValue(row, 30, det.getRequestDiscountHeader().getDiscountType());
					setCellValue(row, 31,
							det.getRequestDiscountHeader().getDispatchLocationGroupMaster().getGroupName());
					remarksCell.setCellValue(remarks);
					remarksCell.setCellStyle(wrapStyle);
				}

				for (int i = 0; i < headers.length; i++) {
					sheet.autoSizeColumn(i);
				}
			}
		} catch (

		Exception e) {
			e.printStackTrace();
		}
		return outputStream -> {
			try {
				book.write(outputStream);
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				book.close();
			}
		};
	}

	private String wrapTextByWords(String text, int maxLineLength) {
		if (text == null || text.isEmpty())
			return "";

		String[] words = text.split("\\s+"); // split by space
		StringBuilder result = new StringBuilder();
		StringBuilder line = new StringBuilder();

		for (String word : words) {
			// if adding the next word exceeds line limit, break line
			if (line.length() + word.length() + 1 > maxLineLength) {
				result.append(line.toString().trim()).append("\n");
				line = new StringBuilder();
			}
			line.append(word).append(" ");
		}

		// append any remaining words
		if (line.length() > 0) {
			result.append(line.toString().trim());
		}

		return result.toString();
	}

	public List<RequestDiscountDetail> getDiscountByCustomers(RequestDiscountHeader hdr) {
		List<Long> hdrIds = SearchDynamically(hdr, true).stream().map(item -> item.getRequestDiscountId())
				.collect(Collectors.toList());

		List<RequestDiscountDetail> details = requestDiscountDetailRepo.findByRequestDiscountIdInAndDiscountMode(hdrIds,
				"Invoice");

		for (RequestDiscountDetail detail : details) {

			List<RequestDiscountProduct> reqproduct = requestDiscountProductRepo
					.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

			List<LoadOptionsDto> item = new ArrayList<LoadOptionsDto>();
			for (RequestDiscountProduct product : reqproduct) {
				LoadOptionsDto dto = new LoadOptionsDto();
				dto.setValue(product.getProductId());
				dto.setLabel(product.getProductMaster().getQuality());
				item.add(dto);
			}

			List<RequestDiscountGsm> reqGsm = requestDiscountGsmRepo
					.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

			List<String> gsmValues = reqGsm.stream().map(g -> g.getGsmFrom() + "-" + g.getGsmTo()).distinct()
					.collect(Collectors.toList());

			if (detail.getDiscountTypeMaster().getDiscountTypeId() == 3) {
				List<RequestDiscountSlab> reqSlab = requestDiscountSlabRepo
						.findByRequestDiscountDetailId(detail.getRequestDiscountDetailId());

				List<String> slabValues = new ArrayList<String>();
				for (RequestDiscountSlab slabValue : reqSlab) {
					slabValues.add(slabValue.getSlabFrom() + "MT-"
							+ (slabValue.getSlabTo() == 1000 ? "& Above" : slabValue.getSlabTo() + "MT") + "-"
							+ slabValue.getRatePerMt());
				}
				detail.setSlabEntries(slabValues);
			}

			detail.setQuality(item);
			detail.setGsmRanges(gsmValues);
		}
		return details;
	}

	public String cancelDiscount(RequestDiscountHeader hdr) {

		String userName = SecurityUtils.getCurrentUser().getUsername();
		RequestDiscountHeader header = requestDiscountHdrRepo.findById(hdr.getRequestDiscountId())
				.orElseThrow(() -> new RuntimeException("Request Discount Not Found"));
		header.setCancelledBy(userName);
		header.setCancelledOn(LocalDateTime.now());
		header.setCancelRemarks(hdr.getCancelRemarks());
		header.setRequestDiscountApprovalStatusId(45L);
		requestDiscountHdrRepo.save(header);
		return "Discount Cancelled Successfully";
	}

}