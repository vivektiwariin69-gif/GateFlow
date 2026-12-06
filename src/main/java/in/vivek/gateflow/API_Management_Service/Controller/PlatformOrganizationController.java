
package in.vivek.gateflow.API_Management_Service.Controller;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.OrganizationRequest;
import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.OrganizationStatusRequest;
import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.TenantAdminRequest;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.OrganizationResponse;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.TenantAdminResponse;
import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;
import in.vivek.gateflow.API_Management_Service.Service.OrganizationService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganizationController {

    private final OrganizationService organizationService;

    public PlatformOrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // CRUD --> Organization & Tenant Admin

    // Create Organization
    @PostMapping()
    public ResponseEntity<OrganizationResponse> create(
            @Valid @RequestBody OrganizationRequest request) throws ApiExceptions {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(organizationService.create(request));
    }

    // Get All Organizations
    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> findAll() {

        return ResponseEntity.ok(organizationService.findAll());
    }

    // Get Organization By ID
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> findById(
            @PathVariable Long id) throws ApiExceptions {

        return ResponseEntity.ok(organizationService.findById(id));
    }

    // Update Organization
    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationRequest request) throws ApiExceptions {

        return ResponseEntity.ok(
                organizationService.update(id, request));
    }

    // Change Organization Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationStatusRequest request) throws ApiExceptions {

        return ResponseEntity.ok(
                organizationService.changeStatus(id, request));
    }

    // Delete Organization
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws ApiExceptions {

        organizationService.delete(id);

        return ResponseEntity.noContent().build();
    }

    // Tenant_admin creation
    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(@PathVariable Long organizationId , @Valid @RequestBody TenantAdminRequest request) throws ApiExceptions {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(organizationService.createTenantAdmin(organizationId , request));


    }

    @GetMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> getTenantAdmin(@PathVariable Long organizationId) throws ApiExceptions {
        return ResponseEntity.ok(organizationService.getTenantAdmin(organizationId));
    }

    // Get All Tenant Admins of an Organization
    @GetMapping("/{organizationId}/tenant-admins")
    public ResponseEntity<List<TenantAdminResponse>> getAllTenantAdmins(
            @PathVariable Long organizationId
    ) throws ApiExceptions {

        return ResponseEntity.ok(
                organizationService.getAllTenantAdmins(organizationId)
        );
    }
    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(@PathVariable Long organizationId , @Valid @RequestBody TenantAdminRequest request) throws ApiExceptions {
        return ResponseEntity.ok(organizationService.updateTenantAdmin(organizationId , request));
    }

    @DeleteMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<Void> deleteTenantAdmin(@PathVariable Long organizationId) throws ApiExceptions {
        organizationService.deleteTenantAdmin(organizationId);
        return ResponseEntity.noContent().build();

    }

}
