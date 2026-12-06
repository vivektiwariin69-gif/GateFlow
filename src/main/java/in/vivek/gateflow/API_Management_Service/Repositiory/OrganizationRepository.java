package in.vivek.gateflow.API_Management_Service.Repositiory;

import in.vivek.gateflow.API_Management_Service.DTO.RequestDTO.OrganizationRequest;
import in.vivek.gateflow.API_Management_Service.Entity.Organization;
import in.vivek.gateflow.API_Management_Service.Entity.OrganizationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

        List<Organization> findAllByStatusNot(OrganizationStatus status);

        Optional<Organization> findByIdAndStatusNot(
                Long id,
                OrganizationStatus status
        );

        boolean existsByNameAndStatusNotAndIdNot(
                String name,
                OrganizationStatus status,
                Long id
        );

        boolean existsBySlugAndStatusNotAndIdNot(
                String slug,
                OrganizationStatus status,
                Long id
        );

    boolean existsByNameIgnoreCase(@NotBlank @Size(max = 100) String name);
}
