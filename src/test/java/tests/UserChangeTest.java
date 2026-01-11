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
import testdata.user.UserChangeData;
import testdata.user.UserRegisterData;
import utils.CleanupExtension;

import java.net.HttpURLConnection;

@Epic("StellarBurgerAPI")
@Feature("User")
@Story("[PATCH] Изменение пользователя")
public class UserChangeTest {
    @RegisterExtension
    static CleanupExtension cleanup = new CleanupExtension();

    @ParameterizedTest(name = "[{0}] → 200")
    @MethodSource("testdata.user.UserChangeData#validDataProvider")
    @DisplayName("Изменение авторизованного пользователя ")
    public void userChangeAuthorizedUserReturnsSuccess(String caseName, UserRequest userRequest, UserRequest newData) {
        String accessToken = UserSteps.registerUserSilently(userRequest).getStringField("accessToken");

        UserSteps.changeAuthorizedUser(accessToken, newData)
                .checkStatusCode(HttpURLConnection.HTTP_OK)
                .checkResponseIsCorrect("schemas/user/change/user-change-200.json")
                .checkBodyField("user.email"
                        , newData.getEmail() == null ? userRequest.getEmail() : newData.getEmail())
                .checkBodyField("user.name"
                        , newData.getName() == null ? userRequest.getName() : newData.getName());
    }

    @Test
    @DisplayName("Изменение не авторизованного пользователя [email и name] → 401")
    public void userChangeUnauthorizedUserReturnsUnauthorized(){
        UserRequest userRequest = UserRegisterData.generateRandomUserData();
        UserSteps.registerUserSilently(userRequest);

        UserSteps.changeUnauthorizedUser(UserChangeData.generateRandomUserData(true, true))
                .checkStatusCode(HttpURLConnection.HTTP_UNAUTHORIZED)
                .checkResponseIsCorrect("schemas/user/change/user-change-401.json");
    }
}
