package com.example.bajaj;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {

        try {
            System.out.println("RUNNER STARTED 🔥");

            RestTemplate restTemplate = new RestTemplate();

            // 🔹 STEP 1: Generate Webhook
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> request = new HashMap<>();
            request.put("name", "PRIYANSH GOLWALKAR");       
            request.put("regNo", "ADT23SOCB0808");      
            request.put("email", "priyanshgolwalkar@gmail.com");      

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(url, request, Map.class);

            if (response.getBody() == null) {
                System.out.println("API response is NULL ❌");
                return;
            }

            Map body = response.getBody();
            System.out.println("FULL RESPONSE: " + body);

            String webhookUrl = (String) body.get("webhook");
            String accessToken = (String) body.get("accessToken");

            if (webhookUrl == null || accessToken == null) {
                System.out.println("Missing webhook/token ❌");
                return;
            }

            System.out.println("Webhook: " + webhookUrl);
            System.out.println("Token: " + accessToken);

            // 🔹 STEP 2: Decide Question (Odd/Even)
            String regNo = request.get("regNo");
            int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));
            boolean isOdd = lastTwoDigits % 2 != 0;

            String finalQuery;

            if (isOdd) {
                // ✅ QUESTION 1 (YOUR CASE IF REGNO ENDS WITH ODD)
                finalQuery =
                        "SELECT p.AMOUNT AS SALARY, " +
                        "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                        "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                        "d.DEPARTMENT_NAME " +
                        "FROM PAYMENTS p " +
                        "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                        "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                        "WHERE DAY(p.PAYMENT_TIME) != 1 " +
                        "ORDER BY p.AMOUNT DESC " +
                        "LIMIT 1";
            } else {
                // ✅ QUESTION 2 (for even regNo)
                finalQuery =
                        "SELECT e1.EMP_ID, " +
                        "e1.FIRST_NAME, " +
                        "e1.LAST_NAME, " +
                        "d.DEPARTMENT_NAME, " +
                        "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
                        "FROM EMPLOYEE e1 " +
                        "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
                        "LEFT JOIN EMPLOYEE e2 " +
                        "ON e1.DEPARTMENT = e2.DEPARTMENT " +
                        "AND e2.DOB > e1.DOB " +
                        "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
                        "ORDER BY e1.EMP_ID DESC";
            }

            System.out.println("Final SQL Query: " + finalQuery);

            // 🔹 STEP 3: Send Answer
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("finalQuery", finalQuery);

            HttpEntity<Map<String, String>> entity =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> result =
                    restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("FINAL RESPONSE: " + result.getBody());

        } catch (Exception e) {
            System.out.println("ERROR OCCURRED ❌");
            e.printStackTrace();
        }
    }
}