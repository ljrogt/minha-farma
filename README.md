# Minha Farma

Aplicativo Android nativo desenvolvido em **Kotlin** e **Jetpack Compose** para auxílio na adesão a tratamentos medicamentosos e controle de estoque doméstico, funcionando integralmente *offline* com persistência local em **SQLite (Room)**.

---

## Principais Funcionalidades

* **Gestão de Medicamentos (`UC01`, `UC02`, `UC05`, `UC06`):** Cadastro completo com nome, lote, dosagem (valores inteiros e fracionários), frequência em horas, estoque atual, estoque mínimo, data de validade, antecedência personalizável de alerta e marcação de uso contínuo.
* **Cálculo Automático para Líquidos (`RF11`):** Converte automaticamente a dosagem prescrita (`mg`) para o volume a administrar (`ml`) a partir da concentração (`mg/ml`) informada no cadastro.
* **Controle de Doses e Histórico (`UC03`, `UC04`, `RF08`):**
  * Confirmação de tomada com baixa automática no estoque e agendamento da dose seguinte.
  * Bloqueio de baixa quando o estoque está nulo ou insuficiente (`RN04`), com atalho direto para reposição.
  * Adiamento flexível (`5`, `10`, `15`, `30` ou `60` minutos) limitado a no máximo **3 adiamentos por dose** (`RN06`).
  * Edição, exclusão e histórico completo de doses tomadas, adiadas e pendentes (preservado mesmo se o medicamento for excluído).
* **Agendamento de Lembretes (`UC07` a `UC10`):** Configuração por horário fixo, intervalo em horas ou dias da semana, duração do tratamento em dias, filtro por medicamento e exclusão individual ou em lote.
* **Notificações Locais com Ações Rápidas (`UC11`):** Disparos em segundo plano via `AlarmManager` e `BroadcastReceiver` com botões **Tomar** e **Adiar 15m** diretamente na barra de notificações do Android.

---

## Arquitetura e Tecnologias

O projeto segue o padrão arquitetural **BCE (*Boundary – Control – Entity*)** derivado dos diagramas UML de classes e sequência da especificação:

* **Linguagem & UI:** Kotlin, Jetpack Compose (Material 3)
* **Banco de Dados Local:** Android Room (SQLite — Esquema v4)
* **Agendamento & Notificações:** `AlarmManager`, `BroadcastReceiver`, `NotificationManager`
* **Manipulação de Datas:** `java.time` (`LocalDate`, `LocalDateTime`, `LocalTime`)

```text
app/src/main/java/com/farmacia/app/
├── model/      # <<entity>> Remedio, Dose, Lembrete
├── control/    # <<control>> ControleRemedio, ControleDose, ControleLembrete, ControleNotificacao
├── ui/         # <<boundary>> TelaPrincipal, TelaRemedios, TelaDoses, TelaLembretes
├── service/    # <<boundary>> AvisoNotificacao, ServicoNotificacao, NotificacaoReceiver
└── data/       # FarmaciaDatabase, RemedioDao, DoseDao, LembreteDao
```

---

## Como Compilar e Instalar via Terminal (Linux)

### Pré-requisitos
* JDK 17+
* Android SDK (`platform-tools` / `adb` configurado no `PATH`)
* Dispositivo Android físico com Depuração USB ativada (ou emulador)

### Build e Deploy
```bash
# Clonar o repositório
git clone [https://github.com/SEU_USUARIO/minha-farma.git](https://github.com/SEU_USUARIO/minha-farma.git)
cd minha-farma

# Compilar e instalar a versão de debug no aparelho conectado
./gradlew installDebug

# Abrir o aplicativo via adb
adb shell monkey -p com.farmacia.app -c android.intent.category.LAUNCHER 1
```

---

## Documentação Técnica (Wiki)

A documentação detalhada de engenharia de software — incluindo **Arquitetura BCE**, **Modelo de Dados**, **Requisitos Funcionais/Não Funcionais**, **Regras de Negócio**, **ADRs** e **Matriz de Rastreabilidade** — está disponível na **[Wiki do Projeto](../../wiki)**.

---

## Equipe

Projeto desenvolvido para a disciplina de **Modelagem e Projeto de Sistemas (MPS)**:
* Graziela da Costa Ralph
* Leandro Júnior Cândido de Oliveira
* Nelson Mandela Rodrigues da Silva
* Ranielly Jennifer Barroso Salvador
