package com.saucedemo.tests.smoke;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.CatalogueItem;
import com.saucedemo.data.Users;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductDetailsPage;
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
import org.junit.jupiter.params.provider.EnumSource;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.image;
import static com.codeborne.selenide.Condition.matchText;
import static com.codeborne.selenide.Condition.visible;
import static org.junit.jupiter.api.Assertions.assertAll;

@Tag("smoke")
@Epic("Swag Labs")
@Feature("Product details page")
@Owner("123annick")
@DisplayName("Product details page")
class ProductDetailsTest extends BaseTest {

    /**
     * Soft assertions with assertAll: all four checks run even if one fails,
     * and the report lists every difference at once.
     */
    @ParameterizedTest(name = "{0}")
    @EnumSource(CatalogueItem.class)
    @Story("View product details")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("The details page shows the product's name, price, description and image")
    void detailsPageShowsProductInformation(CatalogueItem item) {
        ProductDetailsPage details = LoginPage.open()
                .loginAs(Users.STANDARD, Users.PASSWORD)
                .openProduct(item.displayName());

        assertAll("Details of " + item.displayName(),
                () -> details.name().shouldHave(exactText(item.displayName())),
                () -> details.price().shouldHave(exactText(item.priceText())),
                () -> details.description().shouldHave(matchText("\\S")),
                () -> details.image().shouldBe(visible, image));
    }

    @Test
    @Story("Add to cart from details")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Adding a product from its details page puts one item in the cart")
    void addToCartFromDetailsPageShowsOneItem() {
        ProductDetailsPage details = LoginPage.open()
                .loginAs(Users.STANDARD, Users.PASSWORD)
                .openProduct(CatalogueItem.ONESIE.displayName());

        details.addToCart();

        details.header().cartBadge().shouldHave(exactText("1"));
    }
}
