package anipulse.model;

public class UndoAction {
    private final ActionType type;
    private final Anime before; // used for UPDATE/DELETE
    private final Anime after;  // used for ADD/UPDATE

    public UndoAction(ActionType type, Anime before, Anime after) {
        this.type = type;
        this.before = before;
        this.after = after;
    }

    public ActionType getType() { return type; }
    public Anime getBefore() { return before; }
    public Anime getAfter() { return after; }
}
