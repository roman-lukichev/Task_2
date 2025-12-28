package testdata.user;

import com.github.javafaker.Faker;
import model.request.UserRequest;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class UserChangeData {
    private static final Faker faker = new Faker();

    public static UserRequest generateRandomUserData(boolean email, boolean name) {
        return UserRequest.builder()
                .email(email ? faker.internet().emailAddress() : null)
                .name(name ? faker.name().fullName() : null)
                .build();
    }

    public static Stream<Arguments> validDataProvider() {
        UserRequest userRequest = UserRegisterData.generateRandomUserData();
        return Stream.of(
                Arguments.of("email",
                        userRequest,
                        generateRandomUserData(true, false)),
                Arguments.of("name",
                        userRequest,
                        generateRandomUserData(false, true)),
                Arguments.of("email и name",
                        userRequest,
                        generateRandomUserData(true, true))
        );
    }
}
