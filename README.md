# WorkBoard

A Trello-style project management tool with boards, lists, cards and drag-and-drop.

**Live demo:** _add your Vercel link after deployment_

## Features

- Sign up and log in (BCrypt password hashes, JWT)
- Boards, lists and cards, saved in PostgreSQL
- Drag cards within and between lists, and reorder lists
- Card descriptions and due dates
- Role-based access: owner, member, viewer
- AI board summary using Google Gemini

## Roles

Roles apply per board and are checked on the server.

| Action | Owner | Member | Viewer |
|---|---|---|---|
| View board, members and AI summary | Yes | Yes | Yes |
| Add, edit, move and delete lists and cards | Yes | Yes | No |
| Manage members and delete the board | Yes | No | No |

## Tech stack

- **Frontend:** React, TypeScript, Vite, dnd-kit
- **Backend:** Java 21, Spring Boot 4, Spring Security
- **Database:** PostgreSQL, Flyway migrations
- **Hosting:** Vercel, Render (Docker), Neon

## Run locally

You need Java 21 or newer, Node.js and PostgreSQL. Create a database named `workboard`.

**Backend** (PowerShell):

```powershell
cd backend
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET="a-random-text-of-at-least-32-characters"
$env:GEMINI_API_KEY="your_key"   # optional, for the AI summary
.\mvnw.cmd spring-boot:run
```

**Frontend** (second terminal):

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Flyway creates the tables on first start.

## Environment variables

| Variable | Used by | Purpose |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Backend | Database connection |
| `JWT_SECRET` | Backend | Signs login tokens |
| `GEMINI_API_KEY` | Backend | AI summary |
| `GEMINI_MODEL` | Backend | Optional model override |
| `APP_CORS_ORIGIN` | Backend | Allowed frontend URL |
| `VITE_API_URL` | Frontend | Backend URL |

## Deployment

1. Create a PostgreSQL database on Neon.
2. Deploy `backend` to Render using its Dockerfile, with the backend variables.
3. Deploy `frontend` to Vercel with `VITE_API_URL`.
4. Set `APP_CORS_ORIGIN` on Render to the Vercel URL.

## Limitations

- Other users' changes appear after a refresh.
- No password reset or email invitations; invitees must sign up first.
- Free hosting can be slow on the first request.
- AI summaries send list titles, card titles and due dates to Google.