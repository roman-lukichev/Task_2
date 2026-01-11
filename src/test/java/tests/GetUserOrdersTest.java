package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import model.response.BaseResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.RegisterExtension;
import steps.OrderSteps;
import steps.UserSteps;
import testdata.order.OrderCreateData;
import testdata.user.UserRegisterData;
import utils.CleanupExtension;

import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.List;

@Epic("StellarBurgerAPI")
@Feature("Order")
@Story("[GET] Получение заказов пользователя")
public class GetUserOrdersTest {
    private static List<String> ingredients;
    private List<String> ordersId = new ArrayList<>();
    private String accessToken;

    @RegisterExtension
    static CleanupExtension cleanup = new CleanupExtension();

    @BeforeAll
    public static void beforeAll() {
        ingredients = OrderSteps.getIngredientsSilently().getListField("data._id", String.class);
    }

    @BeforeEach
    public void beforeEach() {
        accessToken = UserSteps.registerUserSilently(UserRegisterData.generateRandomUserData()).getStringField("accessToken");

        for(int i = 0; i < 3; i++){
            BaseResponse order = OrderSteps.createOrderSilently(accessToken, OrderCreateData.from(ingredients, 3));
            String orderId = order.getStringField("order._id");
            ordersId.add(orderId);
        }
    }

    @AfterEach
    public void afterEach() {
        ordersId.clear();
    }

    @Test
    @DisplayName("Получение заказов пользователя с авторизацией → 200")
    public void getUserOrdersAuthorizedUserReturnsSuccess() {
        OrderSteps.getUserOrders(accessToken)
                .checkStatusCode(HttpURLConnection.HTTP_OK)
                .checkResponseIsCorrect("schemas/order/get_user_orders/get-user-orders-200.json")
                .checkListFieldEquals("orders._id", String.class, ordersId);
    }

    @Test
    @DisplayName("Получение заказов пользователя без авторизации → 401")
    public void getUserOrdersUnauthorizedUserReturns401() {
        OrderSteps.getUserOrders()
                .checkStatusCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .checkResponseIsCorrect("schemas/order/get_user_orders/get-user-orders-noAuth-401.json");
    }

}
