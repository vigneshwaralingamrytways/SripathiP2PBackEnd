package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.ContainerDetails;

@Repository
public interface ContainerDetailRepo extends JpaRepository<ContainerDetails, Long>{

	@Query("SELECT cd FROM ContainerDetails cd JOIN FETCH cd.exportInvoiceDetail eid WHERE eid.exportInvoiceDetailId IN :ids")
	List<ContainerDetails> findContainerDetailsWithExportInvoiceDetail(@Param("ids") List<Long> ids);
}
