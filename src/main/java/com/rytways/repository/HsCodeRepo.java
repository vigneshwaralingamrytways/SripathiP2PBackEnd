package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.HsCode;

@Repository
public interface HsCodeRepo extends JpaRepository<HsCode,Long>{

}
