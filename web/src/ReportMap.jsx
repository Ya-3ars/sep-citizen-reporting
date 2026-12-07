import { useEffect, useRef, useState } from 'react';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
export default function ReportMap({ latitude, longitude }) {
  const container = useRef(null);
  const [failed, setFailed] = useState(false);
  useEffect(() => {
    const map = L.map(container.current, {
      scrollWheelZoom: false,
      fadeAnimation: false,
      zoomAnimation: false,
      markerZoomAnimation: false,
    }).setView([latitude, longitude], 16);
    const tiles = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap-Mitwirkende</a>',
    }).addTo(map);
    tiles.on('tileerror', () => setFailed(true));
    tiles.on('tileload', () => setFailed(false));
    L.circleMarker([latitude, longitude], {
      radius: 7,
      color: '#fff',
      weight: 2,
      fillColor: '#171717',
      fillOpacity: 1,
    }).addTo(map);
    const resize = new ResizeObserver(() => map.invalidateSize());
    resize.observe(container.current);
    return () => {
      resize.disconnect();
      map.remove();
    };
  }, [latitude, longitude]);
  return (
    <>
      <div
        className="location-map"
        ref={container}
        role="region"
        aria-label="Karte des gemeldeten Ortes"
      />
      {failed && (
        <p className="error" role="status">
          Kartenkacheln nicht verfügbar. Die gespeicherten Koordinaten bleiben sichtbar.
        </p>
      )}
    </>
  );
}
