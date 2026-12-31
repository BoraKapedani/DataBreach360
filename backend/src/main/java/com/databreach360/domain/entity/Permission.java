package com.databreach360.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Permissions", uniqueConstraints = @UniqueConstraint(name = "uk_permissions_code", columnNames = "code"))
public class Permission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String code;
    @Column(nullable = false, length = 150) private String name;
    @Column(length = 500) private String description;

    protected Permission() {}
    public Permission(String code, String name, String description) {
        this.code = code; this.name = name; this.description = description;
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
