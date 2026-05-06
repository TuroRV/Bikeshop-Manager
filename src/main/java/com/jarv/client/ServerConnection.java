package com.jarv.client;

import com.jarv.protocol.Request;
import com.jarv.protocol.Response;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class ServerConnection {
    private static final String HOST = ClientConfig.get("server.host");
    private static final int PORT = Integer.parseInt(ClientConfig.get("server.port"));
    private static final String TRUSTSTORE_PATH = ClientConfig.get("truststore.path");
    private static final String TRUSTSTORE_PASSWORD = ClientConfig.get("truststore.password");

    private SSLSocket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ServerConnection() {
        try {
            System.setProperty("javax.net.ssl.trustStore", TRUSTSTORE_PATH);
            System.setProperty("javax.net.ssl.trustStorePassword", TRUSTSTORE_PASSWORD);
            System.setProperty("javax.net.ssl.trustStoreType", "JKS");

            socket = (SSLSocket) SSLSocketFactory.getDefault().createSocket(HOST, PORT);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            System.out.println("Conectado al servidor");
        } catch (Exception e) {
            System.out.println("Error conectando al servidor");
            e.printStackTrace();
        }
    }

    public Response sendRequest(Request request) {
        try {
            System.out.println("Enviando request: " + request.getOperation());
            out.reset();
            out.writeObject(request);
            out.flush();
            return (Response) in.readObject();
        } catch (Exception e) {
            System.out.println("Error enviando el request");
            e.printStackTrace();
            return null;
        }
    }

    public void close() {
        try {
            if (socket != null) {
                socket.close();

            }
        } catch (Exception e) {
            System.out.println("Error cerrando la conexión");
            e.printStackTrace();
        }
    }
}
