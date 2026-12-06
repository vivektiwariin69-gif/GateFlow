package in.vivek.gateflow.API_Management_Service.Repositiory;

import in.vivek.gateflow.API_Management_Service.Entity.ApiRoute;
import in.vivek.gateflow.API_Management_Service.Entity.ControlPlaneAuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ControlPlaneAuditRecordRepository extends JpaRepository<ControlPlaneAuditRecord, Long> {
    List<ControlPlaneAuditRecord> findAllByOrganizationIdOrderByCreatedAtDesc(Long id);
}
