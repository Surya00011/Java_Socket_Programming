package HandShakeSimulation;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class SQLServer {
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(3000)) {
            System.out.println("SQL Server started on port 3000...");

            while (true) {
                Socket socket = serverSocket.accept(); // block until a client connects
                System.out.println("New client connected: " + socket.getInetAddress());

                // Handle this client in its own thread
                new Thread(() -> handleClient(socket)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try {
            BufferedInputStream in = new BufferedInputStream(socket.getInputStream());
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            byte[] buffer = new byte[512];
            int read;

            while ((read = in.read(buffer)) != -1) {
                String connReq = new String(buffer, 0, read);
                System.out.println("Client " + socket.getPort() + " says: " + connReq);
                String msg = connReq.trim().equals("Hello") ? "Welcome" : "Connection Failed";
                System.out.println("Server Responded "+msg);
                out.println(msg);
            }

        } catch (IOException e) {
            System.err.println("Client " + socket.getPort() + " disconnected.");
        }
    }
}
