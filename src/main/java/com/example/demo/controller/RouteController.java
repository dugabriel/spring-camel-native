package com.example.demo.controller;

import com.example.demo.factory.RouteFactory;
import com.example.demo.service.RouteDeploymentService;
import org.apache.camel.ProducerTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private static final Logger logger = LoggerFactory.getLogger(RouteController.class);
    private static final String ROUTE_NAME_KEY = "routeName";
    private static final String STATUS_KEY = "status";
    private static final String MESSAGE_KEY = "message";
    private static final String ERROR_STATUS = "error";
    private static final String SUCCESS_STATUS = "success";

    private final RouteDeploymentService routeDeploymentService;
    private final RouteFactory routeFactory;
    private final ProducerTemplate producerTemplate;

    public RouteController(RouteDeploymentService routeDeploymentService,
                          RouteFactory routeFactory,
                          ProducerTemplate producerTemplate) {
        this.routeDeploymentService = routeDeploymentService;
        this.routeFactory = routeFactory;
        this.producerTemplate = producerTemplate;
    }

    @PostMapping("/deploy")
    public ResponseEntity<Map<String, Object>> deployRoute(@RequestBody Map<String, String> request) {
        String routeName = request.get(ROUTE_NAME_KEY);

        if (routeName == null || routeName.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                .body(Map.of(STATUS_KEY, ERROR_STATUS, MESSAGE_KEY, "routeName is required"));
        }

        try {
            // Deploy the route if not already deployed
            boolean wasDeployed = routeDeploymentService.isRouteDeployed(routeName);
            routeDeploymentService.deployRoute(routeName, routeFactory.createSequentialProcessorsRoute(routeName));

            return ResponseEntity.ok(Map.of(
                STATUS_KEY, SUCCESS_STATUS,
                MESSAGE_KEY, "Route deployed successfully",
                ROUTE_NAME_KEY, routeName,
                "deployed", !wasDeployed
            ));
        } catch (Exception e) {
            logger.error("Error deploying route: {}", routeName, e);
            return ResponseEntity.internalServerError()
                .body(Map.of(STATUS_KEY, ERROR_STATUS, MESSAGE_KEY, e.getMessage()));
        }
    }

    @PostMapping("/execute")
    public ResponseEntity<Map<String, Object>> executeRoute(@RequestBody Map<String, String> request) {
        String routeName = request.get(ROUTE_NAME_KEY);

        if (routeName == null || routeName.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                .body(Map.of(STATUS_KEY, ERROR_STATUS, MESSAGE_KEY, "routeName is required"));
        }

        try {
            // Deploy route if not exists
            if (!routeDeploymentService.isRouteDeployed(routeName)) {
                routeDeploymentService.deployRoute(routeName, routeFactory.createSequentialProcessorsRoute(routeName));
            }

            // Execute the route
            String result = producerTemplate.requestBody("direct:" + routeName, null, String.class);

            return ResponseEntity.ok(Map.of(
                STATUS_KEY, SUCCESS_STATUS,
                MESSAGE_KEY, "Route executed successfully",
                ROUTE_NAME_KEY, routeName,
                "result", result
            ));
        } catch (Exception e) {
            logger.error("Error executing route: {}", routeName, e);
            return ResponseEntity.internalServerError()
                .body(Map.of(STATUS_KEY, ERROR_STATUS, MESSAGE_KEY, e.getMessage()));
        }
    }

    @GetMapping("/status/{routeName}")
    public ResponseEntity<Map<String, Object>> getRouteStatus(@PathVariable String routeName) {
        boolean isDeployed = routeDeploymentService.isRouteDeployed(routeName);

        return ResponseEntity.ok(Map.of(
            ROUTE_NAME_KEY, routeName,
            "deployed", isDeployed,
            STATUS_KEY, isDeployed ? "active" : "not_deployed"
        ));
    }
}