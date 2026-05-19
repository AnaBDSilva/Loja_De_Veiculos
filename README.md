# Loja_De_Veiculos

## Inicializar o docker com a base de dados

docker-compose up -d

## Iniciar a aplicação

mvn spring-boot:run

## Desligar a base de dados

docker-compose stop

## Verificar base de dados

docker-compose ps

## Reset da base de dados

docker exec -i loja_db_cont psql -U postgres -d postgres -c "DROP DATABASE loja_db;"
docker-compose down

## Recriar a base de dados de novo, apos apagar

docker exec -i loja_db_cont psql -U postgres -d postgres -c "CREATE DATABASE loja_db;"
docker-compose up -d

## Inicializar o serviço de email para teste (só é preciso uma vez)
docker run -d --name mailpit -p 1025:1025 -p 8025:8025 axllent/mailpit

## Iniciar o serviço de email antigo
docker start mailpit

## Verificar os emails enviados
Ir a este link
http://localhost:8025

## Parar o serviço de email
docker stop mailpit

## Apagar o serviço de email
docker rm mailpit