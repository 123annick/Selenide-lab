package com.saucedemo.data;

/** Checkout details. A record keeps the three fields together and unchangeable. */
public record Customer(String firstName, String lastName, String postalCode) {

    public static Customer valid() {
        return new Customer("Annick", "Tester", "00100");
    }
}
