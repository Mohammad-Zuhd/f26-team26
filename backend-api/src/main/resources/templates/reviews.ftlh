<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Team Reviews | RecLeague</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light d-flex flex-column min-vh-100">

<!-- Navigation -->
<nav class="navbar bg-white border-bottom shadow-sm py-2">
    <div class="container d-flex flex-wrap align-items-center justify-content-between gap-3">

        <a class="navbar-brand d-flex align-items-center gap-2"
           href="/captain/profile">

            <img src="/images/recleague-logo.png"
                 alt="RecLeague Logo"
                 width="48"
                 height="48">

            <span class="fw-bold fs-4" style="color:#123C73;">
                RecLeague
            </span>
        </a>

        <div class="d-flex flex-wrap align-items-center gap-3 gap-lg-4">

            <a href="/captains/${captainId?c}/teams"
               class="text-decoration-none text-secondary">
                My Teams
            </a>

            <a href="/captains/${captainId?c}/spots"
               class="text-decoration-none text-secondary">
                Open Spots
            </a>

            <a href="/captains/${captainId?c}/roster"
               class="text-decoration-none text-secondary">
                Roster
            </a>

            <a href="/captains/${captainId?c}/reviews"
               class="text-decoration-none fw-bold"
               style="color:#123C73;"
               aria-current="page">
                Reviews
            </a>

            <a href="/captain/profile"
               class="text-decoration-none text-secondary">
                My Profile
            </a>

            <!-- Working Logout -->
            <form action="/captain/logout"
                  method="post"
                  class="m-0">

                <button type="submit"
                        class="btn btn-sm text-white"
                        style="background:#123C73;">
                    Log Out
                </button>

            </form>

        </div>
    </div>
</nav>

<!-- Page Header -->
<header class="py-5 text-white" style="background:#123C73;">
    <div class="container">

        <span class="badge mb-3" style="background:#F15A29;">
            TEAM CAPTAIN
        </span>

        <h1 class="fw-bold">Team Reviews</h1>

        <p class="mb-0">
            View player feedback and respond to reviews.
        </p>

    </div>
</header>

<!-- Main Content -->
<main class="container my-5 flex-grow-1">

    <#if error??>
        <div class="alert alert-danger">
            ${error}
        </div>
    </#if>

    <#if success??>
        <div class="alert alert-success">
            ${success}
        </div>
    </#if>

    <!-- Select Team -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-body p-4">

            <h2 class="h4 fw-bold mb-3" style="color:#123C73;">
                Select a Team
            </h2>

            <div class="d-flex flex-wrap gap-2">

                <#list teams as team>

                    <a class="btn text-white"
                       style="background:#123C73;"
                       href="/captains/${captainId?c}/reviews?teamId=${team.id()?c}">

                        ${team.teamName()}

                    </a>

                <#else>

                    <p class="mb-0">
                        No teams available.
                    </p>

                </#list>

            </div>
        </div>
    </div>

    <!-- Selected Team Reviews -->
    <#if selectedTeam??>

        <h2 class="h4 fw-bold mb-4" style="color:#123C73;">
            Reviews for ${selectedTeam.teamName()}
        </h2>

        <#list reviews as review>

            <div class="card border-0 shadow-sm rounded-4 mb-4">
                <div class="card-body p-4">

                    <h3 class="h5 fw-bold">
                        ${review.playerName()}
                    </h3>

                    <p class="fw-semibold" style="color:#F15A29;">
                        Rating: ${review.rating()}/5
                    </p>

                    <p>
                        ${review.comment()}
                    </p>

                    <!-- Display Existing Captain Reply -->
                    <#if (review.captainReply())??
                         && review.captainReply()?has_content>

                        <div class="alert alert-light border">

                            <strong>
                                Captain's Reply:
                            </strong>

                            <p class="mb-0">
                                ${review.captainReply()}
                            </p>

                        </div>

                    </#if>

                    <!-- Save or Update Reply -->
                    <form method="post"
                          action="/captains/${captainId?c}/teams/${selectedTeam.id()?c}/reviews/${review.id()?c}/reply">

                        <label class="form-label fw-semibold">
                            Your Reply
                        </label>

                        <textarea name="captainReply"
                                  class="form-control mb-3"
                                  rows="3"
                                  maxlength="2000"
                                  required
                                  placeholder="Write your response here..."></textarea>

                        <button type="submit"
                                class="btn text-white"
                                style="background:#F15A29;">
                            Save Reply
                        </button>

                    </form>

                </div>
            </div>

        <#else>

            <div class="alert alert-info">
                No reviews for this team yet.
            </div>

        </#list>

    </#if>

</main>

<!-- Footer -->
<footer class="py-4 text-white text-center"
        style="background:#123C73;">

    <p class="fw-bold mb-1">
        RecLeague
    </p>

    <p class="mb-0 small">
        &copy; 2026 RecLeague. All rights reserved.
    </p>

</footer>

</body>
</html>
