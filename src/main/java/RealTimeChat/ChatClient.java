package RealTimeChat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    static void main() {
        String HOST = "localhost";
        int PORT = 5000;
        try(Socket socket = new Socket(HOST,PORT)){
            System.out.println("Client connected to server running on Port: " + socket.getPort());
            //receive messages from server
            messageReceiver(socket);

            //IO streams
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Type your message here:");
            String line;
            while ((line=keyboard.readLine())!=null){
                out.println(line);
            }

        }catch (IOException e){
            System.err.println(e.getMessage());
        }

    }
    private static void messageReceiver(Socket socket){
        try{
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Thread messageReceiverThread = new Thread(()->{
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println("Server: " + msg);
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
