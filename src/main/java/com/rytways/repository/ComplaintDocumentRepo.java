package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.QcComplaintDocument;

@Repository
public interface ComplaintDocumentRepo extends JpaRepository<QcComplaintDocument, Long>{

	Optional<List<QcComplaintDocument>> findByComplaintEntryIdAndEntryTypeOrderByUpdatedOn(Long complaintEntryId,
			String entryType);

}
