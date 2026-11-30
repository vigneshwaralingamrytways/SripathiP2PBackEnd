package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForDispatch;

@Repository
public interface SequenceNoForDispatchRepo extends JpaRepository<SequenceNoForDispatch, Long> {

    Optional<SequenceNoForDispatch> findByFinancialYear(String financialYear);
}