package com.idrop.entity;

public enum Role {
    ADMIN,
    RIDER,
    CUSTOMER,
    USER,
    AGENT;

    public static Role normalize(Role role) {
        if (role == USER) return CUSTOMER;
        if (role == AGENT) return RIDER;
        return role;
    }
}
