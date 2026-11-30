package com.rytways.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceDiscount;

@Repository
public interface InvoiceDiscountRepo extends JpaRepository<InvoiceDiscount, Long>{

	List<InvoiceDiscount> findByInvoiceItemIdIn(List<Long> invoiceIds);

	void deleteByInvoiceItemId(Long invoiceItemId);

	List<InvoiceDiscount> findByInvoiceItemId(Long oldItemId);

	void deleteByInvoiceItemIdIn(Set<Long> deletedItemIds);

}
