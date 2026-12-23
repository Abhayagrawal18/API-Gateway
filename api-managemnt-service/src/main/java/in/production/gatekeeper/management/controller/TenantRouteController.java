package in.production.gatekeeper.management.controller;

import in.production.gatekeeper.management.dto.requestDto.RouteRequest;
import in.production.gatekeeper.management.dto.requestDto.RouteStatusRequest;
import in.production.gatekeeper.management.dto.responseDto.AuditRecordResponse;
import in.production.gatekeeper.management.dto.responseDto.RouteResponse;
import in.production.gatekeeper.management.dto.responseDto.RouteVersionResponse;
import in.production.gatekeeper.management.service.RouteService;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant")
public class TenantRouteController {

    private final RouteService routeService;

    public TenantRouteController(RouteService routeService){
        this.routeService = routeService;
    }

//    create
    @PostMapping("/routes")
    public ResponseEntity<RouteResponse> create(@Valid @RequestBody RouteRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(routeService.create(request));
    }

//    get All
    @GetMapping("/routes")
    public ResponseEntity<List<RouteResponse>> findAll(){
        return ResponseEntity.ok(routeService.findAllForTenant());
    }

//    get one
    @GetMapping("/routes/{id}")
    public ResponseEntity<RouteResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(routeService.findById(id));
    }

//    update route
    @PutMapping("/routes/{id}")
    public ResponseEntity<RouteResponse> update(@PathVariable Long id , @Valid @RequestBody RouteRequest request){
        return ResponseEntity.ok(routeService.update(id , request));
    }

// update or change any one field
    @PatchMapping("/routes/{id}/status")
    public ResponseEntity<RouteResponse> changeStatus(@PathVariable Long id , @Valid @RequestBody RouteStatusRequest request){
        return ResponseEntity.ok(routeService.changeStatus(id , request));
    }

//    delete route
    @DeleteMapping("/routes/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        routeService.delete(id);
        return ResponseEntity.noContent().build();
    }

//    get all previous version of the routes
    @GetMapping("/route-versions/{routeId}")
    public ResponseEntity<List<RouteVersionResponse>> getVersions(@PathVariable String routeId){
         return ResponseEntity.ok(routeService.getVersions(routeId));
    }

    @GetMapping("/audit-records")
    public ResponseEntity<List<AuditRecordResponse>> getAuditRecords(){
        return ResponseEntity.ok(routeService.getAuditRecords());
    }

}
