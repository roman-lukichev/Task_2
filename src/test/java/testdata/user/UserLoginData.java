package testdata.user;

import com.github.javafaker.Faker;
import model.request.UserRequest;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class UserLoginData {
    private static final Faker faker = new Faker();

    public static UserRequest from(String email, String password) {
        return UserRequest.builder()
                .email(email)
                .password(password)
                .build();
    }

    public static UserRequest from(UserRequest userRequest) {
        return userRequest.toBuilder().name(null).build();
    }

    public static Stream<Arguments> invalidDataProvider() {
        UserRequest userRequest = UserRegisterData.generateRandomUserData();
        return Stream.of(
                Arguments.of("с неверным password",
                        userRequest,
                        from(userRequest.getEmail(), faker.internet().password())),
                Arguments.of("с неверным email",
                        userRequest,
                        from(faker.internet().emailAddress(), userRequest.getPassword())),
                Arguments.of("без email",
                        userRequest,
                        from(null, userRequest.getPassword())),
                Arguments.of("без password",
                        userRequest,
                        from(userRequest.getEmail(), null))
        );
    }
}
