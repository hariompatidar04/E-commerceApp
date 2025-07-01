package com.ecommerce.project.model;

import jakarta.persistence.*;
import lombok.*;

@Data
@NoArgsConstructor
@Entity
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="role_id")
    private Integer roleId;
    //@Enumerate is used to tell jpa how the enum shoud be persist in db
    @ToString.Exclude
    @Enumerated(EnumType.STRING)
    @Column(length = 20, name ="role_name")
    private AppRole roleName;

    public Role(AppRole roleName) {
        this.roleName = roleName;
    }
}
