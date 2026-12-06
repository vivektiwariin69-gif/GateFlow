package in.vivek.gateflow.API_Management_Service.Controller;

import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.HealthResponse;
import in.vivek.gateflow.API_Management_Service.Service.HealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/health")
public class HealthController {
    private final HealthService healthService;

    public HealthController(HealthService healthService) {
       this.healthService = healthService;

    }

    @GetMapping()
    public ResponseEntity<HealthResponse> health() {
        String dbStatus = healthService.gethealth();

        return ResponseEntity.ok(new HealthResponse("UP" , dbStatus , LocalDateTime.now()));


    }
}
