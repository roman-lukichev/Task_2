package steps;

import constants.UserEndpoints;
import io.restassured.mapper.ObjectMapperType;
import model.request.UserRequest;
import model.response.BaseResponse;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import utils.CleanupExtension;
import utils.SpecFactory;

import static io.restassured.RestAssured.given;

public class UserSteps {
    //Шаги, которые попадают в Allure
    @Step("Отправить POST запрос на регистрацию пользователя c email {body.email}, password {body.password}, name {body.name}")
    public static model.response.BaseResponse registerUser(UserRequest body) {
        return doRegisterUser(body, SpecFactory.DEFAULT);
    }

    @Step("Отправить POST запрос на логин пользователя c email {body.email}, password {body.password}")
    public static model.response.BaseResponse loginUser(UserRequest body) {
        return doLoginUser(body, SpecFactory.DEFAULT);
    }

    @Step("Отправить PATCH запрос на изменение авторизованного пользователя")
    public static model.response.BaseResponse changeAuthorizedUser(String bearer, UserRequest body) {
        return doChangeAuthorizedUser(bearer, body, SpecFactory.DEFAULT);
    }

    @Step("Отправить PATCH запрос на изменение не авторизованного пользователя")
    public static model.response.BaseResponse changeUnauthorizedUser(UserRequest body) {
        return doChangeUnauthorizedUser(body, SpecFactory.DEFAULT);
    }


    //Шаги, которые не попадают в Allure
    public static model.response.BaseResponse registerUserSilently(UserRequest body) {
        return doRegisterUser(body, SpecFactory.SILENT);
    }

    public static model.response.BaseResponse deleteUserSilently(String bearer) {
        return doDeleteUser(bearer, SpecFactory.SILENT);
    }


    //Методы для вызова API
    private static BaseResponse doRegisterUser(UserRequest body, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .body(body, ObjectMapperType.GSON)
                .post(UserEndpoints.REGISTRATION);

        BaseResponse baseResponse = new BaseResponse(response);

        CleanupExtension.addUserToDeletionList(
                baseResponse.getStatusCode()
                ,baseResponse.getStringField("accessToken"));

        return baseResponse;
    }

    private static BaseResponse doLoginUser(UserRequest body, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .body(body, ObjectMapperType.GSON)
                .post(UserEndpoints.LOGIN);

        return new BaseResponse(response);
    }

    private static BaseResponse doChangeAuthorizedUser(String bearer, UserRequest body, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .header("Authorization", bearer)
                .body(body, ObjectMapperType.GSON)
                .patch(UserEndpoints.CHANGE_USER);
        return new BaseResponse(response);
    }

    private static BaseResponse doChangeUnauthorizedUser(UserRequest body, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .body(body, ObjectMapperType.GSON)
                .patch(UserEndpoints.CHANGE_USER);
        return new BaseResponse(response);
    }

    private static BaseResponse doDeleteUser(String bearer, RequestSpecification spec) {
        Response response = given()
                .spec(spec)
                .header("Authorization", bearer)
                .delete(UserEndpoints.DELETION);
        return new BaseResponse(response);
    }

}
