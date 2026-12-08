<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Open Spots and Games | RecLeague</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<!-- Navigation -->
<nav class="navbar bg-white border-bottom shadow-sm py-2">
    <div class="container d-flex flex-wrap align-items-center justify-content-between gap-3">
        <a class="navbar-brand d-flex align-items-center gap-2"
           href="/captain/profile">
            <img src="/images/recleague-logo.png"
                 alt="RecLeague Logo"
                 width="48"
                 height="48">
            <span class="fw-bold fs-4" style="color:#123C73;">RecLeague</span>
        </a>

        <div class="d-flex flex-wrap align-items-center gap-3 gap-lg-4">

            <a href="/captains/${captainId?c}/teams"
               class="text-decoration-none text-secondary">
                My Teams
            </a>

            <a href="/captains/${captainId?c}/spots"
               class="text-decoration-none fw-bold"
               style="color:#123C73;"
               aria-current="page">
                Open Spots
            </a>

            <a href="/captains/${captainId?c}/roster"
               class="text-decoration-none text-secondary">
                Roster
            </a>

            <a href="/captains/${captainId?c}/reviews"
               class="text-decoration-none text-secondary">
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
        <h1 class="fw-bold">Post Open Spots and Games</h1>
        <p class="mb-0">
            Find new players and substitutes for your recreational sports teams.
        </p>
    </div>
</header>

<main class="container my-5">

    <#if error??>
        <div class="alert alert-danger">${error}</div>
    </#if>

    <#if success??>
        <div class="alert alert-success">${success}</div>
    </#if>

    <h2 class="fw-bold mb-4" style="color:#123C73;">
        Open Spots and Games
    </h2>

    <!-- Existing Postings -->
    <div class="row g-4 mb-5">

        <#list spots as spot>

            <div class="col-md-6 col-lg-4">
                <div class="card h-100 border-0 shadow-sm rounded-4">
                    <div class="card-body p-4">

                        <h4 class="fw-bold" style="color:#123C73;">
                            <#list teams as team>
                                <#if team.id() == spot.teamId()>
                                    ${team.teamName()}
                                </#if>
                            </#list>
                        </h4>

                        <#if (spot.gameId())??>
                            <span class="badge bg-primary mb-3">
                                Game
                            </span>
                        <#else>
                            <span class="badge bg-secondary mb-3">
                                Open Spot
                            </span>
                        </#if>

                        <p>${spot.spotType()}</p>

                        <p>
                            ${spot.gameDate().toString()}
                            at ${spot.gameTime().toString()}
                        </p>

                        <p>${spot.location()}</p>

                        <p>
                            <strong>
                                ${spot.availableSpots()?c} spots open
                            </strong>
                        </p>

                        <p>
                            Status:
                            <#if spot.status() == "OPEN">
                                <span class="badge bg-success">
                                    OPEN
                                </span>
                            <#else>
                                <span class="badge bg-secondary">
                                    CLOSED
                                </span>
                            </#if>
                        </p>

                        <!-- OPEN: Edit and Close -->
                        <#if spot.status() == "OPEN">

                            <details class="mb-3">

                                <#if (spot.gameId())??>
                                    <summary class="btn btn-outline-primary btn-sm">
                                        Edit Game Opening
                                    </summary>
                                <#else>
                                    <summary class="btn btn-outline-primary btn-sm">
                                        Edit Spot
                                    </summary>
                                </#if>

                                <form action="/captains/${captainId?c}/spots/${spot.teamId()?c}/${spot.id()?c}/edit"
                                      method="post"
                                      class="mt-3">

                                    <select name="spotType"
                                            class="form-select mb-2"
                                            required>

                                        <option value="Permanent Player"
                                            <#if spot.spotType() == "Permanent Player">selected</#if>>
                                            Permanent Player
                                        </option>

                                        <option value="Substitute Player"
                                            <#if spot.spotType() == "Substitute Player">selected</#if>>
                                            Substitute Player
                                        </option>

                                    </select>

                                    <input type="number"
                                           name="availableSpots"
                                           value="${spot.availableSpots()?c}"
                                           min="0"
                                           class="form-control mb-2"
                                           required>

                                    <input type="date"
                                           name="gameDate"
                                           value="${spot.gameDate().toString()}"
                                           class="form-control mb-2"
                                           required>

                                    <input type="time"
                                           name="gameTime"
                                           value="${spot.gameTime().toString()}"
                                           class="form-control mb-2"
                                           required>

                                    <input type="text"
                                           name="location"
                                           value="${spot.location()}"
                                           maxlength="150"
                                           class="form-control mb-2"
                                           required>

                                    <textarea name="description"
                                              class="form-control mb-2"
                                              maxlength="2000">${spot.description()!''}</textarea>

                                    <button type="submit"
                                            class="btn btn-primary btn-sm">
                                        Save Changes
                                    </button>

                                </form>
                            </details>

                            <!-- Close Posting -->
                            <form action="/captains/${captainId?c}/spots/${spot.teamId()?c}/${spot.id()?c}/close"
                                  method="post">

                                <#if (spot.gameId())??>
                                    <button type="submit"
                                            class="btn btn-outline-danger btn-sm">
                                        Close Game Opening
                                    </button>
                                <#else>
                                    <button type="submit"
                                            class="btn btn-outline-danger btn-sm">
                                        Close Spot
                                    </button>
                                </#if>

                            </form>

                        <#else>

                            <!-- CLOSED: Delete Button -->
                            <button type="button"
                                    class="btn btn-outline-danger btn-sm"
                                    data-bs-toggle="modal"
                                    data-bs-target="#deleteModal-${spot.id()?c}">

                                <#if (spot.gameId())??>
                                    Delete Game
                                <#else>
                                    Delete Spot
                                </#if>

                            </button>

                            <!-- Bootstrap Delete Confirmation Modal -->
                            <div class="modal fade"
                                 id="deleteModal-${spot.id()?c}"
                                 tabindex="-1"
                                 aria-labelledby="deleteTitle-${spot.id()?c}"
                                 aria-hidden="true">

                                <div class="modal-dialog modal-dialog-centered">
                                    <div class="modal-content border-0 shadow rounded-4">

                                        <!-- Modal Header -->
                                        <div class="modal-header border-bottom-0 px-4 pt-4">

                                            <h5 class="modal-title fw-bold"
                                                id="deleteTitle-${spot.id()?c}"
                                                style="color:#123C73;">
                                                Delete Posting?
                                            </h5>

                                            <button type="button"
                                                    class="btn-close"
                                                    data-bs-dismiss="modal"
                                                    aria-label="Close">
                                            </button>

                                        </div>

                                        <!-- Modal Body -->
                                        <div class="modal-body px-4">

                                            <p class="mb-2">
                                                Are you sure you want to
                                                permanently delete this
                                                closed posting?
                                            </p>

                                            <p class="text-secondary small mb-0">
                                                This action cannot be undone.
                                            </p>

                                        </div>

                                        <!-- Modal Footer -->
                                        <div class="modal-footer border-top-0 px-4 pb-4">

                                            <button type="button"
                                                    class="btn btn-outline-secondary"
                                                    data-bs-dismiss="modal">
                                                Cancel
                                            </button>

                                            <form action="/captains/${captainId?c}/spots/${spot.teamId()?c}/${spot.id()?c}/delete"
                                                  method="post">

                                                <button type="submit"
                                                        class="btn text-white"
                                                        style="background:#dc3545;">
                                                    Delete Permanently
                                                </button>

                                            </form>

                                        </div>

                                    </div>
                                </div>
                            </div>

                        </#if>

                    </div>
                </div>
            </div>

        <#else>

            <div class="col-12">
                <div class="alert alert-info">
                    No open spots or games posted yet.
                </div>
            </div>

        </#list>

    </div>

    <!-- Create Open Spot or Game -->
    <div class="card border-0 shadow-sm rounded-4 mb-5">
        <div class="card-body p-4">

            <h2 class="fw-bold mb-3" style="color:#123C73;">
                Post a New Open Spot or Game
            </h2>

            <form action="/captains/${captainId?c}/spots"
                  method="post"
                  class="row g-3">

                <!-- Team -->
                <div class="col-md-6">
                    <label class="form-label">
                        Select Team
                    </label>

                    <select name="teamId"
                            class="form-select"
                            required>

                        <option value="">Select your team</option>

                        <#list teams as team>
                            <option value="${team.id()?c}">
                                ${team.teamName()}
                            </option>
                        </#list>

                    </select>
                </div>

                <!-- Spot Type -->
                <div class="col-md-6">
                    <label for="newSpotType"
                           class="form-label">
                        Spot Type
                    </label>

                    <select name="spotType"
                            id="newSpotType"
                            class="form-select"
                            required>

                        <option value="">
                            Select spot type
                        </option>

                        <option value="Permanent Player">
                            Permanent Player
                        </option>

                        <option value="Substitute Player">
                            Substitute Player
                        </option>

                    </select>

                    <div class="form-text">
                        Game postings automatically use Substitute Player.
                    </div>
                </div>

                <!-- Available Spots -->
                <div class="col-md-6">
                    <label class="form-label">
                        Number of Spots
                    </label>

                    <input type="number"
                           name="availableSpots"
                           min="1"
                           class="form-control"
                           required>
                </div>

                <!-- Date -->
                <div class="col-md-6">
                    <label class="form-label">
                        Game Date
                    </label>

                    <input type="date"
                           name="gameDate"
                           class="form-control"
                           required>
                </div>

                <!-- Time -->
                <div class="col-md-6">
                    <label class="form-label">
                        Game Time
                    </label>

                    <input type="time"
                           name="gameTime"
                           class="form-control"
                           required>
                </div>

                <!-- Location -->
                <div class="col-md-6">
                    <label class="form-label">
                        Location
                    </label>

                    <input type="text"
                           name="location"
                           maxlength="150"
                           class="form-control"
                           required>
                </div>

                <!-- Description -->
                <div class="col-12">
                    <label class="form-label">
                        Additional Details
                    </label>

                    <textarea name="description"
                              maxlength="2000"
                              class="form-control"
                              rows="3"></textarea>
                </div>

                <!-- Submit Buttons -->
                <div class="col-12 d-flex flex-wrap gap-2">

                    <button type="submit"
                            class="btn text-white"
                            style="background:#F15A29;">
                        Post Open Spot
                    </button>

                    <button type="submit"
                            formaction="/captains/${captainId?c}/games"
                            onclick="document.getElementById('newSpotType').value='Substitute Player';"
                            class="btn text-white"
                            style="background:#123C73;">
                        Post Game Needing Players
                    </button>

                </div>

            </form>

        </div>
    </div>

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

<!-- Bootstrap JS for Delete Modal -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
