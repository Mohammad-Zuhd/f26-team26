**Project Name:** RecLeague \
**Version:** 1.0 \
**Date:** 2026-12-08 \
**Purpose:** Requirements test plan for the RecLeague application. Each scenario walks through the UI, and every step that saves data can be confirmed in the Neon `players`, `teams`, `open_spots`, `join_requests`, and `reviews` tables.

## Actors

- Provider P: Team Captain who manages a recreational sports team
- Customer C: Player looking for a team to join
- Service S: Team with open roster spots, posted by a Team Captain
- SysAdmin A: Platform administrator

## Use Cases

#### 1. Provider: US-5 — Create and manage team profile, US-6 — Post open spots and games

1. Provider P1 opens the RecLeague home page and selects **Team Captain → Manage Teams**.
2. P1 creates a new team S1 (name, sport, skill level, location, schedule, description).
3. P1 edits S1 to change its schedule.
4. P1 opens **Open Spots & Games** and posts an open spot for S1 (spot type, number of spots, game date, time, location).
5. P1 posts a game for S1.
6. P1 returns to the home page.

#### 2. Customer: US-1 — Create and manage player profile

1. Customer C1 opens the home page and selects **Player → Create Player Profile**.
2. C1 submits the form with a blank name and an invalid email and sees an error message under each field.
3. C1 fills in name, email, location, preferred sports, skill level, and availability and saves. C1 lands on **My Profile** with the saved data.
4. C1 selects **Edit Profile**, changes skill level and availability, and saves.
5. C1 refreshes the page and the changes are still shown (and appear in the Neon `players` table).
6. C1 logs out.

#### 3. Customer: US-2 — Browse teams with open roster spots

1. Customer C1 selects **Find My Profile**, enters their email, and logs in.
2. C1 opens **Browse Teams** and sees only teams with open spots, including S1.
3. C1 filters by sport, then by skill level, then types part of a location and a schedule day.
4. C1 applies a filter no team matches and sees "No teams match your filters".
5. C1 selects **Clear**, then **View Team** on S1 to see its details, captain, open spots, and reviews.

#### 4. Customer: US-3 — Request to join a team

1. Customer C1, viewing S1, enters a preferred position and selects **Request to Join**.
2. C1 lands on **My Teams** and sees S1 listed as **Pending**.
3. C1 returns to S1 and sees "Your request is waiting for the captain" (a second request is not allowed).
4. C1 logs out.

#### 5. Provider: US-7 — View roster and manage join requests

1. Provider P1 opens **Team Roster** and selects team S1.
2. P1 sees C1's pending request with C1's preferred position and skill level.
3. P1 approves C1's request. C1 now appears on S1's roster as **Approved**.

#### 6. Customer: US-3 (approved) — Team appears in my list, US-4 — Write a review

1. Customer C1 logs in and opens **My Teams**. S1 now shows **On the roster**.
2. C1 selects **Review Team**, picks a rating, writes a comment about organization and competitiveness, and selects **Post Review**.
3. The review R1 appears under **Player Reviews** on S1's page, visible to all players.
4. Customer C2 (logged out) opens S1 from **Browse Teams** and sees review R1.

#### 7. Provider: US-8 — Reply to reviews

1. Provider P1 opens **Reviews** and selects team S1.
2. P1 replies to review R1.
3. Customer C1 opens S1 (or **My Teams → My Reviews**) and sees the captain's reply under R1.

#### 8. SysAdmin: Manage user access, Moderate services, Moderate reviews, View usage statistics

1. SysAdmin A1 opens the SysAdmin home page.
2. A1 opens **Users**, views player and team captain accounts, and suspends a test player C3.
3. C3 tries to log in with **Find My Profile** and is told the account is suspended.
4. A1 opens **Services** and removes an inappropriate team listing.
5. A1 opens **Reviews** and removes an inappropriate review.
6. A1 opens **Statistics** and views the totals for users, players, team captains, teams, and reviews.

## CROSS-CUTTING TEST SCENARIOS (Non-Functional Requirements)

### Performance Requirements

**Scenario P1: Browse Teams page response time < 2 seconds**

- **Setup:** Server under typical load
- **Steps:**
  1. Measure response time for the **Browse Teams** page load with 3+ team captains and 10+ teams with open spots
  2. Repeat 10 times
- **Expected Outcome:** 95% of requests ≤ 2 seconds

**Scenario P2: Team details page with reviews loads < 2 seconds**

- **Setup:** Server under typical load, one team with 5 open spots and 10 reviews
- **Steps:**
  1. Measure response time for loading that team's **View Team** page
  2. Repeat 10 times
- **Expected Outcome:** 95% of requests ≤ 2 seconds

### Security & Privacy Requirements

**Scenario S1: A player can only change their own profile, requests, and reviews**

- **Setup:** Players C1 and C2 each have a profile, a pending join request, and a review.
- **Steps:**
  1. C1 logs in.
  2. C1 sends a cancel request for C2's join request ID and a delete request for C2's review ID (by editing the form or URL).
  3. Observe the response.
- **Expected Outcome:**
  - The action is refused with a "not found for this player" message.
  - C2's request and review are unchanged in the database.
  - The profile page always uses the logged-in player's ID from the session, never an ID from the form.

**Scenario S2: Only roster members can review a team; suspended players cannot act**

- **Setup:** C1 is not on team S2's roster. C3 is suspended by the SysAdmin.
- **Steps:**
  1. C1 tries to post a review to S2 (by sending the review form directly).
  2. C3 tries to log in.
- **Expected Outcome:**
  - C1's review is refused: "Only approved team members can write reviews."
  - C3 is not logged in and sees the suspended-account message.
  - The database password is stored in an environment variable, not in the repository.

### Usability Requirements

**Scenario U1: A new player creates a profile and requests to join a team within 5 minutes**

- **Setup:** New player participates in hallway testing with a facilitator observing.
- **Steps:**
  1. New player opens the home page and creates a profile.
  2. Player browses teams, filters by sport, and opens a team.
  3. Player requests to join the team.
  4. Record the time from the home page to seeing the request as **Pending**.
- **Expected Outcome:**
  - Time to complete is ≤ 5 minutes.
  - The player never sees a stack trace or blank page.

**Scenario U2: Clear feedback for invalid input and missing data**

- **Setup:** Any player.
- **Steps:**
  1. Submit the profile form with a blank name and an invalid email.
  2. Open a team that does not exist (`/player/teams/9999`) and one with a non-numeric ID (`/player/teams/abc`).
  3. Request to join a team twice.
- **Expected Outcome:**
  - Each field shows its own error message and the typed values are kept.
  - Missing or invalid teams show a friendly error page with links back.
  - The second join request shows "already has a pending request or membership."