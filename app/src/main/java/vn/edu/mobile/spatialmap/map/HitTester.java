package vn.edu.mobile.spatialmap.map;

import java.util.List;
import vn.edu.mobile.spatialmap.model.MapObject;

/** Exact rectangles win; optional screen-space tolerance never crosses an exact hit. */
public final class HitTester {
    private HitTester() { }

    public static MapObject hit(List<MapObject> objects, float wx, float wy, float scale) {
        MapObject nearest = null;
        float bestDistance = Float.MAX_VALUE;
        float bestArea = Float.MAX_VALUE;
        for (MapObject object : objects) {
            float area = object.bounds.width() * object.bounds.height();
            if (object.bounds.contains(wx, wy)) {
                if (bestDistance > 0 || area < bestArea) {
                    nearest = object;
                    bestDistance = 0;
                    bestArea = area;
                }
                continue;
            }
            if (bestDistance == 0) continue;
            if (scale < .35f && object.type == MapObject.Type.POSTER_BOARD) continue;
            float distance = object.bounds.distanceSquared(wx, wy);
            float tolerance = 8 / scale;
            if (distance <= tolerance * tolerance
                    && (distance < bestDistance || (distance == bestDistance && area < bestArea))) {
                nearest = object;
                bestDistance = distance;
                bestArea = area;
            }
        }
        return nearest;
    }
}
