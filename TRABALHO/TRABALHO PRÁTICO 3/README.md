# 🎓 Matrícula Fácil: Sistema de Matrículas

> [!NOTE]
> Sistema web para uma universidade informatizar as matrículas. A secretaria monta o currículo de cada semestre e abre o período de matrículas. Os alunos se matriculam em até 4 disciplinas obrigatórias e 2 optativas, e os professores consultam quem está nas suas turmas. Ao fim do período, disciplinas com menos de 3 alunos são canceladas, e o sistema de cobranças é avisado a cada matrícula.

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.9-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-wrapper-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-8-007ec6?style=for-the-badge&logo=vite&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white)

Laboratório 03 de **Desenvolvimento e Integração de Aplicações Web (DIAW)**, Engenharia de Software, PUC Minas. Professor: João Paulo Carneiro Aramuni.

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Modelagem (UML)](#-modelagem-uml)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
- [API REST](#-api-rest)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)

---

## 🔗 Links Úteis
* 📖 **Modelos UML (todas as versões):** [docs/diagramas.md](docs/diagramas.md)
* 🖼️ **Imagens dos diagramas:** [docs/diagramas/png](docs/diagramas/png)
* 🖥️ **Prints das telas:** [docs/prints](docs/prints)

---

## 📝 Sobre o Projeto

Hoje a universidade faz as matrículas manualmente. Este projeto informatiza o processo:

- A **secretaria** mantém cursos, disciplinas, professores e alunos. Ela gera o **currículo de cada semestre** (as disciplinas ofertadas) e abre o **período de matrículas**.
- Durante o período, o **aluno** acessa o sistema com login e senha para se matricular e cancelar matrículas, sempre dentro das regras da universidade.
- O **professor** consulta os alunos matriculados em cada disciplina que leciona.
- A cada matrícula ou cancelamento, o **sistema de cobranças** é notificado com o valor que o aluno vai pagar no semestre.

### 📏 Regras de negócio implementadas

| Regra | Onde está no código |
| --- | --- |
| Login obrigatório para alunos, professores e secretaria, com senha validada (hash BCrypt) | `AuthService`, `SecurityConfig` |
| Cada curso tem nome, número de créditos e é constituído por várias disciplinas | `Curso`, `Disciplina.cursoId` |
| Aluno se matricula em até **4 disciplinas obrigatórias** (1ª opção) e **2 optativas** (alternativas) | `TipoMatricula`, `MatriculaService.matricular` |
| Só é possível se matricular ou cancelar **durante o período de matrículas** | `PeriodoMatricula.estaAberto`, `MatriculaService` |
| Com **60 alunos**, as matrículas da disciplina são encerradas | `Disciplina.aceitaMatricula` |
| No fim do período, disciplina com **3 alunos ou mais** fica **ativa**. Com menos, é **cancelada**, junto com as matrículas nela | `Disciplina.definirSituacaoFinal`, `PeriodoMatriculaService.encerrar` |
| Depois da matrícula, o **sistema de cobranças é notificado** para cobrar as disciplinas do semestre | `SistemaCobranca`, `CobrancaService` |
| Professor vê apenas os alunos das **suas** disciplinas | `DisciplinaService.alunosDaDisciplinaDoProfessor` |
| Aluno só se matricula em disciplinas do **seu curso** e do **semestre do período** | `MatriculaService.matricular` |

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação:** a mesma tela de login serve para os três perfis. O token JWT define o que cada um acessa.
- 🧑‍🎓 **Aluno:** lista as disciplinas disponíveis com vagas e professor, faz matrícula obrigatória ou optativa e cancela matrículas. Também vê os contadores 4/2, os créditos, o valor do semestre e as cobranças.
- 👨‍🏫 **Professor:** vê as disciplinas que leciona, com o número de inscritos, e a lista de alunos matriculados em cada uma.
- 🏛️ **Secretaria:** mantém cursos, currículo (disciplinas), alunos e professores. Abre e encerra períodos de matrícula, com o resultado de quais disciplinas vão ocorrer, e consulta as cobranças.
- 💰 **Integração com cobranças:** a cobrança de cada aluno é recalculada a cada matrícula ou cancelamento e fechada no fim do período.

---

## 📖 Histórias de Usuário

| ID | Como... | Quero... | Para... |
| --- | --- | --- | --- |
| HU01 | usuário (aluno, professor ou secretaria) | entrar no sistema com login e senha | acessar somente as funções do meu perfil |
| HU02 | secretaria | cadastrar, editar e remover cursos com nome e créditos | organizar a oferta da universidade |
| HU03 | secretaria | gerar o currículo do semestre, cadastrando disciplinas com curso, professor, créditos e valor | definir o que será ofertado |
| HU04 | secretaria | manter os alunos e professores, com as senhas de acesso | que eles possam usar o sistema |
| HU05 | secretaria | abrir um período de matrículas com data de início e fim | controlar quando os alunos podem se matricular |
| HU06 | aluno | ver as disciplinas do meu curso abertas no semestre, com professor, créditos, valor e vagas | escolher o que vou cursar |
| HU07 | aluno | me matricular em até 4 disciplinas obrigatórias e 2 optativas | montar meu semestre |
| HU08 | aluno | cancelar uma matrícula durante o período | mudar de ideia antes do semestre começar |
| HU09 | sistema de cobranças | ser notificado das disciplinas de cada aluno no semestre | cobrar o valor correto |
| HU10 | aluno | ver o valor que será cobrado no semestre | me planejar financeiramente |
| HU11 | professor | ver os alunos matriculados em cada disciplina que leciono | conhecer minhas turmas |
| HU12 | secretaria | encerrar o período de matrículas | confirmar as disciplinas com pelo menos 3 alunos e cancelar as outras |

### Critérios de aceitação

**HU01: Login**
- Sem login, nenhuma tela ou rota da API (exceto o login) pode ser acessada (HTTP 401).
- Login ou senha errados mostram "Login ou senha inválidos".
- Cada perfil só acessa a sua área: um aluno que tenta usar uma rota da secretaria recebe HTTP 403.
- As senhas são guardadas com hash (BCrypt), nunca em texto puro.

**HU03: Gerar currículo**
- O código da disciplina não se repete dentro do mesmo semestre.
- O semestre segue o formato `2027/1`.
- Uma disciplina que já tem matrículas não pode ser removida.

**HU05: Período de matrículas**
- Só existe um período por semestre.
- A data de fim não pode ser anterior à de início.

**HU07: Matricular-se**
- Só é possível dentro das datas do período, enquanto ele não estiver encerrado.
- A disciplina precisa ser do curso do aluno e do semestre do período.
- Não dá para se matricular duas vezes na mesma disciplina.
- Na 5ª obrigatória ou na 3ª optativa, o sistema mostra "Limite ... atingido".
- Com 60 alunos inscritos, a disciplina não aceita mais matrículas.
- Depois de cada matrícula, o sistema de cobranças é notificado.

**HU08: Cancelar matrícula**
- Só é possível durante o período.
- A matrícula fica com a situação `CANCELADA` (o histórico é mantido) e a cobrança é recalculada.

**HU11: Alunos da disciplina**
- O professor só consegue ver os alunos das disciplinas que ele leciona (HTTP 403 nas outras).

**HU12: Encerrar período**
- Disciplinas com 3 alunos ou mais ficam `ATIVA`. As demais ficam `CANCELADA`, e as matrículas nelas ficam `DISCIPLINA_CANCELADA`.
- As cobranças do semestre são recalculadas e fechadas.
- Depois de encerrado, ninguém mais se matricula nem cancela.

---

## 📐 Modelagem (UML)

Todas as versões dos diagramas, com a tabela do que mudou da versão inicial para a final, estão em **[docs/diagramas.md](docs/diagramas.md)**.

### Diagrama de Casos de Uso

```mermaid
flowchart LR
    U(["👤 Usuário"])
    AL(["👤 Aluno"])
    PR(["👤 Professor"])
    SE(["👤 Secretaria"])
    CB(["🖥️ Sistema de Cobranças"])
    AL -. é um .-> U
    PR -. é um .-> U
    SE -. é um .-> U

    subgraph SM["Sistema de Matrículas"]
        UC01([Fazer login])
        UC02([Consultar disciplinas disponíveis])
        UC03([Matricular-se em disciplina])
        UC04([Cancelar matrícula])
        UC05([Consultar minhas cobranças])
        UC06([Consultar alunos matriculados])
        UC07([Gerar currículo do semestre])
        UC08([Manter cursos])
        UC09([Manter alunos])
        UC10([Manter professores])
        UC11([Abrir período de matrículas])
        UC12([Encerrar período de matrículas])
        UC13([Consultar cobranças])
        UC14([Notificar sistema de cobranças])
    end

    U --- UC01
    AL --- UC02 & UC03 & UC04 & UC05
    PR --- UC06
    SE --- UC07 & UC08 & UC09 & UC10 & UC11 & UC12 & UC13
    UC03 -. include .-> UC14
    UC04 -. include .-> UC14
    UC12 -. include .-> UC14
    UC14 --- CB
```

### Diagrama de Classes (versão final, igual ao código)

```mermaid
classDiagram
    direction TB
    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senha
        +getPerfil()* Perfil
    }
    class Aluno {
        <<Document alunos>>
        -String matricula
        -String cursoId
        +getPerfil() Perfil
    }
    class Professor {
        <<Document professores>>
        +getPerfil() Perfil
    }
    class Secretaria {
        <<Document secretarias>>
        +getPerfil() Perfil
    }
    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }
    class Curso {
        <<Document cursos>>
        -String id
        -String nome
        -int creditos
    }
    class Disciplina {
        <<Document disciplinas>>
        +int MINIMO_ALUNOS = 3$
        +int MAXIMO_ALUNOS = 60$
        -String id
        -String codigo
        -String nome
        -int creditos
        -double valor
        -String semestre
        -String cursoId
        -String professorId
        -StatusDisciplina status
        +aceitaMatricula(long inscritos) boolean
        +definirSituacaoFinal(long inscritos) void
    }
    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        ATIVA
        CANCELADA
    }
    class PeriodoMatricula {
        <<Document periodos>>
        -String id
        -String semestre
        -LocalDate dataInicio
        -LocalDate dataFim
        -boolean encerrado
        +estaAberto(LocalDate hoje) boolean
        +encerrar() void
    }
    class Matricula {
        <<Document matriculas>>
        -String id
        -String alunoId
        -String disciplinaId
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        -LocalDateTime dataCancelamento
        +isAtiva() boolean
        +cancelar() void
        +cancelarPorDisciplina() void
    }
    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA (limite 4)
        OPTATIVA (limite 2)
        +getLimite() int
    }
    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
        DISCIPLINA_CANCELADA
    }
    class Cobranca {
        <<Document cobrancas>>
        -String id
        -String alunoId
        -String semestre
        -List~ItemCobranca~ itens
        -double valorTotal
        -boolean fechada
        -LocalDateTime atualizadaEm
        +atualizarItens(List~ItemCobranca~ itens) void
    }
    class ItemCobranca {
        <<record>>
        String disciplinaId
        String codigo
        String nome
        double valor
    }
    class SistemaCobranca {
        <<interface>>
        +notificarMatriculas(String alunoId, String semestre) void
        +fecharSemestre(String semestre) int
    }
    class CobrancaService {
        +notificarMatriculas(String alunoId, String semestre) void
        +fecharSemestre(String semestre) int
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario ..> Perfil
    Curso "1" *-- "*" Disciplina : constituído por
    Aluno "*" --> "1" Curso : cursa
    Disciplina "*" --> "1" Professor : lecionada por
    Disciplina --> StatusDisciplina
    PeriodoMatricula "1" .. "*" Disciplina : mesmo semestre
    Matricula "*" --> "1" Aluno
    Matricula "*" --> "1" Disciplina
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
    Cobranca "*" --> "1" Aluno : cobrado
    Cobranca "1" *-- "*" ItemCobranca
    SistemaCobranca <|.. CobrancaService
    CobrancaService ..> Cobranca : grava
```

> A versão inicial (v1) e o diagrama das camadas controller → service → repository estão em [docs/diagramas.md](docs/diagramas.md).

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end
* **Biblioteca:** React 19
* **Linguagem:** JavaScript (ES2022+), JSX
* **Rotas:** React Router 7
* **Estilização:** CSS próprio (`src/styles.css`), responsivo
* **Estado:** Context API (`AuthContext`) + `useState`/`useEffect`
* **Build Tool:** Vite 8

### 🖥️ Back-end
* **Linguagem:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.9 (Spring Web MVC, Spring Data MongoDB, Bean Validation)
* **Banco de Dados:** MongoDB Atlas
* **Autenticação:** Spring Security + OAuth2 Resource Server (tokens JWT HS256), senhas com BCrypt
* **Build e dependências:** Apache Maven (Maven Wrapper incluso)
* **Testes:** JUnit 5, MockMvc, mongo-java-server (MongoDB em memória)

---

## 🏗 Arquitetura

O back-end é um monólito em **camadas** (padrão MVC do Spring) e expõe uma API REST consumida pelo front-end React:

- **Controller:** recebe as requisições HTTP, valida o corpo (`@Valid`) e devolve DTOs. As rotas são separadas por perfil (`/api/aluno`, `/api/professor`, `/api/secretaria`), o que deixa a autorização simples e explícita no `SecurityConfig`.
- **Service:** concentra as regras de negócio (limites 4/2, período aberto, 60 vagas, mínimo de 3 alunos).
- **Repository:** interfaces `MongoRepository` do Spring Data, com consultas derivadas do nome do método.
- **Model:** documentos do MongoDB (`@Document`), com regras simples no próprio objeto (`Disciplina.aceitaMatricula`, `PeriodoMatricula.estaAberto`).
- **DTOs:** `record`s Java, para nunca expor a senha nem o modelo interno.
- **Integração com cobranças:** a interface `SistemaCobranca` isola o sistema externo. No protótipo, `CobrancaService` implementa essa interface e grava as cobranças no MongoDB. Para trocar por uma integração real (fila ou API), basta outra implementação.

```mermaid
flowchart TB
    U(["👤 Aluno / Professor / Secretaria"])
    subgraph FE["Front-end · React 19 + Vite"]
        P["Páginas por perfil<br/>Login · Matrícula · Minhas disciplinas · Secretaria"]
        AC["AuthContext<br/>(token JWT no localStorage)"]
        API["services/api.js<br/>(fetch + Authorization: Bearer)"]
        P --> AC --> API
    end
    subgraph BE["Back-end · Spring Boot 4 · Java 25"]
        SEC["Spring Security<br/>OAuth2 Resource Server (JWT)<br/>ROLE_ALUNO · ROLE_PROFESSOR · ROLE_SECRETARIA"]
        CT["Controllers REST<br/>/api/auth · /api/aluno · /api/professor · /api/secretaria"]
        SV["Services<br/>regras de matrícula, período e currículo"]
        CB["SistemaCobranca<br/>(interface → CobrancaService)"]
        RP["Repositories<br/>Spring Data MongoDB"]
        SEC --> CT --> SV --> RP
        SV --> CB --> RP
    end
    DB[("MongoDB Atlas<br/>alunos · professores · secretarias<br/>cursos · disciplinas · periodos<br/>matriculas · cobrancas")]
    U --> P
    API -- "HTTP/JSON" --> SEC
    RP -- "mongodb+srv://" --> DB
```

### Modelo de dados (MongoDB)

| Coleção | Conteúdo |
| --- | --- |
| `alunos`, `professores`, `secretarias` | Usuários (login único entre as três) |
| `cursos` | Nome e créditos |
| `disciplinas` | Currículo do semestre: código, nome, créditos, valor, semestre, curso, professor e situação |
| `periodos` | Períodos de matrícula por semestre |
| `matriculas` | Aluno × disciplina, com tipo (obrigatória/optativa) e situação |
| `cobrancas` | Valor por aluno e semestre, com as disciplinas embutidas (`itens`) |

---

## 🔧 Instalação e Execução

### Pré-requisitos
* **Java JDK 25** (o projeto usa `java.version=25`)
* **Node.js** 20 ou superior + npm
* Uma conta gratuita no **MongoDB Atlas**

### 🗄️ Configuração do MongoDB Atlas
1. Crie um cluster gratuito (**M0**) em <https://www.mongodb.com/cloud/atlas>.
2. Em **Database Access**, crie um usuário do banco com senha.
3. Em **Network Access**, clique em **Add IP Address** e libere o seu IP (ou `0.0.0.0/0`).
4. Em **Connect → Drivers**, copie a string de conexão.

### 🔑 Variáveis de Ambiente

#### 1. Back-end (Spring Boot)
Copie `backend/.env.example` para `backend/.env` e preencha. O `.env` está no `.gitignore` e **não vai para o GitHub**.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | String de conexão do Atlas (com o nome do banco antes do `?`) | `mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/matriculas?retryWrites=true&w=majority` |
| `MONGODB_DATABASE` | Nome do banco | `matriculas` |
| `JWT_SECRET` | (Opcional) segredo dos tokens, com 32 caracteres ou mais. Sem ele, um segredo aleatório é gerado a cada execução | `uma-frase-secreta-bem-grande-com-32+` |
| `PORT` | (Opcional) porta da API | `8080` |

> No Spring Boot 4, a propriedade de conexão é `spring.mongodb.uri` (e não mais `spring.data.mongodb.uri`). Ela já está configurada no `application.properties` para ler `MONGODB_URI`.

#### 2. Front-end (React, Vite)
Opcional: crie `frontend/.env` se a API não estiver em `http://localhost:8080`.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | Endereço da API, sem `/api` no final | `http://localhost:8080` |

### ⚡ Como Executar a Aplicação

#### Terminal 1: Back-end (Spring Boot)
```bash
cd backend
./mvnw spring-boot:run        # Linux / macOS / Git Bash
.\mvnw.cmd spring-boot:run    # Windows (PowerShell)
```
🚀 *A API sobe em **http://localhost:8080**. Na primeira execução, ela cria os dados de exemplo no MongoDB:*

```text
Carga inicial concluída. Logins: secretaria, professor, aluno (senha 123456). Semestre 2027/1.
```

#### Terminal 2: Front-end (React, Vite)
```bash
cd frontend
npm install
npm run dev
```
🎨 *O front-end abre em **http://localhost:5173**.*

### 👤 Usuários de demonstração
Todos usam a senha **`123456`**. A tela de login também tem botões que preenchem esses usuários.

| Perfil | Login | Observação |
| --- | --- | --- |
| Secretaria | `secretaria` | Acesso a cursos, currículo, alunos, professores, períodos e cobranças |
| Professor | `professor` | Leciona ES101 e ES102 (também existem `ana.souza` e `marcos.lima`) |
| Aluno | `aluno` | Engenharia de Software, sem matrículas, ideal para testar os limites 4/2 |
| Aluno | `maria`, `bruno`, `julia` | Já matriculados em ES101 (que tem 3 alunos e fica ativa ao encerrar) |
| Aluno | `rafael` | Ciência da Computação |

> O período de matrículas de exemplo começa 7 dias antes da primeira execução e termina 30 dias depois. Para recriar os dados, apague as coleções no Atlas (ou o banco `matriculas`) e reinicie a API.

---

## 🌐 API REST

Todas as rotas, menos `/api/auth/login` e `/api/status`, exigem o cabeçalho `Authorization: Bearer <token>`.

| Método | Rota | Perfil | Descrição |
| --- | --- | --- | --- |
| `POST` | `/api/auth/login` | público | Login, devolve `token` + `usuario` |
| `GET` | `/api/auth/me` | todos | Dados do usuário logado |
| `GET` | `/api/periodos/atual` | todos | Período de matrículas atual |
| `GET` | `/api/aluno/disciplinas` | ALUNO | Disciplinas do curso abertas no período |
| `GET` | `/api/aluno/matriculas` | ALUNO | Minhas matrículas |
| `POST` | `/api/aluno/matriculas` | ALUNO | Matricular `{"disciplinaId", "tipo": "OBRIGATORIA" \| "OPTATIVA"}` |
| `PATCH` | `/api/aluno/matriculas/{id}/cancelar` | ALUNO | Cancelar matrícula |
| `GET` | `/api/aluno/cobrancas` | ALUNO | Minhas cobranças |
| `GET` | `/api/professor/disciplinas` | PROFESSOR | Disciplinas que leciono |
| `GET` | `/api/professor/disciplinas/{id}/alunos` | PROFESSOR | Alunos matriculados |
| `GET/POST/PUT/DELETE` | `/api/secretaria/cursos` | SECRETARIA | Cursos |
| `GET/POST/PUT/DELETE` | `/api/secretaria/disciplinas` | SECRETARIA | Currículo (disciplinas) |
| `GET` | `/api/secretaria/disciplinas/{id}/alunos` | SECRETARIA | Alunos de uma disciplina |
| `GET/POST/PUT/DELETE` | `/api/secretaria/alunos` | SECRETARIA | Alunos |
| `GET/POST/PUT/DELETE` | `/api/secretaria/professores` | SECRETARIA | Professores |
| `GET/POST` | `/api/secretaria/periodos` | SECRETARIA | Períodos de matrícula |
| `POST` | `/api/secretaria/periodos/{id}/encerrar` | SECRETARIA | Encerra o período (ativa ou cancela disciplinas) |
| `GET` | `/api/secretaria/cobrancas` | SECRETARIA | Cobranças enviadas |

**Exemplo:**
```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
     -d '{"login":"aluno","senha":"123456"}'
```

Erros seguem o formato `{"erro": "mensagem", "campos": {"campo": "mensagem"}}`: `400` para dados inválidos, `401` sem login, `403` para perfil errado, `404` quando o registro não existe e `409` quando uma regra de negócio é violada.

---

## 📂 Estrutura de Pastas

```
TRABALHO PRÁTICO 3/
├── README.md                         # 📘 Este documento (histórias de usuário + UML)
├── docs/
│   ├── diagramas.md                  # 📐 Todas as versões dos modelos UML
│   ├── diagramas/                    # Fontes Mermaid (.mmd) + png/ + svg/
│   └── prints/                       # 🖼️ Capturas de tela
├── backend/                          # ☕ API Spring Boot
│   ├── .env.example                  # 🧩 Modelo das variáveis (o .env não é versionado)
│   ├── pom.xml
│   └── src/
│       ├── main/java/br/pucminas/matriculas/
│       │   ├── model/                # 🧬 Documentos: Usuario, Aluno, Professor, Secretaria, Curso,
│       │   │                         #    Disciplina, PeriodoMatricula, Matricula, Cobranca + enums
│       │   ├── repository/           # 🗄️ Interfaces MongoRepository
│       │   ├── service/              # ⚙️ Regras de negócio + SistemaCobranca
│       │   ├── controller/           # 🎮 Endpoints REST
│       │   ├── dto/                  # ✉️ Records de entrada e saída
│       │   ├── security/             # 🛡️ TokenService (JWT) e UsuarioLogado
│       │   ├── config/               # 🔧 SecurityConfig, JwtConfig, DadosIniciais
│       │   └── exception/            # 💥 Exceções e TratadorDeErros
│       ├── main/resources/application.properties
│       └── test/java/...             # 🧪 Testes da API e do modelo
└── frontend/                         # ⚛️ React + Vite
    ├── .env.example
    ├── package.json
    └── src/
        ├── pages/aluno/              # Matrícula, Cobranças
        ├── pages/professor/          # Minhas disciplinas
        ├── pages/secretaria/         # Períodos, Currículo, Cursos, Alunos, Professores, Cobranças
        ├── components/               # Layout, Cadastro (CRUD genérico), Ui (modal, avisos...)
        ├── context/AuthContext.jsx   # Login e logout
        ├── services/api.js           # Chamadas HTTP com o token
        └── styles.css
```

---

## 🎥 Demonstração

| Login | Aluno: matrícula |
| :---: | :---: |
| <img src="docs/prints/01-login.png" alt="Tela de login" width="420"> | <img src="docs/prints/02-aluno-matricula.png" alt="Matrícula do aluno" width="420"> |
| **Aluno: disciplinas disponíveis** | **Aluno: cobranças** |
| <img src="docs/prints/03-aluno-disciplinas.png" alt="Disciplinas disponíveis" width="420"> | <img src="docs/prints/04-aluno-cobrancas.png" alt="Cobranças do aluno" width="420"> |
| **Professor: minhas disciplinas** | **Professor: alunos matriculados** |
| <img src="docs/prints/05-professor-disciplinas.png" alt="Disciplinas do professor" width="420"> | <img src="docs/prints/06-professor-alunos.png" alt="Alunos da disciplina" width="420"> |
| **Secretaria: currículo do semestre** | **Secretaria: nova disciplina** |
| <img src="docs/prints/07-secretaria-curriculo.png" alt="Currículo" width="420"> | <img src="docs/prints/08-secretaria-nova-disciplina.png" alt="Nova disciplina" width="420"> |
| **Secretaria: encerramento do período** | **Secretaria: cobranças** |
| <img src="docs/prints/09-secretaria-encerramento.png" alt="Encerramento do período" width="420"> | <img src="docs/prints/10-secretaria-cobrancas.png" alt="Cobranças" width="420"> |

---

## 🧪 Testes

```bash
cd backend
./mvnw test          # Windows: .\mvnw.cmd test
```

Os testes **não precisam do Atlas**: eles sobem um MongoDB em memória (mongo-java-server) e usam os dados de exemplo.

- `ModeloTest`: regras do domínio (60 vagas, mínimo de 3 alunos, limites 4/2, período aberto).
- `MatriculasApiTest`: testa a API de ponta a ponta. Cobre o login obrigatório, o perfil errado (403), os limites de 4 obrigatórias e 2 optativas, o cancelamento com notificação de cobrança, o professor vendo só as próprias turmas e o encerramento do período.

---

## 🔗 Documentações utilizadas

* 📖 [Spring Boot](https://docs.spring.io/spring-boot/index.html)
* 📖 [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* 📖 [Spring Security: OAuth2 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
* 📖 [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
* 📖 [React](https://react.dev/reference/react)
* 📖 [Vite](https://vite.dev/config/)
* 📖 [Mermaid (diagramas)](https://mermaid.js.org/)

---

## 👥 Autores

| 👤 Nome | :octocat: GitHub |
|---------|-----------------|
| Lucas Silva Borges | [LucasSilvaBorges02](https://github.com/LucasSilvaBorges02) |
