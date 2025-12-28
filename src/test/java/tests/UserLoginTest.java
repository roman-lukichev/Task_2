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
import testdata.user.UserLoginData;
import testdata.user.UserRegisterData;
import utils.CleanupExtension;

import java.net.HttpURLConnection;

@Epic("StellarBurgerAPI")
@Feature("User")
@Story("[POST] Авторизация пользователя")
public class UserLoginTest {
    @RegisterExtension
    static CleanupExtension cleanup = new CleanupExtension();

    @Test
    @DisplayName("Авторизация пользователя с валидными данными → 200")
    public void userLoginValidDataReturnsSuccess(){
        UserRequest userRequest = UserRegisterData.generateRandomUserData();
        UserSteps.registerUserSilently(userRequest);

        UserSteps.loginUser(UserLoginData.from(userRequest))
                .checkStatusCode(HttpURLConnection.HTTP_OK)
                .checkResponseIsCorrect("schemas/user/login/user-login-200.json");
    }

    @ParameterizedTest(name = "{0} → 401")
    @MethodSource("testdata.user.UserLoginData#invalidDataProvider")
    @DisplayName("Авторизация пользователя ")
    public void userRegisterUniqueValidDataReturnsUnauthorized(String caseName,
                                                          UserRequest userRegisterRequest,
                                                          UserRequest userLoginRequest){
        UserSteps.registerUserSilently(userRegisterRequest);
        UserSteps.loginUser(userLoginRequest)
                .checkStatusCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .checkResponseIsCorrect("schemas/user/login/user-login-401.json");
    }
}
