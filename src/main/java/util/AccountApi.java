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

import com.google.gson.Gson;

public class AccountApi {
    private static final URI API_URL = URI.create("https://automationexercise.com/api/");
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final Gson JSON = new Gson();

    private final String email = "Tester-" + UUID.randomUUID() + "@yopmail.com";
    private final String password = UUID.randomUUID().toString();

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void createAccount(final Map<String, String> details) {
        HttpResponse<String> response = send("POST", "createAccount", details);
        int status = response.statusCode();
        int code = isHttpSuccess(status) ? readResponse(response).responseCode() : status;
        if (code != 201) {
            throw new IllegalStateException("Account creation failed (HTTP " + status + ", code " + code + ")");
        }
    }

    public void deleteAccount() {
        HttpResponse<String> response = send("DELETE", "deleteAccount", Map.of());
        int status = response.statusCode();
        if (status != 200) {
            throw new IllegalStateException("deleteAccount returned HTTP " + status);
        }

        Response result = readResponse(response);
        if (result.responseCode() == 200 || result.accountNotFound()) {
            return;
        }
        throw new IllegalStateException("Account cleanup failed (HTTP " + status + "): " + result);
    }

    private HttpResponse<String> send(final String method, final String endpoint, final Map<String, String> details) {
        HttpRequest request = buildRequest(method, endpoint, details);
        try {
            return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException("Could not reach " + endpoint, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during " + endpoint, e);
        }
    }

    private HttpRequest buildRequest(final String method, final String endpoint, final Map<String, String> details) {
        Map<String, String> fields = new HashMap<>(details);
        fields.put("email", email);
        fields.put("password", password);
        String form = fields.entrySet().stream()
                .map(field -> field.getKey() + "=" + URLEncoder.encode(field.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return HttpRequest.newBuilder(API_URL.resolve(endpoint))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method(method, HttpRequest.BodyPublishers.ofString(form))
                .build();
    }

    private boolean isHttpSuccess(final int status) {
        return status >= 200 && status < 300;
    }

    private Response readResponse(final HttpResponse<String> response) {
        return JSON.fromJson(response.body(), Response.class);
    }

    private record Response(int responseCode, String message) {
        boolean accountNotFound() {
            return responseCode == 404 && "Account not found!".equals(message);
        }
    }
}
