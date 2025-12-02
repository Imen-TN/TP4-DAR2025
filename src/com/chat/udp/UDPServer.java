package com.chat.udp;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class UDPServer {
    private static final int PORT = 1234;
    private static final int BUFFER_SIZE = 1024;
    // Set to store unique client addresses (IP + Port)
    private static Set<SocketAddress> clients = new HashSet<>();

    public static void main(String[] args) {
        System.out.println("Starting UDP Chat Server on port " + PORT + "...");

        try (DatagramSocket socket = new DatagramSocket(null)) {
            // Binding using InetSocketAddress as requested in Step 2.1
            socket.bind(new InetSocketAddress(PORT));

            byte[] buffer = new byte[BUFFER_SIZE];

            while (true) {
                // Prepare packet for reception
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                // Receive packet (Blocking call)
                socket.receive(packet);

                // Extract message
                String message = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                SocketAddress senderAddress = packet.getSocketAddress();

                // Step 3.3: Register new client if not already known
                if (clients.add(senderAddress)) {
                    System.out.println("New client connected: " + senderAddress);
                }

                // Display on server console (Log)
                System.out.println("Received from " + senderAddress + ": " + message);

                // Step 3.3: Broadcast to all other clients
                broadcastMessage(socket, message, senderAddress);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void broadcastMessage(DatagramSocket socket, String message, SocketAddress sender) {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        for (SocketAddress client : clients) {
            // Send to everyone EXCEPT the original sender
            if (!client.equals(sender)) {
                try {
                    DatagramPacket packet = new DatagramPacket(data, data.length, client);
                    socket.send(packet);
                } catch (Exception e) {
                    System.err.println("Failed to send to " + client);
                }
            }
        }
    }
}