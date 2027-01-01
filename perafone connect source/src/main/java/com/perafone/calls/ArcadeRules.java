package com.perafone.calls;
import java.util.*;
final class ArcadeRules {
    static final class Trail {
        final int size=9;final Deque<Integer> path=new ArrayDeque<>();final Random random;int dx=1,dy=0,pendingX=1,pendingY=0,score,ore;boolean over;
        Trail(Random r){random=r;path.add(4*size+4);path.add(4*size+3);path.add(4*size+2);spawn();}
        void spawn(){List<Integer> free=new ArrayList<>();for(int i=0;i<size*size;i++)if(!path.contains(i))free.add(i);if(free.isEmpty()){ore=-1;over=true;}else ore=free.get(random.nextInt(free.size()));}
        void turn(int x,int y){if(Math.abs(x)+Math.abs(y)==1&&!(x==-dx&&y==-dy)){pendingX=x;pendingY=y;}}
        void step(){if(over)return;dx=pendingX;dy=pendingY;int head=path.getFirst(),x=head%size+dx,y=head/size+dy;if(x<0||y<0||x>=size||y>=size){over=true;return;}int n=y*size+x;boolean eat=n==ore;if(path.contains(n)&&(eat||n!=path.getLast())){over=true;return;}if(!eat)path.removeLast();path.addFirst(n);if(eat){score++;spawn();}}
    }
    static final class Meteor {
        final Random random;final int[] rocks={-1,-1,-1,-1,-1,-1,-1};int lane=2,score;boolean over;
        Meteor(Random r){random=r;}
        void move(int d){lane=Math.max(0,Math.min(4,lane+d));}
        void step(){if(over)return;for(int i=rocks.length-1;i>0;i--)rocks[i]=rocks[i-1];rocks[0]=random.nextInt(5);if(rocks[rocks.length-1]==lane)over=true;else score++;}
    }
    static final class Memory {
        final int[] cells=new int[12];final boolean[] matched=new boolean[12];int first=-1,second=-1,attempts,pairs;long hideAt;
        Memory(Random r){List<Integer> a=new ArrayList<>();for(int i=0;i<6;i++){a.add(i);a.add(i);}Collections.shuffle(a,r);for(int i=0;i<12;i++)cells[i]=a.get(i);}
        void tick(long now){if(second>=0&&now>=hideAt){first=second=-1;}}
        void tap(int i,long now){tick(now);if(i<0||i>=12||matched[i]||i==first||second>=0)return;if(first<0){first=i;return;}second=i;attempts++;if(cells[first]==cells[i]){matched[first]=matched[i]=true;pairs++;first=second=-1;}else hideAt=now+700;}
        boolean shown(int i){return matched[i]||i==first||i==second;}
    }
}
