# UMI — Umidade Monitorada Inteligente

## Integrantes

- Arthur Boaventura Riesco

> Altere esta seção caso o trabalho tenha mais integrantes.

## Tema escolhido

Sistema de monitoramento de sensores de umidade do solo para pequenas propriedades agrícolas.

## Descrição da aplicação

O UMI permite cadastrar, listar, editar, atualizar leituras e excluir sensores de umidade do solo. Cada sensor possui nome, local de instalação, percentual de umidade e status. O status é calculado automaticamente pelo back-end com base na umidade:

- Acima de 40%: Normal
- Entre 25% e 40%: Atenção
- Abaixo de 25%: Crítico

A aplicação possui dashboard com contadores, listagem com filtros, formulário de cadastro/edição e relatório geral da propriedade.

## Tecnologias utilizadas

### Front-end

- React
- Vite
- TypeScript
- Bootstrap
- Fetch API

### Back-end

- Java
- Jakarta Servlets
- JDBC
- DAO
- Gson
- PostgreSQL Driver
- Apache Tomcat 10+

### Banco de dados

- PostgreSQL

## Arquitetura resumida

O projeto está dividido em duas partes principais:

```text
umi-completo/
├── frontend/     React + TypeScript + Bootstrap
├── backend/      Java Servlet + JDBC + DAO
├── database/     Scripts SQL
└── docs/         Roteiro do vídeo
```

No back-end, a organização segue a separação por responsabilidades:

```text
config/   ConnectionFactory e CorsFilter
dao/      SensorUmidadeDAO, responsável pelo CRUD no banco
model/    Classes de modelo e resposta de erro
servlet/  SensorUmidadeServlet, responsável pelos endpoints HTTP
util/     Utilitários para JSON e cálculo de status
```

O React chama o back-end usando `fetch`. O back-end recebe as requisições, usa o DAO para acessar o PostgreSQL e devolve os dados em JSON.

## Como criar o banco de dados

1. Abra o PostgreSQL ou o pgAdmin.
2. Crie o banco:

```sql
CREATE DATABASE umi_db;
```

3. Conecte-se ao banco `umi_db`.
4. Execute o script:

```text
database/schema.sql
```

O script cria a tabela `sensores_umidade` e insere dados iniciais.

## Como configurar o back-end

Por padrão, o back-end usa:

```text
Banco: umi_db
Usuário: postgres
Senha: postgres
URL: jdbc:postgresql://localhost:5432/umi_db
```

Caso sua senha do PostgreSQL seja diferente, altere o arquivo:

```text
backend/src/main/java/br/edu/pucgoias/umi/config/ConnectionFactory.java
```

Ou execute o Tomcat com variáveis de ambiente:

```bash
DB_URL=jdbc:postgresql://localhost:5432/umi_db
DB_USER=postgres
DB_PASSWORD=sua_senha
```

## Como rodar o back-end

1. Abra a pasta `backend` em uma IDE Java ou terminal.
2. Gere o arquivo WAR:

```bash
mvn clean package
```

3. Copie o arquivo gerado:

```text
backend/target/umi-backend.war
```

4. Cole o arquivo na pasta `webapps` do Apache Tomcat 10+.
5. Inicie o Tomcat.
6. Teste no navegador ou Postman:

```text
GET http://localhost:8080/umi-backend/api/sensores
```

## Endpoints do back-end

### Listar sensores

```http
GET /umi-backend/api/sensores
```

### Buscar sensor por ID

```http
GET /umi-backend/api/sensores/1
```

### Cadastrar sensor

```http
POST /umi-backend/api/sensores
Content-Type: application/json

{
  "nome": "Sensor Horta 05",
  "localInstalacao": "Canteiro de couve",
  "umidade": 36
}
```

### Atualizar sensor

```http
PUT /umi-backend/api/sensores/1
Content-Type: application/json

{
  "nome": "Sensor 01 Atualizado",
  "localInstalacao": "Canteiro de alface",
  "umidade": 55
}
```

### Excluir sensor

```http
DELETE /umi-backend/api/sensores/1
```

## Como rodar o front-end

1. Acesse a pasta `frontend`:

```bash
cd frontend
```

2. Instale as dependências:

```bash
npm install
```

3. Rode o projeto:

```bash
npm run dev
```

4. Abra no navegador:

```text
http://localhost:5173
```

O front-end está configurado para chamar:

```text
http://localhost:8080/umi-backend/api/sensores
```

Se seu back-end estiver em outro endereço, crie um arquivo `frontend/.env`:

```env
VITE_API_URL=http://localhost:8080/umi-backend/api/sensores
```

## CORS

O CORS foi necessário porque o React roda em uma origem diferente do Java:

```text
React: http://localhost:5173
Java/Tomcat: http://localhost:8080
```

Sem CORS, o navegador bloqueia as requisições. A classe abaixo libera o acesso do front-end ao back-end:

```text
backend/src/main/java/br/edu/pucgoias/umi/config/CorsFilter.java
```

Ela permite os métodos:

```text
GET, POST, PUT, DELETE, OPTIONS
```

## Prints da aplicação funcionando

Inclua aqui os prints antes de enviar no GitHub:

```text
docs/print-dashboard.png
docs/print-cadastro.png
docs/print-edicao.png
docs/print-postman.png
```

## Link do vídeo explicativo

Cole aqui o link do vídeo:

```text
https://...
```

## Observações para entrega

Não envie ao GitHub:

- `node_modules`
- `frontend/dist`
- `backend/target`
- arquivos `.env` com senhas reais
- arquivos temporários da IDE

O repositório deve conter o código do front-end, back-end, script SQL, README, `.gitignore`, prints e link do vídeo.
