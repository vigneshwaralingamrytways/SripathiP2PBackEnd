package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.rytways.model.DispatchOrderDetails;
import com.rytways.model.DispatchOrderHdr;

@Repository
public interface DispatchOrderDetailsRepo
		extends JpaRepository<DispatchOrderDetails, Long>, JpaSpecificationExecutor<DispatchOrderDetails> {
	Optional<DispatchOrderDetails> findByCoDetailsId(Long coDetilsId);

	List<DispatchOrderDetails> findByDispatchOrderHdrId(Long dispatchOrderHdrId);

}