package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomerInvoiceCreditNote extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Long customerId;

    private Long dealerId;

    private Long invoiceId;

    private Long itemId;

    private Long discountId;

    private BigDecimal discountAmount;

    private int month;

    private int year;
}
