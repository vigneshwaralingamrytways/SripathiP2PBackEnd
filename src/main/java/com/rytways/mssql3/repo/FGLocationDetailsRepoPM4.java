package com.rytways.mssql3.repo;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.mssql3.model.FGLocationDetails;

@Repository
public interface FGLocationDetailsRepoPM4 extends JpaRepository<FGLocationDetails, Integer> {

	@Query("SELECT COALESCE(SUM(j.Weight),0) FROM FGLocationDetails j WHERE j.ItemCode = :itemCode AND j.ordernumber = :orderNo")
	BigDecimal findTotalByITEMCODEAndORDERNO(@Param("itemCode") String itemCode, @Param("orderNo") String orderNo);

	@Query("SELECT d.ItemCode,d.ordernumber,COALESCE(SUM(d.Weight),0) FROM FGLocationDetails d WHERE d.LotNo != 'ST' GROUP BY d.ItemCode,d.ordernumber")
	List<Object[]> findTotalByLotNoNotSTGroupByITEMCODEANDINDENTNO();

}
