# 🏦 Banco Konoha

Banco fictício com conta corrente e poupança. A tela imita uma caderneta aberta: a conta de um lado, o extrato do outro.

**[Abrir o banco](https://lucas-banco-konoha.onrender.com)** · [Documentação da API](https://lucas-banco-konoha.onrender.com/api/docs)

A hospedagem é gratuita: a primeira abertura pode levar cerca de 1 minuto. Os dados voltam ao exemplo inicial quando o projeto reinicia.

Projeto de estudo de orientação a objetos. `Conta` é uma interface, `ContaBancaria` é a classe abstrata e cada tipo de conta aplica as próprias regras. É uma demonstração: não tem login e não movimenta dinheiro real.

![Conta e extrato](docs/caderneta.png)

![Abertura de conta](docs/nova-conta.png)

## O que ele faz

- Abertura de conta corrente ou poupança.
- Depósito, saque e transferência, com extrato.
- Conta corrente com limite de R$ 500,00.
- Poupança com taxa de 1% sobre o que entra.
- Operações ao mesmo tempo não perdem dinheiro: a conta fica travada durante cada uma. Um teste faz 20 operações simultâneas para garantir.

## Tecnologias

- **Backend:** Java 21, Spring Boot 3, Spring Data JPA, Flyway
- **Banco:** PostgreSQL (ou H2 em memória, sem instalar nada)
- **Frontend:** React, TypeScript e Vite
- **Testes:** JUnit e MockMvc

## Como rodar

### Com Docker

Sobe o projeto e o PostgreSQL juntos:

```bash
docker compose up --build
```

Abra http://localhost:8084. A documentação da API fica em http://localhost:8084/api/docs.

### Para desenvolver

Precisa de Java 21 e Node.js 22. O banco é opcional: sem configurar nada, os dados ficam na memória. Use dois terminais.

```bash
# 1. Backend, na porta 8084 (no Windows: mvnw.cmd spring-boot:run)
./mvnw spring-boot:run
```

```bash
# 2. Telas, na porta 5184
cd frontend
npm install
npm run dev
```

Abra http://localhost:5184. As telas se atualizam sozinhas quando você salva um arquivo.

### Testes

```bash
./mvnw verify
```

## Rotas principais

| Rota | O que faz |
| :--- | :--- |
| `GET /api/contas` | Todas as contas |
| `POST /api/clientes` | Cadastra a pessoa e abre a primeira conta |
| `POST /api/contas` | Abre outra conta para quem já é cliente |
| `GET /api/contas/{id}/extrato` | Movimentações da conta |
| `POST /api/contas/{id}/depositos` | Depósito |
| `POST /api/contas/{id}/saques` | Saque |
| `POST /api/contas/{id}/transferencias` | Transferência |

## Organização

```text
src/main/java/br/com/lucasbezerra/bancokonoha
├── controller/    Rotas da API. Recebem o pedido e chamam o service
├── service/       Regras do sistema
├── repository/    Consultas ao banco
├── model/         Tabelas do banco
├── dto/           O que a API recebe e devolve
├── exception/     Erros e a mensagem de cada um
└── config/        Configurações

src/main/resources/db/migration   Criação e mudanças das tabelas

frontend/src
├── pages/         Uma tela por arquivo
├── components/    Partes usadas nas telas
├── services/      Chamadas para a API
├── types/         Formato dos dados
└── styles/        tema.css (cores, igual em todos os meus projetos) e app.css (só deste)
```

## Onde mexer

| Para mudar | Abra |
| :--- | :--- |
| O limite da conta corrente | `model/ContaCorrente.java` |
| A taxa da poupança | `model/ContaPoupanca.java` |
| Um novo tipo de conta | Uma classe que estenda `model/ContaBancaria.java`, mais `model/TipoConta.java` e `service/ContaService.java` |
| Depósito, saque e transferência | `service/OperacaoService.java` |
| As telas | `frontend/src/pages` e `frontend/src/components` |

Para mudar uma tabela, crie um arquivo novo em `db/migration` (por exemplo, `V3__novo_campo.sql`). Não edite os que já rodaram: o Flyway recusa.

## Variáveis de ambiente

Nenhuma é obrigatória para testar.

| Nome | Para que serve |
| :--- | :--- |
| `DB_URL` | Endereço do PostgreSQL. Vazio: banco em memória, que recomeça a cada execução |
| `DB_USER`, `DB_PASSWORD` | Acesso ao banco |
| `PORT` | Porta do servidor (padrão 8084) |

## Publicar

O `Dockerfile` gera uma imagem com a API e as telas juntas. Em serviços como o Render, crie um **Web Service** com Docker a partir deste repositório, um banco PostgreSQL e preencha as variáveis acima.
