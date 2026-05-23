# Sistema de Estacionamento (Java + PostgreSQL)

Projeto acadêmico de controle de estacionamento com cadastro de veículos, registro de entrada/saída, cálculo de pagamento e histórico de movimentações.

## Linguagem e Stack

- **Linguagem:** Java 17
- **Build/gerenciamento:** Maven
- **Banco de dados:** PostgreSQL 15
- **Containerização:** Docker / Docker Compose

## Ferramentas necessárias

- **Git** (para clonar o repositório)
- **JDK 17**
- **Maven 3.9+**
- **Docker Desktop** (opcional, recomendado para subir o PostgreSQL)

> Se você usar Docker para o banco, não precisa instalar PostgreSQL localmente.

## Estrutura principal

- `Main.java`: ponto de entrada da aplicação

## Como executar (GitHub)

### 1) Clonar o repositório

```bash
git clone <URL_DO_REPOSITORIO>
cd ParkingLot
```

### 2) Subir o PostgreSQL com Docker Compose

```bash
docker compose up -d
```

### 3) Compilar o projeto

```bash
mvn clean package
```

### 4) Executar a aplicação

#### Via IDE (Recomendação):

Ir até o arquivo Main.java e colocar para executar no botão de play no canto superior direito.

## Funcionalidades

- Cadastro de veículo (Carro, Moto, Caminhonete)
- Registro de entrada em vaga (1 a 10)
- Registro de saída com cálculo de valor
- Listagem de veículos estacionados
- Histórico geral de movimentações

## Observações

- As tabelas são criadas automaticamente ao iniciar a aplicação.
- Se o banco não estiver disponível, a inicialização falhará.
- O sistema é executado em modo console (menu interativo).

## Licença

Uso acadêmico.
