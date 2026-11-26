package webserver;

import module java.base;
import webserver.HttpRequest;
import webserver.SimpleHttpServer;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class HttpRequestCollector implements Collector<SimpleHttpServer.Line, HttpRequest, HttpRequest> {
    private final InputStream inputStream;
    private final HttpRequest request = new HttpRequest();


    @Override
    public Supplier<HttpRequest> supplier() {
        return () -> request;
    }

    @Override
    public BiConsumer<HttpRequest, SimpleHttpServer.Line> accumulator() {
        return readHttp(inputStream);
    }

    @Override
    public BinaryOperator<HttpRequest> combiner() {
        return (httpRequest, httpRequest2) -> httpRequest;
    }

    @Override
    public Function<HttpRequest, HttpRequest> finisher() {
        return Function.identity();
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of();
    }

    private BiConsumer<HttpRequest, SimpleHttpServer.Line> readHttp(InputStream reader) {
        AtomicInteger index = new AtomicInteger();
        return (httpRequest, line) -> {
            var currentLine = line.getCurrentLine();
            if (index.getAndIncrement() == 0) {
                var parts = currentLine.split(" ");
                httpRequest.setMethod(parts[0]);
                httpRequest.setUri(parts[1]);
                httpRequest.setVersion(parts[2]);
                return;
            }
            if (!httpRequest.isHeadersDone()) {
                if (currentLine.isEmpty()) {
                    line.setDone(true);
                    httpRequest.setHeadersDone(true);
                    var contentLength = httpRequest.getHeaders().get("Content-Length");
                    if (contentLength == null)
                        return;

                    int length = Integer.parseInt(contentLength);
                    byte[] bytes = new byte[length];

                    int totalRead = 0;
                    while (totalRead < length) {
                        int read = 0;
                        try {
                            read = reader.read(bytes, totalRead, length - totalRead);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        if (read == -1) {
                            System.err.println("Connection closed prematurely");
                            break;
                        }
                        totalRead += read;
                    }
                    httpRequest.setBody(new ByteArrayInputStream(bytes));
                } else {
                    var parts = currentLine.split(": ", 2);
                    httpRequest.getHeaders().put(parts[0], parts[1]);
                }
            }
        };
    }
}