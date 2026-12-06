
package in.vivek.gateflow.API_Management_Service.Service;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.LoginRequest;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.LoginResponse;
import in.vivek.gateflow.API_Management_Service.Entity.ManagementUser;
import in.vivek.gateflow.API_Management_Service.Entity.OrganizationStatus;
import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;
import in.vivek.gateflow.API_Management_Service.Repositiory.ManagementUserRepository;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthenticationService {

    private final ManagementUserRepository managementUserRepositiory;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long expirationSeconds;

    public AuthenticationService(
            ManagementUserRepository managementUserRepositiory,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${security.jwt.expiration-seconds}") long expirationSeconds) {

        this.managementUserRepositiory = managementUserRepositiory;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = expirationSeconds;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) throws ApiExceptions {
        try {


            ManagementUser user = managementUserRepositiory
                    .findByUsername(request.getUsername())
                    .orElseThrow(this::invalidCredentials);

            if (!user.isEnabled() ||
                    !passwordEncoder.matches(
                            request.getPassword(),
                            user.getPasswordHash())) {

                throw invalidCredentials();
            }

            // Check organization status
            if (user.getOrganization() != null &&
                    user.getOrganization().getStatus() != OrganizationStatus.ACTIVE) {

                throw new ApiExceptions(
                        HttpStatus.FORBIDDEN,
                        "The organization is not active"
                );
            }

            Instant issuedAt = Instant.now();

            String role = user.getRole().getName();

            Long organizationId = user.getOrganization() == null
                    ? null
                    : user.getOrganization().getId();

            JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                    .issuer("GateFlow-api-management")
                    .issuedAt(issuedAt)
                    .expiresAt(issuedAt.plusSeconds(expirationSeconds))
                    .subject(user.getUsername())
                    .claim("role", role);

            if (organizationId != null) {
                claims.claim("organizationId", organizationId);
            }

            JwsHeader header = JwsHeader
                    .with(MacAlgorithm.HS256)
                    .build();

            String token = jwtEncoder.encode(
                    JwtEncoderParameters.from(
                            header,
                            claims.build()
                    )
            ).getTokenValue();

            return new LoginResponse(
                    token,
                    "Bearer",
                    expirationSeconds,
                    role,
                    organizationId
            );

        }
        catch(Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            throw new ApiExceptions(HttpStatus.UNAUTHORIZED, e.getMessage());

        }
    }

    private BadCredentialsException invalidCredentials() {
        return new BadCredentialsException(
                "Invalid username or password"
        );
    }
}
