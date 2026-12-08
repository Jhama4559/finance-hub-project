package in.utkarshsharma.FinanceHub.Controller;

import in.utkarshsharma.FinanceHub.DTO.AuthDTO;
import in.utkarshsharma.FinanceHub.DTO.ProfileDTO;
import in.utkarshsharma.FinanceHub.Service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<ProfileDTO> registerProfile(@RequestBody ProfileDTO profileDTO){
        ProfileDTO registeredProfile = profileService.registerProfile(profileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile);
    }

    // String because we are sending the activation token back to the server
    // the link in the email contains the token so from the link we are extracting the token
    @GetMapping("/activate")
    public ResponseEntity<String> activateProfile(@RequestParam String token){
        boolean isActivated = profileService.activateProfile(token);
        if(isActivated){
            return ResponseEntity.ok("Profile activated successfully");
        }
        else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Activation token not found or already in use");
        }
    }

    @PostMapping("/login")
    // verify if the account is active then only allow
    public ResponseEntity<Map<String, Object>> login(@RequestBody AuthDTO authDTO){
        try {
            if (!profileService.isAccountActive(authDTO.getEmail())) { // if the provided email has not been activated
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Account is not active. Please acivate your account"));
            }
            // in case activated authenticate the user
            // used map as in the service we are returning using map.of in <K,V>
            Map<String, Object> response = profileService.authenticateAndGenerateToken(authDTO);
            return ResponseEntity.ok(response);
        }
            catch(Exception e){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
            }
        }

    }



