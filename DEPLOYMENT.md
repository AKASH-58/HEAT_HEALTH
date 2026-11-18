# HEAT-HEALTH Backend Production Deployment & Integration Guide

This document provides a comprehensive guide for running, testing, and deploying the **HEAT-HEALTH** FastAPI backend to cloud platforms like **Render**, as well as configuring the Android client application to communicate over HTTPS.

---

## 1. Backend Architecture Overview

The HEAT-HEALTH backend is a modern, lightweight asynchronous Python microservice built with **FastAPI** and **Uvicorn**.

```text
[ Android App / HTTP Client ]
             │
             ▼ HTTPS / REST
┌─────────────────────────────────────────┐
│     FastAPI ASGI Server (Uvicorn)       │
├─────────────────────────────────────────┤
│  • CORS Middleware                      │
│  • Input Validation (Pydantic v2)        │
│  • Dynamic Port Binding ($PORT)         │
├─────────────────────────────────────────┤
│  Endpoints:                             │
│  - GET  /                               │
│  - GET  /health                         │
│  - POST /predict                        │
│  - GET  /api/v1/weather                 │
│  - GET  /api/v1/heat-risk               │
│  - GET  /api/v1/campus-cool-map/colleges│
│  - GET  /api/v1/campus-cool-map/facilities
│  - POST /api/v1/campus-cool-map/facilities
│  - PUT  /api/v1/campus-cool-map/facilities/{id}/status
│  - GET  /api/v1/alerts/history          │
│  - POST /api/v1/alerts/history          │
│  - DELETE /api/v1/alerts/history        │
│  - GET  /api/v1/alerts/preferences      │
│  - PUT  /api/v1/alerts/preferences      │
│  - POST /api/v1/alerts/evaluate         │
│  - GET  /api/v1/alerts/forecast         │
│  - POST /api/v1/alerts/device-token     │
├────────────────────┬────────────────────┤
│ Weather Service    │ ML Risk Predictor  │
│ (HTTPX Async)      │ (scikit-learn RF)  │
└─────────┬──────────┴──────────┬─────────┘
          │                     │
          ▼                     ▼
┌──────────────────┐  ┌───────────────────┐
│ Open-Meteo API   │  │ Joblib Model File │
│ (External Sync)  │  │ (heat_risk_model) │
└──────────────────┘  └───────────────────┘
```

---

## 2. Prerequisites & Required Python Version

- **Python Version**: Python `3.10`, `3.11`, `3.12`, or `3.13+`
- **Package Manager**: `pip` (Python package manager)
- **Git**: Installed and configured with your GitHub / GitLab repository.

---

## 3. Required Environment Variables

The application can be configured using environment variables (or a `.env` file locally):

| Environment Variable | Default Value | Description |
| :--- | :--- | :--- |
| `PORT` | `8000` | Dynamic port injected by cloud hosting (e.g., Render). |
| `HOST` | `0.0.0.0` | IP binding address (`0.0.0.0` required for cloud containers). |
| `ENVIRONMENT` | `production` | Deployment environment identifier (`development` / `production`). |
| `CORS_ORIGINS` | `*` | Comma-separated allowed origins for CORS security. |
| `OPEN_METEO_BASE_URL` | `https://api.open-meteo.com/v1/forecast` | Open-Meteo API URL for live weather retrieval. |
| `LOG_LEVEL` | `INFO` | Python logging level (`DEBUG`, `INFO`, `WARNING`, `ERROR`). |

> [!NOTE]
> A sample template is provided in [`backend/.env.example`](file:///D:/AndroidStudioProjects/MINIproject/backend/.env.example).

---

## 4. Local Backend Startup Instructions

### Step 1: Navigate to backend directory
```bash
cd backend
```

### Step 2: Create and activate virtual environment
- **Linux / macOS**:
  ```bash
  python3 -m venv venv
  source venv/bin/activate
  ```
- **Windows**:
  ```powershell
  python -m venv venv
  .\venv\Scripts\activate
  ```

### Step 3: Install dependencies
```bash
pip install -r requirements.txt
```

### Step 4: Run FastAPI server locally
```bash
python main.py
```
*Or using Uvicorn directly:*
```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

---

## 5. Render Deployment Instructions

Render provides automatic build and continuous deployment directly from your GitHub repository.

### Option A: Deployment via Render Blueprint (`render.yaml`) — Recommended
1. Push your updated code to your GitHub repository.
2. Log in to [Render Dashboard](https://dashboard.render.com/).
3. Click **New +** -> **Blueprint**.
4. Connect your GitHub repository containing `render.yaml`.
5. Render will automatically detect [`render.yaml`](file:///D:/AndroidStudioProjects/MINIproject/render.yaml), set up the web service `heathealth-backend`, install dependencies, and launch Uvicorn.

### Option B: Manual Web Service Setup in Render Dashboard
1. Go to [Render Dashboard](https://dashboard.render.com/) -> **New +** -> **Web Service**.
2. Connect your GitHub repository.
3. Configure settings:
   - **Name**: `heathealth-backend`
   - **Region**: Select closest region to users (e.g., Singapore, Frankfurt, Oregon).
   - **Branch**: `main` (or active development branch).
   - **Root Directory**: `backend`
   - **Environment**: `Python 3`
   - **Build Command**: `pip install -r requirements.txt`
   - **Start Command**: `uvicorn main:app --host 0.0.0.0 --port $PORT`
4. Add Environment Variables:
   - `PORT`: `8000` (Render will override this dynamically)
   - `ENVIRONMENT`: `production`
   - `CORS_ORIGINS`: `*`
5. Click **Create Web Service**.

---

## 6. Render Commands Summary

- **Root Directory**: `backend` (if configuring directly in dashboard)
- **Build Command**:
  ```bash
  pip install -r requirements.txt
  ```
- **Start Command**:
  ```bash
  uvicorn main:app --host 0.0.0.0 --port $PORT
  ```

---

## 7. API Testing Instructions

### Interactive Swagger Documentation
Access Swagger UI in your browser once the server is running:
- **Local**: `http://localhost:8000/docs`
- **Render Production**: `https://<your-render-app-name>.onrender.com/docs`

### Automated Integration & Audit Tests
Run the test scripts inside the `backend` directory:
```bash
# Run unit & integration tests
python backend/test_backend.py

# Run comprehensive API audit tests
python backend/run_audit_tests.py
```

### Quick cURL Test Commands
```bash
# Health Check
curl -X GET "https://<your-render-app-name>.onrender.com/health"

# Live Weather & Heat Risk
curl -X GET "https://<your-render-app-name>.onrender.com/api/v1/heat-risk?latitude=12.9716&longitude=77.5946&label=Bengaluru"

# Custom Heat Risk ML Prediction
curl -X POST "https://<your-render-app-name>.onrender.com/predict" \
     -H "Content-Type: application/json" \
     -d '{"temperature_c": 38.0, "humidity_percent": 65.0, "wind_speed_kmh": 8.0}'
```

---

## 8. Android Application Connectivity Instructions

1. Open [`BackendApiConfig.kt`](file:///D:/AndroidStudioProjects/MINIproject/app/src/main/java/com/heathealth/app/network/BackendApiConfig.kt).
2. Update `PRODUCTION_BASE_URL` with your live Render HTTPS URL:
   ```kotlin
   const val PRODUCTION_BASE_URL = "https://<your-render-app-name>.onrender.com/"
   ```
3. To test or force production mode, set:
   ```kotlin
   BackendApiConfig.isProductionMode = true
   ```
4. For local development, keep `isProductionMode = false`. The multi-endpoint failover system will seamlessly attempt USB reverse tunnel (`http://127.0.0.1:8000/`), Android Emulator (`http://10.0.2.2:8000/`), and Wi-Fi IP candidates automatically.

---

## 9. Common Deployment Errors and Solutions

### Issue 1: "Address already in use" or Port Binding Error
- **Cause**: Port hardcoded to `8000` instead of reading `$PORT`.
- **Solution**: Ensure start command uses `--port $PORT` and `main.py` uses `os.getenv("PORT", 8000)`.

### Issue 2: CORS Blocked Requests from Android Client
- **Cause**: `CORS_ORIGINS` restrictive or missing headers.
- **Solution**: Ensure `CORS_ORIGINS=*` or includes client domains in `.env`.

### Issue 3: Open-Meteo Timeout or Network Unreachable
- **Cause**: Outbound HTTP blocked or slow DNS resolution.
- **Solution**: The backend includes automatic retries and an offline verified observation fallback system to prevent server crashes.

### Issue 4: `ModuleNotFoundError` during Render Build
- **Cause**: Missing dependency in `requirements.txt`.
- **Solution**: Ensure [`backend/requirements.txt`](file:///D:/AndroidStudioProjects/MINIproject/backend/requirements.txt) includes all requirements (`fastapi`, `uvicorn[standard]`, `httpx`, `pydantic`, `pandas`, `numpy`, `scikit-learn`, `joblib`, `python-dotenv`, `gunicorn`).
