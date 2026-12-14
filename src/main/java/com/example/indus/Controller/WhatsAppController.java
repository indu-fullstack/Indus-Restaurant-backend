package com.example.indus.Controller;

import com.example.indus.Service.WhatsAppService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/whatsapp")
public class WhatsAppController {

    private final WhatsAppService whatsAppService;

    public WhatsAppController(WhatsAppService whatsAppService) {
        this.whatsAppService = whatsAppService;
    }

    @PostMapping("/send")
    public String sendMessage(@RequestBody Map<String, String> request) {

        String mobileNumber = request.get("mobileNumber");
        String message = request.get("message");

        return whatsAppService.sendMessage(mobileNumber, message);
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/send-template")
    public String sendTemplate(@RequestBody Map<String, Object> request) {

        String mobileNumber = (String) request.get("mobileNumber");
        String templateName = request.getOrDefault("templateName", "new_order_alert").toString();
        String languageCode = request.getOrDefault("languageCode", "en_US").toString();

        List<String> bodyParams = List.of();
        Object paramsObj = request.get("bodyParams");
        if (paramsObj instanceof List<?> rawList) {
            bodyParams = rawList.stream()
                    .map(item -> item != null ? item.toString() : "")
                    .toList();
        }

        return whatsAppService.sendTemplateMessage(
                mobileNumber,
                templateName,
                languageCode,
                bodyParams
        );
    }
}