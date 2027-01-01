package com.perafone.calls;
import java.util.*;

/** World-owned economy rules, independent of networking and display. */
final class BankLedger {
    static final long LIMIT=1_000_000_000L;
    static final int MAX_TRANSACTION=4096;
    static final int MAX_HISTORY=20;
    static final class Account {
        long balance;
        final ArrayDeque<String> history=new ArrayDeque<>();
        void log(String s){history.addFirst(s);while(history.size()>MAX_HISTORY)history.removeLast();}
    }
    final Map<UUID,Account> accounts=new HashMap<>();
    Account account(UUID id){return accounts.computeIfAbsent(id,x->new Account());}
    static boolean valid(long n){return n>0&&n<=MAX_TRANSACTION;}
    boolean canDeposit(UUID id,long amount){return valid(amount)&&account(id).balance<=LIMIT-amount;}
    boolean canWithdraw(UUID id,long amount){return valid(amount)&&account(id).balance>=amount;}
    boolean deposit(UUID id,long amount){if(!canDeposit(id,amount))return false;Account a=account(id);a.balance+=amount;a.log("+"+amount+" cash deposit");return true;}
    boolean withdraw(UUID id,long amount){if(!canWithdraw(id,amount))return false;Account a=account(id);a.balance-=amount;a.log("-"+amount+" cash withdrawal");return true;}
    boolean transfer(UUID from,UUID to,long amount,String fromName,String toName){
        if(from.equals(to)||!canWithdraw(from,amount)||!canDeposit(to,amount))return false;
        Account a=account(from),b=account(to);a.balance-=amount;b.balance+=amount;
        a.log("-"+amount+" to "+toName);b.log("+"+amount+" from "+fromName);return true;
    }
}
