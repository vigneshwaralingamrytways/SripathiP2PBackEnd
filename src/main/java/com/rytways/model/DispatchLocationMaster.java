package com.rytways.model;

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

@Getter
@Setter
@Entity
public class DispatchLocationMaster extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private String dispatchLocation;

	private Long groupId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "groupId", referencedColumnName = "id", insertable = false, updatable = false, nullable = false)
	private DispatchLocationGroupMaster dispatchLocationGroupMaster;
}
