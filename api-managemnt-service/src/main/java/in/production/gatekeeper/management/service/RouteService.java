package in.production.gatekeeper.management.service;

import in.production.gatekeeper.management.dto.requestDto.HeaderRuleRequest;
import in.production.gatekeeper.management.dto.requestDto.RouteRequest;
import in.production.gatekeeper.management.dto.requestDto.RouteStatusRequest;
import in.production.gatekeeper.management.dto.responseDto.AuditRecordResponse;
import in.production.gatekeeper.management.dto.responseDto.RouteResponse;
import in.production.gatekeeper.management.dto.responseDto.RouteVersionResponse;
import in.production.gatekeeper.management.entity.*;
import in.production.gatekeeper.management.event.GatewayConfigurationEventService;
import in.production.gatekeeper.management.exception.ApiException;
import in.production.gatekeeper.management.repository.ApiRouteRepository;
import in.production.gatekeeper.management.repository.ControlPlaneAuditRecordRepository;
import in.production.gatekeeper.management.repository.RouteConfigurationVersionRepository;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.RouteMatcher;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;


@Service
public class RouteService {
    private final TenantContext tenantContext;
    private final ApiRouteRepository apiRouteRepository;
    private final ObjectMapper objectMapper;
    private final RouteConfigurationVersionRepository routeConfigurationVersionRepository;
    private final AuditService auditService;
    private final ControlPlaneAuditRecordRepository auditRecordRepository;
    private final GatewayConfigurationEventService configurationEventService;

    public RouteService(TenantContext tenantContext, ApiRouteRepository apiRouteRepository, ObjectMapper objectMapper , RouteConfigurationVersionRepository routeConfigurationVersionRepository , AuditService auditService , ControlPlaneAuditRecordRepository auditRecordRepository , GatewayConfigurationEventService configurationEventService) {
        this.tenantContext = tenantContext;
        this.apiRouteRepository = apiRouteRepository;
        this.objectMapper = objectMapper;
        this.routeConfigurationVersionRepository = routeConfigurationVersionRepository;
        this.auditService = auditService;
        this.auditRecordRepository = auditRecordRepository;
        this.configurationEventService = configurationEventService;
    }

    @Transactional
    public RouteResponse create(RouteRequest request){
        long startedAt = System.nanoTime();
        Organization organization = tenantContext.getOrganization();
        validate(request , organization);

        if(apiRouteRepository.existsByOrganizationIdAndRouteId(organization.getId() , request.getRouteId())){
            throw new ApiException(HttpStatus.CONFLICT , "Route Id is already exists for this organization");
        }

        ApiRoute route = new ApiRoute();
        route.setOrganization(organization);
        route.setConfigurationVersion(1L);
        route.setCreatedAt(LocalDateTime.now());
        apply(route , request);
        apiRouteRepository.save(route);

        saveVersion(route , "CREATED");

        auditService.record(organization , "CREATE_ROUTE" , "API_ROUTE" ,
                route.getRouteId() , startedAt ,
                "Route configuration version 1 is created");

        configurationEventService.publish("CREATED" , organization.getId(), route.getRouteId(), route.getConfigurationVersion());

        return RouteResponse.from(route);
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> findAllForTenant(){
        Organization organization = tenantContext.getOrganization();
        return toResponses(apiRouteRepository.findAllByOrganizationId(organization.getId()));
    }

    @Transactional(readOnly = true)
    public RouteResponse findById(Long id){
        Organization organization = tenantContext.getOrganization();
        return RouteResponse.from(getOwnedRoute(id , organization.getId()));
    }

    @Transactional
    public RouteResponse update(Long id , RouteRequest request){
        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        ApiRoute route = getOwnedRoute(id , organization.getId());

        if(!route.getRouteId().equals(request.getRouteId())){
            throw new ApiException(HttpStatus.BAD_REQUEST , "The route you want to changed is not there OR routeId can not be changed");
        }

        validate(request , organization);

        route.setConfigurationVersion(route.getConfigurationVersion() + 1);

        apply(route , request);

        saveVersion(route , "UPDATED");

        auditService.record(organization , "UPDATE_ROUTE" , "API_ROUTE" ,
                route.getRouteId() , startedAt ,
                "Route configuration version" + route.getConfigurationVersion() + "created");

        configurationEventService.publish("UPDATED" , organization.getId(), route.getRouteId(), route.getConfigurationVersion());

        return RouteResponse.from(route);

    }

    @Transactional
    public RouteResponse changeStatus(Long id , RouteStatusRequest request){
        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        ApiRoute route = getOwnedRoute(id , organization.getId());

        route.setActive(request.getActive());
        route.setConfigurationVersion(route.getConfigurationVersion() + 1);
        route.setUpdatedAt(LocalDateTime.now());

        String changeType = request.getActive() ? "ACTIVATED" : "DEACTIVATED";

        saveVersion(route, changeType);

        auditService.record(organization, changeType + "_ROUTE", "API_ROUTE",
                route.getRouteId(), startedAt, "Route configuration version " +
                        route.getConfigurationVersion() + " created");

        configurationEventService.publish(changeType, organization.getId(), route.getRouteId(), route.getConfigurationVersion());

        return RouteResponse.from(route);
    }

    @Transactional
    public void delete(Long id){
        long startedAt = System.nanoTime();
        Organization organization = tenantContext.getOrganization();

        ApiRoute route = getOwnedRoute(id , organization.getId());

        route.setConfigurationVersion(route.getConfigurationVersion() + 1);
        route.setUpdatedAt(LocalDateTime.now());

        saveVersion(route, "DELETED");

        auditService.record(organization, "DELETE_ROUTE", "API_ROUTE", route.getRouteId(), startedAt,
                "Final configuration saved as version " + route.getConfigurationVersion());

        configurationEventService.publish("DELETED" , organization.getId(), route.getRouteId(), route.getConfigurationVersion());

        apiRouteRepository.delete(route);

    }

    private void validate(RouteRequest request , Organization organization){
        String tenantPrefix = "/" + organization.getSlug() + "/";

        if(!request.getPathPattern().startsWith(tenantPrefix)){
            throw new ApiException(HttpStatus.BAD_REQUEST , "pathPattern must start with the tenant prefix" + tenantPrefix + "and" +  request.getPathPattern());
        }

        if(!request.getTargetPathPrefix().startsWith("/")){
            throw new ApiException(HttpStatus.BAD_REQUEST , "targetPathPrefix must start with the /");
        }

        try {
            URI uri = URI.create(request.getTargetBaseUrl());
            if(!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
                throw new IllegalArgumentException();
            }
        }
        catch(IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "targetBaseUrl must be a valid HTTP or HTTPS URL");
        }

        normalizeMethods(request.getAllowedMethods());

        for(HeaderRuleRequest rule : request.getHeaderRules()) {
            String direction = rule.getDirection().toUpperCase(Locale.ENGLISH);
            String action = rule.getAction().toUpperCase(Locale.ENGLISH);
            if(!"REQUEST".equals(direction) && !"RESPONSE".equals(direction)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Header direction must be REQUEST or RESPONSE");
            }
            if(!"ADD".equals(action) && !"REMOVE".equals(action)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Header action must be ADD or REMOVE");
            }
            if("ADD".equals(action) &&
                    (rule.getHeaderValue() == null || rule.getHeaderValue().trim().isEmpty())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "ADD header rules require headerValue");
            }
        }
    }

    private ApiRoute getOwnedRoute(Long id , Long organizationId){
        return apiRouteRepository.findByIdAndOrganizationId(id , organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND , "Route not found"));
    }

    private void apply(ApiRoute route, RouteRequest request) {
        route.setRouteId(request.getRouteId());
        route.setName(request.getName());
        route.setPathPattern(request.getPathPattern());
        route.setTargetBaseUrl(request.getTargetBaseUrl());
        route.setTargetPathPrefix(request.getTargetPathPrefix());
        route.setRequestsPerMinute(request.getRequestsPerMinute());
        route.setResponseTimeoutMs(request.getResponseTimeoutMs());
        route.setIdempotencyEnabled(request.isIdempotencyEnabled());
        route.setActive(request.isActive());
        route.setUpdatedAt(LocalDateTime.now());
        route.setAllowedMethods(normalizeMethods(request.getAllowedMethods()));

        route.getHeaderRules().clear();
        for(HeaderRuleRequest ruleRequest : request.getHeaderRules()) {
            RouteHeaderRule rule = new RouteHeaderRule();
            rule.setRoute(route);
            rule.setDirection(ruleRequest.getDirection().toUpperCase(Locale.ENGLISH));
            rule.setAction(ruleRequest.getAction().toUpperCase(Locale.ENGLISH));
            rule.setHeaderName(ruleRequest.getHeaderName());
            rule.setHeaderValue(ruleRequest.getHeaderValue());
            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());
            route.getHeaderRules().add(rule);
        }
    }

    private Set<String> normalizeMethods(Set<String> methods){
        Set<String> normalized = new HashSet<>();

        for(String method : methods){
            String value = method.toUpperCase(Locale.ENGLISH);
            try{
                HttpMethod.valueOf(value);
            } catch (IllegalArgumentException exception) {
                throw new ApiException(HttpStatus.BAD_REQUEST , "Unsupported HTTP Method : " + method);
            }
            normalized.add(value);
        }

        return normalized;
    }

    private List<RouteResponse> toResponses(List<ApiRoute> routes){
        List<RouteResponse> response = new ArrayList<>();
        for(ApiRoute route : routes){
            response.add(RouteResponse.from(route));
        }

        return response;
    }


    @Transactional(readOnly = true)
    public List<RouteResponse> findAllActiveForGateway(){
        return toResponses(
                apiRouteRepository.findAllByActiveTrueAndOrganizationStatus(OrganizationStatus.ACTIVE)
        );
    }

    private void saveVersion(ApiRoute route , String changeType){
        RouteConfigurationVersion version = new RouteConfigurationVersion();

        version.setOrganization(route.getOrganization());
        version.setRouteId(route.getRouteId());
        version.setVersionNumber(route.getConfigurationVersion());
        version.setChangeType(changeType);
        version.setConfigurationSnapshot(objectMapper.writeValueAsString(RouteResponse.from(route)));
        version.setCreatedAt(LocalDateTime.now());
        routeConfigurationVersionRepository.save(version);
    }

    @Transactional(readOnly = true)
    public List<RouteVersionResponse> getVersions(String routeId){
        Organization organization = tenantContext.getOrganization();

        List<RouteVersionResponse> response = new ArrayList<>();

        List<RouteConfigurationVersion> versions = routeConfigurationVersionRepository.findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(organization.getId(), routeId);

        for(RouteConfigurationVersion version : versions){
            response.add(RouteVersionResponse.from(version));
        }

        return response;
    }

    public List<AuditRecordResponse> getAuditRecords(){
        Organization organization = tenantContext.getOrganization();

        List<AuditRecordResponse> response = new ArrayList<AuditRecordResponse>();

        List<ControlPlaneAuditRecord> records = auditRecordRepository.findAllByOrganizationIdOrderByCreatedAtDesc(organization.getId());

        for(ControlPlaneAuditRecord record : records){
            response.add(AuditRecordResponse.from(record));
        }

        return response;
    }
}
