package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.KycDocumentList;

@Repository
public interface KycDocumentListRepo extends JpaRepository<KycDocumentList, Long>,JpaSpecificationExecutor<KycDocumentList>{


	@Query(value = "SELECT " +
            "k.id AS kycDocId, " +
            "k.file_name AS fileName, " +
            "d.id AS uploadedDocumentId, " +
            "d.generated_file_name AS generatedFileName, " +
            "d.file_path AS filePath, " +
            "d.mime_type AS mimeType, " +
            "d.created_at AS uploadedOn, " +
            "k.is_mandatory AS isMandatory " +
            "FROM kyc_document_list k " +
            "LEFT JOIN document_table_for_kyc d " +
            "  ON d.kyc_doc_id = k.id " +
            " AND d.customer_id = :customerId ",
            nativeQuery = true)
    List<Object[]> findChecklistWithUploads(@Param("customerId") Long customerId);

	List<KycDocumentList> findByIsMandatory(String string);

}
