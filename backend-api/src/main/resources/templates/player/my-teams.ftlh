<#-- My Teams page (GET /player/my-teams), US-3 and US-4.
     "requests" = every join request I made, "reviews" = every review I wrote,
     "teamNames" = a lookup table of team ID -> team name. -->
<#import "layout.ftlh" as l>
<@l.page title="My Teams" active="myteams">

  <h1 class="fw-bold navy">My Teams</h1>
  <p class="text-muted mb-4">Teams you asked to join. Once a captain approves you, you're on the roster.</p>

  <div class="card border-0 shadow-sm rounded-4 mb-5">
    <div class="card-body p-4">
      <table class="table align-middle mb-0">
        <tr><th>Team</th><th>Position</th><th>Status</th><th></th></tr>
        <#list requests as request>
          <tr>
            <#-- ?c turns the ID into plain text so we can use it as the lookup key -->
            <td><a href="/player/teams/${request.teamId()?c}" class="navy">${teamNames[request.teamId()?c]}</a></td>
            <td>${request.preferredPosition()}</td>
            <td>
              <#if request.status() == "APPROVED">
                <span class="badge bg-success">On the roster</span>
              <#elseif request.status() == "PENDING">
                <span class="badge bg-warning text-dark">Pending</span>
              <#else>
                <span class="badge bg-secondary">Declined</span>
              </#if>
            </td>
            <td class="text-end">
              <#-- Only a pending request can be cancelled -->
              <#if request.status() == "PENDING">
                <form method="post" action="/player/requests/${request.id()?c}/cancel" class="m-0">
                  <button type="submit" class="btn btn-sm btn-outline-secondary">Cancel</button>
                </form>
              <#elseif request.status() == "APPROVED">
                <a href="/player/teams/${request.teamId()?c}" class="btn btn-sm bg-navy text-white">Review Team</a>
              </#if>
            </td>
          </tr>
        <#else>
          <tr><td colspan="4" class="text-muted">You haven't asked to join any teams yet.
            <a href="/player/teams">Browse teams</a></td></tr>
        </#list>
      </table>
    </div>
  </div>

  <h2 class="fw-bold navy">My Reviews</h2>
  <div class="card border-0 shadow-sm rounded-4">
    <div class="card-body p-4">
      <#list reviews as review>
        <div class="d-flex justify-content-between align-items-start border-bottom py-3">
          <div>
            <p class="fw-bold mb-1">${teamNames[review.teamId()?c]}
              <span class="text-warning"><#list 1..review.rating() as i>&#9733;</#list></span></p>
            <p class="mb-1">${review.comment()}</p>
            <p class="small text-muted mb-0">${review.reviewDate()}</p>
            <#if review.captainReply()?has_content>
              <p class="small mt-2 mb-0 ps-3 border-start"><strong>Captain:</strong> ${review.captainReply()}</p>
            </#if>
          </div>
          <form method="post" action="/player/reviews/${review.id()?c}/delete" class="m-0"
                onsubmit="return confirm('Delete this review?');">
            <button type="submit" class="btn btn-sm btn-outline-danger">Delete</button>
          </form>
        </div>
      <#else>
        <p class="text-muted mb-0">You haven't written any reviews yet.</p>
      </#list>
    </div>
  </div>

</@l.page>