# 📐 Modelos UML — Sistema de Matrículas

Todos os diagramas estão em **Mermaid**, que o GitHub desenha automaticamente. Os arquivos-fonte ficam em [`diagramas/`](diagramas) (`.mmd`), e as imagens exportadas ficam em [`diagramas/png`](diagramas/png) e [`diagramas/svg`](diagramas/svg).

| Diagrama | Versão | Arquivo |
| --- | --- | --- |
| Casos de uso | v1 (única) | [`casos-de-uso.mmd`](diagramas/casos-de-uso.mmd) |
| Classes (análise) | v1 — modelo inicial | [`classes-v1.mmd`](diagramas/classes-v1.mmd) |
| Classes (projeto) | v2 — final, igual ao código | [`classes-v2.mmd`](diagramas/classes-v2.mmd) |
| Classes por camada (controller/service/repository) | v2 | [`camadas.mmd`](diagramas/camadas.mmd) |
| Arquitetura | v1 | [`arquitetura.mmd`](diagramas/arquitetura.mmd) |
| Sequência: matricular-se | v1 | [`sequencia-matricula.mmd`](diagramas/sequencia-matricula.mmd) |

---

## 1. Diagrama de Casos de Uso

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

> O caso de uso **Notificar sistema de cobranças** é incluído (`<<include>>`) sempre que o aluno se matricula ou cancela uma matrícula, e também quando a secretaria encerra o período. O **Sistema de Cobranças** é um ator secundário (sistema externo).

---

## 2. Diagrama de Classes

### Versão 1 — modelo inicial (análise)

```mermaid
classDiagram
    direction TB
    class Usuario {
        <<abstract>>
        -String nome
        -String login
        -String senha
        +validarSenha(String senha) boolean
    }
    class Aluno {
        -String matricula
        +matricular(Disciplina d, int opcao) void
        +cancelarMatricula(Disciplina d) void
    }
    class Professor {
        +consultarAlunos(Disciplina d) List~Aluno~
    }
    class Secretaria {
        +gerarCurriculo(String semestre) Curriculo
    }
    class Curso {
        -String nome
        -int creditos
    }
    class Curriculo {
        -String semestre
    }
    class Disciplina {
        -String nome
        -int creditos
        -boolean ativa
        +int MINIMO_ALUNOS$
        +int MAXIMO_ALUNOS$
    }
    class Matricula {
        -int opcao
        -Date data
    }
    class SistemaCobranca {
        <<interface>>
        +notificar(Aluno a, List~Disciplina~ d) void
    }
    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Curso "1" *-- "*" Disciplina
    Secretaria ..> Curriculo : gera
    Curriculo "1" o-- "*" Disciplina
    Professor "1" -- "*" Disciplina : leciona
    Aluno "1" -- "0..6" Matricula
    Matricula "*" --> "1" Disciplina
    Aluno "*" --> "1" Curso
    Aluno ..> SistemaCobranca : notifica
```

### Versão 2 — final (igual ao pacote `model` do código)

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

### O que mudou da versão 1 para a versão 2

| # | Versão 1 | Versão 2 (código) | Motivo |
| --- | --- | --- | --- |
| 1 | Classe `Curriculo` agrupando disciplinas | O currículo é o conjunto de `Disciplina` com o mesmo `semestre` | No MongoDB, uma coleção a mais só para agrupar seria redundante. A consulta por semestre resolve. |
| 2 | Período de matrículas não modelado | Nova classe `PeriodoMatricula` com `estaAberto()` e `encerrar()` | A regra "só pode matricular/cancelar durante o período" precisava de datas e de um estado. |
| 3 | `Matricula.opcao: int` (1ª opção / alternativa) | Enum `TipoMatricula` (`OBRIGATORIA` limite 4, `OPTATIVA` limite 2) | Os limites ficam no próprio tipo e o código fica mais legível. |
| 4 | Matrícula sem situação | Enum `StatusMatricula` (`ATIVA`, `CANCELADA`, `DISCIPLINA_CANCELADA`) | O cancelamento não apaga o histórico, e dá para saber se quem cancelou foi o aluno ou o sistema. |
| 5 | `Disciplina.ativa: boolean` | Enum `StatusDisciplina` (`ABERTA`, `ATIVA`, `CANCELADA`) + `aceitaMatricula()` e `definirSituacaoFinal()` | Existem três estados: durante o período ela está aberta e só no fim vira ativa ou cancelada. |
| 6 | Métodos `matricular()` / `consultarAlunos()` nas classes de usuário | Regras em `MatriculaService`, `DisciplinaService` e `PeriodoMatriculaService` | Arquitetura em camadas do Spring: as entidades guardam dados e regras simples, e os serviços orquestram. |
| 7 | `SistemaCobranca` só como interface | Interface `SistemaCobranca` implementada por `CobrancaService`, que grava `Cobranca` + `ItemCobranca` | O protótipo precisava persistir o que foi enviado para a cobrança. |
| 8 | Disciplina sem valor | `Disciplina.valor` | Necessário para calcular quanto o aluno deve pagar. |
| 9 | Referências por objeto | Referências por id (`cursoId`, `professorId`, `alunoId`...) | Modelo de documentos do MongoDB: cada entidade fica na sua coleção. |
| 10 | Usuários sem identificação de tipo | Enum `Perfil` + `getPerfil()` abstrato | O perfil vai no token JWT e decide o que cada usuário pode acessar. |

### Classes por camada (controller → service → repository)

```mermaid
classDiagram
    direction LR
    class AuthController {
        +login(LoginRequest) LoginResponse
        +eu(Jwt) UsuarioResponse
    }
    class AlunoAreaController {
        +disponiveis(Jwt) List~DisciplinaResponse~
        +minhas(Jwt) List~MatriculaResponse~
        +matricular(Jwt, MatriculaRequest) MatriculaResponse
        +cancelar(Jwt, String id) MatriculaResponse
        +cobrancas(Jwt) List~CobrancaResponse~
    }
    class ProfessorAreaController {
        +minhasDisciplinas(Jwt) List~DisciplinaResponse~
        +alunos(Jwt, String id) List~AlunoMatriculadoResponse~
    }
    class PeriodoMatriculaController {
        +atual() PeriodoResponse
        +criar(PeriodoRequest) PeriodoResponse
        +encerrar(String id) EncerramentoResponse
    }
    class CadastrosSecretaria {
        <<CursoController / DisciplinaController / AlunoController / ProfessorController / CobrancaController>>
        +listar()
        +criar()
        +atualizar()
        +remover()
    }
    class AuthService {
        +login(LoginRequest) LoginResponse
        +eu(UsuarioLogado) UsuarioResponse
    }
    class MatriculaService {
        +disciplinasDisponiveis(String alunoId) List~DisciplinaResponse~
        +matricular(String alunoId, MatriculaRequest) MatriculaResponse
        +cancelar(String alunoId, String matriculaId) MatriculaResponse
    }
    class PeriodoMatriculaService {
        +atual() Optional~PeriodoMatricula~
        +criar(PeriodoRequest) PeriodoResponse
        +encerrar(String id) EncerramentoResponse
    }
    class DisciplinaService {
        +contarInscritos(String disciplinaId) long
        +doProfessor(String professorId) List~DisciplinaResponse~
        +alunosMatriculados(String disciplinaId) List~AlunoMatriculadoResponse~
    }
    class SistemaCobranca {
        <<interface>>
        +notificarMatriculas(String alunoId, String semestre) void
        +fecharSemestre(String semestre) int
    }
    class TokenService {
        +gerar(Usuario) String
    }
    class Repositorios {
        <<MongoRepository>>
        AlunoRepository
        ProfessorRepository
        SecretariaRepository
        CursoRepository
        DisciplinaRepository
        PeriodoMatriculaRepository
        MatriculaRepository
        CobrancaRepository
    }
    AuthController --> AuthService
    AlunoAreaController --> MatriculaService
    AlunoAreaController --> SistemaCobranca
    ProfessorAreaController --> DisciplinaService
    PeriodoMatriculaController --> PeriodoMatriculaService
    CadastrosSecretaria --> DisciplinaService
    AuthService --> TokenService
    MatriculaService --> PeriodoMatriculaService
    MatriculaService --> DisciplinaService
    MatriculaService --> SistemaCobranca
    PeriodoMatriculaService --> DisciplinaService
    PeriodoMatriculaService --> SistemaCobranca
    AuthService --> Repositorios
    MatriculaService --> Repositorios
    DisciplinaService --> Repositorios
    SistemaCobranca --> Repositorios
```

---

## 3. Diagrama de Arquitetura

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

---

## 4. Diagrama de Sequência — Matricular-se em disciplina

```mermaid
sequenceDiagram
    autonumber
    actor A as Aluno
    participant F as React (Matricula.jsx)
    participant S as Spring Security
    participant C as AlunoAreaController
    participant M as MatriculaService
    participant P as PeriodoMatriculaService
    participant D as DisciplinaService
    participant CB as SistemaCobranca
    participant DB as MongoDB Atlas
    A->>F: clica em "+ Obrigatória"
    F->>S: POST /api/aluno/matriculas {disciplinaId, tipo}
    S->>S: valida token JWT e perfil ALUNO
    S->>C: matricular(jwt, dados)
    C->>M: matricular(alunoId, dados)
    M->>P: atual()
    P->>DB: busca período
    M->>M: período aberto? disciplina do curso e do semestre? já matriculado?
    M->>DB: conta matrículas ativas do mesmo tipo
    alt 4 obrigatórias ou 2 optativas
        M-->>F: 409 "Limite ... atingido"
    end
    M->>D: contarInscritos(disciplina)
    alt 60 alunos ou disciplina não está aberta
        M-->>F: 409 "matrículas encerradas"
    end
    M->>DB: salva Matricula (ATIVA)
    M->>CB: notificarMatriculas(alunoId, semestre)
    CB->>DB: atualiza Cobranca (itens e valor total)
    M-->>C: MatriculaResponse
    C-->>F: 201 Created
    F-->>A: "Matrícula confirmada"
```
