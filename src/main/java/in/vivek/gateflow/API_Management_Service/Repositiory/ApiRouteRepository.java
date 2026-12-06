package in.vivek.gateflow.API_Management_Service.Repositiory;

import in.vivek.gateflow.API_Management_Service.Entity.ApiRoute;
import in.vivek.gateflow.API_Management_Service.Entity.OrganizationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiRouteRepository extends JpaRepository<ApiRoute, Integer> {
    boolean existsByOrganizationIdAndRouteId(Long id, @NotBlank @Size(max = 100) String routeId);

    List<ApiRoute> findAllByOrganizationId(Long id);


    ApiRoute findByIdAndOrganizationId(Long id, Long organizationId);

    List<ApiRoute> findAllByActiveTrueAndOrganizationStatus(OrganizationStatus status);
}
