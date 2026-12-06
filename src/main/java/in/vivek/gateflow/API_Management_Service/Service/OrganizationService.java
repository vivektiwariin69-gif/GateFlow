
package in.vivek.gateflow.API_Management_Service.Service;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.OrganizationRequest;
import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.OrganizationStatusRequest;
import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.TenantAdminRequest;
import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.TenantOrganizationRequest;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.OrganizationResponse;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.TenantAdminResponse;

import in.vivek.gateflow.API_Management_Service.Entity.ManagementUser;
import in.vivek.gateflow.API_Management_Service.Entity.Organization;
import in.vivek.gateflow.API_Management_Service.Entity.OrganizationStatus;
import in.vivek.gateflow.API_Management_Service.Entity.Role;

import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;

import in.vivek.gateflow.API_Management_Service.Repositiory.ManagementUserRepository;
import in.vivek.gateflow.API_Management_Service.Repositiory.OrganizationRepository;
import in.vivek.gateflow.API_Management_Service.Repositiory.RoleRepository;

import in.vivek.gateflow.API_Management_Service.event.GatewayConfigurationEventService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final ManagementUserRepository managementUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final GatewayConfigurationEventService configurationEventService;


    @Autowired
    private  TenantContext tenantContext;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            ManagementUserRepository managementUserRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService,
            GatewayConfigurationEventService configurationEventService
    ) {
        this.organizationRepository = organizationRepository;
        this.managementUserRepository = managementUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.configurationEventService = configurationEventService;
    }

    // ================= CREATE ORGANIZATION =================

    @Transactional
    public OrganizationResponse create(@Valid OrganizationRequest request) throws ApiExceptions {

        long startedAt = System.nanoTime();

        checkUnique(request.getName(), request.getSlug(), null);

        LocalDateTime now = LocalDateTime.now();

        Organization organization = new Organization();

        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(now);
        organization.setUpdatedAt(now);

        Organization savedOrganization =
                organizationRepository.save(organization);


        auditService.record(organization , "CREATE_ORGANIZATION" , "ORGANIZATION" , organization.getId().toString() , startedAt , "Organization created in Pending status");



        return OrganizationResponse.from(savedOrganization);
    }

    // ================= GET ALL ORGANIZATIONS =================

    @Transactional
    public List<OrganizationResponse> findAll() {

        return organizationRepository
                .findAllByStatusNot(OrganizationStatus.DELETED)
                .stream()
                .map(OrganizationResponse::from)
                .toList();
    }

    // ================= GET ORGANIZATION BY ID =================

    @Transactional
    public OrganizationResponse findById(Long id) throws ApiExceptions {

        Organization organization = getOrganization(id);

        return OrganizationResponse.from(organization);
    }

    // ================= UPDATE ORGANIZATION =================

    @Transactional
    public OrganizationResponse update(
            Long id,
            @Valid OrganizationRequest request
    ) throws ApiExceptions {

        Organization organization = getOrganization(id);

        checkUnique(request.getName(), request.getSlug(), id);

        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization , "UPDATE_ORGANIZATION" , "ORGANIZATION" , id.toString() , System.nanoTime() , "Organization name and slug updated");

        configurationEventService.publish("ORGANIZATION_UPDATED" , organization.getId(), null, null);


        return OrganizationResponse.from(organization);
    }

    // ================= CHANGE ORGANIZATION STATUS =================

    @Transactional
    public OrganizationResponse changeStatus(
            Long id,
            @Valid OrganizationStatusRequest request
    ) throws ApiExceptions {

        Organization organization = getOrganization(id);

        if (request.getStatus() == OrganizationStatus.DELETED) {
            throw new ApiExceptions(
                    HttpStatus.BAD_REQUEST,
                    "Use DELETE endpoint to delete an organization"
            );
        }

        organization.setStatus(request.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization , "CREATE_ORGANIZATION_STATUS" , "ORGANIZATION" , id.toString() , System.nanoTime() , "Status changed to " + request.getStatus());

        configurationEventService.publish("ORGANIZATION_STATUS_CHANGED" , organization.getId(), null, null);

        return OrganizationResponse.from(organization);
    }

    // ================= SOFT DELETE ORGANIZATION =================

    @Transactional
    public void delete(Long id) throws ApiExceptions {

        Organization organization = getOrganization(id);

        LocalDateTime now = LocalDateTime.now();

        organization.setStatus(OrganizationStatus.DELETED);
        organization.setDeletedAt(now);
        organization.setUpdatedAt(now);

        auditService.record(organization , "DELETE_ORGANIZATION" , "ORGANIZATION" , id.toString() , System.nanoTime() , "Organization soft_deleted");

        configurationEventService.publish("ORGANIZATION_DELETED" , organization.getId(), null, null);


    }

    // ================= CHECK UNIQUE NAME AND SLUG =================

    private void checkUnique(String name, String slug, Long id) throws ApiExceptions {

        Long excludeId = (id != null) ? id : -1L;

        boolean nameExists =
                organizationRepository.existsByNameAndStatusNotAndIdNot(
                        name,
                        OrganizationStatus.DELETED,
                        excludeId
                );

        if (nameExists) {
            throw new ApiExceptions(
                    HttpStatus.CONFLICT,
                    "Organization with name " + name + " already exists"
            );
        }

        boolean slugExists =
                organizationRepository.existsBySlugAndStatusNotAndIdNot(
                        slug,
                        OrganizationStatus.DELETED,
                        excludeId
                );

        if (slugExists) {
            throw new ApiExceptions(
                    HttpStatus.CONFLICT,
                    "Organization with slug " + slug + " already exists"
            );
        }
    }

    // ================= GET ORGANIZATION OR THROW EXCEPTION =================

    private Organization getOrganization(Long id) throws ApiExceptions {

        return organizationRepository
                .findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiExceptions(
                        HttpStatus.NOT_FOUND,
                        "Organization not found"
                ));
    }

    // ================= CREATE TENANT ADMIN =================

    @Transactional
    public TenantAdminResponse createTenantAdmin(
            Long organizationId,
            @Valid TenantAdminRequest request
    ) throws ApiExceptions {

        Organization organization = getOrganization(organizationId);

        // Check if organization already has an admin
        if (managementUserRepository
                .findByOrganizationId(organizationId).isPresent()) {

            throw new ApiExceptions(
                    HttpStatus.CONFLICT,
                    "This organization already has a tenant administrator"
            );
        }

        // Check username uniqueness
        if (managementUserRepository.existsByUsername(
                request.getUsername())) {

            throw new ApiExceptions(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        // Fetch TENANT_ADMIN role
        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiExceptions(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "TENANT_ADMIN role is missing"
                ));

        // Create tenant admin
        ManagementUser user = new ManagementUser();

        user.setOrganization(organization);
        user.setRole(role);
        user.setUsername(request.getUsername());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );
        user.setEnabled(request.isEnabled());

        LocalDateTime now = LocalDateTime.now();

        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        ManagementUser savedUser =
                managementUserRepository.save(user);

        auditService.record(user.getOrganization() , "CREATE_TENANT_ADMIN" , "MANAGEMENT_USER" , user.getId().toString() , System.nanoTime() , "Tenant_admin created successfully");


        return TenantAdminResponse.from(savedUser);
    }

    // ================= GET TENANT ADMIN =================

    @Transactional
    public TenantAdminResponse getTenantAdmin(Long organizationId) throws ApiExceptions {

        ManagementUser user = getTenantAdminEntity(organizationId);

        return TenantAdminResponse.from(user);
    }

    // ================= UPDATE TENANT ADMIN =================

    @Transactional
    public TenantAdminResponse updateTenantAdmin(
            Long organizationId,
            @Valid TenantAdminRequest request
    ) throws ApiExceptions {

        ManagementUser user = getTenantAdminEntity(organizationId);

        // Check username uniqueness only if username changes
        if (!user.getUsername().equals(request.getUsername())
                && managementUserRepository.existsByUsername(
                request.getUsername())) {

            throw new ApiExceptions(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        user.setUsername(request.getUsername());
        user.setEnabled(request.isEnabled());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );
        user.setUpdatedAt(LocalDateTime.now());

        auditService.record(user.getOrganization() , "UPDATE_TENANT_ADMIN" , "MANAGEMENT_USER" , user.getId().toString() , System.nanoTime() , "Tenant_admin Updated successfully");


        return TenantAdminResponse.from(user);
    }

    // ================= DELETE TENANT ADMIN =================

    @Transactional
    public void deleteTenantAdmin(Long organizationId) throws ApiExceptions {

        ManagementUser user = getTenantAdminEntity(organizationId);

        auditService.record(user.getOrganization() , "DELETED_TENANT_ADMIN" , "MANAGEMENT_USER" , user.getId().toString() , System.nanoTime() , "Tenant_admin deleted successfully");


        managementUserRepository.delete(user);
    }

    // ================= GET TENANT ADMIN ENTITY =================

    private ManagementUser getTenantAdminEntity(Long organizationId) throws ApiExceptions {

        // First verify organization exists and is not deleted
        getOrganization(organizationId);

        return managementUserRepository
                .findByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiExceptions(
                        HttpStatus.NOT_FOUND,
                        "Tenant administrator not found"
                ));
    }

    @Transactional
    public OrganizationResponse getOwnOrganization() throws ApiExceptions {
               return OrganizationResponse.from(tenantContext.getOrganization()) ;
    }

    @Transactional
    public OrganizationResponse updateOwnOrganization(TenantOrganizationRequest request) throws ApiExceptions {
        long startedAT = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        if(!organization.getName().equalsIgnoreCase(request.getName()) && organizationRepository.existsByNameIgnoreCase(request.getName())){
            throw new ApiExceptions(HttpStatus.CONFLICT , "Organization with name " + request.getName() + " already exists");
        }

        organization.setName(request.getName());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization , "UPDATED_ORGANIZATION_NAME" , "ORGANIZATION" , organization.getId().toString() , System.nanoTime() , "organization name updated successfully");


        return OrganizationResponse.from(organization);


    }

    @Transactional
    public List<TenantAdminResponse> getAllTenantAdmins(
            Long organizationId
    ) throws ApiExceptions {

        if (!organizationRepository.existsById(organizationId)) {
            throw new ApiExceptions(
                    HttpStatus.BAD_REQUEST,
                    "Organization not found"
            );
        }

        List<ManagementUser> admins =
                managementUserRepository.findAllByOrganizationIdAndRoleName(
                        organizationId,
                        "TENANT_ADMIN"
                );

        return admins.stream()
                .map(admin -> new TenantAdminResponse(
                        admin.getId(),
                        organizationId,
                        admin.getUsername(),
                        admin.isEnabled()
                ))
                .toList();
    }
}
