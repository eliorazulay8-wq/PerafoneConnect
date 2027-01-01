package com.perafone.calls;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class PhoneCases {
    private static final String CASE="PerafoneCase";
    private static CompoundTag data(ItemStack s){
        return s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getCompound(CASE);
    }
    public static boolean isCase(ItemStack s){return !s.isEmpty()&&s.is(RepairContent.CASE_ITEM.get());}
    public static int color(ItemStack s){
        CompoundTag tag=data(s);
        if(!tag.contains("rgb"))return isCase(s)?CaseRules.DEFAULT_COLOR:CaseRules.NO_CASE;
        int rgb=tag.getInt("rgb");
        return rgb>=0&&rgb<CaseRules.COLOR_COUNT?rgb:CaseRules.NO_CASE;
    }
    public static int condition(ItemStack s){
        CompoundTag tag=data(s);
        return tag.contains("condition")?RepairRules.clamp(tag.getInt("condition")):100;
    }
    public static void set(ItemStack s,int rgb,int condition){
        if(rgb<0||rgb>=CaseRules.COLOR_COUNT)throw new IllegalArgumentException("RGB outside 24-bit range");
        if(!PhoneHardware.isPhone(s)&&!isCase(s))throw new IllegalArgumentException("Not a phone or case");
        CustomData.update(DataComponents.CUSTOM_DATA,s,outer->{
            CompoundTag tag=new CompoundTag();
            tag.putInt("rgb",rgb);
            tag.putInt("condition",RepairRules.clamp(condition));
            outer.put(CASE,tag);
        });
    }
    public static ItemStack remove(ItemStack phone){
        int color=color(phone);if(!PhoneHardware.isPhone(phone)||color<0)return ItemStack.EMPTY;
        ItemStack result=new ItemStack(RepairContent.CASE_ITEM.get());
        set(result,color,condition(phone));
        CustomData.update(DataComponents.CUSTOM_DATA,phone,outer->outer.remove(CASE));
        return result;
    }
    public static CaseRules.Impact protect(ItemStack phone,int damage){
        if(color(phone)<0)return new CaseRules.Impact(Math.max(0,damage),0,0);
        var protection=CaseRules.impact(damage,condition(phone));
        if(protection.absorbed()>0)set(phone,color(phone),protection.condition());
        return protection;
    }
    private PhoneCases(){}
}
