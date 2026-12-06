package in.vivek.gateflow.API_Management_Service.DTO.RequestDTO;

import in.vivek.gateflow.API_Management_Service.Entity.OrganizationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrganizationStatusRequest {

    @NotNull
    private OrganizationStatus status;

}
