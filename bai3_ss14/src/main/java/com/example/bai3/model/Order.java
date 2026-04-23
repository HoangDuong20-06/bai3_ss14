package com.example.bai3.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "don_hang")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_don_hang")
    private Long id;

    @Column(name = "ma_san_pham", nullable = false)
    private Long productId;

    @Column(name = "so_luong", nullable = false)
    private Integer quantity;

    @Column(name = "trang_thai", nullable = false, length = 50)
    private String status;

    @Column(name = "ngay_tao")
    private java.time.LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
    }
}
