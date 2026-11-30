package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceMenu;

@Repository
public interface InvoiceMenuRepo extends JpaRepository<InvoiceMenu, Long> {

	@Query("SELECT i FROM InvoiceMenu i WHERE " + "(:type = 'rfq' AND i.showRfq = 'Yes') OR "
			+ "(:type = 'proforma' AND i.showProforma = 'Yes') OR "
			+ "(:type = 'export' AND i.showExportInvoice = 'Yes') " + "ORDER BY i.orderNumber")
	List<InvoiceMenu> findByType(@Param("type") String type);

	InvoiceMenu findByMenuVariable(String key);
}
