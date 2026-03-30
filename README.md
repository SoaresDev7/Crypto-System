# Crypto System

Este projeto é um sistema de gerenciamento de criptoativos desenvolvido como parte da disciplina de Análise de Projeto
de Sistema. A aplicação permite o acompanhamento de transações e saldo de usuários, utilizando Java com Javalin, Flyway
para migrações de banco de dados e PostgreSQL.

## Desenvolvedores

- Tobias Soares
- Gabriel Cardoso

## Link da apresentação
https://www.youtube.com/watch?v=4qTtmvi7y5Y

## Tecnologias Utilizadas

- **Java 17**
- **Javalin 6.x** (Framework Web)
- **Maven** (Gerenciamento de dependências)
- **PostgreSQL** (Banco de Dados)
- **Docker & Docker Compose** (Containerização do Banco)
- **Flyway** (Migration de Banco de Dados)

## Pré-requisitos

Antes de começar, você vai precisar ter instalado em sua máquina:

- [JDK 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- [Maven](https://maven.apache.org/download.cgi)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)

---

## Como Rodar o Projeto

Siga os passos abaixo para configurar o ambiente e executar a aplicação:

### 1. Configurar Variáveis de Ambiente

Na raiz do projeto, você encontrará um arquivo chamado `.env.example`.

1. Crie uma cópia deste arquivo e renomeie para `.env`.
2. Os valores padrão já estão configurados para funcionar com o Docker, mas você pode alterá-los se necessário.

### 2. Subir o Banco de Dados (Docker)

Abra o terminal na pasta do projeto e execute o comando para subir apenas o container do banco de dados:

```bash
docker-compose up -d db

