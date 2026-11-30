package com.rytways.mssql3.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.mssql3.model.SUMMARYSTOCKDETAILS;

@Repository
public interface SUMMARYSTOCKDETAILSRepoPM4 extends JpaRepository<SUMMARYSTOCKDETAILS, String>{

	@Query(value = "SELECT ItemCode,ordernumber,COALESCE(SUM(CAST(Weight AS DECIMAL(10,2))), 0) "
			+ "FROM dbo.SUMMARYSTOCKDETAILS " + "GROUP BY ItemCode,ordernumber", nativeQuery = true)
	List<Object[]> findTotalGroupByItemCodeANDOrdernumber();
}
