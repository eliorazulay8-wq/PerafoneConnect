package com.perafone.calls;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
final class BrowserAddress {
    static final String HOME="https://www.google.com/";
    static String normalize(String text) {
        String s=text==null?"":text.strip();
        if(s.isEmpty())return HOME;
        if(s.length()>2048)return null;
        try {
            if(s.matches("(?i)^https?://.*")) {
                URI u=URI.create(s);
                return u.getHost()!=null&&u.getUserInfo()==null?u.toASCIIString():null;
            }
            if(s.matches("(?i)^[a-z][a-z0-9+.-]*:.*")&&!s.matches("^[^ /:]+\\.[^ /:]+:[0-9]+.*"))return null;
            if(!s.contains(" ")&&(s.contains(".")||s.startsWith("localhost"))) {
                URI u=URI.create("https://"+s); if(u.getHost()!=null&&u.getUserInfo()==null)return u.toASCIIString();
            }
            return "https://www.google.com/search?q="+URLEncoder.encode(s,StandardCharsets.UTF_8);
        }catch(IllegalArgumentException e){return null;}
    }
    static boolean web(String url){return url!=null&&(url.startsWith("https://")||url.startsWith("http://"));}
}
