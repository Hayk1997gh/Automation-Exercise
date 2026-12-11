package util;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.openqa.selenium.json.Json;

public class AccountApi {
    public static final String PASSWORD = "Tester123";
    private static final URI API_URL = URI.create("https://automationexercise.com/api/");
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    private final String email = "Tester-" + UUID.randomUUID() + "@yopmail.com";
    private boolean creationRejected;

    public String getEmail() {
        return email;
    }

    public void createAccount(final Map<String, String> details) {
        Response result = send("POST", "createAccount", details);
        if (result.code() != 201) {
            creationRejected = result.code() >= 400 && result.code() < 500;
            throw new IllegalStateException("Account creation failed: " + result);
        }
    }

    public void deleteAccount() {
        if (creationRejected) {
            return;
        }
        Response result = send("DELETE", "deleteAccount", Map.of());
        if (result.code() == 404 && ("Account not found!".equalsIgnoreCase(result.message())
                || "User not found!".equalsIgnoreCase(result.message()))) {
            return;
        }
        if (result.code() != 200) {
            throw new IllegalStateException("Account cleanup failed: " + result);
        }
    }

    private Response send(final String method, final String endpoint, final Map<String, String> details) {
        Map<String, String> fields = new HashMap<>(details);
        fields.put("email", email);
        fields.put("password", PASSWORD);
        String form = fields.entrySet().stream()
                .map(field -> field.getKey() + "=" + URLEncoder.encode(field.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest request = HttpRequest.newBuilder(API_URL.resolve(endpoint))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method(method, HttpRequest.BodyPublishers.ofString(form))
                .build();
        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (method.equals("POST") && status >= 400 && status < 500) {
                creationRejected = true;
            }
            if ((status < 200 || status >= 300) && !(status == 404 && method.equals("DELETE"))) {
                throw new IllegalStateException(endpoint + " returned HTTP " + status);
            }
            Map<String, Object> body = new Json().toType(response.body(), Json.MAP_TYPE);
            if (!(body.get("responseCode") instanceof Number code) || !(body.get("message") instanceof String message)) {
                throw new IllegalStateException(endpoint + " returned an invalid account response");
            }
            if (status == 404 && code.intValue() != 404) {
                throw new IllegalStateException(endpoint + " returned HTTP 404 with responseCode " + code);
            }
            return new Response(code.intValue(), message);
        } catch (IOException e) {
            throw new IllegalStateException("Could not reach " + endpoint, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during " + endpoint, e);
        }
    }

    private record Response(int code, String message) {
    }
}
