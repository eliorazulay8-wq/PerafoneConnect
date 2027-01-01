package com.perafone.calls;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
final class DeviceRules {
    static boolean validPin(String p){return p!=null&&p.matches("[0-9]{4,8}");}
    static String salt(){byte[] b=new byte[16];new SecureRandom().nextBytes(b);return HexFormat.of().formatHex(b);}
    static String hash(String salt,String pin){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((salt+":"+pin).getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
    static boolean matches(String salt,String hash,String pin){return validPin(pin)&&MessageDigest.isEqual(hash.getBytes(StandardCharsets.US_ASCII),hash(salt,pin).getBytes(StandardCharsets.US_ASCII));}
    static String clean(String s,int limit){if(s==null)return "";StringBuilder b=new StringBuilder();for(int i=0;i<s.length()&&b.length()<limit;i++){char c=s.charAt(i);if(!Character.isISOControl(c)&&!Character.isSurrogate(c))b.append(c);}return b.toString().strip();}
    private DeviceRules(){}
}
