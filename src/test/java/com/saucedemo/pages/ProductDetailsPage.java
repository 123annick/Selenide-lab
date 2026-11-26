package com.saucedemo.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class ProductDetailsPage extends LoggedInPage {

    private final SelenideElement name = $("[data-test='inventory-item-name']");
    private final SelenideElement description = $("[data-test='inventory-item-desc']");
    private final SelenideElement price = $("[data-test='inventory-item-price']");
    private final SelenideElement image = $(".inventory_details_img");
    private final SelenideElement addToCartButton = $("#add-to-cart");
    private final SelenideElement removeButton = $("#remove");
    private final SelenideElement backButton = $("#back-to-products");

    static ProductDetailsPage loaded() {
        return waitUntilReady(new ProductDetailsPage());
    }

    @Override
    protected SelenideElement readyMarker() {
        return backButton;
    }

    public SelenideElement name() {
        return name;
    }

    public SelenideElement description() {
        return description;
    }

    public SelenideElement price() {
        return price;
    }

    public SelenideElement image() {
        return image;
    }

    @Step("Add the product to the cart from its details page")
    public ProductDetailsPage addToCart() {
        addToCartButton.click();
        // The button turns into "Remove" once the cart has been updated
        removeButton.shouldBe(visible);
        return this;
    }

    @Step("Go back to the products page")
    public ProductsPage backToProducts() {
        backButton.click();
        return ProductsPage.loaded();
    }
}
