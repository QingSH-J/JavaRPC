package com.example;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.Socket;

public class RpcClientProxy implements InvocationHandler {
    private String host;
    private int port;
    private String serviceName;

    public RpcClientProxy(String host, int port, String serviceName) {
        this.host = host;
        this.port = port;
        this.serviceName = serviceName;
    }

    @SuppressWarnings("unchecked")
    public static <T> T create(Class<T> serviceInterface, String host, int port, String serviceName) {
        return (T) Proxy.newProxyInstance(
                serviceInterface.getClassLoader(),
                new Class[]{serviceInterface},
                new RpcClientProxy(host, port, serviceName)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject(serviceName);
            out.writeObject(method.getName());
            out.writeObject(method.getParameterTypes());
            out.writeObject(args);
            out.flush();

            Object result = in.readObject();
            if (result instanceof Exception) {
                throw (Exception) result;
            }
            return result;

        } catch (Exception e) {
            throw new RuntimeException("RPC call failed", e);
        }
    }
}