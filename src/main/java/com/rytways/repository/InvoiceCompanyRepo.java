package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.Categories.ActiveStatus;
import com.rytways.model.InvoiceCompanyMaster;

@Repository
public interface InvoiceCompanyRepo extends JpaRepository<InvoiceCompanyMaster, Integer> {

	List<InvoiceCompanyMaster> findByStatus(ActiveStatus yes);

}
