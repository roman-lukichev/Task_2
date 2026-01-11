package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import model.request.UserRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import steps.UserSteps;
import testdata.user.UserRegisterData;
import utils.CleanupExtension;

import java.net.HttpURLConnection;

@Epic("StellarBurgerAPI")
@Feature("User")
@Story("[POST] Создание пользователя")
public class UserRegisterTest {
    @RegisterExtension
    static CleanupExtension cleanup = new CleanupExtension();

    @Test
    @DisplayName("Создание пользователя с валидными данными → 200")
    public void userRegisterUniqueValidDataReturnsSuccess(){
        UserRequest userRequest = UserRegisterData.generateRandomUserData();
        UserSteps.registerUser(userRequest)
                .checkStatusCode(HttpURLConnection.HTTP_OK)
                .checkResponseIsCorrect("schemas/user/register/user-register-200.json")
                .checkBodyField("user.email", userRequest.getEmail())
                .checkBodyField("user.name", userRequest.getName());
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован → 403")
    public void userRegisterExistingUserReturnsForbidden(){
        UserRequest userRequest = UserRegisterData.generateRandomUserData();
        UserSteps.registerUserSilently(userRequest);
        UserSteps.registerUser(userRequest)
                .checkStatusCode(HttpURLConnection.HTTP_FORBIDDEN)
                .checkResponseIsCorrect("schemas/user/register/user-register-403.json");
    }

    @ParameterizedTest(name = "{0} → 403")
    @MethodSource("testdata.user.UserRegisterData#invalidDataProvider")
    @DisplayName("Создание пользователя без обязательного поля")
    public void userRegisterUniqueValidDataReturnsSuccess(String caseName, UserRequest userRequest){
        UserSteps.registerUser(userRequest)
                .checkStatusCode(HttpURLConnection.HTTP_FORBIDDEN)
                .checkResponseIsCorrect("schemas/user/register/user-register-403.json");
    }
}
