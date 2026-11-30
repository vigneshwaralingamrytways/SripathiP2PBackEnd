package com.rytways.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.GsmPriceGroupMaster;

@Repository
public interface GsmPriceGroupMasterRepo extends JpaRepository<GsmPriceGroupMaster, Long>{

	GsmPriceGroupMaster findByGroupName(String gsmGroupName);

	List<GsmPriceGroupMaster> findByGroupNameIn(Set<String> groupNames);

	@Query("SELECT g.gsmRange FROM GsmPriceGroupMaster g WHERE g.groupId = :groupId")
	List<String> findGsmRangesByGroupId(Long groupId);

}
