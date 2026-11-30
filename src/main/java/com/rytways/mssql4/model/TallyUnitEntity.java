package com.rytways.mssql4.model;

import java.time.LocalDateTime;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "units")
@Getter
@Setter
public class TallyUnitEntity {

    @Id
    private Long id;

    private String unitCode; 
    
    private LocalDateTime createdAt;
}