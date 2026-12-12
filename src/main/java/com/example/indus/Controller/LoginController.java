
package com.example.indus.Controller;

import org.springframework.web.bind.annotation.*;

import com.example.indus.Service.LoginService;
import com.example.indus.Dto.LoginRequest;
import com.example.indus.Dto.LoginResponse;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody LoginRequest loginRequest) {

        return loginService.loginUser(loginRequest);
    }
}
