package com.rytways.mssql.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rytways.mssql.model.MyCompositeKey;
import com.rytways.mssql.model.TIndentDet;

public interface TIndentDetRepo extends JpaRepository<TIndentDet, MyCompositeKey>{

	List<TIndentDet> findByIndentNo(String indentNo);

}
