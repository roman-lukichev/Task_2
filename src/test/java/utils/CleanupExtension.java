package utils;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import steps.UserSteps;

import java.net.HttpURLConnection;
import java.util.HashSet;
import java.util.Set;

public class CleanupExtension implements AfterEachCallback {
    private static final Set<String> users = new HashSet<>();

    public static void addUserToDeletionList(int statusCode, String bearer) {
        if(HttpURLConnection.HTTP_OK == statusCode){
            users.add(bearer);
        }
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) throws Exception {
        users.forEach(UserSteps::deleteUserSilently);
        users.clear();
    }
}
