
# Requirements – RecLeague

**Project Name:** RecLeague

**Team:** Mohammad Zuhd - Provider, Goran Ali - Customer, Faiyha Dafalla - SysAdmin

**Course:** CSC 340

**Version:** 1.2  
**Date:** 2026-12-08

---

## 1. Overview

**Vision.** RecLeague is an app designed to help players find and join local recreational sports teams and help teams find substitute players when needed. The system supports players looking for teams based on sport, skill level, location, and availability, as well as team captains who want to manage their teams and fill open roster spots.

**Glossary:** Terms used in the project

- **Player:** A person who uses RecLeague to find and join recreational sports teams.
- **Team Captain:** A person who manages a team and looks for players to fill open roster spots.
- **Team Profile:** Information about a recreational team, including its sport, skill level, location, and schedule.
- **Roster:** A list of players who are members of a team.
- **Roster Spot:** An available position on a team that a player can request to join.
- **Substitute Player:** A player who fills an open spot for a team when needed.
- **Join Request:** A request submitted by a player to become a member of a team.
- **Review:** A rating and comment submitted by a player about a team.

**Primary Users and Roles:**

- **Customer (Player):** Create a player profile, browse available teams, request to join teams, and write reviews.
- **Provider (Team Captain):** Manage a Captain account, create and manage teams, post open spots and games, manage join requests, and reply to reviews.
- **SysAdmin:** Manage user access, moderate content, and monitor platform activity.

**Scope (this semester):**

- Player profiles and profile updates
- Team Captain registration, login, and profile management
- Search and browse teams by sport, skill level, location, and schedule
- Team creation, editing, and deletion
- Team roster management
- Requests to join teams
- Games and substitute player postings
- Player reviews and Captain responses
- User and content management
- Platform usage statistics
- Persistent storage of application data

**Out of scope (deferred):**

Additional features beyond the defined user stories are not required for this iteration.


---

## 2. Functional Requirements (User Stories)

### 2.1 Customer (Player) Stories

**US-1 - Create and manage player profile**

*Story:* As a player, I want to create and update my profile with my location, preferred sports, skill level, and availability so that captains can tell whether I am a good fit for their team.

*Acceptance:*

```text
Scenario: Create a player profile
  Given I am a new player
  When I enter my name, email, location, preferred sports, skill level, and availability
  Then my profile should be saved
  And I should be able to view my saved profile
  And team captains should be able to view the relevant player information
```

```text
Scenario: Update a player profile
  Given I have an existing player profile
  When I change my skill level or availability
  Then my updated information should be saved
  And the changes should be reflected anywhere my profile is shown
```

```text
Scenario: Find an existing player profile
  Given I have already registered as a player
  When I enter my registered email using the Player login
  Then I should be able to access my existing profile
```

**US-2 - Browse teams with open roster spots**

*Story:* As a player, I want to browse teams with open roster spots filtered by sport, skill level, location, and schedule so that I only see teams I could realistically join.

*Acceptance:*

```text
Scenario: Browse teams by filter
  Given I am using the Player interface
  When I select a sport, skill level, location, and schedule
  Then I should see a list of teams with open roster spots matching those filters
  And each team should display its sport, skill level, location, and schedule
```

```text
Scenario: No teams match the selected filters
  Given I am browsing available teams
  When I apply filters that no team matches
  Then I should see a message telling me no teams were found
```

```text
Scenario: View team details
  Given I am browsing available teams
  When I select View Team
  Then I should see the team's information
  And I should be able to view its available spots and reviews
```

**US-3 - Request to join a team**

*Story:* As a player, I want to request to join a team with an open roster spot so that I can be added to the roster once the captain approves me.

*Acceptance:*

```text
Scenario: Request to join a team
  Given I have a player profile
  And I am viewing a team with an open roster spot
  When I submit a request to join that team
  Then my request should be sent to the team captain
  And I should see the request listed as pending
```

```text
Scenario: Captain approves my request
  Given I have a pending request to join a team
  When the team captain approves my request
  Then I should be added to that team's roster
  And the team should appear in my list of teams
```

```text
Scenario: Prevent duplicate join requests
  Given I have already requested to join a team
  When I attempt to submit another pending request to the same team
  Then the system should prevent the duplicate request
```

**US-4 - Write a review for a team**

*Story:* As a player, I want to write a review of a team I have played with so that other players know what the team's organization and competitiveness are like.

*Acceptance:*

```text
Scenario: Write a review for a team
  Given I have a player profile
  And I am an approved member of a team
  When I submit a review with a rating and comments
  Then my review should be saved
  And it should be visible to other players viewing that team
```

```text
Scenario: View a Captain's response
  Given I have submitted a review
  When the Team Captain replies to that review
  Then I should be able to see the Captain's response
```

---

### 2.2 Provider (Team Captain) Stories

**US-5 - Create and manage team profile**

*Story:* As a team captain, I want to create, update, or remove my team profile so that I can keep my team's information accurate.

*Acceptance:*

```text
Scenario: Create and manage team profile
  Given I am logged in as a Team Captain
  When I create a new team with its name, sport, skill level, location, schedule, and description
  Then my team information should be saved
  And players should be able to see the team profile
```

```text
Scenario: Update team profile
  Given I am logged in as a Team Captain
  And I have an existing team
  When I edit my team's information
  Then the changes should be saved
  And players should be able to see the updated information
```

```text
Scenario: Remove team profile
  Given I am logged in as a Team Captain
  And I have an existing team
  When I confirm that I want to delete the team
  Then the team should be removed
  And the team profile should no longer be visible to players
```

**Additional Acceptance: Team Captain Account Management**

```text
Scenario: Register a Team Captain account
  Given I am a new Team Captain
  When I register using my name, email, and password
  Then my account should be saved
  And I should be able to log in with my registered credentials
```

```text
Scenario: Log in to Team Captain account
  Given I have a registered Team Captain account
  When I enter my correct email and password
  Then I should be directed to My Profile
  And I should be able to access my Team Captain features
```

```text
Scenario: Reject invalid Captain login
  Given I am on the Team Captain login form
  When I enter an incorrect email or password
  Then I should not be logged in
  And I should receive an appropriate error message
```

```text
Scenario: Update Team Captain profile
  Given I am logged in as a Team Captain
  When I open My Profile and update my account information
  Then my updated information should be saved
  And the changes should remain visible when I return to My Profile
```

```text
Scenario: Log out of Team Captain account
  Given I am logged in as a Team Captain
  When I select Log Out
  Then my login session should end
  And I should return to the RecLeague homepage
```

**US-6 - Post open spots and games**

*Story:* As a team captain, I want to post available roster spots or games for my teams so that I can find players or substitutes when needed.

*Acceptance:*

```text
Scenario: Post an open spot or game
  Given I am managing a team
  When I post an available roster spot or game
  Then the information should be saved
  And players should be able to view the posting
```

```text
Scenario: Update an open spot or game
  Given I have an existing posting for my team
  When I edit the posting details
  Then the updated information should be saved
  And the changes should be displayed
```

```text
Scenario: Remove a posting
  Given I have an existing posting that can be removed
  When I choose to delete the posting
  And I confirm the deletion
  Then the posting should no longer appear in the available listings
```

**US-7 - View roster and manage join requests**

*Story:* As a team captain, I want to view my roster and manage player join requests so that I can keep track of my team members.

*Acceptance:*

```text
Scenario: View team roster
  Given I am managing a team
  When I view my team's roster
  Then I should see the approved players
  And I should see pending join requests
```

```text
Scenario: Approve a join request
  Given a player has requested to join my team
  When I approve the request
  Then the request status should be updated
  And the approved player should appear on the roster
```

```text
Scenario: Decline a join request
  Given a player has requested to join my team
  When I decline the request
  Then the request status should be updated
  And the player should not appear on the approved roster
```

**US-8 - Reply to reviews**

*Story:* As a team captain, I want to reply to player reviews so that I can respond to their feedback.

*Acceptance:*

```text
Scenario: Reply to a review
  Given I am logged in as a Team Captain
  And a player has left a review for my team
  When I enter and submit a response
  Then my response should be saved
  And my response should be visible with the original review
```

---

### 2.3 SysAdmin Stories

#### SysAdmin Account Registration and Login

**Story:** As a SysAdmin, I want to create an administrator account and log in securely so that I can access the SysAdmin features of RecLeague.

**Acceptance Criteria:**

- A SysAdmin can create an account using a name, email, and password.
- SysAdmin passwords are stored securely using password encoding.
- A registered SysAdmin can log in using the correct email and password.
- Invalid login credentials are rejected.
- After successful login, the SysAdmin is directed to the SysAdmin dashboard.

```text
Scenario: Register a SysAdmin account
  Given I am a new SysAdmin
  When I enter my name, email, and password
  Then my SysAdmin account should be saved
  And I should be directed to the SysAdmin dashboard
```

```text
Scenario: Log in to a SysAdmin account
  Given I have a registered SysAdmin account
  When I enter my correct email and password
  Then I should be authenticated
  And I should be directed to the SysAdmin dashboard
```

```text
Scenario: Reject invalid SysAdmin login
  Given I am on the SysAdmin login form
  When I enter an incorrect email or password
  Then I should not be logged in
  And I should receive an appropriate error message
```

#### User Story 1: Manage User Access

**Story:** As a SysAdmin, I want to manage user accounts so that I can keep the platform safe and make sure only appropriate users have access.

**Acceptance Criteria:**

- The SysAdmin can view Player and Team Captain accounts.
- The SysAdmin can activate, suspend, or remove accounts when necessary.
- Account status changes are stored in the database.

```text
Scenario: Suspend a user account
  Given I am logged in as a SysAdmin
  When I select a user account that needs to be suspended
  Then I should be able to suspend the account
  And the account status should be updated
  And the new status should remain after the page is refreshed
```

#### User Story 2: Moderate Services

**Story:** As a SysAdmin, I want to moderate team listings so that inappropriate, misleading, or inactive content can be removed.

**Acceptance Criteria:**

- The SysAdmin can review team listings stored in the database.
- The SysAdmin can keep or remove a team listing.
- Removed listings should no longer appear after the data is refreshed.

```text
Scenario: Remove an inappropriate team listing
  Given I am logged in as a SysAdmin
  And a team listing exists in the database
  When I find a team listing that violates platform rules
  And I remove the listing
  Then the team listing should be deleted
  And it should no longer appear in the available services
```

#### User Story 3: Moderate Reviews

**Story:** As a SysAdmin, I want to moderate reviews so that inappropriate or misleading reviews can be removed from the platform.

**Acceptance Criteria:**

- The SysAdmin can review feedback posted by Players.
- Reviews are loaded from the application database.
- The SysAdmin can keep or remove a review.
- Removed reviews should no longer appear after the data is refreshed.

```text
Scenario: Remove an inappropriate review
  Given I am logged in as a SysAdmin
  And a Player review exists in the database
  When I find a review that violates platform rules
  And I remove the review
  Then the review should be deleted
  And the removed review should no longer be displayed
```

#### User Story 4: View Usage Statistics

**Story:** As a SysAdmin, I want to view platform usage statistics so that I can monitor current activity on RecLeague.

**Acceptance Criteria:**

- The SysAdmin can view the total number of registered users.
- The SysAdmin can view the number of Players and Team Captains.
- The SysAdmin can view the number of Teams and Reviews.
- The displayed statistics reflect current application database records.

```text
Scenario: View platform statistics
  Given I am logged in as a SysAdmin
  When I open the Usage Statistics page
  Then I should see the current number of users
  And I should see the current number of Players and Team Captains
  And I should see the current number of Teams and Reviews
  And the statistics should reflect stored application data
```

## 3. Non-Functional Requirements

The following describe the project's requirements and performance targets. They are not considered verified until the relevant tests have been performed.

- **Performance:** 95% of team search and browse requests should return results in under 2 seconds under typical load.
- **Availability/Reliability:** The system should be available 99.5% of the time, with planned maintenance windows communicated to users in advance.
- **Security/Privacy:** The system should enforce secure authentication and authorization for protected actions. Player location and contact information should be protected in transit and at rest, and access to private player information should be limited to authorized users.
- **Usability:** A new player should be able to register, complete a profile, and submit a request to join a team within 5 minutes without outside help.
- **Scalability:** The system should support at least 500 concurrent users without degraded search performance.
- **Data Persistence:** Profiles, teams, postings, join requests, reviews, and replies should remain saved after page refreshes and subsequent sessions.
- **Input Validation:** Invalid or incomplete input should be handled with understandable error messages rather than application crashes.

---

## 4. Assumptions, Constraints, and Policies

- Users are expected to provide accurate profile and team information.
- Team Captains are responsible for keeping team listings and roster information up to date.
- The system requires an internet connection to access RecLeague features.
- Users must follow platform rules when creating teams, posting games, and writing reviews.
- SysAdmins may remove inappropriate, misleading, or inactive content when necessary.
- User information should only be accessible to authorized users.
- Players must submit join requests before being added to team rosters.
- Team Captains approve or decline membership requests for their teams.
- Approved team members can submit reviews for teams they have joined.
- Application data is stored in a PostgreSQL database.
- Destructive actions should be performed on appropriate test records during development and demonstration.

---

## 5. Milestones (Course-Aligned)

- **Milestone 1:** Complete the Software Requirements Specification (SRS) and define user stories for Customer, Provider, and SysAdmin roles.
- **Milestone 2:** Create and review the system design, including major features and interface planning.
- **Milestone 3:** Implement the main RecLeague features for Players, Team Captains, and SysAdmins.
- **Milestone 4:** Integrate frontend, backend, and database functionality, test use cases, fix issues, and prepare the final project for submission.
- **Final Iteration:** Demonstrate all implemented use cases, verify persistent data storage, update final documentation, and submit the merged GitHub repository branch.

---

## 6. Change Management

User stories and acceptance criteria are living project artifacts. Changes are tracked through GitHub issues, milestones, branches, and pull requests.

Major changes to the implemented features or requirements should also update this SRS.

The final project documentation should remain consistent with the implemented RecLeague application, UML class diagram, requirements testing plan, and backend MVC documentation.
