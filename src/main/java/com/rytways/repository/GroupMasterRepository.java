package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.GroupMaster;


@Repository
public interface GroupMasterRepository extends JpaRepository<GroupMaster, Long>, JpaSpecificationExecutor<GroupMaster> {

	List<GroupMaster> findByActive(boolean b);

    List<GroupMaster> findByGroupNameIgnoreCase(String groupName);


}