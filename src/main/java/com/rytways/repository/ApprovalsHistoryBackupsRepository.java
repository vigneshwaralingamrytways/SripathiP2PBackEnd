package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ApprovalsHistoryBackups;

@Repository
public interface ApprovalsHistoryBackupsRepository extends JpaRepository<ApprovalsHistoryBackups, Long> {

}