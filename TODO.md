# TODO: Fix Login Issues

- [x] Modify LoginRequest.java: Add username and email fields with getIdentifier() method for flexibility.
- [x] Update AuthController.java login method: Use identifier for authentication, handle exceptions properly.
- [x] Create separate LoginController for /login endpoint to avoid path conflicts.
- [x] Update SecurityConfig to permitAll for /login.
- [x] Update JwtAuthenticationFilter to skip /login.
- [x] Add proper error handling to registration endpoint.
- [x] Test login with both username and email.
- [x] Verify registration still succeeds.
