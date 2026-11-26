package client;

/** Implemented by the GUI so it can be told when the server sends something. */
public interface MessageListener {
    void onMessage(String line);
    void onDisconnected();
}