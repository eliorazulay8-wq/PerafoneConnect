package com.perafone.calls;
import java.util.UUID;
import dev.cinebloco.client.peraos.PeraScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
final class PhoneLockScreen extends Screen {
    private final Screen phone;private boolean requested,waiting;
    private String mode="loading",status="Checking device...",digits="",first="";
    private EditBox email;private String emailDraft="";
    private int l,t,pw,ph;private long opened=System.currentTimeMillis();
    PhoneLockScreen(Screen p){super(Component.literal("PeraOS"));phone=p;}
    private void send(String a){if(waiting)return;waiting=true;PerafoneCalls.sendAction(16,null,a);}
    void receive(UUID id,String state,String message){
        waiting=false;status=message;if(state.equals("email")&&email!=null)emailDraft=email.getValue();if(state.equals("ready")){DeviceGate.ready(phone,id);return;}
        mode=state.equals("intro")&&mode.equals("loading")?"boot":state;digits="";first="";rebuildWidgets();
    }
    private void button(String s,int x,int y,int w,int h,Runnable act){addRenderableWidget(Button.builder(Component.literal(s),b->act.run()).bounds(x,y,w,h).build());}
    protected void init(){
        pw=Math.min(206,width-12);ph=Math.min(224,height-8);l=(width-pw)/2;t=(height-ph)/2;
        if(!requested){requested=true;send("status");}
        if(mode.equals("intro")){button("Get started",l+10,t+ph-27,pw-20,20,()->send("account_status"));}
        else if(mode.equals("email")){
            email=new EditBox(font,l+10,t+75,pw-20,20,Component.literal("Email name"));email.setMaxLength(36);email.setValue(emailDraft);email.setHint(Component.literal("Choose a username"));addRenderableWidget(email);setInitialFocus(email);
            button("Create email",l+10,t+ph-48,pw-20,20,this::submitEmail);button("Cancel",l+10,t+ph-24,pw-20,20,this::onClose);
        }else if(mode.equals("email_existing")){
            button("Continue with email",l+10,t+ph-48,pw-20,20,()->send("account_continue"));button("Cancel",l+10,t+ph-24,pw-20,20,this::onClose);
        }
        else if(mode.equals("setup")||mode.equals("confirm")||mode.equals("locked")){
            int width=(pw-28)/3,step=Math.min(23,(ph-76)/4);int top=t+51;
            for(int i=0;i<12;i++){int n=i;String label=i<9?""+(i+1):i==9?"DEL":i==10?"0":"OK";button(label,l+8+(i%3)*(width+4),top+(i/3)*step,width,step-2,()->{if(n==9)erase();else if(n==11)submit();else append(n==10?'0':(char)('1'+n));});}
            if(mode.equals("setup")){int half=(pw-24)/2;button("Cancel",l+10,t+ph-23,half,19,this::onClose);button("Skip PIN",l+14+half,t+ph-23,half,19,()->send("setup:"));}
            else button("Cancel",l+10,t+ph-23,pw-20,19,this::onClose);
        }else if(mode.equals("error"))button("Close",l+10,t+ph-25,pw-20,20,this::onClose);
    }
    private void submitEmail(){if(waiting||email==null)return;emailDraft=email.getValue();String alias=MailAccounts.normalize(emailDraft);if(alias==null){status="Use 3-24 letters, numbers, . _ or -";return;}send("account:"+alias);}
    private void append(char c){if(!waiting&&digits.length()<8)digits+=c;}
    private void erase(){if(!waiting&&!digits.isEmpty())digits=digits.substring(0,digits.length()-1);}
    private void submit(){if(waiting||!(mode.equals("setup")||mode.equals("confirm")||mode.equals("locked")))return;if(!DeviceRules.validPin(digits)){status="Use 4-8 digits";return;}if(mode.equals("setup")){first=digits;digits="";mode="confirm";status="Repeat your PIN";rebuildWidgets();}else if(mode.equals("confirm")){if(first.equals(digits)){send("setup:"+digits);digits=first="";}else{mode="setup";status="PINs did not match";digits=first="";rebuildWidgets();}}else if(mode.equals("locked")){send("unlock:"+digits);digits="";}}
    @Override public boolean charTyped(char c,int mods){if(!mode.equals("email")&&c>='0'&&c<='9'){append(c);return true;}return super.charTyped(c,mods);}
    @Override public boolean keyPressed(int key,int scan,int mods){if(mode.equals("email")){if(key==257){submitEmail();return true;}return super.keyPressed(key,scan,mods);}if(key==259){erase();return true;}if(key==257){submit();return true;}return super.keyPressed(key,scan,mods);}
    @Override public void tick(){long now=System.currentTimeMillis();if(mode.equals("boot")&&now-opened>950){mode="intro";rebuildWidgets();}if(mode.equals("loading")&&now-opened>10000){waiting=false;mode="error";status="No server response. Reopen phone.";rebuildWidgets();}}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){PerafoneCalls.sendAction(16,null,"lock");super.onClose();}
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        renderBackground(g,mx,my,pt);g.fill(l,t,l+pw,t+ph,0xff101b29);g.fill(l+4,t+4,l+pw-4,t+ph-4,0xff192f44);
        String title=switch(mode){case "intro"->"Welcome to PeraOS";case "email","email_existing"->"1 / 2  PeraMail account";case "setup"->"2 / 2  Create a PIN";case "confirm"->"Confirm PIN";case "locked"->"Perafone locked";default->"PeraOS";};
        g.drawCenteredString(font,title,l+pw/2,t+11,0xfff4faff);
        g.drawCenteredString(font,font.plainSubstrByWidth(status,pw-16),l+pw/2,t+24,0xffa6d9f4);
        if(mode.equals("intro")){g.drawCenteredString(font,"Set up your new phone",l+pw/2,t+48,0xffffffff);g.drawCenteredString(font,"Games, mail and apps",l+pw/2,t+63,0xffb9d3e5);g.drawCenteredString(font,"Email first, then PIN",l+pw/2,t+80,0xffffd29c);}
        else if(mode.equals("email")){g.drawCenteredString(font,"Your new PeraMail address",l+pw/2,t+50,0xffeaf5ff);g.drawCenteredString(font,MailAccounts.DOMAIN,l+pw/2,t+100,0xff8de4e7);g.drawCenteredString(font,"Minecraft email only",l+pw/2,t+118,0xffb9d3e5);}
        else if(mode.equals("email_existing")){g.drawCenteredString(font,"Use your existing account",l+pw/2,t+58,0xffeaf5ff);g.drawCenteredString(font,font.plainSubstrByWidth(status,pw-20),l+pw/2,t+82,0xff8de4e7);}
        else if(mode.equals("setup")||mode.equals("confirm")||mode.equals("locked"))g.drawCenteredString(font,digits.isEmpty()?"Enter PIN":"*".repeat(digits.length()),l+pw/2,t+38,0xffffffff);
        else if(mode.equals("loading")||mode.equals("boot")){g.drawCenteredString(font,"P E R A O S",l+pw/2,t+48,0xff8de4e7);int progress=(int)((System.currentTimeMillis()-opened)%1400)*Math.max(1,pw-24)/1400;g.fill(l+12,t+68,l+pw-12,t+72,0xff344657);g.fill(l+12,t+68,l+12+progress,t+72,0xff72e0d1);}
        super.render(g,mx,my,pt);
    }
}
