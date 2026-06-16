# FIFA 26 Scheduler — API Endpoints (Screen-wise)

## Base Configuration

| Property | Value |
|---|---|
| Base URL | `https://api.football-data.org/v4` |
| Competition | World Cup (`WC`) |
| Auth Header | `X-Auth-Token: <token>` |
| HTTP Client | Ktor (Android engine) |
| Request Timeout | 15s / Connect 10s / Socket 15s |

---

## Screen 1 — Dashboard Screen

**File:** `feature/dashboard/DashboardScreen.kt`  
**ViewModel:** `DashboardViewModel`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | `status=IN_PLAY` | Live matches banner (polled every 30s) |
| 2 | GET | `/competitions/WC/matches` | `status=PAUSED` | Paused matches (merged with live) |
| 3 | GET | `/competitions/WC/matches` | `dateFrom=today` | Upcoming matches carousel |
| 4 | GET | `/competitions/WC/matches` | `status=FINISHED` | Recent results carousel (last 6, reversed) |
| 5 | GET | `/competitions/WC/scorers` | `limit=20` | Top scorers carousel |
| 6 | GET | `/competitions/WC/teams` | — | Team list for search suggestions & caching |

**Polling:** Live matches re-fetched every **30 seconds** via `startLivePolling()`.

---

## Screen 2 — Upcoming Matches Screen

**File:** `feature/matches/MatchListScreen.kt`  
**ViewModel:** `MatchesViewModel`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | `dateFrom=today` | All scheduled/upcoming matches grouped by date |

---

## Screen 3 — Yesterday Matches Screen

**File:** `feature/matches/MatchListScreen.kt`  
**ViewModel:** `MatchesViewModel`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | `dateFrom=yesterday`, `dateTo=yesterday` | Yesterday's matches |

---

## Screen 4 — All (Past) Matches Screen

**File:** `feature/matches/MatchListScreen.kt`  
**ViewModel:** `MatchesViewModel`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | `status=FINISHED` | All finished matches grouped by date (descending) |

---

## Screen 5 — Standings Screen

**File:** `feature/standings/StandingsScreen.kt`  
**ViewModel:** `StandingsViewModel`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/standings` | — | Group standings table for all groups |

---

## Screen 6 — Knockout Screen

**File:** `feature/knockout/KnockoutScreen.kt`  
**ViewModel:** `KnockoutViewModel`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | — | All matches; filtered by stage (RO32 → RO16 → QF → SF → 3rd Place → Final) |

---

## Screen 7 — Team Profile Screen

**File:** `feature/teamprofile/TeamProfileScreen.kt`  
**ViewModel:** `TeamProfileViewModel`  
**Route Params:** `teamId`, `teamNameFallback`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/standings` | — | Fetch team's group & standing position |
| 2 | GET | `/teams/{teamId}/matches` | `competitions=WC`, `status=FINISHED`, `limit=20` | Recent form (last 5 results) |
| 3 | GET | `/teams/{teamId}/matches` | `competitions=WC`, `status=SCHEDULED`, `limit=20` | Team's upcoming matches |
| 4 | GET | `/competitions/WC/scorers` | `limit=100` | Top scorers; filtered by team nationality |

---

## Screen 8 — Team Matches Screen

**File:** `feature/dashboard/TeamMatchesScreen.kt`  
**ViewModel:** `TeamMatchesViewModel`  
**Route Param:** `teamName`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | `dateFrom=today` | Upcoming matches; filtered client-side for the selected team |

---

## Screen 9 — Live Screen

**File:** `feature/live/LiveScreen.kt` *(if present)*  
**ViewModel:** `LiveViewModel`

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | `status=IN_PLAY` | Live matches (polled every 30s) |
| 2 | GET | `/competitions/WC/matches` | `status=PAUSED` | Paused matches (merged with live) |

**Polling:** Re-fetched every **30 seconds** via `startPolling()`.

---

## Background — Glance Widget (Home Screen Widget)

**File:** `feature/widget/MatchWidget.kt`  
**Worker:** `WidgetRefreshWorker` (WorkManager, every 15 min, requires network)

| # | Method | Endpoint | Parameters | Purpose |
|---|---|---|---|---|
| 1 | GET | `/competitions/WC/matches` | `dateFrom=today`, `dateTo=today` | Today's matches for widget display |
| 2 | GET | `/competitions/WC/matches` | `dateFrom=today` | Upcoming matches for widget |
| 3 | GET | `/competitions/WC/matches` | `status=IN_PLAY` | Live matches for widget live badge |

---

## Endpoint Summary (Deduplicated)

| Endpoint | Variants Used | Screens |
|---|---|---|
| `GET /competitions/WC/matches` | No params, `status`, `dateFrom`, `dateTo` | Dashboard, Upcoming, Yesterday, All Matches, Knockout, Team Matches, Live, Widget |
| `GET /competitions/WC/standings` | — | Standings, Team Profile |
| `GET /competitions/WC/scorers` | `limit=20`, `limit=100` | Dashboard, Team Profile |
| `GET /competitions/WC/teams` | — | Dashboard (search) |
| `GET /teams/{teamId}/matches` | `status=FINISHED`, `status=SCHEDULED` | Team Profile |

---

## Response DTOs

| DTO | Fields | Used By |
|---|---|---|
| `MatchesResponseDto` | matches (id, homeTeam, awayTeam, score, status, stage, utcDate) | All match endpoints |
| `StandingsResponseDto` | standings (group, table: position, team, played, won, draw, lost, GD, points) | Standings, Team Profile |
| `ScorersResponseDto` | scorers (player, team, goals, assists, penalties) | Dashboard, Team Profile |
| `TeamsResponseDto` | teams (id, name, shortName, crest) | Dashboard search |
