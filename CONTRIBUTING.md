# Guia de Contribuição — Minha Farma


## 1. Configuração Inicial do Git

Antes de fazer seu primeiro commit, confirme que seu nome e o **mesmo e-mail da sua conta do GitHub** estão configurados na máquina:

```bash
git config --global user.name "Seu Nome"
git config --global user.email "seu-email-do-github@exemplo.com"
```

## 2. Fluxo de Branches

Nunca faça commits diretamente na branch `master`. Sempre crie uma branch atualizada a partir dela usando um dos prefixos abaixo:

* `feat/nome-da-tarefa` — Nova funcionalidade ou caso de uso
* `fix/nome-do-erro` — Correção de bug
* `refactor/nome-da-melhoria` — Refatoração de código sem alterar funcionalidades
* `docs/nome-da-doc` — Atualizações no README ou documentação

Exemplo:

```bash
git checkout master
git pull origin master
git checkout -b feat/tela-historico
```

## 3. Padrão de Commits

Escreva mensagens curtas, no imperativo e com o prefixo correspondente à alteração:

* `feat: adiciona filtro por categoria na listagem`
* `fix: corrige erro ao salvar horario da dose`
* `refactor: extrai logica de validacao para camada control`
* `docs: atualiza instrucoes de instalacao`

## 4. Arquitetura e Padrões de Código (BCE + Compose)

Mantenha a separação de responsabilidades da arquitetura **Boundary-Control-Entity**:

* **Boundary (`ui`):** Componentes Jetpack Compose responsáveis apenas pela interface e estado visual. Não insira regras de negócio ou consultas ao banco Room diretamente nas telas. Utilize os ícones do `material-icons-extended` e o enum `AbaMenu` para navegação.
* **Control:** Regras de negócio, validações e coordenação entre a interface e os dados.
* **Entity / Data:** Entidades, DAOs e configurações do banco de dados Room.

## 5. Checklist antes de abrir um Pull Request

Antes de solicitar revisão no GitHub, verifique se:

- [ ] A branch está atualizada com a `master` mais recente (`git pull origin master`).
- [ ] O projeto compila sem erros (`./gradlew installDebug`).
- [ ] A funcionalidade foi testada no aparelho ou emulador sem travamentos.
- [ ] O Pull Request trata de apenas uma tarefa/correção por vez e possui uma descrição clara do que foi feito.

## 6. Modelo de Descrição do Pull Request / Merge

Ao abrir um Pull Request (ou escrever a mensagem final do merge), preencha a descrição seguindo o padrão abaixo para facilitar a revisão:

```markdown
## O que foi feito
<!-- Descreva de forma objetiva o que esta alteração adiciona, corrige ou melhora. -->
- Exemplo: Implementa a tela de cadastro de medicamentos e conecta com o DAO do Room.

## Camadas afetadas (BCE)
- [ ] Boundary (`ui` / Jetpack Compose)
- [ ] Control (regras de negócio / casos de uso)
- [ ] Entity / Data (entidades / Room DAO)
- [ ] Documentação / Configuração

## Como testar
1. Vá até a aba **Medicamentos** no menu inferior.
2. Clique no botão **Adicionar** e preencha os campos obrigatórios.
3. Confirme se o item aparece salvo na listagem após reiniciar o app.

## Evidências (se houver mudança visual)
<!-- Cole aqui prints da tela ou logs relevantes, caso tenha alterado interfaces. -->
```

## 7. Padrão de Título do Pull Request / Merge

O título do Pull Request deve seguir o formato **`tipo(camada): descrição curta no imperativo`**, pois ele será usado como o registro oficial no histórico da branch `master`:

* **Tipos:** `feat`, `fix`, `refactor`, `docs`, `chore`
* **Camadas (opcional):** `ui`, `control`, `entity`, `build`

**Exemplos válidos:**
* `feat(ui): adiciona formulario de cadastro de remedios`
* `fix(entity): corrige consulta de doses pendentes no Room`
* `refactor(control): extrai calculo de intervalo para caso de uso`
* `docs: atualiza instrucoes no README`

**Evite:** títulos genéricos como `"ajustes"`, `"correcao"` ou `"update"`.
