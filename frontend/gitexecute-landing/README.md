# GitExecute — Landing Page

Site público e estático (sem login e sem chamadas à API). React + TypeScript + Vite + Tailwind CSS + React Router + Lucide.

## Rodar

Requer Node 20.19+ ou 22.12+.

```bash
npm install
cp .env.example .env      # ajuste VITE_APP_URL
npm run dev               # http://localhost:5174
npm run build             # gera dist/
```

## Variáveis

| Variável | Para que serve |
|---|---|
| `VITE_APP_URL` | Endereço do `gitexecute-app`. O botão **Entrar** leva para `VITE_APP_URL/#/entrar` (login com e-mail e senha). |
| `VITE_BASE` | (opcional) Caminho do site no GitHub Pages, por exemplo `/gitexecute-landing/`. |

## Publicar no GitHub Pages

O roteamento usa `HashRouter`, então não precisa configurar redirecionamentos.

```bash
VITE_APP_URL=https://SEU_USUARIO.github.io/gitexecute-app VITE_BASE=/gitexecute-landing/ npm run build
npx gh-pages -d dist
```

## Onde mexer

- `src/pages/HomePage.tsx`: Hero, Como funciona, Tutorial e faixa de documentação.
- `src/data/docs.ts`: conteúdo da documentação (9 categorias). Descreve só o que o backend faz hoje.
- `src/components/HeroIllustration.tsx`: ilustração demonstrativa (não usa dados reais).
