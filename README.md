# Online Shop Android MVP

This Kotlin and Jetpack Compose app connects to the three ASP.NET Core APIs in the `OnlineShoping` backend. It supports sign-in, OTP verification when required, product browsing, a cart, order placement, order history, cancellation of pending orders, and sign-out. The bottom navigation has Home, Products, and More; Settings includes a two-factor authentication switch.

## Run locally

1. Start SQL Server and run the backend databases. Use the **http** launch profile for Identity (`localhost:5171`), products (`localhost:5210`), and Ordering (`localhost:5199`). The Ordering development settings point to the product HTTP endpoint.
2. Open this project in Android Studio and run the `app` configuration. The default API host `10.0.2.2` reaches the services from an Android emulator.
3. For a USB-connected Android device, run `adb reverse tcp:5171 tcp:5171`, `adb reverse tcp:5210 tcp:5210`, and `adb reverse tcp:5199 tcp:5199`. The app uses the appropriate local address automatically.
4. Sign in with an existing `User` account. Registration is currently available through the Identity API; the Android registration screen is not implemented yet. If MFA is enabled, the development backend prints the OTP to its console.

The debug build permits HTTP for local development. For a deployed app, replace the URLs in `ShopApi.kt` with public HTTPS endpoints and remove the debug-only HTTP dependency. Do not place `ServiceSecretKey` or a JWT signing key in the Android app. The app keeps tokens in memory for the current session.
