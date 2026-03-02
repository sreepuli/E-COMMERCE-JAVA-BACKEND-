package com.sree.SpringEcom.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 🔥 important improvement
    private Integer id;

    private String name;
    private String description;
    private String brand;

    private BigDecimal price;

    private String category;

    @Temporal(TemporalType.DATE)
    private Date releaseDate;

    private Boolean productAvailable;

    private Integer stockQuantity;   // 🔥 fixed naming + wrapper type

    private String imageName;
    private String imageType;

    @Lob
    private byte[] imageData;
}