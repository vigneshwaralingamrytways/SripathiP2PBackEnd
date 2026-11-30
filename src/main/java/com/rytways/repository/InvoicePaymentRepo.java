package com.rytways.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoicePayment;

@Repository
public interface InvoicePaymentRepo extends JpaRepository<InvoicePayment, Long> {

	BigDecimal getTotalPaidAmountByInvoiceId(Long invoiceId);

}
