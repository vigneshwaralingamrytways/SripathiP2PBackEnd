package com.rytways.specifications;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import com.rytways.model.GroupMaster;

public class GroupMasterSpec  {

	public static Specification<GroupMaster> groupNameLike(String groupName) {
		return (root, query, builder) -> (groupName == null || groupName.trim().isEmpty()) ? builder.conjunction()
				: builder.like(builder.lower(root.get("groupName")), "%" + groupName.trim().toLowerCase() + "%");
	}

	public static Specification<GroupMaster> loadForActiveEquals(Boolean active) {
		return (root, query, builder) -> active == null ? builder.conjunction()
				: builder.equal(root.get("active"), active);
	}

	public static Specification<GroupMaster> loadForActiveOnly() {
		return (root, query, builder) -> builder.equal(root.get("active"), true);
	}
}