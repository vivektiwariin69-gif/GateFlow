package in.vivek.gateflow.API_Management_Service.Controller;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.RouteStatusRequest;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.RouteResponse;
import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;
import in.vivek.gateflow.API_Management_Service.Service.RouteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gateway/routes")
public class GatewayConfigurationController {

    private final RouteService routeService;
    public GatewayConfigurationController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping
    public ResponseEntity<List<RouteResponse>> getActiveRoutes() throws ApiExceptions {
        return ResponseEntity.ok(routeService.findAllActiveForGateway());
    }
}
