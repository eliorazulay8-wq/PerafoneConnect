package com.perafone.calls;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

/** Explicit on-demand Windows desktop speech. No shell interpolation of user input. */
final class LocalSpeech {
    record Result(String text,String error){}
    private static final String DICTATE="$ErrorActionPreference='Stop'; [Console]::OutputEncoding=[Text.Encoding]::UTF8; Add-Type -AssemblyName System.Speech; $e=New-Object System.Speech.Recognition.SpeechRecognitionEngine; try {$e.LoadGrammar((New-Object System.Speech.Recognition.DictationGrammar)); $e.SetInputToDefaultAudioDevice(); $r=$e.Recognize([TimeSpan]::FromSeconds(7)); if($null -ne $r){[Console]::Write($r.Text)}} finally {$e.Dispose()}";
    private static final String SPEAK="$ErrorActionPreference='Stop'; [Console]::InputEncoding=[Text.Encoding]::UTF8; Add-Type -AssemblyName System.Speech; $s=New-Object System.Speech.Synthesis.SpeechSynthesizer; try {$s.Speak([Console]::In.ReadToEnd())} finally {$s.Dispose()}";
    static boolean supported(){return System.getProperty("os.name","").toLowerCase(Locale.ROOT).startsWith("windows");}
    private static final java.util.concurrent.atomic.AtomicBoolean BUSY=new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicReference<Process> PROCESS=new java.util.concurrent.atomic.AtomicReference<>();
    private static final java.util.concurrent.atomic.AtomicLong GENERATION=new java.util.concurrent.atomic.AtomicLong();
    static void cancel(){GENERATION.incrementAndGet();Process p=PROCESS.get();if(p!=null)p.destroyForcibly();}
    static CompletableFuture<Result> listen(){return run(DICTATE,"");}
    static CompletableFuture<Result> speak(String text){return run(SPEAK,text.substring(0,Math.min(1200,text.length())));}
    private static CompletableFuture<Result> run(String script,String text){
        if(!supported())return CompletableFuture.completedFuture(new Result("","Windows speech is required."));
        if(!BUSY.compareAndSet(false,true))return CompletableFuture.completedFuture(new Result("","Speech is already running."));
        long generation=GENERATION.get();
        return CompletableFuture.supplyAsync(()->{
            Process p=null;
            try{
                if(generation!=GENERATION.get())return new Result("","Speech cancelled.");
                String encoded=Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
                String root=System.getenv("SystemRoot");if(root==null||root.isBlank())throw new IOException("Windows directory unavailable");
                String exe=java.nio.file.Path.of(root,"System32","WindowsPowerShell","v1.0","powershell.exe").toString();
                p=new ProcessBuilder(exe,"-NoProfile","-NonInteractive","-EncodedCommand",encoded).redirectErrorStream(true).start();PROCESS.set(p);if(generation!=GENERATION.get()){p.destroyForcibly();return new Result("","Speech cancelled.");}
                try(OutputStream out=p.getOutputStream()){out.write(text.getBytes(StandardCharsets.UTF_8));}
                if(!p.waitFor(script.equals(DICTATE)?15:60,TimeUnit.SECONDS)){p.destroyForcibly();return new Result("","Speech timed out.");}
                String result=new String(p.getInputStream().readNBytes(4096),StandardCharsets.UTF_8).strip();
                if(p.exitValue()!=0)return new Result("","Windows speech engine unavailable. Check speech language and microphone permissions.");
                if(script.equals(DICTATE)&&result.isBlank())return new Result("","No speech recognized.");
                return new Result(result,"");
            }catch(IOException e){return new Result("","Could not start Windows speech.");}
            catch(InterruptedException e){Thread.currentThread().interrupt();return new Result("","Speech interrupted.");}
            finally{if(p!=null&&p.isAlive())p.destroyForcibly();PROCESS.compareAndSet(p,null);BUSY.set(false);}
        });
    }
}
