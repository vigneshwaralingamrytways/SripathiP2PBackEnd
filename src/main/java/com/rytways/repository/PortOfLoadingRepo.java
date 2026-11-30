package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PortOfLoading;

@Repository
public interface PortOfLoadingRepo extends JpaRepository<PortOfLoading, Long>,JpaSpecificationExecutor<PortOfLoading>{

}
