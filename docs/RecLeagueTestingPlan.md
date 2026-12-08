
# RecLeague — Final Requirements Testing Plan

**Project Name:** RecLeague  
**Version:** 1.0  
**Date:** 2026-12-08  
**Purpose:** Verify the final RecLeague features through UI-based scenarios for the Player, Team Captain, and SysAdmin actors. Each scenario lists actions and expected results. Saved records can be checked by reopening the relevant page and, where necessary, examining the Neon PostgreSQL database.

## Actors and Test Data

- **Customer C1:** A Player who creates a profile, finds a team, requests to join, and writes a review.
- **Customer C2:** A separate test Player used for a declined request or additional review checks.
- **Customer C3:** A disposable test Player used to check account suspension.
- **Provider P1:** A registered Team Captain who manages teams, openings, requests, and reviews.
- **Service S1:** Greensboro FC, an existing soccer team with open roster spots, used for the presentation.
- **Service S2:** A disposable team, created only when testing team deletion or other destructive actions.
- **SysAdmin A1:** A platform administrator who manages users, listings, reviews, and statistics.

**Presentation setup:** Keep Greensboro FC available for the live demonstration. Goran can create C1 and request to join S1 first; the Team Captain can then approve the request. Use separate test records for decline, delete, and suspension operations so the main demo team and its pending backup request are preserved. The team should confirm the working SysAdmin access route before presenting.

## Functional Test Scenarios

### 1. Customer — US-1: Create and Manage Player Profile

1. C1 opens the RecLeague homepage, selects **Player** as the account type, and clicks **Create an Account**.
2. C1 submits a blank name or invalid email to test input validation.
3. C1 enters a valid name, email, location, preferred sports, skill level, and availability, then saves the profile.
4. **Expected:** The saved profile appears in the Player interface.
5. C1 opens **Edit Profile**, changes skill level or availability, and saves.
6. C1 refreshes the profile page or signs in again using the registered email.
7. **Expected:** The updated profile remains visible; the corresponding data is stored in the Neon `players` table.

### 2. Customer — US-2: Browse Teams with Available Openings

1. C1 signs in to the Player interface and opens **Browse Teams**.
2. C1 locates **Greensboro FC (S1)** and views its sport, skill level, location, schedule, and available spots.
3. C1 tests the supported filters for sport, skill level, location, and schedule.
4. C1 applies filters that produce no matching teams and observes the empty-results message.
5. C1 clears the filters, chooses **View Team** for S1, and examines the team details, openings, and reviews.
6. **Expected:** Search and filters update the displayed results; S1's stored details are retrieved correctly.

### 3. Customer — US-3: Request to Join a Team

1. C1 opens the details page for Greensboro FC.
2. C1 enters a preferred position and selects **Request to Join**.
3. **Expected:** The request appears as **Pending** in C1's team/request view and is stored in the Neon `join_requests` table.
4. C1 revisits the team page and attempts to submit the same request again.
5. **Expected:** The system prevents a duplicate pending request or membership.

### 4. Provider — US-5: Manage Teams; US-6: Manage Open Spots and Games

1. P1 opens the homepage, selects **Team Captain**, logs in using the registered email and password, and opens **My Teams**.
2. P1 opens **My Profile** to view and, if needed, update the Captain's account details.
3. P1 opens **My Teams** and verifies that Greensboro FC appears with its saved information.
4. P1 demonstrates creating a team or uses disposable team S2; P1 edits its name, schedule, or description and saves.
5. **Expected:** The changes remain visible after refreshing and are reflected in the Neon `teams` table.
6. P1 opens **Open Spots** and posts an opening or game for a test team, entering the supported spot type, number of places, date, time, and location.
7. P1 edits the posting and verifies that the updated details are displayed after refreshing.
8. P1 demonstrates removing a disposable posting and, if needed, deleting disposable team S2 using the confirmation process.
9. **Expected:** Created or edited posts appear correctly in the Neon `open_spots` table, and deleted test records no longer appear. **Do not delete Greensboro FC.**

### 5. Provider — US-7: View Roster and Manage Join Requests

1. P1 opens **Roster**, selects Greensboro FC, and locates C1's pending request.
2. P1 checks the Player's name, preferred position, and available profile information.
3. P1 selects **Approve** for C1.
4. **Expected:** C1 moves into the approved roster, and the membership status is saved.
5. A separate test Player C2 requests to join S1; P1 selects **Decline** for C2.
6. **Expected:** C2 is not added to the approved roster, and the request status reflects the decision.

### 6. Customer — US-3 and US-4: View Membership and Write a Review

1. After approval, C1 signs in to the Player interface and opens **My Teams**.
2. **Expected:** Greensboro FC shows C1 as an approved member or on the roster.
3. C1 opens the available review form for Greensboro FC, chooses a rating, writes a comment, and selects **Post Review**.
4. **Expected:** Review R1 appears in the team's reviews and is stored in the Neon `reviews` table.
5. C1 refreshes the page; another Player views S1 and confirms that R1 is still visible.

### 7. Provider — US-8: Reply to Player Reviews

1. P1 signs in and opens **Reviews**.
2. P1 selects Greensboro FC and locates review R1.
3. P1 enters a response and submits it.
4. **Expected:** The response appears with R1 and remains visible after refreshing.
5. C1 opens the review from the Player interface and verifies that the Captain's reply is displayed.

### 8. SysAdmin — Register/Login, Manage Accounts, Moderate Listings and Reviews, View Statistics

1. A1 opens the RecLeague homepage, selects **SysAdmin**, and creates a SysAdmin account using a name, email, and password.
2. **Expected:** The SysAdmin account is saved and A1 is redirected to the SysAdmin dashboard.
3. A1 logs out, returns to the homepage, selects **SysAdmin**, and logs in using the registered email and password.
4. **Expected:** A1 is authenticated and redirected to the SysAdmin dashboard.
5. A1 opens **Users** and views the stored Player and Team Captain accounts.
6. A1 changes a disposable test Player's account status to **Suspended** and refreshes the page.
7. **Expected:** The suspended status remains after refreshing, showing that the change was saved in the database.
8. A1 changes the disposable Player back to **Active** so the account can still be used for testing.
9. A1 opens **Services** and confirms that stored team listings, including the test team, are loaded from the database.
10. A1 may remove a disposable inappropriate team listing if one is available.
11. **Expected:** Removed listings no longer appear after refreshing.
12. A1 opens **Reviews** and confirms that stored Player reviews are loaded from the database.
13. A1 may remove a disposable inappropriate review if one is available.
14. **Expected:** Removed reviews no longer appear after refreshing.
15. A1 opens **Statistics** and views the current totals for registered users, Players, Team Captains, teams, and reviews.
16. A1 selects **Refresh Statistics**.
17. **Expected:** The statistics reflect the current records stored in the application database.

**Presentation Safety:** Do not remove Greensboro FC, the main presentation review, or any account needed for the final demonstration. Use disposable test records for destructive moderation tests.

## Cross-Cutting Test Scenarios (Non-Functional Requirements)

The following are **test cases and expected outcomes**, not claims that measurements or security checks have already passed. Record the actual result when each test is executed.

### Performance Requirements

**Scenario P1: Browse Teams response time**

- **Setup:** Server under typical load with multiple teams and open spots; exclude a cold start from normal-load measurements.
- **Steps:** Load **Browse Teams** 10 times and record each response time.
- **Expected Outcome:** At least 95% of measured requests take 2 seconds or less.
- **Actual Result:** To be recorded after testing.

**Scenario P2: Team details and reviews response time**

- **Setup:** A test team with multiple openings and reviews.
- **Steps:** Open **View Team** 10 times and record the response times.
- **Expected Outcome:** At least 95% of measured requests take 2 seconds or less.
- **Actual Result:** To be recorded after testing.

### Security and Privacy Requirements

**Scenario S1: Player account and data ownership**

- **Setup:** Two separate Player accounts, C1 and C2, with their own requests and reviews.
- **Steps:** Sign in as C1 and attempt, using supported request endpoints, to alter or remove data belonging to C2.
- **Expected Outcome:** Unauthorized changes are rejected; C2's data remains unchanged; the application uses the authenticated account identity for protected actions.
- **Actual Result:** To be recorded after testing. If an action is not implemented, mark it **Not Applicable** rather than claiming it passed.

**Scenario S2: Review eligibility, suspension, and secret handling**

- **Setup:** C1 is not an approved member of S2; C3 is a disposable suspended account.
- **Steps:** Attempt to submit a review for S2 as C1; attempt to access the system as C3; check that database credentials are supplied through environment variables rather than committed source files.
- **Expected Outcome:** Unapproved Players cannot review a team; suspended accounts are restricted according to the implemented rules; database secrets are not present in Git.
- **Actual Result:** To be recorded after testing.

### Usability Requirements

**Scenario U1: Register and request to join within 5 minutes**

- **Setup:** A new test Player and a team with available spots.
- **Steps:** Time the process from opening the homepage through registration, browsing teams, and receiving a **Pending** join-request status.
- **Expected Outcome:** The workflow can be completed in 5 minutes or less without a broken or blank page.
- **Actual Result:** To be recorded after testing.

**Scenario U2: Helpful errors for invalid inputs and missing teams**

- **Setup:** A test Player.
- **Steps:** Submit an incomplete profile form; try a missing team URL and an invalid team ID; attempt a duplicate join request.
- **Expected Outcome:** The application handles invalid data and missing records without crashing, and gives the Player understandable feedback.
- **Actual Result:** To be recorded after testing.

## Presentation Checklist (8 Minutes Total)

1. **Player (Goran):** Register a new Player, browse Greensboro FC, and request to join.
2. **Team Captain (Mohammad):** Log in, show profile/team, open spots, and approve the new request.
3. **Player and Captain:** Demonstrate a review from an approved Player and the Captain's response.
SysAdmin (Faiyha): Log in from the main RecLeague homepage, open the SysAdmin dashboard, demonstrate user management, team-listing moderation, review moderation, and usage statistics.
5. **Persistence:** Refresh representative pages to show that changes remain saved.

**Note:** Run longer edit/delete, negative-input, performance, and security tests separately as needed. Use disposable records for destructive tests. All scenarios should be checked against the implemented application before marking them as passed.
