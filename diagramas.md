# Documento de Arquitetura e Especificação UML — Minha Farma
**Versão:** 2.2 (Alinhada ao Código Kotlin Atual)  
**Data:** 27/11/2026  
**Status:** Alinhado à Implementação Atual  

---

## Sumário

1. [Visão Geral e Decisões de Arquitetura (ADRs e Decisões Técnicas)](#1-visão-geral-e-decisões-de-arquitetura-adrs-e-decisões-técnicas)
2. [Tabela De-Para: Transição da Versão 1.0 (Legada) para a Versão 2.2 (Alinhada ao Código)](#2-tabela-de-para-transição-da-versão-10-legada-para-a-versão-22-alinhada-ao-código)
3. [Transcrição dos Diagramas UML para Mermaid](#3-transcrição-dos-diagramas-uml-para-mermaid)
   - 3.1 [Diagrama de Casos de Uso (UC)](#31-diagrama-de-casos-de-uso)
   - 3.2 [Diagramas de Classes Estruturais (DC)](#32-diagramas-de-classes-estruturais)
     - [DC - Entidade](#dc---entidade)
     - [DC - Especificação (Arquitetura BCE + DAOs)](#dc---especificação)
   - 3.3 [Diagramas de Máquina de Estados (DE)](#33-diagramas-de-máquina-de-estados)
     - [DE - DOSE](#de---dose)
     - [DE - LEMBRETE](#de---lembrete)
     - [DE - REMÉDIO](#de---remédio)
   - 3.4 [Diagramas de Sequência (SD01 a SD11)](#34-diagramas-de-sequência)
     - [SD01 - Cadastrar Remédio](#sd01---cadastrar-remédio)
     - [SD02 - Alterar Remédio](#sd02---alterar-remédio)
     - [SD03 - Tomar Dose](#sd03---tomar-dose)
     - [SD04 - Adiar Dose](#sd04---adiar-dose)
     - [SD05 - Gerenciar Remédio](#sd05---gerenciar-remédio)
     - [SD06 - Deletar Remédio](#sd06---deletar-remédio)
     - [SD07 - Cadastrar Lembrete](#sd07---cadastrar-lembrete)
     - [SD08 - Alterar Lembrete](#sd08---alterar-lembrete)
     - [SD09 - Gerenciar Lembrete](#sd09---gerenciar-lembrete)
     - [SD10 - Apagar Lembrete](#sd10---apagar-lembrete)
     - [SD11 - Receber Mensagem/Notificação](#sd11---receber-mensagemnotificação)
   - 3.5 [Diagramas de Classes de Projeto / BCE (VCP01 a VCP11)](#35-diagramas-de-classes-de-projeto--bce-vcp01-a-vcp11)
4. [Especificação do Modelo Relacional (SQLite / Room v4)](#4-especificação-do-modelo-relacional-sqlite--room-v4)
5. [Regras de Negócio Consolidadas (`RN01` a `RN09`)](#5-regras-de-negócio-consolidadas-rn01-a-rn09)

---

# 1. Visão Geral e Decisões de Arquitetura (ADRs e Decisões Técnicas)

Este documento consolida a arquitetura técnica do aplicativo Android **Minha Farma**, alinhada diretamente à implementação atual em Kotlin/Jetpack Compose/Room e à documentação da Wiki do projeto.

### 1.1 Decisões Arquiteturais Macro (alinhadas à Wiki — `ADR-01` a `ADR-05`)

* **ADR-01 (B1 — Padrão Arquitetural BCE):** Separação em *Boundary* (`ui/` e `service/AvisoNotificacao.kt`), *Control* (`control/`) e *Entity* (`model/`) para manter rastreabilidade direta com os diagramas UML e isolar regras de negócio da UI Compose.
* **ADR-02 (B2 — Persistência Local Offline com Room/SQLite):** Uso da **Room Persistence Library** sobre SQLite (`farmacia_local.db`, versão 4) para operação 100% offline, integridade referencial nativa (`CASCADE` / `SET_NULL`) e consultas tipadas em tempo de compilação.
* **ADR-03 (B4 — Ausência de Autenticação Remota):** Aplicativo voltado ao uso doméstico individual/cuidador no próprio dispositivo, sem tela de login ou servidor em nuvem, priorizando agilidade e privacidade local.
* **ADR-04 (B6 — Interface Declarativa com Jetpack Compose Material 3):** UI reativa ao estado dos controladores BCE com `NavigationBar` inferior (Doses, Remédios, Lembretes) e ocultação automática durante formulários, sem layouts XML.
* **ADR-05 (C1/C2 — Agendamento Offline e Desacoplamento de Notificações):** Uso de `AlarmManager.setAndAllowWhileIdle()` com `NotificacaoReceiver` (`BroadcastReceiver`) e `PendingIntent` para disparar alertas sem internet e permitir ações rápidas (**Tomar** / **Adiar 15m**) diretamente na notificação, além de `ReceptorInicializacao` (`BOOT_COMPLETED`) para restaurar os alarmes após reinicialização do dispositivo.

### 1.2 Decisões Técnicas de Implementação e Modelagem (`DT-01` a `DT-08`)

As decisões abaixo detalham escolhas específicas de modelagem e código que refinam as `ADR-01` a `ADR-05`:

* **DT-01 (BCE + DAOs com Entidades Active Record — refina `ADR-01` e `ADR-02`):** Separação de responsabilidades entre Fronteiras (`ui/`), Controladores (`control/`), Entidades (`model/`), Interfaces de Acesso a Dados (`data/` / Room `@Dao`) e Serviços (`service/`). As entidades (`Remedio`, `Lembrete`, `Dose`) são `@Entity` do Room e mantêm métodos de persistência (*Active Record*) que delegam para `FarmaciaDatabase.instance()` / `FarmaciaDatabase.dao()`, enquanto os controladores também consultam os DAOs diretamente quando necessário.
* **DT-02 (Integridade Referencial e Preservação de Histórico — Opção B — refina `ADR-02`):** Ao excluir um medicamento (`ControleRemedio.executarDelecao`), `remedio.deletar()` aciona o `ON DELETE CASCADE` do Room para remover os lembretes vinculados e `ON DELETE SET_NULL` em `doses.remedioId`, preservando os registros de doses com `remedioNomeSnapshot` e `descricaoDoseSnapshot`.
* **DT-03 (Vínculo de Doses ao Remédio — refina `ADR-02`):** A entidade `Dose` possui chave estrangeira opcional `remedioId: Int?` (`ON DELETE SET_NULL`), sem chave estrangeira `lembreteId`. O `ControleLembrete` localiza a dose pendente correspondente por `remedioId` e `horario` (`buscarDosePendenteDoLembrete`).
* **DT-04 (Tipagem Persistida no Room e Fracionamento — refina `ADR-02`):** O banco Room (`farmacia_local.db`, versão 4) não utiliza `TypeConverter` customizado: `Remedio.validade` é persistido como `Int` (`AAAAMMDD`), `Lembrete.horario` como `String` (`"HH:mm"`), e `Lembrete.dataInicio`, `Lembrete.dataFim`, `Dose.dataHoraPrevista` e `Dose.dataHoraTomada` como `String` (ISO-8601). Dosagens e estoques usam `Double`. Para sólidos (`ehLiquido == false`), o consumo por dose é `1.0` unidade; para líquidos (`ehLiquido == true`), o consumo em `ml` é calculado via `calcularVolumeLiquidoMl()` (`dosagem / concentracaoMgMl`).
* **DT-05 (Estados da Dose em String — refina `ADR-02`):** A entidade `Dose` representa seu ciclo de vida por meio do campo `status: String` com os valores `"PENDENTE"`, `"ADIADA"` e `"TOMADA"`.
* **DT-06 (Diferenciação de Alarmes por `requestCode` — refina `ADR-05`):** O `ServicoNotificacao` agenda e cancela alarmes no `AlarmManager` via `agendarNovoAlarme(idDose, novaDataHora, idLembrete)` e `cancelarAlarmeAtual(idDose, idLembrete)`, diferenciando o `PendingIntent` pelo `requestCode` (`idDose` quando `idDose > 0`, ou `100000 + idLembrete` caso contrário).
* **DT-07 (Agendamento Unitário da Próxima Dose e Restauração no Boot — refina `ADR-05`):** Ao cadastrar, alterar ou reativar um lembrete ativo, o `ControleLembrete` cria uma dose pendente para a próxima ocorrência (`criarDosePendenteParaLembrete`) e agenda o alarme. Ao confirmar a tomada de uma dose (`ControleDose.processarTomadaDose`), se `remedio.frequenciaHoras > 0`, uma nova dose `"PENDENTE"` é criada para `now + frequenciaHoras` e seu alarme é agendado. A verificação diária de alertas (`verificarAlertasDiarios`) ocorre na abertura do app (`TelaPrincipal`) ou quando um alarme dispara sem dose/lembrete específico (`NotificacaoReceiver`). Após reinicialização do Android (`BOOT_COMPLETED`), o `ReceptorInicializacao` aciona `ControleInicializacao.restaurarAlarmes()` para reagendar doses pendentes/adiadas e lembretes ativos no `AlarmManager`.
* **DT-08 (Condições Dinâmicas e Ortogonais de Estoque e Validade — refina `ADR-01`):** `Estoque Baixo` (`usoContinuo && qtdEstoque > 0.0 && qtdEstoque <= estoqueMin`), `Estoque Zerado` (`qtdEstoque <= 0.0`) e `Validade Próxima` (`diasRestantes <= diasAlertaValidade`) são avaliados dinamicamente de forma independente na entidade `Remedio`.

---

# 2. Tabela De-Para: Transição da Versão 1.0 (Legada) para a Versão 2.2 (Alinhada ao Código)

| Elemento / Diagrama | Versão 1.0 (Diagramas Originais) | Versão 2.2 (Alinhada ao Código Atual) | Motivo / Estado no Código |
| :--- | :--- | :--- | :--- |
| **`UC` (Setas `<<extend>>`)** | Apontavam de `Gerenciar` para `Cadastrar`, `Alterar`, `Deletar` | Apontam das extensões (`Cadastrar`, etc.) para o caso de uso base (`Gerenciar`) | Adequação à norma ISO/IEC 19505 (UML 2.5) |
| **`UC` (Nomes de Casos de Uso)** | Plural: `UC07 - CADASTRAR LEMBRETES`, etc. | Singular: `UC07 - CADASTRAR LEMBRETE`, etc.; `UC11` padronizado | Padronização entre todos os diagramas e sumário (equivalentes aos `UC07`/`UC08`/`UC10` da Wiki) |
| **`E - DOSE` (Atributos e FKs)** | `status: String`, sem FKs explícitas | `status: String` (`"PENDENTE"`, `"ADIADA"`, `"TOMADA"`), `remedioId: Int?` (`SET_NULL`) | Implementado em `Dose.kt` |
| **`E - REMÉDIO` e `E - LEMBRETE`** | Tipos primitivos (`int`, `time`, `DateTime` String) | `Remedio.validade: Int` (`AAAAMMDD`), `Double` para dosagem/estoque; `Lembrete` com `String` para datas/horário e `qtdDias: Int` obrigatório | Implementado em `Remedio.kt` e `Lembrete.kt` sem `TypeConverter` |
| **Entidades (Persistência)** | Métodos `cadastrar()`, `deletar()` embutidos (*Active Record*) | Entidades `@Entity` Room com métodos *Active Record* delegando para `FarmaciaDatabase` + DAOs para consultas | Implementado em `model/` e `data/` |
| **Alarmes e Notificações** | Sem diferenciação de `PendingIntent` | `ServicoNotificacao` diferencia `requestCode` (`idDose` vs `100000 + idLembrete`); `NotificacaoReceiver` recebe disparos e ações rápidas | Implementado em `service/` |
| **`DE - DOSE` e `DE - REMÉDIO`** | Sem adiamento consecutivo no `DE - DOSE`; estados bloqueantes no `DE - REMÉDIO` | Autotransição `Adiada -> Adiada` (`< 3`) e regiões ortogonais em `DE - REMÉDIO` | Fidelidade às regras `RN05`, `RN06` e `DT-08` |

---

# 3. Transcrição dos Diagramas UML para Mermaid

### 3.1 Diagrama de Casos de Uso

#### `UC - Diagrama de Casos de Uso`
Reflete o padrão oficial da UML 2.5: os casos de uso de extensão estendem o caso de uso base (*Hub* de Gerenciamento). O usuário acessa a listagem e, a partir dela, pode disparar extensões opcionais.

```mermaid
flowchart LR
    user["fa:fa-user USUÁRIO"]

    subgraph ModuloLembretes["Módulo Lembretes"]
        UC09(["UC09 - GERENCIAR LEMBRETE"])
        UC07(["UC07 - CADASTRAR LEMBRETE"])
        UC08(["UC08 - ALTERAR LEMBRETE"])
        UC10(["UC10 - APAGAR LEMBRETE"])
    end

    subgraph ModuloDoses["Módulo Doses"]
        UC03(["UC03 - TOMAR DOSE"])
        UC04(["UC04 - ADIAR DOSE"])
    end

    subgraph ModuloNotificacoes["Módulo Notificações"]
        UC11(["UC11 - RECEBER MENSAGEM/NOTIFICAÇÃO"])
    end

    subgraph ModuloRemedios["Módulo Remédios"]
        UC05(["UC05 - GERENCIAR REMÉDIO"])
        UC01(["UC01 - CADASTRAR REMÉDIO"])
        UC02(["UC02 - ALTERAR REMÉDIO"])
        UC06(["UC06 - DELETAR REMÉDIO"])
    end

    user --- UC09
    user --- UC03
    user --- UC04
    user --- UC11
    user --- UC05

    UC07 -.->|"<<extend>>"| UC09
    UC08 -.->|"<<extend>>"| UC09
    UC10 -.->|"<<extend>>"| UC09

    UC01 -.->|"<<extend>>"| UC05
    UC02 -.->|"<<extend>>"| UC05
    UC06 -.->|"<<extend>>"| UC05
```

---

### 3.2 Diagramas de Classes Estruturais

#### `DC - Entidade`
Modelo de domínio implementado em `com.farmacia.app.model` com anotações `@Entity` do Room e métodos *Active Record* conectados ao `FarmaciaDatabase`.

```mermaid
classDiagram
    direction LR

    class `E - REMÉDIO` {
        <<entity>>
        -Int id
        -String nome
        -String lote
        -Double dosagem
        -Int frequenciaHoras
        -Double qtdEstoque
        -Double estoqueMin
        -Int validade
        -Int diasAlertaValidade
        -Boolean usoContinuo
        -Boolean ehLiquido
        -Double concentracaoMgMl
        +gerenciar(id: Int)$ Remedio?
        +cadastrar() Boolean
        +alterar() Boolean
        +deletar() Boolean
        +reduzirEstoque(quantidadeDose: Double) Boolean
        +estoqueBaixo() Boolean
        +estoqueZerado() Boolean
        +validadeProxima(dataAtual: LocalDateTime) Boolean
        +calcularVolumeLiquidoMl() Double?
    }

    class `E - LEMBRETE` {
        <<entity>>
        -Int id
        -Int remedioId
        -String horario
        -String mensagem
        -Boolean status
        -String dataInicio
        -String dataFim
        -Int qtdDias
        -String tipo
        +consultar(idLembrete: Int)$ Lembrete?
        +consultarPorRemedio(idRemedio: Int)$ List~Lembrete~
        +cadastrarComId(lembrete: Lembrete) Int
        +cadastrar(lembrete: Lembrete) Boolean
        +alterar(lembrete: Lembrete) Boolean
        +apagar(id: Int) Boolean
        +alterarStatus(novoStatus: Boolean) Boolean
    }

    class `E - DOSE` {
        <<entity>>
        -Int id
        -Int? remedioId
        -String remedioNomeSnapshot
        -String descricaoDoseSnapshot
        -String dataHoraPrevista
        -String? dataHoraTomada
        -String status
        -Int qtdAdiamentos
        +registrarComId() Int
        +registrar() Boolean
        +alterar() Boolean
        +deletar() Boolean
        +atualizarDataHora(novaDataHora: LocalDateTime) Unit
        +alterarStatus(novoStatus: String) Unit
    }

    `E - REMÉDIO` "1" -- "0..*" `E - LEMBRETE` : possui (CASCADE)
    `E - REMÉDIO` "0..1" -- "0..*" `E - DOSE` : prescreve (SET_NULL)
```

---

#### `DC - Especificação`
Arquitetura completa dos pacotes `data/`, `control/` e `service/` implementados no projeto.

```mermaid
classDiagram
    direction TB

    class `RemedioDao` {
        <<interface>>
        +listarTodos() List~Remedio~
        +buscarPorId(id: Int) Remedio?
        +contarPorNome(nome: String, idIgnorar: Int) Int
        +inserir(remedio: Remedio) Long
        +atualizar(remedio: Remedio) Int
        +deletar(remedio: Remedio) Int
    }

    class `LembreteDao` {
        <<interface>>
        +listarTodos() List~Lembrete~
        +buscarPorId(id: Int) Lembrete?
        +listarPorRemedio(idRemedio: Int) List~Lembrete~
        +listarAtivos() List~Lembrete~
        +inserir(lembrete: Lembrete) Long
        +atualizar(lembrete: Lembrete) Int
        +deletarPorId(id: Int) Int
        +atualizarStatus(id: Int, status: Boolean) Int
    }

    class `DoseDao` {
        <<interface>>
        +listarTodas() List~Dose~
        +buscarPorId(id: Int) Dose?
        +contarPendentesPorRemedio(remedioId: Int) Int
        +listarPendentesPorRemedio(remedioId: Int) List~Dose~
        +listarPendentesEAdiada() List~Dose~
        +inserir(dose: Dose) Long
        +atualizar(dose: Dose) Int
        +deletarPorId(id: Int) Int
    }

    class `C - REMÉDIO` {
        <<control>>
        +carregarRemedios() List~Remedio~
        +irParaCadastro() Unit
        +irParaAlteracao(id: Int) Unit
        +irParaDelecao(id: Int) Unit
        +executarDelecao(id: Int) Boolean
        +notificarSucesso(mensagem: String) Unit
        +buscarRemedio(id: Int) Remedio?
        +validarDados(remedio: Remedio) Boolean
        +cadastrarRemedio(remedio: Remedio) Boolean
        +alterarRemedio(remedio: Remedio) Boolean
    }

    class `C - LEMBRETE` {
        <<control>>
        +carregarDados() Unit
        +listarLembretesPorRemedio(idRemedio: Int) List~Lembrete~
        +listarTodosLembretes() Unit
        +irParaCadastro() Unit
        +irParaAlteracao(id: Int) Unit
        +irParaDelecao(id: Int) Unit
        +prepararDelecaoEmLote(ids: List~Int~) Unit
        +cancelarExclusao() Unit
        +apagarLembrete(idLembrete: Int) Boolean
        +confirmarExclusaoSelecionados() Boolean
        +buscarLembrete(id: Int) Lembrete?
        +atualizarStatusNotificacao(idLembrete: Int, status: Boolean) Boolean
        +validarDados(lembrete: Lembrete) Boolean
        +cadastrarLembrete(lembrete: Lembrete) Boolean
        +alterarLembrete(lembrete: Lembrete) Boolean
    }

    class `C - DOSE` {
        <<control>>
        +carregarDados() Unit
        +agendarDoseParaRemedio(remedio: Remedio, minutosAPartirDeAgora: Long) Unit
        +processarTomadaDose(idDose: Int) Boolean
        +calcularNovoHorario(dataHoraOriginal: LocalDateTime, minutos: Int) LocalDateTime
        +adiarDose(idDose: Int, minutos: Int) Boolean
        +alterarDose(idDose: Int, ...) Boolean
        +excluirDose(idDose: Int) Boolean
    }

    class `C - NOTIFICAÇÃO` {
        <<control>>
        +verificarAlertasDiarios(dispararNoSistema: Boolean) Unit
        +buscarDadosMensagem(idLembrete: Int, idDose: Int) DadosNotificacao?
        +dispararNotificacaoTeste() Unit
        +encaminharParaAcao(tipoEvento: String, idDose: Int, idRemedio: Int) Unit
    }

    class `C - INICIALIZAÇÃO` {
        <<control>>
        +restaurarAlarmes() Unit
    }

    class `A - SERVIÇO_NOTIFICAÇÃO` {
        +agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime, idLembrete: Int) Unit
        +cancelarAlarmeAtual(idDose: Int, idLembrete: Int) Unit
    }

    class `NotificacaoReceiver` {
        <<BroadcastReceiver>>
        +onReceive(context: Context, intent: Intent) Unit
    }

    class `ReceptorInicializacao` {
        <<BroadcastReceiver>>
        +onReceive(context: Context, intent: Intent) Unit
    }

    `C - REMÉDIO` --> `RemedioDao`
    `C - LEMBRETE` --> `LembreteDao`
    `C - LEMBRETE` --> `DoseDao`
    `C - LEMBRETE` --> `RemedioDao`
    `C - LEMBRETE` --> `A - SERVIÇO_NOTIFICAÇÃO`
    `C - DOSE` --> `DoseDao`
    `C - DOSE` --> `RemedioDao`
    `C - DOSE` --> `A - SERVIÇO_NOTIFICAÇÃO`
    `C - NOTIFICAÇÃO` --> `RemedioDao`
    `C - NOTIFICAÇÃO` --> `DoseDao`
    `C - NOTIFICAÇÃO` --> `LembreteDao`
    `C - INICIALIZAÇÃO` --> `DoseDao`
    `C - INICIALIZAÇÃO` --> `LembreteDao`
    `C - INICIALIZAÇÃO` --> `A - SERVIÇO_NOTIFICAÇÃO`
    `NotificacaoReceiver` --> `C - NOTIFICAÇÃO`
    `NotificacaoReceiver` --> `C - DOSE`
    `ReceptorInicializacao` --> `C - INICIALIZAÇÃO`
```

---

### 3.3 Diagramas de Máquina de Estados

#### `DE - DOSE`
Ciclo de vida com os 3 estados (`"PENDENTE"`, `"ADIADA"`, `"TOMADA"`) e suporte a até 3 adiamentos consecutivos (`Adiada --> Adiada`).

```mermaid
stateDiagram-v2
    [*] --> Pendente: Lembrete cria dose / agendamento manual / próxima dose após tomada

    Pendente --> Pendente: [se hora == agora] / emitir alarme
    Pendente --> Adiada: adiarDose(minutos) [se qtdAdiamentos < 3]
    Pendente --> Tomada: processarTomadaDose() / dar baixa estoque

    Adiada --> Adiada: adiarDose(minutos) [se qtdAdiamentos < 3] / recalcular horário
    Adiada --> Tomada: processarTomadaDose() / dar baixa estoque

    Tomada --> [*]: Registrada no histórico médico
```

---

#### `DE - LEMBRETE`
Controla o estado ativo ou pausado do lembrete, refletindo o comportamento real de `ControleLembrete`.

```mermaid
stateDiagram-v2
    state "Excluído" as Excluido

    [*] --> Ativo: cadastrarLembrete() [status == true] / cria dose pendente e agenda alarme
    [*] --> Pausado: cadastrarLembrete() [status == false]

    Ativo --> Pausado: atualizarStatusNotificacao(false) / cancela alarme atual
    Pausado --> Ativo: atualizarStatusNotificacao(true) / atualiza ou cria dose pendente e agenda alarme

    Ativo --> Excluido: apagarLembrete() / cancela alarme e remove lembrete
    Pausado --> Excluido: apagarLembrete() / remove lembrete

    Excluido --> [*]: Lembrete removido (doses preservadas)
```

---

#### `DE - REMÉDIO`
Utiliza regiões ortogonais para permitir que `Estoque Baixo` e `Validade Próxima` sejam avaliados de forma independente e simultânea, permitindo saída tanto pela reposição quanto pela desativação de `usoContinuo`.

```mermaid
stateDiagram-v2
    [*] --> Ativo: cadastrarRemedio()

    state Ativo {
        [*] --> EstoqueRegular
        EstoqueRegular --> EstoqueBaixo: [qtdEstoque > 0 && qtdEstoque <= estoqueMin && usoContinuo]
        EstoqueBaixo --> EstoqueRegular: alterarRemedio() / tomarDose() [qtdEstoque > estoqueMin || !usoContinuo]
        --
        [*] --> ValidadeRegular
        ValidadeRegular --> ValidadeProxima: [diasRestantes <= diasAlertaValidade]
        ValidadeProxima --> ValidadeRegular: alterarRemedio() [diasRestantes > diasAlertaValidade]
    }

    Ativo --> Deletado: executarDelecao()
    Deletado --> [*]: Lembretes removidos (CASCADE) e histórico de doses preservado (SET_NULL)
```

---

### 3.4 Diagramas de Sequência

#### `SD01 - CADASTRAR REMÉDIO`
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraRemedios
    participant C as : ControleRemedio
    participant E as : Remedio
    participant DAO as : RemedioDao

    U->>F: clica em "+" (novo remédio)
    activate F
    F->>C: irParaCadastro()
    activate C
    C-->>F: exibindoFormulario = true
    deactivate C
    deactivate F

    U->>F: preenche e confirma cadastro(remedio)
    activate F
    F->>C: cadastrarRemedio(remedio)
    activate C
    C->>C: obterErroValidacao(remedio)

    alt [dados válidos (erro == null)]
        C->>DAO: contarPorNome(remedio.nome, 0)
        activate DAO
        DAO-->>C: duplicados: Int
        deactivate DAO

        alt [duplicados == 0]
            C->>E: cadastrar()
            activate E
            E->>DAO: inserir(remedio)
            DAO-->>E: id: Long
            E-->>C: true
            deactivate E
            C->>C: notificarSucesso(...) e carregarRemedios()
            C-->>F: mensagemAtual = "Remédio '...' cadastrado com sucesso!"
        else [nome duplicado]
            C-->>F: mensagemAtual = "Já existe um remédio cadastrado..."
        end
    else [dados inválidos]
        C-->>F: mensagemAtual = erro
    end
    deactivate C
    deactivate F
```

---

#### `SD02 - ALTERAR REMÉDIO`
*(Inclui a validação de unicidade de nome via `contarPorNome` conforme `RN03`)*
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraRemedios
    participant C as : ControleRemedio
    participant E as : Remedio
    participant DAO as : RemedioDao

    U->>F: clica em editar remédio(id)
    activate F
    F->>C: irParaAlteracao(id)
    activate C
    C->>E: gerenciar(id)
    E->>DAO: buscarPorId(id)
    DAO-->>E: remedio: Remedio?
    E-->>C: remedio: Remedio?
    C-->>F: remedioEmEdicao = remedio
    deactivate C
    deactivate F

    U->>F: confirma alteração(remedioModificado)
    activate F
    F->>C: alterarRemedio(remedioModificado)
    activate C
    C->>C: obterErroValidacao(remedioModificado)

    alt [dados válidos (erro == null)]
        C->>DAO: contarPorNome(remedioModificado.nome, remedioModificado.id)
        DAO-->>C: duplicados: Int

        alt [duplicados == 0]
            C->>E: alterar()
            E->>DAO: atualizar(remedioModificado)
            DAO-->>E: linhas: Int
            E-->>C: true
            C->>C: notificarSucesso(...) e carregarRemedios()
            C-->>F: mensagemAtual = "Remédio '...' atualizado com sucesso!"
        else [nome duplicado]
            C-->>F: mensagemAtual = "Já existe outro remédio cadastrado..."
        end
    else [dados inválidos]
        C-->>F: mensagemAtual = erro
    end
    deactivate C
    deactivate F
```

---

#### `SD03 - TOMAR DOSE`
*(Reflete `ControleDose.processarTomadaDose`: baixa de `1.0` para sólidos ou `calcularVolumeLiquidoMl()` para líquidos; preserva registro histórico mesmo se `remedio == null`; agenda próxima dose se `frequenciaHoras > 0`)*
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraDoses
    participant C as : ControleDose
    participant D_DAO as : DoseDao
    participant E_D as : Dose
    participant E_R as : Remedio
    participant A as : ServicoNotificacao

    U->>F: confirmarDose(idDose: Int)
    activate F
    F->>C: processarTomadaDose(idDose)
    activate C
    C->>D_DAO: buscarPorId(idDose)
    D_DAO-->>C: dose: Dose?
    C->>E_R: gerenciar(dose.remedioId)
    E_R-->>C: remedio: Remedio?

    alt [remedio == null]
        C->>E_D: alterarStatus("TOMADA")
        C->>A: cancelarAlarmeAtual(idDose)
        C->>C: carregarDados()
        C-->>F: mensagemAtual = "Dose registrada no histórico."
    else [remedio != null]
        Note over C: quantidadeAbater = remedio.calcularVolumeLiquidoMl() ?: 1.0

        alt [remedio.estoqueZerado() || remedio.qtdEstoque < quantidadeAbater]
            C-->>F: remedioSemEstoqueId = remedio.id (exibe diálogo)
        else [estoque suficiente]
            C->>E_R: reduzirEstoque(quantidadeAbater)
            C->>E_D: alterarStatus("TOMADA")
            C->>A: cancelarAlarmeAtual(idDose)

            opt [remedio.frequenciaHoras > 0]
                C->>E_D: registrarComId() (próxima dose "PENDENTE")
                C->>A: agendarNovoAlarme(idProximaDose, proximaData)
            end

            C->>C: carregarDados()
            C-->>F: mensagemAtual = confirmação (ou alerta estoque baixo)
        end
    end
    deactivate C
    deactivate F
```

---

#### `SD04 - ADIAR DOSE`
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraOpcoesAdiar
    participant C as : ControleDose
    participant D_DAO as : DoseDao
    participant E_D as : Dose
    participant A as : ServicoNotificacao

    U->>F: selecionarTempo(minutos: Int)
    U->>F: confirmarAdiamento()
    activate F
    F->>C: adiarDose(idDose: Int, minutos: Int)
    activate C
    C->>D_DAO: buscarPorId(idDose)
    D_DAO-->>C: dose: Dose?

    alt [dose == null || dose.qtdAdiamentos >= 3]
        C-->>F: mensagemAtual = "Limite de 3 adiamentos atingido. Por favor, tome a dose."
    else [qtdAdiamentos < 3]
        C->>C: calcularNovoHorario(dataOriginal, minutos)
        C->>A: cancelarAlarmeAtual(idDose)
        C->>A: agendarNovoAlarme(idDose, novaDataHora)
        Note over C: dose.qtdAdiamentos += 1
        C->>E_D: atualizarDataHora(novaDataHora)
        C->>E_D: alterarStatus("ADIADA")
        C->>C: carregarDados()
        C-->>F: mensagemAtual = "Dose adiada em X min (Y/3 adiamentos)."
    end
    deactivate C
    deactivate F
```

---

#### `SD05 - GERENCIAR REMÉDIO`
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraRemedios
    participant C as : ControleRemedio
    participant DAO as : RemedioDao

    U->>F: abre aba Remédios
    activate F
    F->>C: carregarRemedios()
    activate C
    C->>DAO: listarTodos()
    DAO-->>C: listaRemedios: List<Remedio>
    C-->>F: atualiza listaRemedios
    deactivate C
    deactivate F
```

---

#### `SD06 - DELETAR REMÉDIO`
*(Confirmação exibida na fronteira `FronteiraRemedios`; exclusão executada por `ControleRemedio.executarDelecao` via `remedio.deletar()`, acionando `CASCADE` em lembretes e `SET_NULL` em doses)*
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraRemedios
    participant C as : ControleRemedio
    participant E as : Remedio
    participant R_DAO as : RemedioDao

    U->>F: solicita exclusão(remedio)
    activate F
    F-->>U: exibe AlertDialog de confirmação

    U->>F: confirma exclusão
    F->>C: irParaDelecao(id) -> executarDelecao(id)
    activate C
    C->>E: gerenciar(id)
    E->>R_DAO: buscarPorId(id)
    R_DAO-->>C: remedio: Remedio?

    C->>E: deletar()
    E->>R_DAO: deletar(remedio)
    Note over R_DAO: SQLite CASCADE remove Lembretes.<br/>Doses preservam snapshot com remedioId = null (SET_NULL).
    R_DAO-->>C: linhasAfetadas: Int
    C->>C: carregarRemedios()
    C-->>F: mensagemAtual = "Remédio '...' e lembretes associados removidos."
    deactivate C
    deactivate F
```

---

#### `SD07 - CADASTRAR LEMBRETE`
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraLembretes
    participant C as : ControleLembrete
    participant E_L as : Lembrete
    participant E_D as : Dose
    participant A as : ServicoNotificacao

    U->>F: clica em "+" (novo lembrete)
    activate F
    F->>C: irParaCadastro()
    C-->>F: exibindoFormulario = true
    deactivate F

    U->>F: solicita cadastro(lembrete)
    activate F
    F->>C: cadastrarLembrete(lembrete)
    activate C
    C->>C: obterErroValidacao(lembrete)

    alt [dados válidos]
        C->>E_L: cadastrarComId(lembrete)
        E_L-->>C: idLembreteGerado: Int

        opt [lembrete.status == true]
            C->>C: criarDosePendenteParaLembrete(lembreteComId, proximaDataHora)
            C->>E_D: registrarComId()
            E_D-->>C: idDoseGerada: Int
            C->>A: agendarNovoAlarme(idDoseGerada, proximaDataHora, idLembreteGerado)
        end

        C->>C: carregarDados()
        C-->>F: mensagemAtual = "Lembrete cadastrado para às HH:mm!"
    else [dados inválidos]
        C-->>F: mensagemAtual = erro
    end
    deactivate C
    deactivate F
```

---

#### `SD08 - ALTERAR LEMBRETE`
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraLembretes
    participant C as : ControleLembrete
    participant E_L as : Lembrete
    participant E_D as : Dose
    participant A as : ServicoNotificacao

    U->>F: solicita alteração(id)
    activate F
    F->>C: irParaAlteracao(id)
    C->>E_L: consultar(id)
    E_L-->>C: lembrete: Lembrete?
    C-->>F: lembreteEmEdicao = lembrete
    deactivate F

    U->>F: confirma alteração(lembreteAtualizado)
    activate F
    F->>C: alterarLembrete(lembreteAtualizado)
    activate C
    C->>C: obterErroValidacao(lembreteAtualizado)

    alt [dados válidos]
        C->>C: buscarDosePendenteDoLembrete(lembreteAnterior)
        C->>E_L: alterar(lembreteAtualizado)
        C->>A: cancelarAlarmeAtual(doseVinculada?.id ?: 0, lembrete.id)

        opt [lembreteAtualizado.status == true]
            alt [doseVinculada != null]
                C->>E_D: atualizarDataHora(novaDataHora)
            else [doseVinculada == null]
                C->>C: criarDosePendenteParaLembrete(lembreteAtualizado, novaDataHora)
                C->>E_D: registrarComId()
            end
            C->>A: agendarNovoAlarme(idDoseAgendar, novaDataHora, lembrete.id)
        end

        C->>C: carregarDados()
        C-->>F: mensagemAtual = "Lembrete atualizado com sucesso!"
    else [dados inválidos]
        C-->>F: mensagemAtual = erro
    end
    deactivate C
    deactivate F
```

---

#### `SD09 - GERENCIAR LEMBRETE`
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraLembretes
    participant C as : ControleLembrete
    participant L_DAO as : LembreteDao
    participant E_L as : Lembrete
    participant E_D as : Dose
    participant A as : ServicoNotificacao

    U->>F: seleciona filtro de remédio(idRemedio)
    activate F
    F->>C: listarLembretesPorRemedio(idRemedio)
    C->>L_DAO: listarPorRemedio(idRemedio)
    L_DAO-->>C: lista: List<Lembrete>
    C-->>F: atualiza listaLembretes
    deactivate F

    opt [Alternar status de notificação (Ativar / Pausar)]
        U->>F: alternarStatusNotificacao(idLembrete, novoStatus)
        activate F
        F->>C: atualizarStatusNotificacao(idLembrete, novoStatus)
        activate C
        C->>C: buscarDosePendenteDoLembrete(lembrete)
        C->>E_L: alterarStatus(novoStatus)
        C->>A: cancelarAlarmeAtual(doseVinculada?.id ?: 0, idLembrete)

        opt [novoStatus == true]
            alt [doseVinculada != null]
                C->>E_D: atualizarDataHora(horarioAgendado)
            else [doseVinculada == null]
                C->>C: criarDosePendenteParaLembrete(lembrete, horarioAgendado)
                C->>E_D: registrarComId()
            end
            C->>A: agendarNovoAlarme(idDoseAgendar, horarioAgendado, idLembrete)
        end

        C->>C: carregarDados()
        C-->>F: mensagemAtual = "Notificação do lembrete ativada/pausada."
        deactivate C
        deactivate F
    end
```

---

#### `SD10 - APAGAR LEMBRETE`
*(Suporta exclusão individual ou em lote com confirmação prévia)*
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant F as : FronteiraLembretes
    participant C as : ControleLembrete
    participant E_L as : Lembrete
    participant A as : ServicoNotificacao

    U->>F: solicita apagar lembrete(s)
    activate F
    F->>C: irParaDelecao(id) / prepararDelecaoEmLote(ids)
    C-->>F: idsParaDelecao preenchido (exibe AlertDialog)

    alt [Usuário confirma exclusão]
        U->>F: confirmarExclusao()
        F->>C: confirmarExclusaoSelecionados() -> apagarLembrete(id)
        activate C
        C->>C: buscarDosePendenteDoLembrete(lembrete)
        C->>A: cancelarAlarmeAtual(doseVinculada?.id ?: 0, idLembrete)
        C->>E_L: apagar(idLembrete)
        C->>C: carregarDados()
        C-->>F: mensagemAtual = "Lembrete removido..." (ou "X lembretes removidos com sucesso.")
        deactivate C
    else [Usuário escolhe "Não"]
        U->>F: cancelarExclusao()
        F->>C: cancelarExclusao()
    end
    deactivate F
```

---

#### `SD11 - RECEBER MENSAGEM/NOTIFICAÇÃO`
*(Cobre o disparo via `NotificacaoReceiver`, a verificação na abertura do app em `TelaPrincipal` e as ações rápidas na barra de notificação)*
```mermaid
sequenceDiagram
    autonumber
    actor U as : USUÁRIO
    participant R as : NotificacaoReceiver
    participant F as : AvisoNotificacao
    participant C as : ControleNotificacao
    participant R_DAO as : RemedioDao
    participant D_DAO as : DoseDao

    alt [Disparo de Alarme Programado (AlarmManager)]
        R->>C: buscarDadosMensagem(idLembrete, idDose)
        activate C
        C-->>R: dados: DadosNotificacao?
        deactivate C
        alt [dados != null]
            R->>F: exibirNotificacao(context, dados)
        else [dados == null]
            R->>C: verificarAlertasDiarios(dispararNoSistema = true)
        end
    else [Abertura do App (TelaPrincipal)]
        C->>C: verificarAlertasDiarios(dispararNoSistema = false)
        activate C
        C->>R_DAO: listarTodos()
        C->>D_DAO: listarTodas() (filtra pendentes/adiadas)
        loop Para cada dose pendente/adiada
            opt [!prevista.isAfter(agora.plusMinutes(5))]
                C->>C: adiciona alerta de dose em avisosInternos
            end
        end
        loop Para cada remédio
            opt [remedio.estoqueBaixo() || remedio.validadeProxima(agora)]
                C->>C: adiciona alerta em avisosInternos
            end
        end
        deactivate C
    end

    alt [Clica na notificação]
        U->>F: clicarNotificacao(controle, tipoEvento, idDose, idRemedio)
        F->>C: encaminharParaAcao(tipoEvento, idDose, idRemedio)
    else [Descarta a notificação]
        U->>F: descartarNotificacao(idDose)
    end
```

---

### 3.5 Diagramas de Classes de Projeto / BCE (VCP01 a VCP11)

Todos os 11 diagramas seguem a tríade **Boundary — Control — Entity (BCE)** conforme implementado no código atual:

#### `VCP01 - CADASTRAR REMÉDIO`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraRemedios` {
        <<boundary>>
        -Remedio? novoRemedio
        +solicitarCadastro(remedioPreenchido: Remedio) Unit
    }
    class `ControleRemedio` {
        <<control>>
        +irParaCadastro() Unit
        +cadastrarRemedio(remedio: Remedio) Boolean
        +validarDados(remedio: Remedio) Boolean
        +notificarSucesso(mensagem: String) Unit
    }
    class `RemedioDao` {
        <<interface>>
        +inserir(remedio: Remedio) Long
        +contarPorNome(nome: String, idIgnorar: Int) Int
    }
    class `Remedio` {
        <<entity>>
        +cadastrar() Boolean
    }

    `USUÁRIO` -- `FronteiraRemedios`
    `FronteiraRemedios` -- `ControleRemedio`
    `ControleRemedio` --> `RemedioDao`
    `ControleRemedio` --> `Remedio`
    `Remedio` --> `RemedioDao`
```

---

#### `VCP02 - ALTERAR REMÉDIO`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraRemedios` {
        <<boundary>>
        +solicitarAlteracao(remedioEditado: Remedio) Unit
    }
    class `ControleRemedio` {
        <<control>>
        +irParaAlteracao(id: Int) Unit
        +alterarRemedio(remedio: Remedio) Boolean
        +validarDados(remedio: Remedio) Boolean
        +notificarSucesso(mensagem: String) Unit
    }
    class `RemedioDao` {
        <<interface>>
        +buscarPorId(id: Int) Remedio?
        +contarPorNome(nome: String, idIgnorar: Int) Int
        +atualizar(remedio: Remedio) Int
    }
    class `Remedio` {
        <<entity>>
        +gerenciar(id: Int)$ Remedio?
        +alterar() Boolean
    }

    `USUÁRIO` -- `FronteiraRemedios`
    `FronteiraRemedios` -- `ControleRemedio`
    `ControleRemedio` --> `RemedioDao`
    `ControleRemedio` --> `Remedio`
    `Remedio` --> `RemedioDao`
```

---

#### `VCP03 - TOMAR DOSE`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraDoses` {
        <<boundary>>
        +confirmarDose(idDose: Int) Unit
    }
    class `ControleDose` {
        <<control>>
        +processarTomadaDose(idDose: Int) Boolean
    }
    class `ServicoNotificacao` {
        +cancelarAlarmeAtual(idDose: Int, idLembrete: Int) Unit
        +agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime, idLembrete: Int) Unit
    }
    class `DoseDao` {
        <<interface>>
        +buscarPorId(id: Int) Dose?
        +atualizar(dose: Dose) Int
        +inserir(dose: Dose) Long
    }
    class `Dose` {
        <<entity>>
        +alterarStatus(novoStatus: String) Unit
        +registrarComId() Int
    }
    class `Remedio` {
        <<entity>>
        +gerenciar(id: Int)$ Remedio?
        +reduzirEstoque(quantidadeDose: Double) Boolean
        +calcularVolumeLiquidoMl() Double?
    }

    `USUÁRIO` -- `FronteiraDoses`
    `FronteiraDoses` -- `ControleDose`
    `ControleDose` --> `ServicoNotificacao`
    `ControleDose` --> `DoseDao`
    `ControleDose` --> `Dose`
    `ControleDose` --> `Remedio`
```

---

#### `VCP04 - ADIAR DOSE`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraOpcoesAdiar` {
        <<boundary>>
        +selecionarTempo(minutos: Int) Unit
        +confirmarAdiamento() Unit
    }
    class `ControleDose` {
        <<control>>
        +adiarDose(idDose: Int, minutos: Int) Boolean
        +calcularNovoHorario(dataHoraOriginal: LocalDateTime, minutos: Int) LocalDateTime
    }
    class `ServicoNotificacao` {
        +cancelarAlarmeAtual(idDose: Int, idLembrete: Int) Unit
        +agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime, idLembrete: Int) Unit
    }
    class `DoseDao` {
        <<interface>>
        +buscarPorId(id: Int) Dose?
        +atualizar(dose: Dose) Int
    }
    class `Dose` {
        <<entity>>
        +atualizarDataHora(novaDataHora: LocalDateTime) Unit
        +alterarStatus(novoStatus: String) Unit
    }

    `USUÁRIO` -- `FronteiraOpcoesAdiar`
    `FronteiraOpcoesAdiar` -- `ControleDose`
    `ControleDose` --> `ServicoNotificacao`
    `ControleDose` --> `DoseDao`
    `ControleDose` --> `Dose`
```

---

#### `VCP05 - GERENCIAR REMÉDIO`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraRemedios` {
        <<boundary>>
    }
    class `ControleRemedio` {
        <<control>>
        +carregarRemedios() List~Remedio~
        +buscarRemedio(id: Int) Remedio?
    }
    class `RemedioDao` {
        <<interface>>
        +listarTodos() List~Remedio~
        +buscarPorId(id: Int) Remedio?
    }
    class `Remedio` {
        <<entity>>
    }

    `USUÁRIO` -- `FronteiraRemedios`
    `FronteiraRemedios` -- `ControleRemedio`
    `ControleRemedio` --> `RemedioDao`
    `RemedioDao` ..> `Remedio`
```

---

#### `VCP06 - DELETAR REMÉDIO`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraRemedios` {
        <<boundary>>
    }
    class `ControleRemedio` {
        <<control>>
        +irParaDelecao(id: Int) Unit
        +executarDelecao(id: Int) Boolean
    }
    class `RemedioDao` {
        <<interface>>
        +buscarPorId(id: Int) Remedio?
        +deletar(remedio: Remedio) Int
    }
    class `Remedio` {
        <<entity>>
        +deletar() Boolean
    }

    `USUÁRIO` -- `FronteiraRemedios`
    `FronteiraRemedios` -- `ControleRemedio`
    `ControleRemedio` --> `Remedio`
    `Remedio` --> `RemedioDao`
```

---

#### `VCP07 - CADASTRAR LEMBRETE`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraLembretes` {
        <<boundary>>
        +solicitarCadastro(lembretePreenchido: Lembrete) Unit
    }
    class `ControleLembrete` {
        <<control>>
        +irParaCadastro() Unit
        +cadastrarLembrete(lembrete: Lembrete) Boolean
        +validarDados(lembrete: Lembrete) Boolean
    }
    class `ServicoNotificacao` {
        +agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime, idLembrete: Int) Unit
    }
    class `Lembrete` {
        <<entity>>
        +cadastrarComId(lembrete: Lembrete) Int
    }
    class `Dose` {
        <<entity>>
        +registrarComId() Int
    }

    `USUÁRIO` -- `FronteiraLembretes`
    `FronteiraLembretes` -- `ControleLembrete`
    `ControleLembrete` --> `ServicoNotificacao`
    `ControleLembrete` --> `Lembrete`
    `ControleLembrete` --> `Dose`
```

---

#### `VCP08 - ALTERAR LEMBRETE`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraLembretes` {
        <<boundary>>
        +solicitarAlteracao(id: Int) Unit
        +confirmarAlteracao(lembreteEditado: Lembrete) Unit
    }
    class `ControleLembrete` {
        <<control>>
        +irParaAlteracao(id: Int) Unit
        +alterarLembrete(lembrete: Lembrete) Boolean
        +validarDados(lembrete: Lembrete) Boolean
    }
    class `ServicoNotificacao` {
        +cancelarAlarmeAtual(idDose: Int, idLembrete: Int) Unit
        +agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime, idLembrete: Int) Unit
    }
    class `Lembrete` {
        <<entity>>
        +consultar(idLembrete: Int)$ Lembrete?
        +alterar(lembrete: Lembrete) Boolean
    }
    class `Dose` {
        <<entity>>
        +atualizarDataHora(novaDataHora: LocalDateTime) Unit
        +registrarComId() Int
    }

    `USUÁRIO` -- `FronteiraLembretes`
    `FronteiraLembretes` -- `ControleLembrete`
    `ControleLembrete` --> `ServicoNotificacao`
    `ControleLembrete` --> `Lembrete`
    `ControleLembrete` --> `Dose`
```

---

#### `VCP09 - GERENCIAR LEMBRETE`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraLembretes` {
        <<boundary>>
        +carregarLembretesPorRemedio(idRemedio: Int?) Unit
        +alternarStatusNotificacao(idLembrete: Int, novoStatus: Boolean) Unit
    }
    class `ControleLembrete` {
        <<control>>
        +listarLembretesPorRemedio(idRemedio: Int) List~Lembrete~
        +atualizarStatusNotificacao(idLembrete: Int, status: Boolean) Boolean
    }
    class `ServicoNotificacao` {
        +agendarNovoAlarme(idDose: Int, novaDataHora: LocalDateTime, idLembrete: Int) Unit
        +cancelarAlarmeAtual(idDose: Int, idLembrete: Int) Unit
    }
    class `LembreteDao` {
        <<interface>>
        +listarPorRemedio(idRemedio: Int) List~Lembrete~
        +atualizarStatus(id: Int, status: Boolean) Int
    }
    class `Lembrete` {
        <<entity>>
    }
    class `Dose` {
        <<entity>>
    }

    `USUÁRIO` -- `FronteiraLembretes`
    `FronteiraLembretes` -- `ControleLembrete`
    `ControleLembrete` --> `ServicoNotificacao`
    `ControleLembrete` --> `LembreteDao`
    `LembreteDao` ..> `Lembrete`
    `ControleLembrete` --> `Dose`
```

---

#### `VCP10 - APAGAR LEMBRETE`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `FronteiraLembretes` {
        <<boundary>>
        +confirmarExclusao() Unit
        +cancelarExclusao() Unit
    }
    class `ControleLembrete` {
        <<control>>
        +irParaDelecao(id: Int) Unit
        +prepararDelecaoEmLote(ids: List~Int~) Unit
        +apagarLembrete(idLembrete: Int) Boolean
        +confirmarExclusaoSelecionados() Boolean
    }
    class `ServicoNotificacao` {
        +cancelarAlarmeAtual(idDose: Int, idLembrete: Int) Unit
    }
    class `Lembrete` {
        <<entity>>
        +apagar(id: Int) Boolean
    }

    `USUÁRIO` -- `FronteiraLembretes`
    `FronteiraLembretes` -- `ControleLembrete`
    `ControleLembrete` --> `ServicoNotificacao`
    `ControleLembrete` --> `Lembrete`
```

---

#### `VCP11 - RECEBER MENSAGEM/NOTIFICAÇÃO`
```mermaid
classDiagram
    direction LR

    class `USUÁRIO` {
        <<actor>>
    }
    class `AvisoNotificacao` {
        <<boundary>>
        +exibirNotificacao(context: Context, dados: DadosNotificacao) Unit
        +clicarNotificacao(controle: ControleNotificacao, ...) Unit
        +descartarNotificacao(idDose: Int) Unit
    }
    class `NotificacaoReceiver` {
        <<BroadcastReceiver>>
        +onReceive(context: Context, intent: Intent) Unit
    }
    class `ControleNotificacao` {
        <<control>>
        +verificarAlertasDiarios(dispararNoSistema: Boolean) Unit
        +buscarDadosMensagem(idLembrete: Int, idDose: Int) DadosNotificacao?
        +encaminharParaAcao(tipoEvento: String, idDose: Int, idRemedio: Int) Unit
    }
    class `RemedioDao` {
        <<interface>>
        +listarTodos() List~Remedio~
    }
    class `DoseDao` {
        <<interface>>
        +listarTodas() List~Dose~
    }
    class `Lembrete` {
        <<entity>>
        +consultar(idLembrete: Int)$ Lembrete?
    }
    class `Remedio` {
        <<entity>>
        +gerenciar(id: Int)$ Remedio?
        +estoqueBaixo() Boolean
        +validadeProxima(dataAtual: LocalDateTime) Boolean
    }

    `USUÁRIO` -- `AvisoNotificacao`
    `NotificacaoReceiver` --> `ControleNotificacao`
    `NotificacaoReceiver` --> `AvisoNotificacao`
    `AvisoNotificacao` -- `ControleNotificacao`
    `ControleNotificacao` --> `RemedioDao`
    `ControleNotificacao` --> `DoseDao`
    `ControleNotificacao` --> `Lembrete`
    `ControleNotificacao` --> `Remedio`
    `RemedioDao` ..> `Remedio`
```

---

# 4. Especificação do Modelo Relacional (SQLite / Room v4)

O banco de dados SQLite local (`farmacia_local.db`, versão 4) é estruturado conforme o modelo relacional implementado nas entidades Room:

### 4.1 Tabela `remedios`
| Coluna | Tipo SQLite | Tipo Kotlin | Restrições / Regras |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `Int` | `PRIMARY KEY AUTOINCREMENT` |
| `nome` | `TEXT` | `String` | Obrigatório; Unicidade validada por `RN03` |
| `lote` | `TEXT` | `String` | Obrigatório (`RN02`) |
| `dosagem` | `REAL` | `Double` | Positivo (`RN07`); dose prescrita em mg |
| `frequenciaHoras`| `INTEGER` | `Int` | Intervalo em horas entre doses (`> 0`) |
| `qtdEstoque` | `REAL` | `Double` | Saldo em unidades (`ehLiquido == false`) ou `ml` (`ehLiquido == true`); baixa via `RN04` |
| `estoqueMin` | `REAL` | `Double` | Limiar na mesma unidade de `qtdEstoque` para alerta de estoque baixo (`RN05`) |
| `validade` | `INTEGER` | `Int` | Formato `AAAAMMDD`; bloqueia vencidos (`RN01`) |
| `diasAlertaValidade`| `INTEGER`| `Int` | Antecedência para aviso de vencimento (Padrão: 30) |
| `usoContinuo` | `INTEGER` | `Boolean` | Habilita alerta de recompra (`RN05`) |
| `ehLiquido` | `INTEGER` | `Boolean` | Se `true`, baixa de estoque utiliza `calcularVolumeLiquidoMl()` |
| `concentracaoMgMl` | `REAL` | `Double` | Concentração em mg/ml para xaropes/gotas (`> 0.0` quando `ehLiquido == true`) |

---

### 4.2 Tabela `lembretes`
| Coluna | Tipo SQLite | Tipo Kotlin | Restrições / Regras |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `Int` | `PRIMARY KEY AUTOINCREMENT` |
| `remedioId` | `INTEGER` | `Int` | `FOREIGN KEY REFERENCES remedios(id) ON DELETE CASCADE` |
| `horario` | `TEXT` | `String` | Persistido como `"HH:mm"` |
| `mensagem` | `TEXT` | `String` | Mensagem do alarme |
| `status` | `INTEGER` | `Boolean` | `true` = Ativo / `false` = Pausado |
| `dataInicio` | `TEXT` | `String` | ISO-8601 DateTime de início do tratamento |
| `dataFim` | `TEXT` | `String` | ISO-8601 DateTime de término do tratamento |
| `qtdDias` | `INTEGER` | `Int` | Duração em dias (`> 0`) |
| `tipo` | `TEXT` | `String` | `"Horário Fixo"`, `"Intervalo em Horas"`, `"Dias da Semana"` |

*Índice:* `CREATE INDEX index_lembretes_remedioId ON lembretes(remedioId);`

---

### 4.3 Tabela `doses`
| Coluna | Tipo SQLite | Tipo Kotlin | Restrições / Regras |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `Int` | `PRIMARY KEY AUTOINCREMENT` |
| `remedioId` | `INTEGER` | `Int?` | `FOREIGN KEY REFERENCES remedios(id) ON DELETE SET_NULL` (Opção B) |
| `remedioNomeSnapshot`| `TEXT` | `String` | Nome do remédio gravado para histórico caso o remédio seja excluído |
| `descricaoDoseSnapshot`| `TEXT`| `String` | Quantidade/volume gravado no histórico |
| `dataHoraPrevista` | `TEXT` | `String` | ISO-8601 DateTime programado para a dose |
| `dataHoraTomada` | `TEXT` | `String?`| ISO-8601 DateTime real da ingestão |
| `status` | `TEXT` | `String` | `"PENDENTE"`, `"ADIADA"`, `"TOMADA"` |
| `qtdAdiamentos` | `INTEGER` | `Int` | Contador de adiamentos; máximo 3 (`RN06`) |

*Índice:* `CREATE INDEX index_doses_remedioId ON doses(remedioId);`

---

# 5. Regras de Negócio Consolidadas (`RN01` a `RN09`)

> *Nota:* As regras `RN01` a `RN07` correspondem às regras documentadas na Wiki do projeto; `RN08` e `RN09` complementam a especificação para explicitar comportamentos implementados no código (`ControleRemedio`, `ControleLembrete`, `ControleDose`).

* **RN01 — Bloqueio de Validade Ultrapassada:** O sistema valida a data de validade (`Int` no formato `AAAAMMDD`) contra `LocalDate.now()` e rejeita o cadastro ou edição de medicamentos com validade vencida.
* **RN02 — Preenchimento Obrigatório:** Campos de nome, lote, dosagem, frequência, estoque, estoque mínimo, dias de antecedência para alerta de validade (`diasAlertaValidade > 0`) e validade são indispensáveis. Quando `ehLiquido == true`, `concentracaoMgMl` deve ser obrigatoriamente maior que zero.
* **RN03 — Unicidade de Medicamento:** Tanto no cadastro (`SD01`) quanto na alteração (`SD02`), o sistema consulta `RemedioDao.contarPorNome(nome, idIgnorar)` impedindo medicamentos homônimos em duplicidade.
* **RN04 — Bloqueio de Baixa com Estoque Insuficiente:** Ao confirmar a ingestão da dose (`UC03`), o consumo é calculado como `1.0` unidade para sólidos ou `calcularVolumeLiquidoMl()` para líquidos. Se o estoque estiver zerado ou `qtdEstoque < quantidadeAbater`, a tomada é interrompida e o sistema exibe diálogo solicitando a reposição do estoque.
* **RN05 — Alerta de Recompra Restrito a Uso Contínuo:** O aviso de estoque baixo (`usoContinuo && qtdEstoque > 0.0 && qtdEstoque <= estoqueMin`) aplica-se exclusivamente aos remédios marcados como `usoContinuo == true`. Caso o usuário desmarque `usoContinuo`, o alerta de estoque baixo é encerrado imediatamente.
* **RN06 — Limite de Adiamentos:** Cada dose pode ser adiada no máximo **3 vezes** (`qtdAdiamentos < 3`), inclusive em adiamentos consecutivos a partir do estado `"ADIADA"`. A partir do terceiro adiamento, o botão é bloqueado exigindo a ingestão da dose.
* **RN07 — Valores Numéricos Positivos e Fracionários:** Dosagens e estoque operam em ponto flutuante (`Double`), aceitando valores inteiros e decimais positivos (ex.: `2.5` ml, `0.5` comprimido).
* **RN08 — Preservação de Histórico Médico (Opção B):** Ao excluir um medicamento (`SD06`), o Room remove os lembretes vinculados (`ON DELETE CASCADE`) e define `remedioId = null` em `doses` (`ON DELETE SET_NULL`), preservando `remedioNomeSnapshot` e `descricaoDoseSnapshot`. Ao apagar um lembrete (`SD10`), o alarme vinculado é cancelado e o registro do lembrete é removido sem apagar o histórico de doses.
* **RN09 — Agendamento Contínuo por Próxima Ocorrência:** Ao confirmar a tomada de uma dose (`ControleDose.processarTomadaDose`), se `remedio.frequenciaHoras > 0`, o sistema cria automaticamente a próxima dose `"PENDENTE"` para `LocalDateTime.now().plusHours(remedio.frequenciaHoras.toLong())` e agenda o alarme correspondente.
