package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rytways.model.SequenceNoForVehicleBooking;

public interface SequenceNoForVehicleBookingRepo  extends JpaRepository<SequenceNoForVehicleBooking, Long>{

	Optional<SequenceNoForVehicleBooking> findByFinancialYear(String yearStr);

}
