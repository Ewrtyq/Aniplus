package anipulse.model;

import java.time.LocalDateTime;

public class WatchLog {
    private LocalDateTime timestamp;
    private String message;

    public WatchLog(LocalDateTime timestamp, String message) {
        this.timestamp = timestamp;
        this.message = message;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getMessage() { return message; }
}
