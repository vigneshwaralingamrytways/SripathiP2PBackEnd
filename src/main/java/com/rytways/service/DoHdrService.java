package com.rytways.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.DoDetail;
import com.rytways.model.DoHdr;
import com.rytways.repository.DispatchOrderHdrRepo;
import com.rytways.repository.DoDetailRepo;
import com.rytways.repository.DoHdrRepo;

@Service
public class DoHdrService {

	@Autowired
	private DoHdrRepo doHdrRepo;

	@Autowired
	private DoDetailRepo doDetailRepo;
	@Autowired
	private DispatchOrderHdrRepo dispatchOrderHdrRepo;

	@Transactional
	public DoHdr create(DoHdr doHdr) {
		return doHdrRepo.save(doHdr);
	}

	@Transactional
	public List<DoHdr> createFromDispatch(DoHdr newDoHdr) {

		try {
			Long dispatchOrderHdrId = newDoHdr.getDispatchOrderHdrId();
			DispatchOrderHdr src = dispatchOrderHdrRepo.findById(dispatchOrderHdrId)
					.orElseThrow(() -> new RuntimeException("Dispatch Order Hdr not found : " + dispatchOrderHdrId));
			if (src == null) {
				return Collections.emptyList();
			}
			src.setDispatchStatusId(4L);// sentFOrDO
			if (doHdrRepo.existsByDispatchOrderHdrId(dispatchOrderHdrId)) {
//			return doHdrRepo.findByDispatchOrderHdrId(dispatchOrderHdrId);
				throw new RuntimeException("Already this dispathc order has been chnged to DoHdr dispatchOrderHdrId is:"
						+ dispatchOrderHdrId);
			}

			List<DispatchOrderDetails> srcDetails = src.getDispatchOrderDetails();
			if (srcDetails == null || srcDetails.isEmpty()) {
//			return Collections.emptyList();
				throw new RuntimeException("srcDetails is empty :DispatchOrderDetails");

			}

			Map<Long, List<DispatchOrderDetails>> byCustomer = new LinkedHashMap<>();
			for (DispatchOrderDetails d : srcDetails) {
				Long custId = d.getCustomerId();
				if (custId == null) {
//				continue;
					throw new RuntimeException(
							"Customer ID is null for DispatchOrderDetailsId: " + d.getDispatchOrderDetailsId());
				}
				byCustomer.computeIfAbsent(custId, k -> new ArrayList<>()).add(d);
			}

			List<DoHdr> savedHeaders = new ArrayList<>();

			for (Map.Entry<Long, List<DispatchOrderDetails>> entry : byCustomer.entrySet()) {
				Long custId = entry.getKey();
				List<DispatchOrderDetails> custDetails = entry.getValue();

				DoHdr doHdr = new DoHdr();
				doHdr.setDispatchOrderHdrId(src.getDispatchOrderHdrId());
				doHdr.setDispatchDate(src.getDispatchDate());
				doHdr.setDispatchNo(src.getDispatchNo());
				doHdr.setDeliveryAddress(src.getDeliveryAddress());
				doHdr.setPickupLocation(src.getPickupLocation());
				doHdr.setCapacity(src.getCapacity());
				doHdr.setVehicleTypeId(src.getVehicleTypeId());
				doHdr.setVehicleTypeMaster(src.getVehicleTypeMaster());
				doHdr.setDispatchStatusId(src.getDispatchStatusId());
				doHdr.setDispatchStatus(src.getDispatchStatus());
				doHdr.setCustomerMasterId(custId);
				doHdr.setRowId(src.getRowId());
//			doHdr.setCustomerMaster(custDetails.get(0).getCustomerMaster());
				doHdr.setCompanyLocation(src.getPickupLocation());
				if (custDetails.get(0).getProduct() != null) {
					doHdr.setProductCategoryId(custDetails.get(0).getProduct().getProductCategoryId());
				}
				DoHdr saved = doHdrRepo.save(doHdr);

				List<DoDetail> doDetails = new ArrayList<>();
				int lineNo = 1;
				for (DispatchOrderDetails d : custDetails) {
					DoDetail det = new DoDetail();
					det.setRowId(d.getCoDetailsId());
					det.setDoHdrId(saved.getDoHdrId());
					det.setDispatchOrderDetailsId(d.getDispatchOrderDetailsId());
					det.setDispatchOrderLoadPositionId(d.getDispatchOrderLoadPositionId());
					det.setOrderId(d.getOrderId());
					det.setPoNumber(d.getPoNumber());
					det.setCcDate(d.getCcDate());
					det.setOrderDate(d.getOrderDate());
					det.setProductQuality(d.getProductQuality());
					det.setGsm(d.getGsm());
					det.setSizeA(d.getSizeA());
					det.setSizeB(d.getSizeB());
					det.setSizeA1(d.getSizeA1());
					det.setSizeB1(d.getSizeB1());
					det.setModeOfPacking(d.getModeOfPacking());
					det.setUnit(d.getUnit());
					det.setQuantity(d.getQuantity());
					det.setPckType(d.getPckType());
					det.setStdPrice(d.getStdPrice());
					det.setNewPrice(d.getNewPrice());
					det.setDealerDiscount(d.getDealerDiscount());
					det.setAddDiscount(d.getAddDiscount());
					det.setGst(d.getGst());
					det.setProductId(d.getProductId());
					det.setProduct(d.getProduct());
					det.setNetAmt(d.getNetAmt());
					det.setTotalAmt(d.getTotalAmt());
					det.setAdditionalNoOfReams(d.getAdditionalNoOfReams());
					det.setCgst(d.getCgst());
					det.setSgst(d.getSgst());
					det.setIgst(d.getIgst());
					det.setNoOfreels(d.getNoOfreels());
					det.setReelWeight(d.getReelWeight());
					det.setReamWeight(d.getReamWeight());
					det.setNoOfReams(d.getNoOfReams());
					det.setNoOfBundles(d.getNoOfBundles());
					det.setInvoicedQty(d.getInvoicedQty());
					det.setBalanceQty(d.getBalanceQty());
					det.setBundleWeight(d.getBundleWeight());
					det.setLoadedWeight(d.getLoadedWeight());
					det.setSalesLedger(d.getSalesLedger());
					det.setStockItem(d.getStockItem());
					det.setGodown(d.getGodown());
					det.setBatchName(d.getBatchName());
					det.setRate(d.getRate());
					det.setTcs(d.getTcs());
					det.setRo(d.getRo());
					det.setLedgerName(d.getLedgerName());
					det.setLedgerAmount(d.getLedgerAmount());
					det.setNarration(d.getNarration());
					det.setLotNo(d.getLotNo());
					det.setComplaintRaised(d.getComplaintRaised());
					det.setCashDiscount(d.getCashDiscount());
					det.setCreditNote(d.getCreditNote());
					det.setNsr(d.getNsr());
					det.setUom(d.getUom());
					det.setHsncode(d.getHsncode());
					det.setCustomerId(custId);
					det.setLineItemNo(lineNo++);
					doDetails.add(det);
				}
				doDetailRepo.saveAll(doDetails);
				savedHeaders.add(saved);
//			doHdrRepo.saveAll(savedHeaders);
			}

			return savedHeaders;
		} catch (Exception e) {
			throw new RuntimeException("Error in the do creation:" + e.getMessage());
		}
	}

	@Transactional
	public DoHdr update(Long doHdrId, DoHdr doHdr) {
		DoHdr existing = doHdrRepo.findById(doHdrId).orElse(null);
		if (existing == null) {
			return null;
		}
		doHdr.setDoHdrId(doHdrId);
		return doHdrRepo.save(doHdr);
	}

	@Transactional
	public boolean delete(Long doHdrId) {
		if (!doHdrRepo.existsById(doHdrId)) {
			return false;
		}
		doHdrRepo.deleteById(doHdrId);
		return true;
	}

	public List<DoHdr> getAll() {
		List<DoHdr> results = doHdrRepo.findAllByOrderByDoHdrIdDesc();

		for (DoHdr res : results) {
			List<DoDetail> doDetails = doDetailRepo.findByDoHdr_DoHdrId(res.getDoHdrId());
			res.setDoDetail(doDetails);
		}
		return results;
	}

	public DoHdr getByDoHdrId(Long doHdrId) {
		Optional<DoHdr> resOpt = doHdrRepo.findById(doHdrId);
		DoHdr res = resOpt.get();
		res.setDoDetail(doDetailRepo.findByDoHdr_DoHdrId(res.getDoHdrId()));

		return res;
	}
}