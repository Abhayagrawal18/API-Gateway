package in.production.gatekeeper.management.dto.responseDto;

import in.production.gatekeeper.management.entity.Organization;
import in.production.gatekeeper.management.entity.OrganizationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class OrganizationResponse {

    private Long id;
    private String name;
    private String slug;
    private OrganizationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

//    We have created this method because the
//    repository only understand the entity not dto object so here we convert dto into entity.

    public static OrganizationResponse from(Organization organization){
        return new OrganizationResponse(organization.getId() ,
                organization.getName() ,
                organization.getSlug(),
                organization.getStatus(),
                organization.getCreated_at(),
                organization.getUpdated_at());
    }

}
