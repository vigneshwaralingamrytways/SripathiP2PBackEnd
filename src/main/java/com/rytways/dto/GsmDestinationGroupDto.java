package com.rytways.dto;

import java.util.List;
import lombok.Data;

@Data
public class GsmDestinationGroupDto {
    private Long groupId;
    private String groupName;
    private List<String> gsmRanges;
    private Long productCount;
    private String latestPriceStatus;
}