import http from 'k6/http';
import { check, sleep, group } from 'k6';
import { Rate, Trend, Counter } from 'k6/metrics';
import { SharedArray } from 'k6/data';

// Carrega configurações
const CONFIG = JSON.parse(open('./k6-config.json'));

// Métricas customizadas
const deploySuccessRate = new Rate('deploy_success_rate');
const executeSuccessRate = new Rate('execute_success_rate');
const deployDuration = new Trend('deploy_duration');
const executeDuration = new Trend('execute_duration');
const routesCreated = new Counter('routes_created');
const routesExecuted = new Counter('routes_executed');

// Configurações do teste
export const options = {
  stages: CONFIG.load.stages,
  thresholds: CONFIG.thresholds,
  rps: CONFIG.load.targetRps,
};

// URL base
const BASE_URL = CONFIG.baseUrl + '/api/routes';

// Rotas compartilhadas entre VUs
const ROUTES = new SharedArray('routes', function () {
  const routes = [];
  for (let i = 0; i < CONFIG.routes.count; i++) {
    routes.push(`${CONFIG.routes.prefix}${CONFIG.routes.startNumber + i}`);
  }
  return routes;
});

// Estado global para tracking
let routesCreatedInSetup = false;

// Funções auxiliares
function createRoute(routeName) {
  const payload = JSON.stringify({ routeName });
  const params = {
    headers: { 'Content-Type': 'application/json' },
    timeout: CONFIG.timeouts.httpRequest,
  };
  
  const response = http.post(`${BASE_URL}/deploy`, payload, params);
  
  const success = check(response, {
    'deploy status is 200': (r) => r.status === 200,
    'deploy response valid': (r) => {
      try {
        const body = JSON.parse(r.body);
        return body.status === 'success' || body.message === 'Route already deployed';
      } catch {
        return false;
      }
    },
  });
  
  deploySuccessRate.add(success);
  deployDuration.add(response.timings.duration);
  
  if (success) {
    routesCreated.add(1);
  }
  
  return response;
}

function executeRoute(routeName) {
  const payload = JSON.stringify({ routeName });
  const params = {
    headers: { 'Content-Type': 'application/json' },
    timeout: CONFIG.timeouts.httpRequest,
  };
  
  const response = http.post(`${BASE_URL}/execute`, payload, params);
  
  const success = check(response, {
    'execute status is 200': (r) => r.status === 200,
    'execute response valid': (r) => {
      try {
        const body = JSON.parse(r.body);
        return body.status === 'success';
      } catch {
        return false;
      }
    },
  });
  
  executeSuccessRate.add(success);
  executeDuration.add(response.timings.duration);
  
  if (success) {
    routesExecuted.add(1);
  }
  
  return response;
}

function checkRouteStatus(routeName) {
  const response = http.get(`${BASE_URL}/status/${routeName}`, {
    timeout: CONFIG.timeouts.httpRequest,
  });
  
  check(response, {
    'status check is 200': (r) => r.status === 200,
  });
  
  return response;
}

// Setup - cria todas as rotas antes do teste
export function setup() {
  console.log(`Criando ${ROUTES.length} rotas antes do teste...`);
  
  const createdRoutes = [];
  
  for (let i = 0; i < ROUTES.length; i++) {
    const routeName = ROUTES[i];
    
    group('Route Creation', function () {
      const response = createRoute(routeName);
      
      if (response.status === 200) {
        createdRoutes.push(routeName);
        
        // Verifica status após criação
        sleep(0.1);
        checkRouteStatus(routeName);
      } else {
        console.warn(`Falha ao criar rota ${routeName}: ${response.status}`);
      }
    });
    
    // Pequena pausa para não sobrecarregar o servidor
    if (i % 10 === 0) {
      sleep(0.5);
    }
  }
  
  console.log(`${createdRoutes.length} rotas criadas com sucesso!`);
  
  return { 
    routes: createdRoutes,
    totalRoutes: ROUTES.length,
    timestamp: new Date().toISOString()
  };
}

// Função principal do teste
export default function (data) {
  if (data.routes.length === 0) {
    console.error('Nenhuma rota disponível para teste');
    return;
  }
  
  // Seleciona uma rota aleatória das rotas criadas
  const routeIndex = Math.floor(Math.random() * data.routes.length);
  const routeName = data.routes[routeIndex];
  
  group('Route Execution', function () {
    executeRoute(routeName);
  });
  
  // Controle de taxa de requisições
  // Com 50 VUs e 500 RPS, cada VU deve fazer ~10 req/s
  sleep(0.1);
}

// Teardown - verifica status final
export function teardown(data) {
  console.log('Verificando status das rotas após o teste...');
  
  let deployedCount = 0;
  let failedCount = 0;
  
  data.routes.forEach(routeName => {
    const response = checkRouteStatus(routeName);
    
    try {
      const body = JSON.parse(response.body);
      if (body.deployed) {
        deployedCount++;
      } else {
        failedCount++;
      }
    } catch {
      failedCount++;
    }
  });
  
  console.log(`Resumo final:`);
  console.log(`  - Rotas criadas: ${data.routes.length}`);
  console.log(`  - Rotas ativas: ${deployedCount}`);
  console.log(`  - Rotas falhas: ${failedCount}`);
  console.log(`  - Total de rotas esperadas: ${data.totalRoutes}`);
}