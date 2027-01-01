package com.perafone.calls;

import java.io.*;
import java.util.Arrays;

/** Bounded decoders for ordinary RFB 32-bit little-endian true-color rectangles (RFC 6143). */
final class RfbRectangles {
    static int pixel(DataInputStream in)throws IOException{int b=in.readUnsignedByte(),g=in.readUnsignedByte(),r=in.readUnsignedByte();in.readUnsignedByte();return 0xff000000|b<<16|g<<8|r;}
    static void raw(byte[] raw,int[] pixels,int stride,int x,int y,int w,int h){for(int j=0;j<h;j++)for(int k=0;k<w;k++){int p=(j*w+k)*4;pixels[(y+j)*stride+x+k]=0xff000000|((raw[p]&255)<<16)|((raw[p+1]&255)<<8)|(raw[p+2]&255);}}
    static void fill(int[] p,int stride,int x,int y,int w,int h,int color){for(int j=0;j<h;j++)Arrays.fill(p,(y+j)*stride+x,(y+j)*stride+x+w,color);}
    static void copy(DataInputStream in,int[] p,int stride,int height,int x,int y,int w,int h)throws IOException{
        int sx=in.readUnsignedShort(),sy=in.readUnsignedShort();if(sx+w>stride||sy+h>height)throw new IOException("CopyRect outside framebuffer");
        if(y>sy&&y<sy+h){for(int j=h-1;j>=0;j--)System.arraycopy(p,(sy+j)*stride+sx,p,(y+j)*stride+x,w);}
        else for(int j=0;j<h;j++)System.arraycopy(p,(sy+j)*stride+sx,p,(y+j)*stride+x,w);
    }
    static void rre(DataInputStream in,int[] p,int stride,int x,int y,int w,int h)throws IOException{
        int n=in.readInt();if(n<0||n>(long)w*h)throw new IOException("RRE rectangle count exceeds limit");
        fill(p,stride,x,y,w,h,pixel(in));long work=0;
        for(int i=0;i<n;i++){int c=pixel(in),sx=in.readUnsignedShort(),sy=in.readUnsignedShort(),sw=in.readUnsignedShort(),sh=in.readUnsignedShort();if(sw<1||sh<1||sx+sw>w||sy+sh>h||(work+=(long)sw*sh)>(long)w*h*8)throw new IOException("RRE bounds/work limit");fill(p,stride,x+sx,y+sy,sw,sh,c);}
    }
    static void hextile(DataInputStream in,int[] p,int stride,int x,int y,int w,int h)throws IOException{
        int bg=0,fg=0;boolean haveBg=false,haveFg=false;
        for(int ty=0;ty<h;ty+=16)for(int tx=0;tx<w;tx+=16){
            int tw=Math.min(16,w-tx),th=Math.min(16,h-ty),flags=in.readUnsignedByte();
            if((flags&~31)!=0)throw new IOException("Unknown Hextile flags");
            if((flags&1)!=0){byte[] tile=new byte[tw*th*4];in.readFully(tile);raw(tile,p,stride,x+tx,y+ty,tw,th);haveBg=haveFg=false;continue;}
            if((flags&2)!=0){bg=pixel(in);haveBg=true;}if(!haveBg)throw new IOException("Missing Hextile background");
            fill(p,stride,x+tx,y+ty,tw,th,bg);
            if((flags&4)!=0){fg=pixel(in);haveFg=true;}
            if((flags&8)==0)continue;
            boolean colored=(flags&16)!=0;if(colored)haveFg=false;
            int n=in.readUnsignedByte();if(!colored&&!haveFg&&n>0)throw new IOException("Missing Hextile foreground");
            for(int i=0;i<n;i++){int c=colored?pixel(in):fg,xy=in.readUnsignedByte(),wh=in.readUnsignedByte(),sx=xy>>>4,sy=xy&15,sw=(wh>>>4)+1,sh=(wh&15)+1;
                if(sx+sw>tw||sy+sh>th)throw new IOException("Hextile subrect outside tile");fill(p,stride,x+tx+sx,y+ty+sy,sw,sh,c);}
        }
    }
}
