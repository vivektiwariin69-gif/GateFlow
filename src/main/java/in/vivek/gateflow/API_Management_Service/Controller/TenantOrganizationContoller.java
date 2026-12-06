package in.vivek.gateflow.API_Management_Service.Controller;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.TenantOrganizationRequest;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.OrganizationResponse;
import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;
import in.vivek.gateflow.API_Management_Service.Service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/organizations")
public class TenantOrganizationContoller {

    private final OrganizationService organizationService;

    public TenantOrganizationContoller(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // 1- get Organizations

    @GetMapping
    public ResponseEntity<OrganizationResponse> getOwnOrganization() throws ApiExceptions {
        return ResponseEntity.ok(organizationService.getOwnOrganization());
    }

    // 2- update organization name only

    @PutMapping
    public ResponseEntity<OrganizationResponse> updateOwnOrganization(
            @Valid @RequestBody TenantOrganizationRequest request
    ) throws ApiExceptions {
        return ResponseEntity.ok(organizationService.updateOwnOrganization(request));
    }


}
