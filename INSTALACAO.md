# Instalação do GitExecute — passo a passo

Comandos para Linux (Ubuntu/Debian). O projeto já vem configurado: você só precisa preencher **duas coisas**
(a senha do banco e o *client secret* do GitHub), que só você tem.

## O que vai ficar rodando

| Parte | Endereço | Pasta |
|---|---|---|
| Backend (Spring Boot) | http://localhost:8080 | raiz do projeto |
| Painel (aplicação) | http://localhost:5173 | `frontend/gitexecute-app` |
| Site (landing e documentação) | http://localhost:5174 | `frontend/gitexecute-landing` |
| Banco de dados | PostgreSQL, porta 5432 | — |

## 1. Instale os programas

**Java 17 e PostgreSQL**

```bash
sudo apt update
sudo apt install -y openjdk-17-jdk postgresql curl
java -version        # deve mostrar 17
```

**Node.js 22** (o Vite exige Node 20.19 ou mais novo)

```bash
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.40.1/install.sh | bash
# feche e abra o terminal, depois:
nvm install 22
node -v              # v22.x
```

**ngrok** (só se quiser receber eventos do GitHub de verdade): crie uma conta gratuita em https://ngrok.com e siga a página de instalação deles.

## 2. Crie o banco

```bash
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'escolha-uma-senha';"
sudo -u postgres createdb gitexecute
```

Guarde a senha: ela vai no passo 3. Se você já tem o banco `gitexecute` de antes, pule este passo: as tabelas e colunas novas são criadas sozinhas na primeira execução.

## 3. Preencha a configuração do backend

Abra `src/main/resources/application-local.properties` e troque os dois `TROQUE-AQUI`:

| Chave | O que colocar |
|---|---|
| `spring.datasource.password` | a senha do passo 2 |
| `github.client-secret` | o *client secret* do seu OAuth App do GitHub |

Para criar o OAuth App (ou conferir o seu): GitHub → *Settings* → *Developer settings* → *OAuth Apps* → *New OAuth App*:

- **Homepage URL:** `http://localhost:5173`
- **Authorization callback URL:** `http://localhost:8080/oauth/github/callback`

Copie o *Client ID* para `github.client-id` e gere um *Client secret* para o campo acima.
Se for usar o GitHub de verdade, rode `ngrok http 8080` e coloque a URL que ele mostrar em `app.public-url`.

O perfil `local` já vem ligado por padrão. Os outros valores (`jwt.secret`, `app.token-encryption-key`, `github.webhook.secret`) já estão preenchidos.
Se você já tinha um banco com o GitHub conectado, copie o `app.token-encryption-key` do seu arquivo antigo; com outra chave, basta conectar o GitHub de novo.

## 4. Rode o backend

```bash
./mvnw spring-boot:run
```

A primeira vez baixa as dependências e demora. Está pronto quando o console mostrar `Started GitexecuteApplication`.
Confira a API em http://localhost:8080/swagger-ui/index.html.
No IntelliJ: abra o `pom.xml` como projeto e rode a classe `GitexecuteApplication`.

## 5. Rode o painel e o site

Em outros dois terminais:

```bash
cd frontend/gitexecute-app
npm install
npm run dev            # http://localhost:5173
```

```bash
cd frontend/gitexecute-landing
npm install
npm run dev            # http://localhost:5174
```

Os arquivos `.env` já estão criados. Depois de mudar um `.env` ou o `vite.config.ts`, pare o `npm run dev` e rode de novo.

## 6. Primeiro uso

1. Abra http://localhost:5174 e clique em **Entrar**. Você vai para o painel (porta 5173).
2. **Criar conta** (e-mail e senha de 8 a 72 caracteres) e entre.
3. Em **Repositórios**, clique em **Conectar GitHub**, autorize e escolha um repositório. Isso cria o webhook no GitHub, então o `ngrok` precisa estar rodando e o `app.public-url` correto.
4. No seu repositório, crie uma branch e envie:
   ```bash
   git checkout -b feature/login
   git commit --allow-empty -m "inicio"
   git push -u origin feature/login
   ```
5. Em alguns segundos aparece uma **sugestão**. Aceite e acompanhe: commits `done #1`, abrir Pull Request, revisão e merge atualizam a tarefa sozinhos (veja a documentação no site).

## 7. Testes automáticos

```bash
./mvnw test                                  # backend (não precisa de banco)
cd frontend/gitexecute-app && npm test       # painel
```

## 8. Problemas comuns

| O que aparece | O que fazer |
|---|---|
| `Could not resolve placeholder 'TOKEN_ENCRYPTION_KEY'` | O perfil `local` não está ativo ou o `application-local.properties` não está em `src/main/resources`. |
| `password authentication failed` | A senha do `application-local.properties` não é a do banco (passo 2). |
| `Port 8080 was already in use` | Outro programa usa a porta: `sudo lsof -i :8080`. |
| Tela em branco ou `.map is not a function` | O Vite foi iniciado antes da atualização: pare e rode `npm run dev` de novo. Confirme também que o backend é a versão nova (v9). |
| `npm run dev` não inicia | Confira `node -v` (precisa de 20.19+ ou 22.12+). |
| A sugestão não aparece | Repositório conectado? Branch não é `main`, `master` ou `develop`? No GitHub: *Settings → Webhooks → Recent Deliveries*. |
| O GitHub não entrega eventos | O endereço do ngrok mudou: atualize `app.public-url`, reinicie o backend e reconecte o repositório. |
| `Too many requests` no login | Muitas tentativas erradas: espere 15 minutos. |
| GitHub pede para conectar de novo | O `app.token-encryption-key` mudou: conecte o GitHub novamente. |

## 9. Hospedar em outro lugar

Se o painel ficar em um endereço diferente do backend (por exemplo, GitHub Pages), libere a origem no backend com
`app.cors-allowed-origins` (origens separadas por vírgula, sem barra no final) e use HTTPS. Veja o README de cada pasta em `frontend/`.
