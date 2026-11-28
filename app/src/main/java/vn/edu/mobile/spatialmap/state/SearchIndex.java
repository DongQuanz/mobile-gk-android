package vn.edu.mobile.spatialmap.state;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.model.PosterPresentation;
import vn.edu.mobile.spatialmap.model.Session;

/** Precomputed, accent-insensitive search text for every map object. */
public final class SearchIndex {
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern SPACES = Pattern.compile("\\s+");
    private final Map<String, String> textById = new HashMap<>();

    public SearchIndex(ConferenceData data) {
        for (MapObject object : data.objects) {
            StringBuilder text = new StringBuilder(object.code).append(' ').append(object.name);
            Session session = data.session(object.sessionId);
            if (session != null) text.append(' ').append(session.title).append(' ').append(session.speaker);
            PosterPresentation poster = data.poster(object.posterId);
            if (poster != null) text.append(' ').append(poster.title).append(' ').append(poster.authors);
            textById.put(object.id, normalize(text.toString()));
        }
    }

    /** Lower case, without Vietnamese tone marks; "đ" is folded to "d". */
    public static String normalize(String value) {
        if (value == null) return "";
        String decomposed = Normalizer.normalize(value, Normalizer.Form.NFD);
        String plain = MARKS.matcher(decomposed).replaceAll("")
                .replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
        return SPACES.matcher(plain).replaceAll(" ").trim();
    }

    /** Every whitespace-separated query token must occur in the object's text. */
    public boolean matches(String objectId, String normalizedQuery) {
        if (normalizedQuery.isEmpty()) return true;
        String text = textById.get(objectId);
        if (text == null) return false;
        for (String token : normalizedQuery.split(" ")) {
            if (!text.contains(token)) return false;
        }
        return true;
    }
}
