#!/bin/bash

# Script para build da imagem Docker nativa do Spring Camel
set -e

echo "=== Build Docker Imagem Nativa Spring Camel ==="
echo "Iniciando build da imagem Docker..."

# Verificar se Docker está instalado
if ! command -v docker &> /dev/null; then
    echo "ERRO: Docker não encontrado. Por favor, instale o Docker primeiro."
    exit 1
fi

# Mostrar versão do Docker
echo "Docker version: $(docker --version)"

# Build da imagem
echo "Construindo imagem Docker..."
docker build -t spring-camel:native .

# Verificar se o build foi bem-sucedido
if [ $? -eq 0 ]; then
    echo "✅ Build concluído com sucesso!"
    echo ""
    echo "Para executar a aplicação:"
    echo "  docker run -p 8080:8080 spring-camel:native"
    echo ""
    echo "Ou usando docker-compose:"
    echo "  docker-compose up"
    echo ""
    echo "Para verificar os logs:"
    echo "  docker logs -f <container-id>"
    echo ""
    echo "Para testar a aplicação:"
    echo "  curl http://localhost:8080/api/routes/status/test"
else
    echo "❌ Erro no build da imagem Docker"
    exit 1
fi