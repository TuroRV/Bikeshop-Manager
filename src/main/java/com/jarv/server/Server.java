package com.jarv.server;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    private static final int MAX_CONNECTIONS = 10;
    private static final int PORT = 5000;



    public void start() {

        System.setProperty("javax.net.ssl.keyStore",Config.get("keystore.path"));
        System.setProperty("javax.net.ssl.keyStorePassword",Config.get("keystore.password"));

        ExecutorService executorService = Executors.newFixedThreadPool(MAX_CONNECTIONS);
        try (SSLServerSocket sslServerSocket = (SSLServerSocket) SSLServerSocketFactory.getDefault().createServerSocket(PORT)) {
            System.out.println("Servidor SSL iniciado en puerto: " + PORT);
            while (true) {
                Socket socket = sslServerSocket.accept();
                System.out.println("Cliente conectado: " + socket.getInetAddress() + ":" + socket.getPort());
                executorService.execute(new ClientHandler(socket));
            }
        } catch (IOException e) {
            System.out.println("Error en el servidor");
            e.printStackTrace();
        }

    }

    public static void main(String[] args) {
        new Server().start();
    }

}
