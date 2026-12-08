<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>SysAdmin | RecLeague</title>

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

        <div class="d-flex flex-wrap align-items-center gap-3">

            <a href="/admin/login"
               class="text-decoration-none text-secondary">
                Log In
            </a>

            <a href="/admin/signup"
               class="btn btn-sm text-white"
               style="background:#F15A29;">
                Create Account
            </a>

        </div>
    </div>
</nav>

<!-- Header -->
<header class="py-5 text-white"
        style="background:#123C73;">

    <div class="container">

        <span class="badge mb-3"
              style="background:#F15A29;">
            SYSADMIN
        </span>

        <#if view == "login">

            <h1 class="fw-bold">
                SysAdmin Login
            </h1>

            <p class="mb-0">
                Log in to manage RecLeague users, content, and platform activity.
            </p>

        <#elseif view == "signup">

            <h1 class="fw-bold">
                Create SysAdmin Account
            </h1>

            <p class="mb-0">
                Create an administrator account for RecLeague.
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

    <!-- Login -->
    <#if view == "login">

        <div class="card border-0 shadow-sm rounded-4 mx-auto"
             style="max-width:600px;">

            <div class="card-body p-4">

                <h2 class="fw-bold mb-3"
                    style="color:#123C73;">
                    Find My SysAdmin Account
                </h2>

                <p class="text-secondary">
                    Enter your email and password to continue.
                </p>

                <form action="/admin/login"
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
                    Don't have an account?
                    <a href="/admin/signup">
                        Create an account.
                    </a>
                </p>

            </div>
        </div>

    <!-- Signup -->
    <#elseif view == "signup">

        <div class="card border-0 shadow-sm rounded-4">

            <div class="card-body p-4">

                <h2 class="fw-bold mb-4"
                    style="color:#123C73;">
                    Create Your SysAdmin Account
                </h2>

                <form action="/admin/signup"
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
                            Create Account
                        </button>

                        <a href="/admin/login"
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