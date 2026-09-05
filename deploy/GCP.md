# GCP Cloud Run Deployment — arivoli-organization-service

Deploy using:

- `SPRING_PROFILES_ACTIVE=gcp`
- `APP_ENV=dev|qa|uat|prod`
- env file from `env/env.gcp.<stage>.yaml`
- container port **8085** (same as local; do not change)

Context path: `/api/organization`  
Health: `GET /api/organization/actuator/health`

## Prerequisites

- GCP project: `arivoli-academy`
- Region: `asia-south1`
- Cloud SQL **PostgreSQL**: `arivoli-academy:asia-south1:arivoli-postgres-prod`
- PostgreSQL user `academy_user` (same user / password secret as other services)
- Artifact Registry: `arivoli-services`
- Database `arivoli_organization_db` created on that instance

## 1. Create database (reuse existing user)

```sql
CREATE DATABASE arivoli_organization_db;

GRANT ALL PRIVILEGES ON DATABASE arivoli_organization_db TO academy_user;
```

Secrets (reuse existing; JWT shared with auth):

```bash
# Already used by other services:
# --set-secrets=DB_PASSWORD=academy-db-password:latest
# JWT: arivoli-jwt-secret (same as auth-service)
```

## 2. Build and push image

From this repository root:

```bash
gcloud auth configure-docker asia-south1-docker.pkg.dev

docker build -t asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-organization-service:latest .
docker push asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-organization-service:latest
```

## 3. Deploy to Cloud Run

| Stage | Env file |
|-------|----------|
| dev | `env/env.gcp.dev.yaml` |
| qa | `env/env.gcp.qa.yaml` |
| uat | `env/env.gcp.uat.yaml` |
| prod | `env/env.gcp.prod.yaml` |

```bash
gcloud run deploy arivoli-organization-service \
  --project=arivoli-academy \
  --region=asia-south1 \
  --platform=managed \
  --image=asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-organization-service:latest \
  --add-cloudsql-instances=arivoli-academy:asia-south1:arivoli-postgres-prod \
  --env-vars-file=env/env.gcp.prod.yaml \
  --set-secrets=DB_PASSWORD=academy-db-password:latest,JWT_SECRET=arivoli-jwt-secret:latest \
  --allow-unauthenticated \
  --port=8085 \
  --memory=512Mi \
  --cpu=1 \
  --min-instances=0 \
  --max-instances=3
```

Do **not** set `PORT` in the env file. Cloud Run injects it from `--port=8085`.

After deploy, capture the service URL (needed by orchestration):

```bash
gcloud run services describe arivoli-organization-service \
  --project=arivoli-academy \
  --region=asia-south1 \
  --format='value(status.url)'
```

## 4. Verify

```bash
curl "$(gcloud run services describe arivoli-organization-service --project=arivoli-academy --region=asia-south1 --format='value(status.url)')/api/organization/actuator/health"
```

## IAM

Same Cloud SQL + Secret Manager roles as auth-service (default Compute Engine SA).

## Notes

- Prefer exposing only **orchestration** to browsers. Organization can later use `--ingress=internal`.
- Feign / orchestration base URL should be the Cloud Run origin **without** appending the context path twice.
