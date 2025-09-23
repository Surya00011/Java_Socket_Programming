package HandShakeSimulation;

import java.io.*;
import java.net.Socket;

public class SQLClient {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 3000)) {
            System.out.println("Client Started");

            BufferedInputStream in = new BufferedInputStream(socket.getInputStream());
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true); // auto-flush ON
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));

            // Thread to read responses from server
            new Thread(() -> {
                try {
                    byte[] buffer = new byte[512];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        String msg = new String(buffer, 0, read);
                        System.out.println("Server says: " + msg);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();

            // Main thread: take keyboard input and send to server
            System.out.println("Type a message for server:");
            String line;
            while ((line = keyboard.readLine()) != null) {
                out.println(line); // auto-flush ensures server sees it
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
