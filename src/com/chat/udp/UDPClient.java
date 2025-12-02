package com.chat.udp;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPClient {
    private static final int SERVER_PORT = 1234;
    private static final String SERVER_ADDRESS = "localhost"; // Change to Server IP if running on different machines
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
        try {
            DatagramSocket socket = new DatagramSocket(); // System assigns a random available port
            InetAddress serverIP = InetAddress.getByName(SERVER_ADDRESS);
            Scanner scanner = new Scanner(System.in);

            // Step 2.2: Get Username
            System.out.print("Enter your username: ");
            String username = scanner.nextLine();

            // --- THREAD FOR RECEIVING MESSAGES (Step 3.2) ---
            Thread receiveThread = new Thread(() -> {
                byte[] buffer = new byte[BUFFER_SIZE];
                try {
                    while (true) {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);
                        String receivedMsg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);

                        // Print incoming message from server
                        System.out.println("\n" + receivedMsg);
                        System.out.print("[" + username + "]: "); // Re-print prompt to keep UI clean
                    }
                } catch (Exception e) {
                    System.err.println("Connection closed.");
                }
            });
            receiveThread.start();

            // --- MAIN LOOP FOR SENDING MESSAGES ---
            System.out.println("You joined the chat! Type your message and press Enter.");
            System.out.print("[" + username + "]: ");

            while (true) {
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("exit")) break;

                // Format: [Username] : Message
                String fullMessage = "[" + username + "] : " + input;
                byte[] data = fullMessage.getBytes(StandardCharsets.UTF_8);

                // Send packet
                DatagramPacket packet = new DatagramPacket(data, data.length, serverIP, SERVER_PORT);
                socket.send(packet);
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}