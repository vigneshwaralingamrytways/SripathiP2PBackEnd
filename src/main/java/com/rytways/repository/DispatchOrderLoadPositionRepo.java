package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DispatchOrderLoadPosition;

@Repository
public interface DispatchOrderLoadPositionRepo extends JpaRepository<DispatchOrderLoadPosition, Long> {

	List<DispatchOrderLoadPosition> findByDispatchOrderDetailsId(Long dispatchOrderDetailsId);
}