# Minha Farma

Aplicativo Android nativo desenvolvido em **Kotlin** e **Jetpack Compose** para auxílio na adesão a tratamentos medicamentosos e controle de estoque doméstico, funcionando integralmente *offline* com persistência local em **SQLite (Room)**.

---

## Principais Funcionalidades

* **Gestão de Medicamentos:** Cadastro completo com nome, lote, dosagem (valores inteiros e fracionários), frequência em horas, estoque atual, estoque mínimo, data de validade, antecedência personalizável de alerta e marcação de uso contínuo.
* **Cálculo Automático para Líquidos:** Converte automaticamente a dosagem prescrita (`mg`) para o volume a administrar (`ml`) a partir da concentração (`mg/ml`) informada no cadastro.
* **Controle de Doses e Histórico:**
  * Confirmação de tomada com baixa automática no estoque e agendamento da dose seguinte.
  * Bloqueio de baixa quando o estoque está nulo ou insuficiente, com atalho direto para reposição.
  * Adiamento flexível (`5`, `10`, `15`, `30` ou `60` minutos) limitado a no máximo **3 adiamentos por dose**.
  * Edição, exclusão e histórico completo de doses tomadas, adiadas e pendentes (preservado mesmo se o medicamento for excluído).
* **Agendamento de Lembretes:** Configuração por horário fixo, intervalo em horas ou dias da semana, duração do tratamento em dias, filtro por medicamento e exclusão individual ou em lote.
* **Notificações Locais com Ações Rápidas:** Disparos em segundo plano via `AlarmManager` e `BroadcastReceiver` com botões **Tomar** e **Adiar 15m** diretamente na barra de notificações do Android.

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
* Dispositivo Android físico com Depuração ativada (ou emulador)
* Dispositivo Android conectado com o pc (verifique com adb devices, caso não esteja use adb pair, ou adb connect para continuar)

### Build e Deploy
```bash
# Clonar o repositório
git clone https://github.com/ljrogt/minha-farma.git
cd minha-farma

# Compilar e instalar a versão de debug no aparelho conectado
./gradlew installDebug

# Abrir o aplicativo via adb ou abrir navegando no próprio aparelho
adb shell monkey -p com.farmacia.app -c android.intent.category.LAUNCHER 1
```

---

## Documentação Técnica (Wiki)

A documentação detalhada de engenharia de software, incluindo **Arquitetura BCE**, **Modelo de Dados**, **Requisitos Funcionais/Não Funcionais**, **Regras de Negócio**, **ADRs** e **Matriz de Rastreabilidade**, está disponível na **[Wiki do Projeto](../../wiki)**.

---

## Equipe

Projeto desenvolvido para a disciplina de **Modelagem e Projeto de Sistemas (MPS)**:
* Graziela da Costa Ralph
* Leandro Júnior Cândido de Oliveira
* Nelson Mandela Rodrigues da Silva
* Ranielly Jennifer Barroso Salvador

## Configuração do Ambiente (Primeiro Clone)

Como o arquivo `local.properties` é ignorado pelo Git, execute os passos abaixo na primeira vez que clonar o repositório em uma máquina:

1. **Aponte o caminho do Android SDK** na raiz do projeto:
   ```bash
   echo "sdk.dir=$HOME/Android/Sdk" > local.properties
   ```
2. **Aceite as licenças do Android SDK** (caso o diretório do SDK tenha sido criado manualmente):
   ```bash
   mkdir -p "$HOME/Android/Sdk/licenses"
   printf "8933bad161af4178b1185d1a37fbf41ea5269c55\nd56f5187479451eabf01fb78af6dfcb131a6481e\n24333f8a63b6825ea9c5514f83c2829b004d1fee\n" > "$HOME/Android/Sdk/licenses/android-sdk-license"
   ```
3. **Garanta o uso do JDK 17 ou 21** (o Gradle 8.10.2 não suporta Java 25+):
   ```bash
   mkdir -p ~/.gradle
   echo "org.gradle.java.home=/usr/lib/jvm/java-17-openjdk-amd64" >> ~/.gradle/gradle.properties
   ```

### Solução de Problemas Comuns

| Erro | Causa | Solução |
| :--- | :--- | :--- |
| `SDK location not found` | Falta do `local.properties` ou da variável `ANDROID_HOME`. | Crie `local.properties` com `sdk.dir=$HOME/Android/Sdk`. |
| `BUG! exception` ou falha com versão `25.x` | Sistema usando JDK 25 por padrão. | Configure `org.gradle.java.home` apontando para o **JDK 17** no `~/.gradle/gradle.properties`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | App já instalado no aparelho com chave de debug de outro PC. | Remova a versão anterior com `adb uninstall com.farmacia.app` antes de rodar `./gradlew installDebug`. |

## Como Contribuir

Antes de criar uma branch ou abrir um Pull Request, leia atentamente **[Guia de Contribuição (CONTRIBUTING.md)](CONTRIBUTING.md)** para conferir:

* Configuração obrigatória de nome e e-mail no Git;
* Padrão de nomenclatura de branches (`feat/`, `fix/`, `refactor/`, `docs/`);
* Regras da arquitetura **BCE (Boundary-Control-Entity)** com Jetpack Compose e Room;
* Padrão de título, descrição e checklist obrigatório para Pull Requests.
