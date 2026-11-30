package com.rytways.model;

import java.time.LocalDateTime;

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
public class ProductGroupMoveLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private Long id;

    private Long    productId;
    private String  productCode;
    private String  productName;

    private Long    sourceGroupId;
    private String  sourceGroupName;

    private Long    destinationGroupId;
    private String  destinationGroupName;

    private Integer movedBy;
    private String  movedByName;
    private LocalDateTime movedAt;

    private String  remarks;
}