package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ReviewOrderDocList;

@Repository
public interface ReviewOrderDocListRepo extends JpaRepository<ReviewOrderDocList, Long>{

	Optional<ReviewOrderDocList> findByOrderDocIdAndCustomerId(Long orderDocId, Long customerId);

}
