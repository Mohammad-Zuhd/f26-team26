## Title
> RecLeague

## Team Members
> Mohammad Zuhd

> Goran Ali 

> Faiyha Dafalla 
## Description
> RecLeague is a web application that helps players find and join local recreational sports teams. Players can create and update profiles, browse teams, request to join teams, and write reviews. Team captains can create and manage teams, post open roster spots and games, approve or decline join requests, and respond to reviews. System administrators can manage accounts, moderate teams and reviews, and view platform statistics. RecLeague uses Spring Boot, FreeMarker, Bootstrap, and PostgreSQL hosted on Neon.


## App Functions
1. Customer (the user with the customer role):
    1. Create/modify customer profile - Players can create and update a profile with their name, location, preferred sports, skill level, and availability.
    2. View available services - Players can browse teams with open roster spots, filtered by sport, skill level, location, and schedule.
    3. Subscribe to available services - Players can request to join a team, and are added to the roster once the captain approves.
    4. Write reviews for subscribed services - Leave feedback on team organization, competitiveness, and overall experience.
2. Provider (the user with the provider role):
    1. Create/modify/remove provider profile - Team captains can create, update, or remove their team profile.
    2. Create services - Team captains can create teams, post available roster spots, and post games that need players or substitutes.
    3. View customer statistics - Team captains can view their roster and information about players who join or request to join their team.
    4. Reply to reviews - Team captains can respond to feedback left by players.
3. SysAdmin (the user with the admin role if applicable):
    1. Manage user access -  Approve, suspend, or remove player and team captain accounts when necessary.
    2. Moderate services - Review and remove inappropriate, misleading, or inactive team listings and roster posts.
   3. Moderate reviews - Review and remove inappropriate or misleading player reviews.
   4. View usage statistics - Monitor current platform activity including total users, players, team captains, teams, and reviews.


## Project Structure

The RecLeague project is organized into separate folders for the application, documentation, and prototypes.

| Folder | Description |
| --- | --- |
| `backend-api/` | Contains the Spring Boot application. |
| `backend-api/src/main/java/` | Contains controllers, services, repositories, entities, and DTOs. |
| `backend-api/src/main/resources/templates/` | Contains the FreeMarker webpages. |
| `backend-api/src/main/resources/static/` | Contains the homepage and images. |
| `docs/` | Contains the SRS, UML class diagram, and project documentation. |
| `high-fidelity-prototype/` | Contains the original HTML prototype pages. |

## Technologies Used

- Java 25
- Spring Boot 4.1.1
- Spring Data JPA
- FreeMarker
- Bootstrap 5.3.3
- PostgreSQL (Neon)
- Maven
- Git and GitHub

  ## Use Case to Implementation Mapping

### SysAdmin

#### Manage User Access
- Frontend: `backend-api/src/main/resources/static/sysadmin/users.html`
- Controller: `SysAdminController.java`
- Service: `SysAdminService.java`
- Repositories: `PlayerRepository.java`, `TeamCaptainRepository.java`
- Purpose: Allows the SysAdmin to view users, activate or suspend accounts, and remove accounts.

#### Moderate Services
- Frontend: `backend-api/src/main/resources/static/sysadmin/services.html`
- Controller: `SysAdminController.java`
- Service: `SysAdminService.java`
- Repository: `TeamRepository.java`
- Purpose: Allows the SysAdmin to view team listings stored in the database and remove listings when necessary.

#### Moderate Reviews
- Frontend: `backend-api/src/main/resources/static/sysadmin/reviews.html`
- Controller: `SysAdminController.java`
- Service: `SysAdminService.java`
- Repository: `ReviewRepository.java`
- Purpose: Allows the SysAdmin to view reviews stored in the database and remove inappropriate or misleading reviews.

#### View Usage Statistics
- Frontend: `backend-api/src/main/resources/static/sysadmin/statistics.html`
- Controller: `SysAdminController.java`
- Service: `SysAdminService.java`
- Repositories: `PlayerRepository.java`, `TeamCaptainRepository.java`, `TeamRepository.java`, `ReviewRepository.java`
- Purpose: Displays current platform totals for users, players, team captains, teams, and reviews.


### Customer (Player)

#### Create/Modify Customer Profile (US-1)
- Frontend: `templates/player/profile-form.ftlh`, `templates/player/profile.ftlh`, `templates/player/login.ftlh`
- Controller: `mvc/PlayerUiController.java`
- Service: `PlayerService.java`
- Repository: `PlayerRepository.java`
- Purpose: Lets a player create a profile, find it again by email, view it, and edit it. Validation errors show under each field.

#### View Available Services (US-2)
- Frontend: `templates/player/browse-teams.ftlh`, `templates/player/team-detail.ftlh`
- Controller: `mvc/PlayerUiController.java` (pages), `TeamBrowseController.java` (`GET /api/teams`)
- Service: `TeamBrowseService.java`
- Repositories: `TeamRepository.java`, `OpenSpotRepository.java`
- Purpose: Shows teams with open roster spots, filtered by sport, skill level, location, and schedule, plus a team details page.

#### Subscribe to Available Services (US-3)
- Frontend: `templates/player/team-detail.ftlh` (Request to Join), `templates/player/my-teams.ftlh`
- Controller: `mvc/PlayerUiController.java`
- Service: `RosterService.java`
- Repository: `JoinRequestRepository.java`
- Purpose: Lets a player request to join a team, see the request as Pending, cancel it, and see the team as On the roster once the captain approves.

#### Write Reviews for Subscribed Services (US-4)
- Frontend: `templates/player/team-detail.ftlh` (review form and list), `templates/player/my-teams.ftlh` (My Reviews)
- Controller: `mvc/PlayerUiController.java`
- Service: `ReviewService.java`
- Repository: `ReviewRepository.java`
- Purpose: Lets an approved roster member rate and review a team, shows reviews (and captain replies) to every player, and lets the player delete their own review.