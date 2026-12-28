package com.rytways.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;
import com.rytways.model.ScanBundles;
import com.rytways.model.VehicleBookingDetails;
import com.rytways.repository.DispatchOrderDetailsRepo;
import com.rytways.repository.DispatchOrderHdrRepo;
import com.rytways.repository.ScanBundlesRepository;
import com.rytways.repository.VehicleBookingDetailsRepo;
import com.rytways.repository.VehicleBookingHdrRepo;

@Service
public class ScanBundlesService {

	@Autowired
	private ScanBundlesRepository scanBundlesRepository;
	@Autowired
	private DispatchOrderHdrRepo dispatchOrderHdrRepo;
	@Autowired
	private VehicleBookingHdrRepo vehicleBookingHdrRepo;
	@Autowired
	private VehicleBookingDetailsRepo vehicleBookingDetailsRepo;
	@Autowired
	private DispatchOrderDetailsRepo dispatchOrderDetailsRepo;

	public List<ScanBundles> getAllScanBundles() {
		return scanBundlesRepository.findAll();
	}

//	public DispatchOrderDetails saveLoaded(ScanBundles scanBundles) {
//		DispatchOrderDetails doDetails = dispatchOrderDetailsRepo.findById(scanBundles.getDispatchOrderDetailsId())
//				.orElseThrow(() -> new RuntimeException(
//						" there is no data with this  Id:" + scanBundles.getDispatchOrderDetailsId()));
//
//		doDetails.setIsLoaded("Yes");
//		return dispatchOrderDetailsRepo.save(doDetails);
//	}
//	@Transactional
//	public DispatchOrderDetails saveLoaded(ScanBundles scanBundles) {
//		DispatchOrderDetails doDetails = dispatchOrderDetailsRepo.findById(scanBundles.getDispatchOrderDetailsId())
//				.orElseThrow(() -> new RuntimeException(
//						"There is no data with this Id: " + scanBundles.getDispatchOrderDetailsId()));
//
//		doDetails.setIsLoaded("Yes");
//		DispatchOrderDetails savedDetail = dispatchOrderDetailsRepo.save(doDetails);
//
//		DispatchOrderHdr doHdr = savedDetail.getDispatchOrderHdr();
//		if (doHdr == null && savedDetail.getDispatchOrderHdrId() != null) {
//			doHdr = dispatchOrderHdrRepo.findById(savedDetail.getDispatchOrderHdrId()).orElse(null);
//		}
//
//		if (doHdr != null) {
//			List<DispatchOrderDetails> allDetailsInHdr = doHdr.getDispatchOrderDetails();
//			if (allDetailsInHdr == null || allDetailsInHdr.isEmpty()) {
//				allDetailsInHdr = dispatchOrderDetailsRepo.findByDispatchOrderHdrId(doHdr.getDispatchOrderHdrId());
//			}
//
//			boolean allDetailsLoaded = allDetailsInHdr != null && !allDetailsInHdr.isEmpty() && allDetailsInHdr.stream()
//					.allMatch(d -> "Yes".equalsIgnoreCase(String.valueOf(d.getIsLoaded()).trim()));
//
//			if (allDetailsLoaded) {
//				doHdr.setDispatchStatusId(6L);
//				DispatchOrderHdr savedDoHdr = dispatchOrderHdrRepo.save(doHdr);
//
//				Long vbHdrId = vehicleBookingDetailsRepo
//						.findVehicleBookingHdrIdByDispatchOrderHdrId(savedDoHdr.getDispatchOrderHdrId()).orElse(null);
//
//				if (vbHdrId != null) {
//					List<VehicleBookingDetails> vbDetails = vehicleBookingDetailsRepo
//							.findByVehicleBookingHdrId(vbHdrId);
//
//					boolean allVbDetailsLoadedAndStatusFour = vbDetails != null && !vbDetails.isEmpty()
//							&& vbDetails.stream().allMatch(vbd -> {
//								DispatchOrderHdr linkedDoHdr = vbd.getDispatchOrderHdr();
//								if (linkedDoHdr == null && vbd.getDispatchOrderHdrId() != null) {
//									linkedDoHdr = dispatchOrderHdrRepo.findById(vbd.getDispatchOrderHdrId())
//											.orElse(null);
//								}
//								if (linkedDoHdr == null) {
//									return false;
//								}
//								boolean isDoLoaded = "Yes"
//										.equalsIgnoreCase(String.valueOf(linkedDoHdr.getIsLoaded()).trim());
//								boolean isStatusFour = Long.valueOf(4L).equals(linkedDoHdr.getDispatchStatusId());
//								return isDoLoaded && isStatusFour;
//							});
//
//					if (allVbDetailsLoadedAndStatusFour) {
//						vehicleBookingHdrRepo.findById(vbHdrId).ifPresent(vbHdr -> {
//							vbHdr.setIsLoaded("Yes");
//							vbHdr.setVehicleBookingStatusId(4L);
//							vehicleBookingHdrRepo.save(vbHdr);
//						});
//					}
//				}
//			}
//		}
//
//		return savedDetail;
//	}
//
	@Transactional
	public DispatchOrderDetails saveLoaded(ScanBundles scanBundles) {
		DispatchOrderDetails doDetails = dispatchOrderDetailsRepo.findById(scanBundles.getDispatchOrderDetailsId())
				.orElseThrow(() -> new RuntimeException(
						"There is no data with this Id: " + scanBundles.getDispatchOrderDetailsId()));

		doDetails.setIsLoaded("Yes");
		DispatchOrderDetails savedDetail = dispatchOrderDetailsRepo.save(doDetails);

		DispatchOrderHdr doHdr = savedDetail.getDispatchOrderHdr();
		if (doHdr == null && savedDetail.getDispatchOrderHdrId() != null) {
			doHdr = dispatchOrderHdrRepo.findById(savedDetail.getDispatchOrderHdrId()).orElse(null);
		}

		if (doHdr != null) {
			List<DispatchOrderDetails> allDetailsInHdr = dispatchOrderDetailsRepo
					.findByDispatchOrderHdrId(doHdr.getDispatchOrderHdrId());

			boolean allDetailsLoaded = allDetailsInHdr != null && !allDetailsInHdr.isEmpty() && allDetailsInHdr.stream()
					.allMatch(d -> "Yes".equalsIgnoreCase(String.valueOf(d.getIsLoaded()).trim()));

			if (allDetailsLoaded) {
				doHdr.setIsLoaded("Yes");
				doHdr.setDispatchStatusId(6L);
				DispatchOrderHdr savedDoHdr = dispatchOrderHdrRepo.save(doHdr);

				Long vbHdrId = vehicleBookingDetailsRepo
						.findVehicleBookingHdrIdByDispatchOrderHdrId(savedDoHdr.getDispatchOrderHdrId()).orElse(null);

				if (vbHdrId != null) {
					List<VehicleBookingDetails> vbDetails = vehicleBookingDetailsRepo
							.findByVehicleBookingHdrId(vbHdrId);

					boolean allVbDetailsLoaded = vbDetails != null && !vbDetails.isEmpty()
							&& vbDetails.stream().allMatch(vbd -> {
								DispatchOrderHdr linkedDoHdr = vbd.getDispatchOrderHdr();
								if (linkedDoHdr == null && vbd.getDispatchOrderHdrId() != null) {
									linkedDoHdr = dispatchOrderHdrRepo.findById(vbd.getDispatchOrderHdrId())
											.orElse(null);
								}
								if (linkedDoHdr == null) {
									return false;
								}
								boolean isDoLoaded = "Yes"
										.equalsIgnoreCase(String.valueOf(linkedDoHdr.getIsLoaded()).trim());
								boolean isStatusLoaded = Long.valueOf(6L).equals(linkedDoHdr.getDispatchStatusId());
								return isDoLoaded && isStatusLoaded;
							});

					if (allVbDetailsLoaded) {
						vehicleBookingHdrRepo.findById(vbHdrId).ifPresent(vbHdr -> {
							vbHdr.setIsLoaded("Yes");
							vbHdr.setVehicleBookingStatusId(4L);
							vehicleBookingHdrRepo.save(vbHdr);
						});
					}
				}
			}
		}

		return savedDetail;
	}

	@Transactional

	public List<ScanBundles> bulkUpdate(ScanBundles scanBundles) {
		try {
			List<ScanBundles> ret = scanBundlesRepository
					.findByDispatchOrderDetailsId(scanBundles.getDispatchOrderDetailsId());
			if (ret == null || ret.isEmpty()) {
				return Collections.emptyList();
			}

			for (ScanBundles sb : ret) {
				sb.setNoOfBundle(scanBundles.getNoOfBundle());
			}
			List<ScanBundles> savedList = scanBundlesRepository.saveAll(ret);
			if ("Yes".equalsIgnoreCase(scanBundles.getIsFinalSave())) {
				if (scanBundles.getVehicleBookinghdrId() == null) {
					throw new RuntimeException("Vehicle booking id is required when isFinalSave is Yes");
				}
				int updatedCount = vehicleBookingHdrRepo.updateStatusToFiveById(scanBundles.getVehicleBookinghdrId());
				if (updatedCount == 0) {
					throw new RuntimeException(
							"Vehicle booking not found with id: " + scanBundles.getVehicleBookinghdrId());
				}
			}
			return savedList;
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error in bulkUpdate:" + root.getMessage(), e);

		}
	}

	public Optional<ScanBundles> getScanBundleById(Long scanItemId) {
		return scanBundlesRepository.findById(scanItemId);
	}

	public List<ScanBundles> findBydispatchOrderDetailsId(Long dispatchOrderDetailsId) {
		List<ScanBundles> ret = scanBundlesRepository.findByDispatchOrderDetailsId(dispatchOrderDetailsId);
		if (ret == null || ret.isEmpty()) {
			return Collections.emptyList();
		}
		return ret;
	}

	@Transactional
	public ScanBundles createScanBundle(ScanBundles scanBundle) {
		try {
			scanBundle.setScanItemId(null);
			Optional<ScanBundles> bundle = scanBundlesRepository.findByBundleNo(scanBundle.getBundleNo());
			if (bundle.isPresent()) {
				Optional<DispatchOrderHdr> dispatch = dispatchOrderHdrRepo
						.findById(bundle.get().getDispatchOrderHdrId());
				throw new RuntimeException(
						"This bundle is Already Scanned in Dispatch No" + dispatch.get().getDispatchNo());
			}
			return scanBundlesRepository.save(scanBundle);
		} catch (Exception e) {
			e.printStackTrace();
			Throwable root = e;
			while (root.getCause() != null) {
				root = root.getCause();
			}

			throw new RuntimeException("Error in scan:" + root.getMessage(), e);
		}
	}

	@Transactional
	public List<ScanBundles> createScanBundlesBulk(List<ScanBundles> scanBundles) {
		for (ScanBundles bundle : scanBundles) {
			bundle.setScanItemId(null);
		}
		return scanBundlesRepository.saveAll(scanBundles);
	}

	@Transactional
	public ScanBundles updateScanBundle(Long scanItemId, ScanBundles updatedBundle) {
		ScanBundles existing = scanBundlesRepository.findById(scanItemId)
				.orElseThrow(() -> new RuntimeException("ScanBundle not found with id: " + scanItemId));

		existing.setBundleNo(updatedBundle.getBundleNo());
		existing.setVehicleBookingDetailsId(updatedBundle.getVehicleBookingDetailsId());
		existing.setDispatchNo(updatedBundle.getDispatchNo());
		existing.setDoQty(updatedBundle.getDoQty());
		existing.setInvoiceNo(updatedBundle.getInvoiceNo());
		existing.setCoHdrId(updatedBundle.getCoHdrId());
		existing.setCoDetailsId(updatedBundle.getCoDetailsId());
		existing.setDispatchOrderHdrId(updatedBundle.getDispatchOrderHdrId());
		existing.setDispatchOrderDetailsId(updatedBundle.getDispatchOrderDetailsId());
		existing.setNoOfBundle(updatedBundle.getNoOfBundle());
		existing.setReamInLastBundle(updatedBundle.getReamInLastBundle());

		return scanBundlesRepository.save(existing);
	}

	@Transactional
	public void deleteScanBundle(Long scanItemId) {
		if (!scanBundlesRepository.existsById(scanItemId)) {
			throw new RuntimeException("ScanBundle not found with id: " + scanItemId);
		}
		scanBundlesRepository.deleteById(scanItemId);
	}
}