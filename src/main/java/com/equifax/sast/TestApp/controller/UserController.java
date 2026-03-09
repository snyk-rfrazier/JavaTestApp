package com.equifax.sast.TestApp.controller;

import com.equifax.sast.TestApp.model.CreatedUserResp;
import com.equifax.sast.TestApp.model.User;
import com.equifax.sast.TestApp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.regex.Pattern;

@Controller
@RequestMapping("/api/users")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.restTemplate = new RestTemplate();
    }

    @PostMapping("/weak-create")
    public ResponseEntity<CreatedUserResp> weakCreateUser(@RequestParam(name="orgId") String orgId, @RequestBody User user) {
        log.info("Received request {}", user.toString());
        sendNotification(user, orgId);
        int affectedRows = userRepository.weakSaveUser(user);
        if (affectedRows == 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CreatedUserResp("Failed to create user: " + user.getUsername()));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreatedUserResp("Successfully created user: " + user.getUsername()));
    }

    @PostMapping("/strong-create")
    public ResponseEntity<CreatedUserResp> StrongCreateUser(@RequestParam(name="orgId") String orgId, @RequestBody User user) {
        Pattern pattern = Pattern.compile("^[a-zA-Z0-9]+$");
        if(user.getUsername().isBlank() ||
                user.getPassword().isBlank() ||
                orgId.isBlank() ||
                !pattern.matcher(user.getUsername()).matches() ||
                !pattern.matcher(user.getPassword()).matches() ||
                !pattern.matcher(orgId).matches()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CreatedUserResp("Malformed username or password"));
        }

        sendNotification(user, orgId);
        int affectedRows = userRepository.parameterizedSaveUser(user);
        if (affectedRows == 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CreatedUserResp("Failed to create user: " + user.getUsername()));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreatedUserResp("Successfully created user: " + user.getUsername()));
    }

    @GetMapping("/weak-greeting")
    public String weakGreeting(@RequestParam(name="name") String name, Model model) {
        model.addAttribute("name", name);
        return "greeting";
    }

    @GetMapping("/strong-greeting")
    public String strongGreeting(@RequestParam(name="name") String name, Model model) {
        Pattern pattern = Pattern.compile("^[a-zA-Z]+$");
        if(name.isBlank() || !pattern.matcher(name).matches()) {
            model.addAttribute("errorMessage", "Invalid name.");
        } else {
            model.addAttribute("name", name);
        }
        return "greeting";
    }

    @PostMapping("/weak-record")
    public ResponseEntity<CreatedUserResp> weakRecordUser(@RequestBody User user) {
        LocalDate date = LocalDate.now();
        if (writeFile("New user " + user.getUsername() + " recorded at " + date)) {
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CreatedUserResp("Successfully recorded user: " + user.getUsername()));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreatedUserResp("Failed to record user: " + user.getUsername()));
    }

    private void sendNotification(User user, String orgId) {
        final String url = "http://mywebsite.com/webhook/org/" + orgId;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<User> requestEntity = new HttpEntity<>(user, headers);

        try {
            restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
        } catch (final Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private boolean writeFile(String content)  {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter("test.txt", true));
            writer.write(content);
            writer.newLine();
            return true;
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return false;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
    }

}