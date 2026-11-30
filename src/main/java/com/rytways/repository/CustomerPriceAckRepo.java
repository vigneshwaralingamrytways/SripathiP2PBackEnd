package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CustomerPriceAck;

@Repository
public interface CustomerPriceAckRepo extends JpaRepository<CustomerPriceAck, Long>{

	Optional<CustomerPriceAck> findByCustomerIdAndPriceId(Long id, long priceId);

	long countByCustomerIdAndPriceIdIn(Long customerId, List<Long> regionPrices);

}
