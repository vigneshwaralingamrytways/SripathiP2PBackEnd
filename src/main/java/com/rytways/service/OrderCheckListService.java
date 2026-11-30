package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.DeliveryTermsForCO;
import com.rytways.model.OrderCheckLIstItems;
import com.rytways.repository.OrderCheckListRepo;
import com.rytways.specifications.DeliveryTermsForCoSpecification;
import com.rytways.specifications.OrderCheckListItemSpcification;

@Service
public class OrderCheckListService {

	@Autowired
	private OrderCheckListRepo orderCheckListRepo;

	public List<OrderCheckLIstItems> getCheckListByOrderType(String orderType) {
		return orderCheckListRepo.findByOrderType(orderType);
	}

	public List<OrderCheckLIstItems> listAll() {
		return orderCheckListRepo.findAll();
	}

	public OrderCheckLIstItems create(OrderCheckLIstItems checkList) {
		return orderCheckListRepo.save(checkList);
	}

	public List<OrderCheckLIstItems> search(OrderCheckLIstItems checkList) {
		List<Specification<OrderCheckLIstItems>> specs = new ArrayList<>();

		if (checkList.getCheckList() != null && !checkList.getCheckList().trim().isEmpty()) {
			specs.add(OrderCheckListItemSpcification.checkListName(checkList.getCheckList().trim()));
		}
		if (checkList.getOrderType() != null && !checkList.getOrderType().trim().isEmpty()) {
			specs.add(OrderCheckListItemSpcification.orderType(checkList.getOrderType()));
		}

		Specification<OrderCheckLIstItems> combinedSpec = specs.stream().reduce(Specification::and).orElse(null);

		return orderCheckListRepo.findAll(combinedSpec);
	}
}
