package com.example.bai3.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "san_pham")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_san_pham")
    private Long id;

    @Column(name = "ten_san_pham", nullable = false, length = 200)
    private String name;

    @Column(name = "so_luong_ton_kho", nullable = false)
    private Integer stock;

    @Column(name = "gia_san_pham", nullable = false)
    private Double price;

    @Version
    @Column(name = "phien_ban")
    private Long version;
}
