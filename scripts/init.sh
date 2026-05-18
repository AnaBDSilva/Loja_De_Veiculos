#!/usr/bin/env bash
#!/bin/bash

#garante que corre dentro da pasta raiz
cd "$(dirname "$0")/.."

echo "Iniciar a Base de Dados no Docker"
docker-compose up -d

echo "Verificar o serviço de Email (Mailpit)"
if [ "$(docker ps -a -q -f name=mailpit)" ]; then
    echo "Mailpit já existe. A ligar o serviço"
    docker start mailpit
else
    echo "Mailpit não encontrado. A criar e inicializar"
    docker run -d --name mailpit -p 1025:1025 -p 8025:8025 axllent/mailpit
fi

echo "Ver emails em: http://localhost:8025"

echo "A iniciar a aplicação Spring Boot"
mvn spring-boot:run