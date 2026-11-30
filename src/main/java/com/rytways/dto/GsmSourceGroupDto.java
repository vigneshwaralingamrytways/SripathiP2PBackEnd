package com.rytways.dto;

import java.util.List;
import lombok.Data;

@Data
public class GsmSourceGroupDto {

    private Long groupId;
    private String groupName;
    private List<String> gsmRanges;
    private List<Product> products;

    @Data
    public static class Product {
        private Long productId;
        private String quality;
        private String productCode;
        private List<String> gsmRanges;
        private String currentPriceStatus;   // null if no setup yet
        private String blockingReason;       // null if moveable
    }
}