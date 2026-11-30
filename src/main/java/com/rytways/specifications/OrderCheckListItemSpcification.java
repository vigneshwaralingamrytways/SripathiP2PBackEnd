package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.OrderCheckLIstItems;

public class OrderCheckListItemSpcification {

	public static Specification<OrderCheckLIstItems> checkListName(String checkList) {
		return (root, query, builder) -> checkList == null || checkList == "" ? builder.conjunction()
				: builder.like(builder.lower(root.get("checkList")), "%" + checkList.toLowerCase() + "%");
	}

	public static Specification<OrderCheckLIstItems> orderType(String orderType) {
		return (root, query, builder) -> orderType == null ? builder.conjunction()
				: builder.equal(root.get("orderType"), orderType);
	}
}
