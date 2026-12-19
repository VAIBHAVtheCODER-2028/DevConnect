# DevConnect

Group C · Spring Boot Lab 01

A developer can own a project, join someone else's project, or do both. DevConnect keeps one profile for each person and lets you find their work from either side of that relationship.

## First run

Use JDK 17 or later and PostgreSQL. The Maven wrapper is included. The application runs on Spring Boot 4.1.2 with Spring MVC and Spring Data JPA.

For a new local database, connect to PostgreSQL as an administrator and run the following statements separately.

```sql
CREATE USER devconnect_c WITH PASSWORD '1111';
CREATE DATABASE devconnectc OWNER devconnect_c;
```

If you already have the lab database, skip those statements. The default database is `devconnectc` on `localhost:5432`. Set `DB_URL`, `DB_USER` and `DB_PASSWORD` to override the local settings. Hibernate creates any missing tables at startup.

Run the appropriate command in the directory containing `pom.xml`.

| Task | Windows PowerShell | Linux or macOS |
| --- | --- | --- |
| Start the server | `.\mvnw.cmd spring-boot:run` | `sh mvnw spring-boot:run` |
| Run tests | `.\mvnw.cmd test` | `sh mvnw test` |

[GET /health](http://localhost:8080/health) returns `OK`. [GET /api/v1/status](http://localhost:8080/api/v1/status) returns the service name, status and version.

## Try a project search

Send JSON to `POST /api/v1/developers` with the content type `application/json`.

```json
{
  "name": "Tara",
  "email": "tara@example.org",
  "phoneNumber": "9000000021",
  "skills": ["Kotlin", "SQL"],
  "city": "Pune"
}
```

Use the ID from the response for `ownerId` when calling `POST /api/v1/projects`. Here the ID is 1.

```json
{
  "name": "Practice Room",
  "description": "Book a slot for band rehearsals",
  "techStack": ["Kotlin", "PostgreSQL"],
  "ownerId": 1
}
```

Try these queries with the sample data.

| Request | Expected result |
| --- | --- |
| `GET /api/v1/developers/search?skill=Kotlin` | Includes Tara |
| `GET /api/v1/developers/search?skill=kotlin` | Excludes Tara because developer skills match case exactly |
| `GET /api/v1/projects/search?tech=kotlin&name=room&status=OPEN` | Includes Practice Room |
| `GET /api/v1/developers/1/projects` | Includes the project Tara owns |

Project search also accepts `ownerId`. The `skill` parameter works as an alias for `tech`. All supplied filters must match. A project title can match a substring, and the project filters ignore case.

## Profiles and teams

All paths below start with `/api/v1`.

| Resource | Requests |
| --- | --- |
| `/developers` | GET all profiles or POST a new one |
| `/developers/{id}` | GET, PUT or PATCH one profile |
| `/projects` | GET all projects or POST a new one |
| `/projects/{id}` | GET, PUT, PATCH or DELETE one project |
| `/developers/{id}/projects` and `/projects/developer/{id}` | GET projects the developer owns or belongs to |

A profile requires `name`, `phoneNumber` and `email`. It can also include `bio`, `city`, `skills`, `linkedInURL`, `githubInURL` and `yearsOfExperience`.

A project requires `name`. The other fields are `description`, `techStack`, `status`, `repositoryUrl`, `liveUrl`, `ownerId` and `memberIds`. The response includes an owner summary and the members' names and roles. Each member starts with the role `MEMBER`.

### Editing a record

- PUT replaces the editable fields. An omitted list becomes empty. Project status defaults to `OPEN` on creation and replacement.
- PATCH updates only the keys sent in the body. For example, `{"bio":null}` clears a bio, while `{"skills":[]}` removes the profile's skill links. Sending `null` also clears a list.
- IDs and creation times stay fixed. Changing a project's team updates its modification time.

Successful writes return 201 for creation, 200 for edits and 204 for deletion. Missing required values or an explicit blank or null status return 400. Unknown developer and project IDs return 404. Reusing an email, phone number or a project name for the same owner returns 409. Emails are stored in lowercase.

## Implementation notes

The `api` package maps HTTP requests to profile and project operations. The `core` package handles persistence and builds the response records. Each input setter records which field was supplied, so changing a city leaves the skill links untouched.

The two project lookup routes share one query. It uses a left join so a project with an owner and no members still appears. A developer listed as both owner and member sees that project once.

The tests start a server on a random port and send HTTP requests against an in-memory H2 database. They can run while the local PostgreSQL server is offline.

The API follows the [Group C DevConnect example](https://github.com/Astik-493/DevConnect) for the lab routes and JSON field names.
