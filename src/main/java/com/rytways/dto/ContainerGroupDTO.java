package com.rytways.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContainerGroupDTO {

    private String containerNo;
    private String sealNo;
    private List<ContainerDetailDTO> details;
}
