import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import page.LoggedOutHomePage;
import page.ProductsPage;
import setup.BaseTest;

public class SearchProductTest extends BaseTest {

    LoggedOutHomePage loggedOutHomePage;
    ProductsPage productsPage;

    @Test(description = "Test Case 9: Search Product")
    public void searchProductTest() throws IOException, InterruptedException {
        loggedOutHomePage = new LoggedOutHomePage().open(LoggedOutHomePage.class);

        productsPage = loggedOutHomePage.getHeader().clickProductsButton();

        String productsUrl = productsPage.getCurrentUrl();
        Assert.assertTrue(productsUrl.endsWith("/products"), "Expected the Products page, got " + productsUrl);

        String searchTerm = "shirt";
        List<String> expectedNames = getExpectedProductNames(searchTerm);
        productsPage.fillSearchProductField(searchTerm);
        productsPage.clickSearchButton();

        Assert.assertEquals(productsPage.getSearchedProductsTitle().getText(), "SEARCHED PRODUCTS");

        List<WebElement> results = productsPage.getSearchedProducts();
        Assert.assertFalse(results.isEmpty(), "No products found for " + searchTerm);

        SoftAssert softAssert = new SoftAssert();
        List<String> actualNames = new ArrayList<>();
        for (WebElement product : results) {
            String name = product.getText();
            softAssert.assertTrue(product.isDisplayed(), "Hidden search result: " + name);
            softAssert.assertTrue(expectedNames.contains(name), "Unrelated product: " + name);
            actualNames.add(name);
        }
        softAssert.assertEquals(actualNames.stream().sorted().toList(), expectedNames.stream().sorted().toList(),
                "Search results for " + searchTerm);

        softAssert.assertAll();
    }

    private List<String> getExpectedProductNames(final String term) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://automationexercise.com/api/productsList"))
                .timeout(Duration.ofSeconds(20)).GET().build();
        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        Assert.assertEquals(response.statusCode(), 200, "Could not load the full product catalogue");
        JsonObject catalogue = JsonParser.parseString(response.body()).getAsJsonObject();
        Assert.assertEquals(catalogue.get("responseCode").getAsInt(), 200, "Product catalogue response code");

        List<String> names = new ArrayList<>();
        String searchTerm = term.toLowerCase(Locale.ROOT);
        for (JsonElement entry : catalogue.getAsJsonArray("products")) {
            JsonObject product = entry.getAsJsonObject();
            String name = product.get("name").getAsString();
            String category = product.getAsJsonObject("category").get("category").getAsString();
            if (name.toLowerCase(Locale.ROOT).contains(searchTerm) || category.toLowerCase(Locale.ROOT).contains(searchTerm)) {
                names.add(name);
            }
        }
        return names;
    }
}
