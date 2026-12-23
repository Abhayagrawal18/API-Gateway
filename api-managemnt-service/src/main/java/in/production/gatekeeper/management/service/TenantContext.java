package in.production.gatekeeper.management.service;

import in.production.gatekeeper.management.entity.Organization;
import in.production.gatekeeper.management.entity.OrganizationStatus;
import in.production.gatekeeper.management.exception.ApiException;
import in.production.gatekeeper.management.repository.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {
//    This contxt is been created for only to fetch the whole context detials for the tenant admin
//    for personally use when tenant admin login we want to get the organization of that tenant we take from this context

    private final OrganizationRepository organizationRepository;

    public TenantContext(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public Organization getOrganization(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(!(authentication instanceof JwtAuthenticationToken)){
            throw new ApiException(HttpStatus.FORBIDDEN , "The tenant identity is missing");
        }

        Long organizationId = ((JwtAuthenticationToken) authentication).getToken().getClaim("organizationId");

        if(organizationId == null){
            throw new ApiException(HttpStatus.FORBIDDEN , "The tenant identity is missing");
        }

        Organization organization = organizationRepository.findById(organizationId).
                orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN , "Organization is not found"));

        if(organization.getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiException(HttpStatus.FORBIDDEN , "The organization is not active or accessible");
        }

        return organization;

    }




}
