# Spring Camel - Dynamic Route Deployment

This project demonstrates the use of Apache Camel with Spring Boot to create dynamic routes with 5 processors executed sequentially. Routes are deployed on-demand based on names sent via REST API.

## Features

- **5 Separate Processor Classes**: Each processor is in its own class with logging and 50ms delay
- **Dynamic Route Deployment**: Routes are deployed when requested via REST
- **REST API**: Complete API for route management and execution
- **Spring Boot**: Full integration with Spring Boot
- **Apache Camel**: Routes and processors configured with Camel DSL

## Architecture

- **Processor Classes**: Individual components for each processing step
- **RouteFactory**: Creates routes dynamically based on route names
- **RouteDeploymentService**: Manages route lifecycle (deploy/check status)
- **RouteController**: REST API for route management
- **ProcessamentoController**: Legacy endpoint for backward compatibility

## How to Run

1. **Start the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Deploy and execute a route**:
   ```bash
   # Deploy a route (optional - will auto-deploy on execute)
   curl -X POST http://localhost:8080/api/routes/deploy \
     -H "Content-Type: application/json" \
     -d '{"routeName": "my-processors"}'

   # Execute the route
   curl -X POST http://localhost:8080/api/routes/execute \
     -H "Content-Type: application/json" \
     -d '{"routeName": "my-processors"}'
   ```

3. **Check route status**:
   ```bash
   curl http://localhost:8080/api/routes/status/my-processors
   ```


## API Endpoints

### Route Management
- **POST** `/api/routes/deploy` - Deploy a new route
- **POST** `/api/routes/execute` - Execute a route (deploys if needed)
- **GET** `/api/routes/status/{routeName}` - Check if route is deployed

## Example Usage

### Deploy and Execute Custom Route
```bash
# Deploy route "order-processors"
curl -X POST http://localhost:8080/api/routes/deploy \
  -H "Content-Type: application/json" \
  -d '{"routeName": "order-processors"}'

# Execute route "order-processors"
curl -X POST http://localhost:8080/api/routes/execute \
  -H "Content-Type: application/json" \
  -d '{"routeName": "order-processors"}'

# Response:
{
  "status": "success",
  "message": "Route executed successfully",
  "routeName": "order-processors",
  "result": "{\"status\":\"success\",\"message\":\"Processed by Processor One -> Processed by Processor Two -> Processed by Processor Three -> Processed by Processor Four -> Processed by Processor Five - COMPLETED!\",\"timestamp\":\"2025-08-05 23:15:30\"}"
}
```

## Processor Classes

Each processor is implemented as a separate Spring component:
- `ProcessorOne` - First processing step
- `ProcessorTwo` - Second processing step
- `ProcessorThree` - Third processing step
- `ProcessorFour` - Fourth processing step
- `ProcessorFive` - Final processing step

## Logs

When executing a route, you'll see:
```
INFO  RouteController - Route order-processors deployed successfully
INFO  route-order-processors - Starting sequential processing with 5 processors...
INFO  ProcessorOne - Processor One executing...
INFO  ProcessorTwo - Processor Two executing...
INFO  ProcessorThree - Processor Three executing...
INFO  ProcessorFour - Processor Four executing...
INFO  ProcessorFive - Processor Five executing...
INFO  route-order-processors - Processing completed: Processed by Processor One -> ... -> COMPLETED!
```

## Technologies Used

- **Spring Boot 3.5.4**
- **Apache Camel 4.13.0**
- **Java 21**
- **Maven**

## Project Structure

```
src/main/java/com/example/demo/
├── processor/
│   ├── ProcessorOne.java
│   ├── ProcessorTwo.java
│   ├── ProcessorThree.java
│   ├── ProcessorFour.java
│   └── ProcessorFive.java
├── service/
│   └── RouteDeploymentService.java
├── factory/
│   └── RouteFactory.java
├── controller/
│   ├── RouteController.java
│   └── ProcessamentoController.java
├── CamelRoute.java
└── SpringCamelApplication.java
```