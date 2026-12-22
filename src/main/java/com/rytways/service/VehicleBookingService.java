package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.dto.BookedDispatchDetailDTO;
import com.rytways.dto.VehicleBookingDTO;
import com.rytways.model.DispatchGateEntry;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.SequenceNoForVehicleBooking;
import com.rytways.model.VehicleBookingDetails;
import com.rytways.model.VehicleBookingHdr;
import com.rytways.repository.DispatchGateEntryRepository;
import com.rytways.repository.DispatchOrderHdrRepo;
import com.rytways.repository.SequenceNoForVehicleBookingRepo;
import com.rytways.repository.VehicleBookingDetailsRepo;
import com.rytways.repository.VehicleBookingHdrRepo;
import com.rytways.specifications.VehicleBookingHdrSpecification;

@Service
public class VehicleBookingService {
	@Autowired
	private SequenceNoForVehicleBookingRepo sequenceNoForVehicleBookingRepo;
	@Autowired
	private VehicleBookingHdrRepo vehicleBookingHdrRepo;

	@Autowired
	private VehicleBookingDetailsRepo vehicleBookingDetailsRepo;

	@Autowired
	private DispatchOrderHdrRepo dispatchOrderHdrRepo;

	@Autowired
	private DispatchGateEntryRepository dispatchGateEntryRepo;

	public VehicleBookingHdr setStatus(VehicleBookingHdr vehicleBookingHdr) {
		try {
			VehicleBookingHdr vehBookingHdr = vehicleBookingHdrRepo.findById(vehicleBookingHdr.getVehicleBookingHdrId())
					.orElseThrow(() -> new RuntimeException(
							"there is no vehHdr with this id:" + vehicleBookingHdr.getVehicleBookingHdrId()));
			vehBookingHdr.setVehicleBookingStatusId(vehicleBookingHdr.getVehicleBookingStatusId());

			return vehicleBookingHdrRepo.save(vehBookingHdr);
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error :" + root.getMessage(), e);

		}

	}

	@Transactional
	public void deleteVehicleBookingAndDetails(Long vehicleBookingHdrId) {
		try {
			if (vehicleBookingHdrId == null) {
				throw new IllegalArgumentException("vehicleBookingHdrId cannot be null");
			}

			VehicleBookingHdr bookingHdr = vehicleBookingHdrRepo.findById(vehicleBookingHdrId).orElseThrow(
					() -> new RuntimeException("VehicleBookingHdr not found with id: " + vehicleBookingHdrId));

			if (bookingHdr.getVehicleBookingDetails() != null && !bookingHdr.getVehicleBookingDetails().isEmpty()) {
				List<VehicleBookingDetails> detailsToDelete = new ArrayList<>(bookingHdr.getVehicleBookingDetails());

				for (VehicleBookingDetails det : detailsToDelete) {
					Long doHdrId = det.getDispatchOrderHdrId();
					if (doHdrId != null) {
						DispatchOrderHdr doHdr = det.getDispatchOrderHdr() != null ? det.getDispatchOrderHdr()
								: dispatchOrderHdrRepo.findById(doHdrId).orElse(null);

						if (doHdr != null) {
							doHdr.setIsVehicleBooked("No");
							doHdr.setDispatchStatusId(1L);
							dispatchOrderHdrRepo.save(doHdr);
						}
					}
				}

				bookingHdr.getVehicleBookingDetails().clear();
				vehicleBookingDetailsRepo.deleteAll(detailsToDelete);
				vehicleBookingDetailsRepo.flush();
			}

			vehicleBookingHdrRepo.delete(bookingHdr);
			vehicleBookingHdrRepo.flush();
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error :" + root.getMessage(), e);

		}
	}

//	@Transactional(readOnly = true)
	public VehicleBookingHdr getbookingDetails(Long vehicleBookingHdrId) {
		try {
			VehicleBookingHdr selctedBooking = vehicleBookingHdrRepo.findByIdWithDetails(vehicleBookingHdrId)
					.orElseThrow(() -> new RuntimeException(
							"vehicleBookingHd is not  found with this id: " + vehicleBookingHdrId));
//			VehicleBookingHdr selctedBooking = selctedBookingOpt.get();
			return selctedBooking;
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error :" + root.getMessage(), e);

		}
	}

	public List<VehicleBookingHdr> getAllBookingHdr() {

		return vehicleBookingHdrRepo.findAll();
	}

	public List<VehicleBookingHdr> getVehicleBookingHdrInvoiced() {

//		return vehicleBookingHdrRepo.getVehicleBookingHdrInvoiced();
		List<VehicleBookingHdr> list = vehicleBookingHdrRepo.getVehicleBookingHdrInvoiced();

		for (VehicleBookingHdr hdr : list) {
			DispatchGateEntry gateEntry = dispatchGateEntryRepo.findByVehicleBookingHdrId(hdr.getVehicleBookingHdrId())
					.orElse(null);
			hdr.setDispatchGateEntry(gateEntry);
		}

		return list;
	}
	public List<VehicleBookingHdr> searchVehicleBookings(VehicleBookingHdr filter) {
		String title = filter.getActivityTitle() != null ? filter.getActivityTitle().trim().toLowerCase() : "";

		List<VehicleBookingHdr> baseList;
		if (title.equals("prepare gate pass")) {
			baseList = getVehicleBookingHdrInvoiced();
		} else if (title.equals("approve gate pass")) {
			baseList = getVehicleBookingHdrForApproval();
		} else {
			baseList = getVehicleBookingHdrNonInvoiced();
		}

		Set<Long> allowedIds = baseList.stream()
				.map(VehicleBookingHdr::getVehicleBookingHdrId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

		if (allowedIds.isEmpty()) {
			return new ArrayList<>();
		}

		Specification<VehicleBookingHdr> spec = Specification
				.where(VehicleBookingHdrSpecification.vehicleBookingNo(filter.getVehicleBookingNo()))
				.and(VehicleBookingHdrSpecification.bookingFromDate(filter.getFromDate()))
				.and(VehicleBookingHdrSpecification.bookingTillDate(filter.getToDate()))
				.and(VehicleBookingHdrSpecification.unit(filter.getUnit()))
				.and(VehicleBookingHdrSpecification.vehicleTypeMasterId(filter.getVehicleTypeMasterId()))
				.and(VehicleBookingHdrSpecification.vehicleNumber(filter.getVehicleNumber()))
				.and(VehicleBookingHdrSpecification.vehicleBookingStatusId(filter.getVehicleBookingStatusId()))
				.and(VehicleBookingHdrSpecification.destination(filter.getDestination()))
				.and((root, query, builder) -> root.get("vehicleBookingHdrId").in(allowedIds));

		return vehicleBookingHdrRepo.findAll(spec);
	}

	public List<VehicleBookingHdr> getVehicleBookingHdrForApproval() {
		List<VehicleBookingHdr> list = vehicleBookingHdrRepo.getVehicleBookingHdrForApproval();

		for (VehicleBookingHdr hdr : list) {
			DispatchGateEntry gateEntry = dispatchGateEntryRepo.findByVehicleBookingHdrId(hdr.getVehicleBookingHdrId())
					.orElse(null);
			hdr.setDispatchGateEntry(gateEntry);
		}

		return list;
	}

	@Transactional
	public VehicleBookingHdr sendForApproval(DispatchGateEntry req) {
		if (req == null || req.getVehicleBookingHdrId() == null) {
			throw new IllegalArgumentException("vehicleBookingHdrId cannot be null");
		}

		VehicleBookingHdr hdr = vehicleBookingHdrRepo.findById(req.getVehicleBookingHdrId()).orElseThrow(
				() -> new RuntimeException("VehicleBookingHdr not found with id: " + req.getVehicleBookingHdrId()));

		hdr.setVehicleBookingStatusId(10L);

		return vehicleBookingHdrRepo.save(hdr);
	}

	public List<VehicleBookingHdr> getVehicleBookingHdrNonInvoiced() {
		try {
			LocalDate today = LocalDate.now();
			LocalDateTime todayStart = today.atStartOfDay();
			LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();
			LocalDateTime yesterdayStart = today.minusDays(1).atStartOfDay();
			return vehicleBookingHdrRepo.getVehicleBookingHdrNonInvoiced(today, todayStart, tomorrowStart,
					yesterdayStart);

		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error :" + root.getMessage(), e);

		}

	}

	public List<VehicleBookingDTO> getAllBooking() {
		List<VehicleBookingHdr> allVehBooked = vehicleBookingHdrRepo.findAll();
		List<VehicleBookingDTO> vehicleBookingDTOs = new ArrayList<VehicleBookingDTO>();
		for (VehicleBookingHdr vehBook : allVehBooked) {
			VehicleBookingDTO vehicleBookingDTO = new VehicleBookingDTO();
			vehicleBookingDTO.setCapacity(vehBook.getCapacity() != null ? vehBook.getCapacity() : BigDecimal.ZERO);
			vehicleBookingDTO.setCharges(vehBook.getCharges() != null ? vehBook.getCharges() : BigDecimal.ZERO);
			vehicleBookingDTO.setIsDispatchOrdered(vehBook.getIsDispatchOrdered());
//			vehicleBookingDTO.setCustomerName(
//					vehBook.getDispatchOrderHdr() != null && vehBook.getDispatchOrderHdr().getCustomerMaster() != null
//							? vehBook.getDispatchOrderHdr().getCustomerMaster().getCustomerName()
//							: "");
			vehicleBookingDTO.setDeliveryAddress(vehBook.getDeliveryAddress());
//			vehicleBookingDTO.setDispatchDate(vehBook.getDispatchDate() != null ? vehBook.getDispatchDate() : null);
//			vehicleBookingDTO.setDispatchNo(vehBook.getDispatchNo());
			vehicleBookingDTO.setDriverContact(vehBook.getDriverContact());
			vehicleBookingDTO.setPickUpAddress(vehBook.getPickUpAddress());
			vehicleBookingDTO.setStatusName(
					vehBook.getVehicleBookingStatus() != null ? vehBook.getVehicleBookingStatus().getStatusName() : "");
			vehicleBookingDTO.setTransportName(vehBook.getTransportName());
			vehicleBookingDTO.setVehicleBookingDate(
					vehBook.getVehicleBookingDate() != null ? vehBook.getVehicleBookingDate() : null);
			vehicleBookingDTO.setVehicleBookingHdrId(
					vehBook.getVehicleBookingHdrId() != null ? vehBook.getVehicleBookingHdrId() : null);
			vehicleBookingDTO.setVehicleBookingNo(vehBook.getVehicleBookingNo());
			vehicleBookingDTO.setVehicleNumber(vehBook.getVehicleNumber());
			vehicleBookingDTO.setVehicleType(
					vehBook.getVehicleTypeMaster() != null ? vehBook.getVehicleTypeMaster().getVehicleType() : "");
//			vehicleBookingStatus
//			vehicleBookingDTO.setVehicleBookingStatus(null);
			vehicleBookingDTOs.add(vehicleBookingDTO);
		}
		return vehicleBookingDTOs;
	}

//	public VehicleBooking bookVehicle(VehicleBooking vehicleBooking) {
////		vehicleBooking
//		String vehicleBookNo = getNextVehicleBookingNo(LocalDate.now());
//		vehicleBooking.setVehicleBookingNo(vehicleBookNo);
//		vehicleBooking.setVehicleBookingStatusId(1l);
//		return VehicleBookingRepo.save(vehicleBooking);
//
//	}

	public List<VehicleBookingDTO> getUnLoadedVehicle() {
		List<VehicleBookingHdr> allVehBooked = vehicleBookingHdrRepo.getVehicleBookingHdrUnLoaded();
		List<VehicleBookingDTO> vehicleBookingDTOs = new ArrayList<VehicleBookingDTO>();
		for (VehicleBookingHdr vehBook : allVehBooked) {
			VehicleBookingDTO vehicleBookingDTO = new VehicleBookingDTO();
			vehicleBookingDTO.setCapacity(vehBook.getCapacity() != null ? vehBook.getCapacity() : BigDecimal.ZERO);
			vehicleBookingDTO.setCharges(vehBook.getCharges() != null ? vehBook.getCharges() : BigDecimal.ZERO);
			vehicleBookingDTO.setIsDispatchOrdered(vehBook.getIsDispatchOrdered());
//			vehicleBookingDTO.setCustomerName(
//					vehBook.getDispatchOrderHdr() != null && vehBook.getDispatchOrderHdr().getCustomerMaster() != null
//							? vehBook.getDispatchOrderHdr().getCustomerMaster().getCustomerName()
//							: "");
			vehicleBookingDTO.setDeliveryAddress(vehBook.getDeliveryAddress());
//			vehicleBookingDTO.setDispatchDate(vehBook.getDispatchDate() != null ? vehBook.getDispatchDate() : null);
//			vehicleBookingDTO.setDispatchNo(vehBook.getDispatchNo());
			vehicleBookingDTO.setDriverContact(vehBook.getDriverContact());
			vehicleBookingDTO.setPickUpAddress(vehBook.getPickUpAddress());
			vehicleBookingDTO.setStatusName(
					vehBook.getVehicleBookingStatus() != null ? vehBook.getVehicleBookingStatus().getStatusName() : "");
			vehicleBookingDTO.setTransportName(vehBook.getTransportName());
			vehicleBookingDTO.setVehicleBookingDate(
					vehBook.getVehicleBookingDate() != null ? vehBook.getVehicleBookingDate() : null);
			vehicleBookingDTO.setVehicleBookingHdrId(
					vehBook.getVehicleBookingHdrId() != null ? vehBook.getVehicleBookingHdrId() : null);
			vehicleBookingDTO.setVehicleBookingNo(vehBook.getVehicleBookingNo());
			vehicleBookingDTO.setVehicleNumber(vehBook.getVehicleNumber());
			vehicleBookingDTO.setVehicleType(
					vehBook.getVehicleTypeMaster() != null ? vehBook.getVehicleTypeMaster().getVehicleType() : "");
//			vehicleBookingStatus
//			vehicleBookingDTO.setVehicleBookingStatus(null);
			vehicleBookingDTOs.add(vehicleBookingDTO);
		}
		return vehicleBookingDTOs;
	}

	public List<VehicleBookingDTO> getLoadedVehicle() {
		List<VehicleBookingHdr> allVehBooked = vehicleBookingHdrRepo.getVehicleBookingHdrLoaded();
		List<VehicleBookingDTO> vehicleBookingDTOs = new ArrayList<VehicleBookingDTO>();
		for (VehicleBookingHdr vehBook : allVehBooked) {
			VehicleBookingDTO vehicleBookingDTO = new VehicleBookingDTO();
			vehicleBookingDTO.setCapacity(vehBook.getCapacity() != null ? vehBook.getCapacity() : BigDecimal.ZERO);
			vehicleBookingDTO.setCharges(vehBook.getCharges() != null ? vehBook.getCharges() : BigDecimal.ZERO);
			vehicleBookingDTO.setIsDispatchOrdered(vehBook.getIsDispatchOrdered());
//			vehicleBookingDTO.setCustomerName(
//					vehBook.getDispatchOrderHdr() != null && vehBook.getDispatchOrderHdr().getCustomerMaster() != null
//							? vehBook.getDispatchOrderHdr().getCustomerMaster().getCustomerName()
//							: "");
			vehicleBookingDTO.setDeliveryAddress(vehBook.getDeliveryAddress());
//			vehicleBookingDTO.setDispatchDate(vehBook.getDispatchDate() != null ? vehBook.getDispatchDate() : null);
//			vehicleBookingDTO.setDispatchNo(vehBook.getDispatchNo());
			vehicleBookingDTO.setDriverContact(vehBook.getDriverContact());
			vehicleBookingDTO.setPickUpAddress(vehBook.getPickUpAddress());
			vehicleBookingDTO.setStatusName(
					vehBook.getVehicleBookingStatus() != null ? vehBook.getVehicleBookingStatus().getStatusName() : "");
			vehicleBookingDTO.setTransportName(vehBook.getTransportName());
			vehicleBookingDTO.setVehicleBookingDate(
					vehBook.getVehicleBookingDate() != null ? vehBook.getVehicleBookingDate() : null);
			vehicleBookingDTO.setVehicleBookingHdrId(
					vehBook.getVehicleBookingHdrId() != null ? vehBook.getVehicleBookingHdrId() : null);
			vehicleBookingDTO.setVehicleBookingNo(vehBook.getVehicleBookingNo());
			vehicleBookingDTO.setVehicleNumber(vehBook.getVehicleNumber());
			vehicleBookingDTO.setVehicleType(
					vehBook.getVehicleTypeMaster() != null ? vehBook.getVehicleTypeMaster().getVehicleType() : "");
//			vehicleBookingStatus
//			vehicleBookingDTO.setVehicleBookingStatus(null);
			vehicleBookingDTOs.add(vehicleBookingDTO);
		}
		return vehicleBookingDTOs;
	}

	@Transactional
	public VehicleBookingHdr bookVehicle(VehicleBookingHdr bookingHdr) {
		List<VehicleBookingDetails> incomingDetails = bookingHdr.getVehicleBookingDetails();
		bookingHdr.setVehicleBookingDetails(null);
		String vehicleBookNo = getNextVehicleBookingNo(LocalDate.now());
		bookingHdr.setVehicleBookingNo(vehicleBookNo);
		bookingHdr.setVehicleBookingDate(LocalDate.now());
		bookingHdr.setVehicleBookingStatusId(1L);
		VehicleBookingHdr savedHdr = vehicleBookingHdrRepo.save(bookingHdr);

		List<VehicleBookingDetails> savedDetailsList = new ArrayList<>();
		if (incomingDetails != null) {
			for (VehicleBookingDetails det : incomingDetails) {
				det.setVehicleBookingHdrId(savedHdr.getVehicleBookingHdrId());
				if (det.getDispatchOrderHdrId() != null) {
					DispatchOrderHdr hdr = dispatchOrderHdrRepo.findById(det.getDispatchOrderHdrId()).orElseThrow(
							() -> new RuntimeException("DispatchOrderHdr not found: " + det.getDispatchOrderHdrId()));
					det.setDispatchNo(hdr.getDispatchNo());
					det.setDispatchDate(hdr.getDispatchDate());
				}
				savedDetailsList.add(vehicleBookingDetailsRepo.save(det));
			}
		}

		savedHdr.setVehicleBookingDetails(savedDetailsList);
		return vehicleBookingHdrRepo.save(savedHdr);
	}

	@Transactional
	public VehicleBookingHdr updateVehicle(VehicleBookingHdr bookingHdr) {
		if (bookingHdr.getVehicleBookingHdrId() == null) {
			throw new RuntimeException("VehicleBookingHdrId cannot be null for update");
		}

		VehicleBookingHdr existingHdr = vehicleBookingHdrRepo.findById(bookingHdr.getVehicleBookingHdrId()).orElseThrow(
				() -> new RuntimeException("VehicleBookingHdr not found: " + bookingHdr.getVehicleBookingHdrId()));

		List<VehicleBookingDetails> incomingDetails = bookingHdr.getVehicleBookingDetails();

		existingHdr
				.setVehicleBookingDate(bookingHdr.getVehicleBookingDate() != null ? bookingHdr.getVehicleBookingDate()
						: existingHdr.getVehicleBookingDate());
		existingHdr.setVehicleBookingStatusId(
				bookingHdr.getVehicleBookingStatusId() != null ? bookingHdr.getVehicleBookingStatusId()
						: existingHdr.getVehicleBookingStatusId());
		existingHdr.setVehicleTypeMasterId(bookingHdr.getVehicleTypeMasterId());
		existingHdr.setVehicleNumber(bookingHdr.getVehicleNumber());
		existingHdr.setCapacity(bookingHdr.getCapacity());

		existingHdr.setCharges(bookingHdr.getCharges());
		existingHdr.setDriverContact(bookingHdr.getDriverContact());
		existingHdr.setTransportName(bookingHdr.getTransportName());
		existingHdr.setPickUpAddress(bookingHdr.getPickUpAddress());
		existingHdr.setDeliveryAddress(bookingHdr.getDeliveryAddress());
		existingHdr.setRemarks(bookingHdr.getRemarks());
		existingHdr.setIsDispatchOrdered(bookingHdr.getIsDispatchOrdered());
		existingHdr.setIsInvoiced(bookingHdr.getIsInvoiced());
		existingHdr.setIsLoaded(bookingHdr.getIsLoaded());
		existingHdr.setDestination(bookingHdr.getDestination());
		List<VehicleBookingDetails> targetDetails = existingHdr.getVehicleBookingDetails();
		if (targetDetails == null) {
			targetDetails = new ArrayList<>();
			existingHdr.setVehicleBookingDetails(targetDetails);
		}
		targetDetails.clear();

		if (incomingDetails != null) {
			for (VehicleBookingDetails det : incomingDetails) {
				det.setVehicleBookingHdrId(existingHdr.getVehicleBookingHdrId());
				if (det.getDispatchOrderHdrId() != null) {
					DispatchOrderHdr hdr = dispatchOrderHdrRepo.findById(det.getDispatchOrderHdrId()).orElseThrow(
							() -> new RuntimeException("DispatchOrderHdr not found: " + det.getDispatchOrderHdrId()));
					det.setDispatchNo(hdr.getDispatchNo());
					det.setDispatchDate(hdr.getDispatchDate());
				}
				targetDetails.add(det);
			}
		}

		return vehicleBookingHdrRepo.save(existingHdr);
	}

	@Transactional
	public VehicleBookingHdr addDispatchOrdersToBooking(Long vehicleBookingHdrId, List<Long> dispatchOrderHdrIds) {

		try {
			VehicleBookingHdr hdr = vehicleBookingHdrRepo.findById(vehicleBookingHdrId)

					.orElseThrow(() -> new RuntimeException("VehicleBookingHdr not found: " + vehicleBookingHdrId));

			List<VehicleBookingDetails> currentDetails = hdr.getVehicleBookingDetails();
			if (currentDetails == null) {
				currentDetails = new ArrayList<>();
				hdr.setVehicleBookingDetails(currentDetails);
			}

			if (dispatchOrderHdrIds != null) {
				for (Long doHdrId : dispatchOrderHdrIds) {
					DispatchOrderHdr doHdr = dispatchOrderHdrRepo.findById(doHdrId)
							.orElseThrow(() -> new RuntimeException("DispatchOrderHdr not found: " + doHdrId));
					doHdr.setIsVehicleBooked("Yes");
					doHdr.setDispatchStatusId(3L);// booked
					dispatchOrderHdrRepo.save(doHdr);
					VehicleBookingDetails det = new VehicleBookingDetails();
					det.setVehicleBookingHdrId(hdr.getVehicleBookingHdrId());
					det.setDispatchOrderHdrId(doHdr.getDispatchOrderHdrId());
					det.setDispatchNo(doHdr.getDispatchNo());
					det.setDispatchDate(doHdr.getDispatchDate());
					currentDetails.add(vehicleBookingDetailsRepo.save(det));
				}
			}
			hdr.setIsDispatchOrdered("Yes");
			return vehicleBookingHdrRepo.save(hdr);
		} catch (Exception e) {
			throw new RuntimeException("error:" + e.getMessage());
		}
	}

	public String getNextVehicleBookingNo(LocalDate date) {
		if (date == null) {
			date = LocalDate.now();
		}
		String yearStr = getFinancialYear(date);

		SequenceNoForVehicleBooking sequence = sequenceNoForVehicleBookingRepo.findByFinancialYear(yearStr)
				.orElseGet(() -> {
					SequenceNoForVehicleBooking newSeq = new SequenceNoForVehicleBooking();
					newSeq.setFinancialYear(yearStr);
					newSeq.setSequenceNo(0l);
					newSeq.setLength(4l);
					newSeq.setPrefix("VB");
					return newSeq;
				});

		long newSequenceNo = sequence.getSequenceNo() + 1;
		sequence.setSequenceNo(newSequenceNo);
		sequenceNoForVehicleBookingRepo.save(sequence);
		return String.format("%s-%s-%0" + sequence.getLength() + "d", sequence.getPrefix(), yearStr, newSequenceNo);
	}

	private String getFinancialYear(LocalDate date) {
		if (date == null) {
			date = LocalDate.now();
		}
		int year = date.getYear();
		int month = date.getMonthValue();

		int startYear;
		int endYear;

		if (month >= 4) { // April to December
			startYear = year;
			endYear = year + 1;
		} else { // January to March
			startYear = year - 1;
			endYear = year;
		}

		return String.format("%02d-%02d", startYear % 100, endYear % 100);
	}

//	public List<DispatchOrderDetails> getBookedDispatchDetailsByBookingId(Long vehicleBookingHdrId) {
//		VehicleBookingHdr bookingHdr = vehicleBookingHdrRepo.findById(vehicleBookingHdrId)
//				.orElseThrow(() -> new RuntimeException("VehicleBookingHdr not found: " + vehicleBookingHdrId));
//
//		List<DispatchOrderDetails> result = new ArrayList<>();
//		if (bookingHdr.getVehicleBookingDetails() == null) {
//			return result;
//		}
//
//		for (VehicleBookingDetails vbd : bookingHdr.getVehicleBookingDetails()) {
//			DispatchOrderHdr doHdr = vbd.getDispatchOrderHdr();
//			if (doHdr == null && vbd.getDispatchOrderHdrId() != null) {
//				doHdr = dispatchOrderHdrRepo.findById(vbd.getDispatchOrderHdrId()).orElse(null);
//			}
//			if (doHdr != null && doHdr.getDispatchOrderDetails() != null) {
//				result.addAll(doHdr.getDispatchOrderDetails());
//			}
//		}
//		return result;
//	}

	public List<DispatchOrderHdr> getEditDispatchOrdersByBookingId(Long vehicleBookingHdrId) {
		VehicleBookingHdr bookingHdr = vehicleBookingHdrRepo.findById(vehicleBookingHdrId)
				.orElseThrow(() -> new RuntimeException("VehicleBookingHdr not found: " + vehicleBookingHdrId));

		List<Long> bookedIds = new ArrayList<>();
		List<DispatchOrderHdr> mergedDos = new ArrayList<>();

		if (bookingHdr.getVehicleBookingDetails() != null) {
			for (VehicleBookingDetails vbd : bookingHdr.getVehicleBookingDetails()) {
				Long hdrId = vbd.getDispatchOrderHdrId();
				if (hdrId != null && !bookedIds.contains(hdrId)) {
					bookedIds.add(hdrId);
					DispatchOrderHdr doHdr = vbd.getDispatchOrderHdr() != null ? vbd.getDispatchOrderHdr()
							: dispatchOrderHdrRepo.findById(hdrId).orElse(null);
					if (doHdr != null) {
						mergedDos.add(doHdr);
					}
				}
			}
		}

		for (DispatchOrderHdr doItem : dispatchOrderHdrRepo.findAllByIsVehicleBookedDesc()) {
			if (!bookedIds.contains(doItem.getDispatchOrderHdrId())
					&& !"Yes".equalsIgnoreCase(doItem.getIsVehicleBooked())) {
				mergedDos.add(doItem);
			}
		}
		return mergedDos;
	}

	public List<BookedDispatchDetailDTO> getBookedDispatchDetailsByBookingId(Long vehicleBookingHdrId) {
		try {
			VehicleBookingHdr bookingHdr = vehicleBookingHdrRepo.getVehicleBookingHdrForLoad(vehicleBookingHdrId)
					.orElseThrow(
							() -> new RuntimeException("VehicleBookingHdr not found for Load: " + vehicleBookingHdrId));

			List<BookedDispatchDetailDTO> list = new ArrayList<>();
			if (bookingHdr.getVehicleBookingDetails() == null) {
				return list;
			}

			for (VehicleBookingDetails vbd : bookingHdr.getVehicleBookingDetails()) {
				DispatchOrderHdr doHdr = vbd.getDispatchOrderHdr();
				if (doHdr == null && vbd.getDispatchOrderHdrId() != null) {
					doHdr = dispatchOrderHdrRepo.findById(vbd.getDispatchOrderHdrId()).orElse(null);
				}
				if (doHdr == null || doHdr.getDispatchOrderDetails() == null) {
					continue;
				}

				String custName = doHdr.getCustomerMaster() != null ? doHdr.getCustomerMaster().getCustomerName() : "";

				for (DispatchOrderDetails det : doHdr.getDispatchOrderDetails()) {
					if ("Yes".equalsIgnoreCase(det.getIsLoaded())) {
						continue;
					}
					BookedDispatchDetailDTO dto = new BookedDispatchDetailDTO();
					dto.setDispatchOrderDetailsId(det.getDispatchOrderDetailsId());
					dto.setDispatchOrderHdrId(doHdr.getDispatchOrderHdrId());
					dto.setDispatchNo(doHdr.getDispatchNo() != null ? doHdr.getDispatchNo() : "");
					dto.setDispatchDate(doHdr.getDispatchDate() != null ? doHdr.getDispatchDate() : null);
					dto.setCustomer(custName);
					dto.setPoNumber(det.getPoNumber());
					dto.setOrderId(det.getOrderId());

					BigDecimal ordQty = det.getQuantity() != null ? det.getQuantity() : BigDecimal.ZERO;
					dto.setOrderQty(ordQty);

					String prodName = det.getProductQuality() != null ? det.getProductQuality()
							: (det.getProduct() != null ? det.getProduct().getQuality() : "");
					dto.setProduct(prodName);

					dto.setGsm(det.getGsm());
					dto.setSize(det.getSize());
					dto.setSizeA(det.getSizeA());
					dto.setSizeB(det.getSizeB());

					BigDecimal bQty = BigDecimal.ZERO;
					BigDecimal mQty = BigDecimal.ZERO;
					BigDecimal fQty = BigDecimal.ZERO;
					if (det.getDispatchOrderLoadPosition() != null) {
						bQty = det.getDispatchOrderLoadPosition().getBackQty() != null
								? det.getDispatchOrderLoadPosition().getBackQty()
								: BigDecimal.ZERO;
						mQty = det.getDispatchOrderLoadPosition().getMiddleQty() != null
								? det.getDispatchOrderLoadPosition().getMiddleQty()
								: BigDecimal.ZERO;
						fQty = det.getDispatchOrderLoadPosition().getFrontQty() != null
								? det.getDispatchOrderLoadPosition().getFrontQty()
								: BigDecimal.ZERO;
					}

					BigDecimal doQty = bQty.add(mQty).add(fQty);
					BigDecimal balQty = det.getBalanceQty() != null ? det.getBalanceQty() : ordQty.subtract(doQty);

					dto.setBackQty(bQty);
					dto.setMiddleQty(mQty);
					dto.setFrontQty(fQty);
					dto.setDoQty(doQty);
					dto.setBalanceQty(balQty);

					list.add(dto);
				}
			}
			return list;
		} catch (Exception e) {
			throw new RuntimeException(" error:" + e.getMessage());
		}
	}

//	
	public List<BookedDispatchDetailDTO> getBookedDispatchDetailsForLoadedByBookingId(Long vehicleBookingHdrId) {
		try {
			VehicleBookingHdr bookingHdr = vehicleBookingHdrRepo.getVehicleBookingHdrForLoaded(vehicleBookingHdrId)
					.orElseThrow(() -> new RuntimeException(
							"VehicleBookingHdr not found for Loaded: " + vehicleBookingHdrId));

			List<BookedDispatchDetailDTO> list = new ArrayList<>();
			if (bookingHdr.getVehicleBookingDetails() == null) {
				return list;
			}

			for (VehicleBookingDetails vbd : bookingHdr.getVehicleBookingDetails()) {
				DispatchOrderHdr doHdr = vbd.getDispatchOrderHdr();
				if (doHdr == null && vbd.getDispatchOrderHdrId() != null) {
					doHdr = dispatchOrderHdrRepo.findById(vbd.getDispatchOrderHdrId()).orElse(null);
				}
				if (doHdr == null || doHdr.getDispatchOrderDetails() == null) {
					continue;
				}

				String custName = doHdr.getCustomerMaster() != null ? doHdr.getCustomerMaster().getCustomerName() : "";

				for (DispatchOrderDetails det : doHdr.getDispatchOrderDetails()) {
					if ("Yes".equalsIgnoreCase(det.getIsLoaded())) {
						continue;
					}
					BookedDispatchDetailDTO dto = new BookedDispatchDetailDTO();
					dto.setDispatchOrderDetailsId(det.getDispatchOrderDetailsId());
					dto.setDispatchOrderHdrId(doHdr.getDispatchOrderHdrId());
					dto.setDispatchNo(doHdr.getDispatchNo() != null ? doHdr.getDispatchNo() : "");
					dto.setDispatchDate(doHdr.getDispatchDate() != null ? doHdr.getDispatchDate() : null);
					dto.setCustomer(custName);
					dto.setPoNumber(det.getPoNumber());
					dto.setOrderId(det.getOrderId());

					BigDecimal ordQty = det.getQuantity() != null ? det.getQuantity() : BigDecimal.ZERO;
					dto.setOrderQty(ordQty);

					String prodName = det.getProductQuality() != null ? det.getProductQuality()
							: (det.getProduct() != null ? det.getProduct().getQuality() : "");
					dto.setProduct(prodName);

					dto.setGsm(det.getGsm());
					dto.setSize(det.getSize());
					dto.setSizeA(det.getSizeA());
					dto.setSizeB(det.getSizeB());

					BigDecimal bQty = BigDecimal.ZERO;
					BigDecimal mQty = BigDecimal.ZERO;
					BigDecimal fQty = BigDecimal.ZERO;
					if (det.getDispatchOrderLoadPosition() != null) {
						bQty = det.getDispatchOrderLoadPosition().getBackQty() != null
								? det.getDispatchOrderLoadPosition().getBackQty()
								: BigDecimal.ZERO;
						mQty = det.getDispatchOrderLoadPosition().getMiddleQty() != null
								? det.getDispatchOrderLoadPosition().getMiddleQty()
								: BigDecimal.ZERO;
						fQty = det.getDispatchOrderLoadPosition().getFrontQty() != null
								? det.getDispatchOrderLoadPosition().getFrontQty()
								: BigDecimal.ZERO;
					}

					BigDecimal doQty = bQty.add(mQty).add(fQty);
					BigDecimal balQty = det.getBalanceQty() != null ? det.getBalanceQty() : ordQty.subtract(doQty);

					dto.setBackQty(bQty);
					dto.setMiddleQty(mQty);
					dto.setFrontQty(fQty);
					dto.setDoQty(doQty);
					dto.setBalanceQty(balQty);

					list.add(dto);
				}
			}
			return list;
		} catch (Exception e) {
			throw new RuntimeException(" error:" + e.getMessage());
		}
	}

//	public List<VehicleBookingDTO> getAllBookingForLoading(Long vehBookingHdrId) {
//		List<VehicleBookingHdr> allVehBooked = vehicleBookingHdrRepo.getVehicleBookingHdrForLoad(vehBookingHdrId);
//		List<VehicleBookingDTO> vehicleBookingDTOs = new ArrayList<VehicleBookingDTO>();
//		for (VehicleBookingHdr vehBook : allVehBooked) {
//			VehicleBookingDTO vehicleBookingDTO = new VehicleBookingDTO();
//			vehicleBookingDTO.setCapacity(vehBook.getCapacity() != null ? vehBook.getCapacity() : BigDecimal.ZERO);
//			vehicleBookingDTO.setCharges(vehBook.getCharges() != null ? vehBook.getCharges() : BigDecimal.ZERO);
//			vehicleBookingDTO.setIsDispatchOrdered(vehBook.getIsDispatchOrdered());
////		vehicleBookingDTO.setCustomerName(
////				vehBook.getDispatchOrderHdr() != null && vehBook.getDispatchOrderHdr().getCustomerMaster() != null
////						? vehBook.getDispatchOrderHdr().getCustomerMaster().getCustomerName()
////						: "");
//			vehicleBookingDTO.setDeliveryAddress(vehBook.getDeliveryAddress());
////		vehicleBookingDTO.setDispatchDate(vehBook.getDispatchDate() != null ? vehBook.getDispatchDate() : null);
////		vehicleBookingDTO.setDispatchNo(vehBook.getDispatchNo());
//			vehicleBookingDTO.setDriverContact(vehBook.getDriverContact());
//			vehicleBookingDTO.setPickUpAddress(vehBook.getPickUpAddress());
//			vehicleBookingDTO.setStatusName(
//					vehBook.getVehicleBookingStatus() != null ? vehBook.getVehicleBookingStatus().getStatusName() : "");
//			vehicleBookingDTO.setTransportName(vehBook.getTransportName());
//			vehicleBookingDTO.setVehicleBookingDate(
//					vehBook.getVehicleBookingDate() != null ? vehBook.getVehicleBookingDate() : null);
//			vehicleBookingDTO.setVehicleBookingHdrId(
//					vehBook.getVehicleBookingHdrId() != null ? vehBook.getVehicleBookingHdrId() : null);
//			vehicleBookingDTO.setVehicleBookingNo(vehBook.getVehicleBookingNo());
//			vehicleBookingDTO.setVehicleNumber(vehBook.getVehicleNumber());
//			vehicleBookingDTO.setVehicleType(
//					vehBook.getVehicleTypeMaster() != null ? vehBook.getVehicleTypeMaster().getVehicleType() : "");
////		vehicleBookingStatus
////		vehicleBookingDTO.setVehicleBookingStatus(null);
//			vehicleBookingDTOs.add(vehicleBookingDTO);
//		}
//		return vehicleBookingDTOs;
//	}
//
}
