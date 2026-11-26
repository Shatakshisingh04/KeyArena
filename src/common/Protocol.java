package common;

/**
 * Message names and settings shared by the server and the client.
 * Every message is one line of text: COMMAND:data
 */
public class Protocol {

    public static final int PORT = 5000;
    public static final int COUNTDOWN_SECONDS = 5;

    // Client -> Server
    public static final String JOIN     = "JOIN";      // JOIN:name
    public static final String PROGRESS = "PROGRESS";  // PROGRESS:wpm:accuracy:percentDone
    public static final String FINISH   = "FINISH";    // FINISH:wpm:accuracy

    // Server -> Client
    public static final String TEXT      = "TEXT";       // TEXT:paragraph
    public static final String COUNTDOWN = "COUNTDOWN";  // COUNTDOWN:5 ... COUNTDOWN:0
    public static final String RANK      = "RANK";       // RANK:name,wpm,acc,progress,finished;...
    public static final String FINAL     = "FINAL";      // FINAL:name,wpm,acc,progress,finished;...
    public static final String ERROR     = "ERROR";      // ERROR:message
    public static final String TIME = "TIME";   // TIME:secondsLeft
    public static final String SEPARATOR = ":";

    // Private constructor: this class only holds constants, so no objects are needed
    private Protocol() { }
}