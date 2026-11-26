package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import javax.swing.SwingUtilities;

/**
 * Handles the socket on the client side.
 * A background thread reads lines from the server and passes each one
 * to the listener on the Swing thread, so the GUI can be updated safely.
 */
public class NetworkConnection {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private MessageListener listener;
    private volatile boolean closing = false;

    public void setListener(MessageListener listener) {
        this.listener = listener;
    }

    /** Connects to the server. Throws IOException if it fails - wrong IP, server off */
    public void connect(String host, int port) throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 3000);   // wait max 3 seconds
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        // Anonymous inner class: background thread that listens to the server
        Thread reader = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        final String message = line;
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                if (listener != null) {
                                    listener.onMessage(message);
                                }
                            }
                        });
                    }
                } catch (IOException e) {
                    // connection broke, handled below
                }
                if (!closing) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            if (listener != null) {
                                listener.onDisconnected();
                            }
                        }
                    });
                }
            }
        });
        reader.setDaemon(true);   // thread stops automatically when the program exits
        reader.start();
    }

    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void close() {
        closing = true;
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            // nothing more to do
        }
    }
}