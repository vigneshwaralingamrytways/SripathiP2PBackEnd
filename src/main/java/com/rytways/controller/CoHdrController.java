package com.rytways.controller;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.CustomerOrderPriceDTO;
import com.rytways.dto.LoadOptionsDto;
import com.rytways.dto.OrderEmailRequestDTO;
import com.rytways.model.CoDetail;
import com.rytways.model.CoHdr;
import com.rytways.model.SalesExeCustMapping;
import com.rytways.model.SoHdr;
import com.rytways.model.SoHdrOld;
import com.rytways.model.Users;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.SalesExeCustMappingRepo;
import com.rytways.repository.SoHdrRepo;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.service.CoHdrService;

@RestController
@RequestMapping("/api/orders")
public class CoHdrController {

	@Autowired
	private CoHdrService orderMasterService;
	@Autowired
	private SoHdrRepo orderMasterRepository;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private UserRepository userRepo;

	@Value("${spring.mail.username}")
	private String sender;

	@Autowired
	private SalesExeCustMappingRepo salesExeCustMappingRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@PostMapping("/create")
	public ResponseEntity<CoHdr> saveOrder(@RequestBody CoHdr orderMaster)
			throws UnsupportedEncodingException, MessagingException {
		orderMaster = orderMasterService.saveOrder(orderMaster);
		return new ResponseEntity<>(orderMaster, HttpStatus.OK);
	}

	@PutMapping("/update")
	public ResponseEntity<CoHdr> updateOrder(@RequestBody CoHdr orderMaster)
			throws UnsupportedEncodingException, MessagingException {
		orderMaster = orderMasterService.updateOrder(orderMaster);
		return new ResponseEntity<>(orderMaster, HttpStatus.OK);
	}

	@PutMapping("/updateOrderHdr")
	public ResponseEntity<CoHdr> updateOrderHdr(@RequestBody CoHdr orderMaster)
			throws UnsupportedEncodingException, MessagingException {
		orderMaster = orderMasterService.updateOrderHdr(orderMaster);
		return new ResponseEntity<>(orderMaster, HttpStatus.OK);
	}
	@PostMapping("/OrderPreviewPdf")
	public ResponseEntity<?> downloadOrderPreviewPdf(@RequestBody CoHdr coHdr) {
		try {
			byte[] pdfBytes = orderMasterService.reportForOrderPreview(coHdr);
			return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Order_Preview.pdf")
					.contentType(MediaType.APPLICATION_PDF).body(pdfBytes);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PutMapping("/updateOrderDetail")
	public ResponseEntity<CoHdr> updateOrderDetail(@RequestBody CoHdr orderMaster)
			throws UnsupportedEncodingException, MessagingException {
		orderMaster = orderMasterService.updateOrderDetail(orderMaster);
		return new ResponseEntity<>(orderMaster, HttpStatus.OK);
	}

	@PostMapping("/getConfirmedAndStpData")
	public ResponseEntity<List<CoHdr>> getConfirmedAndStpData(@RequestBody CoHdr coHdr) {
		List<CoHdr> orders = orderMasterService.getConfirmedAndStpData(coHdr.getOrderStatusIds());
		return new ResponseEntity<List<CoHdr>>(orders, HttpStatus.OK);
	}

	@PostMapping("/searchConfirmedAndStpData")
	public ResponseEntity<List<CoHdr>> searchConfirmedAndStpData(@RequestBody CoHdr coHdr) {
		List<CoHdr> orders = orderMasterService.searchConfirmedAndStpData(coHdr);
		return new ResponseEntity<List<CoHdr>>(orders, HttpStatus.OK);
	}

	@PostMapping("/getUnitWiseOrderForCustomer")
	public ResponseEntity<List<CoHdr>> getUnitWiseOrderForCustomer(@RequestBody CoHdr coHdr) {
		List<CoHdr> orders = orderMasterService.getUnitWiseOrderForCustomer(coHdr.getOrderStatusId());
		return new ResponseEntity<List<CoHdr>>(orders, HttpStatus.OK);
	}

	@PostMapping("/findByCoHdrId/{rowId}")
	public ResponseEntity<CoHdr> findByCoHdrId(@PathVariable Long rowId) {
		return new ResponseEntity<CoHdr>(orderMasterService.findByCoHdrId(rowId), HttpStatus.OK);
	}

	@PostMapping("/searchUnitWiseOrderDetailsForCustomer")
	public ResponseEntity<List<CoHdr>> searchUnitWiseOrderDetailsForCustomer(@RequestBody CoHdr ord) {
		List<CoHdr> options = orderMasterService.searchUnitWiseOrderDetailsForCustomer(ord);
		return new ResponseEntity<>(options, HttpStatus.OK);
	}

	@PostMapping("/getAllOrderForCustomer")
	public ResponseEntity<List<CoHdr>> getAllOrderForCustomer(@RequestBody CoHdr cohdr) {
		List<CoHdr> orders = new ArrayList<CoHdr>();
		if (cohdr.isViewAllOrders()) {
			LocalDate endDate = LocalDate.now();
			LocalDate startDate = endDate.minusMonths(1);
//			orders = coHdrRepo.findAllByStatusOrderByRowIdDesc(cohdr.getOrderStatusId());
			orders = coHdrRepo.findAllByStatusOrderByRowIdDesc(cohdr.getOrderStatusId(), startDate, endDate);
		} else
			orders = orderMasterService.getOrderByUserId(cohdr.getOrderStatusId());
		return new ResponseEntity<List<CoHdr>>(orders, HttpStatus.OK);
	}

	@PostMapping("/getLastWeekOrderForCustomer")
	public ResponseEntity<List<CoHdr>> getLastWeekOrderForCustomer(@RequestBody CoHdr cohdr) {

		LocalDate today = LocalDate.now();
		LocalDate lastWeekDate = today.minusDays(7);

		List<CoHdr> orders;

		if (cohdr.isViewAllOrders()) {
			orders = coHdrRepo.findByOrderStatusIdNotAndPurchaseDateBetweenOrderByRowIdDesc(5L, lastWeekDate, today);
		} else {
			orders = orderMasterService.getOrderByUserIdAndDateRange(5L, lastWeekDate, today);
		}

		return new ResponseEntity<>(orders, HttpStatus.OK);
	}

	@PostMapping("/getExportOrder")
	public ResponseEntity<List<CoHdr>> getExportOrder(@RequestBody CoHdr cohdr) {
		List<CoHdr> orders = new ArrayList<CoHdr>();
		orders = orderMasterService.getExportOrder(cohdr.getOrderType(), cohdr.getDnStatus());
		return new ResponseEntity<List<CoHdr>>(orders, HttpStatus.OK);
	}

	@PostMapping("/searchOrderDetailsForCustomer")
	public ResponseEntity<List<CoHdr>> searchOrderDetailsForCustomer(@RequestBody CoHdr ord) {
		List<CoHdr> options = orderMasterService.searchOrderDetailsForCustomer(ord);
		return new ResponseEntity<>(options, HttpStatus.OK);
	}

	@PostMapping("/approveOrder")
	public ResponseEntity<CoHdr> approveOrder(@RequestBody CoHdr cohdr) {
		return new ResponseEntity<CoHdr>(orderMasterService.approveOrder(cohdr), HttpStatus.OK);
	}

	@PostMapping("/confirmOrder")
	public ResponseEntity<CoHdr> confirmOrder(@RequestBody CoHdr cohdr) {
		return new ResponseEntity<CoHdr>(orderMasterService.confirmOrder(cohdr), HttpStatus.OK);
	}

	@PostMapping("/cancelOrder")
	public ResponseEntity<?> cancelOrder(@RequestBody CoHdr cohdr)
			throws UnsupportedEncodingException, MessagingException {
		try {
			return ResponseEntity.ok(orderMasterService.cancelOrder(cohdr));
		} catch (IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
		}
	}

	@PostMapping("/SoCancelOrder")
	public ResponseEntity<SoHdr> SoCancelOrder(@RequestBody SoHdr sohdr)
			throws UnsupportedEncodingException, MessagingException {
		return new ResponseEntity<SoHdr>(orderMasterService.SoCancelOrder(sohdr), HttpStatus.OK);
	}

	@PostMapping("/readyForProduction")
	public ResponseEntity<CoHdr> readyForProduction(@RequestBody CoHdr cohdr) {
		return new ResponseEntity<CoHdr>(orderMasterService.readyForProduction(cohdr), HttpStatus.OK);
	}

	@PostMapping("/sendToProduction")
	public ResponseEntity<CoHdr> sendToProduction(@RequestBody CoHdr sohdr) {
		return new ResponseEntity<CoHdr>(orderMasterService.sendToProduction(sohdr), HttpStatus.OK);
	}

	@PostMapping("/updatestatus")
	public ResponseEntity<CoHdr> updateStatus(@RequestBody CoHdr updatedOrderDetails) {
		try {
			CoHdr updatedOrder = orderMasterService.updateOrderStatus(updatedOrderDetails);
			return new ResponseEntity<CoHdr>(updatedOrder, HttpStatus.OK);
		} catch (EntityNotFoundException e) {
			return ResponseEntity.notFound().build();
		}
	}

	@PostMapping("/sendEmail")
	public ResponseEntity<Map<String, Object>> sendOrderMail(@RequestBody OrderEmailRequestDTO request)
			throws MessagingException, UnsupportedEncodingException {

		List<String> recipients = request.getToList();
		Map<String, Object> response = new HashMap<>();

		if (recipients == null || recipients.isEmpty()) {
			response.put("status", "error");
			response.put("message", "Recipient Email Id Not Found");
			return ResponseEntity.badRequest().body(response);
		}

		String subject = "Your Order is Confirmed - Order Summary";
		String htmlBody = request.getHtml().replace("{{logo}}",
				"<img src='cid:companyLogo' style='width:170px; height:80px;'/>");

		List<String> failedRecipients = new ArrayList<>();

		for (String recipient : recipients) {
			try {
				MimeMessage message = mailSender.createMimeMessage();
				MimeMessageHelper helper = new MimeMessageHelper(message, true);
				helper.setFrom(sender, "SRIPATHI");
				helper.setTo(recipient);
				helper.setSubject(subject);
				helper.setText(htmlBody, true);

				ClassPathResource logo = new ClassPathResource("static/logo.png");
				helper.addInline("companyLogo", logo);

				mailSender.send(message);

			} catch (Exception e) {
				failedRecipients.add(recipient);
				e.printStackTrace();
			}
		}

		if (failedRecipients.isEmpty()) {
			response.put("status", "success");
			response.put("message", "Email sent to all recipients successfully");
			return ResponseEntity.ok(response);
		} else {
			response.put("status", "error");
			response.put("message", "Failed to send email to: " + String.join(", ", failedRecipients));
			response.put("failedRecipients", failedRecipients);
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
		}
	}

	@PostMapping("/getValidSalesExeMail")
	public String getSalesExecutiveEmail(@RequestParam("dealerDirectCustomer") Long dealerDirectCustomer,
			@RequestParam("productCategoryId") Long productCategoryId, @RequestParam("unit") String unit) {
		// 1?? Get all userIds mapped for customer + productCategory
		List<SalesExeCustMapping> mappings = salesExeCustMappingRepo
				.findByCustomerIdAndProductCategoryId(dealerDirectCustomer, productCategoryId);
		List<Users> mappedUsers = mappings.stream().map(SalesExeCustMapping::getUser).filter(Objects::nonNull)
				.collect(Collectors.toList());

		// 2?? If no users mapped, return primary customer email
		if (mappedUsers == null || mappedUsers.isEmpty()) {
			return customerRepository.findById(dealerDirectCustomer).map(item -> item.getUser().getEmail())
					.orElse(null);
		}

		// 3?? If only one user found
		if (mappedUsers.size() == 1) {
			String email = mappedUsers.get(0).getEmail();
			if (email != null && !email.isEmpty()) {
				return email;
			} else {
				return customerRepository.findById(dealerDirectCustomer).map(item -> item.getUser().getEmail())
						.orElse(null);
			}
		}

		// 4?? If multiple users ? find the one whose machineName matches coDetailUnit
		for (Users user : mappedUsers) {
			String machineName = user.getMachineName();
			if (machineName != null && machineName.toLowerCase().contains(unit.toLowerCase())) {
				if (user.getEmail() != null && !user.getEmail().isEmpty()) {
					return user.getEmail();
				}
			}
		}

		// 5?? If still not found ? return primary Sales Exe email
		return customerRepository.findById(dealerDirectCustomer).map(item -> item.getUser().getEmail()).orElse(null);
	}

	@PostMapping("/excelReport")
	public ResponseEntity<StreamingResponseBody> excelReport(@RequestBody CoHdr coHdr) {
		StreamingResponseBody responseBody = orderMasterService.writeExcel(coHdr);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename = Order Register Excel Report.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM).body(responseBody);
	}

	// -----------------------SoHdr-------------------------------------------------------

	@PostMapping("/getAllOrder")
	public ResponseEntity<List<SoHdrOld>> getAllOrder() {
		List<SoHdrOld> orders = orderMasterRepository.findAll();
		return new ResponseEntity<List<SoHdrOld>>(orders, HttpStatus.OK);
	}

	@PostMapping("/all")
	public ResponseEntity<List<SoHdrOld>> getAllOrders(@RequestBody SoHdrOld ord) {
		List<SoHdrOld> orderMasters = null;
		String role = SecurityUtils.getRole();
		System.out.println("SecurityUtils.getRole()==>>" + role);

		if ("ROLE_ADMIN".equals(role)) {
			orderMasters = orderMasterService.fetchAllOrders();

		}

		else if ("ROLE_SALES".equals(role) || "ROLE_SALESMANAGER".equals(role)) {

			List<String> machineNames = new ArrayList<>(); // requestData.get("machineNames");
			User currentUser = SecurityUtils.getCurrentUser();

			String username = currentUser.getUsername();
			Optional<Users> userOptional = userRepo.findByUserName(username);

			if (userOptional.isPresent()) {
				String machineName = userOptional.get().getMachineName();
				String[] split = machineName.split(",");

				for (String name : split) {
					machineNames.add(name.trim()); // Add each machine name to the list
				}
				orderMasters = orderMasterService.getOrdersByMachineNames(machineNames);
			}
		} else {
			orderMasters = orderMasterService.getOrdersByUser();
		}

		return new ResponseEntity<>(orderMasters, HttpStatus.OK);
	}

	@PostMapping("/getOrdersByMachineNames")
	public ResponseEntity<List<SoHdrOld>> getOrdersByMachineNames(@RequestBody Map<String, List<String>> requestData) {
		List<String> machineNames = requestData.get("machineNames");
		List<SoHdrOld> orderMasters = orderMasterService.getOrdersByMachineNames(machineNames);
		return new ResponseEntity<>(orderMasters, HttpStatus.OK);
	}

	@PostMapping("/searchOrderDetails")
	public ResponseEntity<List<SoHdrOld>> searchOrders(@RequestBody SoHdrOld ord) {
		String username = SecurityUtils.getCurrentUser().getUsername();
		String role = SecurityUtils.getRole();
		Users createdBy = userRepo.findByUserName(username).orElse(null);

		List<SoHdrOld> options;
		if ("ROLE_ADMIN".equals(role) || "ROLE_HO".equals(role) || "ROLE_MANAGEMENT".equals(role)) {
			options = orderMasterService.getOrderDetails(ord, null);
		} else {
			options = orderMasterService.getOrderDetails(ord, createdBy.getUserId());
		}

		return new ResponseEntity<>(options, HttpStatus.OK);
	}

	@GetMapping("/{orderId}")
	public ResponseEntity<SoHdrOld> getOrderById(@PathVariable Long orderId) {
		Optional<SoHdrOld> orderMasterOptional = orderMasterService.getOrderById(orderId);

		return orderMasterOptional.map(orderMaster -> new ResponseEntity<>(orderMaster, HttpStatus.OK))
				.orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	@PostMapping("/updateOrderNo")
	public ResponseEntity<CoHdr> updateOrderNo(@RequestBody CoHdr cohdr) {
		return new ResponseEntity<CoHdr>(orderMasterService.updateOrderNo(cohdr), HttpStatus.OK);
	}

	@PostMapping("/getOrderStatus")
	public ResponseEntity<List<LoadOptionsDto>> getOrderStatus() {
		List<LoadOptionsDto> orderStatus = orderMasterService.getOrderStatus();
		return new ResponseEntity<>(orderStatus, HttpStatus.OK);
	}

	@PostMapping("/getBasicPrice")
	public ResponseEntity<List<CoDetail>> getBasicPriceForOrder(@RequestBody CustomerOrderPriceDTO dto) {
		return new ResponseEntity<List<CoDetail>>(orderMasterService.getBasicPriceForOrder(dto), HttpStatus.OK);
	}
}
