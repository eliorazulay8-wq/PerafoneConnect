package com.perafone.calls;
import java.util.*;
public class BankBrowserTest {
    private static void check(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args){
        BankLedger l=new BankLedger(); UUID a=UUID.randomUUID(),b=UUID.randomUUID();
        check(l.account(a).balance==0);
        check(!l.deposit(a,-1)&&!l.deposit(a,0)&&!l.deposit(a,4097));
        check(l.deposit(a,1000));check(l.transfer(a,b,300,"A","B"));
        check(l.account(a).balance==700&&l.account(b).balance==300);
        check(!l.transfer(a,a,1,"A","A")&&!l.transfer(a,b,701,"A","B"));
        check(l.withdraw(b,100));check(l.account(b).balance==200);
        for(int i=0;i<1000;i++){if(i%2==0)check(l.transfer(a,b,1,"A","B"));else check(l.transfer(b,a,1,"B","A"));}
        check(l.account(a).balance+l.account(b).balance==900);
        check(l.account(a).history.size()==20&&l.account(b).history.size()==20);
        l.account(b).balance=BankLedger.LIMIT;check(!l.deposit(b,1)&&!l.transfer(a,b,1,"A","B"));check(l.account(a).balance==700);
        check(BrowserAddress.normalize("google.com").equals("https://google.com"));
        check(BrowserAddress.normalize("minecraft wiki").equals("https://www.google.com/search?q=minecraft+wiki"));
        check(BrowserAddress.normalize("https://example.com/a").equals("https://example.com/a"));
        check(BrowserAddress.normalize("file:///C:/Windows")==null);
        check(BrowserAddress.normalize("javascript:alert(1)")==null);
        check(BrowserAddress.normalize("https://user@example.com")==null);
        System.out.println("Bank ledger: 1000 transfers, invalid and overdrawn transactions, balance cap and history passed.");
        System.out.println("Browser address normalization and disallowed typed schemes passed.");
    }
}
