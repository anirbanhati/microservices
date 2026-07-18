package com.eazybytes.gatewayserver.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
@Order(1)
@Component
public class RequestTraceFilter implements GlobalFilter {

    public static final Logger logger= LoggerFactory.getLogger(RequestTraceFilter.class);
    @Autowired
    FilterUtility filterUtility;
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain)
    {
        HttpHeaders requestHttpHeaders=exchange.getRequest().getHeaders();
        if(isCorrelationIdPresent(requestHttpHeaders))
        {
            logger.debug("present correlationId={}",filterUtility.getCorrelationId(requestHttpHeaders));
        }
        else
        {
            String correlaionId=generateCorrelationId();
            exchange=filterUtility.setCorrelationId(exchange,correlaionId);
            logger.debug("generated CorrelationId={}",correlaionId);
        }
        return chain.filter(exchange);
    }

    private boolean isCorrelationIdPresent(HttpHeaders requestHeaders)
    {
        return filterUtility.getCorrelationId(requestHeaders) != null;
    }

    private String generateCorrelationId()
    {
        return java.util.UUID.randomUUID().toString();
    }
}
