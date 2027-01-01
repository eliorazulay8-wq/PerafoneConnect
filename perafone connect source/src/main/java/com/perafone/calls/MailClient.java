package com.perafone.calls;
final class MailClient {
    static String account="";static String sender="",subject="",body="",status="";static int index,total;
    static void receive(String text){
        String[] a=text.split(";",6);
        try{switch(a[0]){case "account"->{account=a[1];}case "empty"->{index=total=0;sender=subject=body="";status="Inbox empty";}case "status"->{status=a[1];}case "mail"->{index=Integer.parseInt(a[1]);total=Integer.parseInt(a[2]);sender=a[3];subject=a[4];body=a[5];status="";}}}catch(RuntimeException ignored){}
    }
    static void read(int i){PerafoneCalls.sendAction(17,null,"read:"+i);}
}
