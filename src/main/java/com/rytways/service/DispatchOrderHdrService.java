package com.rytways.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.dto.CoDetailDTO;
import com.rytways.model.CoDetail;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.DispatchOrderLoadPosition;
import com.rytways.model.VehicleBookingDetails;
import com.rytways.model.VehicleBookingHdr;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.DispatchOrderDetailsRepo;
import com.rytways.repository.DispatchOrderHdrRepo;
import com.rytways.repository.DispatchOrderLoadPositionRepo;
import com.rytways.repository.VehicleBookingDetailsRepo;
import com.rytways.repository.VehicleBookingHdrRepo;
import com.rytways.specifications.CoDetailSpecification;
import com.rytways.specifications.DispatchOrderDetailsSpecification;
import com.rytways.specifications.DispatchOrderHdrSpecification;

@Service
public class DispatchOrderHdrService {

	@Autowired
	private DispatchOrderHdrRepo dispatchOrderHdrRepo;
	@Autowired
	private CoDetailRepo coDetailRepo;
	@Autowired
	private VehicleBookingHdrRepo vehicleBookingHdrRepo;
	@Autowired
	private VehicleBookingDetailsRepo vehicleBookingDetailsRepo;
	@Autowired
	private DispatchOrderLoadPositionRepo dispatchOrderLoadPositionRepo;

	@Autowired
	private DispatchOrderDetailsRepo dispatchOrderDetailsRepo;

	@Autowired
	private SequenceNoForDispatchService sequenceNoForDispatchService;

	public List<DispatchOrderHdr> getDispatchOrderHdrForDo() {
		return dispatchOrderHdrRepo.findByIsVehicleBookedNot("Yes");
	}

//	@Transactional
//	public List<DispatchOrderLoadPosition> getLoadPositions(Long dispatchOrderDetailsId) {
//		return dispatchOrderLoadPositionRepo.findByDispatchOrderDetailsId(dispatchOrderDetailsId);
//	}
	public List<DispatchOrderLoadPosition> getLoadPositions(Long dispatchOrderDetailsId) {
		List<DispatchOrderLoadPosition> positions = dispatchOrderLoadPositionRepo
				.findByDispatchOrderDetailsId(dispatchOrderDetailsId);

		DispatchOrderDetails detail = dispatchOrderDetailsRepo.findById(dispatchOrderDetailsId).orElse(null);

		BigDecimal nonInvoicedSum = BigDecimal.ZERO;
		if (detail != null && detail.getCoDetailsId() != null) {
			BigDecimal sum = dispatchOrderLoadPositionRepo.sumNonInvoicedDoQtyByCoDetailsId(detail.getCoDetailsId());
			nonInvoicedSum = sum != null ? sum : BigDecimal.ZERO;
		}

		for (DispatchOrderLoadPosition lp : positions) {
			lp.setNonInvoicedDoQty(nonInvoicedSum);
		}

		return positions;
	}

	public DispatchOrderLoadPosition updateLoadPositions(DispatchOrderLoadPosition dispatchOrderLoadPosition) {
		try {
			if (dispatchOrderLoadPosition == null || dispatchOrderLoadPosition.getDispatchOrderDetailsId() == null) {
				throw new RuntimeException("dispatchOrderDetailsId is required");
			}

			DispatchOrderDetails detail = dispatchOrderDetailsRepo
					.findById(dispatchOrderLoadPosition.getDispatchOrderDetailsId())
					.orElseThrow(() -> new RuntimeException("DispatchOrderDetails not found with id: "
							+ dispatchOrderLoadPosition.getDispatchOrderDetailsId()));

			BigDecimal back = dispatchOrderLoadPosition.getBackQty() != null ? dispatchOrderLoadPosition.getBackQty()
					: BigDecimal.ZERO;
			BigDecimal middle = dispatchOrderLoadPosition.getMiddleQty() != null
					? dispatchOrderLoadPosition.getMiddleQty()
					: BigDecimal.ZERO;
			BigDecimal front = dispatchOrderLoadPosition.getFrontQty() != null ? dispatchOrderLoadPosition.getFrontQty()
					: BigDecimal.ZERO;

			if (back.compareTo(BigDecimal.ZERO) < 0 || middle.compareTo(BigDecimal.ZERO) < 0
					|| front.compareTo(BigDecimal.ZERO) < 0) {
				throw new RuntimeException("Load quantities cannot be negative");
			}

			BigDecimal totalLoadQty = back.add(middle).add(front);
			BigDecimal balanceQty = detail.getBalanceQty() != null ? detail.getBalanceQty()
					: (detail.getQuantity() != null ? detail.getQuantity() : BigDecimal.ZERO);

			if (totalLoadQty.compareTo(balanceQty) > 0) {
				throw new RuntimeException("Do quantity cannot exceed balance quantity. Do Qty,Bal Qty" + totalLoadQty
						+ " , " + balanceQty);
			}

			return dispatchOrderLoadPositionRepo.save(dispatchOrderLoadPosition);
		} catch (Exception e) {
			throw new RuntimeException("error" + e.getMessage());
		}
	}

	public List<DispatchOrderHdr> getNonBookedDo(String units) {
		List<String> unitList = Arrays.stream(units.split(",")).map(String::trim).filter(s -> !s.isEmpty())
				.collect(Collectors.toList());
		return dispatchOrderHdrRepo.findAllByIsVehicleBookedDesc();
	}

	@Transactional
	public DispatchOrderHdr sentForLoad(Long dispatchOrderHdrId) {
		try {
			DispatchOrderHdr dispatchOrderHdr = dispatchOrderHdrRepo.findById(dispatchOrderHdrId).orElseThrow(
					() -> new RuntimeException("no dispatch order hdr found with this id" + dispatchOrderHdrId));
			dispatchOrderHdr.setDispatchStatusId(7L);
			dispatchOrderHdr.setIsDetailSaved("Yes");
			dispatchOrderHdr.setIsInvoiced("No");
			dispatchOrderHdr.setIsLoaded("No");
			dispatchOrderHdr.setIsVehicleBooked("Yes");
			List<DispatchOrderDetails> dispatchDetails = dispatchOrderHdr.getDispatchOrderDetails();
			for (DispatchOrderDetails dispatchDetail : dispatchDetails) {
				dispatchDetail.setIsLoaded("No");
			}
			dispatchOrderDetailsRepo.saveAll(dispatchDetails);
			DispatchOrderHdr res = dispatchOrderHdrRepo.save(dispatchOrderHdr);
			Long vehicleBookingHdrId = vehicleBookingDetailsRepo
					.findVehicleBookingHdrIdByDispatchOrderHdrId(dispatchOrderHdrId)
					.orElseThrow(() -> new RuntimeException(
							"No VehicleBooking found for dispatchOrderHdrId: " + dispatchOrderHdrId));
			List<VehicleBookingDetails> details = vehicleBookingDetailsRepo
					.findByVehicleBookingHdrId(vehicleBookingHdrId);

			boolean allStatusSeven = details.stream()
					.filter(d -> d.getDispatchOrderHdrId() != null || d.getDispatchOrderHdr() != null).allMatch(d -> {
						DispatchOrderHdr doHdr = d.getDispatchOrderHdr();
						Long statusId = doHdr != null ? doHdr.getDispatchStatusId() : null;
						return Long.valueOf(7L).equals(statusId);
					});
			if (allStatusSeven) {
				VehicleBookingHdr vehBook = vehicleBookingHdrRepo.findById(vehicleBookingHdrId).orElseThrow(
						() -> new RuntimeException(" there is no Vehicle Booking with this id:" + vehicleBookingHdrId));
				vehBook.setVehicleBookingStatusId(9L);
				vehicleBookingHdrRepo.save(vehBook);
			}
			return res;
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error :" + root.getMessage(), e);

		}
	}

	public DispatchOrderHdr deleteDispatch(Long dispatchOrderHdrId) {
		try {
			DispatchOrderHdr dispatchOrderHdr = dispatchOrderHdrRepo.findById(dispatchOrderHdrId).orElseThrow(
					() -> new RuntimeException("no dispatch order hdr found with this id" + dispatchOrderHdrId));
			dispatchOrderHdr.setDispatchStatusId(400L);
			return dispatchOrderHdrRepo.save(dispatchOrderHdr);
		} catch (Exception e) {
			throw new RuntimeException("err" + e.getMessage());
		}

	}

	@Transactional
	public List<DispatchOrderDetails> saveLoadPositions(List<DispatchOrderDetails> dispatchOrderDetails) {
		if (dispatchOrderDetails == null || dispatchOrderDetails.isEmpty()) {
			return Collections.emptyList();
		}
		Long hdrId = dispatchOrderDetails.get(0).getDispatchOrderHdrId();
		if (hdrId != null) {
			DispatchOrderHdr hdr = dispatchOrderHdrRepo.findById(hdrId)
					.orElseThrow(() -> new RuntimeException("Dispatch Order Header not found: " + hdrId));
			hdr.setIsDetailSaved("Yes");
			dispatchOrderHdrRepo.save(hdr);
		}
		List<DispatchOrderDetails> savedDetailsList = new ArrayList<>();

		for (DispatchOrderDetails disOrdDet : dispatchOrderDetails) {

			DispatchOrderLoadPosition loadPos = disOrdDet.getDispatchOrderLoadPosition();

			if (loadPos == null) {
				throw new RuntimeException("Load Position details are required");
			}
			disOrdDet.setCoDetailsId(disOrdDet.getCoDetailsId());
			disOrdDet.setDispatchOrderLoadPositionId(null);

			if (disOrdDet.getCoDetailsId() != null) {
				CoDetail coDet = coDetailRepo.findById(disOrdDet.getCoDetailsId())
						.orElseThrow(() -> new RuntimeException("CoDetail not found: " + disOrdDet.getCoDetailsId()));
//				Long coHdrId = coDet.getCoHdr() != null ? coDet.getCoHdr().getRowId() : null;
				coDet.setIsDispatched("Yes");
				coDetailRepo.save(coDet);
				BigDecimal balanceQty = coDet.getBalanceQty() != null ? coDet.getBalanceQty() : BigDecimal.ZERO;
				disOrdDet.setCoDetailsId(coDet.getRowId());
				disOrdDet.setCoHdrId(coDet.getCoHdr() != null ? coDet.getCoHdr().getRowId() : null);
				disOrdDet.setCustomerId(coDet.getCoHdr() != null ? coDet.getCoHdr().getCustomer() : null);
				disOrdDet.setOrderId(coDet.getCoHdr() != null ? coDet.getCoHdr().getOrderId() : null);
				disOrdDet.setPoNumber(coDet.getCoHdr() != null ? coDet.getCoHdr().getPoNumber() : null);
				disOrdDet.setOrderDate(coDet.getCoHdr() != null ? coDet.getCoHdr().getPurchaseDate() : null);
				disOrdDet.setCcDate(coDet.getCcDate());
				disOrdDet.setProductQuality(coDet.getProductQuality());
				disOrdDet.setGsm(coDet.getGsm());
				disOrdDet.setSizeA(coDet.getSizeA());
				disOrdDet.setSizeB(coDet.getSizeB());
				disOrdDet.setModeOfPacking(coDet.getModeOfPacking());
				disOrdDet.setUnit(coDet.getUnit());
				if (disOrdDet.getQuantity() == null) {
					disOrdDet.setQuantity(coDet.getQuantity());
				}
				disOrdDet.setPckType(coDet.getPckType());
				disOrdDet.setStdPrice(coDet.getStdPrice());
				disOrdDet.setNewPrice(coDet.getOrderPrice());
				disOrdDet.setDealerDiscount(coDet.getDealerDiscount());
				disOrdDet.setAddDiscount(coDet.getAddDiscount());
				disOrdDet.setGst(coDet.getGst());
				disOrdDet.setProductId(coDet.getProductId());
				disOrdDet.setNetAmt(coDet.getNetAmt());
				disOrdDet.setInvoicedQty(coDet.getInvoicedQty());
				disOrdDet.setUom(coDet.getUom());
				disOrdDet.setTotalAmt(coDet.getOrderPrice());
				disOrdDet.setRate(coDet.getBillingRate());
				disOrdDet.setReamWeight(coDet.getReamWeight());
				disOrdDet.setHsncode(coDet.getHsnCode());
				disOrdDet.setProduct(coDet.getProduct());
				disOrdDet.setBalanceQty(coDet.getQuantity() != null && coDet.getInvoicedQty() != null
						? coDet.getQuantity().subtract(coDet.getInvoicedQty())
						: coDet.getQuantity());

				disOrdDet.setDispatchOrderLoadPosition(null);
				disOrdDet.setDispatchOrderLoadPositionId(null);
//			DispatchOrderDetails savedDetails = dispatchOrderDetailsRepo.save(disOrdDet);
				DispatchOrderDetails targetDet = disOrdDet.getDispatchOrderDetailsId() != null
						? dispatchOrderDetailsRepo.findById(disOrdDet.getDispatchOrderDetailsId()).orElse(disOrdDet)
						: disOrdDet;

				targetDet.setDispatchOrderHdrId(disOrdDet.getDispatchOrderHdrId());
				if (disOrdDet.getQuantity() != null) {
					targetDet.setQuantity(disOrdDet.getQuantity());
				}
				targetDet.setDispatchOrderLoadPosition(null);
				targetDet.setDispatchOrderLoadPositionId(null);
				DispatchOrderDetails savedDetails = dispatchOrderDetailsRepo.save(targetDet);
				BigDecimal mid = loadPos.getMiddleQty() != null ? loadPos.getMiddleQty() : BigDecimal.ZERO;

				BigDecimal back = loadPos.getBackQty() != null ? loadPos.getBackQty() : BigDecimal.ZERO;

				BigDecimal front = loadPos.getFrontQty() != null ? loadPos.getFrontQty() : BigDecimal.ZERO;

//				BigDecimal doQty = loadPos.getDoQty();

				BigDecimal orderQty = savedDetails.getQuantity() != null ? savedDetails.getQuantity() : BigDecimal.ZERO;
				BigDecimal totalQty = mid.add(front).add(back);
				if (totalQty.compareTo(BigDecimal.ZERO) <= 0) {
					throw new RuntimeException("Do Qty is should not be Negative or Zero:" + totalQty);
				}
				if (totalQty.compareTo(balanceQty) > 0) {
					throw new RuntimeException("Do Qty should not be greater than Balance Qty ,bal qty" + balanceQty
							+ "total qty" + totalQty);
				}

				loadPos.setDispatchOrderDetailsId(savedDetails.getDispatchOrderDetailsId());
				loadPos.setDispatchOrderHdrId(savedDetails.getDispatchOrderHdrId());
				loadPos.setOrderQty(orderQty);
//				loadPos.setTotalWt(totalQty);
				loadPos.setDoQty(totalQty);
//			loadPos.setBalanceQty(orderQty.subtract(totalQty));

				DispatchOrderLoadPosition savedLoadPos = dispatchOrderLoadPositionRepo.save(loadPos);

				savedDetails.setDispatchOrderLoadPositionId(savedLoadPos.getDispatchOrderLoadPositionId());
				savedDetails.setDispatchOrderLoadPosition(savedLoadPos);
				DispatchOrderDetails updatedDetails = dispatchOrderDetailsRepo.save(savedDetails);

				savedDetailsList.add(updatedDetails);
			}
		}
		return savedDetailsList;
	}

	public List<DispatchOrderHdr> getAll() {
		return dispatchOrderHdrRepo.findAllOrdersDesc();
	}

	public List<DispatchOrderHdr> getAllDOHdrByStatus(DispatchOrderHdr doHdr) {
		return dispatchOrderHdrRepo.findAllByStatusDesc(doHdr.getIds());
	}

	public List<DispatchOrderHdr> getDoHdrForInvoice() {
		return dispatchOrderHdrRepo.findAllForDoInvoiceDesc();
	}

	public List<DispatchOrderHdr> getAllForDo() {
		return dispatchOrderHdrRepo.findAllForDoOrdersDesc();
	}

	public List<DispatchOrderHdr> getAllForDoInvoice() {
		return dispatchOrderHdrRepo.findAllForDoInvoiceOrdersDesc();
	}

	public DispatchOrderHdr getById(Long dispatchOrderId) {
		return dispatchOrderHdrRepo.findById(dispatchOrderId).orElse(null);
	}

	@Transactional
	public DispatchOrderHdr createDispatchOrder(DispatchOrderHdr dispatchOrderHdr) {
		try {
			String dispatchNo = sequenceNoForDispatchService.getNextDispatchNo(dispatchOrderHdr.getDispatchDate());
			dispatchOrderHdr.setDispatchNo(dispatchNo);
			dispatchOrderHdr.setDispatchStatusId(1L);
			return dispatchOrderHdrRepo.save(dispatchOrderHdr);
		} catch (Exception e) {
			throw new RuntimeException(" error:" + e.getMessage());
		}
	}

	public DispatchOrderHdr updateDispatchOrder(DispatchOrderHdr dispatchOrderHdr) {
		DispatchOrderHdr existing = dispatchOrderHdrRepo.findById(dispatchOrderHdr.getDispatchOrderHdrId())
				.orElseThrow(() -> new RuntimeException(
						"DispatchOrderHdr not found with id: " + dispatchOrderHdr.getDispatchOrderHdrId()));

		existing.setDispatchDate(dispatchOrderHdr.getDispatchDate());
		existing.setDeliveryAddress(dispatchOrderHdr.getDeliveryAddress());
		existing.setPickupLocation(dispatchOrderHdr.getPickupLocation());
		existing.setCapacity(dispatchOrderHdr.getCapacity());
		existing.setVehicleTypeId(dispatchOrderHdr.getVehicleTypeId());
		existing.setCustomerMasterId(dispatchOrderHdr.getCustomerMasterId());
		existing.setRemarks(dispatchOrderHdr.getRemarks());
		existing.setUnit(dispatchOrderHdr.getUnit());

		return dispatchOrderHdrRepo.save(existing);
	}

	public List<DispatchOrderDetails> searchDispatchOrderDetails(DispatchOrderDetails filter) {
		if (filter == null) {
			return Collections.emptyList();
		}

		List<Specification<DispatchOrderDetails>> specs = new ArrayList<>();

		if (filter.getFromDate() != null) {
			specs.add(DispatchOrderDetailsSpecification.orderFromDate(filter.getFromDate()));
		}

		if (filter.getToDate() != null) {
			specs.add(DispatchOrderDetailsSpecification.orderTillDate(filter.getToDate()));
		}

		if (filter.getDispatchOrderHdrId() != null) {
			specs.add(DispatchOrderDetailsSpecification.dispatchOrderHdrId(filter.getDispatchOrderHdrId()));
		}

		if (filter.getCustomerId() != null) {
			specs.add(DispatchOrderDetailsSpecification.customerId(filter.getCustomerId()));
		}

		if (filter.getPoNumber() != null && !filter.getPoNumber().trim().isEmpty()) {
			specs.add(DispatchOrderDetailsSpecification.poNumber(filter.getPoNumber()));
		}

		if (filter.getOrderId() != null && !filter.getOrderId().trim().isEmpty()) {
			specs.add(DispatchOrderDetailsSpecification.orderId(filter.getOrderId()));
		}

		if (filter.getProductId() != null) {
			specs.add(DispatchOrderDetailsSpecification.productId(filter.getProductId()));
		}

		if (filter.getProductQuality() != null && !filter.getProductQuality().trim().isEmpty()) {
			specs.add(DispatchOrderDetailsSpecification.productQuality(filter.getProductQuality()));
		}

		if (filter.getGsm() != null) {
			specs.add(DispatchOrderDetailsSpecification.gsm(filter.getGsm()));
		}

		if (filter.getUnit() != null && !filter.getUnit().trim().isEmpty()) {
			specs.add(DispatchOrderDetailsSpecification.unit(filter.getUnit()));
		}

		if (filter.getComplaintRaised() != null && !filter.getComplaintRaised().trim().isEmpty()) {
			specs.add(DispatchOrderDetailsSpecification.complaintRaised(filter.getComplaintRaised()));
		}

		Specification<DispatchOrderDetails> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return combinedSpec != null ? dispatchOrderDetailsRepo.findAll(combinedSpec)
				: dispatchOrderDetailsRepo.findAll();
	}

	public List<DispatchOrderHdr> searchDispatchOrderHdr(DispatchOrderHdr ord) {

		if (ord == null)
			return Collections.emptyList();

		List<Specification<DispatchOrderHdr>> specs = new ArrayList<>();

		if (ord.getFromDate() != null) {
			specs.add(DispatchOrderHdrSpecification.dispatchFromDate(ord.getFromDate()));
		}

		if (ord.getToDate() != null) {
			specs.add(DispatchOrderHdrSpecification.dispatchTillDate(ord.getToDate()));
		}

		if (ord.getDispatchNo() != null && !ord.getDispatchNo().trim().isEmpty()) {
			specs.add(DispatchOrderHdrSpecification.dispatchNo(ord.getDispatchNo()));
		}
		if (ord.getCustomerMasterId() != null) {
			specs.add(DispatchOrderHdrSpecification.customerId(ord.getCustomerMasterId()));
		}

		if (ord.getVehicleTypeId() != null) {
			specs.add(DispatchOrderHdrSpecification.vehicleTypeId(ord.getVehicleTypeId()));
		}

		if (ord.getUnit() != null && !ord.getUnit().trim().isEmpty()) {
			specs.add(DispatchOrderHdrSpecification.unit(ord.getUnit()));
		}
		Specification<DispatchOrderHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return dispatchOrderHdrRepo.findAll(combinedSpec);
	}

	public DispatchOrderHdr update(Long dispatchOrderHdrId, DispatchOrderHdr dispatchOrderHdr) {
		DispatchOrderHdr existing = dispatchOrderHdrRepo.findById(dispatchOrderHdrId).orElse(null);
		if (existing == null) {
			return null;
		}
		dispatchOrderHdr.setDispatchOrderHdrId(dispatchOrderHdrId);
		return dispatchOrderHdrRepo.save(dispatchOrderHdr);
	}

	public boolean delete(Long dispatchOrderId) {
		if (!dispatchOrderHdrRepo.existsById(dispatchOrderId)) {
			return false;
		}
		dispatchOrderHdrRepo.deleteById(dispatchOrderId);
		return true;
	}

	public List<CoDetailDTO> searchCoDetails(CoDetailDTO filterDto) {
		Specification<CoDetail> spec = Specification
				.where(CoDetailSpecification.PODateBetween(filterDto != null ? filterDto.getPoFromDate() : null,
						filterDto != null ? filterDto.getPoToDate() : null))
				.and(CoDetailSpecification.orderId(filterDto != null ? filterDto.getOrderId() : null))
				.and(CoDetailSpecification.gsm(filterDto != null ? filterDto.getGsm() : null))
				.and(CoDetailSpecification.productQuality(filterDto != null ? filterDto.getProductQuality() : null));

		List<CoDetail> details = coDetailRepo.findAll(spec);

		return details.stream().map(detail -> {
			CoDetailDTO dto = new CoDetailDTO();
			dto.setCoDetailId(detail.getRowId());
			dto.setProductQuality(detail.getProductQuality());
			dto.setGsm(detail.getGsm());
			dto.setSizeA(detail.getSizeA());
			dto.setSizeB(detail.getSizeB());
			dto.setModeOfPacking(detail.getModeOfPacking());
			dto.setQuantity(detail.getQuantity());
			dto.setStdPrice(detail.getStdPrice());
			dto.setOrderId(detail.getOrderNo());
			dto.setCcDate(detail.getCcDate());
			dto.setPoNumber(detail.getCoHdr().getPoNumber());
			dto.setPoDate(detail.getCoHdr().getPurchaseDate());
			dto.setCustomerName(detail.getCoHdr().getCustomers().getCustomerName());

			DispatchOrderDetails dispatchOrderDetails = dispatchOrderDetailsRepo.findByCoDetailsId(detail.getRowId())
					.orElseThrow(() -> new RuntimeException("dispatchOrderDetails not found by " + detail.getRowId()));
			DispatchOrderLoadPosition loadPos = dispatchOrderDetails.getDispatchOrderLoadPosition();
			BigDecimal doQty = (loadPos.getBackQty() != null ? loadPos.getBackQty() : BigDecimal.ZERO)
					.add(loadPos.getFrontQty() != null ? loadPos.getFrontQty() : BigDecimal.ZERO)
					.add(loadPos.getMiddleQty() != null ? loadPos.getMiddleQty() : BigDecimal.ZERO);
			dto.setDoQty(doQty);
			dto.setDoQty(doQty);
			dto.setPoFromDate(filterDto != null ? filterDto.getPoFromDate() : null);
			dto.setPoToDate(filterDto != null ? filterDto.getPoToDate() : null);
			return dto;
		}).collect(Collectors.toList());
	}

}