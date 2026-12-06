package in.vivek.gateflow.API_Management_Service.Service;

import in.vivek.gateflow.API_Management_Service.Entity.Organization;
import in.vivek.gateflow.API_Management_Service.Entity.OrganizationStatus;
import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;
import in.vivek.gateflow.API_Management_Service.Repositiory.OrganizationRepository;
import org.apache.kafka.common.errors.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {

    private final OrganizationRepository organizationRepository;

    public TenantContext(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }
    public Organization getOrganization() throws ApiExceptions {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(!(authentication instanceof JwtAuthenticationToken)){
            throw new ApiExceptions(HttpStatus.FORBIDDEN , "Tenant identity is missing");

        }

        Long organizationId = ((JwtAuthenticationToken) authentication).getToken()
                .getClaim("organizationId");

        if (organizationId == null) {
            throw new ApiExceptions(HttpStatus.FORBIDDEN , "Tenant identity is missing");
        }


        Organization organization = organizationRepository.findById(organizationId
        ).orElseThrow(()-> new ApiException("Organization no exist"));

        if (organization.getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiExceptions(HttpStatus.FORBIDDEN , "Organization status not active");


        }

        return organization;






    }
}
