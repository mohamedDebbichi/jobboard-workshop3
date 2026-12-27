# JobBoard: synchronous communication with Eureka and OpenFeign (AWD, Workshop 3)

| Component | Folder | Port | Storage |
|---|---|---|---|
| Eureka Server | discovery | 8761 | none |
| candidat | microservices/candidat | 8081 | H2 |
| job | microservices/job | 8082 | MySQL `job_db` |
| candidature | microservices/canditature | 8085 | MySQL `db_candidature` |

## Run
1. Start MySQL and import `microservices/job/job_db.sql` (this resets the job tables).
2. If your MySQL root password is not empty, set it in job and canditature `application.properties`.
3. Start in this order: discovery, candidat, job, canditature.
4. Wait until CANDIDAT, JOB and CANDITATURE show at http://localhost:8761
5. Run `./test.ps1` in PowerShell.

Unit tests (no other service needed): `mvn test` inside `microservices/canditature`.

## API (http://localhost:8085/mic3/candidature)
| Method | URL | Description |
|---|---|---|
| GET | /applications?candidateId=&jobId= | list, optional filters |
| GET | /applications/{id} | one application with candidate and job |
| POST | /applications | apply |
| PUT | /applications/{id} | change motivation or date |
| DELETE | /applications/{id} | withdraw |

Errors: 400 invalid data or future date, 404 not found, 409 job closed or duplicate,
502 unreadable remote response, 503 remote service unavailable.

## Robustness
Feign timeouts (2 s connect, 5 s read), Resilience4j circuit breaker with a fallback that returns 503.

Note: the job endpoint is `/mic2/jobs/{id}` (the workshop text says `/api/jobs/{id}`).
