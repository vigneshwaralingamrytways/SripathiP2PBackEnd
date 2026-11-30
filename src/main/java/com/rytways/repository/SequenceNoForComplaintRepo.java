package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForComplaint;

@Repository
public interface SequenceNoForComplaintRepo extends JpaRepository<SequenceNoForComplaint, String>{

	Optional<SequenceNoForComplaint> findByFinancialYear(String yearStr);

}
