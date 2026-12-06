package in.vivek.gateflow.API_Management_Service.Service;

import in.vivek.gateflow.API_Management_Service.Entity.ControlPlaneAuditRecord;
import in.vivek.gateflow.API_Management_Service.Entity.Organization;
import in.vivek.gateflow.API_Management_Service.Repositiory.ControlPlaneAuditRecordRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Service
public class AuditService {

    private final ControlPlaneAuditRecordRepository controlPlaneAuditRecordRepository;
    public AuditService(ControlPlaneAuditRecordRepository controlPlaneAuditRecordRepository) {
        this.controlPlaneAuditRecordRepository = controlPlaneAuditRecordRepository;
    }

    public void record(Organization organization
            , String action
            , String resourceType
            , String resourceId
            , long startedAt
            , String details) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String actor = authentication == null ? "system" : authentication.getName();

        ControlPlaneAuditRecord controlPlaneAuditRecord = new ControlPlaneAuditRecord();
        controlPlaneAuditRecord.setOrganization(organization);
        controlPlaneAuditRecord.setActor(actor);
        controlPlaneAuditRecord.setAction(action);
        controlPlaneAuditRecord.setResourceType(resourceType);
        controlPlaneAuditRecord.setResourceId(resourceId);
        controlPlaneAuditRecord.setCorrelationId(getCorrelationId());
        controlPlaneAuditRecord.setDetails(details);
        controlPlaneAuditRecord.setCreatedAt(LocalDateTime.now());
        controlPlaneAuditRecord.setDurationMs((System.nanoTime() - startedAt) / 1000000);
        controlPlaneAuditRecord.setResult("SUCCESS");

        controlPlaneAuditRecordRepository.save(controlPlaneAuditRecord);
    }

    public String getCorrelationId() {
        if(!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes)) {
            return null;
        }

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        return request.getHeader("correlationId");

    }
}
