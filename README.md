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
    3. Moderate reviews - Review and remove inappropriate, misleading, or inactive team listings and roster posts.
    4. View usage statistics - Monitor platform activity such as number of users, teams, roster requests, games posted, and player engagement.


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
