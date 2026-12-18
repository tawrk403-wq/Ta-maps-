package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.MapLayerMode
import com.example.data.model.ParkingSpot
import com.example.data.model.PlaceItem
import com.example.data.model.RoadReport
import com.example.data.provider.MapStyleProvider
import com.example.ui.viewmodel.MapCameraState
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

private const val SRC_GPS = "ta_src_gps"
private const val LYR_GPS_HALO = "ta_lyr_gps_halo"
private const val LYR_GPS_DOT = "ta_lyr_gps_dot"

private const val SRC_PLACES = "ta_src_places"
private const val LYR_PLACES = "ta_lyr_places"

private const val SRC_ROUTE_ALT = "ta_src_route_alt"
private const val LYR_ROUTE_ALT = "ta_lyr_route_alt"

private const val SRC_ROUTE = "ta_src_route"
private const val LYR_ROUTE_GLOW = "ta_lyr_route_glow"
private const val LYR_ROUTE = "ta_lyr_route"

private const val SRC_DEST_PIN = "ta_src_dest_pin"
private const val LYR_DEST_HALO = "ta_lyr_dest_halo"
private const val LYR_DEST_PIN = "ta_lyr_dest_pin"

private const val SRC_TRAFFIC = "ta_src_traffic"
private const val LYR_TRAFFIC = "ta_lyr_traffic"

private const val SRC_CLOSURES = "ta_src_closures"
private const val LYR_CLOSURES = "ta_lyr_closures"

private const val SRC_PARKING = "ta_src_parking"
private const val LYR_PARKING = "ta_lyr_parking"

@Composable
fun TaMapsLibreMapView(
    cameraState: MapCameraState,
    layerMode: MapLayerMode,
    darkMapAppearance: Boolean,
    gpsLat: Double,
    gpsLon: Double,
    places: List<PlaceItem> = emptyList(),
    routePoints: List<Pair<Double, Double>> = emptyList(),
    alternativeRoutePoints: List<List<Pair<Double, Double>>> = emptyList(),
    destinationPlace: PlaceItem? = null,
    parkingSpot: ParkingSpot? = null,
    roadReports: List<RoadReport> = emptyList(),
    showTrafficOverlay: Boolean = true,
    isGpsLive: Boolean = false,
    gpsAccuracyMeters: Float = 0f,
    onMapTap: ((Double, Double) -> Unit)? = null,
    onMapReadyCallback: ((MapLibreMap) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    remember(context) {
        MapLibre.getInstance(context.applicationContext)
        true
    }

    val mapView = remember {
        MapView(context).apply { onCreate(null) }
    }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var loadedStyleKey by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner, mapView) {
        var isStarted = false
        var isResumed = false
        var isDestroyed = false
        val observer = LifecycleEventObserver { _, event ->
            if (isDestroyed) return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_START -> if (!isStarted) {
                    isStarted = true
                    runCatching { mapView.onStart() }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (!isStarted) {
                        isStarted = true
                        runCatching { mapView.onStart() }
                    }
                    if (!isResumed) {
                        isResumed = true
                        runCatching { mapView.onResume() }
                    }
                }
                Lifecycle.Event.ON_PAUSE -> if (isResumed) {
                    isResumed = false
                    runCatching { mapView.onPause() }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (isResumed) {
                        isResumed = false
                        runCatching { mapView.onPause() }
                    }
                    if (isStarted) {
                        isStarted = false
                        runCatching { mapView.onStop() }
                    }
                }
                Lifecycle.Event.ON_DESTROY -> if (!isDestroyed) {
                    isDestroyed = true
                    isResumed = false
                    isStarted = false
                    runCatching { mapView.onDestroy() }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (!isDestroyed) {
                isDestroyed = true
                if (isResumed) {
                    isResumed = false
                    runCatching { mapView.onPause() }
                }
                if (isStarted) {
                    isStarted = false
                    runCatching { mapView.onStop() }
                }
                runCatching { mapView.onDestroy() }
            }
        }
    }

    val styleKey = "${layerMode.key}_$darkMapAppearance"
    LaunchedEffect(mapLibreMap, styleKey) {
        val map = mapLibreMap ?: return@LaunchedEffect
        if (loadedStyleKey != styleKey) {
            val styleJson = MapStyleProvider.getStyleJson(layerMode, darkMapAppearance)
            runCatching {
                map.setStyle(Style.Builder().fromJson(styleJson)) { style ->
                    loadedStyleKey = styleKey
                    setupOverlayLayers(style)
                    updateOverlays(
                        style = style,
                        gpsLat = gpsLat,
                        gpsLon = gpsLon,
                        places = places,
                        routePoints = routePoints,
                        alternativeRoutePoints = alternativeRoutePoints,
                        destinationPlace = destinationPlace,
                        parkingSpot = parkingSpot,
                        roadReports = if (showTrafficOverlay) roadReports else emptyList(),
                        isGpsLive = isGpsLive,
                        gpsAccuracyMeters = gpsAccuracyMeters,
                    )
                }
            }
        }
    }

    LaunchedEffect(
        mapLibreMap,
        gpsLat,
        gpsLon,
        places,
        routePoints,
        alternativeRoutePoints,
        destinationPlace,
        parkingSpot,
        roadReports,
        showTrafficOverlay,
        isGpsLive,
        gpsAccuracyMeters,
        loadedStyleKey,
    ) {
        val style = mapLibreMap?.style ?: return@LaunchedEffect
        if (style.isFullyLoaded) {
            updateOverlays(
                style = style,
                gpsLat = gpsLat,
                gpsLon = gpsLon,
                places = places,
                routePoints = routePoints,
                alternativeRoutePoints = alternativeRoutePoints,
                destinationPlace = destinationPlace,
                parkingSpot = parkingSpot,
                roadReports = if (showTrafficOverlay) roadReports else emptyList(),
                isGpsLive = isGpsLive,
                gpsAccuracyMeters = gpsAccuracyMeters,
            )
        }
    }

    LaunchedEffect(mapLibreMap, cameraState) {
        val map = mapLibreMap ?: return@LaunchedEffect
        if (!cameraState.latitude.isFinite() || !cameraState.longitude.isFinite() || !cameraState.zoom.isFinite()) {
            return@LaunchedEffect
        }
        runCatching {
            val position = CameraPosition.Builder()
                .target(LatLng(cameraState.latitude, cameraState.longitude))
                .zoom(cameraState.zoom.coerceIn(2.0, 20.0))
                .tilt(if (cameraState.tilt.isFinite()) cameraState.tilt.coerceIn(0.0, 60.0) else 0.0)
                .bearing(if (cameraState.bearing.isFinite()) cameraState.bearing else 0.0)
                .build()
            map.animateCamera(CameraUpdateFactory.newCameraPosition(position), 420)
        }
    }

    AndroidView(
        factory = {
            mapView.getMapAsync { map ->
                map.uiSettings.apply {
                    isCompassEnabled = false
                    isLogoEnabled = false
                    isAttributionEnabled = true
                    isRotateGesturesEnabled = true
                    isTiltGesturesEnabled = true
                }
                map.addOnMapClickListener { latLng ->
                    onMapTap?.invoke(latLng.latitude, latLng.longitude)
                    true
                }
                mapLibreMap = map
                onMapReadyCallback?.invoke(map)
            }
            mapView
        },
        modifier = modifier,
    )
}

private fun setupOverlayLayers(style: Style) {
    // GREEN: Verified shortcut / alternative route
    if (style.getSource(SRC_ROUTE_ALT) == null) {
        style.addSource(GeoJsonSource(SRC_ROUTE_ALT))
        style.addLayer(
            LineLayer(LYR_ROUTE_ALT, SRC_ROUTE_ALT).withProperties(
                PropertyFactory.lineColor("#20C997"),
                PropertyFactory.lineWidth(4.5f),
                PropertyFactory.lineOpacity(0.85f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
            )
        )
    }

    // GLOWING BLUE: Recommended / selected route
    if (style.getSource(SRC_ROUTE) == null) {
        style.addSource(GeoJsonSource(SRC_ROUTE))
        style.addLayer(
            LineLayer(LYR_ROUTE_GLOW, SRC_ROUTE).withProperties(
                PropertyFactory.lineColor("#38BDF8"),
                PropertyFactory.lineWidth(11.0f),
                PropertyFactory.lineOpacity(0.32f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
            )
        )
        style.addLayer(
            LineLayer(LYR_ROUTE, SRC_ROUTE).withProperties(
                PropertyFactory.lineColor("#168BFF"),
                PropertyFactory.lineWidth(5.8f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
            )
        )
    }

    // RED: Confirmed road closures / restricted points
    if (style.getSource(SRC_CLOSURES) == null) {
        style.addSource(GeoJsonSource(SRC_CLOSURES))
        style.addLayer(
            CircleLayer(LYR_CLOSURES, SRC_CLOSURES).withProperties(
                PropertyFactory.circleColor("#FF4545"),
                PropertyFactory.circleRadius(9.0f),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.2f),
            )
        )
    }

    if (style.getSource(SRC_PLACES) == null) {
        style.addSource(GeoJsonSource(SRC_PLACES))
        style.addLayer(
            CircleLayer(LYR_PLACES, SRC_PLACES).withProperties(
                PropertyFactory.circleColor("#F5BD4A"),
                PropertyFactory.circleRadius(6.5f),
                PropertyFactory.circleStrokeColor("#07172B"),
                PropertyFactory.circleStrokeWidth(2.0f),
            )
        )
    }

    if (style.getSource(SRC_TRAFFIC) == null) {
        style.addSource(GeoJsonSource(SRC_TRAFFIC))
        style.addLayer(
            CircleLayer(LYR_TRAFFIC, SRC_TRAFFIC).withProperties(
                PropertyFactory.circleColor("#FFB020"),
                PropertyFactory.circleRadius(7.0f),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(1.5f),
            )
        )
    }

    if (style.getSource(SRC_PARKING) == null) {
        style.addSource(GeoJsonSource(SRC_PARKING))
        style.addLayer(
            CircleLayer(LYR_PARKING, SRC_PARKING).withProperties(
                PropertyFactory.circleColor("#F5BD4A"),
                PropertyFactory.circleRadius(8.0f),
                PropertyFactory.circleStrokeColor("#07172B"),
                PropertyFactory.circleStrokeWidth(2.4f),
            )
        )
    }

    // RED: Prominent Destination Marker
    if (style.getSource(SRC_DEST_PIN) == null) {
        style.addSource(GeoJsonSource(SRC_DEST_PIN))
        style.addLayer(
            CircleLayer(LYR_DEST_HALO, SRC_DEST_PIN).withProperties(
                PropertyFactory.circleColor("#FF4545"),
                PropertyFactory.circleOpacity(0.28f),
                PropertyFactory.circleRadius(16.0f),
            )
        )
        style.addLayer(
            CircleLayer(LYR_DEST_PIN, SRC_DEST_PIN).withProperties(
                PropertyFactory.circleColor("#FF4545"),
                PropertyFactory.circleRadius(8.5f),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.5f),
            )
        )
    }

    // GLOWING BLUE: Live GPS Position
    if (style.getSource(SRC_GPS) == null) {
        style.addSource(GeoJsonSource(SRC_GPS))
        style.addLayer(
            CircleLayer(LYR_GPS_HALO, SRC_GPS).withProperties(
                PropertyFactory.circleColor("#38BDF8"),
                PropertyFactory.circleOpacity(0.30f),
                PropertyFactory.circleRadius(18f),
            )
        )
        style.addLayer(
            CircleLayer(LYR_GPS_DOT, SRC_GPS).withProperties(
                PropertyFactory.circleColor("#168BFF"),
                PropertyFactory.circleRadius(8.0f),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.8f),
            )
        )
    }
}

private fun updateOverlays(
    style: Style,
    gpsLat: Double,
    gpsLon: Double,
    places: List<PlaceItem>,
    routePoints: List<Pair<Double, Double>>,
    alternativeRoutePoints: List<List<Pair<Double, Double>>>,
    destinationPlace: PlaceItem?,
    parkingSpot: ParkingSpot?,
    roadReports: List<RoadReport>,
    isGpsLive: Boolean,
    gpsAccuracyMeters: Float,
) {
    if (gpsLat.isFinite() && gpsLon.isFinite()) {
        style.getSourceAs<GeoJsonSource>(SRC_GPS)?.setGeoJson(
            Feature.fromGeometry(Point.fromLngLat(gpsLon, gpsLat))
        )
    }
    style.getLayerAs<CircleLayer>(LYR_GPS_HALO)?.setProperties(
        PropertyFactory.circleColor(
            when {
                !isGpsLive -> "#A9B9CB"
                gpsAccuracyMeters > 55f -> "#FFB020"
                else -> "#38BDF8"
            }
        ),
        PropertyFactory.circleRadius(if (gpsAccuracyMeters > 55f) 24f else 18f),
    )

    val placeFeatures = places
        .filter { it.latitude.isFinite() && it.longitude.isFinite() }
        .map { Feature.fromGeometry(Point.fromLngLat(it.longitude, it.latitude)) }
    style.getSourceAs<GeoJsonSource>(SRC_PLACES)?.setGeoJson(
        FeatureCollection.fromFeatures(placeFeatures)
    )

    val activeReports = roadReports.filter { it.active }
    val closureFeatures = activeReports
        .filter { it.severity.equals("closure", ignoreCase = true) || it.severity.equals("heavy", ignoreCase = true) }
        .map { Feature.fromGeometry(Point.fromLngLat(it.longitude, it.latitude)) }
    style.getSourceAs<GeoJsonSource>(SRC_CLOSURES)?.setGeoJson(
        FeatureCollection.fromFeatures(closureFeatures)
    )

    val moderateFeatures = activeReports
        .filter { !it.severity.equals("closure", ignoreCase = true) && !it.severity.equals("heavy", ignoreCase = true) }
        .map { Feature.fromGeometry(Point.fromLngLat(it.longitude, it.latitude)) }
    style.getSourceAs<GeoJsonSource>(SRC_TRAFFIC)?.setGeoJson(
        FeatureCollection.fromFeatures(moderateFeatures)
    )

    val altFeatures = alternativeRoutePoints.mapNotNull { pts ->
        if (pts.size >= 2) {
            Feature.fromGeometry(LineString.fromLngLats(pts.map { Point.fromLngLat(it.second, it.first) }))
        } else null
    }
    style.getSourceAs<GeoJsonSource>(SRC_ROUTE_ALT)?.setGeoJson(
        FeatureCollection.fromFeatures(altFeatures)
    )

    val routeSrc = style.getSourceAs<GeoJsonSource>(SRC_ROUTE)
    if (routePoints.size >= 2) {
        val lineCoords = routePoints.map { Point.fromLngLat(it.second, it.first) }
        routeSrc?.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(lineCoords)))
    } else {
        routeSrc?.setGeoJson(FeatureCollection.fromFeatures(emptyList()))
    }

    val destSrc = style.getSourceAs<GeoJsonSource>(SRC_DEST_PIN)
    if (destinationPlace != null) {
        destSrc?.setGeoJson(Feature.fromGeometry(Point.fromLngLat(destinationPlace.longitude, destinationPlace.latitude)))
    } else {
        destSrc?.setGeoJson(FeatureCollection.fromFeatures(emptyList()))
    }

    val parkSrc = style.getSourceAs<GeoJsonSource>(SRC_PARKING)
    if (parkingSpot != null) {
        parkSrc?.setGeoJson(Feature.fromGeometry(Point.fromLngLat(parkingSpot.longitude, parkingSpot.latitude)))
    } else {
        parkSrc?.setGeoJson(FeatureCollection.fromFeatures(emptyList()))
    }
}
