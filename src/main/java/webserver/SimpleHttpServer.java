package webserver;

import webserver.HttpRequestCollector;
import webserver.LineReader;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class SimpleHttpServer {
    private final int port;
    private final BiConsumer<HttpRequest, OutputStream> requestHandler;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private volatile boolean running;

    public SimpleHttpServer(int port, BiConsumer<HttpRequest, OutputStream> requestHandler) {
        this.port = port;
        this.requestHandler = requestHandler;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        threadPool = Executors.newVirtualThreadPerTaskExecutor();
        running = true;

        System.out.println("HTTP Server started on port " + port);
        System.out.println();

        Stream.generate(clientRequest())
                .filter(Objects::nonNull)
                .takeWhile(socket -> running)
                .forEach(serve());
    }

    private Consumer<Socket> serve() {
        return socket -> threadPool.submit(() -> {
            try {
                new ClientHandler(socket, requestHandler).run();
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        });
    }

    private Supplier<Socket> clientRequest() {
        return () -> {
            try {
                return serverSocket.accept();
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error accepting connection: " + e.getMessage());
                }
                return null;
            }
        };
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            if (threadPool != null) {
                threadPool.shutdown();
            }
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }

    @RequiredArgsConstructor
    private static class ClientHandler implements Runnable {
        private final Socket clientSocket;
        private final BiConsumer<HttpRequest, OutputStream> requestHandler;

        @Override
        public void run() {
            try (var inputStream = clientSocket.getInputStream();
                 OutputStream output = clientSocket.getOutputStream()) {
                HttpRequest httpRequest = Stream.generate(readLines(inputStream))
                        .takeWhile(Objects::nonNull)
                        .collect(new HttpRequestCollector(inputStream));

                requestHandler.accept(httpRequest,output);

            } catch (Exception e) {
                System.err.println("Error handling client: " + e.getMessage());
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException e) {
                    System.err.println("Error closing socket: " + e.getMessage());
                }
            }
        }



    }

    private static Supplier<Line> readLines(InputStream inputStream) {
        var reader = new LineReader(inputStream);
        var line = new Line();
        return () -> {
            if (!line.isDone()) {
                try {
                    var lineText = reader.readLine();
                    line.setCurrentLine(lineText);
                    return line;
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            return null;
        };
    }

    @Data
    public static class Line {
        private String currentLine;
        private boolean isDone;
    }
}



