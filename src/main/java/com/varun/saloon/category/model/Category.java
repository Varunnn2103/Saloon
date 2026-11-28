package com.varun.saloon.category.model;

import com.varun.saloon.upload.validation.ValidImageSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Table(name = "category", indexes = {
        @Index(name = "idx_category_saloon", columnList = "saloonId")
})
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String name;

    @ValidImageSource
    @Column(columnDefinition = "TEXT")
    private String image;

    @Column(nullable = false)
    @NotNull
    @Positive
    private Long saloonId;
}
