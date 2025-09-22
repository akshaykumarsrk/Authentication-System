package in.akshaykumar.authify.service;

import in.akshaykumar.authify.model.PersonProfile;
import in.akshaykumar.authify.repository.PersonProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    @Autowired
    PersonProfileRepository personProfileRepository;

    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException
    {
        PersonProfile existingUser = personProfileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Email not found for the email: "+ email));

        return new User(existingUser.getEmail(), existingUser.getPassword(), new ArrayList<>());
        // we passed ArrayList because we are not dealing with any other roles
    }

}
