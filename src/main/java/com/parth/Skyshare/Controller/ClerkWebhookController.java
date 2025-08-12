package com.parth.Skyshare.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parth.Skyshare.DTO.ProfileDto;
import com.parth.Skyshare.services.ProfileServices;
import com.parth.Skyshare.services.UserCreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class ClerkWebhookController {

    private final UserCreditService userCreditService;

    private final ProfileServices profileServices;

    @Value("${clerk.webhook.secret}")
    private String clerkWebhookSecret;// This should be injected or set from properties

    @PostMapping("/clerk")
    public ResponseEntity<?> handleWebhook(@RequestHeader("svix-id") String svixId,
                                           @RequestHeader("svix-signature") String svixSignature,
                                           @RequestHeader("svix-timestamp") String svixTimestamp,
                                           @RequestBody String payload) {

        try{
            boolean isVaild = verifyWebhookSignature(svixId, svixSignature, svixTimestamp, payload);
            if(!isVaild){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
            }
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(payload);

            String eventType = rootNode.path("type").asText();

            switch (eventType){
                case "user.created":
                    handleUserCreatedEvent(rootNode.path("data"));
                    break;
                case "user.updated":
                    handleUserUpdatedEvent(rootNode.path("data"));
                    break;
                case "user.deleted":
                    handleUserDeletedEvent(rootNode.path("data"));
                    break;
            }
            return ResponseEntity.ok().build();
        }catch (Exception e){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,e.getMessage());
        }
    }
    //user deleted  method
    private void handleUserDeletedEvent(JsonNode data) {
        String clerkId = data.path("id").asText(); // Extract user ID
        profileServices.deleteProfile(clerkId);
    }

    //update user method
    private void handleUserUpdatedEvent(JsonNode data) {
        String clerkId = data.path("id").asText(); // Extract user ID
        String email = "";
        JsonNode emailAddress = data.path("email_addresses");
        if(emailAddress.isArray() && emailAddress.size() > 0) {
            email = emailAddress.get(0).path("email").asText(); // Extract first email address
        }
        String firstName = data.path("first_name").asText();
        String lastName = data.path("last_name").asText();
        String photoUrl = data.path("image_url").asText();

        ProfileDto updatedProfile = ProfileDto.builder()
                .clerkId(clerkId)
                .email(email)
                .firstname(firstName)
                .lastname(lastName)
                .photoUrl(photoUrl)
                .build();
        updatedProfile = profileServices.updateProfile(updatedProfile);
        if(updatedProfile == null) {
            handleUserCreatedEvent(data);
        }
    }

    //    create user method
    private void handleUserCreatedEvent(JsonNode data) {
        String clerkId = data.path("id").asText(); // Extract user ID
        String email ="";
        JsonNode emailAddress = data.path("email_addresses");
        if(emailAddress.isArray() && emailAddress.size() > 0) {
            email = emailAddress.get(0).path("email").asText(); // Extract first email address
        }

        String firstName = data.path("first_name").asText();
        String lastName = data.path("last_name").asText();
        String photoUrl = data.path("image_url").asText();

        ProfileDto newProfile = ProfileDto.builder()
                .clerkId(clerkId)
                .email(email)
                .firstname(firstName)
                .lastname(lastName)
                .photoUrl(photoUrl)
                .build();
        profileServices.createProfile(newProfile);

        userCreditService.createUserCredit(clerkId); // Create initial credits for the user

    }

    private boolean verifyWebhookSignature(String svixId, String svixSignature, String svixTimestamp, String payload) {

        return true; // Placeholder, implement actual verification logic
    }
}
