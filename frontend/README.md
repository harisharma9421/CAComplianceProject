# Smart CA — Frontend

Production-ready React + Vite + TypeScript frontend for the Smart CA, Tax & Compliance Automation Portal.

## Tech stack

- **React 18** + **Vite 6** + **TypeScript 5**
- **Tailwind CSS 3** with a custom design system (shadcn/ui-style primitives)
- **TanStack Query v5** for server state, caching, and retries
- **React Router v6** with lazy-loaded routes
- **Zustand** for auth / selected-firm state
- **React Hook Form + Zod** for forms and validation
- **Axios** with JWT attach + refresh-token interceptor
- **Sonner** for toast notifications
- **Recharts** for dashboard charts
- **Framer Motion** for page and hover animations
- **Lucide React** for icons

## Getting started

```bash
npm install
cp .env.example .env   # adjust VITE_API_BASE_URL if needed
npm run dev
```

Dev server runs at <http://localhost:5173> and proxies `/api/*` to `http://localhost:8080`.
Set `VITE_API_BASE_URL` in `.env` to point at a different backend.

```bash
npm run build    # typecheck + production build
npm run preview  # preview production build
```

## Backend integration

Talks to the Spring Boot backend defined in `../backend`:

| Feature             | Path                          |
|---------------------|-------------------------------|
| Auth / refresh      | `/auth/login`, `/auth/refresh`|
| Firm registration   | `/firm-registration`          |
| Client APIs         | `/client/*`                   |
| Firm workspace      | `/firms/*`                    |
| Super admin         | `/super-admin/*`              |
| Notifications       | `/notifications/*`            |
| Public directory    | `/public/*`                   |

All requests go through [`src/services/http.ts`](src/services/http.ts), which:

- Attaches the JWT from local storage on every outbound request
- Auto-refreshes on 401 once, then retries the original call
- Logs every request / response in dev (colored)
- Surfaces backend messages (`ApiResponse.message` / `errors`) as toasts
- Clears auth and redirects to `/login` on terminal auth failure

## Project structure

```
src/
├── components/
│   ├── ui/               # shadcn-style primitives (Button, Card, Dialog, …)
│   ├── navigation/       # Sidebar, Navbar, MobileSidebar, nav config
│   └── shared/           # StatCard, DataTable, FileUpload, MultiFirmSelect, …
├── context/              # Zustand auth store + hydration boundary
├── hooks/                # useAuth, useDebounce
├── layouts/              # PublicLayout, DashboardLayout
├── pages/
│   ├── public/           # Landing
│   ├── auth/             # Login, Register (choice / firm / client)
│   ├── super-admin/      # Dashboard, Registrations, Firms, Clients, Services
│   ├── firm/             # Dashboard, Clients, Documents, Tasks, Filings, Services, Staff
│   ├── client/           # Dashboard, Firms, Documents, Tasks, Filings
│   └── common/           # Profile, NotFound
├── routes/               # ProtectedRoute + role-based redirect
├── services/             # Typed API clients (auth, public, client, firm, …)
├── styles/globals.css    # Tailwind layers + CSS variables
├── types/api.ts          # DTOs / enums mirroring the backend
├── utils/                # cn, logger, storage, format
├── App.tsx               # Route tree (lazy + guarded)
└── main.tsx              # Entry: QueryClient, Router, Toaster
```

## Role-based routing

Routes are guarded by [`ProtectedRoute`](src/routes/protected-route.tsx). After login, users are redirected to:

- `SUPER_ADMIN` → `/admin`
- `CA_ADMIN` / `CA_STAFF` → `/firm`
- `CLIENT` → `/client`

## Error handling

1. **Global interceptor** (in `http.ts`) maps every axios error to a toast with the backend's `message`.
2. **Form validation** uses Zod schemas resolved through React Hook Form and renders inline errors.
3. **Unauthorized** responses trigger one silent refresh; if that fails, the session is cleared and the user is sent to `/login`.
4. **Dev logging** prints `→ METHOD url` / `← METHOD url (status)` with request bodies so you can debug against the backend.

## Theme

Tokens live in `src/styles/globals.css`, colors in `tailwind.config.ts`. Primary = indigo/violet, accent = teal, cards have soft shadows and rounded-2xl corners. Typography uses Inter for body and Poppins for display headings.
