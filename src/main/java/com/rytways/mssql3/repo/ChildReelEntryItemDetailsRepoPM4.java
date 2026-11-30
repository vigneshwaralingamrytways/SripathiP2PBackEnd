package com.rytways.mssql3.repo;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.mssql3.model.ChildReelEntryItemDetails;

@Repository
public interface ChildReelEntryItemDetailsRepoPM4 extends JpaRepository<ChildReelEntryItemDetails, Integer> {

	@Query("SELECT COALESCE(SUM(j.ReelWeight),0) FROM ChildReelEntryItemDetails j WHERE j.ItemCode= :itemCode AND j.ORDERNO = :orderNo")
	BigDecimal findTotalByITEMCODEAndORDERNO(@Param("itemCode") String itemCode, @Param("orderNo") String orderNo);

	@Query(value = "SELECT ItemCode,ORDERNO,COALESCE(SUM(CAST(ReelWeight AS DECIMAL(10,2))), 0) "
			+ "FROM Production.ChildReelEntryItemDetails "
			+ " WHERE LOTNUMBER != 'ST' AND WIPREPORTSTATUS IS NULL GROUP BY ItemCode,ORDERNO", nativeQuery = true)
	List<Object[]> findTotalByLotNoNotGroupByITEMCODEAndORDERNO();

}
