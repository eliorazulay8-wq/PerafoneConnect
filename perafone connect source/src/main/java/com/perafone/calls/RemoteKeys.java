package com.perafone.calls;
final class RemoteKeys {
    static int keysym(int k){
        if(k>=65&&k<=90)return k+32;
        if(k>=32&&k<=96)return k;
        if(k>=290&&k<=314)return 0xffbe+k-290;
        return switch(k){
            case 256->0xff1b;case 257->0xff0d;case 258->0xff09;case 259->0xff08;case 260->0xff63;case 261->0xffff;
            case 262->0xff53;case 263->0xff51;case 264->0xff54;case 265->0xff52;case 266->0xff55;case 267->0xff56;case 268->0xff50;case 269->0xff57;
            case 280->0xffe5;case 281->0xff14;case 282->0xff7f;case 283->0xff61;case 284->0xff13;
            case 340->0xffe1;case 341->0xffe3;case 342->0xffe9;case 343->0xffeb;case 344->0xffe2;case 345->0xffe4;case 346->0xffea;case 347->0xffec;
            default->0;
        };
    }
}
