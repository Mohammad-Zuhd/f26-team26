<#-- view team page, built from team-detail.html in our prototype -->
<#import "layout.ftlh" as l>
<@l.page title=team.teamName() active="teams">

  <a href="/player/teams" class="text-decoration-none navy">&larr; Back to teams</a>

  <div class="card border-0 shadow-sm rounded-4 mt-3">
    <div class="card-body p-4">
      <span class="badge bg-orange mb-3">${team.sport()?upper_case}</span>
      <h1 class="fw-bold navy">${team.teamName()}</h1>
      <#-- description is optional so only show it if there is one -->
      <#if team.description()?has_content>
        <p class="text-muted">${team.description()}</p>
      </#if>

      <table class="table mt-3">
        <tr><th>Sport</th><td>${team.sport()}</td></tr>
        <tr><th>Skill Level</th><td>${team.skillLevel()}</td></tr>
        <tr><th>Captain</th><td>${team.captainName()}</td></tr>
        <tr><th>Schedule</th><td>${team.schedule()}</td></tr>
        <tr><th>Location</th><td>${team.location()}</td></tr>
        <tr><th>Available Spots</th><td>${team.availableSpots()}</td></tr>
      </table>

      <h2 class="h5 fw-bold navy mt-4">Open Spots</h2>
      <table class="table align-middle">
        <tr><th>Position</th><th>Spots</th><th>Game Date</th><th>Time</th><th>Where</th></tr>
        <#list openSpots as spot>
          <tr>
            <td>${spot.spotType}</td>
            <td>${spot.availableSpots}</td>
            <td>${spot.gameDate}</td>
            <td>${spot.gameTime}</td>
            <td>${spot.location}</td>
          </tr>
        <#else>
          <tr><td colspan="5" class="text-muted">This team has no open spots right now.</td></tr>
        </#list>
      </table>

      <#-- US-3: Request to Join. myStatus comes from the controller and tells us
           whether this player already asked to join this team. -->
      <h2 class="h5 fw-bold navy mt-4">Join This Team</h2>
      <#if !(playerLoggedIn!false)>
        <p class="mb-0"><a href="/player/login">Find your profile</a> or <a href="/player/signup">sign up</a> to request a spot.</p>
      <#elseif myStatus == "PENDING">
        <p class="mb-0"><span class="badge bg-warning text-dark">Pending</span> Your request is waiting for the captain.
          <a href="/player/my-teams">View my teams</a></p>
      <#elseif myStatus == "APPROVED">
        <p class="mb-0"><span class="badge bg-success">On the roster</span> You're on this team!</p>
      <#elseif team.availableSpots() == 0>
        <p class="text-muted mb-0">This team has no open spots right now.</p>
      <#else>
        <#if myStatus == "DECLINED">
          <p class="small text-muted">Your last request was declined. You can ask again.</p>
        </#if>
        <form method="post" action="/player/teams/${team.id()?c}/join" class="d-flex flex-wrap gap-2">
          <input name="preferredPosition" type="text" maxlength="100" required
                 placeholder="Position you want to play (e.g. Forward)" class="form-control" style="max-width: 340px;">
          <button type="submit" class="btn bg-orange text-white">Request to Join</button>
        </form>
      </#if>
    </div>
  </div>

  <#-- US-4: reviews from players on this team, visible to everyone -->
  <div class="card border-0 shadow-sm rounded-4 mt-4">
    <div class="card-body p-4">
      <h2 class="h5 fw-bold navy">Player Reviews</h2>

      <#list reviews as review>
        <div class="border-bottom py-3">
          <#-- 1..rating() repeats the star once per point, so a 4 shows four stars -->
          <div class="text-warning"><#list 1..review.rating() as i>&#9733;</#list></div>
          <p class="mb-1">${review.comment()}</p>
          <p class="small text-muted mb-0">${review.playerName()} &middot; ${review.reviewDate()}</p>
          <#-- The captain's reply is optional (US-8 on the captain side) -->
          <#if review.captainReply()?has_content>
            <p class="small mt-2 mb-0 ps-3 border-start"><strong>Captain:</strong> ${review.captainReply()}</p>
          </#if>
        </div>
      <#else>
        <p class="text-muted">No reviews yet.</p>
      </#list>

      <#-- Only roster members can review, and only once per team -->
      <#if myStatus == "APPROVED" && !alreadyReviewed>
        <h3 class="h6 fw-bold navy mt-4">Write a Review</h3>
        <form method="post" action="/player/teams/${team.id()?c}/reviews">
          <label for="rating" class="form-label">Rating</label>
          <select id="rating" name="rating" class="form-select mb-3" style="max-width: 200px;" required>
            <option value="">Choose...</option>
            <#list 5..1 as n>
              <option value="${n}">${n} star<#if n != 1>s</#if></option>
            </#list>
          </select>
          <label for="comment" class="form-label">How was the team's organization, competitiveness, and overall experience?</label>
          <textarea id="comment" name="comment" rows="3" maxlength="2000" class="form-control mb-3" required></textarea>
          <button type="submit" class="btn bg-navy text-white">Post Review</button>
        </form>
      <#elseif alreadyReviewed>
        <p class="small text-muted mt-3 mb-0">You already reviewed this team. You can delete it from <a href="/player/my-teams">My Teams</a>.</p>
      </#if>
    </div>
  </div>

</@l.page>