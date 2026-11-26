package com.saucedemo.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class CartPage extends LoggedInPage {

    private final ElementsCollection itemNames = $$("[data-test='inventory-item-name']");
    private final SelenideElement checkoutButton = $("#checkout");
    private final SelenideElement continueShoppingButton = $("#continue-shopping");

    static CartPage loaded() {
        return waitUntilReady(new CartPage());
    }

    @Override
    protected SelenideElement readyMarker() {
        return checkoutButton;
    }

    public ElementsCollection itemNames() {
        return itemNames;
    }

    @Step("Remove '{name}' from the cart page")
    public CartPage remove(String name) {
        SelenideElement item = itemNames.findBy(exactText(name)).closest("[data-test=inventory-item]");
        item.$("button").click();
        // Wait for the row to go, so the next read of the cart is not stale
        item.should(disappear);
        return this;
    }

    @Step("Continue shopping")
    public ProductsPage continueShopping() {
        continueShoppingButton.click();
        return ProductsPage.loaded();
    }

    @Step("Go to checkout")
    public CheckoutInfoPage checkout() {
        checkoutButton.click();
        return CheckoutInfoPage.loaded();
    }
}
