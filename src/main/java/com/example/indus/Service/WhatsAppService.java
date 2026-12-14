package com.example.indus.Service;

import com.example.indus.Config.WhatsAppConfig;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class WhatsAppService {

    private final WhatsAppConfig config;
    private final RestTemplate restTemplate;

    public WhatsAppService(WhatsAppConfig config) {
        this.config = config;
        this.restTemplate = new RestTemplate();
    }

    public String sendTemplateMessage(String mobileNumber,
                                      String templateName,
                                      String languageCode,
                                      java.util.List<String> bodyParams) {
        String url = "https://graph.facebook.com/v23.0/"
                + config.getPhoneNumberId() + "/messages";

        String formattedNumber = mobileNumber.replaceAll("[^0-9]", "");
        if (formattedNumber.length() == 10) {
            formattedNumber = "91" + formattedNumber;
        }

        java.util.Map<String, Object> languageMap = new java.util.HashMap<>();
        languageMap.put("code", languageCode);

        java.util.Map<String, Object> templateMap = new java.util.HashMap<>();
        templateMap.put("name", templateName);
        templateMap.put("language", languageMap);

        if (bodyParams != null && !bodyParams.isEmpty()) {
            java.util.List<java.util.Map<String, Object>> parameters = new java.util.ArrayList<>();
            for (String val : bodyParams) {
                java.util.Map<String, Object> paramMap = new java.util.HashMap<>();
                paramMap.put("type", "text");
                paramMap.put("text", val != null && !val.isBlank() ? val : "-");
                parameters.add(paramMap);
            }

            java.util.Map<String, Object> bodyComponent = new java.util.HashMap<>();
            bodyComponent.put("type", "body");
            bodyComponent.put("parameters", parameters);
            templateMap.put("components", java.util.List.of(bodyComponent));
        }

        java.util.Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", formattedNumber);
        payload.put("type", "template");
        payload.put("template", templateMap);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(config.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);

        var request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);
            return response.getBody();
        } catch (HttpClientErrorException ex) {
            System.err.println("WhatsApp Template Error: " + ex.getResponseBodyAsString());
            return ex.getResponseBodyAsString();
        }
    }

    public String sendMessage(String mobileNumber, String message) {

        String url = "https://graph.facebook.com/v23.0/"
                + config.getPhoneNumberId() + "/messages";

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(config.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "to", mobileNumber,
                "type", "text",
                "text", Map.of(
                        "body", message
                )
        );

        var request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        url, request, String.class
                );

        return response.getBody();
    }
}