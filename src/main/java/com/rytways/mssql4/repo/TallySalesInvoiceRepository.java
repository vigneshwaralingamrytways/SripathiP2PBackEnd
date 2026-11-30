package com.rytways.mssql4.repo;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.mssql4.model.TallySalesInvoiceEntity;

@Repository
public interface TallySalesInvoiceRepository extends JpaRepository<TallySalesInvoiceEntity, Long> {
}