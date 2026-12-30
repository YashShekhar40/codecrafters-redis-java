package Components;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Component
public class TcpServer {
    private final RespSerializer respSerializer;

    public TcpServer(RespSerializer respSerializer) {
        this.respSerializer = respSerializer;
    }

    public void startServer() {
        int port = 6379;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setReuseAddress(true);
            int id = 0;

            while (true) {
                Socket clientSocket = serverSocket.accept();
                InputStream inputStream = clientSocket.getInputStream();
                OutputStream outputStream = clientSocket.getOutputStream();
                Client client = new Client(clientSocket, inputStream, outputStream, id++);

                Thread.startVirtualThread(() ->
                {
                    try {
                        handleClients(client);
                    } catch (IOException e) {
                        System.out.println("Client " + client.id + " IOException: " + e.getMessage());
                    }
                });
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    private void handleClients(Client client) throws IOException {
        try (Socket socket = client.socket) {
            byte[] buffer = new byte[socket.getReceiveBufferSize()];
            int bytesRead;
            while ((bytesRead = client.inputStream.read(buffer)) != -1) {
                byte[] payload = Arrays.copyOf(buffer, bytesRead);
                List<String[]> res = respSerializer.deserialize(payload);
                System.out.println(res.size());

                for (String[] s : res) {
                    handleCommand(s, client);
                }
            }
        }
    }

    private void handleCommand(String[] command, Client client) throws IOException {
        System.out.println("================================");
        for (String s : command) {
            System.out.println(s + " ");
        }

        if (command.length == 0 || command[0] == null) {
            return;
        }

        String cmd = command[0].toUpperCase(Locale.ROOT);
        if ("PING".equals(cmd)) {
            if (command.length > 1 && command[1] != null) {
                client.outputStream.write(respSerializer.encodeBulkString(command[1]));
            } else {
                client.outputStream.write("+PONG\r\n".getBytes(StandardCharsets.UTF_8));
            }
            client.outputStream.flush();
        } else if ("ECHO".equals(cmd) && command.length > 1 && command[1] != null) {
            client.outputStream.write(respSerializer.encodeBulkString(command[1]));
            client.outputStream.flush();
        }
    }
}
