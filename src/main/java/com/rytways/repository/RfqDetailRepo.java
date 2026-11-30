package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.RfqDetail;

@Repository
public interface RfqDetailRepo extends JpaRepository<RfqDetail, Long>, JpaSpecificationExecutor<RfqDetail> {

	List<RfqDetail> findByRfqHdrId(Long rfqHdrId);
	
	@Modifying
	@Transactional
	@Query(value = "delete from rfq_detail where rfq_hdr_id = :rfqHdrId", nativeQuery = true)
	void deleteByRfqHdrId(@Param("rfqHdrId") Long rfqHdrId);

}
