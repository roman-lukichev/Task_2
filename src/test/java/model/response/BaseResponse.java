package model.response;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BaseResponse {
    private final Response response;

    public BaseResponse(Response response) {
        this.response = response;
    }

    public String getStringField(String fieldName){
        return response.jsonPath().getString(fieldName);
    }

    public int getStatusCode(){
        return response.getStatusCode();
    }

    public <T> List<T> getListField(String fieldName, Class<T> tClass){
        return response.jsonPath().getList(fieldName, tClass);
    }

    @Step("Проверить, что поле {field} = {expectedValue}")
    public BaseResponse checkBodyField(String field, Object expectedValue){
        response.then().body(field, equalTo(expectedValue));
        return this;
    }

    @Step("Проверить, что статус код = {expectedStatusCode}")
    public BaseResponse checkStatusCode(int expectedStatusCode){
        response.then().statusCode(expectedStatusCode);
        return this;
    }

    @Step("Проверить, что статус код не равен = {expectedStatusCode}")
    public BaseResponse checkStatusCodeNot(int expectedStatusCode){
        response.then().statusCode(not(expectedStatusCode));
        return this;
    }

    @Step("Проверить, что тело ответа соответствует ожидаемой структуре")
    public BaseResponse checkResponseIsCorrect(String schemaPath) {
        response.then().body(matchesJsonSchemaInClasspath(schemaPath));
        return this;
    }

    @Step("Проверить, что список значений [{fieldName}] соответствует ожидаемому списку")
    public <T> BaseResponse checkListFieldEquals(String fieldName, Class<T> tClass, List<T> compareList){
        List<T> actualList = response.jsonPath().getList(fieldName, tClass);
        assertThat(actualList, equalTo(compareList));
        return this;
    }

    public Response getResponse() {
        return response;
    }
}

