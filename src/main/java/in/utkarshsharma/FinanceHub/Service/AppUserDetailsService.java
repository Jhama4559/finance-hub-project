package in.utkarshsharma.FinanceHub.Service;

import in.utkarshsharma.FinanceHub.Entity.ProfileEntity;
import in.utkarshsharma.FinanceHub.Repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor

/*THIS METHOD IS RESPONSIBLE FOR LOADING THE PROFILE FROM THE DATABASE USING EMAIL
 AND THEN WE ARE GOING TO RETURN USER DETAILS BACK TO SPRING SECURITY */
public class AppUserDetailsService implements UserDetailsService {

    // we will check by using email so inject profile repository
    private final ProfileRepository profileRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // check for profile
        ProfileEntity existingProfile = profileRepository.findByEmail(email)
                .orElseThrow(()-> new UsernameNotFoundException("Profile not found with email: " + email));

        // return type is UserDetails so going to use the builder pattern as Spring security understand UserDetails format
        return User.builder()
                .username(existingProfile.getEmail())
                .password(existingProfile.getPassword())
                .authorities(Collections.emptyList())
                .disabled(!existingProfile.getIsActive())
                .build();
    }
}
