package com.perafone.calls;
import java.util.*;
public final class AssemblyRules {
    public static final int[] TIERS={1,2,3}, RAM={4,8,12,16,24}, STORAGE={64,128,256,512,1024,2048}, CAPACITY={3000,4000,5000,6000,8000,10000}, DISPLAY={0,1,2};
    public static final String[] DISPLAY_NAMES={"LCD","OLED","AMOLED"};
    public static final String[] STEPS={"Choose hardware","Install chassis, board and CPU","Install RAM and storage","Connect cameras, speaker and port","Install battery and display","Seal the chassis","Install PeraOS","Phone ready"};
    static boolean has(int[] a,int i){for(int n:a)if(n==i)return true;return false;}
    public record Spec(int cpu,int board,int ram,int storage,int capacity,int display,int camera,int body,int phoneCase){
        public Spec{if(!has(TIERS,cpu)||!has(TIERS,board)||cpu>board||!has(RAM,ram)||!has(STORAGE,storage)||!has(CAPACITY,capacity)||!has(DISPLAY,display)||!has(TIERS,camera)||body<0||body>0xffffff||phoneCase < -1||phoneCase>0xffffff)throw new IllegalArgumentException("Invalid hardware or colors");}
        public String encode(){return cpu+","+board+","+ram+","+storage+","+capacity+","+display+","+camera+","+body+","+phoneCase;}
        public static Spec decode(String v){String[] a=v.split(",",-1);if(a.length!=9)throw new IllegalArgumentException("Invalid specification");int[] n=Arrays.stream(a).mapToInt(Integer::parseInt).toArray();return new Spec(n[0],n[1],n[2],n[3],n[4],n[5],n[6],n[7],n[8]);}
    }
    public static Spec defaults(){return new Spec(1,1,4,64,4000,0,1,0xb0b9c4,-1);}
    public static Map<String,Integer> costs(Spec s,int stage){
        Map<String,Integer> m=new LinkedHashMap<>();
        if(stage==0||stage==1){m.put("back_cover",1);m.put("mainboard",s.board);m.put("processor",s.cpu);}
        if(stage==0||stage==2){m.put("memory",s.ram/4);m.put("storage",s.storage/64);}
        if(stage==0||stage==3){m.put("camera",s.camera);m.put("speaker",1);m.put("charging_port",1);}
        if(stage==0||stage==4){m.put("battery",(s.capacity+2999)/3000);m.put("display",s.display+1);}
        if((stage==0||stage==5)&&s.phoneCase>=0)m.put("phone_case",1);
        if(stage==0||stage==6)m.put("os_module",1);
        return m;
    }
    public static int batteryInterval(int nominal,int mah,int cpu,int display){return Math.max(1,nominal*mah/4000*100/(100+15*(cpu-1)-5*display));}
    public static String label(String id){return id.replace('_',' ');}
    private AssemblyRules(){}
}
