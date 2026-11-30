package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.SoHdr;
 

@Repository
public interface SoHdrNewRepo extends JpaRepository<SoHdr, Long>, JpaSpecificationExecutor<SoHdr> {
	List<SoHdr> findByCoHdrId(Long coHdrId);
}
