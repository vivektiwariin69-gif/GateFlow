package in.vivek.gateflow.API_Management_Service.Controller;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.LoginRequest;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.LoginResponse;
import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;
import in.vivek.gateflow.API_Management_Service.Service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService){
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) throws ApiExceptions {
        return ResponseEntity.ok(authenticationService.login(request));
    }
}
