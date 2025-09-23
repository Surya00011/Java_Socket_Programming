package HandShakeSimulation;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;

public class MySQLHandShake {
    static void main() {
        final String HOST ="localhost";
        final int MYSQL_DEFAULT_PORT=3306;
        try(Socket socket = new Socket(HOST,MYSQL_DEFAULT_PORT)){
            if(socket.isConnected()) System.out.println("Client Connected to my sql server");
            InputStream in = socket.getInputStream();
            byte[] buffer = new byte[256];
            int read = in.read(buffer);
            if(read != -1){
                for(int i=0;i<read;i++) {
                    System.out.printf("%02X ", buffer[i]);
                }
            }else{
                System.out.println("Failed");
            }
        }catch (IOException e){
            System.err.println(e.getMessage());
        }
    }
}
