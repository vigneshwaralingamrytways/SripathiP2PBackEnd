package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceDocuments;

@Repository
public interface InvoiceDocumentsRepo extends JpaRepository<InvoiceDocuments, Long> {

	List<InvoiceDocuments> findByDocumentTypeAndEntryId(String documentType, Long entryId);

}
