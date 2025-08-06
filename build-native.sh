#!/bin/bash

# Script para build nativo com GraalVM
set -e

echo "=== Build Nativo Spring Boot + Apache Camel ==="
echo "Verificando pré-requisitos..."

# Verificar se GraalVM está instalado
if ! command -v native-image &> /dev/null; then
    echo "ERRO: native-image não encontrado. Instale com:"
    echo "  gu install native-image"
    exit 1
fi

# Verificar versão do Java
echo "Java version: $(java -version 2>&1 | head -n 1)"
echo "GraalVM version: $(native-image --version 2>&1 | head -n 1)"

# Limpar build anterior
echo "Limpando build anterior..."
./mvnw clean

# Build nativo
echo "Iniciando build nativo..."
./mvnw package -Pnative -DskipTests

# Verificar resultado
if [ -f "target/spring-camel" ]; then
    echo "✓ Build nativo concluído com sucesso!"
    echo "Executável: target/spring-camel"
    echo "Tamanho: $(du -h target/spring-camel | cut -f1)"
elif [ -f "target/spring-camel.exe" ]; then
    echo "✓ Build nativo concluído com sucesso!"
    echo "Executável: target/spring-camel.exe"
    echo "Tamanho: $(du -h target/spring-camel.exe | cut -f1)"
else
    echo "ERRO: Executável nativo não encontrado"
    exit 1
fi