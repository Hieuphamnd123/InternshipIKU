package com.example.taskmanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Sử dụng Enum cho tên role để tránh lỗi nhập liệu
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RoleName name;

    // Getters/Setters (hoặc dùng Lombok @Data)
    public Role() {}

    public Role(RoleName name) {
        this.name = name;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public RoleName getName() { return name; }
    public void setName(RoleName name) { this.name = name; }
}