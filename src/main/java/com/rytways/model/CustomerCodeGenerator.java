package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomerCodeGenerator extends BaseEntity{

	@Id
	@GeneratedValue(generator = "native",strategy = GenerationType.AUTO)
	@GenericGenerator(name = "native",strategy = "native")
	private Long id;
	
	private String customerType;
	
	private String customerCategory;
	
	private String prefixName;
	
	private int sequenceNo;
	
}
