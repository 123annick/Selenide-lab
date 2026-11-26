package com.saucedemo.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.saucedemo.utils.Money;
import io.qameta.allure.Step;

import java.math.BigDecimal;
import java.util.List;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/** Checkout step two: "Overview" with item prices, tax and total. */
public class CheckoutOverviewPage extends LoggedInPage {

    private final ElementsCollection itemNames = $$("[data-test='inventory-item-name']");
    private final ElementsCollection itemPrices = $$("[data-test='inventory-item-price']");
    private final SelenideElement subtotalLabel = $("[data-test='subtotal-label']");
    private final SelenideElement taxLabel = $("[data-test='tax-label']");
    private final SelenideElement totalLabel = $("[data-test='total-label']");
    private final SelenideElement finishButton = $("#finish");

    static CheckoutOverviewPage loaded() {
        return waitUntilReady(new CheckoutOverviewPage());
    }

    @Override
    protected SelenideElement readyMarker() {
        return finishButton;
    }

    public ElementsCollection itemNames() {
        return itemNames;
    }

    public List<BigDecimal> itemPrices() {
        return itemPrices.texts().stream().map(Money::parse).toList();
    }

    public SelenideElement subtotalLabel() {
        return subtotalLabel;
    }

    public SelenideElement taxLabel() {
        return taxLabel;
    }

    public SelenideElement totalLabel() {
        return totalLabel;
    }

    @Step("Finish the order")
    public CheckoutCompletePage finish() {
        finishButton.click();
        return CheckoutCompletePage.loaded();
    }
}
