package com.scholarflow.auth;

import jakarta.persistence.*;

@Entity
@Table(name="roles")
public class AppRole {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String name;

    protected AppRole() {}
    public String getName() { return name; }
}
