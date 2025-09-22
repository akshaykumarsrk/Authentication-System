package in.akshaykumar.authify.service;

import in.akshaykumar.authify.converter.PersonProfileConverter;
import in.akshaykumar.authify.dto.request.PersonProfileRequest;
import in.akshaykumar.authify.dto.response.PersonProfileResponse;
import in.akshaykumar.authify.model.PersonProfile;
import in.akshaykumar.authify.repository.PersonProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PersonProfileService {

    private final PersonProfileRepository userRepository;
    private final PersonProfileConverter personProfileConverter;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;


    public PersonProfileResponse createProfile(PersonProfileRequest personProfileRequest) {
        PersonProfile newProfile = personProfileConverter.profileRequestToPersonProfile(personProfileRequest);

        if (userRepository.existsByEmail(newProfile.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        // TODO: Email Verification


        PersonProfile savedProfile = userRepository.save(newProfile);
        return personProfileConverter.personProfileToProfileResponse(savedProfile);
    }

    public PersonProfileResponse getProfile(String email)
    {
        PersonProfile existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return personProfileConverter.personProfileToProfileResponse(existingUser);
    }

    public void sendResetOtp(String email)
    {
        PersonProfile existingProfile = userRepository.findByEmail(email)
                .orElseThrow(() ->  new UsernameNotFoundException("User not found: " + email));

        // Generate 6-digit OTP
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        // calculate expiry time (current time + 15 minutes in milliseconds
        long expiryTime = System.currentTimeMillis() + (15 * 60 * 1000);

        // update the profile/user
        existingProfile.setResetOtp(otp);
        existingProfile.setResetOtpExpireAt(expiryTime);

        // save into the database
        userRepository.save(existingProfile);

        try
        {
            // TODO: send the reset otp email
            emailService.sendResetOtpEmail(existingProfile.getEmail(), otp);

        } catch (Exception e) {
            throw new RuntimeException("Unable to send email");
        }
    }

    public void resetPassword(String email, String otp, String newPassword)
    {
        PersonProfile existingProfile = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        if(existingProfile.getResetOtp() == null || !existingProfile.getResetOtp().equals(otp))
        {
            throw new RuntimeException("Invalid OTP");
        }

        if(existingProfile.getResetOtpExpireAt() < System.currentTimeMillis())
        {
            throw new RuntimeException("OTP Expired");
        }

        existingProfile.setPassword(passwordEncoder.encode(newPassword));
        existingProfile.setResetOtp(null);
        existingProfile.setResetOtpExpireAt(0L);

        userRepository.save(existingProfile);
    }

    public void sendOtp(String email)
    {
        PersonProfile existingUser = userRepository.findByEmail(email)
                .orElseThrow(() ->   new UsernameNotFoundException("User not found: " + email));

        if(existingUser.getIsAccountVerified() != null && existingUser.getIsAccountVerified())
        {
            return;
        }

        // Generate 6-digit OTP
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        // calculate expiry time (current time + 24 hours in milliseconds
        long expiryTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000);

        // Update the Person Profile
        existingUser.setVerifyOtp(otp);
        existingUser.setVerifyOtpExpireAt(expiryTime);

        // save into the database
        userRepository.save(existingUser);

        // TODO Email
        try
        {
            emailService.sendOtpEmail(existingUser.getEmail(), otp);
        } catch (Exception e) {
            throw new RuntimeException("Unable to send email");
        }
    }

    public void verifyOtp(String email, String otp)
    {
        PersonProfile existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        if(existingUser.getVerifyOtp() == null || !existingUser.getVerifyOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if(existingUser.getVerifyOtpExpireAt() < System.currentTimeMillis()) {
            throw new RuntimeException("OTP Expired");
        }

        existingUser.setIsAccountVerified(true);
        existingUser.setVerifyOtp(null);
        existingUser.setVerifyOtpExpireAt(0L);

        userRepository.save(existingUser);
    }
}
