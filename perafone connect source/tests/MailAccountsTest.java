package com.perafone.calls;
import java.util.*;
public class MailAccountsTest {
    static void check(boolean c){if(!c)throw new AssertionError();}
    public static void main(String[] args){
        MailAccounts a=new MailAccounts();UUID id=UUID.randomUUID(),other=UUID.randomUUID();
        check(a.address(id)==null&&a.resolve("jay")==null);
        check(a.register(id,"Jay.Nova")&&a.address(id).equals("jay.nova@peramail.mc"));
        check(a.resolve(" JAY.NOVA@PERAMAIL.MC ").equals(id));
        check(!a.register(other,"JAY.NOVA")&&!a.register(id,"different"));
        check(a.register(id,"jay.nova@peramail.mc"));
        check(!a.register(other,"user@gmail.com")&&!a.register(other,"a")&&!a.register(other,"a..b")&&!a.register(other,"foo.")&&!a.register(other,"verylongusername0123456789"));
        check(a.register(other,"other_01")&&a.resolve("other_01").equals(other));
        MailAccounts reload=new MailAccounts();a.snapshot().forEach((u,n)->check(reload.register(u,n)));
        check(reload.address(id).equals(a.address(id))&&reload.resolve(a.address(other)).equals(other));
        System.out.println("Email alias normalization, duplicate rejection, external-address rejection, immutable registration and restore mapping passed.");
    }
}
