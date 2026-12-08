package in.utkarshsharma.FinanceHub.Service;

import in.utkarshsharma.FinanceHub.DTO.AuthDTO;
import in.utkarshsharma.FinanceHub.DTO.ProfileDTO;
import in.utkarshsharma.FinanceHub.Entity.ProfileEntity;
import in.utkarshsharma.FinanceHub.Repository.ProfileRepository;
import in.utkarshsharma.FinanceHub.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor // generates a constructor for all the final fields helps in constructor injection
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Value("${app.activation.url}")
    private String activationURL;

    // method which will return profile DTO and take it as parameter
    public ProfileDTO registerProfile(ProfileDTO profileDTO){
        ProfileEntity newProfile = toEntity(profileDTO);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile = profileRepository.save(newProfile);

        //send activation email -> basically creating verification link -> server to client email
        String activationLink =activationURL+"/api/v1.0/activate?token=" + newProfile.getActivationToken();
        String subject = "Activate your Finance Hub account";
        String body = "Click on the following link to activate your account: "+ activationLink;

        //inject the email service
        emailService.sendEmail(newProfile.getEmail(), subject, body); // first parameter is "to" it will take the email from entity
        // convert back to DTO using helper method
        return toDTO(newProfile);

    }

    // we need to create profile DTO as an entity -> USING HELPER METHOD
    // conversion DTO -> Entity
    // hibernate saves entity to the DB hence incoming DTO values -> entity
    public ProfileEntity toEntity(ProfileDTO profileDTO){
        return ProfileEntity.builder()
                .id(profileDTO.getId())
                .fullName(profileDTO.getFullName())
                .email(profileDTO.getEmail())
                .password(passwordEncoder.encode(profileDTO.getPassword()))
                .profileImageUrl(profileDTO.getProfileImageUrl())
                .createdAt(profileDTO.getCreatedAt())
                .updatedAt(profileDTO.getUpdatedAt())
                .build();
    }

    public ProfileDTO toDTO(ProfileEntity profileEntity){
        return ProfileDTO.builder()
                .id(profileEntity.getId())
                .fullName(profileEntity.getFullName())
                .email(profileEntity.getEmail())
                .profileImageUrl(profileEntity.getProfileImageUrl())
                .createdAt(profileEntity.getCreatedAt())
                .updatedAt(profileEntity.getUpdatedAt())
                .build();
    }

    // activate the profile after verifying the activation link
    public boolean activateProfile(String activationToken){
        return profileRepository.findByActivationToken(activationToken)
                .map(profile -> {
            profile.setIsActive(true);
            profile.setActivationToken(null); //once the verification is done no need for this
            profileRepository.save(profile);
            return true;
        })
                .orElse(false);
    }

    // check if account is active
    public boolean isAccountActive(String email){
        return profileRepository.findByEmail(email)
                .map(ProfileEntity::getIsActive)
                .orElse(false);
    }

    public ProfileEntity getCurrentProfile(){
       Authentication authentication =  SecurityContextHolder.getContext().getAuthentication();
       return profileRepository.findByEmail(authentication.getName())
               .orElseThrow(()->new UsernameNotFoundException("Profile not found with email: " + authentication.getName()));
    }

    // turns the entity into DTO when the user calls for his account
    public ProfileDTO getPublicProfile(String email){
        ProfileEntity currentUser = null;
        if(email == null){
            currentUser = getCurrentProfile();
        }
        else{
            currentUser = profileRepository.findByEmail(email)
                    .orElseThrow(()-> new UsernameNotFoundException("Profile not found with this email: "+ email));
        }

        return ProfileDTO.builder()
                .id(currentUser.getId())
                .fullName(currentUser.getFullName())
                .email(currentUser.getEmail())
                .profileImageUrl(currentUser.getProfileImageUrl())
                .createdAt(currentUser.getCreatedAt())
                .updatedAt(currentUser.getUpdatedAt())
                .build();
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try{
            // authenticated
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));

            //generate JWT token
            String token = jwtUtil.generateToken(authDTO.getEmail());
            return Map.of(
                    "token", token,
                    "user", getPublicProfile(authDTO.getEmail())
            );

        }
        catch (Exception e){
            throw new RuntimeException("Invalid email or password");
        }

    }
}
