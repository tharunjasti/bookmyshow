package com.bookmyshow.model;

import lombok.Data;

@Data
public class User {
    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    
    public User(String id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
}
