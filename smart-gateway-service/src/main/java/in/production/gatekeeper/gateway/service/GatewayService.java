package in.production.gatekeeper.gateway.service;

import in.production.gatekeeper.gateway.model.CompiledRoute;
import in.production.gatekeeper.gateway.dto.GatewayErrorResponse;
import in.production.gatekeeper.gateway.dto.GatewayRoute;
import in.production.gatekeeper.gateway.model.RateLimitResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class GatewayService {

    private final RouteRegistry routeRegistry;
    private final ObjectMapper objectMapper;
    private final RateLimitingService rateLimitingService;
    private final IdempotencyService idempotencyService;

    public GatewayService(RouteRegistry routeRegistry , ObjectMapper objectMapper , RateLimitingService rateLimitingService , IdempotencyService idempotencyService){
        this.routeRegistry = routeRegistry;
        this.objectMapper = objectMapper;
        this.rateLimitingService = rateLimitingService;
        this.idempotencyService = idempotencyService;
    }

    public ResponseEntity<byte[]> handle(HttpServletRequest request){

        long startedAt = System.nanoTime();

        String outcome = "TARGET_ERROR";
        int statusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        boolean ratelimited = false;
        HttpHeaders policyHeaders = new HttpHeaders();

        String correlationId = correlationId(request);

//        1.CompiledRoutes for incoming requests.
        Optional<CompiledRoute> matchedRoute = routeRegistry.find(request.getRequestURI());

        if(!matchedRoute.isPresent()){
            outcome = "ROUTE_NOT_FOUND";
            statusCode = HttpStatus.NOT_FOUND.value();

            return error(HttpStatus.NOT_FOUND , "No active routes matches" , correlationId , null);
        }

        CompiledRoute compiledRoute = matchedRoute.get();
        GatewayRoute route = compiledRoute.getGatewayRoute();

        if(!route.getAllowedMethods().contains(request.getMethod())){
            outcome = "METHOD_NOT_ALLOWED";
            statusCode = HttpStatus.METHOD_NOT_ALLOWED.value();

            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.ALLOW , String.join(",", route.getAllowedMethods()));
            return error(HttpStatus.METHOD_NOT_ALLOWED , "Http method is not allowed for this route" , correlationId , headers);
        }

//        2.To find rate limiting rules and apply it.

        RateLimitResult ratelimit = rateLimitingService.check(route , request.getRemoteAddr());

        policyHeaders = rateLimitHeaders(ratelimit);

        if(!ratelimit.isAllowed()){
            ratelimited = true;
            outcome = "RATE_LIMITED";
            statusCode = HttpStatus.TOO_MANY_REQUESTS.value();

            policyHeaders.set(HttpHeaders.RETRY_AFTER , String.valueOf(ratelimit.getRetryAfterSeconds()));

            return error(HttpStatus.TOO_MANY_REQUESTS , "Rate limit exceed" , correlationId , policyHeaders);
        }

//        3.Idempotency check.

          if(route.isIdempotencyEnabled() && "POST".equals(request.getMethod())){
//              idempotencyService.
          }

//        4.Header rules.

//        5.Redirect the end point to the target

//        6.Store the response if idempotency was enabled

//        7.Response back to the client

    }

    private String correlationId(HttpServletRequest request){
        String correlationId = request.getHeader("X-Correlation-ID");

        if(correlationId == null || correlationId.trim().isEmpty()) {
            return UUID.randomUUID().toString();
        }
        return correlationId;
    }

    private HttpHeaders rateLimitHeaders(RateLimitResult result){
        HttpHeaders headers = new HttpHeaders();
        if(result.getLimit() > 0){
            headers.set("X-RateLimit-Limit" , String.valueOf(result.getLimit()));
            headers.set("X-RateLimit-Remaining" , String.valueOf(result.getRemaining()));
        }

        return headers;
    }
    private ResponseEntity<byte[]> error(HttpStatus status , String message , String correlationId , HttpHeaders additionalHeaders){
        GatewayErrorResponse response = new GatewayErrorResponse(status.value() , message , correlationId , LocalDateTime.now());

        HttpHeaders headers = additionalHeaders == null ? new HttpHeaders() : additionalHeaders;

        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Correlation-ID" , correlationId);

        return ResponseEntity.status(status).headers(headers).body(objectMapper.writeValueAsString(response).getBytes(StandardCharsets.UTF_8));
    }
}
