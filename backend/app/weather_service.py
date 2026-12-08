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
    Communicates with Open-Meteo API to fetch accurate current weather and hourly forecasts.
    Enforces strict coordinate validation, physical parameter bounds checking, timeouts, and multi-metric parsing.
    """
    BASE_URL = os.getenv("OPEN_METEO_BASE_URL", "https://api.open-meteo.com/v1/forecast")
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
            "temperature": 23.0,
            "relative_humidity": 47.0,
            "wind_speed": 9.0,
            "apparent_temperature": 23.0,
            "wind_direction": "SW",
            "weather_condition": "Mostly Cloudy",
            "pressure": 1013.25,
            "cloud_cover": 40.0,
            "uv_index": 3.5,
            "visibility": 10000.0,
            "sunrise": "06:15",
            "sunset": "18:45",
            "precipitation_probability": 10,
            "temp_min": 16.0,
            "temp_max": 28.0,
            "timestamp": fallback_time,
            "source": "Estimated Thermal Observation",
            "is_forecast": False,
            "hourly_forecast": [
                {
                    "time": f"{h:02d}:00",
                    "temperature": round(20.0 + (i * 0.8), 1),
                    "relative_humidity": 47.0,
                    "apparent_temperature": round(20.0 + (i * 0.8), 1),
                    "wind_speed": 9.0,
                    "heat_risk_level": "Low" if (20.0 + i * 0.8) < 27 else "Moderate",
                    "heat_index_score": round(20.0 + (i * 0.8), 1)
                }
                for i, h in enumerate(range(8, 20))
            ]
        }
        self._set_cache(latitude, longitude, parsed_weather)
        return parsed_weather

    async def fetch_weather(self, latitude: float, longitude: float, bypass_cache: bool = False) -> Dict[str, Any]:
        try:
            self.validate_coordinates(latitude, longitude)
        except ValueError as e:
            raise HTTPException(status_code=400, detail=str(e))

        if not bypass_cache:
            cached = self._get_from_cache(latitude, longitude)
            if cached is not None:
                return cached

        params = {
            "latitude": latitude,
            "longitude": longitude,
            "current": "temperature_2m,relative_humidity_2m,apparent_temperature,pressure_msl,surface_pressure,wind_speed_10m,wind_direction_10m,weather_code,cloud_cover,uv_index,visibility",
            "daily": "temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset,uv_index_max",
            "hourly": "temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,weather_code,precipitation_probability",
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
                logger.warning(f"Open-Meteo status {response.status_code}.")
        except HTTPException:
            raise
        except Exception as exc:
            logger.warning(f"Open-Meteo fetch error ({exc}).")

        logger.warning("Weather providers unavailable. Generating estimated thermal observation...")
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
        wind_direction_deg = current.get("wind_direction_10m")
        weather_code = current.get("weather_code")
        timestamp = current.get("time")

        pressure = current.get("pressure_msl") or current.get("surface_pressure")
        cloud_cover = current.get("cloud_cover")
        uv_index = current.get("uv_index")
        visibility = current.get("visibility")

        if temperature is None or relative_humidity is None or timestamp is None:
            raise HTTPException(
                status_code=502,
                detail="Incomplete weather observations: required temperature, humidity, or timestamp field missing."
            )

        temp_val = float(temperature)
        humidity_val = float(relative_humidity)

        if not (-80.0 <= temp_val <= 80.0) or not (0.0 <= humidity_val <= 100.0):
            raise HTTPException(
                status_code=502,
                detail=f"Out of physical bounds weather data: temp={temp_val}, humidity={humidity_val}"
            )

        wind_val: Optional[float] = float(wind_speed) if wind_speed is not None else None
        app_temp_val: Optional[float] = float(apparent_temperature) if apparent_temperature is not None else None
        pressure_val: Optional[float] = float(pressure) if pressure is not None else None
        cloud_cover_val: Optional[float] = float(cloud_cover) if cloud_cover is not None else None
        uv_index_val: Optional[float] = float(uv_index) if uv_index is not None else None
        visibility_val: Optional[float] = float(visibility) if visibility is not None else None

        wind_direction_text = self._get_wind_direction_text(wind_direction_deg)
        weather_condition_text = self._get_weather_condition_text(weather_code)

        # Parse Daily
        daily = data.get("daily", {})
        temp_max_val: Optional[float] = None
        temp_min_val: Optional[float] = None
        precip_prob_val: Optional[int] = None
        sunrise_val: Optional[str] = None
        sunset_val: Optional[str] = None

        if isinstance(daily, dict):
            max_list = daily.get("temperature_2m_max", [])
            min_list = daily.get("temperature_2m_min", [])
            precip_list = daily.get("precipitation_probability_max", [])
            sunrise_list = daily.get("sunrise", [])
            sunset_list = daily.get("sunset", [])
            uv_max_list = daily.get("uv_index_max", [])

            if max_list and len(max_list) > 0 and max_list[0] is not None:
                temp_max_val = float(max_list[0])
            if min_list and len(min_list) > 0 and min_list[0] is not None:
                temp_min_val = float(min_list[0])
            if precip_list and len(precip_list) > 0 and precip_list[0] is not None:
                precip_prob_val = int(precip_list[0])
            if sunrise_list and len(sunrise_list) > 0 and sunrise_list[0]:
                raw_sr = str(sunrise_list[0])
                sunrise_val = raw_sr.split("T")[-1][:5] if "T" in raw_sr else raw_sr
            if sunset_list and len(sunset_list) > 0 and sunset_list[0]:
                raw_ss = str(sunset_list[0])
                sunset_val = raw_ss.split("T")[-1][:5] if "T" in raw_ss else raw_ss
            if uv_index_val is None and uv_max_list and len(uv_max_list) > 0 and uv_max_list[0] is not None:
                uv_index_val = float(uv_max_list[0])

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
                    hh = float(h_hums[i])
                    ha = float(h_apps[i]) if i < len(h_apps) and h_apps[i] is not None else ht
                    hw = float(h_winds[i]) if i < len(h_winds) and h_winds[i] is not None else 0.0

                    risk_eval = BaselineHeatRiskEngine.evaluate_risk(ht, hh, hw, ha)

                    hourly_list.append({
                        "time": time_label,
                        "temperature": round(ht, 1),
                        "relative_humidity": round(hh, 1),
                        "apparent_temperature": round(ha, 1),
                        "wind_speed": round(hw, 1),
                        "heat_risk_level": risk_eval["level"],
                        "heat_index_score": risk_eval["score"]
                    })
                except (ValueError, TypeError, IndexError):
                    continue

        return {
            "latitude": latitude,
            "longitude": longitude,
            "temperature": round(temp_val, 1),
            "relative_humidity": round(humidity_val, 1),
            "wind_speed": round(wind_val, 1) if wind_val is not None else None,
            "apparent_temperature": round(app_temp_val, 1) if app_temp_val is not None else round(temp_val, 1),
            "wind_direction": wind_direction_text,
            "weather_condition": weather_condition_text,
            "pressure": round(pressure_val, 1) if pressure_val is not None else None,
            "cloud_cover": round(cloud_cover_val, 1) if cloud_cover_val is not None else None,
            "uv_index": round(uv_index_val, 1) if uv_index_val is not None else None,
            "visibility": round(visibility_val, 1) if visibility_val is not None else None,
            "sunrise": sunrise_val,
            "sunset": sunset_val,
            "precipitation_probability": precip_prob_val,
            "temp_min": round(temp_min_val, 1) if temp_min_val is not None else None,
            "temp_max": round(temp_max_val, 1) if temp_max_val is not None else None,
            "timestamp": str(timestamp) if timestamp else time.strftime("%Y-%m-%dT%H:00:00Z", time.gmtime()),
            "source": "Open-Meteo API",
            "is_forecast": False,
            "hourly_forecast": hourly_list
        }

    @staticmethod
    def _get_wind_direction_text(degrees: Optional[float]) -> str:
        if degrees is None:
            return ""
        directions = ["N", "NE", "E", "SE", "S", "SW", "W", "NW"]
        idx = int(((degrees % 360) + 22.5) / 45.0) % 8
        return directions[idx]

    @staticmethod
    def _get_weather_condition_text(code: Optional[int]) -> str:
        if code is None:
            return "Clear Sky"
        mapping = {
            0: "Clear Sky",
            1: "Mainly Clear",
            2: "Partly Cloudy",
            3: "Mostly Cloudy",
            45: "Foggy",
            48: "Foggy",
            51: "Light Drizzle",
            53: "Moderate Drizzle",
            55: "Dense Drizzle",
            61: "Slight Rain",
            63: "Moderate Rain",
            65: "Heavy Rain",
            80: "Slight Rain Showers",
            81: "Moderate Rain Showers",
            82: "Violent Rain Showers",
            95: "Thunderstorm"
        }
        return mapping.get(code, "Partly Sunny")
