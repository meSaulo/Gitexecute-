// Conteúdo da documentação. Descreve apenas o que o backend do GitExecute realmente faz hoje.
export type Block = {
  h?: string;
  p?: string;
  list?: string[];
  code?: string;
  table?: { head: string[]; rows: string[][] };
};
export interface DocSection { slug: string; title: string; summary: string; blocks: Block[] }

export const docs: DocSection[] = [
  {
    slug: 'introducao', title: 'Introdução', summary: 'O que é o GitExecute e como ele funciona.',
    blocks: [
      { p: 'O GitExecute acompanha o seu trabalho no GitHub e mantém as tarefas atualizadas sozinho. Cada branch, commit, Pull Request e revisão alimenta o status da tarefa correspondente, sem que você precise atualizar nada na mão.' },
      { h: 'Como funciona', list: [
        'Você conecta a sua conta do GitHub e escolhe os repositórios.',
        'O GitExecute cria um webhook: o GitHub avisa o sistema a cada evento.',
        'Cada branch nova vira uma sugestão de tarefa, que você aceita.',
        'Os commits movem o checklist e os Pull Requests movem o status.',
      ] },
      { h: 'O que o GitExecute não faz', list: [
        'Não muda o status de uma tarefa manualmente: o fluxo é automático.',
        'Não altera o seu código nem cria branches, commits ou Pull Requests.',
        'Só enxerga os repositórios que você conecta.',
      ] },
    ],
  },
  {
    slug: 'primeiros-passos', title: 'Primeiros passos', summary: 'Da conta à primeira tarefa.',
    blocks: [
      { h: '1. Crie a sua conta', p: 'Acesse o GitExecute e crie a conta com nome, e-mail e uma senha de 8 a 72 caracteres. Nas próximas vezes, é só entrar com e-mail e senha.' },
      { h: '2. Conecte o GitHub', p: 'Dentro do app, em Repositórios, autorize o GitExecute na sua conta. O sistema pede a permissão repo, necessária para listar os seus repositórios e criar o webhook. O token fica guardado criptografado no servidor.' },
      { h: '3. Escolha um repositório', p: 'Selecione o repositório que deseja acompanhar. O GitExecute cria o webhook nele automaticamente.' },
      { h: '4. Crie uma branch', code: 'git checkout -b feature/login\ngit push -u origin feature/login' },
      { h: '5. Acompanhe', p: 'Em poucos segundos a sugestão de tarefa aparece no painel. Aceite e continue desenvolvendo normalmente.' },
    ],
  },
  {
    slug: 'repositorios', title: 'Repositórios', summary: 'Conectar, desconectar e o que fica de fora.',
    blocks: [
      { list: [
        'Só os repositórios conectados aparecem no painel.',
        'Desconectar remove o webhook do GitHub e esconde o repositório e as tarefas dele.',
        'Se o GitHub estiver indisponível, é possível desconectar mesmo assim; nesse caso apague o webhook manualmente em Settings → Webhooks.',
        'Ao conectar de novo, as tarefas antigas voltam.',
        'As branches main, master e develop não geram sugestões nem entram nos números do painel.',
        'Cada repositório pertence a quem o conectou: outras contas não enxergam as suas tarefas.',
      ] },
    ],
  },
  {
    slug: 'sugestoes', title: 'Sugestões', summary: 'Como uma branch vira uma tarefa.',
    blocks: [
      { p: 'Uma sugestão nasce quando uma branch nova aparece em um repositório conectado. Existe uma sugestão por branch. O título e o tipo vêm do prefixo do nome:' },
      { table: { head: ['Prefixo da branch', 'Categoria', 'Título sugerido'], rows: [
        ['feature/, feat/', 'Nova funcionalidade', 'Implementar …'],
        ['fix/, bugfix/', 'Correção', 'Corrigir …'],
        ['hotfix/', 'Correção urgente', 'Corrigir …'],
        ['docs/', 'Documentação', 'Documentar …'],
        ['refactor/', 'Refatoração', 'Refatorar …'],
        ['release/', 'Release', 'Release …'],
        ['chore/', 'Manutenção', 'Manutenção: …'],
        ['qualquer outro', 'Outro', 'Nova tarefa'],
      ] } },
      { list: [
        'Aceitar cria a tarefa já com o status IN_PROGRESS.',
        'Editar permite ajustar o título e o tipo ao aceitar.',
        'Rejeitar descarta a sugestão. A branch rejeitada não gera outra, e a sugestão fica na aba Rejeitadas.',
        'As abas Aceitas e Rejeitadas guardam o histórico das sugestões já tratadas.',
      ] },
    ],
  },
  {
    slug: 'tarefas-e-subtarefas', title: 'Tarefas e subtarefas', summary: 'Status automáticos e checklist.',
    blocks: [
      { p: 'O status da tarefa é calculado a partir do GitHub e não pode ser alterado à mão.' },
      { table: { head: ['Status', 'Quando acontece'], rows: [
        ['IN_PROGRESS', 'A branch existe e não há PR, ou o PR está em rascunho'],
        ['IN_REVIEW', 'PR aberto aguardando revisão'],
        ['CHANGES_REQUESTED', 'O revisor pediu mudanças'],
        ['APPROVED', 'O PR foi aprovado'],
        ['DONE', 'O PR recebeu merge'],
        ['CANCELLED', 'PR fechado sem merge, ou branch apagada'],
      ] } },
      { p: 'Toda tarefa criada por sugestão já nasce em IN_PROGRESS, e a data de atualização muda a cada novo evento, commit ou edição.' },
      { h: 'Subtarefas', p: 'Cada tarefa tem um checklist. Os itens recebem números (#1, #2, #3) e podem ser marcados na mão ou concluídos por mensagens de commit. O título e o tipo da tarefa também podem ser editados.' },
      { h: 'Commits e histórico', p: 'A página da tarefa lista os commits recebidos da branch. A página do Pull Request mostra a linha do tempo: branch criada, commits, PR aberto, revisões e merge.' },
    ],
  },
  {
    slug: 'commits', title: 'Commits', summary: 'Como as mensagens movem o checklist.',
    blocks: [
      { table: { head: ['Mensagem do commit', 'Efeito'], rows: [
        ['done #2 validação pronta', 'Conclui a subtarefa 2'],
        ['closes #2  /  fixes #2', 'Conclui a subtarefa 2'],
        ['ref #2 estrutura  /  #2 wip', 'Marca a subtarefa 2 como em andamento'],
        ['wip', 'Ignorado (sem número)'],
        ['Merge pull request #7 …', 'Ignorado'],
      ] } },
      { list: [
        'O número precisa existir no checklist da tarefa daquela branch; senão é ignorado.',
        'Um item concluído nunca é reaberto por commit.',
        'Prefira done: o GitHub interpreta closes e fixes como fechar a issue de mesmo número.',
        'Os commits só contam depois que o repositório foi conectado.',
      ] },
    ],
  },
  {
    slug: 'pull-requests', title: 'Pull Requests', summary: 'O que cada ação muda no status.',
    blocks: [
      { table: { head: ['Ação no GitHub', 'Status da tarefa'], rows: [
        ['Abrir PR pronto para revisão', 'IN_REVIEW'],
        ['Abrir PR como rascunho (Draft)', 'IN_PROGRESS'],
        ['Marcar como Ready for review', 'IN_REVIEW'],
        ['Merge', 'DONE'],
        ['Fechar sem merge', 'CANCELLED'],
        ['Reabrir', 'IN_REVIEW'],
      ] } },
      { p: 'Se houver mais de um PR para a mesma branch, vale o mais recente. A página Pull Requests lista todos, com filtro por estado (abertos, rascunho, com merge e fechados).' },
    ],
  },
  {
    slug: 'revisoes', title: 'Revisões de código', summary: 'Aprovações e pedidos de mudança.',
    blocks: [
      { list: [
        'Pedir mudanças (Request changes) leva a tarefa para CHANGES_REQUESTED.',
        'Um novo push no PR devolve a tarefa para IN_REVIEW.',
        'Aprovar (Approve) leva a tarefa para APPROVED.',
        'Comentários não alteram o status.',
        'O GitHub não permite aprovar o próprio PR.',
        'Com mais de um revisor, vale o último review (limitação atual).',
      ] },
    ],
  },
  {
    slug: 'faq', title: 'Perguntas frequentes', summary: 'Dúvidas comuns.',
    blocks: [
      { h: 'Por que a sugestão não apareceu?', p: 'Confirme que o repositório está conectado, que a branch não é main, master ou develop, e que o GitHub entregou o evento (no repositório: Settings → Webhooks → Recent Deliveries).' },
      { h: 'Posso mover uma tarefa de coluna?', p: 'Não. O status acompanha o GitHub automaticamente. O checklist, o título e o tipo podem ser editados.' },
      { h: 'Por que o histórico está vazio?', p: 'O GitExecute só registra o que o GitHub enviou depois que o repositório foi conectado. Commits e eventos anteriores não aparecem.' },
      { h: 'Commits antigos contam?', p: 'Só os recebidos depois que o repositório foi conectado. Ao aceitar uma sugestão, os eventos já recebidos daquela branch são reaplicados.' },
      { h: 'O meu token do GitHub fica seguro?', p: 'Ele é guardado criptografado no servidor e usado apenas para listar os repositórios e criar ou remover o webhook.' },
    ],
  },
];
