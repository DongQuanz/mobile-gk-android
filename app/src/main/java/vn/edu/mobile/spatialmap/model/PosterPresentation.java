package vn.edu.mobile.spatialmap.model;

/** One real ACL 2024 paper shown at one board during a simulated poster session. */
public final class PosterPresentation {
    public final String id;
    public final String boardId;
    public final String sessionId;
    public final String title;
    public final String authors;
    public final String affiliation;
    public final String abstractText;
    /** ACL Anthology ID, the attribution for this record (CC BY 4.0). */
    public final String sourceId;

    public PosterPresentation(String id, String boardId, String sessionId, String title,
            String authors, String affiliation, String abstractText, String sourceId) {
        this.id = id;
        this.boardId = boardId;
        this.sessionId = sessionId;
        this.title = title;
        this.authors = authors;
        this.affiliation = affiliation;
        this.abstractText = abstractText;
        this.sourceId = sourceId;
    }
}
