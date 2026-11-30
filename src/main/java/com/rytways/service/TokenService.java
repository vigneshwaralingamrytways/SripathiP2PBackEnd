package com.rytways.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.ItemMasterDTO;
import com.rytways.model.ProductCatalog;
import com.rytways.model.ProductSync;
import com.rytways.repository.ProductRepository;
import com.rytways.repository.ProductSyncRepo;
import com.rytways.repository.TokenRepo;

@Service
public class TokenService {
	@Autowired
	private TokenRepo tokenRepo;
	
	@Autowired
	private ProductRepository prodMasterRepo;
	@Autowired
	private ProductSyncRepo productSyncRepo;

	public List<ItemMasterDTO> getItemMasterForTally(Long maxId, List<Long> ids) {

		List<ProductCatalog> products = prodMasterRepo.findByMaxId(maxId, ids);

		List<ItemMasterDTO> prodDTOList = new ArrayList<>();
		for (ProductCatalog product : products) {
			ItemMasterDTO dto = new ItemMasterDTO();
			dto.setItemId(product.getId());
			dto.setItemName(product.getTallyName());
			dto.setHsnCode(product.getHsnCode());
			dto.setUom(product.getUom());
			if (product.getGstPercentage() != null && !product.getGstPercentage().isEmpty()) {
				dto.setTaxRate(new BigDecimal(product.getGstPercentage()));
			}
			if (product.getGroup() != null) {
				dto.setItemGroup(product.getGroup().getGroupName());
			}
			dto.setGsm(product.getGsmValues());
			dto.setCompanyName("sripathi paper and boards private limited");
			prodDTOList.add(dto);
		}
		return prodDTOList;

	}

	public String createProductSync(List<ProductSync> NewProductSync) {
//		List<Long>updatedIds=new ArrayList<>();

		try {
			for (ProductSync productSync : NewProductSync) {
				ProductSync foundedProductSync = productSyncRepo
						.findByProductCatlogId(productSync.getProductCatlogId());
				if (foundedProductSync != null) {
					foundedProductSync.setErrorMesage(productSync.getErrorMesage());
//					updatedIds.add(foundedProductSync.getProductCatlogId());
				} else {
					productSyncRepo.save(productSync);
//					updatedIds.add(productSync.getProductCatlogId());
				}
			}
			return "Created Succusfully in the  Table";

		} catch (Exception e) {
			return e.getMessage();
		}
 
	}

}
