package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.RfqHdrBackups;

@Repository
public interface RfqHdrBackupsRepository extends JpaRepository<RfqHdrBackups, Long> {
	@Query(value = "SELECT MAX(version) FROM rfq_hdr_backups WHERE rfq_hdr_id = :rfqHdrId", nativeQuery = true)
	Long findVersionByRfqHdrId(@Param("rfqHdrId") Long rfqHdrId);
	
	@Query(value = "SELECT * FROM rfq_hdr_backups WHERE rfq_hdr_id = :rfqHdrId AND version=:version", nativeQuery = true)
	Optional<RfqHdrBackups> findRfqHdrBackUpsByRfqHdrIdAndVersion(@Param("rfqHdrId") Long rfqHdrId,@Param("version") Long version);  

	@Query(value = "SELECT * FROM rfq_hdr_backups " + "WHERE rfq_hdr_id = :rfqHdrId "
			+ "ORDER BY version DESC LIMIT 1", nativeQuery = true)
	Optional<RfqHdrBackups> findLatestBackupsByRfqHdrId(@Param("rfqHdrId") Long rfqHdrId);

	Optional<List<RfqHdrBackups>> findByRfqHdrId(Long rfqHdrId);

}
