package com.bakery.server;

import com.bakery.server.core.ClientHandler;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerMain {
    private static final int PORT = 8888;
    // Cấp phát tối đa 50 luồng (phục vụ 50 client cùng lúc)
    private static final ExecutorService pool = Executors.newFixedThreadPool(50);

    public static void main(String[] args) {
        System.out.println("====== BAKERY TCP/IP SERVER IS STARTING ======");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[+] Server is listening on port " + PORT + "...");

            while (true) {
                // Lắng nghe và chờ Client kết nối tới
                Socket clientSocket = serverSocket.accept();
                System.out.println("[+] New Client Connected: " + clientSocket.getInetAddress().getHostAddress());

                // Khi có 1 Client kết nối, ném nó cho 1 luồng (Thread) riêng biệt xử lý
                ClientHandler clientThread = new ClientHandler(clientSocket);
                pool.execute(clientThread);
            }
        } catch (IOException e) {
            System.err.println("[-] Server Error: " + e.getMessage());
        }
    }
}