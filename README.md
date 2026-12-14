# Equipment Checkout System — Assignment 3

**Student:** Mohammed  
**Deployment target:** Linux VPS + Docker  
**Runtime:** Java 17, built-in JDK HTTP server, Docker Compose  
**Application port:** 8080

## Project contents
- `src/Equipment.java` — equipment model.
- `src/EquipmentLinkedList.java` — custom singly linked list and nested Node.
- `src/EquipmentCheckoutSystem.java` — original six-option console application from Phase Two.
- `src/EquipmentCheckoutHttpServer.java` — small HTTP interface for VPS/browser/API verification. It uses the same custom linked-list model and in-memory limits.
- `Dockerfile`, `compose.yaml` — container build and deployment configuration.

## API
| Method | Path | Purpose |
|---|---|---|
| GET | `/` | Service information |
| GET | `/health` | Health response |
| GET | `/api/equipment` | Inventory and active checkouts |
| POST | `/api/equipment` | Add equipment: `{"id":"E101","name":"Projector"}` |
| POST | `/api/checkout` | Check out: `{"id":"E101"}` |
| POST | `/api/return` | Return: `{"id":"E101"}` |

Limits: 5 inventory items and 3 active checkouts. Data is in memory and resets when the container restarts; no database or persistence was part of the supplied Phase Two project.

## Build and run locally
Requirements: Docker Engine and Docker Compose plugin.

```bash
docker compose up --build -d
docker compose ps
curl http://localhost:8080/health
curl http://localhost:8080/api/equipment
```

Example API workflow:

```bash
curl -X POST http://localhost:8080/api/equipment -H 'Content-Type: application/json' -d '{"id":"E101","name":"Projector"}'
curl -X POST http://localhost:8080/api/checkout -H 'Content-Type: application/json' -d '{"id":"E101"}'
curl http://localhost:8080/api/equipment
curl -X POST http://localhost:8080/api/return -H 'Content-Type: application/json' -d '{"id":"E101"}'
```

Stop:
```bash
docker compose down
```

## Deploy to an Ubuntu VPS
See [`docs/VPS_DEPLOYMENT_GUIDE.md`](docs/VPS_DEPLOYMENT_GUIDE.md). Open TCP port 8080 in both the VPS firewall and cloud-provider firewall/security group. Then browse to `http://YOUR_VPS_PUBLIC_IP:8080/`.

## Verification status
- Java source compilation and console add/checkout/return workflow: verified locally in the preparation environment.
- Docker image build and container execution: not run in the preparation environment because Docker Engine is unavailable there.
- Public VPS deployment, public IP, screenshots and GitHub URL: must be completed using the student's own VPS/GitHub accounts. Do not represent these as completed until verified.

## Student submission evidence
After deployment, add genuine screenshots to `docs/screenshots/` and update the report with the real repository URL, VPS provider/plan, public IP, and test results. Never include passwords, private keys, or access tokens in the repository or PDF.
