package com.parth.Skyshare.DTO;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;


import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileDto {

    @Id
    private String id;
    private String clerkId;
    private String email;
    private String firstname;
    private String lastname;
    private Integer credits;
    private String photoUrl;
    private Instant createdAt;
}
