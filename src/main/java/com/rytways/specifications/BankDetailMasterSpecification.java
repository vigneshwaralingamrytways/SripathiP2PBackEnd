package com.rytways.specifications;

import org.springframework.data.jpa.domain.Specification;
import com.rytways.model.BankDetailMaster;

public class BankDetailMasterSpecification {

	public static Specification<BankDetailMaster> bankName(String bankName) {
		return (root, query, builder) -> (bankName == null || bankName.trim().isEmpty()) ? builder.conjunction()
				: builder.like(root.get("bankName"), "%" + bankName + "%");
	}

	public static Specification<BankDetailMaster> accountNo(String accountNo) {
		return (root, query, builder) -> (accountNo == null || accountNo.trim().isEmpty()) ? builder.conjunction()
				: builder.equal(root.get("accountNo"), accountNo);
	}

	public static Specification<BankDetailMaster> ifscCode(String ifscCode) {
		return (root, query, builder) -> (ifscCode == null || ifscCode.trim().isEmpty()) ? builder.conjunction()
				: builder.equal(root.get("ifscCode"), ifscCode);
	}

	public static Specification<BankDetailMaster> address(String address) {
		return (root, query, builder) -> (address == null || address.trim().isEmpty()) ? builder.conjunction()
				: builder.like(root.get("address"), "%" + address + "%");
	}

	public static Specification<BankDetailMaster> swiftCode(String swiftCode) {
		return (root, query, builder) -> (swiftCode == null || swiftCode.trim().isEmpty()) ? builder.conjunction()
				: builder.equal(root.get("swiftCode"), swiftCode);
	}
}