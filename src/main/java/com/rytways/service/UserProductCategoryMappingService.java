package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ProductGroupMaster;
import com.rytways.model.UserProductCategoryMapping;
import com.rytways.model.Users;
import com.rytways.repository.ProductGroupMasterRepo;
import com.rytways.repository.UserProductCategoryMappingRepo;
import com.rytways.repository.UserRepository;

@Service
public class UserProductCategoryMappingService {

	@Autowired
	private UserProductCategoryMappingRepo userProductCategoryMappingRepo;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProductGroupMasterRepo productGroupMasterRepo;

	public List<UserProductCategoryMapping> addNewUserProductCategory(
			UserProductCategoryMapping userProductCategoryMapping) {

		int userId = userProductCategoryMapping.getUserId();
		Users user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User Id Not Found"));
		List<UserProductCategoryMapping> userProductCategories = new ArrayList<UserProductCategoryMapping>();
		for (Long productCategoryId : userProductCategoryMapping.getIds()) {

			ProductGroupMaster productCateogry = productGroupMasterRepo.findById(productCategoryId)
					.orElseThrow(() -> new IllegalArgumentException("Product Category Id Not Found"));

			UserProductCategoryMapping userProductCategory = new UserProductCategoryMapping();
			userProductCategory.setUserId(userId);
			userProductCategory.setProductCategoryId(productCategoryId);
			userProductCategory = userProductCategoryMappingRepo.save(userProductCategory);
			userProductCategory.setProductGroupMaster(productCateogry);
			userProductCategory.setUser(user);
			userProductCategories.add(userProductCategory);
		}

		return userProductCategories;
	}

	public String deleteUserProductCategory(UserProductCategoryMapping userProductCategoryMapping) {

		UserProductCategoryMapping userProduct = userProductCategoryMappingRepo
				.findById(userProductCategoryMapping.getId())
				.orElseThrow(() -> new IllegalArgumentException("User Id Not Found"));
		userProduct.setUser(null);
		userProduct.setProductGroupMaster(null);
		userProductCategoryMappingRepo.delete(userProduct);
		return "User Product Category Mapping Deleted Successfully";
	}

	public List<UserProductCategoryMapping> getAllUserProductCategoryMappingByUserId(Integer userId) {
		return userProductCategoryMappingRepo.findByUserId(userId);
	}
}
