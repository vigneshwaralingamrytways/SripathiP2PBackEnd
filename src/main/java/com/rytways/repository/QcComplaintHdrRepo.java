package com.rytways.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.QcComplaintHdr;

@Repository
public interface QcComplaintHdrRepo
		extends JpaRepository<QcComplaintHdr, Long>, JpaSpecificationExecutor<QcComplaintHdr> {
 

//	@Query("SELECT DISTINCT c " + "FROM QcComplaintHdr c " + "JOIN ComplaintWorkFlowDetail wf "
//			+ "  ON wf.productCategoryId = c.invoiceHdr.productCategoryId " + "JOIN UserProductCategoryMapping upcm "
//			+ "  ON upcm.productCategoryId = c.invoiceHdr.productCategoryId " + "WHERE wf.active = true "
//			+ "  AND (:departmentId IS NULL OR c.departmentId = :departmentId)"
//			+ "  AND CONCAT(',', :unit, ',') LIKE CONCAT('%,', c.invoiceHdr.unit, ',%') "
//			+ "  AND c.complaintStatusId = wf.showStatusId "
//			+ "  AND CONCAT(',', wf.departmentId, ',') LIKE CONCAT('%,', :departmentId, ',%') "
//			+ "  AND CONCAT(',', upcm.userId, ',') LIKE CONCAT('%,', :userId, ',%') " + "  AND ( "
//			+ "       (wf.workFlowType = 'USER_WISE' AND CONCAT(',', wf.userId, ',') LIKE CONCAT('%,', :userId, ',%')) "
//			+ "    OR (wf.workFlowType = 'ROLE_WISE' AND CONCAT(',', wf.roleId, ',') LIKE CONCAT('%,', :roleId, ',%')) "
//			+ "  )")
//	List<QcComplaintHdr> findAllowedComplaints(@Param("departmentId") String departmentId,
//			@Param("userId") String userId, @Param("roleId") String roleId, @Param("unit") String unit);

	//20 chnaged 5
//	@Query("SELECT DISTINCT c " + "FROM QcComplaintHdr c " + "JOIN ComplaintWorkFlowDetail wf "
//			+ "  ON wf.productCategoryId = c.invoiceHdr.productCategoryId " + "WHERE wf.active = true "
//			+ "  AND (c.complaintStatusId != 5 OR (c.departmentId IS NULL OR c.departmentId = :departmentId))"
//			+ "  AND CONCAT(',', :unit, ',') LIKE CONCAT('%,', c.invoiceHdr.unit, ',%') "
//			+ "  AND c.complaintStatusId = wf.showStatusId "
////			+ "  AND CONCAT(',', wf.departmentId, ',') LIKE CONCAT('%,', :departmentId, ',%') " 
//			+ "  AND ( "
//			+ "       (wf.workFlowType = 'USER_WISE' AND CONCAT(',', wf.userId, ',') LIKE CONCAT('%,', :userId, ',%')) "
//			+ "    OR (wf.workFlowType = 'ROLE_WISE' AND CONCAT(',', wf.roleId, ',') LIKE CONCAT('%,', :roleId, ',%')) "
//			+ "  )")
//	List<QcComplaintHdr> findAllowedComplaints(@Param("departmentId") String departmentId,
//			@Param("userId") String userId, @Param("roleId") String roleId, @Param("unit") String unit);

	@Query("SELECT DISTINCT c " + "FROM QcComplaintHdr c " + "JOIN ComplaintWorkFlowDetail wf "
//			+ "  ON wf.productCategoryId = c.invoiceHdr.productCategoryId " +
			+ "  ON wf.showStatusId = c.complaintStatusId " +
			
			" WHERE wf.active = true "
//			+ "  AND (c.complaintStatusId != 5 OR (c.departmentId IS NULL OR c.departmentId = :departmentId))"
			+ "  AND CONCAT(',', :unit, ',') LIKE CONCAT('%,', c.invoiceHdr.unit, ',%') "
//			+ "  AND c.complaintStatusId = wf.showStatusId "
//			+ "  AND CONCAT(',', wf.departmentId, ',') LIKE CONCAT('%,', :departmentId, ',%') " 
			+ "  AND (    "
			+ "       (wf.workFlowType = 'USER_WISE' AND CONCAT(',', wf.userId, ',') LIKE CONCAT('%,', :userId, ',%')) "
			+ "    OR (wf.workFlowType = 'ROLE_WISE' AND CONCAT(',', wf.roleId, ',') LIKE CONCAT('%,', :roleId, ',%')) "
			+ "  )")
	List<QcComplaintHdr> findAllowedComplaints( 
			@Param("userId") String userId, @Param("roleId") String roleId, @Param("unit") String unit);

	
	
	List<QcComplaintHdr> findByInvoiceHdr_DealerDirectCustomer(Long customerId);

	@Query("SELECT h FROM QcComplaintHdr h " + "WHERE h.complaintStatusId NOT IN :excludedStatuses")
	List<QcComplaintHdr> findActiveComplaints(@Param("excludedStatuses") List<Long> excludedStatuses);

	@Query("SELECT q FROM QcComplaintHdr q " + "WHERE q.invoiceHdr.dealerDirectCustomer IN :customerIds "
			+ "AND q.invoiceHdr.unit IN :units " + "AND q.complaintStatusId IN :complaintStatusId")
	List<QcComplaintHdr> findMarketingComplaints(@Param("customerIds") Set<Long> customerIds,
			@Param("units") Set<String> units, @Param("complaintStatusId") Set<Long> complaintStatusId);

	List<QcComplaintHdr> findByInvoiceHdr_UnitIn(List<String> units);

	List<QcComplaintHdr> findByComplaintStatusIdIn(List<Long> complaintStatusIds);

	List<QcComplaintHdr> findByCreatedBy(int i);

}
