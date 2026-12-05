# GitExecute

> **Instalação passo a passo:** veja o `INSTALACAO.md`.
>
> ```text
> gitexecute/                      backend Spring Boot (pom.xml na raiz)
> └── frontend/
>     ├── gitexecute-landing/      site público (porta 5174)
>     └── gitexecute-app/          painel autenticado (porta 5173)
> ```

## Configuração (uma vez)

Os segredos **não ficam mais no código**. Para rodar localmente:

1. Abra `src/main/resources/application-local.properties` (não vai para o Git).
2. Preencha `spring.datasource.password` (senha do seu Postgres) e `github.client-secret`.
   - O client secret antigo já esteve no código: gere um novo em
     GitHub → Settings → Developer settings → OAuth Apps e use o novo.
3. Confira `app.public-url` (a URL pública do ngrok, sem `/webhook/github`).
4. Rode com o perfil `local`:
   - IntelliJ: Run → Edit Configurations → **Active profiles** = `local`
   - Terminal: `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`

Para gerar valores novos: `openssl rand -base64 32` (jwt.secret e app.token-encryption-key)
e `openssl rand -hex 32` (github.webhook.secret).

## Atenção

- **Guarde a `app.token-encryption-key` fora do projeto.** Sem ela, os tokens do GitHub salvos
  no banco não podem ser lidos (cada usuário precisa reconectar o GitHub).
- Depois de trocar `github.webhook.secret`, apague o webhook antigo do repositório no GitHub
  (Settings → Webhooks) e conecte o repositório de novo.
- Atrás de ngrok ou proxy, use `FORWARD_HEADERS=framework` para o limite de tentativas de login
  enxergar o IP real. Direto na internet, deixe como está.
- Rode `./mvnw clean` uma vez: a pasta `target/` antiga guarda uma cópia dos segredos antigos.

## Front-end

`cd frontend && npm install && npm run dev` (http://localhost:5173)

## Webhooks do GitHub

- Cada entrega tem um id (`X-GitHub-Delivery`). Se o GitHub reenviar a mesma entrega, ela é ignorada.
- O app responde `202` na hora e processa em segundo plano, **uma entrega por vez** (mantém a ordem).
- Se o processamento falhar, o evento fica pendente e é tentado de novo a cada minuto, até 3 vezes.
  Depois disso use **Redeliver** no GitHub (Settings → Webhooks → Recent Deliveries).
- Eventos de repositórios desconhecidos ou desconectados são ignorados.

## Desconectar um repositório

Na seção **Repositórios** do painel, **Desconectar** apaga o webhook no GitHub e esconde o repositório
(as tarefas ficam guardadas e voltam se você conectar de novo). Se o GitHub estiver fora do ar ou o token
tiver sido revogado, o painel oferece desconectar mesmo assim; nesse caso apague o webhook à mão no GitHub.

Colunas novas (criadas automaticamente enquanto o projeto usa `ddl-auto=update`):
`webhook_events.delivery_id/processed/attempts` e `repositories.webhook_id/disconnected_at`.

## Tipo da tarefa e título

- O **tipo** vem do prefixo da branch e pode ser trocado. Gitflow: `feature/`, `release/`, `hotfix/` (e `bugfix/`).
  GitHub Flow e Conventional Commits: `feat/`, `fix/`, `docs/`, `refactor/`, `chore/`. Sem prefixo conhecido: Outro.
- O **título** sugerido sai do nome da branch (`feature/login` vira «Implementar Login») e pode ser editado:
  `PATCH /tasks/{id}` com `{"title": "...", "type": "BUGFIX"}` (envie só o que quer mudar).
  Ao aceitar uma sugestão, o corpo é opcional: `POST /task-suggestions/{id}/accept` com `{"title": "...", "type": "..."}`.
- Tipos: FEATURE, BUGFIX, HOTFIX, RELEASE, REFACTOR, DOCS, CHORE, OTHER.

## Branches protegidas

`main`, `master` e `develop` (propriedade `app.protected-branches` / variável `PROTECTED_BRANCHES`) não geram
sugestão de tarefa e ficam fora do dashboard.

## Dashboard

`GET /dashboard` (todos os filtros são opcionais):

| Parâmetro | O que faz |
|---|---|
| `repositoryId` | só este repositório |
| `type` | só tarefas deste tipo (FEATURE, BUGFIX...) |
| `includeProtected` | `true` inclui as branches protegidas (padrão: ignora) |

Devolve, no total e por repositório: tarefas (por status e por tipo), branches, subtarefas (total, feitas,
em andamento, pendentes, %), pull requests (abertos, rascunho, com merge, fechados sem merge) e commits.
Os commits são contados a partir dos pushes que o app recebeu depois de conectado.

## Testes

`./mvnw test` roda sem banco. O teste que sobe o Spring inteiro só roda com:
`createdb gitexecute_test && RUN_DB_TESTS=true ./mvnw test`

Colunas novas (criadas automaticamente): `tasks.type`, `task_suggestions.suggested_type`, `webhook_events.commit_count`.

## Novidades da v9 (API)

| Rota | O que faz |
|---|---|
| `POST /task-suggestions/{id}/reject` | Rejeita a sugestão (só se estiver pendente). A branch rejeitada não gera outra sugestão. |
| `GET /task-suggestions?status=` | `SUGGESTED` (padrão), `ACCEPTED` ou `REJECTED`. Agora traz `repository`, `repositoryId` e `createdAt`. |
| `GET /tasks` e `GET /tasks/{id}` | Agora trazem `repositoryId`, `createdAt` e `updatedAt` (o detalhe também traz `repository`). |
| `GET /tasks/{id}/timeline` | Eventos do GitHub da branch (branch criada, commits, PR, revisões, merge) e a lista de commits. |
| `GET /pull-requests?repositoryId=&state=` | Lista de Pull Requests (`state`: OPEN, DRAFT, MERGED, CLOSED), com o título real do PR. |
| `GET /pull-requests/{id}` | Um PR com a linha do tempo da branch. |
| `GET /activity?repositoryId=&limit=` | Atividade recente dos seus repositórios (limit padrão 10, máximo 50). |
| `GET /users/me` | Nome, e-mail, se o GitHub está conectado e o login do GitHub. |

- **Histórico e commits** vêm dos eventos que o sistema recebeu depois de o repositório ser conectado.
- **CORS:** propriedade `app.cors-allowed-origins` (origens separadas por vírgula, sem barra no final). Padrão: `http://localhost:5173` e `http://localhost:5174`.
- Colunas novas (criadas automaticamente): `tasks.updated_at`, `pull_request.updated_at`, `user_integrations.github_login`.
  O login do GitHub só aparece depois de reconectar o GitHub (conexões antigas ficam sem ele).
