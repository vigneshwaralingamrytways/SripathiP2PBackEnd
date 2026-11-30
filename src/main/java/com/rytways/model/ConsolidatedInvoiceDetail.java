package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ConsolidatedInvoiceDetail extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Integer month;

    private Integer year;

    private Long customer;
    
    private Long dealerDirectCustomer;

    private String region;
    
    private String unit;

    private Long productId;

    private BigDecimal gsm;

    private String packingType;

    @Column(precision = 18,scale = 3)
    private BigDecimal totalQty;

}
