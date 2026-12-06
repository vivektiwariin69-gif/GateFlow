package in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {

    private String token;
    private String tokenType;
    private Long expiresInSeconds;
    private String role;
    private Long organisationId;

    public LoginResponse(String token, String tokenType, Long expiresInSeconds, String role, Long organisationId) {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresInSeconds = expiresInSeconds;
        this.role = role;
        this.organisationId = organisationId;
    }
}
