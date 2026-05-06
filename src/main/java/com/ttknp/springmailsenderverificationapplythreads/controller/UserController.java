package com.ttknp.springmailsenderverificationapplythreads.controller;

import com.ttknp.springmailsenderverificationapplythreads.entities.ResRegister;
import com.ttknp.springmailsenderverificationapplythreads.entities.User;
import com.ttknp.springmailsenderverificationapplythreads.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(value = {"/user","/users"})
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(value = "/register")
    private ResponseEntity<ResRegister> register(@RequestBody User user, HttpServletRequest request) {
        String siteURLForVerify = getSiteURL(request);
        siteURLForVerify += "/user/register";
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(userService.registerAndSendVerifyMail(user,siteURLForVerify));
    }


    @GetMapping(value = "/register/verify") // req as => api/user/register/verify?code=7462ceae01814d2e8fe047a049f28ed869c17fa1fd394ea3ba4b157f48b85144
    private ResponseEntity<ResRegister> verify(@RequestParam String code) {
        log.debug("code ={},", code);
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(userService.verifyEmailByCode(code));
    }

    @GetMapping(value = "/reads")
    private ResponseEntity<List<User>> reads() {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(userService.getUsers());
    }

    private String getSiteURL(HttpServletRequest request) {
        String siteURL = request.getRequestURL().toString();
        // i set server.servlet.context-path=/api on prop file so request.getServletPath() return http://locahost:8080/api/
        return siteURL.replace(request.getServletPath(), "");
    }
}
