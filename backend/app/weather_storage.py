import os
import json
import time
import math
import logging
import asyncio
from typing import Dict, Any, Optional, List

logger = logging.getLogger("heathealth-weather-storage")

DATA_DIR = os.path.join(os.path.dirname(os.path.dirname(__file__)), "app", "data")
os.makedirs(DATA_DIR, exist_ok=True)
WEATHER_STORAGE_FILE = os.path.join(DATA_DIR, "weather_store.json")

DEFAULT_TRACKED_LOCATIONS = [
    {"id": "col_iisc", "name": "IISc Campus", "latitude": 13.0197, "longitude": 77.5662},
    {"id": "col_rvce", "name": "RVCE Campus", "latitude": 12.9237, "longitude": 77.4987},
    {"id": "col_bmsce", "name": "BMSCE Campus", "latitude": 12.9410, "longitude": 77.5655},
    {"id": "col_pes", "name": "PES University", "latitude": 12.9344, "longitude": 77.5345},
    {"id": "col_msrit", "name": "Ramaiah IT", "latitude": 13.0308, "longitude": 77.5648},
    {"id": "col_rnsit", "name": "RNSIT Campus", "latitude": 12.9007, "longitude": 77.5186},
    {"id": "col_du", "name": "Delhi University", "latitude": 28.6139, "longitude": 77.2090},
    {"id": "col_iitb", "name": "IIT Bombay", "latitude": 19.0760, "longitude": 72.8777},
    {"id": "col_iitm", "name": "IIT Madras", "latitude": 13.0067, "longitude": 80.2372},
    {"id": "col_ju", "name": "Jadavpur University", "latitude": 22.4989, "longitude": 88.3713},
]

def make_location_key(lat: float, lng: float) -> str:
    return f"{round(lat, 3):.3f},{round(lng, 3):.3f}"

class WeatherStorage:
    """
    Persistent store for background-fetched weather metrics indexed by location.
    Saves validated observations and tracks active locations.
    """
    def __init__(self):
        self._tracked_locations: Dict[str, Dict[str, Any]] = {}
        self._weather_records: Dict[str, Dict[str, Any]] = {}
        self._lock = asyncio.Lock()

        # Seed default tracked locations
        for loc in DEFAULT_TRACKED_LOCATIONS:
            key = make_location_key(loc["latitude"], loc["longitude"])
            self._tracked_locations[key] = {
                "latitude": loc["latitude"],
                "longitude": loc["longitude"],
                "location_label": loc["name"]
            }

        self.load_from_disk()

    def register_location(self, latitude: float, longitude: float, location_label: Optional[str] = None) -> str:
        key = make_location_key(latitude, longitude)
        label = location_label or f"Location ({latitude:.2f}, {longitude:.2f})"
        if key not in self._tracked_locations or (location_label and self._tracked_locations[key]["location_label"] != location_label):
            self._tracked_locations[key] = {
                "latitude": latitude,
                "longitude": longitude,
                "location_label": label
            }
            logger.info(f"Registered location for background weather tracking: {label} [{key}]")
            self.save_to_disk()
        return key

    def get_tracked_locations(self) -> List[Dict[str, Any]]:
        return list(self._tracked_locations.values())

    def get_weather(self, latitude: float, longitude: float) -> Optional[Dict[str, Any]]:
        key = make_location_key(latitude, longitude)
        record = self._weather_records.get(key)
        if not record:
            # Fallback: find nearest location within ~5km (0.05 deg)
            best_dist = 0.05
            for k, v in self._weather_records.items():
                rec_lat = v.get("latitude", 0.0)
                rec_lng = v.get("longitude", 0.0)
                dist = math.hypot(latitude - rec_lat, longitude - rec_lng)
                if dist < best_dist:
                    best_dist = dist
                    record = v
        return record

    def save_weather_record(self, latitude: float, longitude: float, weather_data: Dict[str, Any]) -> None:
        key = make_location_key(latitude, longitude)
        now_iso = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())

        # Ensure location metadata
        weather_data["latitude"] = latitude
        weather_data["longitude"] = longitude
        weather_data["last_successful_update_timestamp"] = now_iso
        weather_data["is_stale"] = False

        self._weather_records[key] = weather_data
        self.save_to_disk()

    def mark_stale(self, latitude: float, longitude: float) -> None:
        key = make_location_key(latitude, longitude)
        if key in self._weather_records:
            self._weather_records[key]["is_stale"] = True
            self.save_to_disk()

    def load_from_disk(self) -> None:
        if os.path.exists(WEATHER_STORAGE_FILE):
            try:
                with open(WEATHER_STORAGE_FILE, "r", encoding="utf-8") as f:
                    data = json.load(f)
                    if "tracked_locations" in data:
                        for k, v in data["tracked_locations"].items():
                            self._tracked_locations[k] = v
                    if "weather_records" in data:
                        self._weather_records = data["weather_records"]
                logger.info(f"Loaded {len(self._weather_records)} weather records for {len(self._tracked_locations)} locations from disk.")
            except Exception as e:
                logger.warning(f"Error reading weather_store.json: {e}. Initializing fresh storage.")

    def save_to_disk(self) -> None:
        tmp_file = WEATHER_STORAGE_FILE + ".tmp"
        try:
            payload = {
                "tracked_locations": self._tracked_locations,
                "weather_records": self._weather_records,
                "last_saved": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())
            }
            with open(tmp_file, "w", encoding="utf-8") as f:
                json.dump(payload, f, indent=2)
                f.flush()
                os.fsync(f.fileno())
            os.replace(tmp_file, WEATHER_STORAGE_FILE)
        except Exception as e:
            logger.warning(f"Failed to persist weather_store.json: {e}")
            if os.path.exists(tmp_file):
                try:
                    os.remove(tmp_file)
                except Exception:
                    pass
