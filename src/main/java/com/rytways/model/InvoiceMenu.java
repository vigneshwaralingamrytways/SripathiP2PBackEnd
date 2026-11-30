package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class InvoiceMenu extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private String title;

	private int orderNumber;

	private String menuVariable;

	private String dataType;

	private String addOrSub; // Optional +1 or -1

	private String formula;

	private String isRequired = "No";

	private String showRfq = "No";

	private String showProforma = "No";

	private String showExportInvoice = "No";

	private String showForm = "Yes";

	private String showPreview = "Yes";
	
	private String showCurrency = "No";

	@Transient
	private String type1;

	@Transient
	private String type2;
}
