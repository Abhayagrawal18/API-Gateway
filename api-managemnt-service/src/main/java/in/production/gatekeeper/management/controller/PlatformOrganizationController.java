package in.production.gatekeeper.management.controller;

import in.production.gatekeeper.management.dto.requestDto.OrganizationRequest;
import in.production.gatekeeper.management.dto.requestDto.OrganizationStatusRequest;
import in.production.gatekeeper.management.dto.requestDto.TenantAdminRequest;
import in.production.gatekeeper.management.dto.responseDto.OrganizationResponse;
import in.production.gatekeeper.management.dto.responseDto.TenantAdminResponse;
import in.production.gatekeeper.management.entity.OrganizationStatus;
import in.production.gatekeeper.management.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganizationController {

    private OrganizationService organizationService;

    public PlatformOrganizationController(OrganizationService organizationService){
        this.organizationService = organizationService;
    }

//    CRUD Operations for the PlatForm organizations , (PLATFORM_ADMIN add the organizations)

//    Create
    @PostMapping
    public ResponseEntity<OrganizationResponse> create(@Valid @RequestBody OrganizationRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.create(request));
    }

//    ReadAll
    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> findAll(){
        return ResponseEntity.ok(organizationService.findAll());
    }

//    Read one
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(organizationService.findById(id));
    }

//    Update
    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> update(@PathVariable Long id , @Valid @RequestBody OrganizationRequest request){
        return ResponseEntity.ok(organizationService.update(id , request));
    }

//    Patch
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> changeStatus(@PathVariable Long id , @Valid @RequestBody OrganizationStatusRequest request){
        return ResponseEntity.ok(organizationService.changeStatus(id , request));
    }

//    Delete (Soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        organizationService.delete(id);
        return ResponseEntity.noContent().build();
    }

//    CRUD Operations for the Platform->Tenant (PLATFORM_ADMIN add the Tenant)

    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(@PathVariable Long organizationId , @Valid @RequestBody TenantAdminRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.createTenantAdmin(organizationId , request));
    }

    @GetMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> getTenantAdmin(@PathVariable Long organizationId){
         return ResponseEntity.ok(organizationService.getTenantAdmin(organizationId));
    }

    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(@PathVariable Long organizationId , @Valid @RequestBody TenantAdminRequest request){
        return ResponseEntity.ok(organizationService.updateTenantAdmin(organizationId , request));
    }

    @DeleteMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<Void> deleteTenantAdmin(@PathVariable Long organizationId){
        organizationService.deleteTenantAdmin(organizationId);
        return ResponseEntity.noContent().build();
    }

}
