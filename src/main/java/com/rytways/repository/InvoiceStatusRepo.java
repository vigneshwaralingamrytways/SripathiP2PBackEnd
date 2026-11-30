package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceStatusMaster;

@Repository
public interface InvoiceStatusRepo extends JpaRepository<InvoiceStatusMaster, Long>{

}
