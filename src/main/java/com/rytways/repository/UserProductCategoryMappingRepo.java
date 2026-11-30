package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.UserProductCategoryMapping;

@Repository
public interface UserProductCategoryMappingRepo extends JpaRepository<UserProductCategoryMapping, Long>{

	List<UserProductCategoryMapping> findByUserId(Integer userId);

}
