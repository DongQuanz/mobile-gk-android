package vn.edu.mobile.spatialmap.model;

/** One mock research presentation at one board during a poster session. */
public final class PosterPresentation {
    public final String id;
    public final String boardId;
    public final String sessionId;
    public final String title;
    public final String authors;
    public final String affiliation;
    public final String abstractText;

    public PosterPresentation(String id, String boardId, String sessionId, String title,
            String authors, String affiliation, String abstractText) {
        this.id = id;
        this.boardId = boardId;
        this.sessionId = sessionId;
        this.title = title;
        this.authors = authors;
        this.affiliation = affiliation;
        this.abstractText = abstractText;
    }
}
