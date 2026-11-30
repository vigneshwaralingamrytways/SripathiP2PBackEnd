package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rytways.model.DocumentTableForKyc;

public interface DocumentTableForKycRepo extends JpaRepository<DocumentTableForKyc, Long> {
	
    Optional<DocumentTableForKyc> findByIdAndCustomerId(Long id, Long customerId);

	Optional<DocumentTableForKyc> findByKycDocIdAndCustomerId(Long kycDocId, Long customerId);

	List<DocumentTableForKyc> findByCustomerId(Long customerId);

//	 @Query("SELECT d.customerId, k.fileName " +
//           "FROM DocumentTableForKyc d JOIN KycDocumentList k ON d.kycDocId = k.id " +
//           "WHERE d.customerId IN :customerIds " +
//           "AND k.fileName IN ('PAN', 'GST')")
//    List<Object[]> findRequiredDocsForAll(@Param("customerIds") List<Long> customerIds);
}