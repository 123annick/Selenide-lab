package com.saucedemo.tests.regression;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.CatalogueItem;
import com.saucedemo.data.Users;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static com.codeborne.selenide.CollectionCondition.exactTextsCaseSensitiveInAnyOrder;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;

@Tag("regression")
@Epic("Swag Labs")
@Feature("Cart")
@Owner("123annick")
@DisplayName("Cart")
class CartTest extends BaseTest {

    private ProductsPage productsPage;

    @BeforeEach
    void logInAsStandardUser() {
        productsPage = LoginPage.open().loginAs(Users.STANDARD, Users.PASSWORD);
    }

    @Test
    @Story("Add to cart")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Added products appear in the cart and in the badge count")
    void addedProductsAppearInCartAndBadge() {
        productsPage.addToCart(CatalogueItem.BACKPACK.displayName())
                .addToCart(CatalogueItem.BIKE_LIGHT.displayName());

        productsPage.header().cartBadge().shouldHave(exactText("2"));
        CartPage cart = productsPage.header().openCart();
        cart.itemNames().shouldHave(exactTextsCaseSensitiveInAnyOrder(
                CatalogueItem.BACKPACK.displayName(), CatalogueItem.BIKE_LIGHT.displayName()));
    }

    /**
     * Boundary values for the badge: the smallest non-empty cart (1) and the largest
     * possible cart (every product). The empty cart (0) is covered in ProductsTest.
     */
    static Stream<Integer> cartSizeBoundaries() {
        return Stream.of(1, CatalogueItem.count());
    }

    @ParameterizedTest(name = "{0} product(s)")
    @MethodSource("cartSizeBoundaries")
    @Story("Add to cart")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("The badge counts correctly at the cart size boundaries")
    void badgeCountsAtCartSizeBoundaries(int numberOfProducts) {
        Arrays.stream(CatalogueItem.values())
                .limit(numberOfProducts)
                .forEach(item -> productsPage.addToCart(item.displayName()));

        productsPage.header().cartBadge().shouldHave(exactText(String.valueOf(numberOfProducts)));
    }

    @Test
    @Story("Remove from cart")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Removing a product on the products page lowers the badge count")
    void removingOnProductsPageLowersBadge() {
        productsPage.addToCart(CatalogueItem.BACKPACK.displayName())
                .addToCart(CatalogueItem.ONESIE.displayName());

        productsPage.removeFromCart(CatalogueItem.BACKPACK.displayName());

        productsPage.header().cartBadge().shouldHave(exactText("1"));
        productsPage.header().openCart().itemNames()
                .shouldHave(exactTextsCaseSensitiveInAnyOrder(CatalogueItem.ONESIE.displayName()));
    }

    /** State transition: empty cart -> one item -> empty cart again. */
    @Test
    @Story("Remove from cart")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Removing the only product on the cart page leaves an empty cart")
    void removingLastProductLeavesEmptyCart() {
        CartPage cart = productsPage.addToCart(CatalogueItem.FLEECE_JACKET.displayName())
                .header().openCart();

        cart.remove(CatalogueItem.FLEECE_JACKET.displayName());

        cart.itemNames().shouldHave(size(0));
        cart.header().cartBadge().shouldNot(exist);
    }

    @Test
    @Story("Continue shopping")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("The cart keeps its products after continuing to shop")
    void cartKeepsProductsAfterContinueShopping() {
        ProductsPage backOnProducts = productsPage.addToCart(CatalogueItem.BOLT_T_SHIRT.displayName())
                .header().openCart()
                .continueShopping();

        backOnProducts.addToCart(CatalogueItem.RED_T_SHIRT.displayName());

        backOnProducts.header().openCart().itemNames().shouldHave(exactTextsCaseSensitiveInAnyOrder(
                CatalogueItem.BOLT_T_SHIRT.displayName(), CatalogueItem.RED_T_SHIRT.displayName()));
    }
}
