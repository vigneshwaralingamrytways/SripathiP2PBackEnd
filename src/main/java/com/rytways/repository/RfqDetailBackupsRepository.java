package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.RfqDetailBackups;
import com.rytways.model.RfqHdrBackups;

@Repository
public interface RfqDetailBackupsRepository extends JpaRepository<RfqDetailBackups,Long>{
	@Query(value = "SELECT MAX(version) FROM rfq_detail_backups WHERE rfq_hdr_id = :rfqHdrId", nativeQuery = true)
	Long findVersionByRfqHdrId(@Param("rfqHdrId") Long rfqHdrId);

	@Query(value = "SELECT * FROM rfq_detail_backups " + "WHERE rfq_hdr_id = :rfqHdrId "
			+ "ORDER BY version DESC LIMIT 1", nativeQuery = true)
	Optional<RfqDetailBackups> findLatestBackupsByRfqHdrId(@Param("rfqHdrId") Long rfqHdrId);

	Optional<List<RfqDetailBackups>> findByRfqHdrId(Long rfqHdrId);
}
