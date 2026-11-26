package com.saucedemo.data;

import java.math.BigDecimal;

/** The expected Swag Labs catalogue: the single source of product names and prices for all tests. */
public enum CatalogueItem {
    BACKPACK("Sauce Labs Backpack", "29.99"),
    BIKE_LIGHT("Sauce Labs Bike Light", "9.99"),
    BOLT_T_SHIRT("Sauce Labs Bolt T-Shirt", "15.99"),
    FLEECE_JACKET("Sauce Labs Fleece Jacket", "49.99"),
    ONESIE("Sauce Labs Onesie", "7.99"),
    RED_T_SHIRT("Test.allTheThings() T-Shirt (Red)", "15.99");

    private final String displayName;
    private final BigDecimal price;

    CatalogueItem(String displayName, String price) {
        this.displayName = displayName;
        this.price = new BigDecimal(price);
    }

    public String displayName() {
        return displayName;
    }

    public BigDecimal price() {
        return price;
    }

    /** Price as the site prints it, e.g. "$29.99". */
    public String priceText() {
        return "$" + price.toPlainString();
    }

    public static int count() {
        return values().length;
    }
}
