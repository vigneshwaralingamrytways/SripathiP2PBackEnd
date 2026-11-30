package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ConversionPoint;

@Repository
public interface ConversionPointRepo extends JpaRepository<ConversionPoint, Long>{

}
