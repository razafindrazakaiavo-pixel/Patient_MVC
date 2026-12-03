package src;
import jakarta.servlet.http.HttpServletRequest;
public final class MyRequest {
    private final HttpServletRequest request;
    MyRequest(HttpServletRequest request) { this.request = request; }
    public String getParameter(String name) { return request.getParameter(name); }
    public String[] getParameterValues(String name) { return request.getParameterValues(name); }
    public String getHeader(String name) { return request.getHeader(name); }
    public Object getAttribute(String name) { return request.getAttribute(name); }
    public void setAttribute(String name, Object value) { request.setAttribute(name, value); }
    public void removeAttribute(String name) { request.removeAttribute(name); }
    public String getMethod() { return request.getMethod(); }
    public String getRequestURI() { return request.getRequestURI(); }
    public String getContextPath() { return request.getContextPath(); }
    public MySession getSession() { return new MySession(request); }
    public String getClientAddress() { return request.getRemoteAddr(); }
}
