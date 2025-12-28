package testdata.order;

import model.request.OrderRequest;
import org.junit.jupiter.params.provider.Arguments;

import java.net.HttpURLConnection;
import java.util.List;
import java.util.stream.Stream;

public class OrderCreateData {

    public static OrderRequest from(List<String> ingredients, int count) {
        ingredients = ingredients.size() > count ? ingredients.subList(0, count) : ingredients;
        return OrderRequest.builder()
                .ingredients(ingredients)
                .build();
    }

    public static Stream<Arguments> authInvalidDataProvider() {
        return Stream.of(
                Arguments.of("без ингредиентов",
                        List.of(),
                        HttpURLConnection.HTTP_BAD_REQUEST),
                Arguments.of("c невалидным хешем ингредиента",
                        List.of("666666666666666666666666"),
                        HttpURLConnection.HTTP_INTERNAL_ERROR)
        );
    }

    public static Stream<Arguments> noAuthInvalidDataProvider() {
        return Stream.of(
                Arguments.of("без ингредиентов",
                        List.of(),
                        HttpURLConnection.HTTP_BAD_REQUEST),
                Arguments.of("c невалидным хешем ингредиента",
                        List.of("666666666666666666666666"),
                        HttpURLConnection.HTTP_INTERNAL_ERROR)
        );
    }
}
