package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.CustomerSummaryDto;
import com.rytways.dto.GsmWiseDetailsDTO;
import com.rytways.dto.ProductDetailsDTO;
import com.rytways.dto.RegionDetailsDTO;
import com.rytways.dto.SheetDashBoardSearchDTO;
import com.rytways.dto.SizeWiseDetailsDTO;
import com.rytways.dto.UnitWiseDetailsDTO;
import com.rytways.model.ProductCatalog;
import com.rytways.mssql1.repo.FGDISPATCHDetailsRepo;
import com.rytways.mssql1.repo.FGProductionDetailsRepo;
import com.rytways.mssql1.repo.ImportMARepo;
import com.rytways.mssql1.repo.JumboRollEntryItemDetailsRepo;
import com.rytways.mssql1.repo.OrdermonitoringReporttableRepo;
import com.rytways.mssql3.repo.FGDISPATCHDetailsRepoPM4;
import com.rytways.mssql3.repo.FGProductionDetailsRepoPM4;
import com.rytways.mssql3.repo.ImportMARepoPM4;
import com.rytways.mssql3.repo.JumboRollEntryItemDetailsRepoPM4;
import com.rytways.mssql3.repo.OrdermonitoringReporttableRepoPM4;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.NewSoHdrRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.RegionRepository;

@Service
public class ReportAnalysisService {

	private static final int BATCH_SIZE = 500;

	@Autowired
	private JumboRollEntryItemDetailsRepo jumboRollEntryItemDetailsRepo;

	@Autowired
	private FGDISPATCHDetailsRepo fGDISPATCHDetailsRepo;

	@Autowired
	private ImportMARepo importMARepo;

	@Autowired
	private FGProductionDetailsRepo fGProductionDetailsRepo;

	@Autowired
	private JumboRollEntryItemDetailsRepoPM4 jumboRollEntryItemDetailsRepoPM4;

	@Autowired
	private FGDISPATCHDetailsRepoPM4 fGDISPATCHDetailsRepoPM4;

	@Autowired
	private ImportMARepoPM4 importMARepoPM4;

	@Autowired
	private FGProductionDetailsRepoPM4 fGProductionDetailsRepoPM4;

	@Autowired
	private OrdermonitoringReporttableRepo ordermonitoringReporttableRepo;

	@Autowired
	private OrdermonitoringReporttableRepoPM4 ordermonitoringReporttableRepoPM4;

	@Autowired
	private CoDetailRepo coDetailRepo;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private NewSoHdrRepo soHdrRepo;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private RegionRepository regionRepository;

	public List<CustomerSummaryDto> getCustomerSummaries(UnitWiseDetailsDTO dto) {

		String unit = dto.getUnit();
		LocalDate fromDate = dto.getFromDate();
		LocalDate toDate = dto.getToDate();
		if (fromDate != null && toDate == null) {
			toDate = LocalDate.now();
		}
		final LocalDate finalToDate = toDate;

		List<String> units;
		if ("PM 2".equalsIgnoreCase(unit)) {
			units = Collections.singletonList("PM 2");
		} else if ("PM 4".equalsIgnoreCase(unit)) {
			units = Collections.singletonList("PM 4");
		} else {
			units = Arrays.asList("PM 2", "PM 4"); // All
		}
		List<Object[]> orderCustomerMapping = coHdrRepo.getOrderCustomerMapping(units, fromDate, toDate);

		List<String> coOrderIds = orderCustomerMapping.stream().map(row -> (String) row[0])
				.collect(Collectors.toList());

		List<Object[]> orderCustomerMapping1;
		if (!coOrderIds.isEmpty()) {
			orderCustomerMapping1 = soHdrRepo.getOrderCustomerMapping(coOrderIds);
		} else {
			orderCustomerMapping1 = new ArrayList<>();
		}

		List<String> orderNos = orderCustomerMapping1.stream().map(row -> (String) row[0]).collect(Collectors.toList());

		List<Object[]> bookedData = new ArrayList<>();
		List<Object[]> plannedData = new ArrayList<>();
		List<Object[]> producedData = new ArrayList<>();
		List<Object[]> convertedData = new ArrayList<>();
		List<Object[]> finishedData = new ArrayList<>();
		List<Object[]> dispatchedData = new ArrayList<>();

		bookedData.addAll(coDetailRepo.findTotalBookedByUnitAndCustomer(units, fromDate, toDate));
		if ("PM 2".equalsIgnoreCase(unit)) {
			plannedData.addAll(importMARepo.getPlanned(orderNos));
			producedData.addAll(jumboRollEntryItemDetailsRepo.getProduced(orderNos));
			convertedData.addAll(fGProductionDetailsRepo.getConverted(orderNos));
			finishedData.addAll(ordermonitoringReporttableRepo.getFinished(orderNos));
			dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatched(orderNos));
		} else if ("PM 4".equalsIgnoreCase(unit)) {
			plannedData.addAll(importMARepoPM4.getPlanned(orderNos));
			producedData.addAll(jumboRollEntryItemDetailsRepoPM4.getProduced(orderNos));
			convertedData.addAll(fGProductionDetailsRepoPM4.getConverted(orderNos));
			finishedData.addAll(ordermonitoringReporttableRepoPM4.getFinished(orderNos));
			dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatched(orderNos));
		} else { // All
			plannedData.addAll(importMARepo.getPlanned(orderNos));
			plannedData.addAll(importMARepoPM4.getPlanned(orderNos));

			producedData.addAll(jumboRollEntryItemDetailsRepo.getProduced(orderNos));
			producedData.addAll(jumboRollEntryItemDetailsRepoPM4.getProduced(orderNos));

			convertedData.addAll(fGProductionDetailsRepo.getConverted(orderNos));
			convertedData.addAll(fGProductionDetailsRepoPM4.getConverted(orderNos));

			finishedData.addAll(ordermonitoringReporttableRepo.getFinished(orderNos));
			finishedData.addAll(ordermonitoringReporttableRepoPM4.getFinished(orderNos));

			dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatched(orderNos));
			dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatched(orderNos));
		}
		finishedData.addAll(convertedData);

		// 2?? Map order -> customer
		Map<String, String> orderToCustomer = new HashMap<>();
		for (Object[] row : orderCustomerMapping1) {
			orderToCustomer.put((String) row[0], (String) row[1]);
		}

		Map<String, CustomerSummaryDto> summaryMap = new HashMap<>();

		for (Object[] row : bookedData) {
			String customer = (String) row[0];
			BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
			if (customer != null) {
				summaryMap.putIfAbsent(customer, new CustomerSummaryDto(customer));
				CustomerSummaryDto summary = summaryMap.get(customer);
				summary.setUnit(unit);
				summary.setFromDate(fromDate);
				summary.setToDate(finalToDate);
				summary.setBookedQty(summary.getBookedQty().add(qty)); // ? Only bookedQty set
			}
		}

		BiConsumer<List<Object[]>, BiConsumer<CustomerSummaryDto, BigDecimal>> aggregateStage = (data, setter) -> {
			for (Object[] row : data) {
				String orderNo = (String) row[0];
				BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
				String customer = orderToCustomer.get(orderNo);
				if (customer != null) {
					summaryMap.putIfAbsent(customer, new CustomerSummaryDto(customer));
					CustomerSummaryDto summary = summaryMap.get(customer);
					summary.setUnit(unit);
					summary.setFromDate(fromDate);
					summary.setToDate(finalToDate);
					setter.accept(summary, qty);
				}
			}
		};

		aggregateStage.accept(plannedData, (summary, qty) -> summary.setPlanned(summary.getPlanned().add(qty)));
		aggregateStage.accept(producedData, (summary, qty) -> summary.setProduced(summary.getProduced().add(qty)));
		aggregateStage.accept(convertedData, (summary, qty) -> summary.setConverted(summary.getConverted().add(qty)));
		aggregateStage.accept(finishedData, (summary, qty) -> summary.setFinished(summary.getFinished().add(qty)));
		aggregateStage.accept(dispatchedData,
				(summary, qty) -> summary.setDispatched(summary.getDispatched().add(qty)));
		return new ArrayList<>(summaryMap.values());
	}

	public List<ProductDetailsDTO> loadCustomerAndProductWise(String unit, LocalDate fromDate, LocalDate toDate,
			String customer, String region) {

		if (fromDate != null && toDate == null) {
			toDate = LocalDate.now();
		}
		final LocalDate finalToDate = toDate;

		// Determine which units to include
		List<String> units;
		if ("PM 2".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 2");
		else if ("PM 4".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 4");
		else
			units = Arrays.asList("PM 2", "PM 4");

		// Step 1: Get order-customer-product mapping
		List<Object[]> orderCustomerProductMapping = coHdrRepo.getOrderCustomerProductMapping(units, fromDate, toDate,
				customer, region);
		List<String> coOrderIds = orderCustomerProductMapping.stream().map(row -> (String) row[0])
				.collect(Collectors.toList());

		List<Object[]> orderCustomerAndProductMapping1 = coOrderIds.isEmpty() ? new ArrayList<>()
				: soHdrRepo.getOrderCustomerAndProductMapping(coOrderIds);

		List<String> orderNos = orderCustomerAndProductMapping1.stream().map(row -> (String) row[0])
				.collect(Collectors.toList());

		// Step 2: Fetch booked data
		List<Object[]> bookedData = coDetailRepo.findTotalBookedByUnitAndCustomerAndRegion(units, fromDate, toDate,
				customer, region);

		// Step 3: Prepare data containers
		List<Object[]> plannedData = new ArrayList<>();
		List<Object[]> producedData = new ArrayList<>();
		List<Object[]> convertedData = new ArrayList<>();
		List<Object[]> finishedData = new ArrayList<>();
		List<Object[]> dispatchedData = new ArrayList<>();

		Map<String, ProductDetailsDTO> summaryMap = new HashMap<>();

		// Helper: choose repo based on unit
		Consumer<String> loadData = (u) -> {
			if ("PM 2".equalsIgnoreCase(u)) {
				plannedData.addAll(importMARepo.getPlannedOrderByProduct(orderNos));
				producedData.addAll(jumboRollEntryItemDetailsRepo.getProducedOrderByProduct(orderNos));
				convertedData.addAll(fGProductionDetailsRepo.getConvertedOrderByProduct(orderNos));
				finishedData.addAll(ordermonitoringReporttableRepo.getFinishedOrderByProduct(orderNos));
				dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatchedOrderByProduct(orderNos));
			} else if ("PM 4".equalsIgnoreCase(u)) {
				plannedData.addAll(importMARepoPM4.getPlannedOrderByProduct(orderNos));
				producedData.addAll(jumboRollEntryItemDetailsRepoPM4.getProducedOrderByProduct(orderNos));
				convertedData.addAll(fGProductionDetailsRepoPM4.getConvertedOrderByProduct(orderNos));
				finishedData.addAll(ordermonitoringReporttableRepoPM4.getFinishedOrderByProduct(orderNos));
				dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatchedOrderByProduct(orderNos));
			}
		};

		// Step 4: Load data based on unit or both
		if ("PM 2".equalsIgnoreCase(unit))
			loadData.accept("PM 2");
		else if ("PM 4".equalsIgnoreCase(unit))
			loadData.accept("PM 4");
		else
			units.forEach(loadData); // load both PM2 and PM4 data

		// Include converted inside finished
		finishedData.addAll(convertedData);

		// Step 5: Common aggregation logic
		BiConsumer<List<Object[]>, BiConsumer<ProductDetailsDTO, BigDecimal>> aggregateStage = (data, setter) -> {
			for (Object[] row : data) {
				String productCode = (String) row[0];
				BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
				Optional<ProductCatalog> productOpt = productRepository.findFirstByProductCode(productCode);
				if (!productOpt.isPresent())
					continue;

				String product = productOpt.get().getQuality();
				summaryMap.putIfAbsent(product, new ProductDetailsDTO(customer, product));
				ProductDetailsDTO summary = summaryMap.get(product);
				summary.setUnit(unit);
				summary.setCustomerName(customer);
				summary.setFromDate(fromDate);
				summary.setToDate(finalToDate);
				summary.setRegion(region);
				setter.accept(summary, qty);
			}
		};

		aggregateStage.accept(plannedData, (summary, qty) -> summary.setPlanned(summary.getPlanned().add(qty)));
		aggregateStage.accept(producedData, (summary, qty) -> summary.setProduced(summary.getProduced().add(qty)));
		aggregateStage.accept(convertedData, (summary, qty) -> summary.setConverted(summary.getConverted().add(qty)));
		aggregateStage.accept(finishedData, (summary, qty) -> summary.setFinished(summary.getFinished().add(qty)));
		aggregateStage.accept(dispatchedData,
				(summary, qty) -> summary.setDispatched(summary.getDispatched().add(qty)));

		// Step 6: Booked data aggregation
		for (Object[] row : bookedData) {
			String product = (String) row[0];
			BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
			if (product != null) {
				summaryMap.putIfAbsent(product, new ProductDetailsDTO(customer, product));
				ProductDetailsDTO summary = summaryMap.get(product);
				summary.setUnit(unit);
				summary.setCustomerName(customer);
				summary.setFromDate(fromDate);
				summary.setToDate(finalToDate);
				summary.setRegion(region);
				summary.setBookedQty(summary.getBookedQty().add(qty));
			}
		}

		return new ArrayList<>(summaryMap.values());
	}

	public List<GsmWiseDetailsDTO> loadCustomerAndProductAndGsmWise(String unit, LocalDate fromDate, LocalDate toDate,
			String customerName, String product, String region) {

		if (fromDate != null && toDate == null) {
			toDate = LocalDate.now();
		}
		final LocalDate finalToDate = toDate;

		// ? Handle Units
		List<String> units;
		if ("PM 2".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 2");
		else if ("PM 4".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 4");
		else
			units = Arrays.asList("PM 2", "PM 4");

		// ? Step 1: Fetch order + customer + product + gsm mapping
		List<Object[]> orderCustomerProductGsmMapping = coHdrRepo.getOrderCustomerProductGsmRegionMapping(units,
				fromDate, toDate, customerName, product, region);

		List<String> coOrderIds = orderCustomerProductGsmMapping.stream().map(row -> (String) row[0])
				.collect(Collectors.toList());

		List<Object[]> orderCustomerAndProductAndGsmMapping = coOrderIds.isEmpty() ? new ArrayList<>()
				: soHdrRepo.getOrderCustomerAndProductAndGsmMapping(coOrderIds);

		List<String> orderNos = orderCustomerAndProductAndGsmMapping.stream().map(row -> (String) row[0])
				.collect(Collectors.toList());

		// ? Step 3: Fetch data from other repos
		List<Object[]> plannedData = new ArrayList<>();
		List<Object[]> producedData = new ArrayList<>();
		List<Object[]> convertedData = new ArrayList<>();
		List<Object[]> finishedData = new ArrayList<>();
		List<Object[]> dispatchedData = new ArrayList<>();
		List<Object[]> bookedData = coDetailRepo.findTotalBookedByUnitRegionAndCustomer(units, fromDate, toDate,
				customerName, product, region);
		Map<BigDecimal, GsmWiseDetailsDTO> summaryMap = new HashMap<>();

		String ProductCode = productRepository.findByQuality(product);

		// Helper: choose repo based on unit
		Consumer<String> loadData = (u) -> {
			if ("PM 2".equalsIgnoreCase(u)) {
				plannedData.addAll(importMARepo.getPlannedOrderByGsm(orderNos, ProductCode));
				producedData.addAll(jumboRollEntryItemDetailsRepo.getProducedOrderByGsm(orderNos, ProductCode));
				convertedData.addAll(fGProductionDetailsRepo.getConvertedOrderByGsm(orderNos, ProductCode));
				finishedData.addAll(ordermonitoringReporttableRepo.getFinishedOrderByGsm(orderNos, ProductCode));
				dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatchedOrderByGsm(orderNos, ProductCode));
			} else if ("PM 4".equalsIgnoreCase(u)) {
				plannedData.addAll(importMARepoPM4.getPlannedOrderByGsm(orderNos, ProductCode));
				producedData.addAll(jumboRollEntryItemDetailsRepoPM4.getProducedOrderByGsm(orderNos, ProductCode));
				convertedData.addAll(fGProductionDetailsRepoPM4.getConvertedOrderByGsm(orderNos, ProductCode));
				finishedData.addAll(ordermonitoringReporttableRepoPM4.getFinishedOrderByGsm(orderNos, ProductCode));
				dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatchedOrderByGsm(orderNos, ProductCode));
			}
		};

		// Step 4: Load data based on unit or both
		if ("PM 2".equalsIgnoreCase(unit))
			loadData.accept("PM 2");
		else if ("PM 4".equalsIgnoreCase(unit))
			loadData.accept("PM 4");
		else
			units.forEach(loadData); // load both PM2 and PM4 data

		finishedData.addAll(convertedData);

		// ? Step 4: Aggregate per customer + product + GSM
		for (Object[] row : bookedData) {
			BigDecimal gsm = row[0] == null ? BigDecimal.ZERO : new BigDecimal(row[0].toString());
			BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
			summaryMap.putIfAbsent(gsm, new GsmWiseDetailsDTO(product, gsm));
			GsmWiseDetailsDTO summary = summaryMap.get(gsm);
			summary.setUnit(unit);
			summary.setProduct(product);
			summary.setFromDate(fromDate);
			summary.setToDate(finalToDate);
			summary.setCustomerName(customerName);
			summary.setBookedQty(summary.getBookedQty().add(qty)); // ? Only bookedQty set
		}

		BiConsumer<List<Object[]>, BiConsumer<GsmWiseDetailsDTO, BigDecimal>> aggregateStage = (data, setter) -> {
			for (Object[] row : data) {
				BigDecimal gsm = row[0] == null ? BigDecimal.ZERO : new BigDecimal(row[0].toString());
				BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
				summaryMap.putIfAbsent(gsm, new GsmWiseDetailsDTO(product, gsm));
				GsmWiseDetailsDTO summary = summaryMap.get(gsm);
				summary.setUnit(unit);
				summary.setProduct(product);
				summary.setGsm(gsm);
				summary.setCustomerName(customerName);
				summary.setFromDate(fromDate);
				summary.setToDate(finalToDate);
				setter.accept(summary, qty);
			}
		};

		// ? Apply stages safely
		aggregateStage.accept(plannedData, (summary, qty) -> summary.setPlanned(summary.getPlanned().add(qty)));
		aggregateStage.accept(producedData, (summary, qty) -> summary.setProduced(summary.getProduced().add(qty)));
		aggregateStage.accept(convertedData, (summary, qty) -> summary.setConverted(summary.getConverted().add(qty)));
		aggregateStage.accept(finishedData, (summary, qty) -> summary.setFinished(summary.getFinished().add(qty)));
		aggregateStage.accept(dispatchedData,
				(summary, qty) -> summary.setDispatched(summary.getDispatched().add(qty)));

		return new ArrayList<>(summaryMap.values());
	}

	public <T> List<List<T>> partition(List<T> list, int size) {
		List<List<T>> parts = new ArrayList<>();
		for (int i = 0; i < list.size(); i += size) {
			parts.add(list.subList(i, Math.min(i + size, list.size())));
		}
		return parts;
	}

	public List<UnitWiseDetailsDTO> loadUnitWise(SheetDashBoardSearchDTO dto) {
		LocalDate fromDate = dto.getFromDate();
		LocalDate toDate = dto.getToDate();
		if (fromDate != null && toDate == null) {
			toDate = LocalDate.now();
		}

		List<UnitWiseDetailsDTO> unitWiseList = new ArrayList<>();

		for (String unit : Arrays.asList("PM 2", "PM 4")) {

			List<String> orderNos = coHdrRepo.getSoNosByUnitAndDate(unit, fromDate, toDate);
//			List<String> orderNos = coOrderIds.isEmpty() ? new ArrayList<>() : soHdrRepo.getOrderByUnit(coOrderIds);

			BigDecimal bookedData = coDetailRepo.findTotalBookedByUnitAndCustomer(unit, fromDate, toDate);
			BigDecimal plannedData = BigDecimal.ZERO;
			BigDecimal producedData = BigDecimal.ZERO;
			BigDecimal convertedData = BigDecimal.ZERO;
			BigDecimal finishedData = BigDecimal.ZERO;
			BigDecimal dispatchedData = BigDecimal.ZERO;

			if ("PM 2".equalsIgnoreCase(unit)) {
//				plannedData = importMARepo.getPlannedTotal(orderNos);
				for (List<String> batch : partition(orderNos, 500)) {
					plannedData = plannedData.add(importMARepo.getPlannedTotal(batch));
				}
				producedData = jumboRollEntryItemDetailsRepo.getProducedTotal(orderNos);
				convertedData = fGProductionDetailsRepo.getConvertedTotal(orderNos);
				finishedData = ordermonitoringReporttableRepo.getFinishedTotal(orderNos);
				dispatchedData = fGDISPATCHDetailsRepo.getDispatchedTotal(orderNos);
			} else if ("PM 4".equalsIgnoreCase(unit)) {
				plannedData = importMARepoPM4.getPlannedTotal(orderNos);
				producedData = jumboRollEntryItemDetailsRepoPM4.getProducedTotal(orderNos);
				convertedData = fGProductionDetailsRepoPM4.getConvertedTotal(orderNos);
				finishedData = ordermonitoringReporttableRepoPM4.getFinishedTotal(orderNos);
				dispatchedData = fGDISPATCHDetailsRepoPM4.getDispatchedTotal(orderNos);
			}

			UnitWiseDetailsDTO summary = new UnitWiseDetailsDTO();
			summary.setFromDate(fromDate);
			summary.setToDate(toDate);
			summary.setUnit(unit);
			summary.setBookedQty(bookedData);
			summary.setPlanned(plannedData);
			summary.setProduced(producedData);
			summary.setConverted(convertedData);
			BigDecimal sumOfTotalConvertedAndFinished = convertedData.add(finishedData);
			summary.setFinished(sumOfTotalConvertedAndFinished);
			summary.setDispatched(dispatchedData);
			unitWiseList.add(summary);
		}

		return unitWiseList;
	}

	public List<SizeWiseDetailsDTO> loadCustomerAndProductAndGsmAndSizeWise(String unit, LocalDate fromDate,
			LocalDate toDate, String customerName, String product, BigDecimal gsm) {

		if (fromDate != null && toDate == null) {
			toDate = LocalDate.now();
		}

		List<String> units;
		if ("PM 2".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 2");
		else if ("PM 4".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 4");
		else
			units = Arrays.asList("PM 2", "PM 4");

		// ? Step 1: Fetch order + customer + product + gsm mapping
		List<Object[]> orderCustomerProductGsmMapping = coHdrRepo.getOrderCustomerProductGsmSizeMapping(units, fromDate,
				toDate, customerName, product, gsm);

		List<String> coOrderIds = orderCustomerProductGsmMapping.stream().map(row -> (String) row[0])
				.collect(Collectors.toList());

		List<Object[]> orderCustomerAndProductAndGsmMapping = coOrderIds.isEmpty() ? new ArrayList<>()
				: soHdrRepo.getOrderCustomerAndProductAndGsmMapping(coOrderIds);

		List<String> orderNos = orderCustomerAndProductAndGsmMapping.stream().map(row -> (String) row[0])
				.collect(Collectors.toList());

		// ? Step 3: Fetch data from other repos
		List<Object[]> plannedData = new ArrayList<>();
		List<Object[]> producedData = new ArrayList<>();
		List<Object[]> convertedData = new ArrayList<>();
		List<Object[]> finishedData = new ArrayList<>();
		List<Object[]> dispatchedData = new ArrayList<>();
		List<Object[]> bookedData = coDetailRepo.findTotalBookedByUnitAndCustomer(units, fromDate, toDate, customerName,
				product, gsm);
		Map<String, SizeWiseDetailsDTO> summaryMap = new HashMap<>();

		String ProductCode = productRepository.findByQuality(product);

		// Helper: choose repo based on unit
		Consumer<String> loadData = (u) -> {
			if ("PM 2".equalsIgnoreCase(u)) {
				plannedData.addAll(importMARepo.getPlannedOrderBySize(orderNos, ProductCode, gsm));
				producedData.addAll(jumboRollEntryItemDetailsRepo.getProducedOrderBySize(orderNos, ProductCode, gsm));
				convertedData.addAll(fGProductionDetailsRepo.getConvertedOrderBySize(orderNos, ProductCode, gsm));
				finishedData.addAll(ordermonitoringReporttableRepo.getFinishedOrderBySize(orderNos, ProductCode, gsm));
				dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatchedOrderBySize(orderNos, ProductCode, gsm));
			} else if ("PM 4".equalsIgnoreCase(u)) {
				plannedData.addAll(importMARepoPM4.getPlannedOrderBySize(orderNos, ProductCode, gsm));
				producedData
						.addAll(jumboRollEntryItemDetailsRepoPM4.getProducedOrderBySize(orderNos, ProductCode, gsm));
				convertedData.addAll(fGProductionDetailsRepoPM4.getConvertedOrderBySize(orderNos, ProductCode, gsm));
				finishedData
						.addAll(ordermonitoringReporttableRepoPM4.getFinishedOrderBySize(orderNos, ProductCode, gsm));
				dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatchedOrderBySize(orderNos, ProductCode, gsm));
			}
		};

		// Step 4: Load data based on unit or both
		if ("PM 2".equalsIgnoreCase(unit))
			loadData.accept("PM 2");
		else if ("PM 4".equalsIgnoreCase(unit))
			loadData.accept("PM 4");
		else
			units.forEach(loadData); // load both PM2 and PM4 data

		finishedData.addAll(convertedData);

		// ? Step 4: Aggregate per customer + product + GSM
		for (Object[] row : bookedData) {
			BigDecimal sizeA = row[0] == null ? BigDecimal.ZERO : new BigDecimal(row[0].toString());
			BigDecimal sizeB = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
			BigDecimal qty = row[2] == null ? BigDecimal.ZERO : new BigDecimal(row[2].toString());
			String key = sizeA + "-" + sizeB;
			summaryMap.putIfAbsent(key, new SizeWiseDetailsDTO(sizeA, sizeB));
			SizeWiseDetailsDTO summary = summaryMap.get(key);
			summary.setUnit(unit);
			summary.setProduct(product);
			summary.setBookedQty(summary.getBookedQty().add(qty)); // ? Only bookedQty set
		}

		BiConsumer<List<Object[]>, BiConsumer<SizeWiseDetailsDTO, BigDecimal>> aggregateStage = (data, setter) -> {
			for (Object[] row : data) {
				BigDecimal sizeA = row[0] == null ? BigDecimal.ZERO : new BigDecimal(row[0].toString());
				BigDecimal sizeB = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
				BigDecimal qty = row[2] == null ? BigDecimal.ZERO : new BigDecimal(row[2].toString());
				String key = sizeA + "-" + sizeB;
				summaryMap.putIfAbsent(key, new SizeWiseDetailsDTO(sizeA, sizeB));
				SizeWiseDetailsDTO summary = summaryMap.get(key);
				summary.setUnit(unit);
				summary.setProduct(product);
				summary.setGsm(gsm);
				setter.accept(summary, qty);
			}
		};

		// ? Apply stages safely
		aggregateStage.accept(plannedData, (summary, qty) -> summary.setPlanned(summary.getPlanned().add(qty)));
		aggregateStage.accept(producedData, (summary, qty) -> summary.setProduced(summary.getProduced().add(qty)));
		aggregateStage.accept(convertedData, (summary, qty) -> summary.setConverted(summary.getConverted().add(qty)));
		aggregateStage.accept(finishedData, (summary, qty) -> summary.setFinished(summary.getFinished().add(qty)));
		aggregateStage.accept(dispatchedData,
				(summary, qty) -> summary.setDispatched(summary.getDispatched().add(qty)));

		return new ArrayList<>(summaryMap.values());
	}

	public List<RegionDetailsDTO> loadRegionWise(SheetDashBoardSearchDTO dto) {
		LocalDate fromDate = dto.getFromDate();
		LocalDate toDate = dto.getToDate();
		if (fromDate != null && toDate == null) {
			toDate = LocalDate.now();
		}
		String unit = dto.getUnit();

		List<String> units;
		if ("PM 2".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 2");
		else if ("PM 4".equalsIgnoreCase(unit))
			units = Collections.singletonList("PM 4");
		else
			units = Arrays.asList("PM 2", "PM 4");

		List<String> regions = regionRepository.findAll().stream().map(region -> region.getRegionName())
				.collect(Collectors.toList());

		List<RegionDetailsDTO> regionWiseData = new ArrayList<>();

		for (String region : regions) {

			List<String> coOrderIds = coHdrRepo.getOrderRegionByUnit(region, units, fromDate, toDate);
//			List<String> orderNos = coHdrRepo.getSoNosByRegionAndUnitAndDate(region,unit, fromDate, toDate);
			List<String> orderNos = coOrderIds.isEmpty() ? new ArrayList<>() : soHdrRepo.getOrderByUnit(coOrderIds);

			BigDecimal bookedData = coDetailRepo.findTotalBookedByRegionAndUnit(region, units, fromDate, toDate);
			BigDecimal plannedData = BigDecimal.ZERO;
			BigDecimal producedData = BigDecimal.ZERO;
			BigDecimal convertedData = BigDecimal.ZERO;
			BigDecimal finishedData = BigDecimal.ZERO;
			BigDecimal dispatchedData = BigDecimal.ZERO;

			if ("PM 2".equalsIgnoreCase(unit) || "All".equalsIgnoreCase(unit)) {
//				plannedData = importMARepo.getPlannedTotal(orderNos);
				for (List<String> batch : partition(orderNos, 500)) {
					plannedData = plannedData.add(importMARepo.getPlannedTotal(batch));
					producedData = producedData.add(jumboRollEntryItemDetailsRepo.getProducedTotal(batch));
					convertedData = convertedData.add(fGProductionDetailsRepo.getConvertedTotal(batch));
					finishedData = finishedData.add(ordermonitoringReporttableRepo.getFinishedTotal(batch));
					dispatchedData = dispatchedData.add(fGDISPATCHDetailsRepo.getDispatchedTotal(batch));
				}

			}
			if ("PM 4".equalsIgnoreCase(unit) || "All".equalsIgnoreCase(unit)) {
//				plannedData = importMARepoPM4.getPlannedTotal(orderNos);
//				producedData = jumboRollEntryItemDetailsRepoPM4.getProducedTotal(orderNos);
//				convertedData = fGProductionDetailsRepoPM4.getConvertedTotal(orderNos);
//				finishedData = ordermonitoringReporttableRepoPM4.getFinishedTotal(orderNos);
//				dispatchedData = fGDISPATCHDetailsRepoPM4.getDispatchedTotal(orderNos);
				for (List<String> batch : partition(orderNos, 500)) {
					plannedData = plannedData.add(importMARepoPM4.getPlannedTotal(batch));
					producedData = producedData.add(jumboRollEntryItemDetailsRepoPM4.getProducedTotal(batch));
					convertedData = convertedData.add(fGProductionDetailsRepoPM4.getConvertedTotal(batch));
					finishedData = finishedData.add(ordermonitoringReporttableRepoPM4.getFinishedTotal(batch));
					dispatchedData = dispatchedData.add(fGDISPATCHDetailsRepoPM4.getDispatchedTotal(batch));
				}
			}
			RegionDetailsDTO summary = new RegionDetailsDTO();
			summary.setFromDate(fromDate);
			summary.setRegion(region);
			summary.setToDate(toDate);
			summary.setUnit(unit);
			summary.setBookedQty(bookedData);
			summary.setPlanned(plannedData);
			summary.setProduced(producedData);
			summary.setConverted(convertedData);
			BigDecimal sumOfTotalConvertedAndFinished = convertedData.add(finishedData);
			summary.setFinished(sumOfTotalConvertedAndFinished);
			summary.setDispatched(dispatchedData);
			regionWiseData.add(summary);
		}

		return regionWiseData;
	}

}
