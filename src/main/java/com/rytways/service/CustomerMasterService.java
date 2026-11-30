package com.rytways.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.ClientUsers;
import com.rytways.model.CustomerCodeGenerator;
import com.rytways.model.CustomerDeliveryAddress;
import com.rytways.model.CustomerMaster;
import com.rytways.model.CustomerPriceAck;
import com.rytways.model.CustomerTransaction;
import com.rytways.model.DealerContactInfo;
import com.rytways.model.KycDocumentList;
import com.rytways.model.OtpVerification;
import com.rytways.model.PriceListMapping;
import com.rytways.model.PriceListNameMaster;
import com.rytways.model.ProductGroupMaster;
import com.rytways.model.SalesExeCustMapping;
import com.rytways.model.Users;
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CustomerCodeGeneratorRepo;
import com.rytways.repository.CustomerDeliveryAddressRepo;
import com.rytways.repository.CustomerPriceAckRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.CustomerTransactionRepo;
import com.rytways.repository.DealerContactInfoRepo;
import com.rytways.repository.KycDocumentListRepo;
import com.rytways.repository.OtpVerificationRepository;
import com.rytways.repository.PriceListMappingRepo;
import com.rytways.repository.PriceListMastersRepo;
import com.rytways.repository.PriceListNameRepo;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.SalesExeCustMappingRepo;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.CustomerSpecification;
import com.rytways.specifications.PriceListNameSpecification;

@Component
@Service
@Transactional
public class CustomerMasterService {
	private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
	private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private JavaMailSender mailSender;
	@Autowired
	private CustomerRepository custMasterRepo;

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private OtpVerificationRepository otpRepo;
	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private CustomerTransactionRepo customerTransactionRepo;

	@Autowired
	private DealerContactInfoRepo dealerContactInfoRepo;

	@Autowired
	private CustomerDeliveryAddressRepo customerDeliveryAddressRepo;

	@Autowired
	private CustomerCodeGeneratorRepo customerCodeGeneratorRepo;

	@Autowired
	private KycDocumentListRepo kycDocumentListRepo;

	@Autowired
	private SalesExeCustMappingRepo salesExeCustMappingRepo;

	@Autowired
	private CustomerPriceAckRepo customerPriceAckRepo;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	@Autowired
	private PriceListMappingRepo priceListMappingRepo;

	@Autowired
	private PriceListNameRepo priceListNameRepo;

	@Autowired
	private PriceListMastersRepo priceListMastersRepo;

	/*
	 * public CustomerMaster saveCustDetails(CustomerMaster customer) {
	 * CustomerMaster savedCustomer = custMasterRepo.save(customer); if
	 * (savedCustomer.getCustomerType().equals("Dealer") ||
	 * savedCustomer.getCustomerType().equals("Direct Customer")) {
	 * savedCustomer.setDealerId(savedCustomer.getId()); savedCustomer =
	 * custMasterRepo.save(savedCustomer); // Update customer with dealerId } return
	 * savedCustomer; }
	 */
//	public CustomerMaster saveCustDetail(CustomerMaster customer) {
//        CustomerMaster savedCustomer = custMasterRepo.save(customer);
//        if (savedCustomer.getCustomerType().equals("Dealer") || savedCustomer.getCustomerType().equals("Direct Customer")) {
//            savedCustomer.setDealerId(savedCustomer.getId());
//            savedCustomer = custMasterRepo.save(savedCustomer); // Update customer with dealerId
//        }
//        return savedCustomer;
//    }
	public CustomerMaster saveCustDetail(CustomerMaster customer) {

//		if (customer.getCustomerType().equals("Dealer")
//		|| customer.getCustomerType().equals("Direct Customer")) {
//	Optional<Users> userDataOpt = userRepository.findByUserName(customer.getEmailId().trim());
//	if(userDataOpt.isPresent()) {
//		throw new IllegalArgumentException("Emaild Id already Exist");
//	}
//}

		Optional<CustomerMaster> custOpt = custMasterRepo.findById(customer.getId());
		if (custOpt.isPresent()) {
			CustomerMaster cust = custOpt.get();
			CustomerTransaction trns = new CustomerTransaction();
			trns.setId(cust.getId());
			trns.setUpdatedBy(cust.getUpdatedBy());
			trns.setCreatedBy(cust.getCreatedBy());
			trns.setUpdatedOn(cust.getUpdatedOn());
			trns.setCreatedOn(cust.getCreatedOn());
			trns.setContactPerson(cust.getContactPerson());
			trns.setCountry(cust.getCountry());
			trns.setCustStatus(cust.getCustStatus());
			trns.setCustomerAddress(cust.getCustomerAddress());
			trns.setCustomerCategory(cust.getCustomerCategory());
			trns.setCustomerCode(cust.getCustomerCode());
			trns.setCustomerGst(cust.getCustomerGst());
			trns.setCustomerName(cust.getCustomerName());
			trns.setCustomerSegment(cust.getCustomerSegment());
			trns.setCustomerType(cust.getCustomerType());
			trns.setDealerId(cust.getDealerId());
			trns.setEmailId(cust.getEmailId());
			trns.setIncoTerms(cust.getIncoTerms());
			trns.setActive(cust.isActive());
			trns.setLedgerName(cust.getLedgerName());
			trns.setMobileNo(cust.getMobileNo());
			trns.setPan(cust.getPan());
			trns.setPaymentTerms(cust.getPaymentTerms());
			trns.setRegion(cust.getRegion());
			trns.setOtpVerified(cust.getOtpVerified());
			trns.setCustState(cust.getCustState());
			trns.setMobOtpVerified(cust.getMobOtpVerified());
			trns.setKycStatus(cust.getKycStatus());
			trns.setPincode(cust.getPincode());
			trns.setCreditLimitValue(cust.getCreditLimitValue());
			trns.setKycApprovedBy(cust.getKycApprovedBy());
			trns.setKycApprovedDate(cust.getKycApprovedDate());
			trns.setKycExpiryDate(cust.getKycExpiryDate());
			trns.setBankName(cust.getBankName());
			trns.setBankUserName(cust.getBankUserName());
			trns.setAccountNo(cust.getAccountNo());
			trns.setIfscCode(cust.getIfscCode());
			trns.setDisclaimer(cust.getDisclaimer());
			trns.setPriceList(cust.getPriceList());
			trns.setDiscountStructure(cust.getDiscountStructure());
			trns.setUserId(cust.getUserId());
//			trns.setPriceList(cust.getPriceType());
			customerTransactionRepo.save(trns);
		}

		customer.setOtpVerified(custOpt.get().getOtpVerified());
		customer.setCustStatus(custOpt.get().getCustStatus());
		customer.setMobOtpVerified(custOpt.get().getMobOtpVerified());
		customer.setKycStatus(custOpt.get().getKycStatus());
		customer.setKycApprovedBy(custOpt.get().getKycApprovedBy());
		customer.setKycApprovedDate(custOpt.get().getKycApprovedDate());
		customer.setKycExpiryDate(custOpt.get().getKycExpiryDate());
		customer.setCustomerCode(custOpt.get().getCustomerCode());
		customer.setDisclaimer(custOpt.get().getDisclaimer());
		customer.setPriceList(custOpt.get().getPriceList());
		customer.setDiscountStructure(custOpt.get().getDiscountStructure());
		customer.setDisclaimer(custOpt.get().getDisclaimer());

		CustomerMaster savedCustomer = custMasterRepo.save(customer);
		if (savedCustomer.getCustomerType().equals("Dealer")
				|| savedCustomer.getCustomerType().equals("Direct Customer")) {
			savedCustomer.setDealerId(savedCustomer.getId());
			savedCustomer = custMasterRepo.save(savedCustomer); // Update customer with dealerId
		}
		return savedCustomer;
	}

	@Transactional(rollbackFor = Exception.class)
	public CustomerMaster saveCustDetails(CustomerMaster customer) {

		// Step 1: Save customer with basic info (email)

//		if (customer.getCustomerType().equals("Dealer")
//				|| customer.getCustomerType().equals("Direct Customer")) {
//			Optional<Users> userDataOpt = userRepository.findByUserName(customer.getEmailId().trim());
//			if(userDataOpt.isPresent()) {
//				throw new IllegalArgumentException("Emaild Id already Exist");
//			}
//		}

		Optional<CustomerCodeGenerator> findCustCodeOpt = customerCodeGeneratorRepo
				.findByCustomerTypeAndCustomerCategory(customer.getCustomerType(), customer.getCustomerCategory());
		if (findCustCodeOpt.isPresent()) {
			CustomerCodeGenerator findCustCode = findCustCodeOpt.get();

			String getPrefixName = findCustCode.getPrefixName();
			int getSequenceNo = findCustCode.getSequenceNo();

			String generateCustCode = getPrefixName + String.format("%04d", getSequenceNo);

			customer.setCustomerCode(generateCustCode);

			findCustCode.setSequenceNo(getSequenceNo + 1);
			if (customer.getCustomerType().equalsIgnoreCase("Customer")) {
				Optional<CustomerMaster> cust = custMasterRepo.findById(customer.getDealerId());
				if (!"Export".equalsIgnoreCase(customer.getCustomerCategory())) {
					customer.setCustStatus("Email Verified");
				}
				if (cust.isPresent())
					customer.setEmailId(cust.get().getEmailId());
			}
			customerCodeGeneratorRepo.save(findCustCode);
		}
		if ("Export".equalsIgnoreCase(customer.getCustomerCategory())) {
			customer.setCustStatus("Email Verified");
		}
		CustomerMaster savedCustomer = custMasterRepo.save(customer);
		if (savedCustomer.getCustomerType().equals("Dealer")
				|| savedCustomer.getCustomerType().equals("Direct Customer")) {
			savedCustomer.setDealerId(savedCustomer.getId());
			savedCustomer = custMasterRepo.save(savedCustomer); // Update customer with dealerId
		}

		// Step 3: Send OTP to customer email
		if (!customer.getCustomerType().equalsIgnoreCase("Customer")) {
			if (!"Export".equalsIgnoreCase(customer.getCustomerCategory())) {
//				sendOtpToCustomer(savedCustomer);
				if (customer.getEmailId() != null && !customer.getEmailId().trim().isEmpty()) {
					sendOtpToCustomer(savedCustomer);
				} else {
					System.out.println("Customer saved successfully. Email is empty, skipping OTP.");
				}
			}
		}
		if (savedCustomer.getCustomerType().equalsIgnoreCase("Customer")
				&& !"Export".equalsIgnoreCase(customer.getCustomerCategory())) {
			CustomerMaster dealerEmailId = custMasterRepo.findById(savedCustomer.getDealerId())
					.orElseThrow(() -> new IllegalArgumentException("Dealer Id Not Found"));
			if ((dealerEmailId.getEmailId() != null && dealerEmailId.getEmailId() != "")) {
				List<String> kycDocuments = kycDocumentListRepo.findAll().stream().map(KycDocumentList::getFileName)
						.collect(Collectors.toList());

				StringBuilder kycListHtml = new StringBuilder("<ol>");
				for (String doc : kycDocuments) {
					kycListHtml.append("<li>").append(doc).append("</li>");
				}
				kycListHtml.append("</ol>");

				Optional<Users> userDataOpt = userRepository.findById(savedCustomer.getUserId());
				String PersonName = "";
				String EmailId = "";
				String MobileNo = "";
				if (userDataOpt.isPresent()) {
					Users userData = userDataOpt.get();
					PersonName = userData.getPersonName() != null ? userData.getPersonName() : "";
					EmailId = userData.getEmail() != null ? userData.getEmail() : "";
					MobileNo = userData.getPhoneNo() != null ? userData.getPhoneNo() : "";
				}

				String body = "<p>Dear Customer,</p>"
						+ "<p>Basic KYC Master has been created Successfully in Our Customer Portal For your Customer : "
						+ customer.getCustomerName() + "</p>"
						+ "<p>Please send us following kyc documents of Your Customer : " + "<strong>"
						+ customer.getCustomerName() + "<strong>" + " for KYC process completion.</p>" + kycListHtml
						+ "<br/><p>Note: Please send KYC Documents to your SRIPATHI Sales Co-ordinator : ( "
						+ PersonName + ", " + EmailId + ", " + MobileNo + " )<br/> DO NOT REPLY TO THIS EMAIL ID.</p>"
						+ "<br><p>Regards,<br/>Sripathi Team</p>";
				sendEmail(dealerEmailId.getEmailId(), "SRIPATHI Customer Registration : Need KYC Documents", body);
			}
		}

		return savedCustomer;
	}

	public void sendOtpToCustomer(CustomerMaster customer) {
		// Check for existing unexpired OTP
//		Optional<OtpVerification> existingOtp = otpRepo.findTopByEmailOrderByIdDesc(customer.getEmailId());
//		if (existingOtp.isPresent() && !existingOtp.get().isVerified()
//				&& existingOtp.get().getExpiryTime().isAfter(LocalDateTime.now())) {
//			throw new RuntimeException("An OTP has already been sent and is still valid.");
//		}

		String email = customer.getEmailId();

		if (email == null || email.trim().isEmpty()) {
			System.out.println("Skipping OTP - Email is null or empty for customer: " + customer.getCustomerName());
			return;
		}

		if (!EMAIL_PATTERN.matcher(email).matches()) {
			System.out.println("Skipping OTP - Invalid email format: " + email);
			return;
		}

		// Generate new OTP and expiry
		String otp = String.format("%06d", new Random().nextInt(999999));
		LocalDateTime expiry = LocalDateTime.now().plusWeeks(1);
		String formattedExpiry = expiry.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

		// Save to DB
		OtpVerification otpRecord = new OtpVerification();
		otpRecord.setEmail(customer.getEmailId());
		otpRecord.setOtp(otp);
		otpRecord.setExpiryTime(expiry);
		otpRecord.setVerified(false);
		otpRepo.save(otpRecord);

		Optional<Users> userDataOpt = userRepository.findById(customer.getUserId());
		String PersonName = "";
		String EmailId = "";
		String MobileNo = "";
		if (userDataOpt.isPresent()) {
			Users userData = userDataOpt.get();
			PersonName = userData.getPersonName() != null ? userData.getPersonName() : "";
			EmailId = userData.getEmail() != null ? userData.getEmail() : "";
			MobileNo = userData.getPhoneNo() != null ? userData.getPhoneNo() : "";
		}

//		List<SalesExeCustMapping> salesExe = salesExeCustMappingRepo.findByCustomerId(customer.getId());

		// Thank you for registering with us.
		// Email content
		String body = "<p>Dear Customer,</p>"
				+ "<p>Your Basic KYC Master Detail has been created Successfully in Our Customer Portal</p>"
				+ "<p>Your One-Time Password (OTP) for email verification is: <b>" + otp + "</b></p>"
				+ "<p>This OTP is valid for 1 Hour"
//				+ "until: <b>" + formattedExpiry + "</b></p>"
				+ "<p>If you did not request this, please ignore this email.</p>" + "<p>Please Send this OTP to : "
				+ PersonName + " ( " + EmailId + ", " + MobileNo + " )</p>" + "<br><p>Regards,<br/>Sripathi Team</p>";

		sendEmail(customer.getEmailId(), "OTP for Email Verification - Sripathi Customer Portal", body);
	}

	public void sendEmail(String to, String subject, String body) {
		if (to == null || to.trim().isEmpty()) {
			System.out.println("Email address is null or empty. Skipping email send.");
			return;
		}

		if (!EMAIL_PATTERN.matcher(to).matches()) {
			System.out.println("Invalid email format: " + to + ". Skipping email send.");
			return;
		}
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message);

			helper.setFrom(sender, "Sripathi");
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(body, true);

			mailSender.send(message);
		} catch (Exception e) {
			throw new RuntimeException("Failed to send email", e);
		}
	}

	public Optional<CustomerMaster> findCustomerById(Long id) {

		return custMasterRepo.findById(id);
	}

	public List<LoadOptionsDto> loadCustomerOptions() {
		String customerType = "Customer";
		List<CustomerMaster> customersList = custMasterRepo.findAll();
		System.out.println("Customer List Size==>>" + customersList.size());
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!customersList.isEmpty()) {
			for (CustomerMaster customers : customersList) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop
				System.out.println("Customer Type ==>>" + customers.getCustomerType());
				loadDto.setLabel(customers.getCustomerName());
				loadDto.setValue(customers.getId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;
	}

	public List<LoadOptionsDto> loadDirectCustomerOptions() {

		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
		Users createdBy = null;

		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (createdByOptinal.isPresent()) {
			createdBy = createdByOptinal.get();

		} else {

			throw new UsernameNotFoundException("User Not Found==>>" + username);
		}

		if ("ClientUser".equals(createdBy.getUserType())) {

			System.out.println("ClientUser.equals(createdBy.getUserType()==>>" + createdBy.getUserType());

			String custName = createdBy.getPersonName();

			System.out.println("ClientUser==>>userName==>>" + custName);

			Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(custName);
			LoadOptionsDto loadDto = new LoadOptionsDto();
			CustomerMaster dealer = null;
			if (findByNameOptional.isPresent()) {

				dealer = findByNameOptional.get();
				loadDto.setLabel(dealer.getCustomerName());
				loadDto.setValue(dealer.getId());
				dtoList.add(loadDto);
				System.out.println("dtoList==>>" + dtoList.size());
				return dtoList;
			} else {
				throw new UsernameNotFoundException("Customer Not Found==>>" + custName);
			}
		} else {

			String customerType = "Direct Customer";
			List<CustomerMaster> customersList = custMasterRepo.findByCustomerType(customerType);
			System.out.println("Customer List Size==>>" + customersList.size());
			// List<LoadOptionsDto> dtoList = new ArrayList<>();
			if (!customersList.isEmpty()) {
				for (CustomerMaster customers : customersList) {
					LoadOptionsDto loadDto = new LoadOptionsDto(); // Move
																	// inside
																	// the loop
					System.out.println("Customer Type ==>>" + customers.getCustomerType());
					loadDto.setLabel(customers.getCustomerName());
					loadDto.setValue(customers.getId());

					dtoList.add(loadDto); // Add each instance to the list
				}
			}
		}

		return dtoList;

	}// Method ends here

	public List<LoadOptionsDto> loadConsigneeOptions() {

		String customerType = "Dealer";
		List<CustomerMaster> customersList = custMasterRepo.findByCustomerType(customerType);
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!customersList.isEmpty()) {
			for (CustomerMaster consignees : customersList) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

				loadDto.setLabel(consignees.getCustomerName());
				loadDto.setValue(consignees.getId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;
	}

	public List<LoadOptionsDto> loadDealerAndDirectCustOptions() {

		String username = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> client = clientUserRepository.findByUserName(username);
		Optional<Users> userData = userRepository.findByUserName(username);

		List<LoadOptionsDto> dtoList = new ArrayList<>();

		if (userData.isPresent()) {
			Users createdBy = userData.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				String userName = createdBy.getPersonName();
				Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(userName);
				if (findByNameOptional.isPresent()) {
					CustomerMaster dealer = findByNameOptional.get();
					LoadOptionsDto loadDto = new LoadOptionsDto();
					loadDto.setLabel(dealer.getCustomerName());
					loadDto.setValue(dealer.getId());
					dtoList.add(loadDto);
					return dtoList;
				}
			} else {
				List<CustomerMaster> dealers = custMasterRepo.findByCustomerType("Dealer");
				for (CustomerMaster dealer : dealers) {
					dtoList.add(new LoadOptionsDto(dealer.getId(), dealer.getCustomerName()));
					List<CustomerMaster> subEntities = custMasterRepo.findByDealerIdAndCustomerType(dealer.getId(),
							"Sub Entity");
					for (CustomerMaster sub : subEntities) {
						dtoList.add(new LoadOptionsDto(sub.getId(), sub.getCustomerName()));
					}
				}
				List<CustomerMaster> directCustomers = custMasterRepo.findByCustomerType("Direct Customer");
				for (CustomerMaster direct : directCustomers) {
					dtoList.add(new LoadOptionsDto(direct.getId(), direct.getCustomerName()));
				}

//			List<String> customerTypes = Arrays.asList("Dealer", "Direct Customer","Sub Entity");
//			List<CustomerMaster> customersList =custMasterRepo.findByDealerAndDirectCust(customerTypes);
//			for (CustomerMaster customers : customersList) {
//				LoadOptionsDto loadDto = new LoadOptionsDto();
//				loadDto.setLabel(customers.getCustomerName());
//				loadDto.setValue(customers.getId());
//				dtoList.add(loadDto);
//			}
			}
		} else if (client.isPresent()) {
			ClientUsers createdBy = client.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				CustomerMaster dealer = createdBy.getCustomer();
				return custMasterRepo.findById(dealer.getId())
						.map(p -> Arrays.asList(new LoadOptionsDto(p.getId(), p.getCustomerName())))
						.orElse(Collections.emptyList());
			}

		}
		return dtoList;

	}

	public List<LoadOptionsDto> listCustomerByConsigneeID(Long id, String customerType) {

		List<CustomerMaster> listCustomerByConsigneeID = custMasterRepo.listCustomerByConsigneeID(id, customerType);
		List<LoadOptionsDto> dtoList = new ArrayList<>();
		if (!listCustomerByConsigneeID.isEmpty()) {
			for (CustomerMaster consignees : listCustomerByConsigneeID) {
				LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop

				loadDto.setLabel(consignees.getCustomerName());
				loadDto.setValue(consignees.getId());

				dtoList.add(loadDto); // Add each instance to the list
			}
		}
		return dtoList;

	}

	public List<LoadOptionsDto> findByDealerId(Long dealerId, String customerCategory) {
		Long newDealerId = dealerId;
		List<CustomerMaster> customers = custMasterRepo.findByDealerId(newDealerId);
//		List<CustomerMaster> customers = custMasterRepo.findByCustomerCategory("Export");

		if (customerCategory != null && !customerCategory.trim().isEmpty()) {
			customers = customers.stream().filter(c -> customerCategory.equalsIgnoreCase(c.getCustomerCategory()))
					.collect(Collectors.toList());
		}
		// exclude delaer itself
		customers = customers.stream().filter(c -> !c.getId().equals(dealerId)).collect(Collectors.toList());

		return customers.stream().map(c -> new LoadOptionsDto(c.getId(), c.getCustomerName()))
				.collect(Collectors.toList());
	}

	public List<LoadOptionsDto> findByDealerIdExport(Long dealerId, String customerCategory) {
//		Long newDealerId = dealerId;
//		List<CustomerMaster> customers = custMasterRepo.findByDealerId(newDealerId);
		List<CustomerMaster> customers = custMasterRepo.findByCustomerCategory("Export");
////		customers.addAll(custByCat);
//		if (customerCategory != null && !customerCategory.trim().isEmpty()) {
//			customers = customers.stream().filter(c -> customerCategory.equalsIgnoreCase(c.getCustomerCategory()))
//					.collect(Collectors.toList());
//		}
		// exclude delaer itself
//		customers = customers.stream().filter(c -> !c.getId().equals(dealerId)).collect(Collectors.toList());

		return customers.stream().map(c -> new LoadOptionsDto(c.getId(), c.getCustomerName()))
				.collect(Collectors.toList());
	}

	@Transactional
	public boolean verifyCustomerOtp(String email, String userInputOtp) {
		OtpVerification otp = otpRepo.findTopByEmailOrderByIdDesc(email)
				.orElseThrow(() -> new RuntimeException("OTP not found for email: " + email));

		if (otp.isVerified()) {
			throw new RuntimeException("OTP already verified for this email.");
		}

		if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("OTP expired for email: " + email);
		}

		if (!otp.getOtp().equals(userInputOtp)) {
			return false;
		}

		// Mark OTP as verified
		otp.setVerified(true);
		otpRepo.save(otp);

		// Update Customer
		Optional<CustomerMaster> optionalCustomer = custMasterRepo.findByEmailId(email);
		if (optionalCustomer.isPresent()) {
			CustomerMaster customer = optionalCustomer.get();
			customer.setOtpVerified("Yes");
			custMasterRepo.save(customer);
		}

		return true;
	}

	public String resentOtp(CustomerMaster customer) {
		sendOtpToCustomer(customer);
		return "OTP has been Resent to this email";
	}

//------------------------------------------------------------------------------------

	public CustomerMaster approveKyc(CustomerMaster customerMaster) {
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Users createdByOptinal = userRepository.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("User Not Found!"));
		CustomerMaster custOpt = custMasterRepo.findById(customerMaster.getId())
				.orElseThrow(() -> new IllegalArgumentException("Customer Id Not Found"));
		custOpt.setKycStatus("Completed");
		custOpt.setKycApprovedBy(createdByOptinal.getPersonName());
		custOpt.setKycApprovedDate(LocalDate.now());
		return custMasterRepo.save(custOpt);
	}

	public DealerContactInfo addNewOtherContactDetails(DealerContactInfo dealerContactInfo) {
		return dealerContactInfoRepo.save(dealerContactInfo);
	}

	public String deleteContactDetails(DealerContactInfo dealerContactInfo) {
		DealerContactInfo dealer = dealerContactInfoRepo.findById(dealerContactInfo.getId())
				.orElseThrow(() -> new IllegalArgumentException("Id Not Found"));
		dealerContactInfoRepo.deleteById(dealer.getId());
		return "Contact Details Deleted Successfully";
	}

	public List<DealerContactInfo> getAllOtherContactDetailsByCustomerId(Long customerId) {
		return dealerContactInfoRepo.findByCustomerId(customerId);
	}

	public List<LoadOptionsDto> loadDealerAndDirectCustOptionsByCustomerCategory(String customerCategory) {
		String username = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> client = clientUserRepository.findByUserName(username);
		Optional<Users> userData = userRepository.findByUserName(username);

		List<LoadOptionsDto> dtoList = new ArrayList<>();

		if (userData.isPresent()) {
			Users createdBy = userData.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				String userName = createdBy.getPersonName();
				Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(userName);
				if (findByNameOptional.isPresent()) {
					CustomerMaster dealer = findByNameOptional.get();
					LoadOptionsDto loadDto = new LoadOptionsDto();
					loadDto.setLabel(dealer.getCustomerName());
					loadDto.setValue(dealer.getId());
					dtoList.add(loadDto);
					return dtoList;
				}
			} else {

				List<String> customerTypes = Arrays.asList("Dealer", "Direct Customer");
				List<CustomerMaster> customersList = new ArrayList<CustomerMaster>();
				if (customerCategory != null) {
					customersList = custMasterRepo.findByDealerAndDirectCust(customerTypes).stream()
							.filter(p -> p.getCustomerCategory().equalsIgnoreCase(customerCategory))
							.collect(Collectors.toList());
				} else {
					customersList = custMasterRepo.findByDealerAndDirectCust(customerTypes);
				}
				for (CustomerMaster customers : customersList) {
					LoadOptionsDto loadDto = new LoadOptionsDto();
					loadDto.setLabel(customers.getCustomerName());
					loadDto.setValue(customers.getId());
					dtoList.add(loadDto);
				}
			}
		} else if (client.isPresent()) {
			ClientUsers createdBy = client.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				String userName = createdBy.getCustomer().getCustomerName();
				Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(userName);
				LoadOptionsDto loadDto = new LoadOptionsDto();
				CustomerMaster dealer = null;
				if (findByNameOptional.isPresent()) {
					dealer = findByNameOptional.get();
					loadDto.setLabel(dealer.getCustomerName());
					loadDto.setValue(dealer.getId());
					dtoList.add(loadDto);
					return dtoList;
				}
			}

		}
		return dtoList;
	}

	public List<CustomerMaster> searchCustomers(CustomerMaster customerMaster) {

		List<Specification<CustomerMaster>> specs = new ArrayList<>();

		if (customerMaster.getCustomerName() != null && !customerMaster.getCustomerName().isEmpty()) {
			specs.add(CustomerSpecification.customer(customerMaster.getCustomerName()));
		}
		Specification<CustomerMaster> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return custMasterRepo.findAll(combinedSpec);

	}

	public CustomerDeliveryAddress addNewDeliveryAddress(CustomerDeliveryAddress dealerContactInfo) {
		return customerDeliveryAddressRepo.save(dealerContactInfo);
	}

	public String deleteDeliveryAddress(CustomerDeliveryAddress dealerContactInfo) {
		CustomerDeliveryAddress dealer = customerDeliveryAddressRepo.findById(dealerContactInfo.getId())
				.orElseThrow(() -> new IllegalArgumentException("Id Not Found"));
		customerDeliveryAddressRepo.deleteById(dealer.getId());
		return "Delivery Address Deleted Successfully";
	}

	public List<CustomerDeliveryAddress> getAllDeliveryAddressByCustomerId(Long customerId) {
		return customerDeliveryAddressRepo.findByCustomerId(customerId);
	}

//	public List<LoadOptionsDto> getDealersByCustomerCategory(String customerCategory) {
//		String username = SecurityUtils.getCurrentUser().getUsername();
//
//		Optional<ClientUsers> client = clientUserRepository.findByUserName(username);
//		Optional<Users> userData = userRepository.findByUserName(username);
//
//		if (userData.isPresent()) {
//			List<LoadOptionsDto> dtoList = new ArrayList<>();
//
//			// Fetch dealers and sub-entities in fewer queries
////			List<CustomerMaster> dealers = custMasterRepo.findByCustomerTypeAndCustomerCategoryIgnoreCase("Dealer",
////					customerCategory);
////
////			Map<Long, List<CustomerMaster>> subEntitiesMap = custMasterRepo
////					.findByCustomerTypeAndCustomerCategoryIgnoreCase("Sub Entity", customerCategory).stream()
////					.collect(Collectors.groupingBy(CustomerMaster::getDealerId));
////			for (CustomerMaster dealer : dealers) {
////				dtoList.add(new LoadOptionsDto(dealer.getId(), dealer.getCustomerName()));
////				subEntitiesMap.getOrDefault(dealer.getId(), Collections.emptyList())
////						.forEach(sub -> dtoList.add(new LoadOptionsDto(sub.getId(), sub.getCustomerName())));
////			}
//
//			// Direct Customers
////			List<CustomerMaster> directCustomers = custMasterRepo
////					.findByCustomerTypeAndCustomerCategoryIgnoreCase("Direct Customer", customerCategory);
////			directCustomers.forEach(dc -> dtoList.add(new LoadOptionsDto(dc.getId(), dc.getCustomerName())));
//			List<CustomerMaster>   customers=custMasterRepo.findByCustomerCategory("Export");
//			return customers.stream().map(c -> new LoadOptionsDto(c.getId(), c.getCustomerName()))
//					.collect(Collectors.toList());
////			return dtoList;
//
//		} else if (client.isPresent()) {
//			ClientUsers createdBy = client.get();
//			if ("ClientUser".equals(createdBy.getUserType())) {
//				CustomerMaster dealer = createdBy.getCustomer();
//				return custMasterRepo.findByIdAndCustomerCategoryIgnoreCase(dealer.getId(), customerCategory)
//						.map(p -> Arrays.asList(new LoadOptionsDto(p.getId(), p.getCustomerName())))
//						.orElse(Collections.emptyList());
//			}
//		}
//		return Collections.emptyList();
//	}

	public List<LoadOptionsDto> getDealersByCustomerCategory(String customerCategory) {
		String username = SecurityUtils.getCurrentUser().getUsername();

		Optional<ClientUsers> client = clientUserRepository.findByUserName(username);
		Optional<Users> userData = userRepository.findByUserName(username);

		if (userData.isPresent()) {
			List<LoadOptionsDto> dtoList = new ArrayList<>();

			// Fetch dealers and sub-entities in fewer queries
			List<CustomerMaster> dealers = custMasterRepo.findByCustomerTypeAndCustomerCategoryIgnoreCase("Dealer",
					customerCategory);

			Map<Long, List<CustomerMaster>> subEntitiesMap = custMasterRepo
					.findByCustomerTypeAndCustomerCategoryIgnoreCase("Sub Entity", customerCategory).stream()
					.collect(Collectors.groupingBy(CustomerMaster::getDealerId));
			for (CustomerMaster dealer : dealers) {
				dtoList.add(new LoadOptionsDto(dealer.getId(), dealer.getCustomerName()));
				subEntitiesMap.getOrDefault(dealer.getId(), Collections.emptyList())
						.forEach(sub -> dtoList.add(new LoadOptionsDto(sub.getId(), sub.getCustomerName())));
			}

			// Direct Customers
			List<CustomerMaster> directCustomers = custMasterRepo
					.findByCustomerTypeAndCustomerCategoryIgnoreCase("Direct Customer", customerCategory);
			directCustomers.forEach(dc -> dtoList.add(new LoadOptionsDto(dc.getId(), dc.getCustomerName())));

			return dtoList;

		} else if (client.isPresent()) {
			ClientUsers createdBy = client.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				CustomerMaster dealer = createdBy.getCustomer();
				return custMasterRepo.findByIdAndCustomerCategoryIgnoreCase(dealer.getId(), customerCategory)
						.map(p -> Arrays.asList(new LoadOptionsDto(p.getId(), p.getCustomerName())))
						.orElse(Collections.emptyList());
			}
		}
		return Collections.emptyList();
	}

	public List<CustomerMaster> loadInitialDealerObj() {
		return custMasterRepo.findByCustomerType("Dealer");
	}

	public List<KycDocumentList> getAllKycDocuments() {
		return kycDocumentListRepo.findAll();
	}

	public List<CustomerMaster> loadAllCustomers() {
		return custMasterRepo.findAll();
	}

	public List<LoadOptionsDto> listByDearlerAndDirectIdForPriceList(Long dealerId) {
		Long newDealerId = dealerId;
		List<CustomerMaster> customers = custMasterRepo.findByDealerId(newDealerId);

		// exclude delaer itself
		customers = customers.stream().filter(c -> !c.getId().equals(dealerId)).collect(Collectors.toList());

		return customers.stream().map(c -> new LoadOptionsDto(c.getId(), c.getCustomerName()))
				.collect(Collectors.toList());
	}

	public List<SalesExeCustMapping> addNewSalesExecutiveDetails(SalesExeCustMapping customerDeliveryAddress) {

		Long customerId = customerDeliveryAddress.getCustomerId();
		Long productCategoryId = customerDeliveryAddress.getProductCategoryId();
		Optional<ProductGroupMaster> productGroupOpt = productGroupMasterRepo.findById(productCategoryId);
		List<SalesExeCustMapping> salesUserList = new ArrayList<SalesExeCustMapping>();
		for (Integer userId : customerDeliveryAddress.getUserIds()) {
			Users user = userRepository.findById(userId)
					.orElseThrow(() -> new IllegalArgumentException("User Id Not Found"));
			SalesExeCustMapping salesUser = new SalesExeCustMapping();
			salesUser.setUserId(userId);
			salesUser.setCustomerId(customerId);
			salesUser.setProductCategoryId(productCategoryId);
			salesUser = salesExeCustMappingRepo.save(salesUser);
			salesUser.setUser(user);
			if (productGroupOpt.isPresent()) {
				salesUser.setProductGroupMaster(productGroupOpt.get());
			}
			salesUserList.add(salesUser);
		}

		return salesUserList;
	}

	public String deleteSalesExecutiveDetail(SalesExeCustMapping customerDeliveryAddress) {

		SalesExeCustMapping salesExe = salesExeCustMappingRepo.findById(customerDeliveryAddress.getId())
				.orElseThrow(() -> new IllegalArgumentException("User Id Not Found"));
		salesExe.setCustomer(null);
		salesExe.setUser(null);
		salesExe.setProductGroupMaster(null);
		salesExeCustMappingRepo.delete(salesExe);
		return "Sales Executive Customer Mapping Deleted Successfully";
	}

	public List<SalesExeCustMapping> getAllSalesExecutiveUserByCustomerId(Long customerId) {
		return salesExeCustMappingRepo.findByCustomerId(customerId);
	}

	public List<LoadOptionsDto> loadDealerAndDirectOptionsMappedWithSalesUser() {
		String username = SecurityUtils.getCurrentUser().getUsername();

		Optional<Users> userData = userRepository.findByUserName(username);
		Optional<ClientUsers> client = clientUserRepository.findByUserName(username);
		List<LoadOptionsDto> dtoList = new ArrayList<>();

		if (userData.isPresent()) {
			Users createdBy = userData.get();
			List<String> customerTypes = Arrays.asList("Dealer", "Direct Customer");
			Set<Long> salesExeIds = salesExeCustMappingRepo.findByUserId(createdBy.getUserId()).stream()
					.map(item -> item.getCustomerId()).collect(Collectors.toSet());

			if (createdBy.getRoleId() == 1) {
				return custMasterRepo.findByDealerAndDirectCust(customerTypes).stream()
						.map(item -> new LoadOptionsDto(item.getId(), item.getCustomerName()))
						.collect(Collectors.toList());
			} else {
				return custMasterRepo.findByDealerAndDirectCust(customerTypes).stream()
						.filter(p -> salesExeIds.contains(p.getId()))
						.map(item -> new LoadOptionsDto(item.getId(), item.getCustomerName()))
						.collect(Collectors.toList());
			}
		} else if (client.isPresent()) {
			ClientUsers createdBy = client.get();
			if ("ClientUser".equals(createdBy.getUserType())) {
				CustomerMaster dealer = createdBy.getCustomer();
				return custMasterRepo.findById(dealer.getId())
						.map(p -> Arrays.asList(new LoadOptionsDto(p.getId(), p.getCustomerName())))
						.orElse(Collections.emptyList());
			}

		}
		return dtoList;
	}

	public CustomerPriceAck getCustomerAck(CustomerPriceAck customerPriceAck) {
		if (customerPriceAck.getCustomerId() != null && customerPriceAck.getPriceId() != null) {
			Optional<CustomerPriceAck> getAck = customerPriceAckRepo
					.findByCustomerIdAndPriceId(customerPriceAck.getCustomerId(), customerPriceAck.getPriceId());
			if (getAck.isPresent())
				return getAck.get();
		}
		return null;
	}

	public PriceListMapping MapPriceListWithCustomer(PriceListMapping priceListMapping) {
		priceListMapping = priceListMappingRepo.save(priceListMapping);

		productGroupMasterRepo.findById(priceListMapping.getProductCategoryId())
				.ifPresent(priceListMapping::setProductGroupMaster);

		priceListNameRepo.findById(priceListMapping.getPriceListNameId())
				.ifPresent(priceListMapping::setPriceListNameMaster);

		Optional<CustomerMaster> cust = custMasterRepo.findById(priceListMapping.getCustomerId());
		if (cust.isPresent()) {
			long activePriceListCount = priceListMastersRepo
					.countByProductCategoryIdAndPriceListNameIdAndPriceStatusAndValidToGreaterThanEqual(
							priceListMapping.getProductCategoryId(), priceListMapping.getPriceListNameId(), "Approved",
							LocalDate.now());
			if (activePriceListCount > 0) {
				cust.get().setPriceList("No");
				custMasterRepo.save(cust.get());
			}
		}

		return priceListMapping;
	}

	public String deletePriceListDetail(PriceListMapping priceListMapping) {
		PriceListMapping priceList = priceListMappingRepo.findById(priceListMapping.getId())
				.orElseThrow(() -> new IllegalArgumentException("Price List Id Not Found"));
		priceList.setCustomer(null);
		priceList.setProductGroupMaster(null);
		priceList.setPriceListNameMaster(null);
		priceListMappingRepo.delete(priceList);

		long priceListMappingSize = priceListMappingRepo.countByCustomerId(priceListMapping.getCustomerId());
		if (priceListMappingSize == 0) {
			Optional<CustomerMaster> cust = custMasterRepo.findById(priceListMapping.getCustomerId());
			if (cust.isPresent()) {
				cust.get().setPriceList("Yes");
				custMasterRepo.save(cust.get());
			}
		}
		return "Price List Mapping Deleted Successfully";
	}

	public List<PriceListMapping> getAllPriceListByCustomerId(Long customerId) {
		return priceListMappingRepo.findByCustomerId(customerId);
	}

	public List<LoadOptionsDto> getAllPriceListName(String region) {
		return priceListNameRepo.findByRegion(region).stream()
				.map(item -> new LoadOptionsDto(item.getId(), item.getPriceListName())).collect(Collectors.toList());
	}

	public List<PriceListNameMaster> getAllPriceListName() {
		// TODO Auto-generated method stub
		return priceListNameRepo.findAll();
	}

	public List<PriceListNameMaster> searchPriceList(PriceListNameMaster priceList) {
		List<Specification<PriceListNameMaster>> specs = new ArrayList<>();

		if (priceList.getPriceListName() != null && !priceList.getPriceListName().isEmpty()) {
			specs.add(PriceListNameSpecification.priceListName(priceList.getPriceListName()));
		}
		if (priceList.getRegion() != null && !priceList.getRegion().isEmpty()) {
			specs.add(PriceListNameSpecification.regionName(priceList.getRegion()));
		}
		Specification<PriceListNameMaster> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return priceListNameRepo.findAll(combinedSpec);
	}

	public PriceListNameMaster createPriceListName(PriceListNameMaster priceList) {
		// TODO Auto-generated method stub
		return priceListNameRepo.save(priceList);
	}

	public List<CustomerDeliveryAddress> getAllDeliveryAddressByCustomerIdAndCustState(Long customerId, String state) {
		// TODO Auto-generated method stub
		return customerDeliveryAddressRepo.findByCustomerIdAndState(customerId, state);
	}

//	public String getTallyNameByDeliveryAddressAndUnitAndCustomerId(CustomerDeliveryAddress customerDeliveryAddress) {
//
//		return customerDeliveryAddressRepo.findByCustomerIdAndDeliveryAddress(customerDeliveryAddress.getCustomerId(),
//				customerDeliveryAddress.getDeliveryAddress()).map(addr -> {
//					switch (customerDeliveryAddress.getUnit()) {
//					case "PM 1":
//						return addr.getTallyName1();
//					case "PM 2":
//						return addr.getTallyName2();
//					case "PM 3":
//						return addr.getTallyName3();
//					case "PM 4":
//						return addr.getTallyName4();
//					case "PM 5":
//						return addr.getTallyName5();
//					default:
//						return "";
//					}
//				}).orElse("");
//	}

	public String getTallyNameByDeliveryAddressAndUnitAndCustomerId(CustomerDeliveryAddress customerDeliveryAddress) {
		List<CustomerDeliveryAddress> addrs = customerDeliveryAddressRepo.findByCustomerIdAndDeliveryAddress(
				customerDeliveryAddress.getCustomerId(), customerDeliveryAddress.getDeliveryAddress());
		String tallyName = "";
		if (addrs != null && !addrs.isEmpty()) {
			CustomerDeliveryAddress addr = addrs.get(0);
			switch (customerDeliveryAddress.getUnit()) {
			case "PM 1":
				tallyName = addr.getTallyName1();
				break;
			case "PM 2":
				tallyName = addr.getTallyName2();
				break;
			case "PM 3":
				tallyName = addr.getTallyName3();
				break;
			case "PM 4":
				tallyName = addr.getTallyName4();
				break;
			case "PM 5":
				tallyName = addr.getTallyName5();
				break;
			default:
				tallyName = "";
			}
		}
		return tallyName;
	}

	public String getDealerNameByCustomerId(Long customerId) {
		CustomerMaster customer = custMasterRepo.findById(customerId)
				.orElseThrow(() -> new IllegalArgumentException("Customer not found"));
		if ("Customer".equalsIgnoreCase(customer.getCustomerType())) {
			Long dealerId = customer.getDealerId();
			if (dealerId != null) {
				CustomerMaster dealer = custMasterRepo.findById(dealerId).orElse(null);
				return dealer != null ? dealer.getCustomerName() : "";
			}
		}
		return "";
	}

}

//package com.rytways.service;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Optional;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Component;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.rytways.dto.LoadOptionsDto;
//import com.rytways.dto.LoadOptionsStringDto;
//import com.rytways.model.CustomerMaster;
//import com.rytways.model.ProductMaster;
//import com.rytways.model.Users;
//import com.rytways.repository.CustomerRepository;
//import com.rytways.repository.UserRepository;
//import com.rytways.security.SecurityUtils;
//
//@Component
//@Service
//@Transactional
//public class CustomerMasterService {
//	
//	@Autowired
//	private CustomerRepository custMasterRepo;
//	
//
//	@Autowired
//	private UserRepository userRepository;
//
//	public CustomerMaster saveCustDetails(CustomerMaster customer) {
//        CustomerMaster savedCustomer = custMasterRepo.save(customer);
//        if (savedCustomer.getCustomerType().equals("Dealer") || savedCustomer.getCustomerType().equals("Direct Customer")) {
//            savedCustomer.setDealerId(savedCustomer.getId());
//            savedCustomer = custMasterRepo.save(savedCustomer); // Update customer with dealerId
//        }
//        return savedCustomer;
//    }
// 
//	public Optional<CustomerMaster> findCustomerById(Long id){
//		
//		return custMasterRepo.findById(id);
//	} 
//
//	
//	public List<LoadOptionsDto> loadCustomerOptions() {
//		String customerType="Customer";
//		List<CustomerMaster> customersList = custMasterRepo.findAll();
//		System.out.println("Customer List Size==>>"+customersList.size());
//		List<LoadOptionsDto> dtoList = new ArrayList<>();
//		 if (!customersList.isEmpty()) {
//			   for (CustomerMaster customers : customersList) {
//				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop
//				   System.out.println("Customer Type ==>>"+customers.getCustomerType());
//		            loadDto.setLabel(customers.getCustomerName());
//		            loadDto.setValue(customers.getId());
//
//		            dtoList.add(loadDto); // Add each instance to the list
//		        }
//		 }
//		return dtoList;
//	}
//	public List<LoadOptionsDto> loadDirectCustomerOptions() {
//
//		String username = SecurityUtils.getCurrentUser().getUsername();
//		Optional<Users> createdByOptinal = userRepository.findByUserName(username);
//		Users createdBy = null;
//
//		List<LoadOptionsDto> dtoList = new ArrayList<>();
//		if (createdByOptinal.isPresent()) {
//			createdBy = createdByOptinal.get();
//
//		} else {
//
//			throw new UsernameNotFoundException("User Not Found==>>" + username);
//		}
//
//		if ("ClientUser".equals(createdBy.getUserType())) {
//
//			System.out.println("ClientUser.equals(createdBy.getUserType()==>>" + createdBy.getUserType());
//
//			String custName = createdBy.getPersonName();
//
//			System.out.println("ClientUser==>>userName==>>" + custName);
//
//			Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(custName);
//			LoadOptionsDto loadDto = new LoadOptionsDto();
//			CustomerMaster dealer = null;
//			if (findByNameOptional.isPresent()) {
//
//				dealer = findByNameOptional.get();
//				loadDto.setLabel(dealer.getCustomerName());
//				loadDto.setValue(dealer.getId());
//				dtoList.add(loadDto);
//				System.out.println("dtoList==>>" + dtoList.size());
//				return dtoList;
//			} else {
//				throw new UsernameNotFoundException("Customer Not Found==>>" + custName);
//			}
//		} else {
//
//			String customerType = "Direct Customer";
//			List<CustomerMaster> customersList = custMasterRepo.findByCustomerType(customerType);
//			System.out.println("Customer List Size==>>" + customersList.size());
//			// List<LoadOptionsDto> dtoList = new ArrayList<>();
//			if (!customersList.isEmpty()) {
//				for (CustomerMaster customers : customersList) {
//					LoadOptionsDto loadDto = new LoadOptionsDto(); // Move
//																	// inside
//																	// the loop
//					System.out.println("Customer Type ==>>" + customers.getCustomerType());
//					loadDto.setLabel(customers.getCustomerName());
//					loadDto.setValue(customers.getId());
//
//					dtoList.add(loadDto); // Add each instance to the list
//				}
//			}
//		}
//
//		return dtoList;
//
//	}// Method ends here
//
//	
//public List<LoadOptionsDto> loadConsigneeOptions() {
//		
//		String customerType="Dealer";
//		List<CustomerMaster> customersList = custMasterRepo.findByCustomerType(customerType);
//		List<LoadOptionsDto> dtoList = new ArrayList<>();
//		 if (!customersList.isEmpty()) {
//			   for (CustomerMaster consignees : customersList) {
//				   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop
//
//		            loadDto.setLabel(consignees.getCustomerName());
//		            loadDto.setValue(consignees.getId());
//
//		            dtoList.add(loadDto); // Add each instance to the list
//		        }
//		 }
//		return dtoList;
//	}
//public List<LoadOptionsDto> loadDealerAndDirectCustOptions() {
//
//	String username = SecurityUtils.getCurrentUser().getUsername();
//	Optional<Users> createdByOptinal = userRepository.findByUserName(username);
//	Users createdBy = null;
////	Optional<Users> createdByOptinal = userRepository.findByEmail(email);
//
//	List<LoadOptionsDto> dtoList = new ArrayList<>();
//	if (createdByOptinal.isPresent()) {
//		createdBy = createdByOptinal.get();
//		if ("ClientUser".equals(createdBy.getUserType())) {
//			
//			System.out.println("ClientUser.equals(createdBy.getUserType()==>>"+createdBy.getUserType());
//
//			String userName = createdBy.getPersonName();
//			
//			System.out.println("ClientUser==>>userName==>>"+userName);
//
//
//			Optional<CustomerMaster> findByNameOptional = custMasterRepo.findByName(userName);
//			LoadOptionsDto loadDto = new LoadOptionsDto();
//			CustomerMaster dealer = null;
//			if (findByNameOptional.isPresent()) {
//			
//				dealer = findByNameOptional.get();
//				loadDto.setLabel(dealer.getCustomerName());
//				loadDto.setValue(dealer.getId());
//				dtoList.add(loadDto);
//				System.out.println("dtoList==>>"+dtoList.size());
//				return dtoList;
//			}
//		} else {
//
//			List<String> customerTypes = Arrays.asList("Dealer", "Direct Customer");
//			List<CustomerMaster> customersList = custMasterRepo.findByDealerAndDirectCust(customerTypes);
//			System.out.println("Customer List Size==>>" + customersList.size());
//			// List<LoadOptionsDto> dtoList = new ArrayList<>();
//			for (CustomerMaster customers : customersList) {
//				LoadOptionsDto loadDto = new LoadOptionsDto();
//				System.out.println("Customer Type ==>>" + customers.getCustomerType());
//				loadDto.setLabel(customers.getCustomerName());
//				loadDto.setValue(customers.getId());
//
//				dtoList.add(loadDto);
//			}
//		}
//	}
//	return dtoList;
//
//}
//
//public List<LoadOptionsDto> listCustomerByConsigneeID(Long id, String customerType) {
//	
//	List<CustomerMaster> listCustomerByConsigneeID = custMasterRepo.listCustomerByConsigneeID(id, customerType);
//	List<LoadOptionsDto> dtoList = new ArrayList<>();
//	 if (!listCustomerByConsigneeID.isEmpty()) {
//		   for (CustomerMaster consignees : listCustomerByConsigneeID) {
//			   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop
//
//	            loadDto.setLabel(consignees.getCustomerName());
//	            loadDto.setValue(consignees.getId());
//
//	            dtoList.add(loadDto); // Add each instance to the list
//	        }
//	 }
//	return dtoList;
//	
//	
//}
//
//public List<LoadOptionsDto> findByDealerId(Long dealerId) {
//	List<CustomerMaster> listCustomerBydealerID = custMasterRepo.findByDealerId(dealerId);
//	List<LoadOptionsDto> dtoList = new ArrayList<>();
//	 if (!listCustomerBydealerID.isEmpty()) {
//		   for (CustomerMaster customers : listCustomerBydealerID) {
//			   LoadOptionsDto loadDto = new LoadOptionsDto(); // Move inside the loop
//
//	            loadDto.setLabel(customers.getCustomerName());
//	            loadDto.setValue(customers.getId());
//
//	            dtoList.add(loadDto); // Add each instance to the list
//	        }
//	 }
//	return dtoList;
//}
//}
