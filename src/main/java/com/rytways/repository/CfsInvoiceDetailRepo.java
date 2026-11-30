package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CfsInvoiceDetail;

@Repository
public interface CfsInvoiceDetailRepo extends JpaRepository<CfsInvoiceDetail, Long>{

	List<CfsInvoiceDetail> findByCfsInvoiceHdrId(Long cfsInvoiceHdrId);

}
