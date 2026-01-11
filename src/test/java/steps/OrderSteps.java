package steps;

import constants.IngredientEndpoints;
import constants.OrderEndpoints;
import io.qameta.allure.Step;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import model.request.OrderRequest;
import model.response.BaseResponse;
import utils.SpecFactory;

import static io.restassured.RestAssured.given;

public class OrderSteps {
    //Шаги, которые попадают в Allure

    @Step("Отправить POST запрос на создание заказа c авторизацией")
    public static BaseResponse createOrder(String bearer, OrderRequest body) {
        return doCreateOrderWithAuth(bearer, body, SpecFactory.DEFAULT);
    }
    @Step("Отправить POST запрос на создание заказа без авторизации")
    public static BaseResponse createOrder(OrderRequest body) {
        return doCreateOrderWithoutAuth(body, SpecFactory.DEFAULT);
    }

    @Step("Отправить GET запрос на получение заказов пользователя c авторизацией")
    public static BaseResponse getUserOrders(String bearer) {
        return doGetUserOrdersWithAuth(bearer, SpecFactory.DEFAULT);
    }

    @Step("Отправить GET запрос на получение заказов пользователя без авторизации")
    public static BaseResponse getUserOrders() {
        return doGetUserOrdersWithoutAuth(SpecFactory.DEFAULT);
    }

    //Шаги, которые не попадают в Allure
    public static BaseResponse createOrderSilently(String bearer, OrderRequest body) {
        return doCreateOrderWithAuth(bearer, body, SpecFactory.SILENT);
    }
    public static BaseResponse createOrderSilently(OrderRequest body) {
        return doCreateOrderWithoutAuth(body, SpecFactory.SILENT);
    }

    public static BaseResponse getIngredientsSilently() {
        return doGetIngredients(SpecFactory.DEFAULT);
    }

    //Методы для вызова API
    private static BaseResponse doCreateOrderWithAuth(String bearer, OrderRequest body, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .header("Authorization", bearer)
                .body(body, ObjectMapperType.GSON)
                .post(OrderEndpoints.CREATE);

        return new BaseResponse(response);
    }

    private static BaseResponse doCreateOrderWithoutAuth(OrderRequest body, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .body(body, ObjectMapperType.GSON)
                .post(OrderEndpoints.CREATE);

        return new BaseResponse(response);
    }

    private static BaseResponse doGetUserOrdersWithAuth(String bearer, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .header("Authorization", bearer)
                .get(OrderEndpoints.USER_ORDERS);

        return new BaseResponse(response);
    }

    private static BaseResponse doGetUserOrdersWithoutAuth(RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .get(OrderEndpoints.USER_ORDERS);

        return new BaseResponse(response);
    }

    private static BaseResponse doGetIngredients(RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .get(IngredientEndpoints.GET_INGREDIENTS);

        return new BaseResponse(response);
    }

}
