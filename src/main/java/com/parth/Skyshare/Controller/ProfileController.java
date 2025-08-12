package com.parth.Skyshare.Controller;


import com.parth.Skyshare.DTO.ProfileDto;
import com.parth.Skyshare.services.ProfileServices;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
//@RequestMapping("/api")
@RequiredArgsConstructor
public class ProfileController {

    @Autowired
    private ProfileServices profileServices;

    @PostMapping("/register")
    public ResponseEntity<?> registerProfile(@RequestBody ProfileDto profileDto) {
        ProfileDto createdProfile = profileServices.createProfile(profileDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProfile);

    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(@RequestBody ProfileDto profileDto) {
        if (profileDto.getClerkId() == null || profileDto.getClerkId().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Clerk ID is required for updating profile");
        }

        boolean exists = profileServices.existsByClerkId(profileDto.getClerkId());
        HttpStatus status = exists ? HttpStatus.OK : HttpStatus.CREATED;

        ProfileDto updatedProfile = profileServices.updateProfile(profileDto);

        return ResponseEntity.status(status).body(updatedProfile);
    }
}
