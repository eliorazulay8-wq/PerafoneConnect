package com.perafone.calls;
import java.util.*;
public class LifestyleRulesTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  String salt=DeviceRules.salt(),hash=DeviceRules.hash(salt,"123456");
  check(DeviceRules.validPin("0000")&&!DeviceRules.validPin("123")&&!DeviceRules.validPin("123456789")&&!DeviceRules.validPin("abcd"));
  check(DeviceRules.matches(salt,hash,"123456")&&!DeviceRules.matches(salt,hash,"123457")&&!DeviceRules.matches(DeviceRules.salt(),hash,"123456"));
  check(DeviceRules.clean("  test\n\t message ",12).equals("test messa")); 
  var trail=new ArcadeRules.Trail(new Random(1));int head=trail.path.getFirst();trail.turn(-1,0);trail.step();check(trail.path.getFirst()==head+1);
  var t=new ArcadeRules.Trail(new Random(2));t.ore=t.path.getFirst()+1;t.step();check(t.path.size()==4&&t.score==1);
  t.turn(0,-1);t.turn(-1,0);t.step();check(!t.over); // no direct reversal before next tick
  var m=new ArcadeRules.Meteor(new Random(3));m.move(-99);check(m.lane==0);m.move(99);check(m.lane==4);m.rocks[5]=4;m.step();check(m.over);
  var a=new ArcadeRules.Memory(new Random(4));int i=0,j=1;while(a.cells[j]!=a.cells[i])j++;a.tap(i,0);a.tap(j,0);check(a.pairs==1&&a.matched[i]&&a.matched[j]);int x=0;while(a.matched[x])x++;int y=x+1;while(a.matched[y]||a.cells[y]==a.cells[x])y++;a.tap(x,0);a.tap(y,0);check(a.shown(x)&&a.shown(y));a.tick(701);check(!a.shown(x)&&!a.shown(y));
  System.out.println("PIN checks, mail sanitation, trail mining, meteor collisions and memory tile rules passed.");
 }
}
