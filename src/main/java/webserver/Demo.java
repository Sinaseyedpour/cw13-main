package webserver;

import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Member;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import repository.*;
import service.MemberService;
import util.TransactionManager;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.BiConsumer;

public class Demo {
    void main() {
        BiConsumer<HttpRequest, OutputStream> handler = (httpRequest, outputStream) -> {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                EntityManagerFactory emf = Persistence.createEntityManagerFactory("default");
                EntityManager em = emf.createEntityManager();
                TransactionManager transactionManager = new TransactionManager(em);
                MemberRepository memberRepository = new MemberRepositoryImpl(em);
                LoanRepository loanRepository = new LoanRepositoryImpl(em);
                BookRepository bookRepository = new BookRepositoryImpl(em);
                MemberService memberService = new MemberService(memberRepository, loanRepository, em, transactionManager);

                System.out.println("========== INCOMING REQUEST ==========");
                System.out.println("Method: " + httpRequest.getMethod());
                System.out.println("URI: " + httpRequest.getUri());
                System.out.println("Version: " + httpRequest.getVersion());

                System.out.println("========== HEADERS ==========");
                httpRequest.getHeaders().forEach((key, value) ->
                        System.out.println(key + ": " + value)
                );


                System.out.println("========== BODY ==========");
                String body = new String(
                        httpRequest.getBody().readAllBytes(),
                        StandardCharsets.UTF_8
                );

                System.out.println(body);

                System.out.println("======================================");

                if (httpRequest.getMethod().equals("POST") & httpRequest.getUri().equals("/members")) {
                    Member member = objectMapper.readValue(body, Member.class);
                    //System.out.println(member.getName());
                    //System.out.println(member.getUsername());
                    memberService.register(member);
                }

                if (httpRequest.getMethod().equals("GET") & httpRequest.getUri().contains("/members?username")) {
                    Member member = objectMapper.readValue(body, Member.class);
                    String[] name = httpRequest.getUri().split("=");
                    System.out.println(name[1]);
                    //System.out.println(member.getName());
                    //System.out.println(member.getUsername());
                }
                sendSuccessResponse(
                        outputStream,
                        "application/json",
                        """
                                {
                                  "uri": "%s"
                                }""".formatted(httpRequest.getUri())
                                .getBytes(StandardCharsets.UTF_8)
                );
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        };
        SimpleHttpServer server = new SimpleHttpServer(8080, handler);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            server.stop();
        }));

        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            server.stop();
        }
    }

    private void sendSuccessResponse(OutputStream output, String contentType, byte[] content) throws IOException {
        String headers =
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: " + contentType + "\r\n" +
                        "Content-Length: " + content.length + "\r\n" +
                        "Connection: close\r\n" +
                        "\r\n";

        output.write(headers.getBytes(StandardCharsets.US_ASCII));
        output.write(content);
        output.flush();
    }

}
