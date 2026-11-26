package com.saucedemo.tests.regression;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.CatalogueItem;
import com.saucedemo.data.Customer;
import com.saucedemo.data.Users;
import com.saucedemo.pages.CheckoutCompletePage;
import com.saucedemo.pages.CheckoutInfoPage;
import com.saucedemo.pages.CheckoutOverviewPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductsPage;
import com.saucedemo.utils.Money;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.codeborne.selenide.CollectionCondition.exactTextsCaseSensitiveInAnyOrder;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("regression")
@Epic("Swag Labs")
@Feature("Checkout")
@Owner("123annick")
@DisplayName("Checkout")
class CheckoutTest extends BaseTest {

    /** Swag Labs charges 8% tax on the item total. */
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    @Test
    @Story("Complete an order")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("The overview shows the correct subtotal, tax and total for the cart")
    void overviewShowsCorrectTotals() {
        CatalogueItem backpack = CatalogueItem.BACKPACK;
        CatalogueItem bikeLight = CatalogueItem.BIKE_LIGHT;
        BigDecimal expectedSubtotal = backpack.price().add(bikeLight.price());
        BigDecimal expectedTax = expectedSubtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal expectedTotal = expectedSubtotal.add(expectedTax);

        CheckoutOverviewPage overview = LoginPage.open()
                .loginAs(Users.STANDARD, Users.PASSWORD)
                .addToCart(backpack.displayName())
                .addToCart(bikeLight.displayName())
                .header().openCart()
                .checkout()
                .fillIn(Customer.valid())
                .continueToOverview();

        overview.itemNames().shouldHave(exactTextsCaseSensitiveInAnyOrder(
                backpack.displayName(), bikeLight.displayName()));
        assertAll("Order totals",
                () -> assertEquals(expectedSubtotal, Money.sum(overview.itemPrices()),
                        "Sum of the item prices on the overview"),
                () -> overview.subtotalLabel().shouldHave(exactText("Item total: " + Money.format(expectedSubtotal))),
                () -> overview.taxLabel().shouldHave(exactText("Tax: " + Money.format(expectedTax))),
                () -> overview.totalLabel().shouldHave(exactText("Total: " + Money.format(expectedTotal))));
    }

    @Test
    @Story("Complete an order")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Finishing an order shows the confirmation and empties the cart")
    void finishingOrderShowsConfirmationAndEmptiesCart() {
        CheckoutOverviewPage overview = LoginPage.open()
                .loginAs(Users.STANDARD, Users.PASSWORD)
                .addToCart(CatalogueItem.BOLT_T_SHIRT.displayName())
                .header().openCart()
                .checkout()
                .fillIn(Customer.valid())
                .continueToOverview();

        CheckoutCompletePage complete = overview.finish();

        complete.title().shouldHave(exactText("Checkout: Complete!"));
        complete.confirmationHeader().shouldHave(exactText("Thank you for your order!"));
        complete.header().cartBadge().shouldNot(exist);
    }

    @Test
    @Story("Complete an order")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Back Home after an order returns to the products page with an empty cart")
    void backHomeAfterOrderShowsEmptyCart() {
        CheckoutCompletePage complete = LoginPage.open()
                .loginAs(Users.STANDARD, Users.PASSWORD)
                .addToCart(CatalogueItem.ONESIE.displayName())
                .header().openCart()
                .checkout()
                .fillIn(Customer.valid())
                .continueToOverview()
                .finish();

        ProductsPage productsPage = complete.backHome();

        productsPage.title().shouldHave(exactText("Products"));
        productsPage.header().cartBadge().shouldNot(exist);
    }

    @ParameterizedTest(name = "missing {0}")
    @CsvFileSource(resources = "/testdata/checkout-missing-fields.csv", numLinesToSkip = 1)
    @Story("Checkout validation")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Checkout refuses to continue when a required field is empty")
    void checkoutRefusesMissingRequiredField(String missingField, String firstName, String lastName,
                                             String postalCode, String expectedError) {
        CheckoutInfoPage infoPage = LoginPage.open()
                .loginAs(Users.STANDARD, Users.PASSWORD)
                .addToCart(CatalogueItem.ONESIE.displayName())
                .header().openCart()
                .checkout();

        infoPage.fillIn(new Customer(firstName, lastName, postalCode)).continueExpectingError();

        infoPage.errorMessage().shouldHave(exactText(expectedError));
        infoPage.title().shouldHave(exactText("Checkout: Your Information"));
    }
}
