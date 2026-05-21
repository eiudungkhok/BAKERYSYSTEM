package com.bakery.server.core;

import com.bakery.shared.protocol.Request;
import com.bakery.shared.protocol.Response;
import com.google.gson.Gson;
import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Gson gson = new Gson();

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            // Mở luồng Đọc/Ghi dữ liệu với Client
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            String inputLine;
            // Liên tục lắng nghe tin nhắn từ Client này
            while ((inputLine = in.readLine()) != null) {
                System.out.println("<- Received from Client: " + inputLine);

                // 1. Dịch chuỗi JSON thành Đối tượng Request
                Request request = gson.fromJson(inputLine, Request.class);

                // 2. Điều hướng xử lý dựa trên "action"
                Response response = processRequest(request);

                // 3. Chuyển kết quả thành JSON và gửi trả lại cho Client
                String jsonResponse = gson.toJson(response);
                System.out.println("-> Send to Client: " + jsonResponse);
                out.println(jsonResponse);
            }
        } catch (IOException e) {
            System.out.println("[-] Client Disconnected: " + socket.getInetAddress().getHostAddress());
        } finally {
            try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }

    // --- HÀM PHÂN TÍCH YÊU CẦU ---
    private Response processRequest(Request req) {
        try {
            switch (req.getAction()) {
                case "LOGIN":
                    // Payload sẽ là chuỗi JSON chứa {username: "...", password: "..."}
                    // TODO: Gọi UserDAO kiểm tra DB tại đây
                    return new Response("SUCCESS", "Đăng nhập thành công", "{\"role\":\"ADMIN\"}");

                case "GET_PRODUCTS":
                    // TODO: Gọi ProductDAO lấy danh sách bánh, convert sang JSON và ném vào biến data
                    return new Response("SUCCESS", "Đã lấy danh sách", "[{\"id\":\"P01\",\"name\":\"Bánh Táo\"}]");

                default:
                    return new Response("ERROR", "Hành động không hợp lệ: " + req.getAction(), null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new Response("ERROR", "Lỗi Server nội bộ: " + e.getMessage(), null);
        }
    }
}