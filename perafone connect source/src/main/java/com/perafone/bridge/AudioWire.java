package com.perafone.bridge;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Arrays;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Loopback-only PeraLink PCM companion channel; authentication independent from RFB. */
public final class AudioWire {
    public static final int RATE=48000,CHANNELS=2,MAX_PACKET=8192;
    private static final byte[] MAGIC="PERAAUD1".getBytes(StandardCharsets.US_ASCII);
    private AudioWire(){}
    private static byte[] response(char[] password,byte[] nonce)throws GeneralSecurityException{
        byte[] key=new byte[password.length];for(int i=0;i<key.length;i++){if(password[i]>127)throw new GeneralSecurityException("ASCII password required");key[i]=(byte)password[i];}
        try{Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(key,"HmacSHA256"));mac.update(MAGIC);return mac.doFinal(nonce);}finally{Arrays.fill(key,(byte)0);}
    }
    public static boolean server(DataInputStream in,DataOutputStream out,char[] password)throws Exception{
        byte[] nonce=new byte[32];new SecureRandom().nextBytes(nonce);out.write(MAGIC);out.write(nonce);out.flush();
        byte[] expected=response(password,nonce),actual=new byte[32];in.readFully(actual);boolean ok=MessageDigest.isEqual(expected,actual);Arrays.fill(expected,(byte)0);Arrays.fill(actual,(byte)0);
        out.writeByte(ok?1:0);out.flush();return ok;
    }
    public static void client(DataInputStream in,DataOutputStream out,char[] password)throws Exception{
        byte[] magic=new byte[8],nonce=new byte[32];in.readFully(magic);if(!Arrays.equals(magic,MAGIC))throw new IOException("PeraLink audio protocol required");
        in.readFully(nonce);byte[] r=response(password,nonce);out.write(r);out.flush();Arrays.fill(r,(byte)0);if(in.readUnsignedByte()!=1)throw new IOException("Audio authentication failed");
    }
    public static void write(DataOutputStream out,byte[] pcm,int n)throws IOException{if(n<4||n>MAX_PACKET||n%4!=0||n>pcm.length)throw new IOException("Invalid PCM frame");out.writeShort(n);out.write(pcm,0,n);out.flush();}
    public static int read(DataInputStream in,byte[] dest)throws IOException{int n=in.readUnsignedShort();if(n<4||n>MAX_PACKET||n%4!=0||n>dest.length)throw new IOException("Invalid PCM frame");in.readFully(dest,0,n);return n;}
}
