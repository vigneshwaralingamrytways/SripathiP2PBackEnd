package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PriceHistory extends BaseEntity{

	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private long priceHistoryId;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate validFrom;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate validTo;
	
	private Long productId;
    private Long groupId;
    private String regionName;
    private String gsmRange;

    private BigDecimal oldPrice;
    private BigDecimal newPrice;

    private Long newItemId;

    

    private Integer revisedBy;
    @ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "revisedBy", nullable = false, insertable = false, updatable = false)
	private Users user;
    private LocalDateTime revisedAt;
    private String remarks;
	
	
}
