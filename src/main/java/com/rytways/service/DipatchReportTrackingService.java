package com.rytways.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.CustomerDispatchDTO;
import com.rytways.dto.OrderDispatchReportUnitSummaryDto;
import com.rytways.dto.ProductDispatchDTO;
import com.rytways.dto.UnitWiseDispatchDTO;
import com.rytways.model.DispatchReportTracking;
import com.rytways.model.InvoiceDetail;
import com.rytways.mssql1.repo.ChildReelEntryItemDetailsRepo;
import com.rytways.mssql1.repo.FGDISPATCHDetailsRepo;
import com.rytways.mssql1.repo.FGLocationDetailsRepo;
import com.rytways.mssql1.repo.FGProductionDetailsRepo;
import com.rytways.mssql1.repo.ImportMARepo;
import com.rytways.mssql1.repo.JumboRollEntryItemDetailsRepo;
import com.rytways.mssql1.repo.OrdermonitoringReporttableRepo;
import com.rytways.mssql1.repo.SUMMARYSTOCKDETAILSRepo;
import com.rytways.mssql3.repo.ChildReelEntryItemDetailsRepoPM4;
import com.rytways.mssql3.repo.FGDISPATCHDetailsRepoPM4;
import com.rytways.mssql3.repo.FGProductionDetailsRepoPM4;
import com.rytways.mssql3.repo.ImportMARepoPM4;
import com.rytways.mssql3.repo.JumboRollEntryItemDetailsRepoPM4;
import com.rytways.mssql3.repo.OrdermonitoringReporttableRepoPM4;
import com.rytways.mssql3.repo.SUMMARYSTOCKDETAILSRepoPM4;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.DispatchTrackingReportRepo;
import com.rytways.repository.InvoiceDetailsRepo;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.DispatchOrderReportSpecification;

@Service
public class DipatchReportTrackingService {

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private DispatchTrackingReportRepo dispatchTrackingReportRepo;

	@Autowired
	private InvoiceDetailsRepo invoiceDetailsRepo;

//	@Autowired
//	private PM2TrackingReportService pm2Service;

//	@Autowired
//	private PM4TrackingReportService pm4Service;

	@Autowired
	private ImportMARepo importMARepo;

	@Autowired
	private FGProductionDetailsRepo fGProductionDetailsRepo;

	@Autowired
	private JumboRollEntryItemDetailsRepo jumboRollEntryItemDetailsRepo;

	@Autowired
	private OrdermonitoringReporttableRepo ordermonitoringReporttableRepo;

	@Autowired
	private FGDISPATCHDetailsRepo fGDISPATCHDetailsRepo;

	@Autowired
	private SUMMARYSTOCKDETAILSRepo SUMMARYSTOCKDETAILSRepo;

	@Autowired
	private ImportMARepoPM4 importMARepoPM4;

	@Autowired
	private FGProductionDetailsRepoPM4 fGProductionDetailsRepoPM4;

	@Autowired
	private JumboRollEntryItemDetailsRepoPM4 jumboRollEntryItemDetailsRepoPM4;

	@Autowired
	private OrdermonitoringReporttableRepoPM4 ordermonitoringReporttableRepoPM4;

	@Autowired
	private FGDISPATCHDetailsRepoPM4 fGDISPATCHDetailsRepoPM4;

	@Autowired
	private SUMMARYSTOCKDETAILSRepoPM4 SUMMARYSTOCKDETAILSRepoPM4;

	@Autowired
	private ChildReelEntryItemDetailsRepo childReelEntryItemDetailsRepo;

	@Autowired
	private ChildReelEntryItemDetailsRepoPM4 childReelEntryItemDetailsRepoPM4;

	@Autowired
	private FGLocationDetailsRepo fGLocationDetailsRepo;

	@Autowired
	private com.rytways.mssql3.repo.FGLocationDetailsRepoPM4 fGLocationDetailsRepoPM4;

	public void runTrackingJob() {

//		pm2Service.process("PM 2");
//		pm4Service.process("PM 4");
		reportGenerationForAllUnit();

	}

//	private void printMap(String name, Map<String, BigDecimal> map) {
//	    System.out.println("========== " + name + " ==========");
//
//	    if (map == null || map.isEmpty()) {
//	        System.out.println("Map is EMPTY");
//	        return;
//	    }
//
//	    int count = 0;
//	    for (Map.Entry<String, BigDecimal> entry : map.entrySet()) {
//	        System.out.println(entry.getKey() + " -> " + entry.getValue());
//
//	        count++;
//	        if (count == 10) { // limit output
//	            System.out.println("... more data ...");
//	            break;
//	        }
//	    }
//	}

//	@Transactional
//	private void reportGenerationForAllUnit() {
//
//		List<Object[]> orders = coDetailRepo.findRequiredData();
//
//		if (orders == null || orders.isEmpty()) {
//			return;
//		}
//
//		// ================= LOAD DATA =================
//
//		// PM2
//		List<Object[]> plannedPM2 = importMARepo.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> producedPM2 = jumboRollEntryItemDetailsRepo.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> finishedPM2 = fGProductionDetailsRepo.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> convertPM2 = ordermonitoringReporttableRepo.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> dispatchPM2 = fGDISPATCHDetailsRepo.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> stockPM2 = SUMMARYSTOCKDETAILSRepo.findTotalGroupByItemCodeANDOrdernumber();
//
//		// PM4
//		List<Object[]> plannedPM4 = importMARepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> producedPM4 = jumboRollEntryItemDetailsRepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> finishedPM4 = fGProductionDetailsRepoPM4.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> convertPM4 = ordermonitoringReporttableRepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> dispatchPM4 = fGDISPATCHDetailsRepoPM4.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> stockPM4 = SUMMARYSTOCKDETAILSRepoPM4.findTotalGroupByItemCodeANDOrdernumber();
//
//		// ================= MAPS =================
//
//		Map<String, BigDecimal> plannedMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> plannedMapPM4 = new HashMap<>();
//
//		Map<String, BigDecimal> producedMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> producedMapPM4 = new HashMap<>();
//
//		Map<String, BigDecimal> finishedMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> finishedMapPM4 = new HashMap<>();
//
//		Map<String, BigDecimal> convertMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> convertMapPM4 = new HashMap<>();
//
//		Map<String, BigDecimal> dispatchMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> dispatchMapPM4 = new HashMap<>();
//
//		Map<String, BigDecimal> stockMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> stockMapPM4 = new HashMap<>();
//
//		// ================= FILL MAPS =================
//
//		fillMap(plannedPM2, plannedMapPM2);
//		fillMap(plannedPM4, plannedMapPM4);
//
//		fillMap(producedPM2, producedMapPM2);
//		fillMap(producedPM4, producedMapPM4);
//
//		fillMap(finishedPM2, finishedMapPM2);
//		fillMap(finishedPM4, finishedMapPM4);
//
//		fillMap(convertPM2, convertMapPM2);
//		fillMap(convertPM4, convertMapPM4);
//
//		fillMap(dispatchPM2, dispatchMapPM2);
//		fillMap(dispatchPM4, dispatchMapPM4);
//
//		fillMap(stockPM2, stockMapPM2);
//		fillMap(stockPM4, stockMapPM4);
//		
////		printMap("PLANNED PM2", plannedMapPM2);
////		printMap("PLANNED PM4", plannedMapPM4);
////
////		printMap("PRODUCED PM2", producedMapPM2);
////		printMap("PRODUCED PM4", producedMapPM4);
////
////		printMap("FINISHED PM2", finishedMapPM2);
////		printMap("FINISHED PM4", finishedMapPM4);
////
////		printMap("CONVERT PM2", convertMapPM2);
////		printMap("CONVERT PM4", convertMapPM4);
////
////		printMap("DISPATCH PM2", dispatchMapPM2);
////		printMap("DISPATCH PM4", dispatchMapPM4);
////
////		printMap("STOCK PM2", stockMapPM2);
////		printMap("STOCK PM4", stockMapPM4);
//
//		// ================= UNIT BASED MAPS =================
//
//		Map<String, Map<String, BigDecimal>> plannedByUnit = new HashMap<>();
//		plannedByUnit.put("PM 2", plannedMapPM2);
//		plannedByUnit.put("PM 4", plannedMapPM4);
//
//		Map<String, Map<String, BigDecimal>> producedByUnit = new HashMap<>();
//		producedByUnit.put("PM 2", producedMapPM2);
//		producedByUnit.put("PM 4", producedMapPM4);
//
//		Map<String, Map<String, BigDecimal>> finishedByUnit = new HashMap<>();
//		finishedByUnit.put("PM 2", finishedMapPM2);
//		finishedByUnit.put("PM 4", finishedMapPM4);
//
//		Map<String, Map<String, BigDecimal>> convertByUnit = new HashMap<>();
//		convertByUnit.put("PM 2", convertMapPM2);
//		convertByUnit.put("PM 4", convertMapPM4);
//
//		Map<String, Map<String, BigDecimal>> dispatchByUnit = new HashMap<>();
//		dispatchByUnit.put("PM 2", dispatchMapPM2);
//		dispatchByUnit.put("PM 4", dispatchMapPM4);
//
//		Map<String, Map<String, BigDecimal>> stockByUnit = new HashMap<>();
//		stockByUnit.put("PM 2", stockMapPM2);
//		stockByUnit.put("PM 4", stockMapPM4);
//
//
//		// ================= PROCESS =================
//
//		List<DispatchReportTracking> batchList = new ArrayList<>();
//
//		for (Object[] row : orders) {
//
//			String indentNo = (String) row[0];
//			String itemCode = (String) row[1];
//			String key = itemCode + "_" + indentNo;
//
//			BigDecimal quantity = safe((BigDecimal) row[2]);
//			BigDecimal gsm = safe((BigDecimal) row[3]);
//			BigDecimal sizeA = safe((BigDecimal) row[4]);
//			BigDecimal sizeB = safe((BigDecimal) row[5]);
//
//			LocalDate ccDate = (LocalDate) row[6];
//			String modeOfPacking = (String) row[7];
//
//			Long productId = row[8] != null ? ((Number) row[8]).longValue() : null;
//			Long customer = row[9] != null ? ((Number) row[9]).longValue() : null;
//			Long dealerDirectCustomer = row[10] != null ? ((Number) row[10]).longValue() : null;
//
//			String billTo = (String) row[11];
//			String orderNo = (String) row[12];
//
//			LocalDate purchaseDate = (LocalDate) row[13];
//			String poNumber = (String) row[14];
//			String deliveryAddress = (String) row[15];
//			String unit = ((String) row[16]);
//
//			Long customerId = "Self".equalsIgnoreCase(billTo) ? dealerDirectCustomer : customer;
//
//			// ===== FETCH UNIT MAPS =====
//
//			Map<String, BigDecimal> plannedMap = plannedByUnit.get(unit);
//			Map<String, BigDecimal> producedMap = producedByUnit.get(unit);
//			Map<String, BigDecimal> finishedMap = finishedByUnit.get(unit);
//			Map<String, BigDecimal> convertMap = convertByUnit.get(unit);
//			Map<String, BigDecimal> dispatchMap = dispatchByUnit.get(unit);
//			Map<String, BigDecimal> stockMap = stockByUnit.get(unit);
//
//			// ===== CALCULATIONS =====
//
//			BigDecimal planned = plannedMap != null ? plannedMap.getOrDefault(key, BigDecimal.ZERO) : BigDecimal.ZERO;
//			BigDecimal produced = producedMap != null ? producedMap.getOrDefault(key, BigDecimal.ZERO)
//					: BigDecimal.ZERO;
//			BigDecimal finished = finishedMap != null ? finishedMap.getOrDefault(key, BigDecimal.ZERO)
//					: BigDecimal.ZERO;
//			BigDecimal dispatched = dispatchMap != null ? dispatchMap.getOrDefault(key, BigDecimal.ZERO)
//					: BigDecimal.ZERO;
//			BigDecimal stocked = stockMap != null ? stockMap.getOrDefault(key, BigDecimal.ZERO) : BigDecimal.ZERO;
//
//			BigDecimal converted = "Sheet".equalsIgnoreCase(modeOfPacking) ? finished
//					: (convertMap != null ? convertMap.getOrDefault(key, BigDecimal.ZERO) : BigDecimal.ZERO);
//
//			// ===== ENTITY =====
//
//			DispatchReportTracking tracking = new DispatchReportTracking();
//
//			tracking.setUnit(unit);
//			tracking.setIndentNo(indentNo);
//			tracking.setItemCode(itemCode);
//			tracking.setCustomerId(customerId);
//			tracking.setQuantity(quantity);
//			tracking.setGsm(gsm);
//			tracking.setSizeA(sizeA);
//			tracking.setSizeB(sizeB);
//			tracking.setCcDate(ccDate);
//			tracking.setProductId(productId);
//			tracking.setOrderId(orderNo);
//			tracking.setPurchaseDate(purchaseDate);
//			tracking.setPoNumber(poNumber);
//			tracking.setIndentDate(purchaseDate);
//			tracking.setDeliveryAddress(deliveryAddress);
//
//			tracking.setPlannedQty(convertKgToMt(planned));
//			tracking.setProducedQty(convertKgToMt(produced));
//			tracking.setConvertedQty(convertKgToMt(converted));
//			tracking.setFinishedQty(convertKgToMt(finished));
//			tracking.setDispatchedQty(convertKgToMt(dispatched));
//			tracking.setStock(convertKgToMt(stocked));
//
//			batchList.add(tracking);
//		}
//
//		// ================= DELETE & SAVE =================
//
//		dispatchTrackingReportRepo.deleteAll(); // ? fixed bug
//
//		dispatchTrackingReportRepo.saveAll(batchList);
//	}

//	private String buildKey(String unit, String itemCode, String indentNo, String orderNo, LocalDate ccDate) {
//		return (unit == null ? "" : unit.trim()) + "_" + (itemCode == null ? "" : itemCode.trim()) + "_"
//				+ (indentNo == null ? "" : indentNo.trim()) + "_" + (orderNo == null ? "" : orderNo.trim()) + "_"
//				+ (ccDate == null ? "" : ccDate.toString());
//	}

	private BigDecimal getValue(Map<String, Map<String, BigDecimal>> map, String unit, String key) {
		return map.getOrDefault(unit, Collections.emptyMap()).getOrDefault(key, BigDecimal.ZERO);
	}

	private Map<String, Map<String, BigDecimal>> createUnitMap(Map<String, BigDecimal> pm2,
			Map<String, BigDecimal> pm4) {

		Map<String, Map<String, BigDecimal>> map = new HashMap<>();
		map.put("PM 2", pm2);
		map.put("PM 4", pm4);
		return map;
	}

	@Transactional
	public void reportGenerationForAllUnit() {

		List<Object[]> orders = coDetailRepo.findRequiredData();
		if (orders == null || orders.isEmpty())
			return;

		// ================= LOAD DATA =================

		List<Object[]> plannedPM2 = importMARepo.findTotalGroupByITEMCODEANDINDENTNO();
		List<Object[]> producedPM2 = jumboRollEntryItemDetailsRepo.findTotalGroupByITEMCODEANDINDENTNO();
		List<Object[]> finishedPM2 = fGProductionDetailsRepo.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
		List<Object[]> convertPM2 = ordermonitoringReporttableRepo.findTotalGroupByITEMCODEANDINDENTNO();
		List<Object[]> dispatchPM2 = fGDISPATCHDetailsRepo.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//	    List<Object[]> stockPM2 = SUMMARYSTOCKDETAILSRepo.findTotalGroupByItemCodeANDOrdernumber();
		List<Object[]> stockPM2 = fGLocationDetailsRepo.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
		List<Object[]> wipPM2 = childReelEntryItemDetailsRepo.findTotalByLotNoNotGroupByITEMCODEAndORDERNO();

		List<Object[]> plannedPM4 = importMARepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
		List<Object[]> producedPM4 = jumboRollEntryItemDetailsRepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
		List<Object[]> finishedPM4 = fGProductionDetailsRepoPM4.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
		List<Object[]> convertPM4 = ordermonitoringReporttableRepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
		List<Object[]> dispatchPM4 = fGDISPATCHDetailsRepoPM4.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//	    List<Object[]> stockPM4 = SUMMARYSTOCKDETAILSRepoPM4.findTotalGroupByItemCodeANDOrdernumber();
		List<Object[]> stockPM4 = fGLocationDetailsRepoPM4.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
		List<Object[]> wipPM4 = childReelEntryItemDetailsRepoPM4.findTotalByLotNoNotGroupByITEMCODEAndORDERNO();

		// ================= MAPS =================

		Map<String, BigDecimal> plannedMapPM2 = new HashMap<>();
		Map<String, BigDecimal> plannedMapPM4 = new HashMap<>();
		Map<String, BigDecimal> producedMapPM2 = new HashMap<>();
		Map<String, BigDecimal> producedMapPM4 = new HashMap<>();
		Map<String, BigDecimal> finishedMapPM2 = new HashMap<>();
		Map<String, BigDecimal> finishedMapPM4 = new HashMap<>();
		Map<String, BigDecimal> convertMapPM2 = new HashMap<>();
		Map<String, BigDecimal> convertMapPM4 = new HashMap<>();
		Map<String, BigDecimal> dispatchMapPM2 = new HashMap<>();
		Map<String, BigDecimal> dispatchMapPM4 = new HashMap<>();
		Map<String, BigDecimal> stockMapPM2 = new HashMap<>();
		Map<String, BigDecimal> stockMapPM4 = new HashMap<>();
		Map<String, BigDecimal> wipMapPM2 = new HashMap<>();
		Map<String, BigDecimal> wipMapPM4 = new HashMap<>();

		fillMap(plannedPM2, plannedMapPM2);
		fillMap(plannedPM4, plannedMapPM4);
		fillMap(producedPM2, producedMapPM2);
		fillMap(producedPM4, producedMapPM4);
		fillMap(finishedPM2, finishedMapPM2);
		fillMap(finishedPM4, finishedMapPM4);
		fillMap(convertPM2, convertMapPM2);
		fillMap(convertPM4, convertMapPM4);
		fillMap(dispatchPM2, dispatchMapPM2);
		fillMap(dispatchPM4, dispatchMapPM4);
		fillMap(stockPM2, stockMapPM2);
		fillMap(stockPM4, stockMapPM4);
		fillMap(wipPM2, wipMapPM2);
		fillMap(wipPM4, wipMapPM4);

		// ================= UNIT MAP =================

		Map<String, Map<String, BigDecimal>> plannedByUnit = createUnitMap(plannedMapPM2, plannedMapPM4);
		Map<String, Map<String, BigDecimal>> producedByUnit = createUnitMap(producedMapPM2, producedMapPM4);
		Map<String, Map<String, BigDecimal>> finishedByUnit = createUnitMap(finishedMapPM2, finishedMapPM4);
		Map<String, Map<String, BigDecimal>> convertByUnit = createUnitMap(convertMapPM2, convertMapPM4);
		Map<String, Map<String, BigDecimal>> dispatchByUnit = createUnitMap(dispatchMapPM2, dispatchMapPM4);
		Map<String, Map<String, BigDecimal>> stockByUnit = createUnitMap(stockMapPM2, stockMapPM4);
		Map<String, Map<String, BigDecimal>> wipByUnit = createUnitMap(wipMapPM2, wipMapPM4);

		// ================= LOAD EXISTING =================

		List<DispatchReportTracking> existingList = dispatchTrackingReportRepo.findAll();

		Map<Long, DispatchReportTracking> existingMap = new HashMap<>();
		for (DispatchReportTracking e : existingList) {
			if (e.getCoDetailId() != null) {
				existingMap.put(e.getCoDetailId(), e);
			}
		}

		// ================= BATCH MAP =================

		Map<Long, DispatchReportTracking> batchMap = new HashMap<>();

		// ?? Track valid IDs
		Set<Long> validIds = new HashSet<>();

		// ================= PROCESS =================

		for (Object[] row : orders) {

			// ?? NEW: coDetailId from last column
			Long coDetailId = row[17] != null ? ((Number) row[17]).longValue() : null;
			if (coDetailId == null)
				continue;

			validIds.add(coDetailId); // ?? track valid

			String indentNo = (String) row[0];
			String itemCode = (String) row[1];
			String unit = (String) row[16];

			String key = itemCode + "_" + indentNo;

			BigDecimal quantity = safe((BigDecimal) row[2]);
			BigDecimal gsm = safe((BigDecimal) row[3]);
			BigDecimal sizeA = safe((BigDecimal) row[4]);
			BigDecimal sizeB = safe((BigDecimal) row[5]);

			LocalDate ccDate = (LocalDate) row[6];
			String modeOfPacking = (String) row[7];

			Long productId = row[8] != null ? ((Number) row[8]).longValue() : null;
			Long customer = row[9] != null ? ((Number) row[9]).longValue() : null;
			Long dealerDirectCustomer = row[10] != null ? ((Number) row[10]).longValue() : null;

			String billTo = (String) row[11];
			String orderNo = (String) row[12];

			LocalDate purchaseDate = (LocalDate) row[13];
			String poNumber = (String) row[14];
			String deliveryAddress = (String) row[15];
			String status = row[18] != null ? (String) row[18] : "Open";

			// ===== GET VALUES =====

			BigDecimal planned = getValue(plannedByUnit, unit, key);
			BigDecimal produced = getValue(producedByUnit, unit, key);
			BigDecimal finished = getValue(finishedByUnit, unit, key);
			BigDecimal dispatched = getValue(dispatchByUnit, unit, key);
			BigDecimal stocked = getValue(stockByUnit, unit, key);
			BigDecimal wip = getValue(wipByUnit, unit, key);

			BigDecimal converted = "Sheet".equalsIgnoreCase(modeOfPacking) ? finished
					: getValue(convertByUnit, unit, key);

			// ===== UPSERT USING coDetailId =====

			DispatchReportTracking tracking = batchMap.get(coDetailId);

			if (tracking == null) {
				tracking = existingMap.get(coDetailId);

				if (tracking == null) {
					tracking = new DispatchReportTracking();
					tracking.setCoDetailId(coDetailId); // ?? IMPORTANT
				}

				batchMap.put(coDetailId, tracking);
			}

			// ===== SET VALUES =====

			tracking.setUnit(unit);
			tracking.setIndentNo(indentNo);
			tracking.setItemCode(itemCode);
			tracking.setBillTo(billTo);
			tracking.setDealerDirectCustomer(dealerDirectCustomer);
			tracking.setCustomer(customer);
			tracking.setQuantity(quantity);
			tracking.setGsm(gsm);
			tracking.setSizeA(sizeA);
			tracking.setSizeB(sizeB);
			tracking.setCcDate(ccDate);
			tracking.setProductId(productId);
			tracking.setOrderId(orderNo);
			tracking.setPurchaseDate(purchaseDate);
			tracking.setPoNumber(poNumber);
			tracking.setIndentDate(purchaseDate);
			tracking.setDeliveryAddress(deliveryAddress);
			tracking.setStatus(status);

			tracking.setPlannedQty(convertKgToMt(planned));
			tracking.setProducedQty(convertKgToMt(produced));
			tracking.setConvertedQty(convertKgToMt(converted));
			tracking.setFinishedQty(convertKgToMt(finished));
			tracking.setDispatchedQty(convertKgToMt(dispatched));
			tracking.setStock(convertKgToMt(stocked));
			tracking.setWipQty(convertKgToMt(wip));
		}

		// ================= DELETE OLD RECORDS =================

		List<Long> idsToDelete = existingMap.keySet().stream().filter(id -> !validIds.contains(id))
				.collect(Collectors.toList());

		if (!idsToDelete.isEmpty()) {
			dispatchTrackingReportRepo.deleteByCoDetailIdIn(idsToDelete);
		}

		// ================= SAVE =================

		dispatchTrackingReportRepo.saveAll(batchMap.values());
	}

//	@Transactional
//	private void reportGenerationForAllUnit() {
//
//		List<Object[]> orders = coDetailRepo.findRequiredData();
//		if (orders == null || orders.isEmpty())
//			return;
//
//		// ================= LOAD DATA =================
//
//		List<Object[]> plannedPM2 = importMARepo.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> producedPM2 = jumboRollEntryItemDetailsRepo.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> finishedPM2 = fGProductionDetailsRepo.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> convertPM2 = ordermonitoringReporttableRepo.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> dispatchPM2 = fGDISPATCHDetailsRepo.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> stockPM2 = SUMMARYSTOCKDETAILSRepo.findTotalGroupByItemCodeANDOrdernumber();
//
//		List<Object[]> plannedPM4 = importMARepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> producedPM4 = jumboRollEntryItemDetailsRepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> finishedPM4 = fGProductionDetailsRepoPM4.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> convertPM4 = ordermonitoringReporttableRepoPM4.findTotalGroupByITEMCODEANDINDENTNO();
//		List<Object[]> dispatchPM4 = fGDISPATCHDetailsRepoPM4.findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();
//		List<Object[]> stockPM4 = SUMMARYSTOCKDETAILSRepoPM4.findTotalGroupByItemCodeANDOrdernumber();
//
//		// ================= MAPS =================
//
//		Map<String, BigDecimal> plannedMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> plannedMapPM4 = new HashMap<>();
//		Map<String, BigDecimal> producedMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> producedMapPM4 = new HashMap<>();
//		Map<String, BigDecimal> finishedMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> finishedMapPM4 = new HashMap<>();
//		Map<String, BigDecimal> convertMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> convertMapPM4 = new HashMap<>();
//		Map<String, BigDecimal> dispatchMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> dispatchMapPM4 = new HashMap<>();
//		Map<String, BigDecimal> stockMapPM2 = new HashMap<>();
//		Map<String, BigDecimal> stockMapPM4 = new HashMap<>();
//
//		fillMap(plannedPM2, plannedMapPM2);
//		fillMap(plannedPM4, plannedMapPM4);
//		fillMap(producedPM2, producedMapPM2);
//		fillMap(producedPM4, producedMapPM4);
//		fillMap(finishedPM2, finishedMapPM2);
//		fillMap(finishedPM4, finishedMapPM4);
//		fillMap(convertPM2, convertMapPM2);
//		fillMap(convertPM4, convertMapPM4);
//		fillMap(dispatchPM2, dispatchMapPM2);
//		fillMap(dispatchPM4, dispatchMapPM4);
//		fillMap(stockPM2, stockMapPM2);
//		fillMap(stockPM4, stockMapPM4);
//
//		// ================= UNIT MAP =================
//
//		Map<String, Map<String, BigDecimal>> plannedByUnit = new HashMap<>();
//		plannedByUnit.put("PM 2", plannedMapPM2);
//		plannedByUnit.put("PM 4", plannedMapPM4);
//
//		Map<String, Map<String, BigDecimal>> producedByUnit = new HashMap<>();
//		producedByUnit.put("PM 2", producedMapPM2);
//		producedByUnit.put("PM 4", producedMapPM4);
//
//		Map<String, Map<String, BigDecimal>> finishedByUnit = new HashMap<>();
//		finishedByUnit.put("PM 2", finishedMapPM2);
//		finishedByUnit.put("PM 4", finishedMapPM4);
//
//		Map<String, Map<String, BigDecimal>> convertByUnit = new HashMap<>();
//		convertByUnit.put("PM 2", convertMapPM2);
//		convertByUnit.put("PM 4", convertMapPM4);
//
//		Map<String, Map<String, BigDecimal>> dispatchByUnit = new HashMap<>();
//		dispatchByUnit.put("PM 2", dispatchMapPM2);
//		dispatchByUnit.put("PM 4", dispatchMapPM4);
//
//		Map<String, Map<String, BigDecimal>> stockByUnit = new HashMap<>();
//		stockByUnit.put("PM 2", stockMapPM2);
//		stockByUnit.put("PM 4", stockMapPM4);
//
//		// ================= LOAD EXISTING =================
//
//		List<DispatchReportTracking> existingList = dispatchTrackingReportRepo.findAll();
//
//		Map<String, DispatchReportTracking> existingMap = new HashMap<>();
//		for (DispatchReportTracking e : existingList) {
//			String key = e.getUnit() + "_" + e.getItemCode() + "_" + e.getIndentNo() + "_" + e.getOrderId() + "_"
//					+ e.getCcDate();
//			existingMap.put(key, e);
//		}
//
//		// ================= PROCESS =================
//
//		List<DispatchReportTracking> batchList = new ArrayList<>();
//
//		for (Object[] row : orders) {
//
//			String indentNo = (String) row[0];
//			String itemCode = (String) row[1];
//			String unit = (String) row[16];
//
//			String key = itemCode + "_" + indentNo;
//
//			BigDecimal quantity = safe((BigDecimal) row[2]);
//			BigDecimal gsm = safe((BigDecimal) row[3]);
//			BigDecimal sizeA = safe((BigDecimal) row[4]);
//			BigDecimal sizeB = safe((BigDecimal) row[5]);
//
//			LocalDate ccDate = (LocalDate) row[6];
//			String modeOfPacking = (String) row[7];
//
//			Long productId = row[8] != null ? ((Number) row[8]).longValue() : null;
//			Long customer = row[9] != null ? ((Number) row[9]).longValue() : null;
//			Long dealerDirectCustomer = row[10] != null ? ((Number) row[10]).longValue() : null;
//
//			String billTo = (String) row[11];
//			String orderNo = (String) row[12];
//
//			LocalDate purchaseDate = (LocalDate) row[13];
//			String poNumber = (String) row[14];
//			String deliveryAddress = (String) row[15];
//
//			Long customerId = "Self".equalsIgnoreCase(billTo) ? dealerDirectCustomer : customer;
//
//			Map<String, BigDecimal> plannedMap = plannedByUnit.get(unit);
//			Map<String, BigDecimal> producedMap = producedByUnit.get(unit);
//			Map<String, BigDecimal> finishedMap = finishedByUnit.get(unit);
//			Map<String, BigDecimal> convertMap = convertByUnit.get(unit);
//			Map<String, BigDecimal> dispatchMap = dispatchByUnit.get(unit);
//			Map<String, BigDecimal> stockMap = stockByUnit.get(unit);
//
//			BigDecimal planned = plannedMap != null ? plannedMap.getOrDefault(key, BigDecimal.ZERO) : BigDecimal.ZERO;
//			BigDecimal produced = producedMap != null ? producedMap.getOrDefault(key, BigDecimal.ZERO)
//					: BigDecimal.ZERO;
//			BigDecimal finished = finishedMap != null ? finishedMap.getOrDefault(key, BigDecimal.ZERO)
//					: BigDecimal.ZERO;
//			BigDecimal dispatched = dispatchMap != null ? dispatchMap.getOrDefault(key, BigDecimal.ZERO)
//					: BigDecimal.ZERO;
//			BigDecimal stocked = stockMap != null ? stockMap.getOrDefault(key, BigDecimal.ZERO) : BigDecimal.ZERO;
//
//			BigDecimal converted = "Sheet".equalsIgnoreCase(modeOfPacking) ? finished
//					: (convertMap != null ? convertMap.getOrDefault(key, BigDecimal.ZERO) : BigDecimal.ZERO);
//
//			// UPSERT
//			String mapKey = unit + "_" + itemCode + "_" + indentNo + "_" + orderNo + "_" + ccDate;
//
//			DispatchReportTracking tracking = existingMap.get(mapKey);
//			if (tracking == null) {
//				tracking = new DispatchReportTracking();
//			}
//
//			tracking.setUnit(unit);
//			tracking.setIndentNo(indentNo);
//			tracking.setItemCode(itemCode);
//			tracking.setCustomerId(customerId);
//			tracking.setQuantity(quantity);
//			tracking.setGsm(gsm);
//			tracking.setSizeA(sizeA);
//			tracking.setSizeB(sizeB);
//			tracking.setCcDate(ccDate);
//			tracking.setProductId(productId);
//			tracking.setOrderId(orderNo);
//			tracking.setPurchaseDate(purchaseDate);
//			tracking.setPoNumber(poNumber);
//			tracking.setIndentDate(purchaseDate);
//			tracking.setDeliveryAddress(deliveryAddress);
//
//			tracking.setPlannedQty(convertKgToMt(planned));
//			tracking.setProducedQty(convertKgToMt(produced));
//			tracking.setConvertedQty(convertKgToMt(converted));
//			tracking.setFinishedQty(convertKgToMt(finished));
//			tracking.setDispatchedQty(convertKgToMt(dispatched));
//			tracking.setStock(convertKgToMt(stocked));
//
//			batchList.add(tracking);
//		}
//
//		// ================= SAVE =================
//
//		dispatchTrackingReportRepo.saveAll(batchList);
//	}

	private void fillMap(List<Object[]> list, Map<String, BigDecimal> map) {
		for (Object[] row : list) {
			String key = row[0] + "_" + row[1];
			BigDecimal value = row[2] != null
					? (row[2] instanceof BigDecimal ? (BigDecimal) row[2]
							: BigDecimal.valueOf(((Number) row[2]).doubleValue()))
					: BigDecimal.ZERO;

			map.put(key, value);
		}
	}

	private BigDecimal convertKgToMt(BigDecimal value) {
		if (value == null)
			return BigDecimal.ZERO;
		return value.divide(new BigDecimal("1000"), 3, RoundingMode.HALF_UP);
	}

	private BigDecimal safe(BigDecimal val) {
		return val == null ? BigDecimal.ZERO : val;
	}

	public List<DispatchReportTracking> getLastMonthData() {
		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusWeeks(1);

		return dispatchTrackingReportRepo.findWithOptionalUnitStatusOpened(startDate, endDate, null, null, null, null);
//		return dispatchTrackingReportRepo.findAll();
	}

	public List<DispatchReportTracking> searchDispatchReport(DispatchReportTracking dispatchReportTracking) {

		if (dispatchReportTracking == null)
			return Collections.emptyList();

		List<Specification<DispatchReportTracking>> specs = new ArrayList<>();

		if (dispatchReportTracking.getCcFromDate() != null) {
			specs.add(DispatchOrderReportSpecification.ordFromDate(dispatchReportTracking.getCcFromDate()));
		}
		if (dispatchReportTracking.getCcToDate() != null) {
			specs.add(DispatchOrderReportSpecification.ordTillDate(dispatchReportTracking.getCcToDate()));
		}
		if (dispatchReportTracking.getPoFromDate() != null) {
			specs.add(DispatchOrderReportSpecification.PurchaseFromDate(dispatchReportTracking.getPoFromDate()));
		}
		if (dispatchReportTracking.getPoToDate() != null) {
			specs.add(DispatchOrderReportSpecification.PurchaseToDate(dispatchReportTracking.getPoToDate()));
		}
		if (dispatchReportTracking.getUnit() != null && !dispatchReportTracking.getUnit().isEmpty()) {
			specs.add(DispatchOrderReportSpecification.unit(dispatchReportTracking.getUnit()));
		}
		if (dispatchReportTracking.getProductId() != null && dispatchReportTracking.getProductId() > 0) {
			specs.add(DispatchOrderReportSpecification.product(dispatchReportTracking.getProductId()));
		}
		if (dispatchReportTracking.getDealerDirectCustomer() != null
				&& dispatchReportTracking.getDealerDirectCustomer() > 0) {
			specs.add(DispatchOrderReportSpecification
					.dealerDirectCustomerId(dispatchReportTracking.getDealerDirectCustomer()));
		}
		if (dispatchReportTracking.getDealerDirectCustomer() != null
				&& dispatchReportTracking.getDealerDirectCustomer() > 0) {
			specs.add(DispatchOrderReportSpecification.customerId(dispatchReportTracking.getDealerDirectCustomer()));
		}
		if (dispatchReportTracking.getStatus() != null && !dispatchReportTracking.getStatus().isEmpty()) {
			specs.add(DispatchOrderReportSpecification.status(dispatchReportTracking.getStatus()));
		}

		Specification<DispatchReportTracking> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return dispatchTrackingReportRepo.findAll(combinedSpec, Sort.by(Sort.Direction.DESC, "ccDate"));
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

	public StreamingResponseBody writeExcel(DispatchReportTracking dispatchReportTracking) {

//		List<DispatchReportTracking> dispatchReports = new ArrayList<DispatchReportTracking>();
//		if (dispatchReportTracking.getFromDate() != null) {
//			dispatchReportTracking.setStatus(null);
//			dispatchReports = searchDispatchReport(dispatchReportTracking);
//		} else {
//			LocalDate endDate = LocalDate.now();
//			LocalDate startDate = endDate.minusWeeks(1);
//			dispatchReports = dispatchTrackingReportRepo.findWithOptionalUnit(startDate, endDate,
//					dispatchReportTracking.getUnit(), dispatchReportTracking.getDealerDirectCustomer(),
//					dispatchReportTracking.getCustomer(), dispatchReportTracking.getProductId());
//		}
		List<DispatchReportTracking> dispatchReports = searchDispatchReport(dispatchReportTracking);
		Workbook book = new XSSFWorkbook();
		CellStyle headerStyle = createHeaderStyle(book);

		CellStyle wrapStyle = book.createCellStyle();
		wrapStyle.setWrapText(true);

		CreationHelper creationHelper = book.getCreationHelper();
		// Date only
		CellStyle dateCellStyle = book.createCellStyle();
		dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy"));

		// Date + Time (12-hour format)
		CellStyle dateTimeCellStyle = book.createCellStyle();
		dateTimeCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("dd-mm-yyyy hh:mm AM/PM"));

		try {
			LocalDate fromDate;
			LocalDate toDate;

			// Case 1: Both dates passed
			if (dispatchReportTracking.getFromDate() != null && dispatchReportTracking.getToDate() != null) {

				fromDate = dispatchReportTracking.getFromDate();
				toDate = dispatchReportTracking.getToDate();
			}

			// Case 2: Only fromDate passed
			else if (dispatchReportTracking.getFromDate() != null) {

				fromDate = dispatchReportTracking.getFromDate();
				toDate = LocalDate.now(); // default to today
			}

			// Case 3: Nothing passed
			else {
				toDate = LocalDate.now();
				fromDate = toDate.minusMonths(1); // default last 1 month
			}

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

			String sheetName = fromDate.format(formatter) + "_to_" + toDate.format(formatter);

			Sheet sheet = book.createSheet(sheetName);

//			Sheet sheet = book.createSheet("Dispatch Report");
			String[] headers = { "Unit", "Customer Name", "PO No", "PO Date", "Indent No", "Indent Date", "Order No",
					"Item Code", "Product", "GSM", "Size A", "Size B", "Booked Qty", "Planned Qty", "Produced Qty",
					"Converted Qty", "Finished Qty", "Dispatched Qty", "Stock", "WIP", "CC Date", "Sales Person",
					"Delivery Addr." };
			int rowNum = 0;
			Row rowHeader = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = rowHeader.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
				sheet.autoSizeColumn(i);
			}

			Sheet summarySheet = book.createSheet("Unit Summary");

			String[] summaryHeaders = { "Unit", "Dispatch Plan Qty", "On Time Dispatch Qty", "Late Delivery Qty",
					"Early Delivery Qty", "Dispatched Qty" };

			int summaryRowNum = 0;

			// Header Row
			Row summaryHeaderRow = summarySheet.createRow(summaryRowNum++);
			for (int i = 0; i < summaryHeaders.length; i++) {
				Cell cell = summaryHeaderRow.createCell(i);
				cell.setCellValue(summaryHeaders[i]);
				cell.setCellStyle(headerStyle);
			}

			System.out.println("Dispatch Report Size : " + dispatchReports.size());
			if (dispatchReports.size() > 0) {
				Map<String, OrderDispatchReportUnitSummaryDto> summaryMap = new LinkedHashMap<>();
				for (DispatchReportTracking dispatchReport : dispatchReports) {
					Row row = sheet.createRow(rowNum++);
					setCellValue(row, 0, dispatchReport.getUnit());
					if ("Self".equalsIgnoreCase(dispatchReport.getBillTo())) {
						setCellValue(row, 1, dispatchReport.getDealers().getCustomerName());
					} else
						setCellValue(row, 1, dispatchReport.getCustomers().getCustomerName());
					setCellValue(row, 2, dispatchReport.getPoNumber());
					setCellValueForDate(row, 3, dispatchReport.getPurchaseDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 4, dispatchReport.getIndentNo());
					setCellValueForDate(row, 5, dispatchReport.getIndentDate(), dateCellStyle, dateTimeCellStyle);
					setCellValue(row, 6, dispatchReport.getOrderId());
					setCellValue(row, 7, dispatchReport.getItemCode());
					setCellValue(row, 8, dispatchReport.getProduct().getQuality());
					setCellValueForNumber(row, 9, dispatchReport.getGsm().doubleValue());
					setCellValueForNumber(row, 10, dispatchReport.getSizeA().doubleValue());
					setCellValueForNumber(row, 11, dispatchReport.getSizeB().doubleValue());
					setCellValueForNumber(row, 12, dispatchReport.getQuantity().doubleValue());
					setCellValueForNumber(row, 13, dispatchReport.getPlannedQty().doubleValue());
					setCellValueForNumber(row, 14, dispatchReport.getProducedQty().doubleValue());
					setCellValueForNumber(row, 15, dispatchReport.getConvertedQty().doubleValue());
					setCellValueForNumber(row, 16, dispatchReport.getFinishedQty().doubleValue());
					setCellValueForNumber(row, 17, dispatchReport.getDispatchedQty().doubleValue());
					setCellValueForNumber(row, 18, dispatchReport.getStock().doubleValue());
					setCellValueForNumber(row, 19, dispatchReport.getWipQty().doubleValue());
					setCellValueForDate(row, 20, dispatchReport.getCcDate(), dateCellStyle, dateTimeCellStyle);
					if ("Self".equalsIgnoreCase(dispatchReport.getBillTo())) {
						setCellValue(row, 21,
								dispatchReport.getDealers().getUser() != null
										? dispatchReport.getDealers().getUser().getPersonName()
										: "");
					} else {
						setCellValue(row, 21,
								dispatchReport.getCustomers().getUser() != null
										? dispatchReport.getCustomers().getUser().getPersonName()
										: "");
					}
					setCellValue(row, 22,
							dispatchReport.getDeliveryAddress() != null ? dispatchReport.getDeliveryAddress() : "");

					String key = dispatchReport.getUnit();

					OrderDispatchReportUnitSummaryDto summary = summaryMap.computeIfAbsent(key, k -> {
						OrderDispatchReportUnitSummaryDto s = new OrderDispatchReportUnitSummaryDto();
						s.setUnit(key);
						return s;
					});

					summary.setDispatchPlanQty(summary.getDispatchPlanQty().add(dispatchReport.getQuantity()));
					summary.setDispatchedQty(summary.getDispatchedQty().add(dispatchReport.getDispatchedQty()));
					List<InvoiceDetail> invoices = invoiceDetailsRepo.findByRowId(dispatchReport.getCoDetailId());

					for (InvoiceDetail invoice : invoices) {

						if (invoice.getInvoicedQty() == null) {
							continue;
						}

						LocalDate invoiceDate = null;

						if (invoice.getInvoiceHdr() != null) {
							invoiceDate = invoice.getInvoiceHdr().getInvoiceDate();
						}

						LocalDate ccDate = dispatchReport.getCcDate();

						if (invoiceDate == null || ccDate == null) {
							continue;
						}

						BigDecimal qty = invoice.getInvoicedQty();

						if (invoiceDate.isEqual(ccDate)) {

							summary.setOnTimeDispatchQty(summary.getOnTimeDispatchQty().add(qty));

						} else if (invoiceDate.isAfter(ccDate)) {

							summary.setLateDeliveryQty(summary.getLateDeliveryQty().add(qty));

						} else {

							summary.setEarlyDeliveryQty(summary.getEarlyDeliveryQty().add(qty));
						}
					}
				}
				List<OrderDispatchReportUnitSummaryDto> sortedSummaries = summaryMap.values().stream()
						.sorted(Comparator.comparingInt(s -> {
							String unit = s.getUnit();
							try {
								return Integer.parseInt(unit.replaceAll("\\D+", ""));
							} catch (Exception e) {
								return Integer.MAX_VALUE;
							}
						})).collect(Collectors.toList());
				for (OrderDispatchReportUnitSummaryDto summary : sortedSummaries) {

					Row row = summarySheet.createRow(summaryRowNum++);

					BigDecimal dispatchedQty = summary.getDispatchedQty() == null ? BigDecimal.ZERO
							: summary.getDispatchedQty();

					BigDecimal onTimeQty = summary.getOnTimeDispatchQty() == null ? BigDecimal.ZERO
							: summary.getOnTimeDispatchQty();

					BigDecimal earlyQty = summary.getEarlyDeliveryQty() == null ? BigDecimal.ZERO
							: summary.getEarlyDeliveryQty();

					BigDecimal lateQty = summary.getLateDeliveryQty() == null ? BigDecimal.ZERO
							: summary.getLateDeliveryQty();

					int col = 0;

					setCellValue(row, col++, summary.getUnit());
					setCellValueForNumber(row, col++, summary.getDispatchPlanQty().doubleValue());
					setCellValueForNumber(row, col++, onTimeQty.doubleValue());
					setCellValueForNumber(row, col++, lateQty.doubleValue());
					setCellValueForNumber(row, col++, earlyQty.doubleValue());
					setCellValueForNumber(row, col++, dispatchedQty.doubleValue());

				}
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}
			for (int i = 0; i < summaryHeaders.length; i++) {
				summarySheet.autoSizeColumn(i);
			}
		} catch (

		Exception e) {
			e.printStackTrace();
		}
		return outputstream -> {
			try {
				book.write(outputstream);
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				book.close();
			}
		};
	}

	public String updateStatus(DispatchReportTracking report) {

		if (report == null || report.getId() == null) {
			throw new RuntimeException("Invalid request: ID is required");
		}

		DispatchReportTracking dispatch = dispatchTrackingReportRepo.findById(report.getId())
				.orElseThrow(() -> new RuntimeException("Dispatch Report not found"));

		String userName = SecurityUtils.getCurrentUser().getUsername();

		dispatch.setStatus("Closed");
		dispatch.setClosedBy(userName);
		dispatch.setClosedOn(LocalDate.now());

		dispatchTrackingReportRepo.save(dispatch);

		return "Status Updated Successfully";
	}

	// --------------------------------------For Unit
	// Wise------------------------------------------

//	public List<UnitWiseDispatchDTO> getUnitWiseDispatch(LocalDate startDate, LocalDate endDate) {
//
//		LocalDate monthStartDate = startDate.withDayOfMonth(1);
//		LocalDate backlogEndDate = startDate.minusDays(1);
//
//		List<Object[]> dispatchRecords = coDetailRepo.getUnitWiseDispatch(startDate, endDate);
//
//		List<Object[]> pendingRecords = coDetailRepo.getUnitWisePendingQty(monthStartDate, endDate);
//
//		List<Object[]> backlogRecords = new ArrayList<>();
//
//		if (!backlogEndDate.isBefore(monthStartDate)) {
//			backlogRecords = coDetailRepo.getUnitWiseBackLogQty(monthStartDate, backlogEndDate);
//		}
//
//		Map<String, BigDecimal> pendingMap = pendingRecords.stream().collect(Collectors.toMap(row -> (String) row[0],
//				row -> row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1]));
//
//		Map<String, BigDecimal> backlogMap = backlogRecords.stream().collect(Collectors.toMap(row -> (String) row[0],
//				row -> row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1]));
//
//		List<UnitWiseDispatchDTO> response = new ArrayList<>();
//
//		for (Object[] row : dispatchRecords) {
//
//			String unit = (String) row[0];
//
//			response.add(UnitWiseDispatchDTO.builder().unit(unit).dispatchPlanQty((BigDecimal) row[1])
//					.earlyQty((BigDecimal) row[2]).onTimeQty((BigDecimal) row[3]).lateQty((BigDecimal) row[4])
//					.totalDispatchedQty((BigDecimal) row[5]).pendingQty(pendingMap.getOrDefault(unit, BigDecimal.ZERO))
//					.backLogQty(backlogMap.getOrDefault(unit, BigDecimal.ZERO)).build());
//		}
//
//		return response;
//	}

//	public List<CustomerDispatchDTO> getCustomerUnitWiseDispatch(String unit, LocalDate startDate, LocalDate endDate) {
//
//		LocalDate monthStartDate = startDate.withDayOfMonth(1);
//		LocalDate backlogEndDate = startDate.minusDays(1);
//
//		List<Object[]> records = coDetailRepo.getCustomerUnitWiseDispatch(unit, startDate, endDate);
//
//		List<Object[]> pendingRecords = coDetailRepo.getUnitWiseCustomerPendingQty(unit, monthStartDate, endDate);
//
//		List<Object[]> backlogRecords = backlogEndDate.isBefore(monthStartDate) ? new ArrayList<>()
//				: coDetailRepo.getUnitWiseCustomerBacklogQty(unit, monthStartDate, backlogEndDate);
//
//		Map<String, CustomerDispatchDTO.CustomerDispatchDTOBuilder> dtoMap = new HashMap<>();
//
//		// Dispatch Records
//		for (Object[] row : records) {
//
//			String key = row[0] + "_" + row[1];
//
//			dtoMap.put(key,
//					CustomerDispatchDTO.builder().customerId(row[0] == null ? null : ((Number) row[0]).longValue())
//							.dealerId(row[1] == null ? null : ((Number) row[1]).longValue()).dealerName((String) row[2])
//							.customerName((String) row[3]).dispatchPlanQty((BigDecimal) row[4])
//							.earlyQty((BigDecimal) row[5]).onTimeQty((BigDecimal) row[6]).lateQty((BigDecimal) row[7])
//							.totalDispatchedQty((BigDecimal) row[8]).pendingQty(BigDecimal.ZERO)
//							.backLogQty(BigDecimal.ZERO));
//		}
//
//		// Pending Records
//		for (Object[] row : pendingRecords) {
//
//			String key = row[0] + "_" + row[1];
//
//			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);
//
//			if (builder != null) {
//
//				builder.pendingQty((BigDecimal) row[2]);
//
//			} else {
//
//				dtoMap.put(key,
//						CustomerDispatchDTO.builder().customerId(row[0] == null ? null : ((Number) row[0]).longValue())
//								.dealerId(row[1] == null ? null : ((Number) row[1]).longValue())
//								.dealerName((String) row[3]).customerName((String) row[4])
//								.dispatchPlanQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO)
//								.lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
//								.pendingQty((BigDecimal) row[2]).backLogQty(BigDecimal.ZERO));
//			}
//		}
//
//		// Backlog Records
//		for (Object[] row : backlogRecords) {
//
//			String key = row[0] + "_" + row[1];
//
//			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);
//
//			if (builder != null) {
//
//				builder.backLogQty((BigDecimal) row[2]);
//
//			} else {
//
//				dtoMap.put(key,
//						CustomerDispatchDTO.builder().customerId(row[0] == null ? null : ((Number) row[0]).longValue())
//								.dealerId(row[1] == null ? null : ((Number) row[1]).longValue())
//								.dealerName((String) row[3]).customerName((String) row[4])
//								.dispatchPlanQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO)
//								.lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
//								.pendingQty(BigDecimal.ZERO).backLogQty((BigDecimal) row[2]));
//			}
//		}
//
//		return dtoMap.values().stream().map(CustomerDispatchDTO.CustomerDispatchDTOBuilder::build)
//				.collect(Collectors.toList());
//	}

//	public List<ProductDispatchDTO> getProductWiseDispatch(String unit, Long customerId, Long dealerId,
//			LocalDate startDate, LocalDate endDate) {
//
//		LocalDate monthStartDate = startDate.withDayOfMonth(1);
//		LocalDate backlogEndDate = startDate.minusDays(1);
//
//		List<Object[]> records = coDetailRepo.getProductWiseDispatch(unit, customerId, dealerId, startDate, endDate);
//
//		List<Object[]> pendingRecords = coDetailRepo.getUnitWiseProductPendingQty(unit, customerId, dealerId,
//				monthStartDate, endDate);
//
//		List<Object[]> backlogRecords = backlogEndDate.isBefore(monthStartDate) ? new ArrayList<>()
//				: coDetailRepo.getUnitWiseProductBacklogQty(unit, customerId, dealerId, monthStartDate, backlogEndDate);
//
//		Map<Long, ProductDispatchDTO.ProductDispatchDTOBuilder> dtoMap = new HashMap<>();
//
//		// Dispatch Records
//		for (Object[] row : records) {
//
//			Long productId = ((Number) row[0]).longValue();
//
//			dtoMap.put(productId, ProductDispatchDTO.builder().productId(productId).productName((String) row[1])
//					.dispatchPlanQty((BigDecimal) row[2]).earlyQty((BigDecimal) row[3]).onTimeQty((BigDecimal) row[4])
//					.lateQty((BigDecimal) row[5]).totalDispatchedQty((BigDecimal) row[6]).pendingQty(BigDecimal.ZERO)
//					.backLogQty(BigDecimal.ZERO));
//		}
//
//		// Pending Records
//		for (Object[] row : pendingRecords) {
//
//			Long productId = ((Number) row[0]).longValue();
//			BigDecimal pendingQty = row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1];
//
//			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);
//
//			if (builder != null) {
//
//				builder.pendingQty(pendingQty);
//
//			} else {
//
//				dtoMap.put(productId,
//						ProductDispatchDTO.builder().productId(productId).productName((String) row[2])
//								.dispatchPlanQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO)
//								.lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO).pendingQty(pendingQty)
//								.backLogQty(BigDecimal.ZERO));
//			}
//		}
//
//		// Backlog Records
//		for (Object[] row : backlogRecords) {
//
//			Long productId = ((Number) row[0]).longValue();
//			BigDecimal backlogQty = row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1];
//
//			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);
//
//			if (builder != null) {
//
//				builder.backLogQty(backlogQty);
//
//			} else {
//
//				dtoMap.put(productId,
//						ProductDispatchDTO.builder().productId(productId).productName((String) row[2])
//								.dispatchPlanQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO)
//								.lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
//								.pendingQty(BigDecimal.ZERO).backLogQty(backlogQty));
//			}
//		}
//
//		return dtoMap.values().stream().map(ProductDispatchDTO.ProductDispatchDTOBuilder::build)
//				.collect(Collectors.toList());
//	}

	public List<UnitWiseDispatchDTO> getUnitWiseDispatch(LocalDate startDate, LocalDate endDate) {

//		LocalDate monthStartDate = startDate.withDayOfMonth(1);
		LocalDate monthStartDate = LocalDate.of(2026, 4, 1);
		LocalDate backlogEndDate = startDate.minusDays(1);
//		LocalDate monthStartDate = startDate;
//		LocalDate backlogEndDate = endDate;

		List<Object[]> dispatchRecords = coDetailRepo.getUnitWiseDispatchAndOnTime(startDate, endDate);

		List<Object[]> pendingRecords = coDetailRepo.getUnitWisePendingQty(monthStartDate, endDate);

		List<Object[]> backlogRecords = new ArrayList<>();
		List<Object[]> backlogRecordsByGivenDate = coDetailRepo.getUnitWiseBackLogQty(startDate, endDate);
		if (!backlogEndDate.isBefore(monthStartDate)) {
			backlogRecords = coDetailRepo.getUnitWiseBackLogQty(monthStartDate, backlogEndDate);
		}
		Map<String, BigDecimal> backlogRecordsByGivenDateMap = backlogRecordsByGivenDate.stream()
		        .collect(Collectors.toMap(row -> (String) row[0],
		                row -> row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1]));
		Map<String, BigDecimal> pendingMap = pendingRecords.stream().collect(Collectors.toMap(row -> (String) row[0],
				row -> row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1]));

		Map<String, BigDecimal> backlogMap = backlogRecords.stream().collect(Collectors.toMap(row -> (String) row[0],
				row -> row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1]));

		List<Object[]> earlyRecords = invoiceDetailsRepo.getUnitWiseEarlyQty(startDate, endDate);

		List<Object[]> advanceEarlyRecords = invoiceDetailsRepo.getUnitWiseAdvanceEarlyQty(endDate);

		List<Object[]> lateRecords = invoiceDetailsRepo.getUnitWiseLateQty(startDate, endDate);

		List<Object[]> totalRecords = invoiceDetailsRepo.getUnitWiseTotalDispatchedQty(startDate, endDate);

		Map<String, BigDecimal> earlyMap = earlyRecords.stream().collect(Collectors.toMap(row -> (String) row[0],
				row -> row[1] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[1])));

		Map<String, BigDecimal> advanceEarlyMap = advanceEarlyRecords.stream()
				.collect(Collectors.toMap(row -> (String) row[0],
						row -> row[1] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[1])));

		Map<String, BigDecimal> lateMap = lateRecords.stream().collect(Collectors.toMap(row -> (String) row[0],
				row -> row[1] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[1])));

		Map<String, BigDecimal> totalMap = totalRecords.stream().collect(Collectors.toMap(row -> (String) row[0],
				row -> row[1] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[1])));

		List<UnitWiseDispatchDTO> response = new ArrayList<>();

		for (Object[] row : dispatchRecords) {

			String unit = (String) row[0];

			response.add(UnitWiseDispatchDTO.builder().unit(unit).dispatchPlanQty((BigDecimal) row[1])
					.earlyQty(earlyMap.getOrDefault(unit, BigDecimal.ZERO))
					.advanceEarlyQty(advanceEarlyMap.getOrDefault(unit, BigDecimal.ZERO)).onTimeQty((BigDecimal) row[2])
					.lateQty(lateMap.getOrDefault(unit, BigDecimal.ZERO))
					.totalDispatchedQty(totalMap.getOrDefault(unit, BigDecimal.ZERO))
					.pendingQty(pendingMap.getOrDefault(unit, BigDecimal.ZERO))
					.backLogQty(backlogMap.getOrDefault(unit, BigDecimal.ZERO))
					.backLogQtyByGivenDate(backlogRecordsByGivenDateMap.getOrDefault(unit, BigDecimal.ZERO))
					.build());
		}

		return response;
	}

	private BigDecimal convertDoubleToBigDecimal(BigDecimal val) {
		return val == null ? BigDecimal.ZERO : val.divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
	}

	public List<CustomerDispatchDTO> getCustomerUnitWiseDispatch(String unit, LocalDate startDate, LocalDate endDate) {

//		LocalDate monthStartDate = startDate.withDayOfMonth(1);
		LocalDate monthStartDate = LocalDate.of(2026, 4, 1);
		LocalDate backlogEndDate = startDate.minusDays(1);

		List<Object[]> records = coDetailRepo.getCustomerUnitWiseDispatchAndOnTime(unit, startDate, endDate);

		List<Object[]> pendingRecords = coDetailRepo.getUnitWiseCustomerPendingQty(unit, monthStartDate, endDate);

		List<Object[]> backlogRecords = backlogEndDate.isBefore(monthStartDate) ? new ArrayList<>()
				: coDetailRepo.getUnitWiseCustomerBacklogQty(unit, monthStartDate, backlogEndDate);

		// Early
		List<Object[]> earlyRecords = invoiceDetailsRepo.getUnitAndCustomerWiseEarlyQty(unit, startDate, endDate);

		List<Object[]> advanceEarlyRecords = invoiceDetailsRepo.getUnitAndCustomerWiseAdvanceEarlyQty(unit, endDate);

		// Late
		List<Object[]> lateRecords = invoiceDetailsRepo.getUnitAndCustomerWiseLateQty(unit, startDate, endDate);

		// Total Dispatch
		List<Object[]> totalRecords = invoiceDetailsRepo.getUnitAndCustomerWiseTotalDispatchedQty(unit, startDate,
				endDate);

		Map<String, CustomerDispatchDTO.CustomerDispatchDTOBuilder> dtoMap = new HashMap<>();

		// Dispatch Records
		for (Object[] row : records) {

			String key = row[0] + "_" + row[1];

			dtoMap.put(key,
					CustomerDispatchDTO.builder().customerId(row[0] == null ? null : ((Number) row[0]).longValue())
							.dealerId(row[1] == null ? null : ((Number) row[1]).longValue()).dealerName((String) row[2])
							.customerName((String) row[3]).dispatchPlanQty((BigDecimal) row[4])
							.advanceEarlyQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO).onTimeQty((BigDecimal) row[5])
							.lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO).pendingQty(BigDecimal.ZERO)
							.backLogQty(BigDecimal.ZERO));
		}

		// Early Records
		for (Object[] row : earlyRecords) {

			String key = row[0] + "_" + row[1];

			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);

			String dealerName = (String) row[3];
			String customerName = (String) row[4];

			if (builder != null) {

				builder.earlyQty(row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]));

			} else {

				dtoMap.put(key, CustomerDispatchDTO.builder()
						.customerId(row[0] == null ? null : ((Number) row[0]).longValue())
						.dealerId(row[1] == null ? null : ((Number) row[1]).longValue()).customerName(customerName)
						.dealerName(dealerName).dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO)
						.earlyQty(row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]))
						.onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
						.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Advance Early Records
		for (Object[] row : advanceEarlyRecords) {

			String key = row[0] + "_" + row[1];

			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);

			String dealerName = (String) row[3];
			String customerName = (String) row[4];

			if (builder != null) {

				builder.advanceEarlyQty(
						row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]));

			} else {

				dtoMap.put(key, CustomerDispatchDTO.builder()
						.customerId(row[0] == null ? null : ((Number) row[0]).longValue())
						.dealerId(row[1] == null ? null : ((Number) row[1]).longValue()).customerName(customerName)
						.dealerName(dealerName).dispatchPlanQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO)
						.advanceEarlyQty(
								row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]))
						.onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
						.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Late Records
		for (Object[] row : lateRecords) {

			String key = row[0] + "_" + row[1];
			String dealerName = (String) row[3];
			String customerName = (String) row[4];

			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);

			if (builder != null) {

				builder.lateQty(row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]));

			} else {

				dtoMap.put(key, CustomerDispatchDTO.builder()
						.customerId(row[0] == null ? null : ((Number) row[0]).longValue())
						.dealerId(row[1] == null ? null : ((Number) row[1]).longValue()).customerName(customerName)
						.dealerName(dealerName).dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO)
						.earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO)
						.lateQty(row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]))
						.totalDispatchedQty(BigDecimal.ZERO).pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Total Dispatch
		for (Object[] row : totalRecords) {

			String key = row[0] + "_" + row[1];
			String dealerName = (String) row[3];
			String customerName = (String) row[4];

			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);

			if (builder != null) {

				builder.totalDispatchedQty(
						row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]));

			} else {

				dtoMap.put(key, CustomerDispatchDTO.builder()
						.customerId(row[0] == null ? null : ((Number) row[0]).longValue())
						.dealerId(row[1] == null ? null : ((Number) row[1]).longValue()).customerName(customerName)
						.dealerName(dealerName).dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO)
						.earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO)
						.totalDispatchedQty(
								row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]))
						.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Pending Records
		for (Object[] row : pendingRecords) {

			String key = row[0] + "_" + row[1];

			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);

			if (builder != null) {

				builder.pendingQty((BigDecimal) row[2]);

			} else {

				dtoMap.put(key,
						CustomerDispatchDTO.builder().customerId(row[0] == null ? null : ((Number) row[0]).longValue())
								.dealerId(row[1] == null ? null : ((Number) row[1]).longValue())
								.dealerName((String) row[3]).customerName((String) row[4])
								.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO)
								.earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO)
								.totalDispatchedQty(BigDecimal.ZERO).pendingQty((BigDecimal) row[2])
								.backLogQty(BigDecimal.ZERO));
			}
		}

		// Backlog Records
		for (Object[] row : backlogRecords) {

			String key = row[0] + "_" + row[1];

			CustomerDispatchDTO.CustomerDispatchDTOBuilder builder = dtoMap.get(key);

			if (builder != null) {

				builder.backLogQty((BigDecimal) row[2]);

			} else {

				dtoMap.put(key,
						CustomerDispatchDTO.builder().customerId(row[0] == null ? null : ((Number) row[0]).longValue())
								.dealerId(row[1] == null ? null : ((Number) row[1]).longValue())
								.dealerName((String) row[3]).customerName((String) row[4])
								.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO)
								.earlyQty(BigDecimal.ZERO).onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO)
								.totalDispatchedQty(BigDecimal.ZERO).pendingQty(BigDecimal.ZERO)
								.backLogQty((BigDecimal) row[2]));
			}
		}

		return dtoMap.values().stream().map(CustomerDispatchDTO.CustomerDispatchDTOBuilder::build)
				.collect(Collectors.toList());
	}

	public List<ProductDispatchDTO> getProductWiseDispatch(String unit, Long customerId, Long dealerId,
			LocalDate startDate, LocalDate endDate) {

//		LocalDate monthStartDate = startDate.withDayOfMonth(1);
		LocalDate monthStartDate = LocalDate.of(2026, 4, 1);
		LocalDate backlogEndDate = startDate.minusDays(1);

		List<Object[]> records = coDetailRepo.getProductWiseDispatchAndOnTime(unit, customerId, dealerId, startDate,
				endDate);

		List<Object[]> pendingRecords = coDetailRepo.getUnitWiseProductPendingQty(unit, customerId, dealerId,
				monthStartDate, endDate);

		List<Object[]> backlogRecords = backlogEndDate.isBefore(monthStartDate) ? new ArrayList<>()
				: coDetailRepo.getUnitWiseProductBacklogQty(unit, customerId, dealerId, monthStartDate, backlogEndDate);

		List<Object[]> earlyRecords = invoiceDetailsRepo.getUnitAndProductWiseEarlyQty(unit, customerId, dealerId,
				startDate, endDate);

		List<Object[]> advanceEarlyRecords = invoiceDetailsRepo.getUnitAndProductWiseAdvanceEarlyQty(unit, customerId,
				dealerId, endDate);

		List<Object[]> lateRecords = invoiceDetailsRepo.getUnitAndProductWiseLateQty(unit, customerId, dealerId,
				startDate, endDate);

		List<Object[]> totalRecords = invoiceDetailsRepo.getUnitAndProductWiseTotalDispatchedQty(unit, customerId,
				dealerId, startDate, endDate);

		Map<Long, ProductDispatchDTO.ProductDispatchDTOBuilder> dtoMap = new HashMap<>();

		// Dispatch Records
		for (Object[] row : records) {

			Long productId = ((Number) row[0]).longValue();

			dtoMap.put(productId, ProductDispatchDTO.builder().productId(productId).productName((String) row[1])
					.dispatchPlanQty((BigDecimal) row[2]).advanceEarlyQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO)
					.onTimeQty((BigDecimal) row[3]).lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
					.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
		}

		// Early Records
		for (Object[] row : earlyRecords) {

			Long productId = ((Number) row[0]).longValue();
			BigDecimal earlyQty = row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]);

			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);

			if (builder != null) {

				builder.earlyQty(earlyQty);

			} else {

				dtoMap.put(productId,
						ProductDispatchDTO.builder().productId(productId).productName((String) row[1])
								.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO).earlyQty(earlyQty)
								.onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
								.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Advance Early Records
		for (Object[] row : advanceEarlyRecords) {

			Long productId = ((Number) row[0]).longValue();
			BigDecimal earlyQty = row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]);

			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);

			if (builder != null) {

				builder.advanceEarlyQty(earlyQty);

			} else {

				dtoMap.put(productId,
						ProductDispatchDTO.builder().productId(productId).productName((String) row[1])
								.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(earlyQty).earlyQty(BigDecimal.ZERO)
								.onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
								.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Late Records
		for (Object[] row : lateRecords) {

			Long productId = ((Number) row[0]).longValue();
			BigDecimal lateQty = row[2] == null ? BigDecimal.ZERO : convertDoubleToBigDecimal((BigDecimal) row[2]);

			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);

			if (builder != null) {

				builder.lateQty(lateQty);

			} else {

				dtoMap.put(productId, ProductDispatchDTO.builder().productId(productId).productName((String) row[1])
						.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO)
						.onTimeQty(BigDecimal.ZERO).lateQty(lateQty).totalDispatchedQty(BigDecimal.ZERO)
						.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Total Dispatched Records
		for (Object[] row : totalRecords) {

			Long productId = ((Number) row[0]).longValue();
			BigDecimal totalDispatchedQty = row[2] == null ? BigDecimal.ZERO
					: convertDoubleToBigDecimal((BigDecimal) row[2]);

			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);

			if (builder != null) {

				builder.totalDispatchedQty(totalDispatchedQty);

			} else {

				dtoMap.put(productId, ProductDispatchDTO.builder().productId(productId).productName((String) row[1])
						.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO)
						.onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO).totalDispatchedQty(totalDispatchedQty)
						.pendingQty(BigDecimal.ZERO).backLogQty(BigDecimal.ZERO));
			}
		}

		// Pending Records
		for (Object[] row : pendingRecords) {

			Long productId = ((Number) row[0]).longValue();
			BigDecimal pendingQty = row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1];

			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);

			if (builder != null) {

				builder.pendingQty(pendingQty);

			} else {

				dtoMap.put(productId, ProductDispatchDTO.builder().productId(productId).productName((String) row[2])
						.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO)
						.onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
						.pendingQty(pendingQty).backLogQty(BigDecimal.ZERO));
			}
		}

		// Backlog Records
		for (Object[] row : backlogRecords) {

			Long productId = ((Number) row[0]).longValue();
			BigDecimal backlogQty = row[1] == null ? BigDecimal.ZERO : (BigDecimal) row[1];

			ProductDispatchDTO.ProductDispatchDTOBuilder builder = dtoMap.get(productId);

			if (builder != null) {

				builder.backLogQty(backlogQty);

			} else {

				dtoMap.put(productId, ProductDispatchDTO.builder().productId(productId).productName((String) row[2])
						.dispatchPlanQty(BigDecimal.ZERO).advanceEarlyQty(BigDecimal.ZERO).earlyQty(BigDecimal.ZERO)
						.onTimeQty(BigDecimal.ZERO).lateQty(BigDecimal.ZERO).totalDispatchedQty(BigDecimal.ZERO)
						.pendingQty(BigDecimal.ZERO).backLogQty(backlogQty));
			}
		}

		return dtoMap.values().stream().map(ProductDispatchDTO.ProductDispatchDTOBuilder::build)
				.collect(Collectors.toList());
	}

	public Double getMonthlyPendingQty() {
		LocalDate today = LocalDate.now();
		LocalDate firstDayOfMonth = today.withDayOfMonth(1);

		Double pendingQty = coDetailRepo.getOverallMonthlyPendingQty(firstDayOfMonth, today);

		return pendingQty != null ? pendingQty : 0.0;
	}

}
