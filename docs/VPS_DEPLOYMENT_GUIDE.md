# VPS Production Deployment Guide

## 1. Create and access a VPS
Create an Ubuntu 22.04/24.04 VPS with a public IPv4 address. Use the provider's browser terminal or SSH. Keep the private key and account password private.

## 2. Install Git and Docker Engine
Run on the VPS:

```bash
sudo apt-get update
sudo apt-get install -y git ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo \"$VERSION_CODENAME\") stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo docker --version
sudo docker compose version
```

## 3. Upload or clone the project
Once the repository is pushed to GitHub:

```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
cd YOUR_REPOSITORY
```

If using a private repository, configure access securely; never paste a personal access token into screenshots or the report.

## 4. Build and start the container

```bash
sudo docker compose up --build -d
sudo docker compose ps
sudo docker compose logs --tail=100 equipment-checkout
```

Expected startup log: `Equipment Checkout API listening on port 8080`.

## 5. Open the port
If UFW is active:

```bash
sudo ufw allow OpenSSH
sudo ufw allow 8080/tcp
sudo ufw status
```

Also add an inbound TCP rule for port 8080 in the VPS provider's firewall/security group. Do not disable the firewall entirely.

## 6. Verify from the VPS and from a browser
Replace `YOUR_VPS_PUBLIC_IP` with the actual public IP:

```bash
curl http://127.0.0.1:8080/health
curl http://YOUR_VPS_PUBLIC_IP:8080/health
curl http://YOUR_VPS_PUBLIC_IP:8080/api/equipment
```

The health endpoint should return `{"status":"ok"}`. Open `http://YOUR_VPS_PUBLIC_IP:8080/` in a browser for the service information response.

## 7. Exercise the application API

```bash
curl -X POST http://YOUR_VPS_PUBLIC_IP:8080/api/equipment -H 'Content-Type: application/json' -d '{"id":"E101","name":"Projector"}'
curl -X POST http://YOUR_VPS_PUBLIC_IP:8080/api/checkout -H 'Content-Type: application/json' -d '{"id":"E101"}'
curl http://YOUR_VPS_PUBLIC_IP:8080/api/equipment
curl -X POST http://YOUR_VPS_PUBLIC_IP:8080/api/return -H 'Content-Type: application/json' -d '{"id":"E101"}'
curl http://YOUR_VPS_PUBLIC_IP:8080/api/equipment
```

## 8. Useful maintenance commands

```bash
sudo docker compose ps
sudo docker compose logs -f equipment-checkout
sudo docker compose restart
sudo docker compose down
```

## 9. Required genuine screenshots
Save the following to `docs/screenshots/`:
1. VPS terminal showing Git and Docker version verification.
2. Terminal showing successful repository clone.
3. Terminal showing Docker image build completion.
4. `docker compose ps` showing the running container.
5. Browser showing `http://PUBLIC_IP:8080/`.
6. Browser or terminal showing `/health` response.
7. API workflow showing add, checkout, inventory status, and return.

Capture the actual screens after performing the steps. Do not use sample or fabricated screenshots as evidence.
