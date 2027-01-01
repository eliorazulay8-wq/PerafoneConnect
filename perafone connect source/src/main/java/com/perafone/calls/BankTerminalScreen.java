package com.perafone.calls;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.multiplayer.PlayerInfo;
import java.util.*;

final class BankTerminalScreen extends Screen {
    private EditBox amount;private Button recipient;private int left,top,pick;
    BankTerminalScreen(){super(Component.literal("PeraBank ATM"));}
    private List<PlayerInfo> peers(){var m=minecraft;if(m==null||m.getConnection()==null||m.player==null)return List.of();var p=new ArrayList<>(m.getConnection().getOnlinePlayers());p.removeIf(i->i.getProfile().getId().equals(m.player.getUUID()));p.sort(Comparator.comparing(i->i.getProfile().getName()));return p;}
    private void send(String cmd){BankClient.action(cmd+":"+amount.getValue(),null);}
    private void button(String s,int x,int y,int w,Runnable a){addRenderableWidget(Button.builder(Component.literal(s),b->a.run()).bounds(x,y,w,20).build());}
    protected void init(){
        left=(width-280)/2;top=Math.max(4,(height-202)/2);
        amount=new EditBox(font,left+12,top+57,160,20,Component.literal("Amount"));amount.setMaxLength(4);amount.setFilter(s->s.matches("[0-9]*"));amount.setValue("1");addRenderableWidget(amount);
        button("Sync",left+180,top+57,88,()->BankClient.action("status",null));
        button("Deposit",left+12,top+83,124,()->send("deposit"));button("Withdraw",left+144,top+83,124,()->send("withdraw"));
        recipient=addRenderableWidget(Button.builder(Component.literal("Choose player"),b->{pick++;updateRecipient();}).bounds(left+12,top+109,160,20).build());updateRecipient();
        button("Transfer",left+180,top+109,88,()->{var p=peers();if(!p.isEmpty())BankClient.action("transfer:"+amount.getValue(),p.get(Math.floorMod(pick,p.size())).getProfile().getId());});
    }
    private void updateRecipient(){var p=peers();recipient.setMessage(Component.literal(p.isEmpty()?"No player online":p.get(Math.floorMod(pick,p.size())).getProfile().getName()+" >"));}
    public boolean isPauseScreen(){return false;}
    public void onClose(){BankClient.action("close",null);super.onClose();}
    public void render(GuiGraphics g,int mx,int my,float pt){
        renderBackground(g,mx,my,pt);g.fill(left,top,left+280,top+202,0xff112f29);g.drawString(font,"PERABANK / ATM",left+12,top+9,0xffeafff6,false);
        g.drawString(font,BankClient.balance+" credits   |   "+BankClient.cash+" emeralds",left+12,top+30,0xff8de6c4,false);
        g.drawString(font,BankClient.status,left+12,top+136,0xffc4e6d9,false);
        int y=top+151;for(String r:BankClient.history){if(y>top+188)break;g.drawString(font,font.plainSubstrByWidth(r,255),left+12,y,0xffeafff6,false);y+=10;}
        super.render(g,mx,my,pt);
    }
}
