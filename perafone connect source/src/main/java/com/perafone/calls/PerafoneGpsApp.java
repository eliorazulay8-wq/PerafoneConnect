package com.perafone.calls;

import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PerafoneGpsApp extends App {
    private static final int WHITE=0xFFFFFFFF, MUTED=0xFF9EB0C2, BLUE=0xFF347DB5;
    private boolean waypointMode;
    private String coordinateDraft="";
    private int vx,vy,vw,vh,ticks;

    @Override public String id(){return "perafone_gps";}
    @Override public String nome(){return "GPS";}
    @Override public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/gps.png");}
    @Override public int fundo(){return 0xFF111A24;}
    @Override public boolean barraEscura(){return true;}
    @Override public void abriu(){PerafoneCalls.sendAction(6,null,"");PerafoneCalls.sendAction(8,null,"");}
    @Override public void fechou(){PerafoneCalls.sendAction(7,null,"");}
    @Override public void tick(){if(++ticks>=20){ticks=0;PerafoneCalls.sendAction(8,null,"");}}

    @Override public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float partial){
        vx=x;vy=y;vw=w;vh=h;
        int pad=Math.max(4,w/22);
        t.texto("GPS",x+pad,y+8,WHITE,1F);
        t.texto("Battery "+PhoneClientState.batteryPercent+"%",x+pad,y+20,MUTED,0.8F);
        t.ret(x+pad,y+31,w-pad*2,1,0xFF344657);
        tab(t,x+pad,y+37,(w-pad*2-4)/2,22,"Players",!waypointMode);
        tab(t,x+pad+(w-pad*2-4)/2+4,y+37,(w-pad*2-4)/2,22,"Waypoint",waypointMode);
        if(waypointMode) drawWaypoint(t,x,y,w,h,pad);
        else drawPlayers(t,x,y,w,h,pad);
    }

    private void drawPlayers(Tela t,int x,int y,int w,int h,int pad){
        List<PhoneClientState.GpsPoint> points=new ArrayList<>(PhoneClientState.gpsPoints.values());
        int top=y+65,rowH=28,max=Math.max(0,(h-104)/rowH);
        int shown=Math.min(max,points.size());
        for(int i=0;i<shown;i++){
            PhoneClientState.GpsPoint p=points.get(i);int yy=top+i*rowH;
            boolean selected=p.id().equals(PhoneClientState.gpsSelected);
            t.arred(x+pad,yy,w-pad*2,25,4,selected?0xFF34516D:0xFF1B2937);
            t.texto(shortName(p.name(),Math.max(5,(w-pad*2-14)/6)),x+pad+4,yy+3,WHITE,0.78F);
            t.texto(p.x()+", "+p.y()+", "+p.z(),x+pad+4,yy+14,MUTED,0.68F);
        }
        if(points.isEmpty())t.texto("No players found",x+pad,y+76,MUTED,0.8F);
        PhoneClientState.GpsPoint selected=PhoneClientState.gpsPoints.get(PhoneClientState.gpsSelected);
        if(selected!=null){
            String direction=directionTo(selected.x()+0.5,selected.z()+0.5,selected.dimension());
            t.texto(shortName(direction,Math.max(8,(w-pad*2)/5)),x+pad,y+h-32,0xFF9FC8FF,0.75F);
        }else t.texto("Tap a player for directions",x+pad,y+h-24,MUTED,0.7F);
    }

    private void drawWaypoint(Tela t,int x,int y,int w,int h,int pad){
        t.texto("Enter target coordinates:",x+pad,y+72,MUTED,0.8F);
        t.arred(x+pad,y+88,w-pad*2,25,4,0xFF1B2937);
        t.texto(shortName(coordinateDraft.isEmpty()?"X Z then Enter":coordinateDraft,Math.max(8,(w-pad*2)/5)),
                x+pad+5,y+96,WHITE,0.8F);
        if(PhoneClientState.waypointSet){
            String d=directionTo(PhoneClientState.waypointX,PhoneClientState.waypointZ,
                    Minecraft.getInstance().player==null?"":Minecraft.getInstance().player.level().dimension().location().toString());
            t.texto(shortName("Target "+PhoneClientState.waypointX+" "+PhoneClientState.waypointZ,Math.max(8,(w-pad*2)/5)),
                    x+pad,y+127,WHITE,0.75F);
            t.texto(shortName(d,Math.max(8,(w-pad*2)/5)),x+pad,y+143,0xFF9FC8FF,0.75F);
            int dx=(int)Math.round(PhoneClientState.waypointX-(Minecraft.getInstance().player==null?0:Minecraft.getInstance().player.getX()));
            int dz=(int)Math.round(PhoneClientState.waypointZ-(Minecraft.getInstance().player==null?0:Minecraft.getInstance().player.getZ()));
            t.texto("X "+dx+"   Z "+dz,x+pad,y+159,MUTED,0.75F);
        }
        t.texto("Type coordinates, Enter to set",x+pad,y+h-24,MUTED,0.68F);
    }

    private String directionTo(double tx,double tz,String dimension){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null)return "Join a world first";
        if(dimension!=null&&!dimension.isEmpty()&&!dimension.equals(mc.player.level().dimension().location().toString()))
            return "Target is in another dimension";
        double dx=tx-mc.player.getX(),dz=tz-mc.player.getZ();
        double distance=Math.sqrt(dx*dx+dz*dz);
        if(distance<2)return "You reached the location";
        String ns=dz<0?"North":"South",ew=dx<0?"West":"East";
        String bearing=Math.abs(dx)>distance*0.7?ew:Math.abs(dz)>distance*0.7?ns:ns+" "+ew;
        return bearing+" · "+Math.round(distance)+" blocks";
    }

    private void tab(Tela t,int x,int y,int w,int h,String label,boolean active){
        t.arred(x,y,w,h,4,active?BLUE:0xFF263746);t.meio(label,y+7,WHITE,0.75F,false);
    }

    @Override public boolean toque(int tx,int ty){
        int pad=Math.max(4,vw/22),tabY=vy+37,half=(vw-pad*2-4)/2;
        if(hit(tx,ty,vx+pad,tabY,half,22)){waypointMode=false;return true;}
        if(hit(tx,ty,vx+pad+half+4,tabY,half,22)){waypointMode=true;return true;}
        if(waypointMode){
            if(hit(tx,ty,vx+pad,vy+88,vw-pad*2,25)){
                PhoneClientState.waypointX=PhoneClientState.waypointZ=0;PhoneClientState.waypointSet=false;coordinateDraft="";return true;
            }
        }else{
            List<PhoneClientState.GpsPoint> points=new ArrayList<>(PhoneClientState.gpsPoints.values());
            int top=vy+65,rowH=28,max=Math.max(0,(vh-104)/rowH);
            for(int i=0;i<Math.min(max,points.size());i++){
                if(hit(tx,ty,vx+pad,top+i*rowH,vw-pad*2,25)){
                    PhoneClientState.gpsSelected=points.get(i).id();return true;
                }
            }
        }
        return false;
    }

    @Override public boolean tecla(int key,int scan,int modifiers){
        if(!waypointMode)return false;
        if(key==257){
            String[] parts=coordinateDraft.trim().split("[,\\s]+");
            try{
                if(parts.length<2)throw new NumberFormatException();
                PhoneClientState.waypointX=Double.parseDouble(parts[0]);
                PhoneClientState.waypointZ=Double.parseDouble(parts[1]);
                PhoneClientState.waypointSet=true;
                PhoneClientState.setStatus("Waypoint set");
            }catch(NumberFormatException ex){PhoneClientState.setStatus("Enter two valid numbers: X Z");}
            return true;
        }
        if(key==259&&!coordinateDraft.isEmpty()){coordinateDraft=coordinateDraft.substring(0,coordinateDraft.length()-1);return true;}
        return key==257;
    }
    @Override public boolean caractere(char c,int modifiers){
        if(!waypointMode)return false;
        if((Character.isDigit(c)||c=='-'||c=='+'||c=='.'||c==','||Character.isWhitespace(c))&&coordinateDraft.length()<32)coordinateDraft+=c;
        return true;
    }
    @Override public boolean digitando(){return waypointMode;}
    @Override public boolean voltar(){if(waypointMode){waypointMode=false;return true;}return false;}

    private static List<PlayerInfo> online(){
        Minecraft mc=Minecraft.getInstance();
        if(mc.getConnection()==null)return List.of();
        return new ArrayList<>(mc.getConnection().getOnlinePlayers());
    }
    private static String shortName(String s,int max){if(s==null||max<1)return "";return s.length()<=max?s:s.substring(0,Math.max(1,max-1))+"…";}
    private static boolean hit(int x,int y,int bx,int by,int w,int h){return x>=bx&&x<bx+w&&y>=by&&y<by+h;}
}
