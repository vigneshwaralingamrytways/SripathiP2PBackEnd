package com.rytways.dto;

import java.util.List;

import lombok.Data;

@Data
public class GsmMoveRequest {

    private Long       sourceGroupId;
    private Long       destinationGroupId;
    private List<Long> productIds;
    private String     remarks;    
}