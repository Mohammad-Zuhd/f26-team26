
# RecLeague Backend API

## UML Class Diagram

![Class Diagram](../docs/uml-class.png)

# Use Cases → MVC Implementation

RecLeague is a recreational sports application that allows players to discover teams, request membership, and write reviews. Team Captains manage their teams, open spots, rosters, and reviews. SysAdmins manage accounts, moderate content, and view platform statistics.

The application follows the MVC architecture:

**Template (View) → Controller → Service → Repository → Neon PostgreSQL**

The main homepage is `src/main/resources/static/index.html`, served at `/`. Users select their account type to access the relevant application features.

## Customer (Player)

| Use Case | URLs | Controller | Service | Templates |
|---|---|---|---|---|
| US-1 Create / Edit Player Profile | `/player/signup`, `/player/login`, `/player/profile`, `/player/profile/edit` | `mvc/PlayerUiController` | `PlayerService` | `player/profile-form.ftlh`, `player/login.ftlh`, `player/profile.ftlh` |
| US-2 Browse Teams | `GET /player/teams`, `GET /player/teams/{teamId}` | `mvc/PlayerUiController` | `TeamBrowseService` | `player/browse-teams.ftlh`, `player/team-detail.ftlh` |
| US-3 Request to Join a Team | `POST /player/teams/{teamId}/join`, `GET /player/my-teams`, `POST /player/requests/{requestId}/cancel` | `mvc/PlayerUiController` | `RosterService` | `player/team-detail.ftlh`, `player/my-teams.ftlh` |
| US-4 Write / Delete a Team Review | `POST /player/teams/{teamId}/reviews`, `POST /player/reviews/{reviewId}/delete` | `mvc/PlayerUiController` | `ReviewService` | `player/team-detail.ftlh`, `player/my-teams.ftlh` |

All Player pages share `player/layout.ftlh`, which provides navigation and success/error messages.

Errors on Player pages are handled by `mvc/PlayerUiExceptionHandler`, which displays `player/error.ftlh`.

Player information, join requests, and reviews are stored in the Neon PostgreSQL database.

## Provider (Team Captain)

| Use Case | URLs | Controller |
|---|---|---|
| US-5 Create / Manage Teams | `/captains/{id}/teams` | `controller/TeamUiController` |
| US-6 Post Open Spots and Games | `/captains/{id}/spots` | `controller/TeamUiController` |
| US-7 View Roster / Approve or Decline Join Requests | `/captains/{id}/roster` | `controller/TeamUiController` |
| US-8 Reply to Reviews | `/captains/{id}/reviews` | `controller/TeamUiController` |

Team Captain pages use FreeMarker templates:

- `manage-teams.ftlh` — Create, view, update, and delete teams.
- `post-open-spots.ftlh` — Post and manage open spots and games.
- `roster.ftlh` — View team rosters and manage join requests.
- `reviews.ftlh` — View Player reviews and submit Captain replies.

Team Captains can manage their teams through the UI, with changes persisted through the backend services and repositories into Neon PostgreSQL.

### Team Captain Account Management (Supporting US-5)

The Team Captain Portal supports registration, login, profile management, and logout.

| Feature | URL | Controller |
|---|---|---|
| Register Team Captain | `/captain/signup` | `CaptainPortalController` |
| Log In | `/captain/login` | `CaptainPortalController` |
| View / Edit Profile | `/captain/profile` | `CaptainPortalController` |
| Log Out | `/captain/logout` | `CaptainPortalController` |

**MVC Implementation:**

| Layer | Implementation |
|---|---|
| View | `templates/captain/portal.ftlh` |
| Controller | `controller/CaptainPortalController.java` |
| Service | `service/TeamCaptainService.java` |
| Repository | `repository/TeamCaptainRepository.java` |
| Database | Neon PostgreSQL |

**Team Captain Registration**

A new Team Captain registers using:

- Name
- Email
- Password

The registration information is saved in the database. The Captain Portal registration does not require creating a team at signup.

**Team Captain Login**

The Team Captain enters a registered email and password.

The application uses `TeamCaptainService.authenticate()` to validate the credentials against stored account information.

If authentication succeeds:

1. The Captain's ID is stored in the HTTP session.
2. The application redirects to `/captain/profile`.
3. The Captain can view their profile and navigate to team management features.

Invalid credentials are rejected.

**Team Captain Profile**

The Captain can view and update their profile information. Changes are saved in the database and remain available when the profile is reopened.

**Team Captain Logout**

The Captain can select Log Out, which ends the Captain Portal session and redirects to the RecLeague homepage.

**Team Captain Navigation**

The Captain Portal includes:

- My Teams
- Open Spots
- Roster
- Reviews
- My Profile
- Log Out

The existing team management routes remain part of the implementation. Session authentication for the new Captain Portal and authorization of individual team-management routes should be verified separately.

## SysAdmin

The SysAdmin workflow supports account registration and login in addition to the four administrative use cases: managing user access, moderating team listings, moderating reviews, and viewing platform usage statistics.

### SysAdmin Account Registration and Login

| **Feature** | **URL** | **Controller** |
| --- | --- | --- |
| Register SysAdmin | `/admin/signup` | `SysAdminPortalController` |
| Log In | `/admin/login` | `SysAdminPortalController` |
| Log Out | `/admin/logout` | `SysAdminPortalController` |
| SysAdmin Dashboard | `/sysadmin/index.html` | Static SysAdmin interface |

**Authentication MVC Implementation:**

| **Layer** | **Implementation** |
| --- | --- |
| View | `templates/admin/portal.ftlh` |
| Controller | `controller/SysAdminPortalController.java` |
| Service | `service/SysAdminAccountService.java` |
| Repository | `repository/SysAdminAccountRepository.java` |
| Entity | `entity/SysAdminAccount.java` |
| Database | Neon PostgreSQL |

A new SysAdmin registers using a name, email, and password. The password is encoded before it is stored in the database.

During login, `SysAdminAccountService.authenticate()` checks the submitted email and password against the stored SysAdmin account.

If authentication succeeds:

1. The SysAdmin ID is stored in the HTTP session.
2. The application redirects to `/sysadmin/index.html`.
3. The SysAdmin can access the administrative dashboard and its four administrative pages.

Invalid credentials are rejected with an error message.

### SysAdmin Administrative Use Cases

| **Use Case** | **Page** | **Controller** | **Service** |
| --- | --- | --- | --- |
| Manage User Access | `static/sysadmin/users.html` | `SysAdminController` | `SysAdminService` |
| Moderate Services | `static/sysadmin/services.html` | `SysAdminController` | `SysAdminService` |
| Moderate Reviews | `static/sysadmin/reviews.html` | `SysAdminController` | `SysAdminService` |
| View Usage Statistics | `static/sysadmin/statistics.html` | `SysAdminController` | `SysAdminService` |

The SysAdmin dashboard is available at `static/sysadmin/index.html`.

All four SysAdmin pages include navigation between the Dashboard, Users, Services, Reviews, and Statistics pages.

**Manage User Access**

The Users page loads Player and Team Captain accounts from the backend. A SysAdmin can activate, suspend, or remove accounts. Status changes are stored in PostgreSQL and remain after the page is refreshed.

**Moderate Services**

The Services page retrieves team listings from the database. A SysAdmin can review stored team listings and remove inappropriate, misleading, or inactive listings.

**Moderate Reviews**

The Reviews page retrieves Player reviews from the database. A SysAdmin can review and remove inappropriate or misleading reviews.

**View Usage Statistics**

The Statistics page retrieves current application totals from the backend, including:

- Total registered users
- Players
- Team Captains
- Teams
- Reviews

The displayed values are calculated from the current Neon PostgreSQL database records.

# API Overview

**Version:** 1.0  
**Last Updated:** December 8, 2026  
**Framework:** Spring Boot 4.1.1 / Java 25

**Base URL:**

- Local: http://localhost:8080/api
- Production: https://recleague-api.onrender.com/api

RecLeague lets Players find and join recreational sports teams, while Team Captains manage teams, open spots, rosters, and reviews.

API requests and responses use JSON, and request bodies are validated. Common error codes include `400 Bad Request` for invalid input and `404 Not Found` for missing resources. These are typical responses and not an exhaustive list of possible errors.

## Profile and Team Management

| Method | Path | Purpose | Response Code | Error Codes |
|---|---|---|---|---|
| `GET` | `/api/players` | List players | `200 OK` | — |
| `POST` | `/api/players` | Register a player profile | `201 Created` | `400` |
| `GET` | `/api/players/{id}` | View a player profile | `200 OK` | `404` |
| `PUT` | `/api/players/{id}` | Update a player profile | `200 OK` | `400, 404` |
| `POST` | `/api/team-captains` | Register a team captain profile | `201 Created` | `400` |
| `GET` | `/api/team-captains/{id}` | View a team captain profile | `200 OK` | `404` |
| `PUT` | `/api/team-captains/{id}` | Update a team captain profile | `200 OK` | `400, 404` |
| `POST` | `/api/team-captains/{id}/teams` | Create a team | `201 Created` | `400, 404` |
| `GET` | `/api/team-captains/{id}/teams` | View the Captain's teams | `200 OK` | `404` |
| `PUT` | `/api/team-captains/{id}/teams/{teamId}` | Update a team | `200 OK` | `400, 404` |
| `DELETE` | `/api/team-captains/{id}/teams/{teamId}` | Delete a team and associated data | `204 No Content` | `404` |

### Example Team Captain Registration Request

```http
POST /api/team-captains
Content-Type: application/json

{
  "name": "Test Captain",
  "email": "captain.recleague.test@example.com",
  "password": "example-test-password-123",
  "teamName": "Saiyans"
}
```

This example demonstrates the existing REST API request format, which includes the legacy `teamName` field. The new Captain Portal signup form only asks for name, email, and password.

Example response (`201 Created`):

```json
{
  "id": 1,
  "name": "Test Captain",
  "email": "captain.recleague.test@example.com",
  "teamName": "Saiyans"
}
```

### Example Player Registration Request

```http
POST /api/players
Content-Type: application/json

{
  "name": "Daniel Brown",
  "email": "daniel.brown.reviews@example.com",
  "location": "Greensboro, NC",
  "preferredSports": "Basketball",
  "skillLevel": "Intermediate",
  "availability": "Weekends"
}
```

### Example Team Request

```http
POST /api/team-captains/1/teams
Content-Type: application/json

{
  "teamName": "Saiyans",
  "sport": "Basketball",
  "skillLevel": "Advanced",
  "location": "Greensboro, NC",
  "schedule": "Sunday at 4 PM",
  "description": "Competitive basketball team looking for experienced players."
}
```

## Open Spots and Roster

| Method | Path | Purpose | Response Code | Error Codes |
|---|---|---|---|---|
| `POST` | `/api/team-captains/{id}/teams/{teamId}/spots` | Post an open spot | `201 Created` | `400, 404` |
| `GET` | `/api/team-captains/{id}/teams/{teamId}/spots` | View open spots | `200 OK` | `404` |
| `PUT` | `/api/team-captains/{id}/teams/{teamId}/spots/{spotId}` | Update an open spot | `200 OK` | `400, 404` |
| `PATCH` | `/api/team-captains/{id}/teams/{teamId}/spots/{spotId}/close` | Close an open spot | `200 OK` | `404` |
| `POST` | `/api/players/{playerId}/teams/{teamId}/join-requests` | Request to join a team | `201 Created` | `400, 404` |
| `GET` | `/api/players/{playerId}/join-requests` | View my join requests | `200 OK` | `404` |
| `DELETE` | `/api/players/{playerId}/join-requests/{requestId}` | Cancel a pending join request | `204 No Content` | `404, 409` |
| `GET` | `/api/team-captains/{id}/teams/{teamId}/join-requests` | View pending join requests | `200 OK` | `404` |
| `GET` | `/api/team-captains/{id}/teams/{teamId}/roster` | View approved roster | `200 OK` | `404` |
| `PATCH` | `/api/team-captains/{id}/teams/{teamId}/join-requests/{requestId}/approve` | Approve join request | `200 OK` | `400, 404` |
| `PATCH` | `/api/team-captains/{id}/teams/{teamId}/join-requests/{requestId}/decline` | Decline join request | `200 OK` | `400, 404` |

`gameDate` uses `YYYY-MM-DD`, and `gameTime` uses local 24-hour time such as `16:00:00`.

Join requests start as `PENDING`.

Approval changes the status to `APPROVED`, which also represents roster membership.

The Team Captain can instead mark a request as `DECLINED`.

A Player can cancel their own request only while it is still `PENDING`. Cancelling an approved or declined request returns `409 Conflict`.

### Example Open Spot Request

```http
POST /api/team-captains/1/teams/1/spots
Content-Type: application/json

{
  "spotType": "Point Guard",
  "availableSpots": 2,
  "gameDate": "2026-11-01",
  "gameTime": "16:00:00",
  "location": "Greensboro, NC",
  "description": "Looking for experienced players."
}
```

### Example Join Request

```http
POST /api/players/1/teams/1/join-requests
Content-Type: application/json

{
  "preferredPosition": "Point Guard"
}
```

## Reviews

| Method | Path | Purpose | Response Code | Error Codes |
|---|---|---|---|---|
| `POST` | `/api/players/{playerId}/teams/{teamId}/reviews` | Submit a team review | `201 Created` | `400, 404` |
| `GET` | `/api/teams/{teamId}/reviews` | View a team's reviews | `200 OK` | `404` |
| `PATCH` | `/api/team-captains/{id}/teams/{teamId}/reviews/{reviewId}/reply` | Reply to a review | `200 OK` | `400, 404` |
| `GET` | `/api/players/{playerId}/reviews` | View reviews I've written | `200 OK` | `404` |
| `PUT` | `/api/players/{playerId}/reviews/{reviewId}` | Edit my review | `200 OK` | `400, 404` |
| `DELETE` | `/api/players/{playerId}/reviews/{reviewId}` | Delete my review | `204 No Content` | `404` |

Only an active Player with an approved join request for that team can submit a review in the current implementation.

Ratings are from 1 to 5.

Players can view, edit, or delete their own reviews.

### Example Review Request

```http
POST /api/players/1/teams/1/reviews
Content-Type: application/json

{
  "rating": 5,
  "comment": "Great basketball team! Everyone is friendly and organized."
}
```

### Example Captain Reply Request

```http
PATCH /api/team-captains/1/teams/1/reviews/1/reply
Content-Type: application/json

{
  "captainReply": "Thank you for your review! We're glad you enjoyed playing with us."
}
```

Example response (`200 OK`):

```json
{
  "id": 1,
  "playerId": 1,
  "playerName": "Daniel Brown",
  "teamId": 1,
  "rating": 5,
  "comment": "Great basketball team! Everyone is friendly and organized.",
  "reviewDate": "2026-10-21",
  "captainReply": "Thank you for your review! We're glad you enjoyed playing with us."
}
```

### Example Review Update Request

```http
PUT /api/players/1/reviews/1
Content-Type: application/json

{
  "rating": 4,
  "comment": "Great team, but games sometimes start late."
}
```

## SysAdmin

The SysAdmin endpoints allow administrators to manage user access, moderate teams and reviews, and view platform usage statistics.

| Method | Path | Purpose | Response Code | Error Codes |
|---|---|---|---|---|
| `GET` | `/api/sysadmin/players` | View all Player accounts | `200 OK` | — |
| `GET` | `/api/sysadmin/captains` | View all Team Captain accounts | `200 OK` | — |
| `PUT` | `/api/sysadmin/players/{id}/status?status={status}` | Activate or suspend a Player account | `200 OK` | `400, 404` |
| `PUT` | `/api/sysadmin/captains/{id}/status?status={status}` | Activate or suspend a Team Captain account | `200 OK` | `400, 404` |
| `DELETE` | `/api/sysadmin/players/{id}` | Remove a Player account and associated data | `204 No Content` | `404` |
| `DELETE` | `/api/sysadmin/captains/{id}` | Remove a Team Captain account and associated teams | `204 No Content` | `404` |
| `GET` | `/api/sysadmin/teams` | View all team listings | `200 OK` | — |
| `DELETE` | `/api/sysadmin/teams/{id}` | Remove a team and associated data | `204 No Content` | `404` |
| `GET` | `/api/sysadmin/reviews` | View all reviews | `200 OK` | — |
| `DELETE` | `/api/sysadmin/reviews/{id}` | Remove a review | `204 No Content` | `404` |
| `GET` | `/api/sysadmin/statistics` | View platform usage statistics | `200 OK` | — |

Account status can be set to `ACTIVE` or `SUSPENDED`. Other values return `400 Bad Request`.

When a Player is removed, associated reviews and join requests are also removed.

When a team or Team Captain is removed, associated team data is cleaned up before deletion.

### Example SysAdmin Status Update

```http
PUT /api/sysadmin/players/1/status?status=SUSPENDED
```

Example response (`200 OK`):

```json
{
  "id": 1,
  "name": "Test Player",
  "email": "testplayer@example.com",
  "location": "Greensboro",
  "preferredSports": "Soccer",
  "skillLevel": "Beginner",
  "availability": "Weekends",
  "accountStatus": "SUSPENDED"
}
```

### Example Usage Statistics

```http
GET /api/sysadmin/statistics
```

Example response (`200 OK`):

```json
{
  "players": 1,
  "teamCaptains": 0,
  "totalUsers": 1,
  "teams": 0,
  "reviews": 0
}
```

## Status Code Reference

| Code | Meaning |
|---|---|
| `200 OK` | Success with response body |
| `201 Created` | New resource created |
| `204 No Content` | Successful deletion |
| `400 Bad Request` | Invalid input |
| `404 Not Found` | Missing resource |
| `409 Conflict` | Request conflicts with current resource state |

# Testing and Deployment

The RecLeague API runs in Docker on Render and uses Neon PostgreSQL for persistent database storage.

**Local application:** http://localhost:8080

**Live application:** https://recleague-api.onrender.com

The application is built using Spring Boot 4.1.1 and Java 25.

To run the Maven tests locally:

```powershell
.\mvnw.cmd clean test
```

The application requires valid database connection settings supplied through environment variables.

The final project requirements test plan is available at:

`../docs/RecLeagueTestingPlan.md`

The Software Requirements Specification is available at:

`../docs/RecLeagueSRS.md`

The UML class diagram is available at:

`../docs/uml-class.png`

The final presentation demonstrates the Player, Team Captain, and SysAdmin workflows and shows that application data is saved and retrieved using the database.
