package com.saucedemo.pages;

import com.codeborne.selenide.SelenideElement;
import com.saucedemo.data.Customer;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

/** Checkout step one: "Your Information". */
public class CheckoutInfoPage extends LoggedInPage {

    private final SelenideElement firstName = $("#first-name");
    private final SelenideElement lastName = $("#last-name");
    private final SelenideElement postalCode = $("#postal-code");
    private final SelenideElement continueButton = $("#continue");
    private final SelenideElement errorMessage = $("[data-test='error']");

    static CheckoutInfoPage loaded() {
        return waitUntilReady(new CheckoutInfoPage());
    }

    @Override
    protected SelenideElement readyMarker() {
        return continueButton;
    }

    @Step("Fill in customer details: {customer}")
    public CheckoutInfoPage fillIn(Customer customer) {
        firstName.setValue(customer.firstName());
        lastName.setValue(customer.lastName());
        postalCode.setValue(customer.postalCode());
        return this;
    }

    /** Valid details move on to the overview page. */
    @Step("Continue to the overview")
    public CheckoutOverviewPage continueToOverview() {
        continueButton.click();
        return CheckoutOverviewPage.loaded();
    }

    /** Invalid details keep us on this page, after the error has appeared. */
    @Step("Continue, expecting a validation error")
    public CheckoutInfoPage continueExpectingError() {
        continueButton.click();
        errorMessage.shouldBe(visible);
        return this;
    }

    public SelenideElement errorMessage() {
        return errorMessage;
    }
}
