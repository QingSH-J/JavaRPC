package com.example;

import java.io.*;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class RpcServer {
    private int port;
    private Map<String, Object> serviceMap = new HashMap<>();

    public RpcServer(int port) {
        this.port = port;
    }

    public void registerService(String serviceName, Object serviceImpl) {
        serviceMap.put(serviceName, serviceImpl);
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("RPC Server started on port " + port);
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());
             ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream())) {

            String serviceName = (String) in.readObject();
            String methodName = (String) in.readObject();
            Class<?>[] paramTypes = (Class<?>[]) in.readObject();
            Object[] params = (Object[]) in.readObject();

            Object service = serviceMap.get(serviceName);
            if (service == null) {
                out.writeObject(new Exception("Service not found: " + serviceName));
                return;
            }

            Method method = service.getClass().getMethod(methodName, paramTypes);
            Object result = method.invoke(service, params);
            out.writeObject(result);

        } catch (Exception e) {
            try (ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream())) {
                out.writeObject(e);
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        RpcServer server = new RpcServer(8080);
        server.registerService("WeatherService", new WeatherServiceImpl());
        server.start();
    }
}