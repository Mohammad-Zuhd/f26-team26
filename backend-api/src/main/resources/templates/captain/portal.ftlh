<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Team Captain | RecLeague</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<!-- Navigation -->
<nav class="navbar bg-white border-bottom shadow-sm py-2">

    <div class="container d-flex flex-wrap align-items-center justify-content-between gap-3">

        <a class="navbar-brand d-flex align-items-center gap-2"
           href="/">

            <img src="/images/recleague-logo.png"
                 alt="RecLeague Logo"
                 width="48"
                 height="48">

            <span class="fw-bold fs-4"
                  style="color:#123C73;">
                RecLeague
            </span>
        </a>

        <div class="d-flex flex-wrap align-items-center gap-3 gap-lg-4">

            <#if captain??>

                <a href="/captains/${captain.id()?c}/teams"
                   class="text-decoration-none text-secondary">
                    My Teams
                </a>

                <a href="/captains/${captain.id()?c}/spots"
                   class="text-decoration-none text-secondary">
                    Open Spots
                </a>

                <a href="/captains/${captain.id()?c}/roster"
                   class="text-decoration-none text-secondary">
                    Roster
                </a>

                <a href="/captains/${captain.id()?c}/reviews"
                   class="text-decoration-none text-secondary">
                    Reviews
                </a>

                <a href="/captain/profile"
                   class="text-decoration-none fw-bold"
                   style="color:#123C73;">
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

            <#else>

                <a href="/captain/login"
                   class="text-decoration-none text-secondary">
                    Log In
                </a>

                <a href="/captain/signup"
                   class="btn btn-sm text-white"
                   style="background:#F15A29;">
                    Create Profile
                </a>

            </#if>

        </div>
    </div>
</nav>

<!-- Full-width Header: same style as original Captain pages -->
<header class="py-5 text-white"
        style="background:#123C73;">

    <div class="container">

        <span class="badge mb-3"
              style="background:#F15A29;">
            TEAM CAPTAIN
        </span>

        <#if view == "login">

            <h1 class="fw-bold">
                Team Captain Login
            </h1>

            <p class="mb-0">
                Log in to manage your teams.
            </p>

        <#elseif view == "signup">

            <h1 class="fw-bold">
                Create Your Captain Profile
            </h1>

            <p class="mb-0">
                Join RecLeague and start managing your own teams.
            </p>

        <#elseif view == "profile">

            <h1 class="fw-bold">
                Welcome back, ${captain.name()}!
            </h1>

            <p class="mb-0">
                Manage your recreational sports teams and player requests.
            </p>

        <#elseif view == "edit">

            <h1 class="fw-bold">
                Edit My Profile
            </h1>

            <p class="mb-0">
                Update your Team Captain information.
            </p>

        </#if>

    </div>
</header>

<!-- Main Content -->
<main class="container my-5">

    <#if error??>
        <div class="alert alert-danger">
            ${error}
        </div>
    </#if>

    <#if message??>
        <div class="alert alert-success">
            ${message}
        </div>
    </#if>

    <!-- Login -->
    <#if view == "login">

        <div class="card border-0 shadow-sm rounded-4 mx-auto"
             style="max-width:600px;">

            <div class="card-body p-4">

                <h2 class="fw-bold mb-3"
                    style="color:#123C73;">
                    Find My Captain Profile
                </h2>

                <p class="text-secondary">
                    Enter your email and password to continue.
                </p>

                <form action="/captain/login"
                      method="post">

                    <div class="mb-3">

                        <label for="loginEmail"
                               class="form-label">
                            Email
                        </label>

                        <input type="email"
                               id="loginEmail"
                               name="email"
                               value="${email!''}"
                               class="form-control"
                               autocomplete="username"
                               required>

                    </div>

                    <div class="mb-3">

                        <label for="loginPassword"
                               class="form-label">
                            Password
                        </label>

                        <input type="password"
                               id="loginPassword"
                               name="password"
                               class="form-control"
                               autocomplete="current-password"
                               required>

                    </div>

                    <button type="submit"
                            class="btn text-white w-100"
                            style="background:#123C73;">
                        Log In
                    </button>

                </form>

                <p class="text-secondary mt-3 mb-0">
                    New here?
                    <a href="/captain/signup">
                        Create a profile.
                    </a>
                </p>

            </div>
        </div>

    <!-- Create Profile -->
    <#elseif view == "signup">

        <div class="card border-0 shadow-sm rounded-4">

            <div class="card-body p-4">

                <h2 class="fw-bold mb-4"
                    style="color:#123C73;">
                    Create Your Team Captain Profile
                </h2>

                <form action="/captain/signup"
                      method="post"
                      class="row g-3">

                    <div class="col-md-6">

                        <label for="signupName"
                               class="form-label">
                            Full Name
                        </label>

                        <input type="text"
                               id="signupName"
                               name="name"
                               class="form-control"
                               maxlength="100"
                               required>

                    </div>

                    <div class="col-md-6">

                        <label for="signupEmail"
                               class="form-label">
                            Email
                        </label>

                        <input type="email"
                               id="signupEmail"
                               name="email"
                               class="form-control"
                               maxlength="254"
                               required>

                    </div>

                    <div class="col-md-6">

                        <label for="signupPassword"
                               class="form-label">
                            Password
                        </label>

                        <input type="password"
                               id="signupPassword"
                               name="password"
                               class="form-control"
                               minlength="8"
                               maxlength="72"
                               autocomplete="new-password"
                               required>

                    </div>

                    <div class="col-12">

                        <button type="submit"
                                class="btn text-white"
                                style="background:#F15A29;">
                            Create Profile
                        </button>

                        <a href="/captain/login"
                           class="btn btn-outline-secondary">
                            Cancel
                        </a>

                    </div>

                </form>

                <p class="text-secondary small mt-3 mb-0">
                    You can create your teams after setting up your profile.
                </p>

            </div>
        </div>

    <!-- My Profile -->
    <#elseif view == "profile">

        <h2 class="fw-bold mb-4"
            style="color:#123C73;">
            My Profile
        </h2>

        <div class="card border-0 shadow-sm rounded-4">

            <div class="card-body p-4">

                <p class="text-secondary">
                    Your Team Captain information.
                </p>

                <table class="table align-middle">

                    <tbody>

                        <tr>
                            <th scope="row" style="width:40%;">
                                Name
                            </th>

                            <td>
                                ${captain.name()}
                            </td>
                        </tr>

                        <tr>
                            <th scope="row">
                                Email
                            </th>

                            <td>
                                ${captain.email()}
                            </td>
                        </tr>

                    </tbody>

                </table>

                <div class="d-flex flex-wrap gap-2 mt-3">

                    <a href="/captain/profile/edit"
                       class="btn text-white"
                       style="background:#F15A29;">
                        Edit Profile
                    </a>

                    <a href="/captains/${captain.id()?c}/teams"
                       class="btn text-white"
                       style="background:#123C73;">
                        My Teams
                    </a>

                    <a href="/captains/${captain.id()?c}/spots"
                       class="btn btn-outline-primary">
                        Open Spots
                    </a>

                    <a href="/captains/${captain.id()?c}/roster"
                       class="btn btn-outline-primary">
                        Roster
                    </a>

                </div>

            </div>
        </div>

    <!-- Edit Profile -->
    <#elseif view == "edit">

        <div class="card border-0 shadow-sm rounded-4">

            <div class="card-body p-4">

                <h2 class="fw-bold mb-4"
                    style="color:#123C73;">
                    Edit Team Captain Profile
                </h2>

                <form action="/captain/profile/edit"
                      method="post"
                      class="row g-3">

                    <div class="col-md-6">

                        <label for="editName"
                               class="form-label">
                            Full Name
                        </label>

                        <input type="text"
                               id="editName"
                               name="name"
                               value="${captain.name()}"
                               maxlength="100"
                               class="form-control"
                               required>

                    </div>

                    <div class="col-md-6">

                        <label for="editEmail"
                               class="form-label">
                            Email
                        </label>

                        <input type="email"
                               id="editEmail"
                               name="email"
                               value="${captain.email()}"
                               maxlength="254"
                               class="form-control"
                               required>

                    </div>

                    <!-- Preserve legacy teamName in the existing DTO.
                         The captain manages actual teams under My Teams. -->
                    <input type="hidden"
                           name="teamName"
                           value="${captain.teamName()}">

                    <div class="col-12">

                        <button type="submit"
                                class="btn text-white"
                                style="background:#F15A29;">
                            Save Changes
                        </button>

                        <a href="/captain/profile"
                           class="btn btn-outline-secondary">
                            Cancel
                        </a>

                    </div>

                </form>

            </div>
        </div>

    </#if>

</main>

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
