# WanderSync: CI/CD and Deployment Flow

This flowchart shows how code goes from a developer's push to the live deployed app.

```mermaid
flowchart LR
    Dev["Developer"] -->|"push and pull request"| GH["GitHub repository"]
    GH -->|"every PR"| CI["GitHub Actions CI: build, test, coverage"]
    GH -->|"merge to main"| CD["GitHub Actions: build Docker image"]
    CD -->|"deploy"| App
    subgraph Render["Render cloud"]
        App["Docker container: Spring Boot app"]
    end
    DB[("Hosted MySQL")]
    Browser["User browser"] -->|"HTTPS"| App
    App -->|"JDBC"| DB
```

## How to read it

- **Rectangles** = tools, actors, or systems.
- **Cylinder** = database (`Hosted MySQL`).
- **Subgraph (`Render cloud`)** = where the deployed app container lives.
- **Labels on arrows** = actions or protocols (e.g., `push and pull request`, `HTTPS`, `JDBC`).

## General flow

1. **Developer** pushes code and opens a Pull Request to the **GitHub repository**.
2. On **every PR**, **GitHub Actions CI** runs: build, tests, and coverage.
3. When a PR is merged to `main`, **GitHub Actions** builds a **Docker image**.
4. The image is **deployed** to **Render cloud** as a Docker container running the Spring Boot app.
5. **User browsers** connect to the running app over **HTTPS**.
6. The app connects to the **Hosted MySQL** database over **JDBC**.
