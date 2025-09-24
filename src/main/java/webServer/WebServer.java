package webServer;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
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
                // Extract the path
                String[] parts = requestLine.split(" ");
                String method = parts[0];
                String path = parts.length > 1 ? parts[1] : "/";

                // Print headers
                String header;
                while ((header = inputStream.readLine()) != null && !header.isEmpty()) {
                    System.out.println(header);
                }
                if(!"GET".equalsIgnoreCase(method) && path.startsWith("/")){
                    sendResponse(405,"<h1>Get method only allowed</h1>");
                }
                // Switch routes
                switch (path) {
                    case "/":
                        sendResponse(200, "<h1>Home </h1>");
                        break;
                    case "/about":
                        sendResponse(200, "<h1>About Page</h1>");
                        break;
                    case "/hello":
                        sendResponse(200, "<h1>Hello User!</h1>");
                        break;
                    default:
                        sendResponse(404, "<h1>404 Not Found</h1>");
                        break;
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
    }

    static void main() {
        initServer(8080,Runtime.getRuntime().availableProcessors());
    }
}
