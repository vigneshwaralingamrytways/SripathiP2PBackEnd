package com.rytways.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.BookedDispatchScreenDTO;
import com.rytways.model.DispatchGateEntry;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.DispatchOrderLoadPosition;
import com.rytways.model.VehicleBooking;
import com.rytways.model.VehicleBookingDetails;
import com.rytways.repository.DispatchGateEntryRepository;
import com.rytways.repository.VehicleBookingDetailsRepo;
import com.rytways.repository.VehicleBookingRepo;

@Service
public class DispatchGateEntryService {

	@Autowired
	private DispatchGateEntryRepository dispatchGateEntryRepository;
	@Autowired
	private VehicleBookingRepo vehicleBookingRepo;
	@Autowired
	private VehicleBookingDetailsRepo vehicleBookingDetailsRepo;

	public List<DispatchGateEntry> getAllDispatchGateEntry() {
		return dispatchGateEntryRepository.findAll();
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
		DispatchGateEntry existing = dispatchGateEntryRepository.findByVehicleBookingId(entry.getVehicleBookingId())
				.orElse(new DispatchGateEntry());

		existing.setVehicleBookingId(entry.getVehicleBookingId());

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

//	public DispatchGateEntry getFitnessCheck(DispatchGateEntry entry) {
////		Optional<VehicleBooking> vehicleBookingOpt = vehicleBookingRepo
////				.findByVehicleBookingNo(entry.getVehicleBookingNo());
////		VehicleBooking vehicleBooking = null;
////		if (vehicleBookingOpt.isPresent()) {
////			vehicleBooking = vehicleBookingOpt.get();
////		}
////		Optional<VehicleBooking> vBoookopt = vehicleBookingRepo.findByVehicleBookingId(entry.getVehicleBookingId());
//		Optional<VehicleBooking> vehicleBookingOpt = vehicleBookingRepo
//				.findTopByVehicleNumberOrderByVehicleBookingIdDesc(entry.getVehicleNumber());
//		VehicleBooking vehicleBooking = null;
//		if (vehicleBookingOpt.isPresent()) {
//			vehicleBooking = vehicleBookingOpt.get();
//		}
//
//		Optional<DispatchGateEntry> dispatchGateEntryOpt = dispatchGateEntryRepository
//				.findByVehicleBookingId(vehicleBooking.getVehicleBookingId());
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
	public DispatchGateEntry getFitnessCheck(DispatchGateEntry entry) {

		List<VehicleBooking> bookings = vehicleBookingRepo
				.findAllByVehicleNumberOrderByVehicleBookingIdDesc(entry.getVehicleNumber());

		for (VehicleBooking booking : bookings) {

			Optional<DispatchGateEntry> dispatchOpt = dispatchGateEntryRepository
					.findByVehicleBookingId(booking.getVehicleBookingId());

			if (!dispatchOpt.isPresent()) {
				continue;
			}

			DispatchGateEntry data = dispatchOpt.get();

			if (entry.getDrivingLicense() == null && data.getDrivingLicense() != null) {
				entry.setDrivingLicense(data.getDrivingLicense());
			}

			if (entry.getVehicleFitnessCertificate() == null && data.getVehicleFitnessCertificate() != null) {
				entry.setVehicleFitnessCertificate(data.getVehicleFitnessCertificate());
			}

			if (entry.getVehicleFitnessExpiryDate() == null && data.getVehicleFitnessExpiryDate() != null) {
				entry.setVehicleFitnessExpiryDate(data.getVehicleFitnessExpiryDate());
			}

			if (entry.getInsurance() == null && data.getInsurance() != null) {
				entry.setInsurance(data.getInsurance());
			}

			if (entry.getInsuranceExpiryDate() == null && data.getInsuranceExpiryDate() != null) {
				entry.setInsuranceExpiryDate(data.getInsuranceExpiryDate());
			}

			if (entry.getPollutionCertificate() == null && data.getPollutionCertificate() != null) {
				entry.setPollutionCertificate(data.getPollutionCertificate());
			}

			if (entry.getPollutionExpiryDate() == null && data.getPollutionExpiryDate() != null) {
				entry.setPollutionExpiryDate(data.getPollutionExpiryDate());
			}
		}

		return entry;
	}

	public DispatchGateEntry updateDateAndTime(DispatchGateEntry entry) {

		try {
			if (entry.getVehicleBookingId() == null) {
				throw new RuntimeException("vehicleBookingId is required");
			}
			String type = entry.getTypeOfTime();
			if (type == null || type.trim().isEmpty()) {
				throw new RuntimeException("typeOfTime is required (InTime / OutTime)");
			}
			if (!"InTime".equalsIgnoreCase(type) && !"OutTime".equalsIgnoreCase(type)) {
				throw new RuntimeException("Invalid typeOfTime. Allowed: InTime, OutTime");
			}
			DispatchGateEntry dispatchGateEntry = dispatchGateEntryRepository
					.findByVehicleBookingId(entry.getVehicleBookingId()).orElseGet(() -> {
						DispatchGateEntry newEntry = new DispatchGateEntry();
						newEntry.setVehicleBookingId(entry.getVehicleBookingId());
						return newEntry;
					});

			LocalDateTime currTime = LocalDateTime.now().withNano(0);

			if ("InTime".equalsIgnoreCase(type)) {

				if (dispatchGateEntry.getInTime() != null) {
					throw new RuntimeException("In Time already captured");
				}
				dispatchGateEntry.setInTime(currTime);

			} else if ("OutTime".equalsIgnoreCase(type)) {

				if (dispatchGateEntry.getInTime() == null) {
					throw new RuntimeException("Please capture In Time first");
				}
				if (dispatchGateEntry.getOutTime() != null) {
					throw new RuntimeException("Out Time already captured");
				}
				if (!currTime.isAfter(dispatchGateEntry.getInTime())) {
					throw new RuntimeException("Out Time must be greater than In Time");
				}
				dispatchGateEntry.setOutTime(currTime);
				Duration elapsed = Duration.between(dispatchGateEntry.getInTime(), dispatchGateEntry.getOutTime());
				dispatchGateEntry.setDispatchedTime(elapsed);

			} else {
				throw new RuntimeException("Invalid Time Type");
			}
			return dispatchGateEntry;
		} catch (Exception e) {
			throw new RuntimeException("error:" + e.getMessage());
		}
	}

	public DispatchGateEntry getWeighmentByGateEntryId(Long dispatchGateEntryId) {
		DispatchGateEntry entry = dispatchGateEntryRepository.findById(dispatchGateEntryId)
				.orElseThrow(() -> new RuntimeException("DispatchGateEntry not found with id: " + dispatchGateEntryId));

		DispatchGateEntry response = new DispatchGateEntry();
		response.setDispatchGateEntryId(entry.getDispatchGateEntryId());
		response.setVehicleBookingId(entry.getVehicleBookingId());
		response.setWeighmentDate(entry.getWeighmentDate());
		response.setWeighmentNo(entry.getWeighmentNo());
		response.setEmptyWeight(entry.getEmptyWeight());
		response.setFullLoadWeight(entry.getFullLoadWeight());

		return response;
	}

	public Map<String, Object> saveWeighment(Map<String, Object> req) {
		Long vehicleBookingId = req.get("vehicleBookingId") != null
				? Long.valueOf(req.get("vehicleBookingId").toString())
				: null;
		String weighmentDateStr = req.get("weighmentDate") != null ? req.get("weighmentDate").toString() : null;
		String weighmentNo = req.get("weighmentNo") != null ? req.get("weighmentNo").toString() : "";
		BigDecimal emptyWeight = req.get("emptyWeight") != null ? new BigDecimal(req.get("emptyWeight").toString())
				: BigDecimal.ZERO;
		BigDecimal fullLoadWeight = req.get("fullLoadWeight") != null
				? new BigDecimal(req.get("fullLoadWeight").toString())
				: BigDecimal.ZERO;
		BigDecimal netWeight = fullLoadWeight.subtract(emptyWeight);

		DispatchGateEntry entry = dispatchGateEntryRepository.findByVehicleBookingId(vehicleBookingId).orElseGet(() -> {
			DispatchGateEntry e = new DispatchGateEntry();
			e.setVehicleBookingId(vehicleBookingId);
			return e;
		});

		if (weighmentDateStr != null && !weighmentDateStr.trim().isEmpty()) {
			entry.setWeighmentDate(LocalDate.parse(weighmentDateStr.trim()));
		}
		entry.setWeighmentNo(weighmentNo);
		entry.setEmptyWeight(emptyWeight);
		entry.setFullLoadWeight(fullLoadWeight);

		DispatchGateEntry saved = dispatchGateEntryRepository.save(entry);

		Map<String, Object> res = new HashMap<>();
		res.put("dispatchGateEntryId", saved.getDispatchGateEntryId());
		res.put("vehicleBookingId", saved.getVehicleBookingId());
		res.put("weighmentDate", saved.getWeighmentDate());
		res.put("weighmentNo", saved.getWeighmentNo());
		res.put("emptyWeight", saved.getEmptyWeight());
		res.put("fullLoadWeight", saved.getFullLoadWeight());
		res.put("netWeight", netWeight);
		return res;
	}

	public List<BookedDispatchScreenDTO> getBookedDispatchScreenList(Long vehicleBookingId) {
		List<VehicleBookingDetails> bookingDetails = vehicleBookingDetailsRepo
				.findByVehicleBookingHdrId(vehicleBookingId);

		BigDecimal calculatedNetWeight = BigDecimal.ZERO;
		DispatchGateEntry gateEntry = dispatchGateEntryRepository.findByVehicleBookingId(vehicleBookingId).orElse(null);

		if (gateEntry != null && gateEntry.getFullLoadWeight() != null && gateEntry.getEmptyWeight() != null) {
			calculatedNetWeight = gateEntry.getFullLoadWeight().subtract(gateEntry.getEmptyWeight());
		}

		List<BookedDispatchScreenDTO> result = new ArrayList<>();

		for (VehicleBookingDetails vbd : bookingDetails) {
			DispatchOrderHdr hdr = vbd.getDispatchOrderHdr();
			if (hdr == null)
				continue;

			BigDecimal doPlannedSum = BigDecimal.ZERO;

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
			dto.setDispatchDate(hdr.getDispatchDate());
			dto.setTotalPlannedQty(doPlannedSum);
			dto.setNetWeight(calculatedNetWeight);

			result.add(dto);
		}

		return result;
	}

}