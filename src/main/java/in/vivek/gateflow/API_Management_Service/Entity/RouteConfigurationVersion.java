package in.vivek.gateflow.API_Management_Service.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "route_configuration_versions")
public class RouteConfigurationVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id" , nullable = false)
    private Organization organization;

    private String routeId;
    private Long versionNumber;
    private String changeType;

    @Column(columnDefinition = "LongText")
    private String configurationSnapshot;

    private LocalDateTime createdAt;
}
