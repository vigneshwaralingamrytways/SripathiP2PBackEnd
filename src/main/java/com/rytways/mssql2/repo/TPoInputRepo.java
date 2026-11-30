package com.rytways.mssql2.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.mssql2.model.TPoInput;

@Repository
public interface TPoInputRepo extends JpaRepository<TPoInput, Integer>{

	Optional<TPoInput> findByIndentNoAndLineNo(String soNo, int lineItemNo);

}
