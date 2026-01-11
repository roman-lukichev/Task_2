package testdata.user;

import com.github.javafaker.Faker;
import model.request.UserRequest;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

public class UserRegisterData {
    private static final Faker faker = new Faker();

    public static UserRequest generateRandomUserData() {
        return UserRequest.builder()
                .email(faker.internet().emailAddress())
                .password("123123")
                .name(faker.name().firstName())
                .build();
    }

    public static Stream<Arguments> invalidDataProvider() {
        return Stream.of(
                Arguments.of("email",
                        generateRandomUserData().toBuilder().email(null).build()),
                Arguments.of("password",
                        generateRandomUserData().toBuilder().password(null).build()),
                Arguments.of("name",
                        generateRandomUserData().toBuilder().name(null).build())
        );
    }
}
