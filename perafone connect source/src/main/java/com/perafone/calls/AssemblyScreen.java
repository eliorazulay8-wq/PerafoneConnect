package com.perafone.calls;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
final class AssemblyScreen extends Screen {
    private final UUID token;private AssemblyRules.Spec spec=AssemblyRules.defaults();private int stage,left,top,pw,ph;
    private int[] choices={1,1,4,64,4000,0,1};private boolean withCase;private String status="";private EditBox body,caseColor;
    AssemblyScreen(UUID token,String snapshot){super(Component.literal("Perafone Assembly"));this.token=token;update(snapshot);}
    UUID token(){return token;}
    void update(String snapshot){try{String[] p=snapshot.split(";",3);stage=Integer.parseInt(p[0]);spec=AssemblyRules.Spec.decode(p[1]);status=p[2];if(stage==0){choices=new int[]{spec.cpu(),spec.board(),spec.ram(),spec.storage(),spec.capacity(),spec.display(),spec.camera()};withCase=spec.phoneCase()>=0;}if(minecraft!=null)rebuildWidgets();}catch(RuntimeException ignored){}}
    private void send(String a){PerafoneCalls.sendAction(15,token,a);}
    private Button button(String label,int x,int y,int w,Runnable r){return addRenderableWidget(Button.builder(Component.literal(label),b->r.run()).bounds(x,y,w,20).build());}
    private String choiceLabel(int i){return switch(i){case 0->"CPU tier "+choices[i];case 1->"Board tier "+choices[i];case 2->"RAM "+choices[i]+" GB";case 3->"Storage "+choices[i]+" GB";case 4->"Battery "+choices[i]+" mAh";case 5->AssemblyRules.DISPLAY_NAMES[choices[i]]+" display";default->"Camera tier "+choices[i];};}
    private void cycle(int i,Button b){int[] a=switch(i){case 2->AssemblyRules.RAM;case 3->AssemblyRules.STORAGE;case 4->AssemblyRules.CAPACITY;case 5->AssemblyRules.DISPLAY;default->AssemblyRules.TIERS;};int k=0;while(k<a.length&&a[k]!=choices[i])k++;choices[i]=a[(k+1)%a.length];b.setMessage(Component.literal(choiceLabel(i)));}
    protected void init(){
        pw=Math.min(348,width-8);ph=Math.min(240,height-8);left=(width-pw)/2;top=(height-ph)/2;int col=(pw-24)/2;
        if(stage==0){
            for(int i=0;i<7;i++){final int ix=i;addRenderableWidget(Button.builder(Component.literal(choiceLabel(i)),b->cycle(ix,b)).bounds(left+8+(i%2)*(col+8),top+28+(i/2)*21,col,20).build());}
            addRenderableWidget(Button.builder(Component.literal(withCase?"Case: fitted":"Case: none"),b->{withCase=!withCase;b.setMessage(Component.literal(withCase?"Case: fitted":"Case: none"));}).bounds(left+16+col,top+91,col,20).build());
            body=new EditBox(font,left+8,top+126,col,18,Component.literal("Body RGB"));body.setMaxLength(7);body.setValue(CaseRules.hex(spec.body()));addRenderableWidget(body);
            caseColor=new EditBox(font,left+16+col,top+126,col,18,Component.literal("Case RGB"));caseColor.setMaxLength(7);caseColor.setValue(spec.phoneCase()<0?"354650":CaseRules.hex(spec.phoneCase()));addRenderableWidget(caseColor);
            button("Start assembly",left+8,top+ph-25,pw-16,()->{try{int rgb=CaseRules.parse(body.getValue()),c=withCase?CaseRules.parse(caseColor.getValue()):-1;if(rgb<0||withCase&&c<0)throw new IllegalArgumentException("Enter six hexadecimal digits");var s=new AssemblyRules.Spec(choices[0],choices[1],choices[2],choices[3],choices[4],choices[5],choices[6],rgb,c);send("start:"+s.encode());}catch(IllegalArgumentException ex){status="Check colors and CPU tier <= board tier.";}} );
        }else if(stage<=6){button(stage==6?"Install PeraOS & build":"Check parts & continue",left+8,top+ph-25,pw-16,()->send(stage==6?"build":"next"));}
        else button("Done",left+8,top+ph-25,pw-16,this::onClose);
    }
    public void onClose(){send("close");super.onClose();}
    public boolean isPauseScreen(){return false;}
    public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g,mx,my,partial);g.fill(left,top,left+pw,top+ph,0xff14232e);
        g.drawString(font,"PERAFONE / ASSEMBLY STATION",left+8,top+9,0xffb8ecff,false);
        if(stage==0){
            g.drawString(font,"Body HEX",left+8,top+115,0xffbdd0dd,false);g.drawString(font,"Case HEX",left+16+(pw-24)/2,top+115,0xffbdd0dd,false);
            if(ph>=210)g.drawString(font,"Click a spec to cycle. Any RGB color.",left+8,top+150,0xffdce8ee,false);
            if(ph>=220)g.drawString(font,"Creative: free | Survival: parts + tools",left+8,top+161,0xffa2bccb,false);
        }else {
            g.drawString(font,"STEP "+Math.min(stage,6)+"/6  "+AssemblyRules.STEPS[Math.min(stage,7)],left+8,top+28,0xff8be6ca,false);
            g.drawString(font,"CPU "+spec.cpu()+" | Board "+spec.board()+" | "+spec.ram()+" GB RAM | "+spec.storage()+" GB",left+8,top+42,0xffe5eef4,false);
            g.drawString(font,spec.capacity()+" mAh | "+AssemblyRules.DISPLAY_NAMES[spec.display()]+" | Camera "+spec.camera(),left+8,top+53,0xffe5eef4,false);
            g.fill(left+8,top+65,left+24,top+76,0xff000000|spec.body());g.drawString(font,"Body #"+CaseRules.hex(spec.body()),left+29,top+67,0xffe5eef4,false);
            if(spec.phoneCase()>=0){g.fill(left+pw/2,top+65,left+pw/2+16,top+76,0xff000000|spec.phoneCase());g.drawString(font,"#"+CaseRules.hex(spec.phoneCase()),left+pw/2+20,top+67,0xffe5eef4,false);}
            if(stage<=6){int y=top+85;g.drawString(font,stage==6?"Final inventory check:":"Required for this step:",left+8,y,0xff8be6ca,false);
                int i=0;for(var e:AssemblyRules.costs(spec,stage==6?0:stage).entrySet()){g.drawString(font,e.getValue()+"x "+AssemblyRules.label(e.getKey()),left+8+(i%2)*(pw/2),y+13+(i/2)*11,0xffe5eef4,false);i++;}
                if(stage==6&&ph>=210){g.drawString(font,"Tools: driver, tweezers, spudger, opening kit",left+8,top+165,0xffbdd0dd,false);}
            }else g.drawString(font,"Your new phone is in your inventory.",left+8,top+94,0xff8be6ca,false);
        }
        g.drawString(font,font.plainSubstrByWidth(status,pw-16),left+8,top+ph-39,0xffffda97,false);
        super.render(g,mx,my,partial);
    }
}
