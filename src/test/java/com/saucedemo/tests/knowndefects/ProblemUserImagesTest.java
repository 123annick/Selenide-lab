package com.saucedemo.tests.knowndefects;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.CatalogueItem;
import com.saucedemo.data.Users;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for open defects (see DEFECTS.md). Kept in their own "known-defect" group so an
 * open defect does not turn the smoke/regression pipeline red and hide new failures.
 * When SL-001 is fixed, move this test back into the regression group.
 */
@Tag("known-defect")
@Epic("Swag Labs")
@Feature("Products page")
@Owner("123annick")
@DisplayName("Known defects")
class ProblemUserImagesTest extends BaseTest {

    @Test
    @Issue("SL-001")
    @Story("Product list")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("SL-001: problem_user sees its own image for each product")
    void problemUserSeesOwnImageForEachProduct() {
        ProductsPage productsPage = LoginPage.open().loginAs(Users.PROBLEM, Users.PASSWORD);

        List<String> sources = productsPage.imageSources();

        assertEquals(CatalogueItem.count(), new HashSet<>(sources).size(),
                "[KNOWN DEFECT SL-001] Expected one distinct image per product, but got: " + sources);
    }
}
