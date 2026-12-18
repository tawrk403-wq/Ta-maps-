package com.example.data.provider

import com.example.data.model.MapLayerMode

object MapStyleProvider {

    /**
     * Generates MapLibre Style JSON strings with verified open-data
     * & licensed tile sources and explicit attribution.
     */
    fun getStyleJson(mode: MapLayerMode, darkAppearance: Boolean = true): String {
        return when (mode) {
            MapLayerMode.STANDARD -> {
                val bg = if (darkAppearance) "#07172B" else "#F2F6FB"
                """
                {
                  "version": 8,
                  "name": "TA MAPS Street",
                  "sources": {
                    "osm-tiles": {
                      "type": "raster",
                      "tiles": ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
                      "tileSize": 256,
                      "attribution": "© OpenStreetMap contributors | TA MAPS"
                    }
                  },
                  "layers": [
                    {
                      "id": "background",
                      "type": "background",
                      "paint": { "background-color": "$bg" }
                    },
                    {
                      "id": "osm-layer",
                      "type": "raster",
                      "source": "osm-tiles",
                      "minzoom": 0,
                      "maxzoom": 19,
                      "paint": {
                        "raster-brightness-max": ${if (darkAppearance) 0.74 else 1.0},
                        "raster-saturation": ${if (darkAppearance) -0.15 else 0.05},
                        "raster-contrast": ${if (darkAppearance) 0.14 else 0.0}
                      }
                    }
                  ]
                }
                """.trimIndent()
            }

            MapLayerMode.SATELLITE -> {
                """
                {
                  "version": 8,
                  "name": "TA MAPS Satellite",
                  "sources": {
                    "esri-satellite": {
                      "type": "raster",
                      "tiles": ["https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"],
                      "tileSize": 256,
                      "maxzoom": 18,
                      "attribution": "Imagery © Esri, Maxar, Earthstar Geographics"
                    }
                  },
                  "layers": [
                    {
                      "id": "background",
                      "type": "background",
                      "paint": { "background-color": "#040B16" }
                    },
                    {
                      "id": "esri-satellite-layer",
                      "type": "raster",
                      "source": "esri-satellite",
                      "minzoom": 0,
                      "maxzoom": 18
                    }
                  ]
                }
                """.trimIndent()
            }

            MapLayerMode.HYBRID -> {
                """
                {
                  "version": 8,
                  "name": "TA MAPS Hybrid",
                  "sources": {
                    "esri-satellite": {
                      "type": "raster",
                      "tiles": ["https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"],
                      "tileSize": 256,
                      "maxzoom": 18,
                      "attribution": "Imagery © Esri, Maxar | Labels © OpenStreetMap & CARTO"
                    },
                    "carto-labels": {
                      "type": "raster",
                      "tiles": ["https://basemaps.cartocdn.com/dark_only_labels/{z}/{x}/{y}.png"],
                      "tileSize": 256,
                      "maxzoom": 19,
                      "attribution": "© OpenStreetMap contributors © CARTO"
                    }
                  },
                  "layers": [
                    {
                      "id": "background",
                      "type": "background",
                      "paint": { "background-color": "#040B16" }
                    },
                    {
                      "id": "esri-satellite-layer",
                      "type": "raster",
                      "source": "esri-satellite",
                      "minzoom": 0,
                      "maxzoom": 18
                    },
                    {
                      "id": "carto-labels-layer",
                      "type": "raster",
                      "source": "carto-labels",
                      "minzoom": 0,
                      "maxzoom": 19
                    }
                  ]
                }
                """.trimIndent()
            }

            MapLayerMode.TERRAIN -> {
                """
                {
                  "version": 8,
                  "name": "TA MAPS Terrain",
                  "sources": {
                    "opentopo": {
                      "type": "raster",
                      "tiles": ["https://tile.opentopomap.org/{z}/{x}/{y}.png"],
                      "tileSize": 256,
                      "maxzoom": 17,
                      "attribution": "Map data © OpenStreetMap, SRTM | Style © OpenTopoMap (CC-BY-SA)"
                    }
                  },
                  "layers": [
                    {
                      "id": "background",
                      "type": "background",
                      "paint": { "background-color": "#0B1F36" }
                    },
                    {
                      "id": "opentopo-layer",
                      "type": "raster",
                      "source": "opentopo",
                      "minzoom": 0,
                      "maxzoom": 17,
                      "paint": {
                        "raster-brightness-max": 0.88,
                        "raster-contrast": 0.1
                      }
                    }
                  ]
                }
                """.trimIndent()
            }

            MapLayerMode.MAP_3D -> {
                """
                {
                  "version": 8,
                  "name": "TA MAPS 3D",
                  "sources": {
                    "openfreemap": {
                      "type": "vector",
                      "url": "https://tiles.openfreemap.org/planet"
                    }
                  },
                  "layers": [
                    {
                      "id": "background",
                      "type": "background",
                      "paint": { "background-color": "#07172B" }
                    },
                    {
                      "id": "water",
                      "type": "fill",
                      "source": "openfreemap",
                      "source-layer": "water",
                      "paint": { "fill-color": "#0A2B4E" }
                    },
                    {
                      "id": "landuse-park",
                      "type": "fill",
                      "source": "openfreemap",
                      "source-layer": "park",
                      "paint": { "fill-color": "#0D2D34" }
                    },
                    {
                      "id": "roads-minor",
                      "type": "line",
                      "source": "openfreemap",
                      "source-layer": "transportation",
                      "paint": {
                        "line-color": "#1E4976",
                        "line-width": 1.6
                      }
                    },
                    {
                      "id": "roads-major",
                      "type": "line",
                      "source": "openfreemap",
                      "source-layer": "transportation",
                      "filter": ["in", "class", "motorway", "trunk", "primary"],
                      "paint": {
                        "line-color": "#168BFF",
                        "line-width": 3.0
                      }
                    },
                    {
                      "id": "buildings-3d",
                      "type": "fill-extrusion",
                      "source": "openfreemap",
                      "source-layer": "building",
                      "minzoom": 13,
                      "paint": {
                        "fill-extrusion-color": "#183B66",
                        "fill-extrusion-height": ["coalesce", ["get", "render_height"], 16],
                        "fill-extrusion-base": ["coalesce", ["get", "render_min_height"], 0],
                        "fill-extrusion-opacity": 0.88
                      }
                    }
                  ]
                }
                """.trimIndent()
            }
        }
    }

    fun getAttributionText(mode: MapLayerMode): String = when (mode) {
        MapLayerMode.STANDARD -> "© OpenStreetMap contributors (ODbL)"
        MapLayerMode.SATELLITE -> "Imagery © Esri, Maxar — Licensed Online View"
        MapLayerMode.HYBRID -> "Imagery © Esri • Labels © OpenStreetMap & CARTO"
        MapLayerMode.TERRAIN -> "© OpenStreetMap & SRTM via OpenTopoMap (CC-BY-SA)"
        MapLayerMode.MAP_3D -> "© OpenFreeMap & OpenStreetMap contributors (ODbL)"
    }
}
