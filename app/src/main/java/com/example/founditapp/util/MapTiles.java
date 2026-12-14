package com.example.founditapp.util;

import android.content.Context;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.MapTileIndex;

public class MapTiles {

    private static final String CARTO_KEY = "cb1_5iqr_1_559d49d4dc5e520012b7f204";

    public static void init(Context context) {
        Context ctx = context.getApplicationContext();
        Configuration.getInstance().load(ctx,
                ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue("FoundItApp/1.0");
    }

    public static XYTileSource create() {
        return new XYTileSource(
                "CartoVoyagerKey", 0, 19, 256, ".png",
                new String[]{"https://basemaps.cartocdn.com/rastertiles/voyager/"},
                "© OpenStreetMap contributors © CARTO") {
            @Override
            public String getTileURLString(long pMapTileIndex) {
                return getBaseUrl()
                        + MapTileIndex.getZoom(pMapTileIndex) + "/"
                        + MapTileIndex.getX(pMapTileIndex) + "/"
                        + MapTileIndex.getY(pMapTileIndex)
                        + mImageFilenameEnding
                        + "?key=" + CARTO_KEY;
            }
        };
    }
}
