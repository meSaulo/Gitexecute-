# GitExecute — Aplicação

Painel autenticado que consome o backend Spring Boot do GitExecute. React + TypeScript + Vite + Tailwind CSS + React Router + Axios + Lucide.

## Rodar

Requer Node 20.19+ ou 22.12+, e o backend rodando (porta 8080).

```bash
npm install
cp .env.example .env
npm run dev               # http://localhost:5173
npm test                  # 22 testes (a API é simulada na camada do Axios)
npm run build
```

Em desenvolvimento o Vite repassa a API ao Spring (`vite.config.ts`), então não há CORS. O backend redireciona de volta para `app.frontend-url` (padrão `http://localhost:5173`) depois de o GitHub autorizar, e o app abre a página **Repositórios**.

## Estrutura

```text
src/
├── components/   ui.tsx (Button, Card, Modal, Skeleton, EmptyState, ErrorState) e domain.tsx
├── contexts/     AuthContext (sessão), ToastContext (avisos de sucesso/erro)
├── hooks/        useResource (loading, erro, atualização periódica)
├── layouts/      AppLayout (sidebar, header e busca)
├── pages/        Dashboard, Repositórios, Tarefas (lista e Kanban), Detalhe, Sugestões, Pull Requests, Configurações, Login
├── routes/       ProtectedRoute
├── services/     api.ts (Axios) + um serviço por assunto
├── types/        DTOs do backend
└── test/         testes de integração
```

Nenhum componente conhece URLs: tudo passa por `src/services/`.

## Contratos da API usados

Requer o backend **v9** (`gitexecute-backend-v9.zip`).

| Serviço | Rota |
|---|---|
| `authService` | `POST /auth/login`, `POST /users`, `GET /oauth/github/connect` |
| `userService` | `GET /users/me` (nome, e-mail, GitHub conectado e login do GitHub) |
| `repositoryService` | `GET /repositories`, `GET /repositories/available`, `POST /repositories/select`, `DELETE /repositories/{id}?force=` |
| `suggestionService` | `GET /task-suggestions?status=`, `POST /task-suggestions/{id}/accept` (corpo opcional), `POST /task-suggestions/{id}/reject` |
| `taskService` | `GET /tasks`, `GET /tasks/{id}`, `GET /tasks/{id}/timeline`, `PATCH /tasks/{id}`, `POST /tasks/{id}/subtasks`, `PATCH /subtasks/{id}/status` |
| `pullRequestService` | `GET /pull-requests?repositoryId=&state=`, `GET /pull-requests/{id}` |
| `activityService` | `GET /activity?repositoryId=&limit=` |
| `dashboardService` | `GET /dashboard` (usado na página Repositórios) |

## Decisões

- **Entrar:** é login normal (e-mail e senha). O GitHub é conectado dentro do app, em **Repositórios**.
- **Avatar:** a inicial do nome. O nome vem de `GET /users/me`.
- **Status:** os do backend, sem TODO. Quadro: `IN_PROGRESS`, `IN_REVIEW`, `CHANGES_REQUESTED`, `APPROVED`, `DONE` (`CANCELLED` só na lista). O indicador "Em revisão" soma `IN_REVIEW` e `APPROVED`. O status não pode ser alterado pela tela.
- **Rejeitar** pede uma segunda confirmação no próprio botão.
- **Histórico e commits** só existem para o que o GitHub enviou depois de o repositório ser conectado.
- **Datas** ("há 12 min"): o servidor envia sem fuso, então o horário só bate se o navegador estiver no mesmo fuso do servidor.

## Publicar no GitHub Pages

```bash
VITE_API_BASE_URL=https://SEU-BACKEND VITE_BASE=/gitexecute-app/ npm run build
npx gh-pages -d dist
```

**Atenção:** hospedado separado do backend, o navegador faz chamadas entre origens. O backend precisa de **CORS** liberando o endereço do Pages (hoje ele não tem, porque em desenvolvimento o Vite faz o proxy), e deve usar HTTPS. Depois configure `app.frontend-url` no backend para o endereço do app.
