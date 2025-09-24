package HandShakeSimulation;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class MySQLHandShake {

     static void main(String[] args) {
        final String HOST = "localhost";
        final int PORT = 3306;

        try (Socket socket = new Socket(HOST, PORT)) {
            InputStream in = socket.getInputStream();

            // Step 1: read header
            byte[] header = in.readNBytes(4);
            int length = (header[0] & 0xFF) | ((header[1] & 0xFF) << 8) | ((header[2] & 0xFF) << 16);
            int seq = header[3] & 0xFF;
            System.out.printf("Packet Length: %d, Sequence: %d%n", length, seq);

            // Step 2: read payload
            byte[] payload = in.readNBytes(length);

            // Step 3: decode fields
            int index = 0;
            int protocolVersion = payload[index++] & 0xFF;
            System.out.println("Protocol Version: " + protocolVersion);

            // server_version (null-terminated string)
            int nul = index;
            while (payload[nul] != 0) nul++;
            String serverVersion = new String(payload, index, nul - index, StandardCharsets.UTF_8);
            System.out.println("Server Version: " + serverVersion);
            index = nul + 1;

            // connection_id
            long connectionId = ((payload[index++] & 0xFFL))
                    | ((payload[index++] & 0xFFL) << 8)
                    | ((payload[index++] & 0xFFL) << 16)
                    | ((payload[index++] & 0xFFL) << 24);
            System.out.println("Connection ID: " + connectionId);

            // auth_plugin_data_part1
            byte[] authPart1 = Arrays.copyOfRange(payload, index, index + 8);
            index += 8;
            System.out.println("Auth Data Part 1: " + Arrays.toString(authPart1));

            index++; // filler

            int capabilityFlags1 = (payload[index++] & 0xFF) | ((payload[index++] & 0xFF) << 8);
            System.out.printf("Capabilities (lower 2 bytes): 0x%04X%n", capabilityFlags1);

            int characterSet = payload[index++] & 0xFF;
            System.out.println("Character Set: " + characterSet);

            int statusFlags = (payload[index++] & 0xFF) | ((payload[index++] & 0xFF) << 8);
            System.out.printf("Status Flags: 0x%04X%n", statusFlags);

            int capabilityFlags2 = (payload[index++] & 0xFF) | ((payload[index++] & 0xFF) << 8);
            System.out.printf("Capabilities (upper 2 bytes): 0x%04X%n", capabilityFlags2);

            int capabilityFlags = (capabilityFlags2 << 16) | capabilityFlags1;

            int authPluginDataLen = payload[index++] & 0xFF;
            index += 10; // reserved

            int authPart2Len = Math.max(13, authPluginDataLen - 8);
            byte[] authPart2 = Arrays.copyOfRange(payload, index, index + authPart2Len);
            index += authPart2Len;
            System.out.println("Auth Data Part 2: " + Arrays.toString(authPart2));

            // auth plugin name (null-terminated)
            int start = index;
            while (index < payload.length && payload[index] != 0) index++;
            if (index > start) {
                String authPluginName = new String(payload, start, index - start, StandardCharsets.UTF_8);
                System.out.println("Auth Plugin: " + authPluginName);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
