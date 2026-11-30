package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.QcComplaintStatusMaster;

@Repository
public interface QCComplaintStatusRepo extends JpaRepository<QcComplaintStatusMaster, Long> {
//	@Query("SELECT s.id FROM QcComplaintStatusMaster s WHERE CONCAT(',', s.roles, ',') LIKE CONCAT('%,', :roleId, ',%')")
//    List<Long> findStatusIdsByRoleId(@Param("roleId") int roleId);
	@Query(value = "SELECT id FROM qc_complaint_status_master WHERE FIND_IN_SET(:roleId, roles) > 0", nativeQuery = true)
	List<Long> findStatusIdsByRoleId(@Param("roleId") int roleId);
//	@Query(value = "SELECT id FROM qc_complaint_status_master WHERE FIND_IN_SET(:userIds, userIds) > 0", nativeQuery = true)
//	List<Long> findStatusIdsByUserId(@Param("userIds") int userIds);
	
	@Query(value = "SELECT id FROM qc_complaint_status_master WHERE FIND_IN_SET(:userId, user_ids) > 0", nativeQuery = true)
	List<Long> findStatusIdsByUserId(@Param("userId") int userId);
}
