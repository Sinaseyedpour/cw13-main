package webserver;

import module java.base;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class HttpRequest {
    private String method;
    private String uri;
    private String version;
    private Map<String, String> headers = new HashMap<>();
    private boolean headersDone = false;
    private InputStream body = new ByteArrayInputStream(new byte[0]);
}