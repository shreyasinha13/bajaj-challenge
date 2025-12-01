package com.example.bajaj.bajaj_challenge.service;

import com.example.bajaj.bajaj_challenge.dto.WebhookRequest;
import com.example.bajaj.bajaj_challenge.dto.WebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void startProcess() {
        try {
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            WebhookRequest request = new WebhookRequest(
                    "Shreya Sinha",
                    "22BCE2644",
                    "shreyasinha1309@gmail.com");

            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                    url,
                    request,
                    WebhookResponse.class);

            WebhookResponse webhookResponse = response.getBody();
            if (webhookResponse == null) {
                System.out.println("❌ Failed to generate webhook!");
                return;
            }

            System.out.println("✅ Webhook generated: " + webhookResponse.getWebhook());
            System.out.println("✅ Access Token: " + webhookResponse.getAccessToken());

            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void submitSolution(String webhookUrl, String accessToken) {
        String finalQuery = "WITH HighEarners AS ( " +
                "    SELECT  " +
                "        e.EMP_ID, " +
                "        e.FIRST_NAME, " +
                "        e.LAST_NAME, " +
                "        e.DOB, " +
                "        e.DEPARTMENT AS DEPARTMENT_ID, " +
                "        d.DEPARTMENT_NAME, " +
                "        p.AMOUNT, " +
                "        FLOOR(DATEDIFF(CURDATE(), e.DOB) / 365.25) AS AGE " +
                "    FROM EMPLOYEE e " +
                "    JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "    JOIN ( " +
                "        SELECT EMP_ID, MAX(PAYMENT_TIME) AS LATEST_PAYMENT " +
                "        FROM PAYMENTS " +
                "        GROUP BY EMP_ID " +
                "    ) latest ON e.EMP_ID = latest.EMP_ID " +
                "    JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID AND p.PAYMENT_TIME = latest.LATEST_PAYMENT " +
                "    WHERE p.AMOUNT > 70000 " +
                ") " +
                "SELECT  " +
                "    DEPARTMENT_NAME, " +
                "    ROUND(AVG(AGE), 2) AS AVERAGE_AGE, " +
                "    GROUP_CONCAT( " +
                "        CONCAT(FIRST_NAME, ' ', LAST_NAME)  " +
                "        ORDER BY FIRST_NAME, LAST_NAME  " +
                "        SEPARATOR ', ' " +
                "    ) AS EMPLOYEE_LIST " +
                "FROM ( " +
                "    SELECT  " +
                "        DEPARTMENT_ID, " +
                "        DEPARTMENT_NAME, " +
                "        FIRST_NAME, " +
                "        LAST_NAME, " +
                "        AGE, " +
                "        ROW_NUMBER() OVER (PARTITION BY DEPARTMENT_ID ORDER BY FIRST_NAME, LAST_NAME) AS rn " +
                "    FROM HighEarners " +
                ") ranked " +
                "WHERE rn <= 10 " +
                "GROUP BY DEPARTMENT_ID, DEPARTMENT_NAME " +
                "ORDER BY DEPARTMENT_ID DESC;";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 🔑 Exactly as per requirement
        headers.set("Authorization", accessToken);

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> result = restTemplate.postForEntity(webhookUrl, entity, String.class);
            System.out.println("✅ Response: " + result.getStatusCode());
            System.out.println("✅ Body: " + result.getBody());
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            System.err.println("❌ Error: " + e.getStatusCode());
            System.err.println("❌ Response Body: " + e.getResponseBodyAsString());
            System.err.println("❌ Headers: " + e.getResponseHeaders());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
