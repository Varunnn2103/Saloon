package com.Varun.Model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Entity
@Data
public class ServiceOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String name;

    @Column(nullable = false)
    @NotBlank
    private String description;

    @Column(nullable = false)
    @Positive
    private int price;

    @Column(nullable = false)
    @Positive
    private int duration; // duration in minutes

    private Long saloonId;

    @Column(nullable = false)
    private Long categoryId;

    private String image;
}
