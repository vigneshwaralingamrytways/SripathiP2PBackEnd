package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rytways.model.ApprovalsHistoryBackups;

public interface ApprovalsHistoryBackupsRepo  extends JpaRepository<ApprovalsHistoryBackups, Long>{

	 

	List<ApprovalsHistoryBackups> findByOriginalApprovalHistoryId(int originalApprovalHistoryId);

}
