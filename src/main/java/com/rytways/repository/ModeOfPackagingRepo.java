package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ModeOfPackaging;

@Repository
public interface ModeOfPackagingRepo extends JpaRepository<ModeOfPackaging, Long>{

}
