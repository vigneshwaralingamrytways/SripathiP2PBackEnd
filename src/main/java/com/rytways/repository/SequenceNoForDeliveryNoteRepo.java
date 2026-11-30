package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForDeliveryNote;

@Repository
public interface SequenceNoForDeliveryNoteRepo extends JpaRepository<SequenceNoForDeliveryNote, String>{

	Optional<SequenceNoForDeliveryNote> findByFinancialYearAndUnit(String yearStr, String unit);

}
