package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DoHdr;

@Repository
public interface DoHdrRepo extends JpaRepository<DoHdr, Long> {
	List<DoHdr> findByDispatchOrderHdrId(Long dispatchOrderHdrId);

	boolean existsByDispatchOrderHdrId(Long dispatchOrderHdrId);
//	 List<DoHdr> findByDispatchOrderHdrId(Long dispatchOrderHdrId);
    List<DoHdr> findAllByOrderByDoHdrIdDesc();
}