package com.example.indus.Controller;

import com.example.indus.Service.WhatsAppService;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<String> sendMessage(@RequestBody Map<String, String> request) {
        String mobileNumber = request.get("mobileNumber");
        String message = request.get("message");

        if (mobileNumber == null || mobileNumber.isBlank() || message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body("mobileNumber and message are required");
        }

        return ResponseEntity.ok(whatsAppService.sendMessage(mobileNumber, message));
    }

    @PostMapping("/send-template")
    public ResponseEntity<String> sendTemplate(@RequestBody Map<String, Object> request) {
        Object mobileObj = request.get("mobileNumber");
        if (mobileObj == null || mobileObj.toString().isBlank()) {
            return ResponseEntity.badRequest().body("mobileNumber is required");
        }

        String mobileNumber = mobileObj.toString();
        String templateName = request.getOrDefault("templateName", "new_order_alert").toString();
        String languageCode = request.getOrDefault("languageCode", "en_US").toString();

        List<String> bodyParams = List.of();
        Object paramsObj = request.get("bodyParams");
        if (paramsObj instanceof List<?> rawList) {
            bodyParams = rawList.stream()
                    .map(item -> item != null ? item.toString() : "-")
                    .toList();
        }

        String result = whatsAppService.sendTemplateMessage(
                mobileNumber,
                templateName,
                languageCode,
                bodyParams
        );
        return ResponseEntity.ok(result);
    }
}