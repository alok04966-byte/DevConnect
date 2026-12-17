\# DevConnect API (Lab 01)



\- \*\*Group:\*\* A

\- \*\*Starter Repository:\*\* https://github.com/ayushsharmasst/DevConnect-2

\- \*\*Completed Repository:\*\* https://github.com/alok04966-byte/DevConnect



\## Local PostgreSQL Setup



1\. Ensure PostgreSQL (`postgresql-x64-19`) is running on `localhost:5432`.

2\. In `psql` (as `postgres`), create the user and database:

&#x20;  ```sql

&#x20;  CREATE USER devconnect\_a WITH PASSWORD '<your-local-password>';

&#x20;  CREATE DATABASE devconnecta OWNER devconnect\_a;

&#x20;  ```

3\. Create `application-local.properties` in the project root (already ignored by `.gitignore`):

&#x20;  ```properties

&#x20;  spring.datasource.url=jdbc:postgresql://localhost:5432/devconnecta

&#x20;  spring.datasource.username=devconnect\_a

&#x20;  spring.datasource.password=<your-local-password>

&#x20;  ```



\## Running the Application



In PowerShell from the project root:



```powershell

$env:SPRING\_CONFIG\_ADDITIONAL\_LOCATION="optional:file:./application-local.properties"

.\\mvnw.cmd spring-boot:run

```



The API starts on `http://localhost:8080`. On startup, `SkillDataInitializer` seeds 8 initial skills into the `skills` table when it is empty.



\## API Endpoints



\### Developer Module

| Method | Path | Description |

| :--- | :--- | :--- |

| `\[POST]` | `\[paste exact path]` | Create a developer |

| `\[GET]` | `\[paste exact path]` | List all developers |

| `\[GET]` | `\[paste exact path]` | Get developer by ID |

| `\[PUT]` | `\[paste exact path]` | Full update |

| `\[PATCH]` | `\[paste exact path]` | Partial update |

| `\[GET]` | `\[paste exact path]` | Search developers by skill |



\### Project Module

| Method | Path | Description |

| :--- | :--- | :--- |

| `\[POST]` | `\[paste exact path]` | Create a project |

| `\[GET]` | `\[paste exact path]` | List all projects |

| `\[GET]` | `\[paste exact path]` | Get project by ID |

| `\[PUT]` | `\[paste exact path]` | Full update |

| `\[PATCH]` | `\[paste exact path]` | Partial update |

| `\[GET]` | `\[paste exact path]` | Search projects by skill |

| `\[GET]` | `\[paste exact path]` | Get projects by developer ID |



\## DTO Fields



\### Developer DTOs

\- \*\*CreateDeveloperRequestDTO:\*\* `\[list fields]`

\- \*\*UpdateDeveloperRequestDTO:\*\* `\[list fields]`

\- \*\*PatchDeveloperRequestDTO:\*\* `\[list fields]`

\- \*\*Response / Summary DTO:\*\* `\[list fields]`



\### Project DTOs

\- \*\*CreateProjectRequestDTO:\*\* `\[list fields]`

\- \*\*UpdateProjectRequestDTO:\*\* `\[list fields]`

\- \*\*PatchProjectRequestDTO:\*\* `\[list fields]`

\- \*\*ProjectMemberRequestDTO / ProjectMemberSummaryDTO:\*\* `\[list fields]`

\- \*\*ProjectResponseDTO:\*\* `\[list fields]`



\## PATCH \& Explicit Null Handling



\- Omitted fields remain unchanged on `PATCH`.

\- `\[Document how explicit null values are handled in DeveloperServiceImpl and ProjectServiceImpl — e.g., ignored vs. rejected vs. cleared.]`



\## Verification \& Checks Performed



\- \*\*Automated tests:\*\* 22 unit and `@WebMvcTest` tests passing (`DeveloperServiceImplTest`, `ProjectServiceImplTest`, `DeveloperControllerTest`, `ProjectControllerTest`).

\- \*\*PostgreSQL startup:\*\* Verified Spring Boot connects to `devconnecta`, creates schema tables, and seeds 8 skills on `http://localhost:8080`.

\- \*\*Postman collection:\*\* Included at `DevConnect.postman\_collection.json`.

\- \*\*Live API \& restart persistence checks:\*\* `\[Update with the exact Postman and restart checks you ran before pushing.]`



\## Incomplete Work



\- `\[List anything not yet tested or completed, or write "None."]`

