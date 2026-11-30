package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProductGroupMoveLog;

@Repository
public interface ProductGroupMoveLogRepo extends JpaRepository<ProductGroupMoveLog, Long> {

    List<ProductGroupMoveLog> findByProductIdOrderByMovedAtDesc(Long productId);

    List<ProductGroupMoveLog> findBySourceGroupIdOrDestinationGroupIdOrderByMovedAtDesc(
            Long sourceGroupId, Long destinationGroupId);
}