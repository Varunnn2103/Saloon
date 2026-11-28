package com.varun.saloon.category.dto;

import com.varun.saloon.upload.validation.ValidImageSource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDTO {
    private Long id;
    private String name;
    @ValidImageSource
    private String image;
    private Long saloonId;
}
