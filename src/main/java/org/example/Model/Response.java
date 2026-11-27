package org.example;
import java.io.Serializable;
public class Response implements Serializable {
    public boolean ok; public String message; public Object data;
    public Response(boolean ok, String message, Object data) { this.ok = ok; this.message = message; this.data = data; }
}
