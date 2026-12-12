
package com.example.indus.Controller;

import org.springframework.web.bind.annotation.*;

import com.example.indus.Service.UserService;
import com.example.indus.Dto.UserDto;

@RestController
@RequestMapping("/api/users")    //Defines the common URL for this controller.
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerUser(@RequestBody UserDto userDto) {
        return userService.registerUser(userDto);
    }
}
