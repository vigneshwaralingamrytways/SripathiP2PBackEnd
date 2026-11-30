package com.rytways.mssql4.repo;

 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.mssql4.model.TallyUnitEntity;

@Repository
public interface TallyUnitRepository extends JpaRepository<TallyUnitEntity, Long> {
}