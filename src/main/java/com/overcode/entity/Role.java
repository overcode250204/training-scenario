package com.overcode.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "roles",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_roles_name",
                        columnNames = "name"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(
            nullable = false,
            length = 50,
            updatable = false
    )
    private String name;

    public Role(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Role name must not be blank"
            );
        }

        this.name = name.trim();
    }

}
