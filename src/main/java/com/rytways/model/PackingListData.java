package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class PackingListData extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long id;

	private String reelNo;

	private BigDecimal reelWeight;
	
	@ManyToOne
	@JoinColumn(name = "delivery_note_detail_id")
	@JsonBackReference
	private DeliveryNoteDetail deliveryNoteDetail;

}
