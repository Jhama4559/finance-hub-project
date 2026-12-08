package in.utkarshsharma.FinanceHub.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

// acts as both login request and login response DTO -> better practice to create separately
public class AuthDTO {
    private String email;
    private String password;
    private String jwtToken;

}
