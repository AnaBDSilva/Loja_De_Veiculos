#!/usr/bin/env bash
#!/bin/bash

#garante que corre dentro da pasta raiz
cd "$(dirname "$0")/.."

echo "Apagar a base de dados antiga 'loja_db'"
docker exec -i loja_db_cont psql -U postgres -d postgres -c "DROP DATABASE loja_db;" || true

echo "Desligar e remover os contentores do docker-compose"
docker-compose down

echo "Subir os contentores do docker-compose"
docker-compose up -d

sleep 5

echo "Criar a base de dados 'loja_db'"
docker exec -i loja_db_cont psql -U postgres -d postgres -c "CREATE DATABASE loja_db;"

sleep 5

mvn spring-boot:run