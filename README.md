# GitHub Repositories Fetcher API

A lightweight Spring Boot REST API that fetches non-fork repositories for a given GitHub user, including their branches and the latest commit SHAs.

## 🚀 Features
* Fetches all public repositories for a specified GitHub username.
* **Filters out fork repositories automatically** (only original repositories are returned).
* Resolves all branches and their latest commit SHAs for each repository.
* Handles API errors gracefully (returns a custom JSON response with a `404` status if the GitHub user does not exist).
* Optimized access control (**package-private** scope for internal components).
* Core business logic is covered by thorough **Integration Tests using WireMock** (no Mockito mocks used).

## 🛠️ Tech Stack
* **Java 25**
* **Spring Boot 4**
* **Spring RestClient** (Modern synchronous HTTP client)
* **WireMock** (For reliable integration testing and API simulation)
* **Gradle** (Build automation)

## 📦 API Specification

### Get User Repositories
Returns a list of original (non-fork) repositories with branch details.

* **URL:** `/api/users/{username}`
* **Method:** `GET`
* **Headers:** `Accept: application/json`

#### Success Response (`200 OK`)
```json
[
  {
    "repositoryName": "cool-project",
    "ownerLogin": "octocat",
    "branches": [
      {
        "branchName": "main",
        "lastCommitSha": "7fd1a60b01f91b314f59955a4e4d4d80d111"
      }
    ]
  }
]