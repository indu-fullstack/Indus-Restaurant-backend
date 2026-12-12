
package com.example.indus.Controller;

import com.example.indus.Service.WhatsAppService;
import org.springframework.web.bind.annotation.*;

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
}
