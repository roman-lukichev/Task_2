package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import steps.OrderSteps;
import steps.UserSteps;
import testdata.order.OrderCreateData;
import testdata.user.UserRegisterData;
import utils.CleanupExtension;

import java.net.HttpURLConnection;
import java.util.List;

@Epic("StellarBurgerAPI")
@Feature("Order")
@Story("[POST] Создание заказа")
public class OrderCreateTest {
    private static List<String> ingredients;

    @RegisterExtension
    static CleanupExtension cleanup = new CleanupExtension();

    @BeforeAll
    public static void beforeAll() {
        ingredients = OrderSteps.getIngredientsSilently().getListField("data._id", String.class);
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и корректными данными → 200")
    public void orderCreateAuthorizedUserValidDataReturnsSuccess() {
        String accessToken = UserSteps.registerUserSilently(UserRegisterData.generateRandomUserData()).getStringField("accessToken");

        OrderSteps.createOrder(accessToken, OrderCreateData.from(ingredients, 3))
                .checkStatusCode(HttpURLConnection.HTTP_OK)
                .checkResponseIsCorrect("schemas/order/create_order/authUser-order-create-200.json");
    }

    @Test
    @DisplayName("Создание заказа без авторизации и корректными данными → Error")
    public void orderCreateUnauthorizedUserValidDataReturnsError() {
        OrderSteps.createOrder(OrderCreateData.from(ingredients, 3))
                .checkStatusCodeNot(HttpURLConnection.HTTP_OK);
    }

    @ParameterizedTest(name = "[{0}] → {2}")
    @MethodSource("testdata.order.OrderCreateData#authInvalidDataProvider")
    @DisplayName("Создание заказа с авторизацией ")
    public void orderCreateAuthorizedUserInvalidData(String caseName, List<String> ingredients, int statusCode) {
        String accessToken = UserSteps.registerUserSilently(UserRegisterData.generateRandomUserData()).getStringField("accessToken");

        OrderSteps.createOrder(accessToken, OrderCreateData.from(ingredients, 3))
                .checkStatusCode(statusCode);
    }

    @ParameterizedTest(name = "[{0}] → {2}")
    @MethodSource("testdata.order.OrderCreateData#noAuthInvalidDataProvider")
    @DisplayName("Создание заказа без авторизации ")
    public void orderCreateUnauthorizedUserInvalidData(String caseName, List<String> ingredients, int statusCode) {
        OrderSteps.createOrder(OrderCreateData.from(ingredients, 3))
                .checkStatusCode(statusCode);
    }

}
