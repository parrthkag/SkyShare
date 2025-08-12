package com.parth.Skyshare.services;

import com.mongodb.DuplicateKeyException;
import com.parth.Skyshare.DTO.ProfileDto;
import com.parth.Skyshare.Reposirotry.ProfileRepo;
import com.parth.Skyshare.modal.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfileServices {

    private final ProfileRepo profileRepo;

    public ProfileDto createProfile(ProfileDto profileDto) {

        Profile profile = Profile.builder()
                .clerkId(profileDto.getClerkId())
                .email(profileDto.getEmail())
                .firstname(profileDto.getFirstname())
                .lastname(profileDto.getLastname())
                .photoUrl(profileDto.getPhotoUrl())
                .credits(5)
                .createdAt(Instant.now())
                .build();

        profile = profileRepo.save(profile);

        return ProfileDto.builder()
                .id(profile.getId())
                .clerkId(profile.getClerkId())
                .email(profile.getEmail())
                .firstname(profile.getFirstname())
                .lastname(profile.getLastname())
                .photoUrl(profile.getPhotoUrl())
                .credits(profile.getCredits())
                .createdAt(profile.getCreatedAt())
                .build();
    }

    public ProfileDto updateProfile(ProfileDto profileDto) {

        Profile existingProfile = profileRepo.findByClerkId(profileDto.getClerkId());

        if (existingProfile == null) {
            return createProfile(profileDto);
        }

        // Only update fields if they're not null/empty
        Optional.ofNullable(profileDto.getEmail())
                .filter(s -> !s.isEmpty())
                .ifPresent(existingProfile::setEmail);

        Optional.ofNullable(profileDto.getFirstname())
                .filter(s -> !s.isEmpty())
                .ifPresent(existingProfile::setFirstname);

        Optional.ofNullable(profileDto.getLastname())
                .filter(s -> !s.isEmpty())
                .ifPresent(existingProfile::setLastname);

        Optional.ofNullable(profileDto.getPhotoUrl())
                .filter(s -> !s.isEmpty())
                .ifPresent(existingProfile::setPhotoUrl);

        // Save changes
        existingProfile = profileRepo.save(existingProfile);

        // Return updated profile as DTO
        return ProfileDto.builder()
                .id(existingProfile.getId())
                .clerkId(existingProfile.getClerkId())
                .email(existingProfile.getEmail())
                .firstname(existingProfile.getFirstname())
                .lastname(existingProfile.getLastname())
                .photoUrl(existingProfile.getPhotoUrl())
                .credits(existingProfile.getCredits())
                .createdAt(existingProfile.getCreatedAt())
                .build();
    }

    public boolean existsByClerkId(String clerkId) {
        try {
            return profileRepo.existsByClerkId(clerkId);
        } catch (DuplicateKeyException e) {
            // Handle duplicate key exception if needed
            return false;
        }
    }

    public void deleteProfile(String clerkId) {
        Profile existingProfile = profileRepo.findByClerkId(clerkId);
        if (existingProfile != null) {
            profileRepo.delete(existingProfile);
        }
    }
}




