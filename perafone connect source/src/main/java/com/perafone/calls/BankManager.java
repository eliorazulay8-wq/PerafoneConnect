package com.perafone.calls;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Inventory;

/** Server-thread transactions; no client-provided balance or account owner. */
final class BankManager {
    private record Terminal(BlockPos pos,String dimension,long expires){}
    private static final Map<UUID,Terminal> terminals=new HashMap<>();
    static void openTerminal(ServerPlayer p,BlockPos pos){
        if(p.isSpectator())return;
        terminals.put(p.getUUID(),new Terminal(pos.immutable(),p.level().dimension().location().toString(),p.level().getGameTime()+6000));
        PerafoneCalls.sendRepairState(p,14,p.getUUID(),"");
        publish(p,"Ready");
    }
    static void logout(ServerPlayer p){terminals.remove(p.getUUID());}
    private static boolean terminal(ServerPlayer p){
        var t=terminals.get(p.getUUID());
        return t!=null&&p.level().getGameTime()<=t.expires&&t.dimension.equals(p.level().dimension().location().toString())
          &&p.distanceToSqr(t.pos.getX()+.5,t.pos.getY()+.5,t.pos.getZ()+.5)<=36&&p.level().hasChunkAt(t.pos)
          &&p.level().getBlockState(t.pos).is(BankContent.ATM.get());
    }
    private static boolean permitted(ServerPlayer p){var s=PhoneHardware.held(p);return !p.isSpectator()&&p.isAlive()&&(terminal(p)||(PhoneHardware.isPhone(s)&&PhoneHardware.canOperate(s)&&DeviceManager.allowed(p,s)&&BatteryManager.battery(p)>0));}
    static void publish(ServerPlayer p,String status){
        var a=BankData.get(p).ledger.account(p.getUUID());
        StringBuilder text=new StringBuilder().append(a.balance).append(';').append(cash(p)).append(';').append(status.replace(';',':'));
        for(String line:a.history){String v=line.replace(';',':');if(text.length()+v.length()+1>270)break;text.append(';').append(v);}
        PerafoneCalls.sendRepairState(p,12,p.getUUID(),text.toString());
    }
    static int cash(ServerPlayer p){int n=0;for(ItemStack s:p.getInventory().items)if(s.is(Items.EMERALD))n+=s.getCount();return n;}
    private static int freeSpace(ServerPlayer p){
        int n=0;ItemStack plain=new ItemStack(Items.EMERALD);
        for(ItemStack s:p.getInventory().items)if(s.isEmpty())n+=plain.getMaxStackSize();else if(ItemStack.isSameItemSameComponents(s,plain))n+=Math.max(0,s.getMaxStackSize()-s.getCount());
        return n;
    }
    private static void removeCash(ServerPlayer p,int n){for(ItemStack s:p.getInventory().items)if(s.is(Items.EMERALD)&&n>0){int m=Math.min(n,s.getCount());s.shrink(m);n-=m;}}
    private static void giveCash(ServerPlayer p,int n){
        Inventory inv=p.getInventory();ItemStack plain=new ItemStack(Items.EMERALD);
        for(ItemStack s:inv.items)if(!s.isEmpty()&&ItemStack.isSameItemSameComponents(s,plain)&&n>0){int m=Math.min(n,s.getMaxStackSize()-s.getCount());if(m>0){s.grow(m);n-=m;}}
        for(int i=0;i<inv.items.size()&&n>0;i++)if(inv.items.get(i).isEmpty()){int m=Math.min(n,plain.getMaxStackSize());inv.setItem(i,new ItemStack(Items.EMERALD,m));n-=m;}
    }
    static void act(ServerPlayer p,UUID target,String text){
        if("close".equals(text)){terminals.remove(p.getUUID());return;}
        if(!permitted(p)){publish(p,"Hold a working phone or use an ATM");return;}
        if("status".equals(text)){publish(p,"Ready");return;}
        String[] args=text.split(":",2);int amount;
        try{amount=Integer.parseInt(args[1]);}catch(RuntimeException ex){publish(p,"Invalid amount");return;}
        if(!BankLedger.valid(amount)){publish(p,"Amount must be 1-4096");return;}
        BankData d=BankData.get(p);var ledger=d.ledger;UUID id=p.getUUID();String status;
        switch(args[0]){
            case "deposit" -> {if(cash(p)<amount)status="Not enough emeralds";else if(!ledger.canDeposit(id,amount))status="Account limit";else{removeCash(p,amount);ledger.deposit(id,amount);d.setDirty();p.getInventory().setChanged();status="Deposit complete";}}
            case "withdraw" -> {if(!ledger.canWithdraw(id,amount))status="Insufficient balance";else if(freeSpace(p)<amount)status="Inventory full";else{ledger.withdraw(id,amount);giveCash(p,amount);d.setDirty();p.getInventory().setChanged();status="Withdrawal complete";}}
            case "transfer" -> {
                ServerPlayer q=target==null?null:p.server.getPlayerList().getPlayer(target);
                if(q==null)status="Select an online player";
                else if(!ledger.transfer(id,q.getUUID(),amount,p.getGameProfile().getName(),q.getGameProfile().getName()))status="Transfer declined";
                else{d.setDirty();status="Transfer complete";publish(q,"Payment received");}
            }
            default -> status="Unknown action";
        }
        publish(p,status);
    }
}
