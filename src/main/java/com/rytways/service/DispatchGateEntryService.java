package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.BookedDispatchScreenDTO;
import com.rytways.model.DispatchGateEntry;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.DispatchOrderLoadPosition;
import com.rytways.model.DoHdr;
import com.rytways.model.InvoiceHdr;
import com.rytways.model.Users;
import com.rytways.model.VehicleBooking;
import com.rytways.model.VehicleBookingDetails;
import com.rytways.model.VehicleBookingHdr;
import com.rytways.repository.DispatchGateEntryRepository;
import com.rytways.repository.DoHdrRepo;
import com.rytways.repository.InvoiceHdrRepo;
import com.rytways.repository.UserRepository;
import com.rytways.repository.VehicleBookingDetailsRepo;
import com.rytways.repository.VehicleBookingHdrRepo;
import com.rytways.repository.VehicleBookingRepo;
import com.rytways.security.SecurityUtils;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

@Service
public class DispatchGateEntryService {

	@Autowired
	private DispatchGateEntryRepository dispatchGateEntryRepository;
	@Autowired
	private VehicleBookingHdrRepo vehicleBookingHdrRepo;
	@Autowired
	private VehicleBookingDetailsRepo vehicleBookingDetailsRepo;
	@Autowired
	private DoHdrRepo doHdrRepo;
	@Autowired
	private InvoiceHdrRepo invoiceHdrRepo;
	@Autowired
	private VehicleBookingService vehicleBookingService;

	@Autowired
	private UserRepository userRepository;

	public List<DispatchGateEntry> getAllDispatchGateEntry() {
		return dispatchGateEntryRepository.findAll();
	}

	public DispatchGateEntry getPassApprove(DispatchGateEntry newEntry) {
		try {
			VehicleBookingHdr vehBook = vehicleBookingHdrRepo.findById(newEntry.getVehicleBookingHdrId())
					.orElseThrow(() -> new RuntimeException(
							"There is no vehBook with this id:" + newEntry.getVehicleBookingHdrId()));

			DispatchGateEntry exEntry = dispatchGateEntryRepository
					.findByVehicleBookingHdrId(vehBook.getVehicleBookingHdrId()).orElseThrow(() -> new RuntimeException(
							"There is no DispatchGateEntry with this id:" + newEntry.getDispatchGateEntryId()));

//			DispatchGateEntry exEntry = dispatchGateEntryRepository.findById(vehBook.getDispatchOrderHdrId())
//					.orElseThrow(() -> new RuntimeException(
//							"There is no Obj with this id:" + newEntry.getDispatchGateEntryId()));
//			if (exEntry.getVehicleBookingHdr().getVehicleBookingStatusId() == 7L) {
			if (exEntry.getVehicleBookingHdr().getVehicleBookingStatusId() == 10L) {
				User currentUser = SecurityUtils.getCurrentUser();

				String username = currentUser.getUsername();

				Optional<Users> userOptional = userRepository.findByUserName(username);

				Users approvedUser = null;

				if (userOptional.isPresent()) {
					approvedUser = userOptional.get();
				} else {
					throw new UsernameNotFoundException("User Not Found");
				}

				exEntry.setApprovedBy(Long.valueOf(approvedUser.getUserId()));
				exEntry.setApprovedOn(LocalDateTime.now());
				exEntry.setGateEntryStatus("Approved");
				vehBook.setVehicleBookingStatusId(8L);
				vehicleBookingHdrRepo.save(vehBook);
				return dispatchGateEntryRepository.save(exEntry);
			} else {
				throw new RuntimeException(
						"Please genreate a Invoice before Approve the GatePass for the Vehicle Booking No : "
								+ exEntry.getVehicleBookingHdr().getVehicleBookingNo());

			}
//			}
//			else {
//				throw new RuntimeException("Please genreate a Gate Pass before Approve" );
//	
//			}
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error :" + root.getMessage(), e);

		}

	}

	public DispatchGateEntry saveDispatchGateEntry(DispatchGateEntry entry) {

		LocalDate today = LocalDate.now();
		if (entry.getVehicleFitnessExpiryDate() != null && !entry.getVehicleFitnessExpiryDate().isAfter(today)) {
			throw new RuntimeException("Vehicle Fitness Expiry Date must be greater than today's date");
		}

		if (entry.getInsuranceExpiryDate() != null && !entry.getInsuranceExpiryDate().isAfter(today)) {
			throw new RuntimeException("Insurance Expiry Date must be greater than today's date");
		}

		if (entry.getPollutionExpiryDate() != null && !entry.getPollutionExpiryDate().isAfter(today)) {
			throw new RuntimeException("Pollution Expiry Date must be greater than today's date");
		}

//		return dispatchGateEntryRepository.save(entry);
		DispatchGateEntry existing = dispatchGateEntryRepository
				.findByVehicleBookingHdrId(entry.getVehicleBookingHdrId()).orElse(new DispatchGateEntry());
		VehicleBookingHdr vehBook = vehicleBookingHdrRepo.findById(entry.getVehicleBookingHdrId()).orElseThrow(
				() -> new RuntimeException("There is no vehBook with this id:" + entry.getVehicleBookingHdrId()));

		existing.setVehicleBookingHdrId(entry.getVehicleBookingHdrId());
		existing.setVehicleNumber(vehBook.getVehicleNumber());
		existing.setDrivingLicense(entry.getDrivingLicense());
		existing.setVehicleFitnessCertificate(entry.getVehicleFitnessCertificate());
		existing.setVehicleFitnessExpiryDate(entry.getVehicleFitnessExpiryDate());

		existing.setInsurance(entry.getInsurance());
		existing.setInsuranceExpiryDate(entry.getInsuranceExpiryDate());

		existing.setPollutionCertificate(entry.getPollutionCertificate());
		existing.setPollutionExpiryDate(entry.getPollutionExpiryDate());

		return dispatchGateEntryRepository.save(existing);
	}

	public Optional<DispatchGateEntry> getDispatchGateEntry(Long id) {
		return dispatchGateEntryRepository.findById(id);
	}

	public DispatchGateEntry getFitnessCheck(DispatchGateEntry entry) {
		if (entry == null || entry.getVehicleNumber() == null || entry.getVehicleNumber().trim().isEmpty()) {
			return entry;
		}

		Optional<DispatchGateEntry> latestOpt = dispatchGateEntryRepository
				.findTopByVehicleNumberOrderByDispatchGateEntryIdDesc(entry.getVehicleNumber().trim());

		if (latestOpt.isPresent()) {
			DispatchGateEntry latest = latestOpt.get();
			entry.setDrivingLicense(latest.getDrivingLicense());
			entry.setVehicleFitnessCertificate(latest.getVehicleFitnessCertificate());
			entry.setVehicleFitnessExpiryDate(latest.getVehicleFitnessExpiryDate());
			entry.setInsurance(latest.getInsurance());
			entry.setInsuranceExpiryDate(latest.getInsuranceExpiryDate());
			entry.setPollutionCertificate(latest.getPollutionCertificate());
			entry.setPollutionExpiryDate(latest.getPollutionExpiryDate());
		}

		return entry;
	}
//	public DispatchGateEntry getFitnessCheck(DispatchGateEntry entry) {
////		Optional<VehicleBooking> vehicleBookingOpt = vehicleBookingRepo
////				.findByVehicleBookingNo(entry.getVehicleBookingNo());
////		VehicleBooking vehicleBooking = null;
////		if (vehicleBookingOpt.isPresent()) {
////			vehicleBooking = vehicleBookingOpt.get();
////		}
////		Optional<VehicleBooking> vBoookopt = vehicleBookingRepo.findByVehicleBookingHdrId(entry.getVehicleBookingId());
//		Optional<VehicleBooking> vehicleBookingOpt = vehicleBookingRepo
//				.findTopByVehicleNumberOrderByVehicleBookingIdDesc(entry.getVehicleNumber());
//		VehicleBooking vehicleBooking = null;
//		if (vehicleBookingOpt.isPresent()) {
//			vehicleBooking = vehicleBookingOpt.get();
//		}
//
//		Optional<DispatchGateEntry> dispatchGateEntryOpt = dispatchGateEntryRepository
//				.findByVehicleBookingHdrId(vehicleBooking.getVehicleBookingId());
//		DispatchGateEntry dispatchGateEntry = null;
//		if (dispatchGateEntryOpt.isPresent()) {
//			dispatchGateEntry = dispatchGateEntryOpt.get();
//		}
//
//		entry.setDrivingLicense(dispatchGateEntry.getDrivingLicense());
//		entry.setVehicleFitnessCertificate(dispatchGateEntry.getVehicleFitnessCertificate());
//		entry.setVehicleFitnessExpiryDate(dispatchGateEntry.getVehicleFitnessExpiryDate());
//		entry.setInsurance(dispatchGateEntry.getInsurance());
//		entry.setInsuranceExpiryDate(dispatchGateEntry.getInsuranceExpiryDate());
//		entry.setPollutionCertificate(dispatchGateEntry.getPollutionCertificate());
//		entry.setPollutionExpiryDate(dispatchGateEntry.getPollutionExpiryDate());
//		return entry;
//
//	}

//	public DispatchGateEntry getFitnessCheck(DispatchGateEntry entry) {
//
//		List<VehicleBookingHdr> bookings = vehicleBookingHdrRepo
//				.findAllByVehicleNumberOrderByVehicleBookingHdrIdDesc(entry.getVehicleNumber());
//
//		for (VehicleBookingHdr booking : bookings) {
//
//			Optional<DispatchGateEntry> dispatchOpt = dispatchGateEntryRepository
//					.findByVehicleBookingHdrId(booking.getVehicleBookingHdrId());
//
//			if (!dispatchOpt.isPresent()) {
//				continue;
//			}
//
//			DispatchGateEntry data = dispatchOpt.get();
//
//			if (entry.getDrivingLicense() == null && data.getDrivingLicense() != null) {
//				entry.setDrivingLicense(data.getDrivingLicense());
//			}
//
//			if (entry.getVehicleFitnessCertificate() == null && data.getVehicleFitnessCertificate() != null) {
//				entry.setVehicleFitnessCertificate(data.getVehicleFitnessCertificate());
//			}
//
//			if (entry.getVehicleFitnessExpiryDate() == null && data.getVehicleFitnessExpiryDate() != null) {
//				entry.setVehicleFitnessExpiryDate(data.getVehicleFitnessExpiryDate());
//			}
//
//			if (entry.getInsurance() == null && data.getInsurance() != null) {
//				entry.setInsurance(data.getInsurance());
//			}
//
//			if (entry.getInsuranceExpiryDate() == null && data.getInsuranceExpiryDate() != null) {
//				entry.setInsuranceExpiryDate(data.getInsuranceExpiryDate());
//			}
//
//			if (entry.getPollutionCertificate() == null && data.getPollutionCertificate() != null) {
//				entry.setPollutionCertificate(data.getPollutionCertificate());
//			}
//
//			if (entry.getPollutionExpiryDate() == null && data.getPollutionExpiryDate() != null) {
//				entry.setPollutionExpiryDate(data.getPollutionExpiryDate());
//			}
//		}
//
//		return entry;
//	}
//
//

//	public DispatchGateEntry updateDateAndTime(DispatchGateEntry entry) {
//
//		try {
//			if (entry.getVehicleBookingId() == null) {
//				throw new RuntimeException("vehicleBookingId is required");
//			}
//			String type = entry.getTypeOfTime();
//			if (type == null || type.trim().isEmpty()) {
//				throw new RuntimeException("typeOfTime is required (InTime / OutTime)");
//			}
//			if (!"InTime".equalsIgnoreCase(type) && !"OutTime".equalsIgnoreCase(type)) {
//				throw new RuntimeException("Invalid typeOfTime. Allowed: InTime, OutTime");
//			}
//			DispatchGateEntry dispatchGateEntry = dispatchGateEntryRepository
//					.findByVehicleBookingHdrId(entry.getVehicleBookingId()).orElseGet(() -> {
//						DispatchGateEntry newEntry = new DispatchGateEntry();
//						newEntry.setVehicleBookingId(entry.getVehicleBookingId());
//						return newEntry;
//					});
//
//			LocalDateTime currTime = LocalDateTime.now().withNano(0);
//
//			if ("InTime".equalsIgnoreCase(type)) {
//
//				if (dispatchGateEntry.getInTime() != null) {
//					throw new RuntimeException("In Time already captured");
//				}
//				dispatchGateEntry.setInTime(currTime);
//
//			} else if ("OutTime".equalsIgnoreCase(type)) {
//
//				if (dispatchGateEntry.getInTime() == null) {
//					throw new RuntimeException("Please capture In Time first");
//				}
//				if (dispatchGateEntry.getOutTime() != null) {
//					throw new RuntimeException("Out Time already captured");
//				}
//				if (!currTime.isAfter(dispatchGateEntry.getInTime())) {
//					throw new RuntimeException("Out Time must be greater than In Time");
//				}
//				dispatchGateEntry.setOutTime(currTime);
//				Duration elapsed = Duration.between(dispatchGateEntry.getInTime(), dispatchGateEntry.getOutTime());
//				dispatchGateEntry.setDispatchedTime(elapsed);
//
//			} else {
//				throw new RuntimeException("Invalid Time Type");
//			}
//			return dispatchGateEntry;
//		} catch (Exception e) {
//			throw new RuntimeException("error:" + e.getMessage());
//		}
//	}
	public DispatchGateEntry updateDateAndTime(DispatchGateEntry entry) {
		try {
			if (entry.getVehicleBookingHdrId() == null) {
				throw new RuntimeException("vehicleBookingId is required");
			}
			String type = entry.getTypeOfTime();
			if (type == null || type.trim().isEmpty()) {
				throw new RuntimeException("typeOfTime is required (InTime / OutTime)");
			}

			LocalDateTime currTime = LocalDateTime.now().withNano(0);

			if ("InTime".equalsIgnoreCase(type)) {
//				Optional<DispatchGateEntry> existingOpt = dispatchGateEntryRepository
//						.findByVehicleBookingHdrId(entry.getVehicleBookingHdrId());
//				if (existingOpt.isPresent()) {
//					throw new RuntimeException("Gate entry / In Time already created for this booking");
//				}
//
//				DispatchGateEntry newEntry = new DispatchGateEntry();
//				newEntry.setVehicleBookingHdrId(entry.getVehicleBookingHdrId());
//				newEntry.setInTime(currTime);
//				return dispatchGateEntryRepository.save(newEntry);

//				DispatchGateEntry gateEntry = dispatchGateEntryRepository
//						.findByVehicleBookingHdrId(entry.getVehicleBookingHdrId()).orElseThrow(
//								() -> new RuntimeException(" no obj with this id:" + entry.getVehicleBookingHdrId()));
//
//				gateEntry.setVehicleBookingHdrId(entry.getVehicleBookingHdrId());
//				gateEntry.setInTime(currTime);
//				return dispatchGateEntryRepository.save(gateEntry);

				DispatchGateEntry gateEntry = dispatchGateEntryRepository
						.findByVehicleBookingHdrId(entry.getVehicleBookingHdrId()).orElseGet(() -> {
							DispatchGateEntry newEntry = new DispatchGateEntry();
							newEntry.setVehicleBookingHdrId(entry.getVehicleBookingHdrId());
							return newEntry;
						});

				gateEntry.setInTime(currTime);
				return dispatchGateEntryRepository.save(gateEntry);
			} else if ("OutTime".equalsIgnoreCase(type)) {
				DispatchGateEntry existingEntry = dispatchGateEntryRepository
						.findByVehicleBookingHdrId(entry.getVehicleBookingHdrId()).orElseThrow(
								() -> new RuntimeException("no obj with this id:" + entry.getVehicleBookingHdrId()));
//				if (existingEntry.getVehicleBookingHdr().getVehicleBookingStatusId() == 7L) {
//					throw new RuntimeException("Please capture Out Time after the GatePass Created");
//
//				}
				if (existingEntry.getVehicleBookingHdr().getVehicleBookingStatusId() != 8L) {
					throw new RuntimeException("Please capture Out Time after the Approve the GatePass");

				}
				if (!"Yes".equalsIgnoreCase(existingEntry.getIsGatePass())) {
					throw new RuntimeException("Please capture Out Time after the GatePass is created");
				}
				if (existingEntry.getApprovedBy() == null) {
					throw new RuntimeException("Please capture Out Time after approving the GatePass");
				}

				if (existingEntry.getInTime() == null) {
					throw new RuntimeException("Please capture In Time first");
				}
				if (existingEntry.getOutTime() != null) {
					throw new RuntimeException("Out Time already captured");
				}
				if (!currTime.isAfter(existingEntry.getInTime())) {
					throw new RuntimeException("Out Time must be greater than In Time");
				}

				existingEntry.setOutTime(currTime);
				Duration elapsed = Duration.between(existingEntry.getInTime(), existingEntry.getOutTime());
				existingEntry.setDispatchedTime(elapsed);

				return dispatchGateEntryRepository.save(existingEntry);

			} else {
				throw new RuntimeException("Invalid typeOfTime. Allowed: InTime, OutTime");
			}
		} catch (Exception e) {
			throw new RuntimeException("error:" + e.getMessage());
		}
	}

	public DispatchGateEntry getWeighmentByGateEntryId(Long dispatchGateEntryId) {
		DispatchGateEntry entry = dispatchGateEntryRepository.findById(dispatchGateEntryId)
				.orElseThrow(() -> new RuntimeException("DispatchGateEntry not found with id: " + dispatchGateEntryId));

		DispatchGateEntry response = new DispatchGateEntry();
		response.setDispatchGateEntryId(entry.getDispatchGateEntryId());
		response.setVehicleBookingHdrId(entry.getVehicleBookingHdrId());
		response.setWeighmentDate(entry.getWeighmentDate());
		response.setWeighmentNo(entry.getWeighmentNo());
		response.setEmptyWeight(entry.getEmptyWeight());
		response.setFullLoadWeight(entry.getFullLoadWeight());

		return response;
	}

	public Map<String, Object> saveWeighment(Map<String, Object> req) {
		Long vehicleBookingHdrId = req.get("vehicleBookingHdrId") != null
				? Long.valueOf(req.get("vehicleBookingHdrId").toString())
				: (req.get("vehicleBookingId") != null ? Long.valueOf(req.get("vehicleBookingId").toString()) : null);

		if (vehicleBookingHdrId == null) {
			throw new RuntimeException("vehicleBookingHdrId is required");
		}

		DispatchGateEntry entry = dispatchGateEntryRepository.findByVehicleBookingHdrId(vehicleBookingHdrId)
				.orElseThrow(() -> new RuntimeException(
						"DispatchGateEntry not found for vehicleBookingHdrId: " + vehicleBookingHdrId));

		String weighmentDateStr = req.get("weighmentDate") != null ? req.get("weighmentDate").toString() : null;
		String weighmentNo = req.get("weighmentNo") != null ? req.get("weighmentNo").toString() : "";
		BigDecimal emptyWeight = req.get("emptyWeight") != null ? new BigDecimal(req.get("emptyWeight").toString())
				: BigDecimal.ZERO;
		BigDecimal fullLoadWeight = req.get("fullLoadWeight") != null
				? new BigDecimal(req.get("fullLoadWeight").toString())
				: BigDecimal.ZERO;
		BigDecimal netWeight = fullLoadWeight.subtract(emptyWeight);

		if (weighmentDateStr != null && !weighmentDateStr.trim().isEmpty()) {
			entry.setWeighmentDate(LocalDate.parse(weighmentDateStr.trim()));
		}
		entry.setWeighmentNo(weighmentNo);
		entry.setEmptyWeight(emptyWeight);
		entry.setFullLoadWeight(fullLoadWeight);

		DispatchGateEntry saved = dispatchGateEntryRepository.save(entry);

		Map<String, Object> res = new HashMap<>();
		res.put("dispatchGateEntryId", saved.getDispatchGateEntryId());
		res.put("vehicleBookingId", saved.getVehicleBookingHdrId());
		res.put("weighmentDate", saved.getWeighmentDate());
		res.put("weighmentNo", saved.getWeighmentNo());
		res.put("emptyWeight", saved.getEmptyWeight());
		res.put("fullLoadWeight", saved.getFullLoadWeight());
		res.put("netWeight", netWeight);
		return res;
	}
//	public Map<String, Object> saveWeighment(Map<String, Object> req) {
//		Long vehicleBookingId = req.get("vehicleBookingId") != null
//				? Long.valueOf(req.get("vehicleBookingId").toString())
//				: null;
//		String weighmentDateStr = req.get("weighmentDate") != null ? req.get("weighmentDate").toString() : null;
//		String weighmentNo = req.get("weighmentNo") != null ? req.get("weighmentNo").toString() : "";
//		BigDecimal emptyWeight = req.get("emptyWeight") != null ? new BigDecimal(req.get("emptyWeight").toString())
//				: BigDecimal.ZERO;
//		BigDecimal fullLoadWeight = req.get("fullLoadWeight") != null
//				? new BigDecimal(req.get("fullLoadWeight").toString())
//				: BigDecimal.ZERO;
//		BigDecimal netWeight = fullLoadWeight.subtract(emptyWeight);
//
//		DispatchGateEntry entry = dispatchGateEntryRepository.findByVehicleBookingHdrId(vehicleBookingId)
//				.orElseGet(() -> {
//					DispatchGateEntry e = new DispatchGateEntry();
//					e.setVehicleBookingHdrId(vehicleBookingId);
//					return e;
//				});
//
//		if (weighmentDateStr != null && !weighmentDateStr.trim().isEmpty()) {
//			entry.setWeighmentDate(LocalDate.parse(weighmentDateStr.trim()));
//		}
//		entry.setWeighmentNo(weighmentNo);
//		entry.setEmptyWeight(emptyWeight);
//		entry.setFullLoadWeight(fullLoadWeight);
//
//		DispatchGateEntry saved = dispatchGateEntryRepository.save(entry);
//
//		Map<String, Object> res = new HashMap<>();
//		res.put("dispatchGateEntryId", saved.getDispatchGateEntryId());
//		res.put("vehicleBookingId", saved.getVehicleBookingHdrId());
//		res.put("weighmentDate", saved.getWeighmentDate());
//		res.put("weighmentNo", saved.getWeighmentNo());
//		res.put("emptyWeight", saved.getEmptyWeight());
//		res.put("fullLoadWeight", saved.getFullLoadWeight());
//		res.put("netWeight", netWeight);
//		return res;
//	}

	public List<BookedDispatchScreenDTO> getBookedDispatchScreenList(Long vehicleBookingId) {
		List<VehicleBookingDetails> bookingDetails = vehicleBookingDetailsRepo
				.findByVehicleBookingHdrId(vehicleBookingId);

		BigDecimal calculatedNetWeight = BigDecimal.ZERO;
		DispatchGateEntry gateEntry = dispatchGateEntryRepository.findByVehicleBookingHdrId(vehicleBookingId)
				.orElse(null);

		if (gateEntry != null && gateEntry.getFullLoadWeight() != null && gateEntry.getEmptyWeight() != null) {
			calculatedNetWeight = gateEntry.getFullLoadWeight().subtract(gateEntry.getEmptyWeight());
		}

		List<BookedDispatchScreenDTO> result = new ArrayList<>();

		for (VehicleBookingDetails vbd : bookingDetails) {
			DispatchOrderHdr hdr = vbd.getDispatchOrderHdr();
			if (hdr == null || "No".equalsIgnoreCase(hdr.getIsInvoiced()))
				continue;

			BigDecimal doPlannedSum = BigDecimal.ZERO;
//			
			List<DoHdr> doHdrs = doHdrRepo.findByDispatchOrderHdrId(hdr.getDispatchOrderHdrId());
			DoHdr doHdr = doHdrs.get(0);
			InvoiceHdr invoiceHdr = invoiceHdrRepo.findByDoHdrId(doHdr.getDoHdrId())
					.orElseThrow(() -> new RuntimeException("no do hdr id in the Invoice" + doHdr.getDoHdrId()));
			if (hdr.getDispatchOrderDetails() != null) {
				for (DispatchOrderDetails det : hdr.getDispatchOrderDetails()) {
					if (det.getDispatchOrderLoadPosition() != null) {
						DispatchOrderLoadPosition lp = det.getDispatchOrderLoadPosition();
						BigDecimal b = lp.getBackQty() != null ? lp.getBackQty() : BigDecimal.ZERO;
						BigDecimal m = lp.getMiddleQty() != null ? lp.getMiddleQty() : BigDecimal.ZERO;
						BigDecimal f = lp.getFrontQty() != null ? lp.getFrontQty() : BigDecimal.ZERO;
						doPlannedSum = doPlannedSum.add(b).add(m).add(f);
					}
				}
			}

			BookedDispatchScreenDTO dto = new BookedDispatchScreenDTO();
			dto.setDispatchNo(hdr.getDispatchNo());
			dto.setInvoiceNo(invoiceHdr.getInvoiceNo());
			dto.setInvoiceDate(invoiceHdr.getInvoiceDate());
			dto.setDispatchDate(hdr.getDispatchDate());
			dto.setTotalDoQty(doPlannedSum);
			dto.setNetWeight(calculatedNetWeight);

			result.add(dto);
		}

		return result;
	}

	/////////////
	///
//
//	public byte[] generateGatePassPdf(Long vehicleBookingHdrId, String jrxmlPath, String outputPdfPath)
//			throws Exception {
	@Transactional
	public StreamingResponseBody generateGatePassPdf(Long vehicleBookingHdrId) throws JRException {
		try {
			VehicleBookingHdr vbHdr = vehicleBookingService.getbookingDetails(vehicleBookingHdrId);

			DispatchGateEntry matchedGateEntry = getAllDispatchGateEntry().stream()
					.filter(entry -> java.util.Objects.equals(entry.getVehicleBookingHdrId(), vehicleBookingHdrId))
					.findFirst().orElse(null);

			List<VehicleBookingDetails> vbDetails = vbHdr.getVehicleBookingDetails() != null
					? vbHdr.getVehicleBookingDetails()
					: java.util.Collections.emptyList();
			vbHdr.setVehicleBookingStatusId(7L);
			vehicleBookingHdrRepo.save(vbHdr);

			Set<String> customerSet = new LinkedHashSet<>();
			List<Map<String, Object>> bookedInvoiceRows = new ArrayList<>();
			List<Map<String, Object>> dispatchOrderRows = new ArrayList<>();

			BigDecimal totalInvoicedQty = BigDecimal.ZERO;
			BigDecimal totalBundles = BigDecimal.ZERO;
			BigDecimal totalReels = BigDecimal.ZERO;
			for (VehicleBookingDetails detail : vbDetails) {
				DispatchOrderHdr doHdr = detail.getDispatchOrderHdr();

				String custName = (doHdr != null && doHdr.getCustomerMaster() != null
						&& doHdr.getCustomerMaster().getCustomerName() != null
						&& !doHdr.getCustomerMaster().getCustomerName().trim().isEmpty())
								? doHdr.getCustomerMaster().getCustomerName().trim()
								: "-";

				if (!"-".equals(custName)) {
					customerSet.add(custName);
				}

				BigDecimal doInvoicedQty = BigDecimal.ZERO;
				String hdrDeliveryAddress = "";
				if (doHdr != null && doHdr.getCustomerMaster() != null) {
					hdrDeliveryAddress = doHdr.getCustomerMaster().getCustomerAddress();
				}

				if (doHdr != null && doHdr.getDispatchOrderDetails() != null) {
					for (DispatchOrderDetails det : doHdr.getDispatchOrderDetails()) {
						BigDecimal rowQty = det.getInvoicedQty() != null ? det.getInvoicedQty()
								: (det.getDispatchOrderLoadPosition() != null
										&& det.getDispatchOrderLoadPosition().getDoQty() != null
												? det.getDispatchOrderLoadPosition().getDoQty()
												: BigDecimal.ZERO);

						doInvoicedQty = doInvoicedQty.add(rowQty);

						BigDecimal bundles = det.getNoOfBundles() != null ? det.getNoOfBundles() : BigDecimal.ZERO;
						BigDecimal reels = det.getNoOfreels() != null ? det.getNoOfreels() : BigDecimal.ZERO;
						totalBundles = totalBundles.add(bundles);
						totalReels = totalReels.add(reels);
//						String skuText = "No of Bundle: " + bundles.stripTrailingZeros().toPlainString()
//								+ "\nNo of Reels: " + reels.stripTrailingZeros().toPlainString() + "\nTotal Qty: "
//								+ rowQty.setScale(3, java.math.RoundingMode.HALF_UP).toPlainString();

						Map<String, Object> dRow = new HashMap<>();
						dRow.put("orderId", det.getOrderId() != null ? det.getOrderId() : "-");
						dRow.put("product", det.getProductQuality() != null ? det.getProductQuality() : "-");
						dRow.put("gsm", det.getGsm() != null ? String.valueOf(det.getGsm()) : "-");
						dRow.put("customer", custName);
//						dRow.put("skuDetails", skuText);
						dRow.put("noOfBundles", bundles.stripTrailingZeros().toPlainString());
						dRow.put("noOfReels", reels.stripTrailingZeros().toPlainString());
						dRow.put("deliveryAddress", hdrDeliveryAddress);
						dispatchOrderRows.add(dRow);
					}
				}

				totalInvoicedQty = totalInvoicedQty.add(doInvoicedQty);

				String invoiceNo = (doHdr != null && doHdr.getInvoiceNo() != null
						&& !doHdr.getInvoiceNo().trim().isEmpty()) ? doHdr.getInvoiceNo().trim() : "-";

				String invoiceDate = "";
//					(doHdr != null && doHdr.getInvoiceDate() != null) ? doHdr.getInvoiceDate().toString()
//					: ((doHdr != null && doHdr.getDispatchDate() != null) ? doHdr.getDispatchDate().toString()
//							: (detail.getDispatchDate() != null ? detail.getDispatchDate().toString() : "-"));

				Map<String, Object> invRow = new HashMap<>();
				invRow.put("customer", custName);
				invRow.put("invoiceNo", invoiceNo);
				invRow.put("invoiceDate", invoiceDate);
				invRow.put("invoicedQty", doInvoicedQty.setScale(3, java.math.RoundingMode.HALF_UP).toPlainString());
				bookedInvoiceRows.add(invRow);
			}

			BigDecimal netWeightKg = BigDecimal.ZERO;
			if (matchedGateEntry != null) {
				if (matchedGateEntry.getFullLoadWeight() != null && matchedGateEntry.getEmptyWeight() != null) {
					Map<String, Object> wReq = new HashMap<>();
					wReq.put("vehicleBookingHdrId", vehicleBookingHdrId);
					wReq.put("weighmentDate", matchedGateEntry.getWeighmentDate());
					wReq.put("weighmentNo", matchedGateEntry.getWeighmentNo());
					wReq.put("emptyWeight", matchedGateEntry.getEmptyWeight());
					wReq.put("fullLoadWeight", matchedGateEntry.getFullLoadWeight());
					Map<String, Object> wRes = saveWeighment(wReq);
					netWeightKg = wRes.get("netWeight") != null ? new BigDecimal(wRes.get("netWeight").toString())
							: matchedGateEntry.getFullLoadWeight().subtract(matchedGateEntry.getEmptyWeight());
				}
			}

			BigDecimal netWtMt = netWeightKg.divide(BigDecimal.valueOf(1000), 6, java.math.RoundingMode.HALF_UP);
			BigDecimal diffWt = netWtMt.subtract(totalInvoicedQty).abs();

			BigDecimal diffPct;
			if (netWtMt.compareTo(BigDecimal.ZERO) > 0) {
				diffPct = diffWt.multiply(BigDecimal.valueOf(100)).divide(netWtMt, 2, java.math.RoundingMode.HALF_UP);
			} else if (totalInvoicedQty.compareTo(BigDecimal.ZERO) > 0) {
				diffPct = BigDecimal.valueOf(100).setScale(2, java.math.RoundingMode.HALF_UP);
			} else {
				diffPct = BigDecimal.ZERO.setScale(2, java.math.RoundingMode.HALF_UP);
			}

			String vehicleNo = vbHdr.getVehicleNumber() != null ? vbHdr.getVehicleNumber() : "";
			String bookingNo = vbHdr.getVehicleBookingNo() != null ? vbHdr.getVehicleBookingNo() : "-";
			String bookingDate = vbHdr.getVehicleBookingDate() != null ? vbHdr.getVehicleBookingDate().toString()
					: (vbHdr.getVehicleBookingDetails().get(0).getDispatchDate() != null
							? vbHdr.getVehicleBookingDetails().get(0).getDispatchDate().toString()
							: "-");
			String transportName = vbHdr.getTransportName() != null ? vbHdr.getTransportName() : "-";
			String vehicleType = (vbHdr.getVehicleTypeMaster() != null
					&& vbHdr.getVehicleTypeMaster().getVehicleType() != null)
							? vbHdr.getVehicleTypeMaster().getVehicleType()
							: (vbHdr.getVehicleTypeMaster() != null ? vbHdr.getVehicleTypeMaster().getVehicleType()
									: "-");
			String customerSummary = customerSet.isEmpty() ? "-" : String.join(", ", customerSet);

			Map<String, Object> params = new HashMap<>();
			params.put("vehicleNoHeader", vehicleNo);
			params.put("bookingNo", bookingNo);
			params.put("bookingDate", bookingDate);
			params.put("transport", transportName);
			params.put("vehicleType", vehicleType);
			params.put("vehicleNo", vehicleNo);
			params.put("customer", customerSummary);

			params.put("bookedInvoiceCount", bookedInvoiceRows.size());
			params.put("dispatchOrderCount", dispatchOrderRows.size());

			params.put("bookedInvoiceData",
					new net.sf.jasperreports.engine.data.JRBeanCollectionDataSource(bookedInvoiceRows));
			params.put("dispatchOrderData",
					new net.sf.jasperreports.engine.data.JRBeanCollectionDataSource(dispatchOrderRows));

			params.put("totalInvoicedQty",
					totalInvoicedQty.setScale(3, java.math.RoundingMode.HALF_UP).toPlainString());
			params.put("actualWeight", netWtMt.setScale(3, java.math.RoundingMode.HALF_UP).toPlainString() + " kg");
			params.put("differenceText", diffWt.setScale(3, java.math.RoundingMode.HALF_UP).toPlainString() + " kg ("
					+ diffPct.toPlainString() + "%)");
			String approvedByName = "-";
			LocalDateTime approvedOnDateTime = null;
			if (matchedGateEntry != null) {
				approvedOnDateTime = matchedGateEntry.getApprovedOn();
				if (matchedGateEntry.getApprovedBy() != null) {
					approvedByName = userRepository.findById(matchedGateEntry.getApprovedBy().intValue())
							.map(u -> u.getPersonName() != null ? u.getPersonName() : u.getUserName())
							.orElse(String.valueOf(matchedGateEntry.getApprovedBy()));
				}
			}

			params.put("approvedBy", approvedByName);
			params.put("approvedOn", approvedOnDateTime);
			params.put("totalBundles", totalBundles.stripTrailingZeros().toPlainString());
			params.put("totalReels", totalReels.stripTrailingZeros().toPlainString());

//		net.sf.jasperreports.engine.JasperReport jasperReport;
//		java.io.InputStream is = getClass().getClassLoader().getResourceAsStream(jrxmlPath);
//		if (is != null) {
//			try (java.io.InputStream stream = is) {
//				jasperReport = net.sf.jasperreports.engine.JasperCompileManager.compileReport(stream);
//			}
//		} else {
//			jasperReport = net.sf.jasperreports.engine.JasperCompileManager.compileReport(jrxmlPath);
//		}
//
//		net.sf.jasperreports.engine.JasperPrint jasperPrint = net.sf.jasperreports.engine.JasperFillManager
//				.fillReport(jasperReport, params, new net.sf.jasperreports.engine.JREmptyDataSource(1));
//		byte[] pdfBytes = net.sf.jasperreports.engine.JasperExportManager.exportReportToPdf(jasperPrint);
//
//		if (outputPdfPath != null && !outputPdfPath.trim().isEmpty()) {
//			java.nio.file.Path path = java.nio.file.Paths.get(outputPdfPath);
//			if (path.getParent() != null) {
//				java.nio.file.Files.createDirectories(path.getParent());
//			}
//			java.nio.file.Files.write(path, pdfBytes);
//		}
//
//		return pdfBytes;
			JasperReport report = JasperCompileManager
					.compileReport(getClass().getResourceAsStream("/reports/gatePassNew.jrxml"));

			JasperPrint jasperPrint = JasperFillManager.fillReport(report, params, new JREmptyDataSource());

			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
			byte[] pdfData = byteArrayOutputStream.toByteArray();

			return outputStream -> outputStream.write(pdfData);
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error :" + root.getMessage(), e);

		}
	}

}