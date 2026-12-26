package com.example.shipmentloading.fleet.domain;

import org.apache.commons.lang3.StringUtils;

public record RegistrationNumber(String value) {

    public RegistrationNumber {
        if (StringUtils.isBlank(value)) {
            throw new IllegalArgumentException("Registration number must not be empty");
        }
        value = value.replace(" ", "").toUpperCase();

        if (!value.matches("[A-Z0-9]{4,8}")) {
            throw new IllegalArgumentException("Invalid registration number: " + value);
        }
    }
}
