package com.example.indus.Service;

import com.example.indus.Config.WhatsAppConfig;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static jdk.javadoc.internal.doclets.formats.html.markup.HtmlStyle.parameters;

@Service
public class WhatsAppService {

    private final WhatsAppConfig config;
    private final RestTemplate restTemplate;

    public WhatsAppService(WhatsAppConfig config) {
        this.config = config;
        this.restTemplate = new RestTemplate();
    }

    public String sendNewOrderAlert(String ownerMobileNumber,
                                    String languageCode,
                                    String orderId,
                                    String orderStatus,
                                    String orderDate,
                                    String paymentInfo,
                                    String customerName,
                                    String customerPhone,
                                    String orderedItems) {
        List<String> bodyParams = List.of(
                orderId != null ? orderId : "-",
                orderStatus != null ? orderStatus : "-",
                orderDate != null ? orderDate : "-",
                paymentInfo != null ? paymentInfo : "-",
                customerName != null ? customerName : "-",
                customerPhone != null ? customerPhone : "-",
                orderedItems != null ? orderedItems : "-"
        );

        return sendTemplateMessage(
                ownerMobileNumber,
                "new_order_alert",
                languageCode,
                bodyParams
        );
    }

    public String sendTemplateMessage(String mobileNumber,
                                      String templateName,
                                      String languageCode,
                                      List<String> bodyParams) {
        String url = "https://graph.facebook.com/v23.0/"
                + config.getPhoneNumberId() + "/messages";

        String formattedNumber = mobileNumber != null
                ? mobileNumber.replaceAll("[^0-9]", "")
                : "";
        if (formattedNumber.length() == 10) {
            formattedNumber = "91" + formattedNumber;
        }

        Map<String, Object> languageMap = new HashMap<>();
        languageMap.put("code", languageCode);

        Map<String, Object> templateMap = new HashMap<>();
        templateMap.put("name", templateName);
        templateMap.put("language", languageMap);

        if (bodyParams != null && !bodyParams.isEmpty()) {
            List parameters = new ArrayList<>();
            for (String val : bodyParams) {
                var paramMap = new HashMap<String, Object>();
                paramMap.put("type", "text");
                paramMap.put("text", val != null && !val.isBlank() ? val : "-");
                parameters.add(paramMap);
            }

            var bodyComponent = new HashMap<String, Object>();
            bodyComponent.put("type", "body");
            bodyComponent.put("parameters", parameters);
            templateMap.put("components", List.of(bodyComponent));
        }
        Map<String, Object> payload = new HashMap<>();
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
                restTemplate.postForEntity(url, request, String.class);

        return response.getBody();
    }
}