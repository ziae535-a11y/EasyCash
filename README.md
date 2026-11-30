# Easy Cash — Mobile Banking & Fintech Application (In Development)

> **Project Status:** Active Prototype / Work in Progress  
> Core UI screens, authentication flows, navigation architecture, and REST API/Firebase integration layers are implemented. Backend endpoints and remaining dashboard modules are currently under active development.

Easy Cash is an Android mobile banking prototype built with Java, XML, Retrofit, and Firebase. The project focuses on clean mobile UI/UX design and structured multi-step user flows for everyday digital financial tasks.

---

## Implemented Modules & UI Flows

* **Onboarding & Authentication:** Splash screen (`SplashActivity`), user registration (`RegisterUser`), session handling (`UserSession`), and multi-step password recovery (`Forgotpass`, `RestCodeFragment`, `ResetPassword`).
* **Navigation & Core Screens:** Fragment-based navigation architecture (`MainActivity`, `FirstFragment`–`FourthFragment`, `nav_graph.xml`) with user profile details (`UDetails`).
* **Transfers & Digital Receipts:** Transaction confirmation workflow (`TransactionComfirmation`) and structured receipt screen (`TransactionReceiptFragment`).
* **Utility Bill Payments:** Bill payment interface (`UtilityBillsec`) featuring an interactive bottom-sheet modal (`BillPaymentBottomSheet`).
* **Transaction History:** Dynamic transaction list UI powered by a custom `RecyclerView` adapter (`TransactionAdapter`).
* **Networking Layer:** REST API client setup using Retrofit (`RetrofitClient`, `ApiService`) alongside Firebase configuration.

---

## Roadmap & Upcoming Work

* [ ] Complete live backend API integration for real-time balance updates and transfers
* [ ] Finalize validation and error-handling states across all form fragments
* [ ] Add end-to-end testing for authentication and payment flows
* [ ] Refine UI animations, dark-mode theming, and responsive layouts

---

## Tech Stack

* **Language:** Java
* **UI & Architecture:** XML Layouts, Jetpack Navigation, Fragments, BottomSheetDialogFragment, Material Components
* **Networking & Backend:** Retrofit, REST APIs, Firebase
* **Build System:** Gradle (Kotlin DSL)

---

## Project Structure

```text
app/src/main/
├── java/com/example/myapplication/
│   ├── SplashActivity.java                  # App entry screen
│   ├── MainActivity.java                    # Main navigation host
│   ├── RegisterUser.java / UserSession.java  # Registration & session state
│   ├── Forgotpass.java / ResetPassword.java  # Password recovery flow
│   ├── BillPaymentBottomSheet.java          # Bill payment bottom-sheet UI
│   ├── TransactionComfirmation.java         # Transfer confirmation screen
│   ├── TransactionReceiptFragment.java      # Digital transaction receipt
│   ├── TransactionAdapter.java              # Transaction history adapter
│   └── RetrofitClient.java / ApiService.java  # REST API client & endpoints
└── res/
    ├── layout/                              # XML screen & bottom-sheet layouts
    ├── navigation/                          # Jetpack Navigation graph
    └── drawable/ & values/                  # Custom icons, themes & styles
