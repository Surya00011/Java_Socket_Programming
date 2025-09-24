package webServer;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WebServer{

    public static void initServer(int port,int threadPoolSize){
        try(
                ServerSocket serverSocket = new ServerSocket(port);
                ExecutorService executorService = Executors.newFixedThreadPool(threadPoolSize)
        )
        {
            System.out.println("Server started on port "+port);
            while (true){
                Socket socket = serverSocket.accept();
                if(socket.isConnected()) System.out.println("Client "+socket.getInetAddress()+"connected");
                RequestHandler requestHandler = new RequestHandler(socket);
                executorService.submit(requestHandler::handleHttpRequest);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static class RequestHandler {

        private final Socket socket;
        private final BufferedReader inputStream;
        private final PrintWriter outputStream;

        RequestHandler(Socket socket) {
            this.socket = socket;
            try {
                this.inputStream = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                this.outputStream = new PrintWriter(socket.getOutputStream(), true);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        public void handleHttpRequest() {
            String threadName = Thread.currentThread().getName();
            System.out.println("Thread"+threadName+"Started Processing HTTP Request");
            try {
                String requestLine = inputStream.readLine();
                if (requestLine == null || requestLine.isEmpty()) return;

                System.out.println(requestLine);
                // Extract method + path
                String[] parts = requestLine.split(" ");
                String method = parts[0];
                String path = parts.length > 1 ? parts[1] : "/";

                boolean isWebSocket = false;
                String webSocketKey = null;

                // Read headers
                String header;
                while ((header = inputStream.readLine()) != null && !header.isEmpty()) {
                    System.out.println(header);

                    // Detect WebSocket upgrade request
                    if (header.toLowerCase().startsWith("upgrade:") &&
                            header.toLowerCase().contains("websocket")) {
                        isWebSocket = true;
                    }
                    if (header.toLowerCase().startsWith("sec-websocket-key:")) {
                        webSocketKey = header.split(":", 2)[1].trim();
                    }
                }

                // Handle WebSocket upgrade
                if (isWebSocket && webSocketKey != null) {
                    doWebSocketHandshake(webSocketKey);
                    return;
                }

                // Only GET allowed
                if (!"GET".equalsIgnoreCase(method)) {
                    sendResponse(405, "<h1>GET method only allowed</h1>");
                    return;
                }

                // Route handling
                switch (path) {
                    case "/"      -> sendResponse(200, "<h1>Home</h1>");
                    case "/about" -> sendResponse(200, "<h1>About Page</h1>");
                    case "/hello" -> sendResponse(200, "<h1>Hello User!</h1>");
                    default -> sendResponse(404, "<h1>404 Not Found</h1>");
                }

            } catch (IOException e) {
                sendResponse(500, "<h1>Internal Server Error</h1>");
            }
        }

        private void sendResponse(int statusCode, String body) {
            int length = body.getBytes(StandardCharsets.UTF_8).length;
            String statusText = switch (statusCode) {
                case 200 -> "OK";
                case 404 -> "Not Found";
                case 405 -> "Method not allowed";
                default -> "Internal Server Error";
            };

            outputStream.print("HTTP/1.0 " + statusCode + " " + statusText + "\r\n");
            outputStream.print("Content-Type: text/html\r\n");
            outputStream.print("Content-Length: " + length + "\r\n");
            outputStream.print("Connection: close\r\n");
            outputStream.print("\r\n");
            outputStream.print(body);
            outputStream.flush();
        }

        private void doWebSocketHandshake(String clientKey){
            try {
                String magicGUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
                String acceptKey = Base64.getEncoder().encodeToString(
                        MessageDigest.getInstance("SHA-1")
                                .digest((clientKey + magicGUID).getBytes(StandardCharsets.UTF_8))
                );

                PrintWriter out = new PrintWriter(outputStream, true);
                out.print("HTTP/1.1 101 Switching Protocols\r\n");
                out.print("Upgrade: websocket\r\n");
                out.print("Connection: Upgrade\r\n");
                out.print("Sec-WebSocket-Accept: " + acceptKey + "\r\n");
                out.print("\r\n");
                out.flush();

                System.out.println("WebSocket Handshake done.");
            } catch (NoSuchAlgorithmException e) {
                sendResponse(500,"<h1>Internal Server Error</h1>");
            }
        }
    }

    static void main() {
        final int PORT = 8080;
        final int SIZE_OF_THREAD_POOL = Runtime.getRuntime().availableProcessors();

        initServer(PORT,SIZE_OF_THREAD_POOL);

    }
}
