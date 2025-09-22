package in.akshaykumar.authify.controller;

import in.akshaykumar.authify.dto.request.PersonProfileRequest;
import in.akshaykumar.authify.dto.response.PersonProfileResponse;
import in.akshaykumar.authify.service.EmailService;
import in.akshaykumar.authify.service.PersonProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;

@RestController
//@RequestMapping("api/v1/personProfile")
//@CrossOrigin(origins = "http://localhost:5174")
@RequiredArgsConstructor
public class PersonProfileController
{

    @Autowired
    PersonProfileService personProfileService;

    private final EmailService emailService;


    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public PersonProfileResponse register(@Valid @RequestBody PersonProfileRequest personProfileRequest)
    {
        PersonProfileResponse personProfileResponse = personProfileService.createProfile(personProfileRequest);

        // TODO: send welcome email
        emailService.sendWelcomeEmail(personProfileResponse.getEmail(), personProfileResponse.getName());
        return personProfileResponse;
    }

    @GetMapping("/test")
    public String test()
    {
        return "Auth is working";
    }

    @GetMapping("/profile")
    public PersonProfileResponse getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email)
    {
        return personProfileService.getProfile(email);
    }
}
