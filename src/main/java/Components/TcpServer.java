package Components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;

@Component
public class TcpServer {
    @Autowired
    private static RespSerializer respSerializer;

    public void startServer()
    {
        ServerSocket serverSocket = null;
        Socket clientSocket = null;
        int port = 6379;
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);
            int id = 0;

            while (true)
            {
                clientSocket = serverSocket.accept();
                Socket finalClientSocket = clientSocket;
                InputStream inputStream = clientSocket.getInputStream();
                OutputStream outputStream = clientSocket.getOutputStream();
                Client client = new Client(finalClientSocket,inputStream, outputStream, id);

                Thread.startVirtualThread(() -> {
                    try {
                        handleClients(finalClientSocket);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });

            }


        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                System.out.println("IOException: " + e.getMessage());
            }
        }
    }

    private static void handleClients(Client client) throws IOException {


        while (client.socket.isConnected()) {
            byte[] buffer = new byte[client.socket.getReceiveBufferSize()];
            int bytesRead = client.inputStream.read(buffer);
            if (bytesRead > 0) {
                //bytes parsing
                List<String[]> res = respSerializer.deseralize(buffer);
                System.out.println(res.size());

                for (String[] s: res) {
                    handleCommand(s, client);
                }
            }
        }

//        Scanner sc = new Scanner(client.inputStream);
//        while (sc.hasNextLine()) {
//            String nextLine = sc.nextLine();
//            System.out.println(nextLine);
//
//            if (nextLine.contains("PING")) {
//                client.outputStream.write("+PONG\r\n".getBytes());
//            }
//
//            if (nextLine.contains("ECHO")) {
//                String respHeader = sc.nextLine();
//                String respBody = sc.nextLine();
//
//                String response = respHeader + "\r\n" + respBody + "\r\n";
//                client.outputStream.write(response.getBytes());
//            }
        }

    private static void handleCommand(String[] command, Client client) {
        System.out.println("================================");
        for (String s : command) {
            System.out.println(s + " ");
    }
}
}