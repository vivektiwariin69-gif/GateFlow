package in.vivek.gateflow.API_Management_Service.Repositiory;

import in.vivek.gateflow.API_Management_Service.Entity.ApiRoute;
import in.vivek.gateflow.API_Management_Service.Entity.RouteConfigurationVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteConfigurationVersionRepository extends JpaRepository<RouteConfigurationVersion, Long> {
    List<RouteConfigurationVersion> findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(Long id, String routeId);
}
