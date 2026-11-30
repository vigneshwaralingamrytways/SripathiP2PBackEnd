package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForRfq;

@Repository
public interface SequenceNoForRfqRepo extends JpaRepository<SequenceNoForRfq, Long>{

	Optional<SequenceNoForRfq> findByYear(Long year);

}
