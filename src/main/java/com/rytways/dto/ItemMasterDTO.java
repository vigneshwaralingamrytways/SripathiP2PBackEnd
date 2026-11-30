package com.rytways.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemMasterDTO {
private Long itemId;
private String itemName;
private String gsm;
private String itemGroup;
private BigDecimal taxRate;
private String hsnCode;
private String hsnDesc;
private String uom;
private String companyName;

}
