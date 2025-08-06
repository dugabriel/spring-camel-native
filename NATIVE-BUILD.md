# Build Nativo com GraalVM

Este documento descreve como construir uma versão nativa desta aplicação Spring Boot + Apache Camel usando GraalVM.

## Pré-requisitos

1. **GraalVM** instalado (versão 21 ou superior)
2. **native-image** instalado: `gu install native-image`
3. **Maven** 3.8+ ou **Gradle** 7.5+

## Como construir

### Opção 1: Usando Spring Boot Maven Plugin (Recomendado)

```bash
# Build nativo completo
./mvnw spring-boot:build-image -Pnative

# Ou usando o plugin nativo diretamente
./mvnw native:compile -Pnative
```

### Opção 2: Usando Native Maven Plugin

```bash
# Build nativo
./mvnw clean package -Pnative

# Build com testes nativos
./mvnw clean package -Pnative -DskipTests=false
```