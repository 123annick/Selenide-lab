package com.saucedemo.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

/** Cart icon and burger menu. A component, not a page, because it appears on many pages. */
public class Header {

    private final SelenideElement cartLink = $("[data-test='shopping-cart-link']");
    private final SelenideElement cartBadge = $("[data-test='shopping-cart-badge']");
    private final SelenideElement menuButton = $("#react-burger-menu-btn");
    private final SelenideElement logoutLink = $("#logout_sidebar_link");

    public SelenideElement cartBadge() {
        return cartBadge;
    }

    public CartPage openCart() {
        cartLink.click();
        return CartPage.loaded();
    }

    public LoginPage logout() {
        menuButton.click();
        // The menu slides in; clicking before it is visible would miss the link
        logoutLink.shouldBe(visible).click();
        return LoginPage.loaded();
    }
}
