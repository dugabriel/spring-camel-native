# Multi-stage Dockerfile para build nativo do Spring Camel
# Stage 1: Build da aplicação nativa
FROM ghcr.io/graalvm/native-image-community:21 AS builder

# Definir diretório de trabalho
WORKDIR /build

# Copiar arquivos de configuração do Maven
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Tornar o Maven wrapper executável
RUN chmod +x ./mvnw

# Baixar dependências (cache de camadas)
RUN ./mvnw dependency:go-offline -B

# Copiar código fonte
COPY src src

# Build nativo usando o perfil 'native'
RUN ./mvnw clean package -Pnative -DskipTests

# Stage 2: Imagem runtime minimalista
FROM debian:bookworm-slim AS runtime

# Instalar dependências necessárias para o runtime
RUN apt-get update && apt-get install -y \
    ca-certificates \
    libz-dev \
    curl \
    && rm -rf /var/lib/apt/lists/*

# Criar usuário não-root para segurança
RUN groupadd -r spring && useradd -r -g spring spring

# Definir diretório de trabalho
WORKDIR /app

# Copiar o executável nativo do stage de build
COPY --from=builder /build/target/spring-camel /app/spring-camel

# Tornar o executável executável
RUN chmod +x /app/spring-camel

# Mudar para o usuário não-root
USER spring:spring

# Expor a porta padrão do Spring Boot
EXPOSE 8080

# Configurar healthcheck
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Comando para executar a aplicação
ENTRYPOINT ["./spring-camel"]