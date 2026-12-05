# Rascunho – Roteiro de teste funcional (58 passos)

Derivado dos requisitos e regras de negócio do relatório. **Não é o roteiro executado**: compare com o seu original, ajuste os passos e preencha as duas últimas colunas com o que de fato ocorreu.

| Nº | Grupo / requisito | Ação | Resultado esperado | Resultado obtido | Evidência |
|---:|---|---|---|---|---|
| 1 | Acesso e autenticação (RF01) | Abrir o site público e a página de documentação. | Páginas carregam sem erro. |  |  |
| 2 | Acesso e autenticação (RF01) | Abrir a tela de login do painel. | Abas Entrar e Criar conta exibidas. |  |  |
| 3 | Acesso e autenticação (RF01) | Criar conta com nome, e-mail e senha válidos. | Conta criada e token JWT emitido. |  |  |
| 4 | Acesso e autenticação (RF01) | Tentar cadastro com senha menor que 8 caracteres. | Erro 400 com mensagem clara em JSON. |  |  |
| 5 | Acesso e autenticação (RF01) | Entrar com senha incorreta. | Erro 401 com mensagem clara em JSON. |  |  |
| 6 | Acesso e autenticação (RF01) | Entrar com credenciais válidas. | Painel exibido; token enviado nas requisições. |  |  |
| 7 | Acesso e autenticação (RF01) | Errar o login cinco vezes em quinze minutos e tentar de novo. | Nova tentativa bloqueada pelo limite. |  |  |
| 8 | Acesso e autenticação (RF01) | Chamar uma rota protegida sem token. | Erro 401. |  |  |
| 9 | Conexão com o GitHub (RF02, RF03) | Em Configurações, solicitar a conexão com o GitHub. | Redirecionamento à página de autorização. |  |  |
| 10 | Conexão com o GitHub (RF02, RF03) | Autorizar o acesso no GitHub. | Retorno à aplicação com a conta conectada. |  |  |
| 11 | Conexão com o GitHub (RF02, RF03) | Listar os repositórios da conta. | Repositórios disponíveis exibidos com botão Conectar. |  |  |
| 12 | Seleção de repositórios (RF04, RN01) | Conectar um repositório de teste. | Webhook criado no GitHub e repositório marcado como acompanhado. |  |  |
| 13 | Seleção de repositórios (RF04, RN01) | Conferir a lista de repositórios. | Somente o repositório escolhido aparece como acompanhado. |  |  |
| 14 | Seleção de repositórios (RF04, RN01) | Enviar um evento de um repositório não conectado. | Evento descartado. |  |  |
| 15 | Recebimento de webhooks (RF05, RF06, RNF06, RNF07) | Enviar entrega com assinatura válida. | Resposta 202 imediata. |  |  |
| 16 | Recebimento de webhooks (RF05, RF06, RNF06, RNF07) | Enviar entrega com assinatura inválida. | Resposta 401; evento não gravado. |  |  |
| 17 | Recebimento de webhooks (RF05, RF06, RNF06, RNF07) | Reenviar entrega com o mesmo identificador. | Repetição descartada. |  |  |
| 18 | Recebimento de webhooks (RF05, RF06, RNF06, RNF07) | Consultar o registro de eventos. | Evento gravado com tipo, conteúdo, tentativas e resultado. |  |  |
| 19 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Criar e enviar a branch feature/login. | Sugestão do tipo Nova funcionalidade: Implementar Login. |  |  |
| 20 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Criar e enviar a branch fix/error-500. | Sugestão do tipo Correção. |  |  |
| 21 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Criar e enviar a branch hotfix/payment-error. | Sugestão do tipo Correção urgente. |  |  |
| 22 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Criar e enviar a branch refactor/user-service. | Sugestão do tipo Refatoração. |  |  |
| 23 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Criar e enviar a branch docs/readme. | Sugestão do tipo Documentação. |  |  |
| 24 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Criar e enviar uma branch sem prefixo conhecido. | Sugestão do tipo Outro, com título genérico. |  |  |
| 25 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Enviar commits para main, master e develop. | Nenhuma sugestão e nenhuma alteração nos indicadores. |  |  |
| 26 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Enviar novos commits em uma branch que já gerou sugestão. | Nenhuma segunda sugestão para a mesma branch. |  |  |
| 27 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | OPCIONAL: rejeitar uma sugestão. | Sugestão vai para a aba Rejeitadas e não retorna. |  |  |
| 28 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Aceitar uma sugestão editando título e tipo. | Tarefa criada em IN_PROGRESS com os dados editados. |  |  |
| 29 | Sugestões a partir de branches (RF07, RF08, RN02 a RN05) | Aceitar outra sugestão sem editar. | Tarefa criada em IN_PROGRESS com título sugerido. |  |  |
| 30 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Cadastrar uma tarefa manualmente. | Tarefa criada e listada. |  |  |
| 31 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Editar título e tipo de uma tarefa. | Alterações salvas. |  |  |
| 32 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Tentar alterar o status manualmente. | Alteração não permitida. |  |  |
| 33 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Criar três subtarefas. | Checklist numerado #1, #2 e #3. |  |  |
| 34 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Marcar uma subtarefa no painel. | Subtarefa concluída. |  |  |
| 35 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Enviar commit com done #1. | Subtarefa 1 concluída. |  |  |
| 36 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Enviar commit com closes #2. | Subtarefa 2 concluída. |  |  |
| 37 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Enviar commit com ref #3. | Subtarefa 3 em andamento. |  |  |
| 38 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Enviar commit com a mensagem wip. | Mensagem ignorada. |  |  |
| 39 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Enviar commit de merge. | Mensagem ignorada. |  |  |
| 40 | Tarefas e subtarefas (RF09 a RF11, RN06, RN08) | Enviar commit com ref #1 após a subtarefa 1 concluída. | Subtarefa não é reaberta. |  |  |
| 41 | Status por pull request (RF12, RF17, RN07, RN09) | Abrir um pull request em rascunho. | Tarefa permanece em IN_PROGRESS. |  |  |
| 42 | Status por pull request (RF12, RF17, RN07, RN09) | Marcar o pull request como pronto para revisão. | Tarefa em IN_REVIEW. |  |  |
| 43 | Status por pull request (RF12, RF17, RN07, RN09) | Enviar evento assinado de pedido de mudanças. | Tarefa em CHANGES_REQUESTED. |  |  |
| 44 | Status por pull request (RF12, RF17, RN07, RN09) | Fazer novo push no pull request. | Tarefa volta a IN_REVIEW. |  |  |
| 45 | Status por pull request (RF12, RF17, RN07, RN09) | Enviar comentário de revisão. | Status inalterado. |  |  |
| 46 | Status por pull request (RF12, RF17, RN07, RN09) | Enviar evento assinado de aprovação. | Tarefa em APPROVED. |  |  |
| 47 | Status por pull request (RF12, RF17, RN07, RN09) | Realizar o merge do pull request. | Tarefa em DONE. |  |  |
| 48 | Status por pull request (RF12, RF17, RN07, RN09) | Fechar sem merge um pull request de outra branch. | Tarefa em CANCELLED. |  |  |
| 49 | Status por pull request (RF12, RF17, RN07, RN09) | Apagar uma branch que possui tarefa. | Tarefa em CANCELLED. |  |  |
| 50 | Status por pull request (RF12, RF17, RN07, RN09) | Recriar a branch apagada. | Tarefa volta ao andamento, sem nova sugestão. |  |  |
| 51 | Status por pull request (RF12, RF17, RN07, RN09) | Criar branch, enviar commits e só então aceitar a sugestão. | Eventos anteriores reaplicados à tarefa. |  |  |
| 52 | Painel e histórico (RF13 a RF16) | Abrir o Dashboard e filtrar por repositório. | Indicadores por status, tipo, subtarefas, pull requests e commits. |  |  |
| 53 | Painel e histórico (RF13 a RF16) | Abrir as tarefas em lista, em Kanban e o detalhe de uma tarefa. | Descrição, subtarefas, commits e pull request exibidos. |  |  |
| 54 | Painel e histórico (RF13 a RF16) | Abrir a lista de pull requests e filtrar por estado. | Filtros funcionam; detalhe com linha do tempo. |  |  |
| 55 | Painel e histórico (RF13 a RF16) | Conferir a atividade recente. | Eventos recentes listados em ordem cronológica. |  |  |
| 56 | Isolamento e desconexão (RNF04, RF04) | Entrar com outro usuário e acessar recursos do primeiro. | Resposta 404; nada do primeiro usuário é visível. |  |  |
| 57 | Isolamento e desconexão (RNF04, RF04) | Consultar uma tarefa inexistente pela API. | Erro 404 com mensagem clara em JSON. |  |  |
| 58 | Isolamento e desconexão (RNF04, RF04) | Desconectar e reconectar o repositório. | Webhook removido e recriado; tarefas de volta. |  |  |
