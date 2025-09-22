package in.akshaykumar.authify.converter;

import in.akshaykumar.authify.dto.request.PersonProfileRequest;
import in.akshaykumar.authify.dto.response.PersonProfileResponse;
import in.akshaykumar.authify.model.PersonProfile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PersonProfileConverter {

    private final PasswordEncoder passwordEncoder;

    public PersonProfileConverter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public PersonProfile profileRequestToPersonProfile(PersonProfileRequest personProfileRequest) {
        return PersonProfile.builder()
                .email(personProfileRequest.getEmail())
                .userId(UUID.randomUUID().toString())
                .name(personProfileRequest.getName())
                .password(passwordEncoder.encode(personProfileRequest.getPassword()))
                .isAccountVerified(false)
                .resetOtpExpireAt(0L)
                .verifyOtp(null)
                .verifyOtpExpireAt(0L)
                .resetOtp(null)
                .build();
    }

    public PersonProfileResponse personProfileToProfileResponse(PersonProfile savedProfile) {
        return PersonProfileResponse.builder()
                .name(savedProfile.getName())
                .email(savedProfile.getEmail())
                .userId(savedProfile.getUserId())
                .isAccountVerified(savedProfile.getIsAccountVerified())
                .build();
    }
}