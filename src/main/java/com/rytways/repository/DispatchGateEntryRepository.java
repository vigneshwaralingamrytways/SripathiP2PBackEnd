package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DispatchGateEntry;

@Repository
public interface DispatchGateEntryRepository
        extends JpaRepository<DispatchGateEntry, Long> {

	Optional<DispatchGateEntry> findByVehicleBookingHdrId(Long vehicleBookingId);

	Optional<DispatchGateEntry> findTopByVehicleNumberOrderByDispatchGateEntryIdDesc(String trim);

}