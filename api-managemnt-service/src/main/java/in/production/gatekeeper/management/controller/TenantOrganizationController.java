package in.production.gatekeeper.management.controller;

import in.production.gatekeeper.management.dto.requestDto.TenantOrganizationRequest;
import in.production.gatekeeper.management.dto.responseDto.OrganizationResponse;
import in.production.gatekeeper.management.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/organization")
public class TenantOrganizationController {

    private OrganizationService organizationService;

    public TenantOrganizationController(OrganizationService organizationService){
        this.organizationService = organizationService;
    }

//    CRUD Operations of the Tenant for its organization

//    get
      @GetMapping
      public ResponseEntity<OrganizationResponse> getOwnOrganization(){
          return ResponseEntity.ok(organizationService.getOwnOrganization());
      }

//      Update
    @PutMapping
    public ResponseEntity<OrganizationResponse> updateOwnOrganization(@Valid @RequestBody TenantOrganizationRequest request){
        return ResponseEntity.status(204).body(organizationService.updateOwnOrganization(request));
    }

}
