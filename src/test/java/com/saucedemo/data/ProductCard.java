package com.saucedemo.data;

import java.math.BigDecimal;

/** What the products page shows for one product. A record: immutable, with equals/hashCode generated. */
public record ProductCard(String name, BigDecimal price) {
}
