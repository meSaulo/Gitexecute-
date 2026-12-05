#!/usr/bin/env bash
# Simula os webhooks do GitHub (com assinatura HMAC válida) contra o seu app.
#
# Variáveis:
#   SECRET   valor de github.webhook.secret (application.properties)   [obrigatória]
#   REPO_ID  github_repository_id do repositório no banco              [obrigatória]
#   BRANCH   nome da branch (padrão: feature/login)
#   PR       número do PR (padrão: 1)
#   URL      endpoint (padrão: http://localhost:8080/webhook/github)
#
# Exemplos:
#   export SECRET=... REPO_ID=999999
#   ./simular-webhook.sh create
#   ./simular-webhook.sh push "wip" "ref #1 estrutura da tela"
#   ./simular-webhook.sh push "done #1 tela pronta"
#   ./simular-webhook.sh pr-open
#   ./simular-webhook.sh changes
#   ./simular-webhook.sh approve
#   ./simular-webhook.sh merge

set -euo pipefail

URL="${URL:-http://localhost:8080/webhook/github}"
SECRET="${SECRET:?defina SECRET com o valor de github.webhook.secret}"
REPO_ID="${REPO_ID:?defina REPO_ID com o github_repository_id do repositório}"
BRANCH="${BRANCH:-feature/login}"
PR="${PR:-1}"

# o JSON precisa de números de verdade; sem isso o app responde 400 ("payload inválido")
[[ "$REPO_ID" =~ ^[0-9]+$ ]] || { echo "ERRO: REPO_ID deve ser só números (o id do GitHub, campo externalId de GET /repositories), mas veio: [$REPO_ID]"; exit 1; }
[[ "$PR" =~ ^[0-9]+$ ]] || { echo "ERRO: PR deve ser só o número do pull request (ex.: 3), mas veio: [$PR]"; exit 1; }

esc() { printf '%s' "$1" | sed -e 's/\\/\\\\/g' -e 's/"/\\"/g'; }

send() {
  local event="$1" payload="$2" sig resp code body
  sig=$(printf '%s' "$payload" | openssl dgst -sha256 -hmac "$SECRET" | sed 's/^.* //')
  resp=$(curl -s -w '\n%{http_code}' -X POST "$URL" \
    -H 'Content-Type: application/json' \
    -H "X-GitHub-Event: $event" \
    -H "X-Hub-Signature-256: sha256=$sig" \
    --data-binary "$payload") || { echo "ERRO: não consegui falar com $URL (o app está rodando?)"; exit 1; }
  code="${resp##*$'\n'}"
  body="${resp%$'\n'*}"
  echo "$event -> HTTP $code"
  if [[ "$code" != 2* && -n "$body" && "$body" != "$code" ]]; then
    echo "   resposta do app: $body"
  fi
  if [ "$code" = "401" ]; then echo "   dica: SECRET diferente do github.webhook.secret que o app carregou"; fi
  if [ "$code" = "400" ]; then echo "   dica: confira REPO_ID, PR e BRANCH: [$REPO_ID] [$PR] [$BRANCH]"; fi
}

repo_json() { printf '"repository":{"id":%s}' "$REPO_ID"; }

pr_json() { # estado merged
  printf '"pull_request":{"number":%s,"title":"PR %s","html_url":"http://github.local/pull/%s","state":"%s","merged":%s,"draft":false,"head":{"ref":"%s"}}' \
    "$PR" "$PR" "$PR" "$1" "$2" "$(esc "$BRANCH")"
}

cmd="${1:-}"; shift || true

case "$cmd" in
  create)
    send create "{\"ref_type\":\"branch\",\"ref\":\"$(esc "$BRANCH")\",$(repo_json)}" ;;

  push)
    [ $# -ge 1 ] || { echo 'uso: push "mensagem 1" ["mensagem 2" ...]'; exit 1; }
    commits=""
    for m in "$@"; do commits="$commits{\"message\":\"$(esc "$m")\"},"; done
    send push "{\"ref\":\"refs/heads/$(esc "$BRANCH")\",$(repo_json),\"commits\":[${commits%,}]}" ;;

  pr-open)
    send pull_request "{\"action\":\"opened\",$(repo_json),$(pr_json open false)}" ;;

  changes)
    send pull_request_review "{\"action\":\"submitted\",$(repo_json),$(pr_json open false),\"review\":{\"state\":\"changes_requested\"}}" ;;

  approve)
    send pull_request_review "{\"action\":\"submitted\",$(repo_json),$(pr_json open false),\"review\":{\"state\":\"approved\"}}" ;;

  comment)
    send pull_request_review "{\"action\":\"submitted\",$(repo_json),$(pr_json open false),\"review\":{\"state\":\"commented\"}}" ;;

  merge)
    send pull_request "{\"action\":\"closed\",$(repo_json),$(pr_json closed true)}" ;;

  close)
    send pull_request "{\"action\":\"closed\",$(repo_json),$(pr_json closed false)}" ;;

  delete)
    send delete "{\"ref_type\":\"branch\",\"ref\":\"$(esc "$BRANCH")\",$(repo_json)}" ;;

  *)
    sed -n '2,19p' "$0"; exit 1 ;;
esac
