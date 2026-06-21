package com.longcheng.langxi.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AccountCreateDTO {
    @NotBlank
    private String id;
    @NotBlank
    private String name;
    @NotBlank
    private String accountType;
    @NotBlank
    private String category;
    private String slogan;
    private String description;
    private String avatar;
    private String coverImage;
}
