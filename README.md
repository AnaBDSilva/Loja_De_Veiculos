# Loja De Veículos


Este projeto consiste numa aplicação web para gestão de uma Loja de Veículos. A aplicação disponibiliza serviços RESTful integrados com uma interface web nativa baseada em templates dinâmicos.

Desenvolvido como projeto prático para a unidade curricular de **Sistemas Distribuídos (SD)** da **Universidade da Beira Interior (UBI)**.

---

## Tecnologias e Pré-requisitos

Antes de iniciar a aplicação, certifique-se de que tem as seguintes ferramentas instaladas:

* Java JDK 25
* Apache Maven
* Docker e Docker Compose

---

## Credenciais de teste já criadas

Administrador
Email -> admin1@mail.com
Palavra-passe -> admin123456

Utilizador
Email -> user1@mail.com
Palavra-passe -> user123456

---

## Iniciar a aplicação

1. Correr o script init.sh, que cria a base de dados e inicializa a app - ./scripts/init.sh

2. Para aceder, basta ir ao seguinte link - http://localhost:8080

- Para acedar aos emails do mailpit, ir ao seguinte link - http://localhost:8025

(pode ainda ser usado o script reset_db.sh que recria a base de dados e inicializa a aplicação)