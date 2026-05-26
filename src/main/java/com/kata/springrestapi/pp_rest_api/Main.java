package com.kata.springrestapi.pp_rest_api;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

public class Main {

    private static final String BASE_URL = "http://94.198.50.185:7081/api/users";

    public static void main(String[] args) {

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        System.out.println("=== ШАГ 1: Получение всех пользователей ===");

        ResponseEntity<String> getResponse = restTemplate.exchange(
                BASE_URL,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        System.out.println("Статус: " + getResponse.getStatusCode());
        System.out.println("Тело ответа: " + getResponse.getBody());

        System.out.println("\n=== ШАГ 2: Извлечение session id ===");

        List<String> cookies = getResponse.getHeaders().get("set-cookie");
        String sessionId = null;

        if (cookies != null) {
            for (String cookie : cookies) {
                System.out.println("Cookie: " + cookie);
                if (cookie.contains("JSESSIONID")) {
                    sessionId = cookie.split(";")[0]; // "JSESSIONID=abc123"
                    break;
                }
            }
        }

        if (sessionId == null) {
            System.out.println("ВНИМАНИЕ: session id не найден! Проверьте заголовки ответа.");
            System.out.println("Все заголовки: " + getResponse.getHeaders());
            return;
        }

        System.out.println("Session ID: " + sessionId);

        headers.add("Cookie", sessionId);

        System.out.println("\n=== ШАГ 3: Добавление пользователя James Brown (id=3) ===");

        User newUser = new User(3L, "James", "Brown", (byte) 30);

        HttpEntity<User> postEntity = new HttpEntity<>(newUser, headers);

        ResponseEntity<String> postResponse = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                postEntity,
                String.class
        );

        System.out.println("Статус: " + postResponse.getStatusCode());
        System.out.println("Часть кода #1: " + postResponse.getBody());

        System.out.println("\n=== ШАГ 4: Изменение пользователя → Thomas Shelby (id=3) ===");

        User updatedUser = new User(3L, "Thomas", "Shelby", (byte) 30);

        HttpEntity<User> putEntity = new HttpEntity<>(updatedUser, headers);

        ResponseEntity<String> putResponse = restTemplate.exchange(
                BASE_URL,
                HttpMethod.PUT,
                putEntity,
                String.class
        );

        System.out.println("Статус: " + putResponse.getStatusCode());
        System.out.println("Часть кода #2: " + putResponse.getBody());

        System.out.println("\n=== ШАГ 5: Удаление пользователя с id=3 ===");

        HttpEntity<Void> deleteEntity = new HttpEntity<>(headers);

        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                BASE_URL + "/3",
                HttpMethod.DELETE,
                deleteEntity,
                String.class
        );

        System.out.println("Статус: " + deleteResponse.getStatusCode());
        System.out.println("Часть кода #3: " + deleteResponse.getBody());

        System.out.println("\n=== ИТОГОВЫЙ КОД ===");
        String part1 = postResponse.getBody() != null ? postResponse.getBody() : "";
        String part2 = putResponse.getBody() != null ? putResponse.getBody() : "";
        String part3 = deleteResponse.getBody() != null ? deleteResponse.getBody() : "";

        String finalCode = part1 + part2 + part3;
        System.out.println("Итоговый код: " + finalCode);
        System.out.println("Длина кода: " + finalCode.length() + " символов");
    }
}
