package com.example.demo.service;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RouteDeploymentService {

    private static final Logger logger = LoggerFactory.getLogger(RouteDeploymentService.class);

    private final CamelContext camelContext;

    public RouteDeploymentService(CamelContext camelContext) {
        this.camelContext = camelContext;
    }

    public boolean isRouteDeployed(String routeName) {
        return camelContext.getRoute(routeName) != null;
    }

    public void deployRoute(String routeName, RouteBuilder routeBuilder) throws Exception {
        if (!isRouteDeployed(routeName)) {
            logger.info("Deploying new route: {}", routeName);
            camelContext.addRoutes(routeBuilder);
            logger.info("Route {} deployed successfully", routeName);
        } else {
            logger.info("Route {} already deployed", routeName);
        }
    }
}