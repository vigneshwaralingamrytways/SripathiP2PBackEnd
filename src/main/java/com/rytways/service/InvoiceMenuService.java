package com.rytways.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.InvoiceMenu;
import com.rytways.repository.InvoiceMenuDataRepo;
import com.rytways.repository.InvoiceMenuRepo;

@Service
public class InvoiceMenuService {

	@Autowired
	private InvoiceMenuDataRepo invoiceMenuDataRepo;

	@Autowired
	private InvoiceMenuRepo invoiceMenuRepo;

	public List<InvoiceMenu> getInvoiceMenu(String type1, String type2) {

		if ("null".equalsIgnoreCase(type2)) {
			type2 = null;
		}

		List<InvoiceMenu> result = new ArrayList<>();
		Map<Long, InvoiceMenu> uniqueMap = new LinkedHashMap<>();

		if (type1 != null && !type1.trim().isEmpty()) {
			List<InvoiceMenu> list1 = invoiceMenuRepo.findByType(type1);
			for (InvoiceMenu menu : list1) {
				uniqueMap.put(menu.getId(), menu);
			}
		}

		if (type2 != null && !type2.trim().isEmpty()) {
			List<InvoiceMenu> list2 = invoiceMenuRepo.findByType(type2);
			for (InvoiceMenu menu : list2) {
				uniqueMap.put(menu.getId(), menu);
			}
		}

		result.addAll(uniqueMap.values());

		return result;
	}

}
