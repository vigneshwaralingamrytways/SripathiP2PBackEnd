package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class InvoiceMenuDataBackups extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")

	private Long invoiceMenuDataBackupId;

	private Long invoiceMenuDataId;

//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "invoiceMenuDataId", nullable = true, insertable = false, updatable = false)
//	private InvoiceMenuData invoiceMenuData;

	private Long invoiceMenuId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoiceMenuId", referencedColumnName = "id", nullable = true, insertable = false, updatable = false)
	private InvoiceMenu invoiceMenu;

	private String referenceType;

	private Long referenceId;

	private String value;
	private LocalDateTime backupedOn;
	private Long version;
}
