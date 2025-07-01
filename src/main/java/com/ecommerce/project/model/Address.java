package com.ecommerce.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
@NoArgsConstructor
@Data
@ToString
@Entity
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @NotBlank
    @Size(min = 5,message = "street must be 5 character")
    private String street;

    @NotBlank
    @Size(min = 5,message = "building Name must be 5 character")
    private String buildingName;

    @NotBlank
    @Size(min = 5,message = "city must be 5 character")
    private String city;

    @NotBlank
    @Size(min = 2,message = "state must be 5 character")
    private String state;

    @NotBlank
    @Size(min = 2,message = "country name must be 5 character")
    private String country;

    @NotBlank
    @Size(min = 5,message = "pin_code must be 5 character")
    private String pinCode;

    public Address(String pinCode, String country, String city, String state, String buildingName, String street) {
        this.pinCode = pinCode;
        this.country = country;
        this.city = city;
        this.state = state;
        this.buildingName = buildingName;
        this.street = street;
    }

    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

}
