package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.dto.TrackStatusTotalWeightDTO;
import com.rytways.model.ClientUsers;
import com.rytways.model.CoDetail;
import com.rytways.model.CoDetailTransaction;
import com.rytways.model.CoHdr;
import com.rytways.model.CoHdrTransaction;
import com.rytways.model.CustomerMaster;
import com.rytways.model.PriceListMapping;
import com.rytways.model.PriceListMasterItem;
import com.rytways.model.ProductCatalog;
import com.rytways.model.SoDetail;
import com.rytways.model.SoHdr;
import com.rytways.model.Users;
import com.rytways.mssql.model.TIndentDet;
import com.rytways.mssql.model.TIndentHdr;
import com.rytways.mssql.repo.TIndentDetRepo;
import com.rytways.mssql.repo.TIndentHdrRepo;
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
import com.rytways.repository.ClientUserRepository;
import com.rytways.repository.CoDetailRepo;
import com.rytways.repository.CoDetailTransactionRepo;
import com.rytways.repository.CoHdrRepo;
import com.rytways.repository.CoHdrTransactionRepo;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.NewSoDetailRepo;
import com.rytways.repository.NewSoHdrRepo;
import com.rytways.repository.PriceListMappingRepo;
import com.rytways.repository.PriceListMasterItemRepo;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.UserRepository;
import com.rytways.security.SecurityUtils;
import com.rytways.specifications.NewSoHdrSpecs;
import com.rytways.specifications.TIndentHdrSpecification;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class SoHdrService {

	@Autowired
	private TIndentHdrRepo tIndentHdrRepo;

	@Autowired
	private TIndentDetRepo tIndentDetRepo;

	@Autowired
	private JumboRollEntryItemDetailsRepo jumboRollEntryItemDetailsRepo;

	@Autowired
	private FGDISPATCHDetailsRepo fGDISPATCHDetailsRepo;

	@Autowired
	private NewSoHdrRepo newSoHdrRepo;

	@Autowired
	private NewSoDetailRepo soDetailRepo;

	@Autowired
	private CoHdrRepo coHdrRepo;

	@Autowired
	private CoHdrTransactionRepo coHdrTransactionRepo;

	@Autowired
	private CoDetailTransactionRepo coDetailTransactionRepo;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private ClientUserRepository clientUserRepository;

	@Autowired
	private ImportMARepo importMARepo;

	@Autowired
	private FGProductionDetailsRepo fGProductionDetailsRepo;

	@Autowired
	private ProductRepository productRepository;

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
	private PriceListMappingRepo priceListMappingRepo;

	@Autowired
	private PriceListMasterItemRepo priceListMasterItemRepo;

	@Autowired
	private UserRepository userRepository;

//	@Autowired
//	@Qualifier("thirdEntityManagerFactory")
//	private EntityManager em;
//
//	@Autowired
//	@Qualifier("fifthEntityManagerFactory")
//	private EntityManager em1;
//
//	@Value("${db.t_indent_hdr}")
//	private String tIndentHdrDbName;
//
//	private EntityManager getEntityManagerForUnit(String unit) {
//		switch (unit.toUpperCase()) {
//		case "PM 2":
//			return em; // your existing EntityManager for PM2
//		case "PM 4":
//			return em1; // your existing EntityManager for PM4
//		default:
//			throw new IllegalArgumentException("Unsupported unit: " + unit);
//		}
//	}
//
//	// -------------------------------------UNIT
//	// WISE----------------------------------------
//
//	private BigDecimal getTotalQtyUnitWise(String unit, LocalDateTime fromDate, LocalDateTime toDate, String table) {
//		String sql = getSqlQueryForTable(table);
//		EntityManager entityManager = getEntityManagerForUnit(unit);
//
//		return (BigDecimal) entityManager.createNativeQuery(sql).setParameter("fromDate", fromDate)
//				.setParameter("toDate", toDate).getSingleResult();
//	}
//
//	private String getSqlQueryForTable(String tableName) {
//		switch (tableName.toLowerCase()) {
//		case "importma":
//			return "SELECT COALESCE(SUM(CAST(i.SecQuantity AS DECIMAL(10,2))), 0) " + "FROM Production.ImportMA i "
//					+ "JOIN " + tIndentHdrDbName + ".dbo.t_indent_hdr t ON t.indent_no = i.ORDERNUMBER "
//					+ "WHERE t.indent_date BETWEEN :fromDate AND :toDate";
//
//		case "jumboroll":
//			return "SELECT COALESCE(SUM(CAST(j.REELWEIGTH AS DECIMAL(10,2))), 0) AS totalWeight "
//					+ "FROM Production.JumboRollEntryItemDetails j JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.ORDERNO "
//					+ " WHERE t.indent_date BETWEEN :fromDate AND :toDate";
//
//		case "fgproduction":
//			return "SELECT COALESCE(SUM( CAST((j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0) * j.GSM)"
//					+ " / 1000.0 AS DECIMAL(10,2)) ), 0) AS totalWeight " + "FROM Production.FGProductionDetails j "
//					+ "JOIN " + tIndentHdrDbName + ".dbo.t_indent_hdr t ON t.indent_no = j.MAORDERNUMBER "
//					+ "WHERE j.LotNo != 'ST' " + "AND t.indent_date BETWEEN :fromDate AND :toDate";
//
//		case "ordermonitor":
//			return "SELECT COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(10,2))),0) "
//					+ "FROM Report.ordermonitoringReporttable j JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.INDENTNO "
//					+ " WHERE j.LOTNO != 'ST' AND t.indent_date BETWEEN :fromDate AND :toDate";
//
//		case "dispatchdetails":
//			return "SELECT COALESCE(SUM(CAST(d.Weight AS DECIMAL(10,2))),0) " + "FROM "
//					+ "Allocation.FGDISPATCHDetails d JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = d.ordernumber "
//					+ "WHERE d.LotNo != 'ST' AND t.indent_date BETWEEN :fromDate AND :toDate";
//
//		default:
//			throw new IllegalArgumentException("Unsupported table name: " + tableName);
//		}
//	}
//
//	// --------------------------Product
//	// WISE------------------------------------------------
//
//	@SuppressWarnings("unchecked")
//	private List<Object[]> getTotalQtyProductWise(String unit, LocalDateTime fromDate, LocalDateTime toDate,
//			String table) {
//		String sql = getSqlQueryForProductWiseTable(table);
//
//		EntityManager entityManager = getEntityManagerForUnit(unit);
//
//		return entityManager.createNativeQuery(sql).setParameter("fromDate", fromDate).setParameter("toDate", toDate)
//				.getResultList();
//	}
//
//	private String getSqlQueryForProductWiseTable(String tableName) {
//		switch (tableName.toLowerCase()) {
//		case "importma":
//			return "SELECT i.Product,COALESCE(SUM(CAST(i.SecQuantity AS DECIMAL(10,2))), 0) " + "FROM "
//					+ "Production.ImportMA i " + "JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = i.ORDERNUMBER "
//					+ "WHERE t.indent_date BETWEEN :fromDate AND :toDate GROUP BY i.Product";
//
//		case "jumboroll":
//			return "SELECT SUBSTRING(j.ITEMCODE,1,3) AS itemPrefix, COALESCE(SUM(j.REELWEIGTH),0) AS totalWeight "
//					+ "FROM Production.JumboRollEntryItemDetails j JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.ORDERNO "
//					+ " WHERE t.indent_date BETWEEN :fromDate AND :toDate GROUP BY SUBSTRING(j.ITEMCODE,1,3)";
//
//		case "fgproduction":
//			return "SELECT SUBSTRING(j.itemCode,1,3) AS itemPrefix, "
//					+ "COALESCE(SUM( (j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0) * j.GSM) / 1000.0 )"
//					+ ", 0) AS totalWeight FROM Production.FGProductionDetails j JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.MAORDERNUMBER  WHERE j.LotNo != 'ST' "
//					+ " AND t.indent_date BETWEEN :fromDate AND :toDate GROUP BY SUBSTRING(j.itemCode,1,3)";
//
//		case "ordermonitor":
//			return "SELECT SUBSTRING(j.ITEMNO,1,3) AS itemPrefix, COALESCE(SUM(CAST(j.DELIVEREDQTY "
//					+ "AS DECIMAL(18,2))),0) " + "FROM Report.ordermonitoringReporttable j JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.INDENTNO "
//					+ " WHERE j.LOTNO != 'ST' AND t.indent_date BETWEEN :fromDate AND :toDate GROUP BY "
//					+ "SUBSTRING(j.ITEMNO,1,3)";
//
//		case "dispatchdetails":
//			return "SELECT d.ProductDescription,COALESCE(SUM(d.Weight),0) "
//					+ "FROM Allocation.FGDISPATCHDetails d JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = d.ordernumber "
//					+ "WHERE d.LotNo != 'ST' AND t.indent_date BETWEEN :fromDate AND :toDate "
//					+ "GROUP BY d.ProductDescription";
//
//		default:
//			throw new IllegalArgumentException("Unsupported table name: " + tableName);
//		}
//	}
//
//	// --------------------------GSM
//	// WISE------------------------------------------------
//
//	@SuppressWarnings("unchecked")
//	private List<Object[]> getTotalQtyGsmWise(String unit, String Product, LocalDateTime fromDate, LocalDateTime toDate,
//			String table) {
//		String sql = getSqlQueryForGsmWiseTable(table);
//
//		EntityManager entityManager = getEntityManagerForUnit(unit);
//
//		return entityManager.createNativeQuery(sql).setParameter("Product", Product).setParameter("fromDate", fromDate)
//				.setParameter("toDate", toDate).getResultList();
//	}
//
//	private String getSqlQueryForGsmWiseTable(String tableName) {
//		switch (tableName.toLowerCase()) {
//		case "importma":
//			return "SELECT i.GSM, SUM(CAST(i.SecQuantity AS DECIMAL(18,2))) " + "FROM Production.ImportMA i JOIN "
//					+ tIndentHdrDbName + ".dbo.t_indent_hdr t " + "ON t.indent_no = i.ORDERNUMBER "
//					+ "WHERE UPPER(i.Product) = UPPER(:Product) " + "AND t.indent_date BETWEEN :fromDate AND :toDate "
//					+ "GROUP BY i.GSM";
//
//		case "jumboroll":
//			return "SELECT SUBSTRING(j.ITEMCODE, 4, 3) AS gsmPart, COALESCE(SUM(j.REELWEIGTH), 0) AS totalWeight "
//					+ "FROM Production.JumboRollEntryItemDetails j JOIN " + tIndentHdrDbName + ".dbo.t_indent_hdr t "
//					+ "ON t.indent_no = j.ORDERNO " + "WHERE UPPER(SUBSTRING(j.ITEMCODE, 1, 3)) = UPPER(:Product) "
//					+ "AND t.indent_date BETWEEN :fromDate AND :toDate " + "GROUP BY SUBSTRING(j.ITEMCODE, 4, 3)";
//
//		case "fgproduction":
//			return "SELECT SUBSTRING(j.ItemCode,4,3) AS itemPrefix, "
//					+ "COALESCE(SUM((j.AcceptedNoofSheets * (j.Length / 100.0) * (j.Width / 100.0) * j.GSM) / 1000.0), 0) AS totalWeight "
//					+ "FROM Production.FGProductionDetails j JOIN " + tIndentHdrDbName + ".dbo.t_indent_hdr t "
//					+ "ON t.indent_no = j.MAORDERNUMBER " + "WHERE j.LotNo != 'ST' "
//					+ "AND UPPER(SUBSTRING(j.ItemCode,1,3)) = UPPER(:Product) "
//					+ "AND t.indent_date BETWEEN :fromDate AND :toDate " + "GROUP BY SUBSTRING(j.ItemCode,4,3)";
//
//		case "ordermonitor":
//			return "SELECT SUBSTRING(j.ITEMNO,4,3) AS itemPrefix, COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(18,2))),0) "
//					+ "FROM Report.ordermonitoringReporttable j JOIN " + tIndentHdrDbName + ".dbo.t_indent_hdr t "
//					+ "ON t.indent_no = j.INDENTNO " + "WHERE j.LOTNO != 'ST' "
//					+ "AND UPPER(SUBSTRING(j.ITEMNO,1,3)) = UPPER(:Product) "
//					+ "AND t.indent_date BETWEEN :fromDate AND :toDate " + "GROUP BY SUBSTRING(j.ITEMNO,4,3)";
//
//		case "dispatchdetails":
//			return "SELECT SUBSTRING(d.ItemCode,4,3) AS itemPrefix, COALESCE(SUM(d.Weight),0) "
//					+ "FROM Allocation.FGDISPATCHDetails d JOIN " + tIndentHdrDbName + ".dbo.t_indent_hdr t "
//					+ "ON t.indent_no = d.ordernumber " + "WHERE d.LotNo != 'ST' "
//					+ "AND UPPER(d.ProductDescription) = UPPER(:Product) "
//					+ "AND t.indent_date BETWEEN :fromDate AND :toDate " + "GROUP BY SUBSTRING(d.ItemCode,4,3)";
//
//		default:
//			throw new IllegalArgumentException("Unsupported table name: " + tableName);
//		}
//	}
//
//	// --------------------------SIZE
//	// WISE------------------------------------------------
//
//	@SuppressWarnings("unchecked")
//	private List<Object[]> getTotalQtySizeWise(String unit, String Product, BigDecimal GSM, LocalDateTime fromDate,
//			LocalDateTime toDate, String table) {
//
//		String sql = getSqlQueryForSizeWiseTable(table);
//		EntityManager entityManager = getEntityManagerForUnit(unit);
//
//		return entityManager.createNativeQuery(sql).setParameter("Product", Product).setParameter("GSM", GSM)
//				.setParameter("fromDate", fromDate).setParameter("toDate", toDate).getResultList();
//	}
//
//	private String getSqlQueryForSizeWiseTable(String tableName) {
//		switch (tableName.toLowerCase()) {
//
//		case "importma":
//			return "SELECT CAST(i.SIZEA AS DECIMAL(10,2)) AS sizeA, " + "CAST(i.SIZEB AS DECIMAL(10,2)) AS sizeB, "
//					+ "SUM(CAST(i.SecQuantity AS DECIMAL(10,2))) AS totalWeight " + "FROM Production.ImportMA i "
//					+ "JOIN " + tIndentHdrDbName + ".dbo.t_indent_hdr t ON t.indent_no = i.ORDERNUMBER "
//					+ "WHERE UPPER(i.Product) = UPPER(:Product) AND i.GSM = :GSM "
//					+ "AND t.indent_date BETWEEN :fromDate AND :toDate "
//					+ "GROUP BY CAST(i.SIZEA AS DECIMAL(10,2)), CAST(i.SIZEB AS DECIMAL(10,2))";
//
//		case "jumboroll":
//			return "SELECT " + "CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 10, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ITEMCODE, 10, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2)) AS sizeA, "
//					+ "CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 14, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ITEMCODE, 14, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2)) AS sizeB, "
//					+ "COALESCE(SUM(CAST(j.REELWEIGTH AS DECIMAL(10,2))), 0) AS totalWeight "
//					+ "FROM Production.JumboRollEntryItemDetails j " + "JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.ORDERNO "
//					+ "WHERE UPPER(SUBSTRING(j.ITEMCODE, 1, 3)) = UPPER(:Product) "
//					+ "AND SUBSTRING(j.ITEMCODE, 4, 3) = :GSM " + "AND t.indent_date BETWEEN :fromDate AND :toDate "
//					+ "GROUP BY " + "CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 10, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 10, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ITEMCODE, 10, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2)), "
//					+ "CAST(CASE WHEN RIGHT(SUBSTRING(j.ITEMCODE, 14, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ITEMCODE, 14, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ITEMCODE, 14, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2))";
//
//		case "fgproduction":
//			return "SELECT CAST(i.Width AS DECIMAL(10,2)) AS sizeA, " + "CAST(i.Length AS DECIMAL(10,2)) AS sizeB, "
//					+ "COALESCE(SUM(CAST((i.AcceptedNoofSheets * (i.Length / 100.0) * "
//					+ "(i.Width / 100.0) * i.GSM) / 1000.0 AS DECIMAL(10,2))), 0) AS totalWeight "
//					+ "FROM Production.FGProductionDetails i " + "JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = i.MAORDERNUMBER "
//					+ "WHERE i.LotNo != 'ST' AND UPPER(SUBSTRING(i.ItemCode,1,3)) = UPPER(:Product) "
//					+ "AND i.GSM = :GSM AND t.indent_date BETWEEN :fromDate AND :toDate "
//					+ "GROUP BY CAST(i.Width AS DECIMAL(10,2)), CAST(i.Length AS DECIMAL(10,2))";
//
//		case "ordermonitor":
//			return "SELECT CAST(j.SIZEA AS DECIMAL(10,2)) AS sizeA, " + "CAST(j.SIZEB AS DECIMAL(10,2)) AS sizeB, "
//					+ "COALESCE(SUM(CAST(j.DELIVEREDQTY AS DECIMAL(10,2))), 0) AS totalWeight "
//					+ "FROM Report.ordermonitoringReporttable j " + "JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.INDENTNO "
//					+ "WHERE j.LOTNO != 'ST' AND UPPER(SUBSTRING(j.ITEMNO,1,3)) = UPPER(:Product) "
//					+ "AND j.GSM = :GSM AND t.indent_date BETWEEN :fromDate AND :toDate "
//					+ "GROUP BY CAST(j.SIZEA AS DECIMAL(10,2)), CAST(j.SIZEB AS DECIMAL(10,2))";
//
//		case "dispatchdetails":
//			return "SELECT " + "CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 10, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ItemCode, 10, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 10, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ItemCode, 10, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2)) AS sizeA, "
//					+ "CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 14, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ItemCode, 14, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 14, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ItemCode, 14, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2)) AS sizeB, "
//					+ "COALESCE(SUM(CAST(j.Weight AS DECIMAL(10,2))), 0) AS totalWeight "
//					+ "FROM Allocation.FGDISPATCHDetails j " + "JOIN " + tIndentHdrDbName
//					+ ".dbo.t_indent_hdr t ON t.indent_no = j.ordernumber "
//					+ "WHERE j.LotNo != 'ST' AND UPPER(j.ProductDescription) = UPPER(:Product) "
//					+ "AND SUBSTRING(j.ItemCode, 4, 3) = :GSM AND t.indent_date BETWEEN :fromDate AND :toDate "
//					+ "GROUP BY " + "CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 10, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ItemCode, 10, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 10, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ItemCode, 10, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2)), "
//					+ "CAST(CASE WHEN RIGHT(SUBSTRING(j.ItemCode, 14, 4), 1) = '0' "
//					+ "THEN CAST(LEFT(SUBSTRING(j.ItemCode, 14, 4), 3) AS DECIMAL(10,2)) "
//					+ "ELSE CAST(LEFT(SUBSTRING(j.ItemCode, 14, 3), 3) AS DECIMAL(10,2)) "
//					+ "+ CAST(RIGHT(SUBSTRING(j.ItemCode, 14, 1), 1) AS DECIMAL(10,2)) / 10 END AS DECIMAL(10,2)) "
//					+ "ORDER BY sizeA, sizeB";
//
//		default:
//			throw new IllegalArgumentException("Unsupported table name: " + tableName);
//		}
//	}

	public List<TIndentHdr> getLastTwoMonthsHeaderDetails() {
		String username = SecurityUtils.getCurrentUser().getUsername();
		LocalDateTime monthsAgo = LocalDateTime.now().minusMonths(2);
		Optional<ClientUsers> clientUsers = clientUserRepository.findByUserName(username);
		List<TIndentHdr> DTO = new ArrayList<TIndentHdr>();
		if (clientUsers.isPresent()) {
			List<TIndentHdr> getTIndenHdrs = tIndentHdrRepo
					.findByCustomerCodeAndDateAfterOrderByPoDateDesc(clientUsers.get().getNetiqeCode(), monthsAgo);
			for (TIndentHdr Hdr : getTIndenHdrs) {
				if (Hdr.getIndentNo().contains("SP")) {
					DTO.add(Hdr);
				}
			}
			return DTO;
		}
		List<TIndentHdr> getTIndenHdrs = tIndentHdrRepo.findByPoDateAfterOrderByPoDateDesc(monthsAgo);
		for (TIndentHdr Hdr : getTIndenHdrs) {
			if (Hdr.getIndentNo().contains("SP")) {
				DTO.add(Hdr);
			}
		}
		return DTO;
	}

	public List<TIndentDet> getOrderDetailsByIndentNo(String indentNo) {
		List<TIndentDet> list = tIndentDetRepo.findByIndentNo(indentNo);
		Map<String, TIndentDet> mergedMap = list.stream()
				.collect(Collectors.toMap(item -> item.getGsm() + "|" + item.getSLength() + "|" + item.getSBreath(),
						item -> item, (existing, duplicate) -> {
							existing.setQty(existing.getQty() + duplicate.getQty());
							return existing;
						}));

		return new ArrayList<>(mergedMap.values());
	}

	public List<TrackStatusTotalWeightDTO> getAllOrderItemStatusByIndentNoAndItemCode(String newItemCode,
			String indentNo, String pckType, String unit) {

		List<TrackStatusTotalWeightDTO> dtos = new ArrayList<TrackStatusTotalWeightDTO>();

		if (unit != null && !unit.isEmpty() && unit.equalsIgnoreCase("PM 2")) {

			BigDecimal totalKgsForPlanned = importMARepo.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
//		totalKgsForPlanned = totalKgsForPlanned.multiply(new BigDecimal(1000));
			dtos.add(createTrackStatusTotalWeightDto("Planned", totalKgsForPlanned));

			BigDecimal totalKgsForRollStatus = jumboRollEntryItemDetailsRepo.findTotalByITEMCODEAndORDERNO(newItemCode,
					indentNo);
			dtos.add(createTrackStatusTotalWeightDto("Produced", totalKgsForRollStatus));

			BigDecimal totalKgsForSheetStatus = fGProductionDetailsRepo
					.findTotalByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
			if (pckType.equalsIgnoreCase("Reel")) {
//				BigDecimal totalKgsForRewindStatus = childReelEntryItemDetailsRepo
//						.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
				BigDecimal totalKgsForRewindStatus = ordermonitoringReporttableRepo
						.findTotalByITEMNOAndINDENTNO(newItemCode, indentNo);
				dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForRewindStatus));
			} else {
				dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForSheetStatus));
			}

			dtos.add(createTrackStatusTotalWeightDto("Finished", totalKgsForSheetStatus));

			BigDecimal totalKgsForDispatch = fGDISPATCHDetailsRepo
					.findDispatchDateAndTotalWeightByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
//			BigDecimal totalKgsForDispatch = BigDecimal.ZERO;
//			LocalDateTime dispatchDate = null;
//
//			for (Object[] row : dispatchData) {
//				LocalDateTime date = (LocalDateTime) row[0];
//				BigDecimal weight = (BigDecimal) row[1];
//				totalKgsForDispatch = totalKgsForDispatch.add(weight);
//				dispatchDate = date != null ? date : null;
//			}

			TrackStatusTotalWeightDTO dispatchDto = createTrackStatusTotalWeightDto("Dispatched", totalKgsForDispatch);
//			dispatchDto.setDispatchDate(dispatchDate);
			dtos.add(dispatchDto);

		} else if (unit != null && !unit.isEmpty() && unit.equalsIgnoreCase("PM 4")) {
			BigDecimal totalKgsForPlanned = importMARepoPM4.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
			// totalKgsForPlanned = totalKgsForPlanned.multiply(new BigDecimal(1000));
			dtos.add(createTrackStatusTotalWeightDto("Planned", totalKgsForPlanned));

			BigDecimal totalKgsForRollStatus = jumboRollEntryItemDetailsRepoPM4
					.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
			dtos.add(createTrackStatusTotalWeightDto("Produced", totalKgsForRollStatus));

			BigDecimal totalKgsForSheetStatus = fGProductionDetailsRepoPM4
					.findTotalByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
			if (pckType.equalsIgnoreCase("Reel")) {
				BigDecimal totalKgsForRewindStatus = ordermonitoringReporttableRepoPM4
						.findTotalByITEMNOAndINDENTNO(newItemCode, indentNo);
				dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForRewindStatus));
			} else {
				dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForSheetStatus));
			}

			dtos.add(createTrackStatusTotalWeightDto("Finished", totalKgsForSheetStatus));

			BigDecimal totalKgsForDispatch = fGDISPATCHDetailsRepoPM4
					.findDispatchDateAndTotalWeightByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
//			BigDecimal totalKgsForDispatch = BigDecimal.ZERO;
//			LocalDateTime dispatchDate = null;
//
//			for (Object[] row : dispatchData) {
//				LocalDateTime date = (LocalDateTime) row[0];
//				BigDecimal weight = (BigDecimal) row[1];
//				totalKgsForDispatch = totalKgsForDispatch.add(weight);
//				dispatchDate = date != null ? date : null;
//			}

			TrackStatusTotalWeightDTO dispatchDto = createTrackStatusTotalWeightDto("Dispatched", totalKgsForDispatch);
//			dispatchDto.setDispatchDate(dispatchDate);
			dtos.add(dispatchDto);
		}
		return dtos;
	}

	public TrackStatusTotalWeightDTO createTrackStatusTotalWeightDto(String OrderStatus, BigDecimal totalKgs) {
		TrackStatusTotalWeightDTO dto = new TrackStatusTotalWeightDTO();
		dto.setStatus(OrderStatus);
		dto.setTotalKgs(totalKgs);
		return dto;
	}

	public List<SoHdr> getAllSoHeaders() {
		LocalDate twoMonthsAgo = LocalDate.now().minusMonths(2);
		String userName = SecurityUtils.getCurrentUser().getUsername();

		// Check if user is a ClientUser
		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);
		if (clientUser.isPresent()) {
			return newSoHdrRepo.findByPurchaseDateAfterAndDealerDirectCustomerOrderByRowIdDesc(twoMonthsAgo,
					clientUser.get().getCustomerId());
		}

		// Admin or fallback: get all orders from last two months
		return newSoHdrRepo.findByPurchaseDateAfterOrderByRowIdDesc(twoMonthsAgo);
	}

	public Page<SoHdr> getAllSoHeadersPaged(int page, int size) {
		LocalDate twoMonthsAgo = LocalDate.now().minusMonths(1);// chnaged to 2 to 1
		String userName = SecurityUtils.getCurrentUser().getUsername();
		Pageable pageable = PageRequest.of(page, size);

		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);
		if (clientUser.isPresent()) {
			return newSoHdrRepo.findByPurchaseDateAfterAndDealerDirectCustomerAndOrderStatusIdOrderByRowIdDesc(
					twoMonthsAgo, clientUser.get().getCustomerId(), 7L, pageable);
		}
		return newSoHdrRepo.findByPurchaseDateAfterAndOrderStatusIdOrderByRowIdDesc(twoMonthsAgo, 7L, pageable);
	}

	public byte[] reportForOrderPreview(SoHdr s) throws JRException {
		try {
			SoHdr soHdr = newSoHdrRepo.findById(s.getRowId())
					.orElseThrow(() -> new RuntimeException("Order not found with id: " + s.getRowId()));

			List<SoDetail> soDetails = soHdr.getSoDetails();

			JRBeanCollectionDataSource tableDataSource = new JRBeanCollectionDataSource(
					soDetails.stream().map(detail -> {
						Map<String, Object> map = new HashMap<>();
//	            map.put("sacCode", detail.get);
//	            map.put("description", detail.getDescription());
						map.put("product", detail.getProductQuality());
						map.put("gsm", String.valueOf(detail.getGsm()));
						map.put("uom", detail.getUom());
						map.put("sizeA", String.valueOf(detail.getSizeA()));
						map.put("sizeB", String.valueOf(detail.getSizeB()));
						map.put("quantity", String.valueOf(detail.getQuantity()));
						map.put("crdd", detail.getCrDate() != null ? detail.getCrDate().toString() : "");
						map.put("ccDate", detail.getCcDate() != null ? detail.getCcDate().toString() : "");
						map.put("remarks", detail.getSpecialInstructions());
						map.put("basicPrice", String.valueOf(detail.getStdPrice()));
						map.put("unit", detail.getUnit());
						return map;
					}).collect(Collectors.toList()));

			Map<String, Object> parameters = new HashMap<>();
			parameters.put("orderType", soHdr.getOrderType());
			parameters.put("poNo", soHdr.getPoNumber());
			parameters.put("orderId", soHdr.getOrderId());
			parameters.put("productCategory",
					soHdr.getProductGroupMaster() != null ? soHdr.getProductGroupMaster().getGroupName() : "");
			parameters.put("poDate", soHdr.getPurchaseDate());
			parameters.put("dealerName", soHdr.getDealers() != null ? soHdr.getDealers().getCustomerName() : "");
			parameters.put("dealerGstNo", soHdr.getGstNumber2());
			parameters.put("insurance", soHdr.getInsurance());
			parameters.put("billTo", soHdr.getBillTo());
			parameters.put("dealerAddress", soHdr.getAddress2());
			parameters.put("transportBy", soHdr.getTransportBy());
			parameters.put("deliveryTerms", soHdr.getDeliveryTerms());
			parameters.put("paymentsTerms", soHdr.getPaymentTerms());
			parameters.put("deliveryAddress", soHdr.getDeliveryAddress());
			parameters.put("tableData", tableDataSource);

			InputStream jrxmlInput = getClass().getClassLoader()
					.getResourceAsStream("reports/OrderInvoicePreview.jrxml");
			JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlInput);
			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
			return byteArrayOutputStream.toByteArray();
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(
					"Error generating OrderPreviewPdf for rowId=" + s.getRowId() + ": " + e.getMessage(), e);
		}
	}

	public List<SoHdr> searchSoHeaders(SoHdr ord) {
		boolean flag = false;

		if (ord == null)
			return Collections.emptyList();

		List<Specification<SoHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(NewSoHdrSpecs.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
//			specs.add(CoHdrSpecification.dealerDirectCustomer(ord.getDealerDirectCustomer()));
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(NewSoHdrSpecs.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getOrderStatusId() != null && ord.getOrderStatusId() >= 0) {
			flag = ord.getOrderStatusId() == 5;
			specs.add(NewSoHdrSpecs.orderStatusId(ord.getOrderStatusId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(NewSoHdrSpecs.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(NewSoHdrSpecs.ordTillDate(ord.getToDate()));
		}
		if (ord.getUnit() != null && !ord.getUnit().isEmpty()) {
			specs.add(NewSoHdrSpecs.unit(ord.getUnit()));
		}
		if (!flag) {
			specs.add(NewSoHdrSpecs.orderStatusNotEqual(5l));
		}

		Specification<SoHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		List<SoHdr> res = newSoHdrRepo.findAll(combinedSpec);

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
		if (clientUserOpt.isPresent()) {
			Long customerId = clientUserOpt.get().getCustomerId();
			return res.stream().filter(r -> Objects.equals(r.getDealerDirectCustomer(), customerId))
					.collect(Collectors.toList());
		}

//		Optional<Users> userOpt = userRepository.findByUserName(userName);
//		if (userOpt.isPresent()) {
//			Users user = userOpt.get();
//			if (user.getRoleId() != 1) { // Non-admin user
//				int userId = user.getUserId();
//				return res.stream()
//						.filter(r -> r.getDealers() != null && Objects.equals(r.getDealers().getUserId(), userId))
//						.collect(Collectors.toList());
//			}
//		}

		return res;
	}

	public List<TrackStatusTotalWeightDTO> getAllOrderItemStatusByIndentNoAndItemCodeForCo(String newItemCode,
			String indentNo, String pckType, String itemCode) {
		List<TrackStatusTotalWeightDTO> dtos = new ArrayList<TrackStatusTotalWeightDTO>();

		Optional<ProductCatalog> getUnitName = productRepository.findFirstByProductCode(itemCode);

		if (getUnitName.isPresent()) {
			// FOR PM 2

			if (getUnitName.get().getMachineName().equalsIgnoreCase("PM 2")) {
				BigDecimal totalKgsForPlanned = importMARepo.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
				// totalKgsForPlanned = totalKgsForPlanned.multiply(new BigDecimal(1000));
				dtos.add(createTrackStatusTotalWeightDto("Planned", totalKgsForPlanned));

				BigDecimal totalKgsForRollStatus = jumboRollEntryItemDetailsRepo
						.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
				dtos.add(createTrackStatusTotalWeightDto("Produced", totalKgsForRollStatus));

				BigDecimal totalKgsForSheetStatus = fGProductionDetailsRepo
						.findTotalByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
				if (pckType.equalsIgnoreCase("Reel")) {
					BigDecimal totalKgsForRewindStatus = ordermonitoringReporttableRepo
							.findTotalByITEMNOAndINDENTNO(newItemCode, indentNo);
					dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForRewindStatus));
				} else {
					dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForSheetStatus));
				}

				dtos.add(createTrackStatusTotalWeightDto("Finished", totalKgsForSheetStatus));

				BigDecimal totalKgsForDispatch = fGDISPATCHDetailsRepo
						.findDispatchDateAndTotalWeightByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
//				BigDecimal totalKgsForDispatch = BigDecimal.ZERO;
//				LocalDateTime dispatchDate = null;
//
//				for (Object[] row : dispatchData) {
//					LocalDateTime date = (LocalDateTime) row[0];
//					BigDecimal weight = (BigDecimal) row[1];
//					totalKgsForDispatch = totalKgsForDispatch.add(weight);
//					dispatchDate = date != null ? date : null;
//				}

				TrackStatusTotalWeightDTO dispatchDto = createTrackStatusTotalWeightDto("Dispatched",
						totalKgsForDispatch);
//				dispatchDto.setDispatchDate(dispatchDate);
				dtos.add(dispatchDto);
			}
			// FOR PM 4
			else if (getUnitName.get().getMachineName().equalsIgnoreCase("PM 4")) {
				BigDecimal totalKgsForPlanned = importMARepoPM4.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
				// totalKgsForPlanned = totalKgsForPlanned.multiply(new BigDecimal(1000));
				dtos.add(createTrackStatusTotalWeightDto("Planned", totalKgsForPlanned));

				BigDecimal totalKgsForRollStatus = jumboRollEntryItemDetailsRepoPM4
						.findTotalByITEMCODEAndORDERNO(newItemCode, indentNo);
				dtos.add(createTrackStatusTotalWeightDto("Produced", totalKgsForRollStatus));

				BigDecimal totalKgsForSheetStatus = fGProductionDetailsRepoPM4
						.findTotalByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
				if (pckType.equalsIgnoreCase("Reel")) {
					BigDecimal totalKgsForRewindStatus = ordermonitoringReporttableRepoPM4
							.findTotalByITEMNOAndINDENTNO(newItemCode, indentNo);
					dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForRewindStatus));
				} else {
					dtos.add(createTrackStatusTotalWeightDto("Converted", totalKgsForSheetStatus));
				}

				dtos.add(createTrackStatusTotalWeightDto("Finished", totalKgsForSheetStatus));

				BigDecimal totalKgsForDispatch = fGDISPATCHDetailsRepoPM4
						.findDispatchDateAndTotalWeightByITEMCODEAndORDERNOAndLotNoNotST(newItemCode, indentNo);
//				BigDecimal totalKgsForDispatch = BigDecimal.ZERO;
//				LocalDateTime dispatchDate = null;
//
//				for (Object[] row : dispatchData) {
//					LocalDateTime date = (LocalDateTime) row[0];
//					BigDecimal weight = (BigDecimal) row[1];
//					totalKgsForDispatch = totalKgsForDispatch.add(weight);
//					dispatchDate = date != null ? date : null;
//				}

				TrackStatusTotalWeightDTO dispatchDto = createTrackStatusTotalWeightDto("Dispatched",
						totalKgsForDispatch);
//				dispatchDto.setDispatchDate(dispatchDate);
				dtos.add(dispatchDto);
			}
		}

		return dtos;
	}

	public List<TIndentHdr> searchOldOrders(TIndentHdr oldOrder) {

		String username = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUsers = clientUserRepository.findByUserName(username);

		List<Specification<TIndentHdr>> specs = new ArrayList<>();

		if (oldOrder.getFromDate() != null) {
			specs.add(TIndentHdrSpecification.ordFromDate(oldOrder.getFromDate().atStartOfDay()));
		}
		if (oldOrder.getToDate() != null) {
			specs.add(TIndentHdrSpecification.ordTillDate(oldOrder.getToDate().atStartOfDay()));
		}
		if (clientUsers.isPresent()) {
			specs.add(TIndentHdrSpecification.customerCode(clientUsers.get().getNetiqeCode()));
		}
		specs.add(TIndentHdrSpecification.containsSP());

		Specification<TIndentHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return tIndentHdrRepo.findAll(combinedSpec);
	}

	public String getIndentNo(BigDecimal sizeA) {
		if (sizeA == null || sizeA.compareTo(BigDecimal.ZERO) <= 0) {
			return "0000";
		}
		return String.format("%04d", sizeA.multiply(BigDecimal.TEN).intValue());
	}

	@Transactional
	public SoDetail swapSizes(SoDetail soDetails) {

		String existingItemCode = soDetails.getItemCode();
		Optional<CoHdr> orderById = coHdrRepo.findById(soDetails.getSoHdr().getCoHdrId());
		SoDetail soDetail = soDetailRepo.findById(soDetails.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("So Detail Id Not Found"));
		if (!orderById.isPresent()) {
			throw new RuntimeException("Order not found.");
		}

		soDetail.setSizeA(soDetails.getSizeB());
		soDetail.setSizeB(soDetails.getSizeA());

		String packingMode = "BDL";
		if ("Reel".equalsIgnoreCase(soDetails.getModeOfPacking())) {
			packingMode = "REL";
		}
		String itemCode = soDetails.getProductCode() + soDetails.getGsm() + packingMode
				+ getIndentNo(soDetails.getSizeB()) + getIndentNo(soDetails.getSizeA()) + "P";

		soDetail.setItemCode(itemCode);

		CoHdr existingOrder = orderById.get();

		if (existingOrder.getOrderStatusId() > 1) {
			CoHdrTransaction txn = new CoHdrTransaction();
			txn.setCreatedBy(existingOrder.getCreatedBy());
			txn.setUpdatedBy(existingOrder.getUpdatedBy());
			txn.setUpdatedOn(existingOrder.getUpdatedOn());
			txn.setCreatedOn(existingOrder.getCreatedOn());
			txn.setOrderId(existingOrder.getOrderId());
			txn.setProductCategoryId(existingOrder.getProductCategoryId());
			txn.setBillTo(existingOrder.getBillTo());
			txn.setCompany(existingOrder.getCompany());
			txn.setUnit(existingOrder.getUnit());
			txn.setPoNumber(existingOrder.getPoNumber());
			txn.setPurchaseDate(existingOrder.getPurchaseDate());
			txn.setCustomer(existingOrder.getCustomer());
			txn.setCustomers(existingOrder.getCustomers());
			txn.setAddress1(existingOrder.getAddress1());
			txn.setGstNumber1(existingOrder.getGstNumber1());
			txn.setDealerDirectCustomer(existingOrder.getDealerDirectCustomer());
			txn.setDealers(existingOrder.getDealers());
			txn.setAddress2(existingOrder.getAddress2());
			txn.setGstNumber2(existingOrder.getGstNumber2());
			txn.setDeliveryAddress(existingOrder.getDeliveryAddress());
			txn.setPaymentTerms(existingOrder.getPaymentTerms());
			txn.setInsurance(existingOrder.getInsurance());
			txn.setOrderType(existingOrder.getOrderType());
			txn.setOrderStatusId(existingOrder.getOrderStatusId());
			txn.setStatusMaster(existingOrder.getStatusMaster());
			txn.setRemarks(existingOrder.getRemarks());
			txn.setPaymentNote(existingOrder.getPaymentNote());
			txn.setCreatedBy(existingOrder.getCreatedBy());
			txn.setDeliveryTerms(existingOrder.getDeliveryTerms());
			txn.setApprovedBy(existingOrder.getApprovedBy());
			txn.setConfirmedBy(existingOrder.getConfirmedBy());
			txn.setApprovedDate(existingOrder.getApprovedDate());
			txn.setConfirmedDate(existingOrder.getConfirmedDate());
			txn.setCancelRemarks(existingOrder.getCancelRemarks());
			txn.setTransportBy(existingOrder.getTransportBy());
			txn.setPolicyNo(existingOrder.getPolicyNo());
			txn.setCancelledBy(existingOrder.getCancelledBy());
			txn.setCancelledDate(existingOrder.getCancelledDate());
			txn.setDeliveryAddress1(existingOrder.getDeliveryAddress1());
			txn.setReviewedBy(existingOrder.getReviewedBy());
			txn.setReviewedDate(existingOrder.getReviewedDate());
			txn.setCreateBy(existingOrder.getCreateBy());
			txn.setGstNo(existingOrder.getGstNo());
			txn.setUserType(existingOrder.getUserType());
			coHdrTransactionRepo.save(txn);

			List<CoDetailTransaction> txnDetails = new ArrayList<>();
			for (CoDetail detail : existingOrder.getCoDetails()) {
				CoDetailTransaction detailTxn = new CoDetailTransaction();

				detailTxn.setProductQuality(detail.getProductQuality());
				detailTxn.setCreatedBy(detail.getCreatedBy());
				detailTxn.setUpdatedBy(detail.getUpdatedBy());
				detailTxn.setUpdatedOn(detail.getUpdatedOn());
				detailTxn.setCreatedOn(detail.getCreatedOn());
				detailTxn.setGsm(detail.getGsm());
				detailTxn.setSizeA(detail.getSizeA());
				detailTxn.setSizeB(detail.getSizeB());
				detailTxn.setGrain(detail.getGrain());
				detailTxn.setModeOfPacking(detail.getModeOfPacking());
				detailTxn.setUnit(detail.getUnit());
				detailTxn.setQuantity(detail.getQuantity());
				detailTxn.setBillingRate(detail.getBillingRate());
				detailTxn.setHsnCode(detail.getHsnCode());
				detailTxn.setTax(detail.getTax());
				detailTxn.setCrDate(detail.getCrDate());
				detailTxn.setSpecialInstructions(detail.getSpecialInstructions());
				detailTxn.setColorShade(detail.getColorShade());
				detailTxn.setProductCode(detail.getProductCode());
				detailTxn.setNoOfSheets(detail.getNoOfSheets());
				detailTxn.setReamWeight(detail.getReamWeight());
				detailTxn.setCoreID(detail.getCoreID());
				detailTxn.setReamOD(detail.getReamOD());
				detailTxn.setComments(detail.getComments());
				detailTxn.setPckType(detail.getPckType());
				detailTxn.setLineItemNo(detail.getLineItemNo());
				detailTxn.setItemCode(detail.getItemCode());
				detailTxn.setCcDate(detail.getCcDate());
				detailTxn.setStdPrice(detail.getStdPrice());
				detailTxn.setFreightRebate(detail.getFreightRebate());
				detailTxn.setReelRebate(detail.getReelRebate());
				detailTxn.setDealerDiscount(detail.getDealerDiscount());
				detailTxn.setAddDiscount(detail.getAddDiscount());
				detailTxn.setOrderPrice(detail.getOrderPrice());
				detailTxn.setGst(detail.getGst());
				detailTxn.setNetAmt(detail.getNetAmt());
				detailTxn.setProductId(detail.getProductId());
				detailTxn.setSpecStatus(detail.getSpecStatus());
				detailTxn.setNomenclature(detail.getNomenclature());
				detailTxn.setConversionPoint(detail.getConversionPoint());
				detailTxn.setIncentiveAmount(detail.getIncentiveAmount());
				detailTxn.setStatus(detail.getStatus());

				detailTxn.setCoHdr(txn);
				txnDetails.add(detailTxn);
			}
			coDetailTransactionRepo.saveAll(txnDetails);
		}

		for (CoDetail det : existingOrder.getCoDetails()) {

			if (det.getItemCode().equalsIgnoreCase(existingItemCode)) {
				det.setSizeA(soDetail.getSizeA());
				det.setSizeB(soDetail.getSizeB());
				det.setItemCode(itemCode);
				coDetailRepo.save(det);
				break;
			}
		}

		return soDetailRepo.save(soDetail);
	}

	private Double getBasicPrice(String region, Long id, BigDecimal gsm, Optional<PriceListMapping> priceList,
			LocalDate orderDate) {

		if (!priceList.isPresent())
			return 0d;

		List<PriceListMasterItem> getBasicPriceFromPriceList = priceListMasterItemRepo
				.findByRegionNameAndProductIdAndPriceListMaster_PriceStatusAndPriceListMaster_PriceListNameIdAndPriceListMaster_ValidToGreaterThanEqual(
						region, id, "Approved", priceList.get().getPriceListNameId(), orderDate);

		if (!getBasicPriceFromPriceList.isEmpty()) {
			for (PriceListMasterItem priceListMast : getBasicPriceFromPriceList) {
				String[] gsmRange = priceListMast.getGsmRange().split("-");
				if (gsmRange.length >= 2) {
					Double gsmFrom = Double.parseDouble(gsmRange[0]);
					Double gsmTo = Double.parseDouble(gsmRange[1]);
					if (gsmFrom <= gsm.doubleValue() && gsm.doubleValue() <= gsmTo
							&& priceListMast.getGsmRangePrice().doubleValue() > 0) {
						return priceListMast.getGsmRangePrice().doubleValue();
					}
				}
			}
		}
		return 0d;
	}

	@Transactional
	public SoHdr ammendOrderItems(SoHdr sohdr) {

		List<ProductCatalog> products = productRepository.findAll();
		List<SoHdr> soHdrByCoHdrId = newSoHdrRepo.findByCoHdrId(sohdr.getCoHdrId());
		SoHdr existingSoHdr = newSoHdrRepo.findById(sohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("So Hdr Id Not Found"));

		Map<Long, SoDetail> soDetailMap = sohdr.getSoDetails().stream().filter(sd -> sd.getCoDetId() != null)
				.collect(Collectors.toMap(SoDetail::getCoDetId, Function.identity()));

		Map<String, SoDetail> soDetailMap1 = sohdr.getSoDetails().stream()
				.collect(Collectors.toMap(
						detail -> detail.getItemCode() + "-" + detail.getCcDate() + "-" + detail.getUnit(),
						Function.identity()));

		List<CoDetail> deletedCoDet = new ArrayList<CoDetail>();

		Optional<CoHdr> orderById = coHdrRepo.findById(sohdr.getCoHdrId());

		CoHdr existingOrder = orderById.get();
		CoHdrTransaction txn = new CoHdrTransaction();

		txn.setCoHdrId(existingOrder.getRowId());
		txn.setOrderId(existingOrder.getOrderId());
		txn.setProformaInvoiceHdrId(existingOrder.getProformaInvoiceHdrId());
		txn.setCompanyId(existingOrder.getCompanyId());
		txn.setCompanyLocation(existingOrder.getCompanyLocation());
		txn.setProductCategoryId(existingOrder.getProductCategoryId());
		txn.setBillTo(existingOrder.getBillTo());
		txn.setCompany(existingOrder.getCompany());
		txn.setUnit(existingOrder.getUnit());
		txn.setPoNumber(existingOrder.getPoNumber());
		txn.setPurchaseDate(existingOrder.getPurchaseDate());
		txn.setCustomer(existingOrder.getCustomer());
		txn.setCustomers(existingOrder.getCustomers());
		txn.setAddress1(existingOrder.getAddress1());
		txn.setGstNumber1(existingOrder.getGstNumber1());
		txn.setDealerDirectCustomer(existingOrder.getDealerDirectCustomer());
		txn.setDealers(existingOrder.getDealers());
		txn.setAddress2(existingOrder.getAddress2());
		txn.setGstNumber2(existingOrder.getGstNumber2());
		txn.setDeliveryAddress(existingOrder.getDeliveryAddress());
		txn.setPaymentTerms(existingOrder.getPaymentTerms());
		txn.setInsurance(existingOrder.getInsurance());
		txn.setOrderType(existingOrder.getOrderType());
		txn.setOrderStatusId(existingOrder.getOrderStatusId());
		txn.setStatusMaster(existingOrder.getStatusMaster());
		txn.setRemarks(existingOrder.getRemarks());
		txn.setPaymentNote(existingOrder.getPaymentNote());
		txn.setDeliveryTerms(existingOrder.getDeliveryTerms());
		txn.setApprovedBy(existingOrder.getApprovedBy());
		txn.setConfirmedBy(existingOrder.getConfirmedBy());
		txn.setApprovedDate(existingOrder.getApprovedDate());
		txn.setConfirmedDate(existingOrder.getConfirmedDate());
		txn.setCancelRemarks(existingOrder.getCancelRemarks());
		txn.setTransportBy(existingOrder.getTransportBy());
		txn.setPolicyNo(existingOrder.getPolicyNo());
		txn.setCancelledBy(existingOrder.getCancelledBy());
		txn.setCancelledDate(existingOrder.getCancelledDate());
		txn.setDeliveryAddress1(existingOrder.getDeliveryAddress1());
		txn.setReviewedBy(existingOrder.getReviewedBy());
		txn.setReviewedDate(existingOrder.getReviewedDate());
		txn.setCreateBy(existingOrder.getCreateBy());
		txn.setGstNo(existingOrder.getGstNo());
		txn.setUserType(existingOrder.getUserType());
		txn.setDnStatus(existingOrder.getDnStatus());
		txn.setInvoiceStatus(existingOrder.getInvoiceStatus());

		coHdrTransactionRepo.save(txn);

		// ================= UPDATE HEADER (NEW LOGIC) =================
		existingOrder.setCustomer(sohdr.getCustomer());
		existingOrder.setBillTo(sohdr.getBillTo());
		existingOrder.setDeliveryAddress(sohdr.getDeliveryAddress());
		existingOrder.setDeliveryAddress1(sohdr.getDeliveryAddress1());

		for (SoHdr soHdr : soHdrByCoHdrId) {
			soHdr.setCustomer(sohdr.getCustomer());
			soHdr.setBillTo(sohdr.getBillTo());
			soHdr.setDeliveryAddress(sohdr.getDeliveryAddress());
			soHdr.setDeliveryAddress1(sohdr.getDeliveryAddress1());
			newSoHdrRepo.save(soHdr);
		}

		List<CoDetailTransaction> txnDetails = new ArrayList<>();
		for (CoDetail detail : existingOrder.getCoDetails()) {

			SoDetail soDetail = soDetailMap.get(detail.getRowId());

			SoDetail soDetail1 = soDetailMap1
					.get(detail.getItemCode() + "-" + detail.getCrDate() + "-" + detail.getUnit());

			System.out.println("so ===>" + soDetail + "===" + soDetail1 + "===" + detail.getItemCode() + "-"
					+ detail.getCcDate() + "-" + detail.getUnit());
			if (soDetail == null && soDetail1 == null)
				continue;

			CoDetailTransaction detailTxn = new CoDetailTransaction();

			detailTxn.setCoDetId(detail.getRowId());
			detailTxn.setProductQuality(detail.getProductQuality());
			detailTxn.setGsm(detail.getGsm());
			detailTxn.setSizeA(detail.getSizeA());
			detailTxn.setSizeB(detail.getSizeB());
			detailTxn.setExportPrice(detail.getExportPrice());
			detailTxn.setGrain(detail.getGrain());
			detailTxn.setModeOfPacking(detail.getModeOfPacking());
			detailTxn.setUnit(detail.getUnit());
			detailTxn.setQuantity(detail.getQuantity());
			detailTxn.setBalanceQty(detail.getBalanceQty());
			detailTxn.setBalanceQtyForDn(detail.getBalanceQtyForDn());
			detailTxn.setBillingRate(detail.getBillingRate());
			detailTxn.setHsnCode(detail.getHsnCode());
			detailTxn.setTax(detail.getTax());
			detailTxn.setCrDate(detail.getCrDate());
			detailTxn.setSpecialInstructions(detail.getSpecialInstructions());
			detailTxn.setColorShade(detail.getColorShade());
			detailTxn.setProductCode(detail.getProductCode());
			detailTxn.setNoOfSheets(detail.getNoOfSheets());
			detailTxn.setReamWeight(detail.getReamWeight());
			detailTxn.setCoreID(detail.getCoreID());
			detailTxn.setReamOD(detail.getReamOD());
			detailTxn.setComments(detail.getComments());
			detailTxn.setPckType(detail.getPckType());
			detailTxn.setLineItemNo(detail.getLineItemNo());
			detailTxn.setItemCode(detail.getItemCode());
			detailTxn.setCcDate(detail.getCcDate());
			detailTxn.setStdPrice(detail.getStdPrice());
			detailTxn.setFreightRebate(detail.getFreightRebate());
			detailTxn.setReelRebate(detail.getReelRebate());
			detailTxn.setDealerDiscount(detail.getDealerDiscount());
			detailTxn.setAddDiscount(detail.getAddDiscount());
			detailTxn.setOrderPrice(detail.getOrderPrice());
			detailTxn.setGst(detail.getGst());
			detailTxn.setNetAmt(detail.getNetAmt());
			detailTxn.setProductId(detail.getProductId());
			detailTxn.setSpecStatus(detail.getSpecStatus());
			detailTxn.setNomenclature(detail.getNomenclature());
			detailTxn.setConversionPoint(detail.getConversionPoint());
			detailTxn.setIncentiveAmount(detail.getIncentiveAmount());
			detailTxn.setUom(detail.getUom());
			detailTxn.setSubProductId(detail.getSubProductId());
			detailTxn.setProformaInvoiceDetailId(detail.getProformaInvoiceDetailId());
			detailTxn.setInvoicedQty(detail.getInvoicedQty());
			detailTxn.setInvoicedQtyForDn(detail.getInvoicedQtyForDn());
			detailTxn.setBaseGsr(detail.getBaseGsr());
			detailTxn.setSizeA1(detail.getSizeA1());
			detailTxn.setSizeB1(detail.getSizeB1());

			detailTxn.setSoNo(sohdr.getSoNo());
			if (soDetail != null) {
				detailTxn.setModifyRemarks(soDetail.getModifyRemarks());
				detailTxn.setCancelRemarks(soDetail.getCancelRemarks());
				detailTxn.setCancelled(soDetail.isCancelled());

				detail.setProductQuality(soDetail.getProductQuality());
				detail.setGsm(soDetail.getGsm());
				detail.setSizeA(soDetail.getSizeA());
				detail.setSizeB(soDetail.getSizeB());
				detail.setQuantity(soDetail.getQuantity());
				detail.setReamWeight(soDetail.getReamWeight());
				detail.setModifyRemarks(soDetail.getModifyRemarks());
				if (soDetail.isCancelled()) {
					deletedCoDet.add(detail);
				}

			} else if (soDetail1 != null) {
				detailTxn.setModifyRemarks(soDetail1.getModifyRemarks());
				detailTxn.setCancelRemarks(soDetail1.getCancelRemarks());
				detailTxn.setCancelled(soDetail1.isCancelled());

				detail.setProductQuality(soDetail1.getProductQuality());
				detail.setGsm(soDetail1.getGsm());
				detail.setSizeA(soDetail1.getSizeA());
				detail.setSizeB(soDetail1.getSizeB());
				detail.setQuantity(soDetail1.getQuantity());
				detail.setReamWeight(soDetail1.getReamWeight());
				detail.setModifyRemarks(soDetail1.getModifyRemarks());
				if (soDetail1.isCancelled()) {
					deletedCoDet.add(detail);
				}

			}

			detailTxn.setCoHdr(txn);
			txnDetails.add(detailTxn);

		}
		coDetailTransactionRepo.saveAll(txnDetails);

//		existingOrder.getCoDetails().removeAll(deletedCoDet);
		for (CoDetail d : deletedCoDet) {
//			d.setCoHdr(null); // break relation explicitly
			existingOrder.getCoDetails().remove(d);
		}

//		int lineItemNo1 = 1;
		for (CoDetail d : existingOrder.getCoDetails()) {

//			ProductCatalog productMaster = products.stream().filter(p -> p.getQuality().equals(d.getProductQuality()))
//					.findFirst().orElse(null);
			ProductCatalog productMaster = null;

			LocalDate orderDate = LocalDate.now();
			if (d.getProductQuality() != null) {
				productMaster = products.stream().filter(p -> d.getProductQuality().equals(p.getQuality())).findFirst()
						.orElse(null);
			}

			if (productMaster == null && d.getProductId() != null) {
				productMaster = products.stream().filter(p -> d.getProductId().equals(p.getId())).findFirst()
						.orElse(null);
				d.setProductQuality(productMaster.getQuality());
			}

			String productCode = "";
			if (productMaster != null) {
				d.setProductId(productMaster.getId());
				productCode = productMaster.getProductCode();
				d.setProductCode(productCode);
			}
//			d.setLineItemNo(lineItemNo1++);

			Long getDealerOrCustomerId = (sohdr.getBillTo().equalsIgnoreCase("Self") ? sohdr.getDealerDirectCustomer()
					: sohdr.getCustomer());
			Optional<CustomerMaster> getRegion = customerRepository.findById(getDealerOrCustomerId);

			Optional<PriceListMapping> priceListMapping = priceListMappingRepo
					.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, sohdr.getProductCategoryId());

			BigDecimal gsm = d.getGsm();

			if (d.getRowId() != null) {
				orderDate = d.getCreatedOn() != null ? d.getCreatedOn().toLocalDate() : LocalDate.now();
			}

			Double basicPrice = getBasicPrice(getRegion.get().getRegion(), productMaster.getId(), gsm, priceListMapping,
					orderDate);
			d.setStdPrice(basicPrice);

			String packingMode = "BDL";
			if ("Reel".equalsIgnoreCase(d.getModeOfPacking())) {
				packingMode = "REL";
			}
			String itemCode = productCode + gsm.longValue() + packingMode + getIndentNo(d.getSizeA())
					+ getIndentNo(d.getSizeB()) + "P";
			d.setItemCode(itemCode);

		}

		coHdrRepo.save(existingOrder);

//		existingSoHdr.getSoDetails().clear();
		Map<Long, SoDetail> existingSoDetailMap = existingSoHdr.getSoDetails().stream()
				.collect(Collectors.toMap(SoDetail::getRowId, Function.identity()));
		List<SoDetail> cancelledSoDetails = new ArrayList<>();
		List<SoDetail> updatedSo = new ArrayList<SoDetail>();
//		int lineItemNo = 1;
		for (SoDetail d : sohdr.getSoDetails()) {

			LocalDate orderDate = LocalDate.now();

			SoDetail so = existingSoDetailMap.get(d.getRowId());
			if (so == null) {
				throw new IllegalArgumentException("SoDetail not found: " + d.getRowId());
			}

			if (d.isCancelled()) {
				cancelledSoDetails.add(so);
				continue;
			}

			so.setProductQuality(d.getProductQuality());
			so.setGsm(d.getGsm());
			so.setSizeA(d.getSizeA());
			so.setSizeB(d.getSizeB());
			so.setQuantity(d.getQuantity());
			so.setReamWeight(d.getReamWeight());

			String productCode = "";
			ProductCatalog productMaster = null;

			if (d.getProductQuality() != null) {
				productMaster = products.stream().filter(p -> so.getProductQuality().equals(p.getQuality())).findFirst()
						.orElse(null);
			}

			if (productMaster == null && d.getProductId() != null) {
				productMaster = products.stream().filter(p -> d.getProductId().equals(p.getId())).findFirst()
						.orElse(null);
				d.setProductQuality(productMaster.getQuality());
			}
			if (productMaster != null) {
				so.setProductId(productMaster.getId());
				productCode = productMaster.getProductCode();
				so.setProductCode(productCode);
				so.setProductQuality(productMaster.getQuality());
			}
//			d.setLineItemNo(lineItemNo++);

			Long getDealerOrCustomerId = (sohdr.getBillTo().equalsIgnoreCase("Self") ? sohdr.getDealerDirectCustomer()
					: sohdr.getCustomer());
			Optional<CustomerMaster> getRegion = customerRepository.findById(getDealerOrCustomerId);

			Optional<PriceListMapping> priceListMapping = priceListMappingRepo
					.findByCustomerIdAndProductCategoryId(getDealerOrCustomerId, sohdr.getProductCategoryId());

			BigDecimal gsm = d.getGsm();

			if (d.getRowId() != null) {
				orderDate = d.getCreatedOn() != null ? d.getCreatedOn().toLocalDate() : LocalDate.now();
			}

			Double basicPrice = getBasicPrice(getRegion.get().getRegion(), productMaster.getId(), gsm, priceListMapping,
					orderDate);

			so.setStdPrice(basicPrice);

			String packingMode = "BDL";
			if ("Reel".equalsIgnoreCase(d.getModeOfPacking())) {
				packingMode = "REL";
			}
			String itemCode = productCode + gsm.longValue() + packingMode + getIndentNo(d.getSizeA())
					+ getIndentNo(d.getSizeB()) + "P";
			so.setItemCode(itemCode);

			updatedSo.add(so);
		}

		existingSoHdr.getSoDetails().clear();
		existingSoHdr.getSoDetails().addAll(updatedSo);
		existingSoHdr = newSoHdrRepo.save(existingSoHdr);

		return newSoHdrRepo.findById(sohdr.getRowId())
				.orElseThrow(() -> new IllegalArgumentException("So Hdr Id Not Found"));
	}

	public List<SoHdr> getMappedSoHeaders() {
		LocalDate twoMonthsAgo = LocalDate.now().minusMonths(2);
		String userName = SecurityUtils.getCurrentUser().getUsername();

		// Check if user is a ClientUser
		Optional<ClientUsers> clientUser = clientUserRepository.findByUserName(userName);
		if (clientUser.isPresent()) {
			return newSoHdrRepo.findByPurchaseDateAfterAndDealerDirectCustomerOrderByRowIdDesc(twoMonthsAgo,
					clientUser.get().getCustomerId());
		}

//		// Check if user is a normal User (non-admin)
		Optional<Users> user = userRepository.findByUserName(userName);
		if (user.isPresent() && user.get().getRoleId() != 1) {
			return newSoHdrRepo.findByPurchaseDateAfterAndDealersUserIdOrderByRowIdDesc(twoMonthsAgo,
					user.get().getUserId());
		}

		// Admin or fallback: get all orders from last two months
		return newSoHdrRepo.findByPurchaseDateAfterOrderByRowIdDesc(twoMonthsAgo);
	}

	public List<SoHdr> searchMappedSoHeaders(SoHdr ord) {
		boolean flag = false;

		if (ord == null)
			return Collections.emptyList();

		List<Specification<SoHdr>> specs = new ArrayList<>();

		if (ord.getCustomer() != null && ord.getCustomer() > 0) {
			specs.add(NewSoHdrSpecs.customer(ord.getCustomer()));
		}
		if (ord.getDealerDirectCustomer() != null && ord.getDealerDirectCustomer() > 0) {
//			specs.add(CoHdrSpecification.dealerDirectCustomer(ord.getDealerDirectCustomer()));
			Long dealerId = ord.getDealerDirectCustomer();
			List<CustomerMaster> subEntities = customerRepository.findByDealerIdAndCustomerType(dealerId, "Sub Entity");
			List<Long> dealerAndSubIds = new ArrayList<>();
			dealerAndSubIds.add(dealerId);
			for (CustomerMaster sub : subEntities) {
				dealerAndSubIds.add(sub.getId());
			}
			specs.add(NewSoHdrSpecs.dealerDirectCustomerIn(dealerAndSubIds));
		}
		if (ord.getOrderStatusId() != null && ord.getOrderStatusId() >= 0) {
			flag = ord.getOrderStatusId() == 5;
			specs.add(NewSoHdrSpecs.orderStatusId(ord.getOrderStatusId()));
		}
		if (ord.getFromDate() != null) {
			specs.add(NewSoHdrSpecs.ordFromDate(ord.getFromDate()));
		}
		if (ord.getToDate() != null) {
			specs.add(NewSoHdrSpecs.ordTillDate(ord.getToDate()));
		}
		if (ord.getUnit() != null && !ord.getUnit().isEmpty()) {
			specs.add(NewSoHdrSpecs.unit(ord.getUnit()));
		}
		if (!flag) {
			specs.add(NewSoHdrSpecs.orderStatusNotEqual(5l));
		}

		Specification<SoHdr> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		List<SoHdr> res = newSoHdrRepo.findAll(combinedSpec);

		String userName = SecurityUtils.getCurrentUser().getUsername();
		Optional<ClientUsers> clientUserOpt = clientUserRepository.findByUserName(userName);
		if (clientUserOpt.isPresent()) {
			Long customerId = clientUserOpt.get().getCustomerId();
			return res.stream().filter(r -> Objects.equals(r.getDealerDirectCustomer(), customerId))
					.collect(Collectors.toList());
		}

		Optional<Users> userOpt = userRepository.findByUserName(userName);
		if (userOpt.isPresent()) {
			Users user = userOpt.get();
			if (user.getRoleId() != 1) { // Non-admin user

				// ? New logic: Use the correct mapping query (no cross-mix)
				List<SoHdr> allowedCoHdrs = newSoHdrRepo
						.findByPurchaseDateAfterAndDealers_UserIdOrderByRowIdDesc(user.getUserId());

				// Extract allowed order IDs
				Set<Long> allowedIds = allowedCoHdrs.stream().map(SoHdr::getRowId).collect(Collectors.toSet());

				// Filter search results based on allowed orders only
				return res.stream().filter(r -> allowedIds.contains(r.getRowId())).collect(Collectors.toList());
			}
		}

		return res;
	}

	public String getPlannedQtyByIndentNoAndItemCode(String itemCode, String indentNo, String unit) {
		if (unit != null && !unit.isEmpty() && unit.equalsIgnoreCase("PM 2")) {
			BigDecimal totalKgsForPlanned = importMARepo.findTotalByITEMCODEAndORDERNO(itemCode, indentNo);
			if (totalKgsForPlanned == null || totalKgsForPlanned.compareTo(BigDecimal.ZERO) == 0)
				return "";
			else
				return "Deckle Optmization Completed For This Order. Do you still want to cancel the line item";
		} else {
			BigDecimal totalKgsForPlanned = importMARepoPM4.findTotalByITEMCODEAndORDERNO(itemCode, indentNo);
			if (totalKgsForPlanned == null || totalKgsForPlanned.compareTo(BigDecimal.ZERO) == 0)
				return "";
			else
				return "Deckle Optmization Completed For This Order. Do you still want to cancel the line item";
		}
	}

//	// ------------------Report Analysis-------------------------------
//
//	public List<UnitWiseDetailsDTO> loadUnitForSheetDashboard(SheetDashBoardSearchDTO dto) {
//
//		LocalDate fromDate = dto.getFromDate();
//		LocalDate toDate = dto.getToDate();
//		if (fromDate != null && toDate == null) {
//			toDate = LocalDate.now();
//		}
//
//		List<UnitWiseDetailsDTO> unitWiseList = new ArrayList<>();
//
//		for (String unit : Arrays.asList("PM 2", "PM 4")) {
//
//			List<String> coOrderIds = coHdrRepo.getOrderByUnit(unit, fromDate, toDate);
//			List<String> orderNos = coOrderIds.isEmpty() ? new ArrayList<>() : soHdrRepo.getOrderByUnit(coOrderIds);
//
//			BigDecimal bookedData = coDetailRepo.findTotalBookedByUnitAndCustomer(unit, fromDate, toDate);
//			BigDecimal plannedData = BigDecimal.ZERO;
//			BigDecimal producedData = BigDecimal.ZERO;
//			BigDecimal convertedData = BigDecimal.ZERO;
//			BigDecimal finishedData = BigDecimal.ZERO;
//			BigDecimal dispatchedData = BigDecimal.ZERO;
//
//			if ("PM 2".equalsIgnoreCase(unit)) {
//				plannedData = importMARepo.getPlannedTotal(orderNos);
//				producedData = jumboRollEntryItemDetailsRepo.getProducedTotal(orderNos);
//				convertedData = fGProductionDetailsRepo.getConvertedTotal(orderNos);
//				finishedData = ordermonitoringReporttableRepo.getFinishedTotal(orderNos);
//				dispatchedData = fGDISPATCHDetailsRepo.getDispatchedTotal(orderNos);
//			} else if ("PM 4".equalsIgnoreCase(unit)) {
//				plannedData = importMARepoPM4.getPlannedTotal(orderNos);
//				producedData = jumboRollEntryItemDetailsRepoPM4.getProducedTotal(orderNos);
//				convertedData = fGProductionDetailsRepoPM4.getConvertedTotal(orderNos);
//				finishedData = ordermonitoringReporttableRepoPM4.getFinishedTotal(orderNos);
//				dispatchedData = fGDISPATCHDetailsRepoPM4.getDispatchedTotal(orderNos);
//			}
//
//			UnitWiseDetailsDTO summary = new UnitWiseDetailsDTO();
//			summary.setFromDate(fromDate);
//			summary.setToDate(toDate);
//			summary.setUnit(unit);
//			summary.setBookedQty(bookedData);
//			summary.setPlanned(plannedData);
//			summary.setProduced(producedData);
//			summary.setConverted(convertedData);
//			BigDecimal sumOfTotalConvertedAndFinished = convertedData.add(finishedData);
//			summary.setFinished(sumOfTotalConvertedAndFinished);
//			summary.setDispatched(dispatchedData);
//			unitWiseList.add(summary);
//		}
//
//		return unitWiseList;
//	}
//
//	public List<ProductDetailsDTO> loadSheetDashboard(LocalDate fromDate, LocalDate toDate, String unit) {
//
//		if (fromDate != null && toDate == null) {
//			toDate = LocalDate.now();
//		}
//		final LocalDate finalToDate = toDate;
//
//		// Fetch orders for customer + product
//		List<String> coOrderIds = coHdrRepo.getOrderUnitProductMapping(unit, fromDate, toDate);
//
//		List<Object[]> orderCustomerAndProductMapping1;
//		if (!coOrderIds.isEmpty()) {
//			orderCustomerAndProductMapping1 = soHdrRepo.getOrderCustomerAndProductMapping(coOrderIds);
//		} else {
//			orderCustomerAndProductMapping1 = new ArrayList<>();
//		}
//
//		Map<String, String> orderToProduct = new HashMap<>();
//		for (Object[] row : orderCustomerAndProductMapping1) {
//			String orderNo = (String) row[0];
//			String product = row[2] != null ? (String) row[2] : "N/A";
//			orderToProduct.put(orderNo, product);
//		}
//
//		List<String> orderNos = orderCustomerAndProductMapping1.stream().map(row -> (String) row[0])
//				.collect(Collectors.toList());
//
//		// Fetch quantities from all repos filtered by orderNos
//		List<Object[]> plannedData = new ArrayList<>();
//		List<Object[]> producedData = new ArrayList<>();
//		List<Object[]> convertedData = new ArrayList<>();
//		List<Object[]> finishedData = new ArrayList<>();
//		List<Object[]> dispatchedData = new ArrayList<>();
//
//		List<Object[]> bookedData = coDetailRepo.findTotalBookedByUnitAndProduct(unit, fromDate, toDate);
//
//		// Aggregate quantities per customer + product
//		Map<String, ProductDetailsDTO> summaryMap = new HashMap<>();
//
//		for (Object[] row : bookedData) {
//			String product = (String) row[0];
//			BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
//			if (product != null) {
//				summaryMap.putIfAbsent(product, new ProductDetailsDTO(product));
//				ProductDetailsDTO summary = summaryMap.get(product);
//				summary.setUnit(unit);
//				summary.setFromDate(fromDate);
//				summary.setToDate(finalToDate);
//				summary.setBookedQty(summary.getBookedQty().add(qty)); // ? Only bookedQty set
//			}
//		}
//
//		if ("PM 2".equalsIgnoreCase(unit)) {
//			plannedData.addAll(importMARepo.getPlanned(orderNos));
//			producedData.addAll(jumboRollEntryItemDetailsRepo.getProduced(orderNos));
//			convertedData.addAll(fGProductionDetailsRepo.getConverted(orderNos));
//			finishedData.addAll(ordermonitoringReporttableRepo.getFinished(orderNos));
//			dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatched(orderNos));
//		} else if ("PM 4".equalsIgnoreCase(unit)) {
//			plannedData.addAll(importMARepoPM4.getPlanned(orderNos));
//			producedData.addAll(jumboRollEntryItemDetailsRepoPM4.getProduced(orderNos));
//			convertedData.addAll(fGProductionDetailsRepoPM4.getConverted(orderNos));
//			finishedData.addAll(ordermonitoringReporttableRepoPM4.getFinished(orderNos));
//			dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatched(orderNos));
//		}
//		finishedData.addAll(convertedData);
//
//		BiConsumer<List<Object[]>, BiConsumer<ProductDetailsDTO, BigDecimal>> aggregateStage = (data, setter) -> {
//			for (Object[] row : data) {
//				String orderNo = (String) row[0];
//				BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
//				String product = orderToProduct.get(orderNo);
//				String key = product;
//				summaryMap.putIfAbsent(key, new ProductDetailsDTO(product));
//				ProductDetailsDTO summary = summaryMap.get(key);
//				summary.setUnit(unit);
//				summary.setFromDate(fromDate);
//				summary.setToDate(finalToDate);
//				setter.accept(summary, qty);
//			}
//		};
//
//		aggregateStage.accept(plannedData, (summary, qty) -> summary.setPlanned(summary.getPlanned().add(qty)));
//		aggregateStage.accept(producedData, (summary, qty) -> summary.setProduced(summary.getProduced().add(qty)));
//		aggregateStage.accept(convertedData, (summary, qty) -> summary.setConverted(summary.getConverted().add(qty)));
//		aggregateStage.accept(finishedData, (summary, qty) -> summary.setFinished(summary.getFinished().add(qty)));
//		aggregateStage.accept(dispatchedData,
//				(summary, qty) -> summary.setDispatched(summary.getDispatched().add(qty)));
//
//		return new ArrayList<>(summaryMap.values());
//	}
//
//	public List<GsmWiseDetailsDTO> loadGsmWise(LocalDate fromDate, LocalDate toDate, String unit, String product) {
//
//		if (fromDate != null && toDate == null) {
//			toDate = LocalDate.now();
//		}
//		final LocalDate finalToDate = toDate;
//
//		List<String> coOrderIds = coHdrRepo.getOrderUnitProductGsmMapping(unit, fromDate, toDate, product);
//
//		List<Object[]> orderCustomerAndProductMapping1;
//		if (!coOrderIds.isEmpty()) {
//			orderCustomerAndProductMapping1 = soHdrRepo.getOrderCustomerAndProductAndGsmMapping(coOrderIds);
//		} else {
//			orderCustomerAndProductMapping1 = new ArrayList<>();
//		}
//
//		Map<String, BigDecimal> orderToGsm = new HashMap<>();
//		for (Object[] row : orderCustomerAndProductMapping1) {
//			String orderNo = (String) row[0];
//			BigDecimal gsm = (row[3] instanceof BigDecimal) ? (BigDecimal) row[3]
//					: (row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO);
//			orderToGsm.put(orderNo, gsm);
//		}
//
//		List<String> orderNos = orderCustomerAndProductMapping1.stream().map(row -> (String) row[0])
//				.collect(Collectors.toList());
//
//		List<Object[]> plannedData = new ArrayList<>();
//		List<Object[]> producedData = new ArrayList<>();
//		List<Object[]> convertedData = new ArrayList<>();
//		List<Object[]> finishedData = new ArrayList<>();
//		List<Object[]> dispatchedData = new ArrayList<>();
//
//		List<Object[]> bookedData = coDetailRepo.findTotalBookedByUnitAndProductAndGsm(unit, fromDate, toDate, product);
//
//		Map<BigDecimal, GsmWiseDetailsDTO> summaryMap = new HashMap<>();
//
//		for (Object[] row : bookedData) {
//			BigDecimal gsm = (row[0] instanceof BigDecimal) ? (BigDecimal) row[0]
//					: (row[0] != null ? new BigDecimal(row[0].toString()) : BigDecimal.ZERO);
//			BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
//			summaryMap.putIfAbsent(gsm, new GsmWiseDetailsDTO(gsm));
//			GsmWiseDetailsDTO summary = summaryMap.get(gsm);
//			summary.setUnit(unit);
//			summary.setProduct(product);
//			summary.setFromDate(fromDate);
//			summary.setToDate(finalToDate);
//			summary.setBookedQty(summary.getBookedQty().add(qty));
//		}
//
//		if ("PM 2".equalsIgnoreCase(unit)) {
//			plannedData.addAll(importMARepo.getPlanned(orderNos));
//			producedData.addAll(jumboRollEntryItemDetailsRepo.getProduced(orderNos));
//			convertedData.addAll(fGProductionDetailsRepo.getConverted(orderNos));
//			finishedData.addAll(ordermonitoringReporttableRepo.getFinished(orderNos));
//			dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatched(orderNos));
//		} else if ("PM 4".equalsIgnoreCase(unit)) {
//			plannedData.addAll(importMARepoPM4.getPlanned(orderNos));
//			producedData.addAll(jumboRollEntryItemDetailsRepoPM4.getProduced(orderNos));
//			convertedData.addAll(fGProductionDetailsRepoPM4.getConverted(orderNos));
//			finishedData.addAll(ordermonitoringReporttableRepoPM4.getFinished(orderNos));
//			dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatched(orderNos));
//		}
//		finishedData.addAll(convertedData);
//
//		BiConsumer<List<Object[]>, BiConsumer<GsmWiseDetailsDTO, BigDecimal>> aggregateStage = (data, setter) -> {
//			for (Object[] row : data) {
//				String orderNo = (String) row[0];
//				BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
//				BigDecimal gsm = orderToGsm.get(orderNo);
//				summaryMap.putIfAbsent(gsm, new GsmWiseDetailsDTO(gsm));
//				GsmWiseDetailsDTO summary = summaryMap.get(gsm);
//				summary.setUnit(unit);
//				summary.setProduct(product);
//				summary.setFromDate(fromDate);
//				summary.setToDate(finalToDate);
//				setter.accept(summary, qty);
//			}
//		};
//
//		aggregateStage.accept(plannedData, (summary, qty) -> summary.setPlanned(summary.getPlanned().add(qty)));
//		aggregateStage.accept(producedData, (summary, qty) -> summary.setProduced(summary.getProduced().add(qty)));
//		aggregateStage.accept(convertedData, (summary, qty) -> summary.setConverted(summary.getConverted().add(qty)));
//		aggregateStage.accept(finishedData, (summary, qty) -> summary.setFinished(summary.getFinished().add(qty)));
//		aggregateStage.accept(dispatchedData,
//				(summary, qty) -> summary.setDispatched(summary.getDispatched().add(qty)));
//
//		return new ArrayList<>(summaryMap.values());
//	}
//
//	public List<SizeWiseDetailsDTO> loadSizeWise(LocalDate fromDate, LocalDate toDate, String unit, String product,
//			BigDecimal gsm) {
//
//		if (fromDate != null && toDate == null) {
//			toDate = LocalDate.now();
//		}
//
//		List<String> coOrderIds = coHdrRepo.getOrderUnitProductGsmSizeMapping(unit, fromDate, toDate, product, gsm);
//
//		List<Object[]> orderCustomerAndProductMapping1;
//		if (!coOrderIds.isEmpty()) {
//			orderCustomerAndProductMapping1 = soHdrRepo.getOrderCustomerAndProductAndGsmAndSizeMapping(coOrderIds);
//		} else {
//			orderCustomerAndProductMapping1 = new ArrayList<>();
//		}
//
//		Map<String, String> orderToSize = new HashMap<>();
//		for (Object[] row : orderCustomerAndProductMapping1) {
//			String orderNo = (String) row[0];
//			BigDecimal sizeA = (row[4] instanceof BigDecimal) ? (BigDecimal) row[4]
//					: (row[4] != null ? new BigDecimal(row[4].toString()) : BigDecimal.ZERO);
//			BigDecimal sizeB = (row[5] instanceof BigDecimal) ? (BigDecimal) row[5]
//					: (row[5] != null ? new BigDecimal(row[5].toString()) : BigDecimal.ZERO);
//			String key = sizeA + "-" + sizeB;
//			orderToSize.put(orderNo, key);
//		}
//
//		List<String> orderNos = orderCustomerAndProductMapping1.stream().map(row -> (String) row[0])
//				.collect(Collectors.toList());
//
//		List<Object[]> plannedData = new ArrayList<>();
//		List<Object[]> producedData = new ArrayList<>();
//		List<Object[]> convertedData = new ArrayList<>();
//		List<Object[]> finishedData = new ArrayList<>();
//		List<Object[]> dispatchedData = new ArrayList<>();
//
//		List<Object[]> bookedData = coDetailRepo.findTotalBookedByUnitAndProductAndGsmAndSize(unit, fromDate, toDate,
//				product, gsm);
//
//		Map<String, SizeWiseDetailsDTO> summaryMap = new HashMap<>();
//
//		for (Object[] row : bookedData) {
//			BigDecimal qty = row[2] == null ? BigDecimal.ZERO : new BigDecimal(row[2].toString());
//			BigDecimal sizeA = (row[0] instanceof BigDecimal) ? (BigDecimal) row[0]
//					: (row[0] != null ? new BigDecimal(row[0].toString()) : BigDecimal.ZERO);
//			BigDecimal sizeB = (row[1] instanceof BigDecimal) ? (BigDecimal) row[1]
//					: (row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO);
//			String key = sizeA + "-" + sizeB;
//			summaryMap.putIfAbsent(key, new SizeWiseDetailsDTO(sizeA, sizeB));
//			SizeWiseDetailsDTO summary = summaryMap.get(key);
//			summary.setUnit(unit);
//			summary.setProduct(product);
//			summary.setBookedQty(summary.getBookedQty().add(qty));
//		}
//
//		if ("PM 2".equalsIgnoreCase(unit)) {
//			plannedData.addAll(importMARepo.getPlanned(orderNos));
//			producedData.addAll(jumboRollEntryItemDetailsRepo.getProduced(orderNos));
//			convertedData.addAll(fGProductionDetailsRepo.getConverted(orderNos));
//			finishedData.addAll(ordermonitoringReporttableRepo.getFinished(orderNos));
//			dispatchedData.addAll(fGDISPATCHDetailsRepo.getDispatched(orderNos));
//		} else if ("PM 4".equalsIgnoreCase(unit)) {
//			plannedData.addAll(importMARepoPM4.getPlanned(orderNos));
//			producedData.addAll(jumboRollEntryItemDetailsRepoPM4.getProduced(orderNos));
//			convertedData.addAll(fGProductionDetailsRepoPM4.getConverted(orderNos));
//			finishedData.addAll(ordermonitoringReporttableRepoPM4.getFinished(orderNos));
//			dispatchedData.addAll(fGDISPATCHDetailsRepoPM4.getDispatched(orderNos));
//		}
//		finishedData.addAll(convertedData);
//
//		BiConsumer<List<Object[]>, BiConsumer<SizeWiseDetailsDTO, BigDecimal>> aggregateStage = (data, setter) -> {
//			for (Object[] row : data) {
//				String orderNo = (String) row[0];
//				BigDecimal qty = row[1] == null ? BigDecimal.ZERO : new BigDecimal(row[1].toString());
//				String key = orderToSize.get(orderNo);
//				String[] parts = orderToSize.get(orderNo).split("-");
//				BigDecimal sizeA = new BigDecimal(parts[0]);
//				BigDecimal sizeB = new BigDecimal(parts[1]);
//				summaryMap.putIfAbsent(key, new SizeWiseDetailsDTO(sizeA, sizeB));
//				SizeWiseDetailsDTO summary = summaryMap.get(key);
//				summary.setUnit(unit);
//				summary.setProduct(product);
//				setter.accept(summary, qty);
//			}
//		};
//
//		aggregateStage.accept(plannedData, (summary, qty) -> summary.setPlanned(summary.getPlanned().add(qty)));
//		aggregateStage.accept(producedData, (summary, qty) -> summary.setProduced(summary.getProduced().add(qty)));
//		aggregateStage.accept(convertedData, (summary, qty) -> summary.setConverted(summary.getConverted().add(qty)));
//		aggregateStage.accept(finishedData, (summary, qty) -> summary.setFinished(summary.getFinished().add(qty)));
//		aggregateStage.accept(dispatchedData,
//				(summary, qty) -> summary.setDispatched(summary.getDispatched().add(qty)));
//
//		return new ArrayList<>(summaryMap.values());
//	}

}
