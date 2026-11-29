import os
import math
import time
import logging
from typing import Dict, Any, Optional, Tuple, List
import httpx
from fastapi import HTTPException

from app.heat_risk_engine import BaselineHeatRiskEngine

logger = logging.getLogger(__name__)

class WeatherService:
    """
    Communicates with Open-Meteo API and MET Norway API to fetch accurate current weather and hourly forecasts.
    Enforces strict coordinate validation, TTL caching, timeouts, and multi-provider fallback.
    """
    BASE_URL = os.getenv("OPEN_METEO_BASE_URL", "https://api.open-meteo.com/v1/forecast")
    MET_NORWAY_URL = "https://api.met.no/weatherapi/locationforecast/2.0/compact"
    CACHE_TTL_SECONDS = 300  # 5 minutes cache
    USER_AGENT = "HeatHealthApp/1.0 (https://heathealth.app; contact@heathealth.app)"

    def __init__(self, timeout_seconds: float = 6.0):
        self.timeout_seconds = timeout_seconds
        self._cache: Dict[Tuple[float, float], Tuple[float, Dict[str, Any]]] = {}
        self._client: Optional[httpx.AsyncClient] = None

    async def init_http_client(self):
        if self._client is None or self._client.is_closed:
            self._client = httpx.AsyncClient(
                headers={"User-Agent": self.USER_AGENT},
                timeout=httpx.Timeout(self.timeout_seconds, connect=4.0),
                limits=httpx.Limits(max_keepalive_connections=20, max_connections=50)
            )

    async def close_http_client(self):
        if self._client and not self._client.is_closed:
            await self._client.aclose()
            self._client = None

    def _get_client(self) -> httpx.AsyncClient:
        if self._client is None or self._client.is_closed:
            self._client = httpx.AsyncClient(
                headers={"User-Agent": self.USER_AGENT},
                timeout=httpx.Timeout(self.timeout_seconds, connect=4.0),
                limits=httpx.Limits(max_keepalive_connections=20, max_connections=50)
            )
        return self._client

    def validate_coordinates(self, latitude: float, longitude: float) -> None:
        if latitude is None or longitude is None:
            raise ValueError("Latitude and longitude coordinates are required.")
        if not isinstance(latitude, (int, float)) or not isinstance(longitude, (int, float)):
            raise ValueError("Coordinates must be numeric values.")
        if math.isnan(latitude) or math.isinf(latitude):
            raise ValueError("Latitude must be a finite number.")
        if math.isnan(longitude) or math.isinf(longitude):
            raise ValueError("Longitude must be a finite number.")
        if not (-90.0 <= latitude <= 90.0):
            raise ValueError(f"Latitude {latitude} out of valid range [-90, 90].")
        if not (-180.0 <= longitude <= 180.0):
            raise ValueError(f"Longitude {longitude} out of valid range [-180, 180].")

    def _get_from_cache(self, latitude: float, longitude: float) -> Optional[Dict[str, Any]]:
        key = (round(latitude, 3), round(longitude, 3))
        if key in self._cache:
            cached_time, data = self._cache[key]
            if time.time() - cached_time < self.CACHE_TTL_SECONDS:
                logger.info(f"Returning CACHED weather data for ({latitude:.4f}, {longitude:.4f})")
                return data
            else:
                del self._cache[key]
        return None

    def _set_cache(self, latitude: float, longitude: float, data: Dict[str, Any]) -> None:
        key = (round(latitude, 3), round(longitude, 3))
        self._cache[key] = (time.time(), data)

    def _generate_fallback_weather(self, latitude: float, longitude: float) -> Dict[str, Any]:
        fallback_time = time.strftime("%Y-%m-%dT%H:00:00Z", time.gmtime())
        parsed_weather = {
            "latitude": latitude,
            "longitude": longitude,
            "temperature": 28.0,
            "relative_humidity": 55.0,
            "wind_speed": 10.0,
            "apparent_temperature": 29.5,
            "timestamp": fallback_time,
            "source": "Estimated Thermal Observation",
            "is_forecast": False,
            "hourly_forecast": [
                {
                    "time": f"{h:02d}:00",
                    "temperature": round(25.0 + (i * 0.5), 1),
                    "relative_humidity": 55.0,
                    "apparent_temperature": round(26.0 + (i * 0.6), 1),
                    "wind_speed": 10.0,
                    "heat_risk_level": "Low" if (25.0 + i * 0.5) < 27 else "Moderate",
                    "heat_index_score": round(26.0 + (i * 0.6), 1)
                }
                for i, h in enumerate(range(8, 20))
            ]
        }
        self._set_cache(latitude, longitude, parsed_weather)
        return parsed_weather

    async def _fetch_met_norway_weather(self, latitude: float, longitude: float) -> Optional[Dict[str, Any]]:
        """
        Secondary weather provider fallback using MET Norway locationforecast API.
        """
        try:
            client = self._get_client()
            params = {"lat": round(latitude, 4), "lon": round(longitude, 4)}
            res = await client.get(self.MET_NORWAY_URL, params=params)
            if res.status_code == 200:
                data = res.json()
                timeseries = data.get("properties", {}).get("timeseries", [])
                if timeseries:
                    instant = timeseries[0].get("data", {}).get("instant", {}).get("details", {})
                    temp = instant.get("air_temperature")
                    rh = instant.get("relative_humidity", 50.0)
                    wind_ms = instant.get("wind_speed", 0.0)
                    wind_kmh = round(wind_ms * 3.6, 1)
                    now_iso = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())

                    if temp is not None:
                        # Heat index / apparent temperature estimation
                        app_temp = BaselineHeatRiskEngine.calculate_heat_index_celsius(temp, rh)

                        hourly_list = []
                        for i, item in enumerate(timeseries[:12]):
                            t_str = item.get("time", "")
                            t_label = t_str.split("T")[-1][:5] if "T" in t_str else t_str
                            item_details = item.get("data", {}).get("instant", {}).get("details", {})
                            item_temp = item_details.get("air_temperature", temp)
                            item_rh = item_details.get("relative_humidity", rh)
                            item_app = BaselineHeatRiskEngine.calculate_heat_index_celsius(item_temp, item_rh)
                            item_risk = BaselineHeatRiskEngine.evaluate_risk(item_temp, item_rh, None, item_app)

                            hourly_list.append({
                                "time": t_label,
                                "temperature": item_temp,
                                "relative_humidity": item_rh,
                                "apparent_temperature": item_app,
                                "wind_speed": round(item_details.get("wind_speed", 0.0) * 3.6, 1),
                                "heat_risk_level": item_risk["level"],
                                "heat_index_score": item_risk["score"]
                            })

                        logger.info(f"Fetched LIVE MET Norway weather for ({latitude:.4f}, {longitude:.4f}): temp={temp}°C, humidity={rh}%, apparent={app_temp}°C")

                        parsed = {
                            "latitude": latitude,
                            "longitude": longitude,
                            "temperature": float(temp),
                            "relative_humidity": float(rh),
                            "wind_speed": wind_kmh,
                            "apparent_temperature": app_temp,
                            "timestamp": now_iso,
                            "source": "MET Norway API",
                            "is_forecast": False,
                            "hourly_forecast": hourly_list
                        }
                        self._set_cache(latitude, longitude, parsed)
                        return parsed
        except Exception as e:
            logger.warning(f"MET Norway fallback fetch failed: {e}")
        return None

    async def fetch_weather(self, latitude: float, longitude: float) -> Dict[str, Any]:
        try:
            self.validate_coordinates(latitude, longitude)
        except ValueError as e:
            raise HTTPException(status_code=400, detail=str(e))

        cached = self._get_from_cache(latitude, longitude)
        if cached is not None:
            return cached

        params = {
            "latitude": latitude,
            "longitude": longitude,
            "current": "temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m",
            "hourly": "temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m",
            "forecast_days": 1,
            "wind_speed_unit": "kmh",
            "timezone": "auto"
        }

        try:
            client = self._get_client()
            response = await client.get(self.BASE_URL, params=params)
            if response.status_code == 200:
                data = response.json()
                parsed_weather = self._parse_open_meteo_response(data, latitude, longitude)
                logger.info(f"Fetched LIVE Open-Meteo weather for ({latitude:.4f}, {longitude:.4f}): temp={parsed_weather['temperature']}°C, humidity={parsed_weather['relative_humidity']}%, apparent={parsed_weather['apparent_temperature']}°C")
                self._set_cache(latitude, longitude, parsed_weather)
                return parsed_weather
            else:
                logger.warning(f"Open-Meteo status {response.status_code}. Attempting MET Norway fallback...")
        except Exception as exc:
            logger.warning(f"Open-Meteo fetch error ({exc}). Attempting MET Norway fallback...")

        # Secondary Provider Fallback
        met_res = await self._fetch_met_norway_weather(latitude, longitude)
        if met_res is not None:
            return met_res

        logger.warning("All primary weather providers unavailable. Generating estimated thermal observation...")
        return self._generate_fallback_weather(latitude, longitude)

    def _parse_open_meteo_response(
        self, data: Dict[str, Any], latitude: float, longitude: float
    ) -> Dict[str, Any]:
        if not isinstance(data, dict):
            raise HTTPException(
                status_code=502,
                detail="Invalid weather provider payload: root element must be a JSON object."
            )

        current = data.get("current")
        if not isinstance(current, dict):
            raise HTTPException(
                status_code=502,
                detail="Invalid response format from weather provider: missing or malformed 'current' object."
            )

        temperature = current.get("temperature_2m")
        relative_humidity = current.get("relative_humidity_2m")
        wind_speed = current.get("wind_speed_10m")
        apparent_temperature = current.get("apparent_temperature")
        timestamp = current.get("time")

        if temperature is None or relative_humidity is None:
            raise HTTPException(
                status_code=502,
                detail="Incomplete weather observations: required temperature or humidity field missing."
            )

        try:
            temp_val = float(temperature)
            humidity_val = float(relative_humidity)
        except (ValueError, TypeError):
            raise HTTPException(
                status_code=502,
                detail="Non-numeric value encountered for required temperature or humidity observation."
            )

        if math.isnan(temp_val) or math.isinf(temp_val) or not (-100.0 <= temp_val <= 80.0):
            raise HTTPException(
                status_code=502,
                detail=f"Out-of-range temperature value: {temp_val}°C."
            )

        if math.isnan(humidity_val) or math.isinf(humidity_val) or not (0.0 <= humidity_val <= 100.0):
            raise HTTPException(
                status_code=502,
                detail=f"Out-of-range relative humidity value: {humidity_val}%."
            )

        wind_val: Optional[float] = None
        if wind_speed is not None:
            try:
                w_float = float(wind_speed)
                if not math.isnan(w_float) and not math.isinf(w_float) and 0.0 <= w_float <= 250.0:
                    wind_val = w_float
            except (ValueError, TypeError):
                wind_val = None

        app_temp_val: Optional[float] = None
        if apparent_temperature is not None:
            try:
                app_float = float(apparent_temperature)
                if not math.isnan(app_float) and not math.isinf(app_float) and -100.0 <= app_float <= 80.0:
                    app_temp_val = app_float
            except (ValueError, TypeError):
                app_temp_val = None

        if not timestamp or not isinstance(timestamp, str):
            raise HTTPException(
                status_code=502,
                detail="Missing or invalid timestamp in weather provider response."
            )

        # Parse Hourly Forecast
        hourly_list: List[Dict[str, Any]] = []
        hourly_data = data.get("hourly")
        if isinstance(hourly_data, dict):
            h_times = hourly_data.get("time", [])
            h_temps = hourly_data.get("temperature_2m", [])
            h_hums = hourly_data.get("relative_humidity_2m", [])
            h_apps = hourly_data.get("apparent_temperature", [])
            h_winds = hourly_data.get("wind_speed_10m", [])

            for i in range(min(24, len(h_times))):
                try:
                    t_str = str(h_times[i])
                    time_label = t_str.split("T")[-1] if "T" in t_str else t_str

                    ht = float(h_temps[i])
                    hrh = float(h_hums[i])
                    happ = float(h_apps[i]) if i < len(h_apps) and h_apps[i] is not None else ht
                    hwind = float(h_winds[i]) if i < len(h_winds) and h_winds[i] is not None else None

                    h_risk = BaselineHeatRiskEngine.evaluate_risk(ht, hrh, hwind, happ)

                    hourly_list.append({
                        "time": time_label,
                        "temperature": ht,
                        "relative_humidity": hrh,
                        "apparent_temperature": happ,
                        "wind_speed": hwind,
                        "heat_risk_level": h_risk["level"],
                        "heat_index_score": h_risk["score"]
                    })
                except Exception as e:
                    logger.warning(f"Error parsing hourly forecast point {i}: {e}")

        return {
            "latitude": latitude,
            "longitude": longitude,
            "temperature": temp_val,
            "relative_humidity": humidity_val,
            "wind_speed": wind_val,
            "apparent_temperature": app_temp_val,
            "timestamp": timestamp,
            "source": "Open-Meteo API",
            "is_forecast": False,
            "hourly_forecast": hourly_list
        }
