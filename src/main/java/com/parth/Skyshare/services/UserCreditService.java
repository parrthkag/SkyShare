package com.parth.Skyshare.services;

import com.parth.Skyshare.Reposirotry.UserCreditsRepo;
import com.parth.Skyshare.modal.UserCredit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserCreditService {

    private final UserCreditsRepo userCreditsRepo;

    public UserCredit createUserCredit(String clerkId) {
        UserCredit userCredit =  UserCredit.builder()
                .clerkId(clerkId)
                .credits(5)
                .plan("FREE")
                .build();
        return userCreditsRepo.save(userCredit);
    }

}
