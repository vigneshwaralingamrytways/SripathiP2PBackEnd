package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ScanBundles;

@Repository
public interface ScanBundlesRepository extends JpaRepository<ScanBundles, Long> {

	List<ScanBundles> findByDispatchOrderHdrId(Long dispatchOrderHdrId);

	List<ScanBundles> findByDispatchNo(String dispatchNo);

	Optional<ScanBundles> findByBundleNo(String bundleNo);

	List<ScanBundles> findByDispatchOrderDetailsId(Long dispatchOrderDetailsId);
}