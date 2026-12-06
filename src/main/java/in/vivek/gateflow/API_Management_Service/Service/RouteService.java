
package in.vivek.gateflow.API_Management_Service.Service;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.*;
import in.vivek.gateflow.API_Management_Service.DTO.ResponseDTO.*;
import in.vivek.gateflow.API_Management_Service.Entity.*;
import in.vivek.gateflow.API_Management_Service.Exception.ApiExceptions;
import in.vivek.gateflow.API_Management_Service.Repositiory.*;

import in.vivek.gateflow.API_Management_Service.event.GatewayConfigurationEventService;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class RouteService {

    // ==========================================
    // DEPENDENCIES
    // ==========================================

    private final ApiRouteRepository apiRouteRepository;
    private final RouteConfigurationVersionRepository versionRepository;
    private final ControlPlaneAuditRecordRepository auditRecordRepository;
    private final TenantContext tenantContext;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;
    private final GatewayConfigurationEventService configurationEventService;

    public RouteService(
            ApiRouteRepository apiRouteRepository,
            RouteConfigurationVersionRepository versionRepository,
            ControlPlaneAuditRecordRepository auditRecordRepository,
            TenantContext tenantContext,
            AuditService auditService,
            ObjectMapper objectMapper,
            GatewayConfigurationEventService configurationEventService) {

        this.apiRouteRepository = apiRouteRepository;
        this.versionRepository = versionRepository;
        this.auditRecordRepository = auditRecordRepository;
        this.tenantContext = tenantContext;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
        this.configurationEventService = configurationEventService;
    }


    // ==========================================
    // TENANT ROUTE OPERATIONS (CRUD)
    // ==========================================

    // CREATE ROUTE
    @Transactional
    public RouteResponse create(RouteRequest request) throws ApiExceptions {

        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        validate(request, organization);

        if (apiRouteRepository.existsByOrganizationIdAndRouteId(
                organization.getId(), request.getRouteId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Route ID already exists for this organization"
            );
        }

        ApiRoute route = new ApiRoute();

        route.setOrganization(organization);
        route.setConfigurationVersion(1L);
        route.setCreatedAt(LocalDateTime.now());

        apply(route, request);

        apiRouteRepository.save(route);

        saveVersion(route, "CREATED");

        auditService.record(
                organization,
                "CREATE_ROUTE",
                "API_ROUTE",
                route.getRouteId(),
                startedAt,
                "Route configuration version 1 created"
        );

        configurationEventService.publish("CREATED" , organization.getId(), route.getRouteId(), route.getConfigurationVersion());


        return RouteResponse.from(route);
    }


    // GET ALL ROUTES FOR TENANT
    @Transactional(readOnly = true)
    public List<RouteResponse> findAllForTenant() throws ApiExceptions {

        Organization organization = tenantContext.getOrganization();

        return toResponses(
                apiRouteRepository.findAllByOrganizationId(organization.getId())
        );
    }


    // GET ROUTE BY ID
    @Transactional(readOnly = true)
    public RouteResponse findById(Long id) throws ApiExceptions {

        Organization organization = tenantContext.getOrganization();

        return RouteResponse.from(
                getOwnedRoute(id, organization.getId())
        );
    }


    // UPDATE ROUTE
    @Transactional
    public RouteResponse update(Long id, RouteRequest request) throws ApiExceptions {

        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        ApiRoute route = getOwnedRoute(id, organization.getId());

        if (!route.getRouteId().equals(request.getRouteId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "routeId cannot be changed"
            );
        }

        validate(request, organization);


        route.setConfigurationVersion(
                route.getConfigurationVersion() + 1
        );

        apply(route, request);

        saveVersion(route, "UPDATED");

        auditService.record(
                organization,
                "UPDATE_ROUTE",
                "API_ROUTE",
                route.getRouteId(),
                startedAt,
                "Route configuration version "
                        + route.getConfigurationVersion() + " updated successfully"
        );

        // Trigger Event

        configurationEventService.publish("UPDATED" , organization.getId(), route.getRouteId(), route.getConfigurationVersion());


        return RouteResponse.from(route);
    }


    // CHANGE ROUTE STATUS
    @Transactional
    public RouteResponse changeStatus(
            Long id,
            RouteStatusRequest request) throws ApiExceptions {

        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        ApiRoute route = getOwnedRoute(id, organization.getId());

        route.setActive(request.getActive());

        route.setConfigurationVersion(
                route.getConfigurationVersion() + 1
        );

        route.setUpdatedAt(LocalDateTime.now());

        String changeType = request.getActive()
                ? "ACTIVATED" : "DEACTIVATED";

        String action = request.getActive()
                ? "ACTIVATE_ROUTE" : "DEACTIVATE_ROUTE";

        saveVersion(route, changeType);

        auditService.record(
                organization,
                action,
                "API_ROUTE",
                route.getRouteId(),
                startedAt,
                "Route status changed to "
                        + (request.getActive() ? "ACTIVE" : "INACTIVE")
                        + ". Configuration version: "
                        + route.getConfigurationVersion()
        );

        configurationEventService.publish(changeType , organization.getId(), route.getRouteId(), route.getConfigurationVersion());


        return RouteResponse.from(route);
    }


    // DELETE ROUTE
    @Transactional
    public void delete(Long id) throws ApiExceptions {

        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        ApiRoute route = getOwnedRoute(id, organization.getId());

        route.setConfigurationVersion(
                route.getConfigurationVersion() + 1
        );

        route.setUpdatedAt(LocalDateTime.now());

        saveVersion(route, "DELETED");

        auditService.record(
                organization,
                "DELETE_ROUTE",
                "API_ROUTE",
                route.getRouteId(),
                startedAt,
                "Final configuration saved as version "
                        + route.getConfigurationVersion()
        );

        configurationEventService.publish("DELETED" , organization.getId(), route.getRouteId(), route.getConfigurationVersion());


        apiRouteRepository.delete(route);
    }


    // ==========================================
    // PRIVATE HELPER METHODS
    // ==========================================

    // GET ROUTE BELONGING TO ORGANIZATION
    private ApiRoute getOwnedRoute(Long id, Long organizationId) {

        return apiRouteRepository
                .findByIdAndOrganizationId(id, organizationId);
    }


    // APPLY REQUEST DATA TO ROUTE ENTITY
    private void apply(ApiRoute route, RouteRequest request) {

        route.setRouteId(request.getRouteId());
        route.setName(request.getName());
        route.setPathPattern(request.getPathPattern());
        route.setTargetBaseUrl(request.getTargetBaseUrl());
        route.setTargetPathPrefix(request.getTargetPathPrefix());
        route.setRequestsPerMinute(request.getRequestsPerMinute());
        route.setResponseTimeoutMs(request.getResponseTimeoutMs());
        route.setIdempotencyEnabled(request.isIdempotencyEnabled());
        route.setActive(request.isActive());
        route.setUpdatedAt(LocalDateTime.now());

        route.setAllowedMethods(
                normalizeMethods(request.getAllowedMethods())
        );

        route.getHeaderRules().clear();

        for (HeaderRuleRequest ruleRequest : request.getHeaderRules()) {

            RouteHeaderRule rule = new RouteHeaderRule();

            rule.setRoute(route);

            rule.setDirection(
                    ruleRequest.getDirection().toUpperCase(Locale.ENGLISH)
            );

            rule.setAction(
                    ruleRequest.getAction().toUpperCase(Locale.ENGLISH)
            );

            rule.setHeaderName(ruleRequest.getHeaderName());
            rule.setHeaderValue(ruleRequest.getHeaderValue());

            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());

            route.getHeaderRules().add(rule);
        }
    }


    // VALIDATE ROUTE REQUEST
    private void validate(
            RouteRequest request,
            Organization organization) {

        String tenantPrefix = "/" + organization.getSlug() + "/";

        if (request.getPathPattern() == null ||
                !request.getPathPattern().startsWith(tenantPrefix)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "pathPattern must start with the tenant prefix "
                            + tenantPrefix
            );
        }

        if (request.getTargetPathPrefix() == null ||
                !request.getTargetPathPrefix().startsWith("/")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "targetPathPrefix must start with /"
            );
        }

        try {

            URI uri = URI.create(request.getTargetBaseUrl());

            if ((! "http".equalsIgnoreCase(uri.getScheme()) &&
                    ! "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null) {

                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "targetBaseUrl must be a valid HTTP or HTTPS URL"
            );
        }

        normalizeMethods(request.getAllowedMethods());

        for (HeaderRuleRequest rule : request.getHeaderRules()) {

            String direction =
                    rule.getDirection().toUpperCase(Locale.ENGLISH);

            String action =
                    rule.getAction().toUpperCase(Locale.ENGLISH);

            if (!"REQUEST".equals(direction) &&
                    !"RESPONSE".equals(direction)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Header direction must be REQUEST or RESPONSE"
                );
            }

            if (!"ADD".equals(action) &&
                    !"REMOVE".equals(action)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Header action must be ADD or REMOVE"
                );
            }

            if ("ADD".equals(action) &&
                    (rule.getHeaderValue() == null ||
                            rule.getHeaderValue().trim().isEmpty())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "ADD header rules require headerValue"
                );
            }
        }
    }


    // NORMALIZE AND VALIDATE HTTP METHODS
    private Set<String> normalizeMethods(Set<String> methods) {

        if (methods == null || methods.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one HTTP method is required"
            );
        }

        Set<String> normalized = new HashSet<>();

        for (String method : methods) {

            if (method == null || method.trim().isEmpty()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "HTTP method cannot be empty"
                );
            }

            String value = method.toUpperCase(Locale.ENGLISH);

            try {

                HttpMethod.valueOf(value);

            } catch (IllegalArgumentException exception) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unsupported HTTP method: " + method
                );
            }

            normalized.add(value);
        }

        return normalized;
    }


    // SAVE ROUTE CONFIGURATION VERSION
    private void saveVersion(
            ApiRoute route,
            String changeType) {

        RouteConfigurationVersion version =
                new RouteConfigurationVersion();

        version.setOrganization(route.getOrganization());
        version.setRouteId(route.getRouteId());

        version.setVersionNumber(
                route.getConfigurationVersion()
        );

        version.setChangeType(changeType);

        version.setConfigurationSnapshot(
                objectMapper.writeValueAsString(
                        RouteResponse.from(route)
                )
        );

        version.setCreatedAt(LocalDateTime.now());

        versionRepository.save(version);
    }


    // CONVERT ROUTE ENTITIES TO RESPONSE DTOs
    private List<RouteResponse> toResponses(List<ApiRoute> routes) {

        List<RouteResponse> response = new ArrayList<>();

        for (ApiRoute route : routes) {
            response.add(RouteResponse.from(route));
        }

        return response;
    }


    // ==========================================
    // AUDIT RECORD OPERATIONS
    // ==========================================

    // GET ALL AUDIT RECORDS FOR CURRENT TENANT
    @Transactional(readOnly = true)
    public List<AuditRecordResponse> getAuditRecords() throws ApiExceptions {

        Organization organization = tenantContext.getOrganization();

        List<AuditRecordResponse> response = new ArrayList<>();

        List<ControlPlaneAuditRecord> records =
                auditRecordRepository
                        .findAllByOrganizationIdOrderByCreatedAtDesc(
                                organization.getId()
                        );

        for (ControlPlaneAuditRecord record : records) {

            response.add(AuditRecordResponse.from(record));
        }

        return response;
    }


    // ==========================================
    // GATEWAY OPERATIONS
    // ==========================================

    // GET ALL ACTIVE ROUTES FOR GATEWAY
    @Transactional(readOnly = true)
    public List<RouteResponse> findAllActiveForGateway() {

        return toResponses(
                apiRouteRepository
                        .findAllByActiveTrueAndOrganizationStatus(
                                OrganizationStatus.ACTIVE
                        )
        );
    }


    // GET ROUTE CONFIGURATION VERSION HISTORY
    @Transactional(readOnly = true)
    public List<RouteVersionResponse> getVersions(String routeId)
            throws ApiExceptions {

        Organization organization = tenantContext.getOrganization();

        List<RouteVersionResponse> response = new ArrayList<>();

        List<RouteConfigurationVersion> versions =
                versionRepository
                        .findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(
                                organization.getId(),
                                routeId
                        );

        for (RouteConfigurationVersion version : versions) {

            response.add(RouteVersionResponse.from(version));
        }

        return response;
    }

}
