package com.longcheng.langxi.model.dto;

import lombok.Data;

@Data
public class AccountQueryDTO {
    private String accountType;
    private String category;
    private String keyword;
    private Integer page;
    private Integer size;
}
