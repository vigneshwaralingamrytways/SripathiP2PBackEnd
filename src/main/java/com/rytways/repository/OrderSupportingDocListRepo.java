package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.OrderSupportingDocList;

@Repository
public interface OrderSupportingDocListRepo
		extends JpaRepository<OrderSupportingDocList, Long>, JpaSpecificationExecutor<OrderSupportingDocList> {

	@Query(value = "SELECT " +
            "k.id AS orderDocId, " +
            "k.document_name AS documentName, " +
            "k.sub_type AS subType, " +
            "d.id AS uploadedDocumentId, " +
            "d.generated_file_name AS generatedFileName, " +
            "d.file_path AS filePath, " +
            "d.mime_type AS mimeType, " +
            "d.created_at AS uploadedOn " +
            "FROM order_supporting_doc_list k " +
            "LEFT JOIN review_order_doc_list d " +
            "  ON d.order_doc_id = k.id " +
            " AND d.customer_id = :customerId " +
            " AND d.order_type = :orderType " +
            "WHERE k.order_type = :orderType",
            nativeQuery = true)
    List<Object[]> findChecklistWithUploads(@Param("orderType") String orderType,
                                            @Param("customerId") Long customerId);

}
