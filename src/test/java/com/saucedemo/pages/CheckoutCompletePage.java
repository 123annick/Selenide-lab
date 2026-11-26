package com.saucedemo.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

public class CheckoutCompletePage extends LoggedInPage {

    private final SelenideElement confirmationHeader = $("[data-test='complete-header']");
    private final SelenideElement backHomeButton = $("#back-to-products");

    static CheckoutCompletePage loaded() {
        return waitUntilReady(new CheckoutCompletePage());
    }

    @Override
    protected SelenideElement readyMarker() {
        return confirmationHeader;
    }

    public SelenideElement confirmationHeader() {
        return confirmationHeader;
    }

    @Step("Go back to the products page")
    public ProductsPage backHome() {
        backHomeButton.click();
        return ProductsPage.loaded();
    }
}
