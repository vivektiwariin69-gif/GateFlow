
package in.vivek.gateflow.API_Management_Service.Repositiory;

import in.vivek.gateflow.API_Management_Service.Entity.ManagementUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ManagementUserRepository
        extends JpaRepository<ManagementUser, Long> {

    Optional<ManagementUser> findByUsername(String username);

    Optional<ManagementUser> findByOrganizationId(Long organizationId);

    boolean existsByUsername(String username);

    List<ManagementUser> findAllByOrganizationIdAndRoleName(
            Long organizationId,
            String roleName
    );}
