package RealTimeChat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    static void main() {
        int PORT = 5000;
        try(ServerSocket serverSocket = new ServerSocket(PORT)){
            System.out.println("Server Started on "+PORT+", now waiting to client");
            Socket socket = serverSocket.accept();

            if(socket.isConnected()) System.out.println("Client Connected ");

            //receive messages from client in parallel
            messageReceiver(socket);

            //IO Streams
            PrintWriter out = new PrintWriter(socket.getOutputStream(),true);
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Type your message here:");
            String line;
            while ((line=keyboard.readLine())!=null){
                out.println(line);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }

    private static void messageReceiver(Socket socket){
        try{
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Thread messageReceiverThread = new Thread(()->{
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println("Client: " + msg);
                    }
                } catch (IOException e) {
                    System.err.println(e.getMessage());
                }
            });
            messageReceiverThread.start();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
