import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import java.util.zip.Deflater;
import javax.imageio.*;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.util.concurrent.TimeUnit;

/**
 * Optional user-operated, loopback-only RFB host for a SEPARATE desktop session.
 * No game injection or process launch. Sharing requires clicking Start.
 */
public final class PeraLinkHost {
    interface Desktop {
        int width();int height();int[] capture();
        default byte[] jpegFrame()throws IOException{return null;}
        default BufferedImage captureImage(){int w=width(),h=height();int[] rgb=capture();if(rgb.length!=w*h)throw new IllegalStateException("Desktop size changed");BufferedImage b=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);b.setRGB(0,0,w,h,rgb,0,w);return b;}
        void pointer(int mask,int x,int y);
        default void relative(int mask,int dx,int dy){}
        void key(int sym,boolean down);
        void release();
    }
    static byte[] challengeResponse(char[] password,byte[] challenge)throws GeneralSecurityException{
        byte[] key=new byte[8];for(int i=0;i<password.length&&i<8;i++)key[i]=(byte)(Integer.reverse(password[i]&255)>>>24);
        try{Cipher c=Cipher.getInstance("DES/ECB/NoPadding");c.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"DES"));return c.doFinal(challenge);}finally{Arrays.fill(key,(byte)0);}
    }
    @FunctionalInterface interface Launcher {void open() throws IOException;}
    static final class Host implements AutoCloseable {
        private final ServerSocket server;private final Desktop desktop;private final char[] password;private final boolean controls,compression;private final Launcher launcher;
        private volatile boolean closed,authenticated;private volatile Socket client;
        private final java.util.function.Consumer<String> status;
        Host(int port,Desktop d,char[] p,boolean controls,java.util.function.Consumer<String> status)throws IOException{this(port,d,p,controls,true,status);}
        Host(int port,Desktop d,char[] p,boolean controls,boolean compression,java.util.function.Consumer<String> status)throws IOException{this(port,d,p,controls,compression,null,status);}
        Host(int port,Desktop d,char[] p,boolean controls,boolean compression,Launcher launcher,java.util.function.Consumer<String> status)throws IOException{
            if(p.length<1||p.length>8)throw new IOException("VNC password must be 1–8 characters");
            if(d.width()<1||d.height()<1||d.width()>3840||d.height()>2160)throw new IOException("Choose a display no larger than 3840x2160");
            server=new ServerSocket();server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),port),1);
            desktop=d;password=p.clone();this.controls=controls;this.compression=compression;this.launcher=controls?launcher:null;this.status=status;
            Thread.ofVirtual().name("PeraLink listener").start(this::loop);
        }
        int port(){return server.getLocalPort();}
        boolean viewerAuthorized(){return authenticated&&!closed;}
        private void loop(){
            status.accept("Sharing active — loopback port "+port());
            while(!closed){try(Socket s=server.accept()){client=s;if(closed)break;
                status.accept("Authenticating local viewer");serve(s);
            }catch(Exception e){if(!closed)status.accept("Viewer disconnected: "+Objects.toString(e.getMessage(),"connection closed"));}
            finally{authenticated=false;desktop.release();client=null;}}
        }
        private void serve(Socket socket)throws Exception{
            socket.setSoTimeout(8000);socket.setTcpNoDelay(true);
            DataInputStream in=new DataInputStream(new BufferedInputStream(socket.getInputStream(),65536));DataOutputStream out=new DataOutputStream(new BufferedOutputStream(socket.getOutputStream(),65536));
            byte[] version="RFB 003.008\n".getBytes(StandardCharsets.US_ASCII);out.write(version);out.flush();
            if(!Arrays.equals(version,in.readNBytes(12)))throw new IOException("RFB 3.8 required");
            out.writeByte(1);out.writeByte(2);out.flush();if(in.readUnsignedByte()!=2)throw new IOException("Authentication required");
            byte[] challenge=new byte[16];new SecureRandom().nextBytes(challenge);out.write(challenge);out.flush();
            byte[] expected=challengeResponse(password,challenge),got=in.readNBytes(16);boolean ok=MessageDigest.isEqual(expected,got);Arrays.fill(expected,(byte)0);
            out.writeInt(ok?0:1);if(!ok){byte[] msg="Authentication failed".getBytes(StandardCharsets.UTF_8);out.writeInt(msg.length);out.write(msg);out.flush();return;}out.flush();in.readUnsignedByte();
            int w=desktop.width(),h=desktop.height();
            out.writeShort(w);out.writeShort(h);pixelFormat(out);byte[] name=("PeraLink Game Desktop; relative-v1; jpeg-v1"+(launcher==null?"":"; minecraft-launcher-v1")).getBytes(StandardCharsets.UTF_8);out.writeInt(name.length);out.write(name);out.flush();socket.setSoTimeout(0);
            authenticated=true;status.accept("Viewer connected — "+(controls?"control enabled":"view only"));
            boolean zlib=false,jpeg=false,launchUsed=false;
            var updates=new java.util.concurrent.ArrayBlockingQueue<Update>(2);
            var failure=new java.util.concurrent.atomic.AtomicReference<Exception>();
            Thread video=Thread.ofVirtual().name("PeraLink video").start(()->{
                try{videoLoop(socket,out,updates,w,h);}
                catch(Exception ex){failure.set(ex);try{socket.close();}catch(IOException ignored){}}
            });
            try{while(!closed){
                int type=in.readUnsignedByte();
                switch(type){
                    case 0->{in.readNBytes(3);byte[] format=in.readNBytes(16);ByteArrayOutputStream bytes=new ByteArrayOutputStream();pixelFormat(new DataOutputStream(bytes));if(!Arrays.equals(format,bytes.toByteArray()))throw new IOException("Pixel format unsupported");}
                    case 2->{in.readUnsignedByte();int n=in.readUnsignedShort();if(n>256)throw new IOException("Too many encodings");boolean raw=false;zlib=false;jpeg=false;for(int i=0;i<n;i++){int encoding=in.readInt();if(encoding==0)raw=true;if(encoding==6&&compression)zlib=true;if(encoding==-31001)jpeg=true;}if(!raw&&!zlib)throw new IOException("Raw or zlib encoding required");}
                    case 3->{
                        in.readUnsignedByte();int x=in.readUnsignedShort(),y=in.readUnsignedShort(),rw=in.readUnsignedShort(),rh=in.readUnsignedShort();
                        if(rw<1||rh<1||x+rw>w||y+rh>h)throw new IOException("Invalid update area");
                        if(!updates.offer(new Update(x,y,rw,rh,zlib,jpeg)))throw new IOException("Too many pending frame requests");
                    }
                    case 4->{boolean down=in.readUnsignedByte()!=0;in.readUnsignedShort();int sym=in.readInt();if(controls)desktop.key(sym,down);}
                    case 5->{int mask=in.readUnsignedByte(),x=in.readUnsignedShort(),y=in.readUnsignedShort();if(controls&&x<w&&y<h)desktop.pointer(mask,x,y);}
                    case 251->{if(launcher!=null&&controls&&!launchUsed){launchUsed=true;try{launcher.open();status.accept("Minecraft Launcher requested. Choose your installed 1.12.2 profile.");}catch(IOException e){status.accept("Launcher unavailable: "+Objects.toString(e.getMessage(),"Cannot open installed launcher"));}}}
                    case 250->{int mask=in.readUnsignedByte(),dx=in.readShort(),dy=in.readShort();if(controls)desktop.relative(mask,Math.max(-2048,Math.min(2048,dx)),Math.max(-2048,Math.min(2048,dy)));}
                    case 6->{in.readNBytes(3);int n=in.readInt();if(n<0||n>65536)throw new IOException("Invalid clipboard");in.readNBytes(n);}
                    default->throw new IOException("Unsupported client message");
                }
            }}catch(IOException e){if(failure.get()!=null)throw failure.get();throw e;}
            finally{try{socket.close();}catch(IOException ignored){}video.interrupt();video.join(6000);}
        }
        record Update(int x,int y,int w,int h,boolean zlib,boolean jpeg){}
        private void videoLoop(Socket socket,DataOutputStream out,java.util.concurrent.BlockingQueue<Update> updates,int w,int h)throws Exception{
            long last=0;Deflater deflater=new Deflater(Deflater.BEST_SPEED);
            ImageWriter writer=ImageIO.getImageWritersByFormatName("JPEG").next();ImageWriteParam params=writer.getDefaultWriteParam();
            params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);params.setCompressionQuality(.78f);
            ByteArrayOutputStream jpg=new ByteArrayOutputStream(262144);
            try{while(!closed&&!socket.isClosed()){
                Update u=updates.take();int x=u.x(),y=u.y(),rw=u.w(),rh=u.h();boolean zlib=u.zlib(),jpeg=u.jpeg();
                        long pause=1_000_000_000L/240-(System.nanoTime()-last);if(pause>0)TimeUnit.NANOSECONDS.sleep(pause);last=System.nanoTime();
                        boolean fast=jpeg&&x==0&&y==0&&rw==w&&rh==h;
                        if(fast){
                            byte[] nativeJpeg=desktop.jpegFrame();
                            if(nativeJpeg==null){
                                BufferedImage image=desktop.captureImage();if(image.getWidth()!=w||image.getHeight()!=h)throw new IOException("Desktop resolution changed; restart sharing");
                                jpg.reset();try(var stream=new MemoryCacheImageOutputStream(jpg)){writer.setOutput(stream);writer.write(null,new IIOImage(image,null,null),params);stream.flush();}finally{writer.setOutput(null);}
                            }
                            int size=nativeJpeg==null?jpg.size():nativeJpeg.length;
                            if(size<1||size>3840*2160*4+65536)throw new IOException("JPEG frame too large");
                            out.writeByte(0);out.writeByte(0);out.writeShort(1);out.writeShort(x);out.writeShort(y);out.writeShort(rw);out.writeShort(rh);out.writeInt(-31001);out.writeInt(size);
                            if(nativeJpeg==null)jpg.writeTo(out);else out.write(nativeJpeg);out.flush();continue;
                        }
                        int[] rgb=desktop.capture();if(rgb.length!=w*h)throw new IOException("Desktop resolution changed; restart sharing");
                        out.writeByte(0);out.writeByte(0);out.writeShort(1);out.writeShort(x);out.writeShort(y);out.writeShort(rw);out.writeShort(rh);out.writeInt(zlib?6:0);
                        byte[] raw=new byte[rw*rh*4];for(int j=0;j<rh;j++)for(int i=0;i<rw;i++){int c=rgb[(y+j)*w+x+i],p=(j*rw+i)*4;raw[p]=(byte)c;raw[p+1]=(byte)(c>>8);raw[p+2]=(byte)(c>>16);raw[p+3]=0;}
                        if(zlib){deflater.setInput(raw);ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] buffer=new byte[65536];for(;;){int n=deflater.deflate(buffer,0,buffer.length,Deflater.SYNC_FLUSH);bytes.write(buffer,0,n);if(deflater.needsInput()&&n<buffer.length)break;if(n==0)throw new IOException("Compression failed");}out.writeInt(bytes.size());bytes.writeTo(out);}else out.write(raw);
                        out.flush();
            }}finally{deflater.end();writer.dispose();}
        }
        private static void pixelFormat(DataOutputStream out)throws IOException{out.writeByte(32);out.writeByte(24);out.writeByte(0);out.writeByte(1);out.writeShort(255);out.writeShort(255);out.writeShort(255);out.writeByte(16);out.writeByte(8);out.writeByte(0);out.write(new byte[3]);}
        public void close(){closed=true;authenticated=false;try{server.close();}catch(IOException ignored){}Socket c=client;if(c!=null)try{c.close();}catch(IOException ignored){}desktop.release();Arrays.fill(password,'\0');status.accept("Sharing stopped");}
    }
    static final class RobotDesktop implements Desktop {
        private final Robot robot;private final Rectangle bounds;private final int w,h;
        private final String ffmpeg;private final int captureFps;private FfmpegCapture backend;
        private final Set<Integer> keys=new HashSet<>();private int buttons;
        RobotDesktop(GraphicsDevice device)throws AWTException{this(device,null,120);}
        RobotDesktop(GraphicsDevice device,String ffmpeg,int fps)throws AWTException{this.ffmpeg=ffmpeg;captureFps=fps;bounds=device.getDefaultConfiguration().getBounds();robot=new Robot(device);w=bounds.width;h=bounds.height;robot.setAutoDelay(0);}
        public int width(){return w;}public int height(){return h;}
        public BufferedImage captureImage(){return robot.createScreenCapture(bounds);}
        public byte[] jpegFrame()throws IOException{if(ffmpeg==null)return null;FfmpegCapture capture;synchronized(this){if(backend==null)backend=new FfmpegCapture(FfmpegCapture.desktopCommand(ffmpeg,bounds,captureFps));capture=backend;}return capture.next();}
        public int[] capture(){BufferedImage image=captureImage();return image.getRGB(0,0,w,h,null,0,w);}
        public synchronized void pointer(int mask,int x,int y){
            robot.mouseMove(bounds.x+x,bounds.y+y);
            for(int bit:new int[]{1,2,4}){int awt=bit==1?InputEvent.BUTTON1_DOWN_MASK:bit==2?InputEvent.BUTTON2_DOWN_MASK:InputEvent.BUTTON3_DOWN_MASK;
                if((mask&bit)!=0&&(buttons&bit)==0)robot.mousePress(awt);if((mask&bit)==0&&(buttons&bit)!=0)robot.mouseRelease(awt);}
            if((mask&8)!=0&&(buttons&8)==0)robot.mouseWheel(-1);if((mask&16)!=0&&(buttons&16)==0)robot.mouseWheel(1);buttons=mask;
        }
        public synchronized void relative(int mask,int dx,int dy){PointerInfo info=MouseInfo.getPointerInfo();if(info==null)return;Point p=info.getLocation();pointer(mask,Math.max(0,Math.min(w-1,p.x-bounds.x+dx)),Math.max(0,Math.min(h-1,p.y-bounds.y+dy)));}
        public synchronized void key(int sym,boolean down){int k=awtKey(sym);if(k==KeyEvent.VK_UNDEFINED)return;try{if(down){robot.keyPress(k);keys.add(k);}else{robot.keyRelease(k);keys.remove(k);}}catch(IllegalArgumentException ignored){}}
        public synchronized void release(){if(backend!=null){backend.close();backend=null;}for(int k:keys)try{robot.keyRelease(k);}catch(Exception ignored){}keys.clear();
            for(int bit:new int[]{1,2,4})if((buttons&bit)!=0)try{robot.mouseRelease(bit==1?InputEvent.BUTTON1_DOWN_MASK:bit==2?InputEvent.BUTTON2_DOWN_MASK:InputEvent.BUTTON3_DOWN_MASK);}catch(Exception ignored){}buttons=0;}
        static int awtKey(int s){
            if(s>=0xffbe&&s<=0xffd5)return s<=0xffc9?KeyEvent.VK_F1+s-0xffbe:KeyEvent.VK_F13+s-0xffca;
            if(s>=32&&s<=126)return KeyEvent.getExtendedKeyCodeForChar(s);
            return switch(s){case 0xff1b->KeyEvent.VK_ESCAPE;case 0xff0d->KeyEvent.VK_ENTER;case 0xff09->KeyEvent.VK_TAB;case 0xff08->KeyEvent.VK_BACK_SPACE;case 0xff63->KeyEvent.VK_INSERT;case 0xffff->KeyEvent.VK_DELETE;case 0xff53->KeyEvent.VK_RIGHT;case 0xff51->KeyEvent.VK_LEFT;case 0xff54->KeyEvent.VK_DOWN;case 0xff52->KeyEvent.VK_UP;case 0xff55->KeyEvent.VK_PAGE_UP;case 0xff56->KeyEvent.VK_PAGE_DOWN;case 0xff50->KeyEvent.VK_HOME;case 0xff57->KeyEvent.VK_END;case 0xffe1,0xffe2->KeyEvent.VK_SHIFT;case 0xffe3,0xffe4->KeyEvent.VK_CONTROL;case 0xffe9,0xffea->KeyEvent.VK_ALT;case 0xffeb,0xffec->KeyEvent.VK_META;default->KeyEvent.VK_UNDEFINED;};
        }
    }
    public static void main(String[] args){SwingUtilities.invokeLater(PeraLinkHost::ui);}
    private static void ui(){
        JFrame f=new JFrame("PeraLink Host — separate desktop");f.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        GraphicsDevice[] devices=GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        String[] titles=Arrays.stream(devices).map(d->{Rectangle b=d.getDefaultConfiguration().getBounds();return d.getIDstring()+"  "+b.width+" x "+b.height;}).toArray(String[]::new);
        JComboBox<String> display=new JComboBox<>(titles);JTextField port=new JTextField("5900");JPasswordField password=new JPasswordField(8);
        String chars="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";SecureRandom random=new SecureRandom();StringBuilder pass=new StringBuilder();for(int i=0;i<8;i++)pass.append(chars.charAt(random.nextInt(chars.length())));password.setText(pass.toString());password.setEchoChar((char)0);
        JCheckBox input=new JCheckBox("Allow viewer to control this desktop",false);
        JCheckBox launchEnabled=new JCheckBox("Allow authenticated viewer to open my Minecraft Launcher once",false);
        JTextField launcherPath=new JTextField();launcherPath.setEditable(false);
        JButton chooseLauncher=new JButton("Choose installed Minecraft Launcher");
        chooseLauncher.addActionListener(e->{JFileChooser picker=new JFileChooser();if(picker.showOpenDialog(f)==JFileChooser.APPROVE_OPTION)launcherPath.setText(picker.getSelectedFile().getAbsolutePath());});
        JCheckBox ffmpegEnabled=new JCheckBox("Optional FFmpeg direct JPEG capture (Windows / X11)",false);
        JTextField ffmpegPath=new JTextField("ffmpeg");JComboBox<Integer> captureFps=new JComboBox<>(new Integer[]{30,60,90,120,144,165,240});captureFps.setSelectedItem(120);
        JButton browse=new JButton("Choose local FFmpeg executable");browse.addActionListener(e->{JFileChooser picker=new JFileChooser();if(picker.showOpenDialog(f)==JFileChooser.APPROVE_OPTION)ffmpegPath.setText(picker.getSelectedFile().getAbsolutePath());});
        PeraAudioHost.Device[] audioDevices=PeraAudioHost.devices();JComboBox<PeraAudioHost.Device> audioDevice=new JComboBox<>(audioDevices);JCheckBox audio=new JCheckBox("Share selected audio INPUT (choose system loopback)",false);audio.setEnabled(audioDevices.length>0);audioDevice.setEnabled(audioDevices.length>0);
        JLabel status=new JLabel("Not sharing");JButton start=new JButton("Start sharing selected display"),stop=new JButton("Stop sharing");stop.setEnabled(false);
        Host[] host=new Host[1];PeraAudioHost[] audioHost=new PeraAudioHost[1];JPanel panel=new JPanel(new GridLayout(0,1,5,5));panel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        panel.add(new JLabel("Run this on a separate VM/desktop or computer."));panel.add(display);panel.add(new JLabel("Loopback port:"));panel.add(port);panel.add(new JLabel("VNC password (visible locally):"));panel.add(password);panel.add(input);panel.add(launchEnabled);panel.add(launcherPath);panel.add(chooseLauncher);panel.add(ffmpegEnabled);panel.add(ffmpegPath);panel.add(browse);panel.add(new JLabel("FFmpeg capture FPS target:"));panel.add(captureFps);panel.add(audio);panel.add(audioDevice);panel.add(start);panel.add(stop);panel.add(status);
        start.addActionListener(e->{try{String p=new String(password.getPassword());if(!p.matches("[A-Za-z0-9]{1,8}"))throw new IOException("Use 1–8 letters/numbers");
            Launcher launcher=null;
            if(launchEnabled.isSelected()){
                if(!input.isSelected())throw new IOException("Launcher permission requires viewer control");
                java.nio.file.Path executable=java.nio.file.Path.of(launcherPath.getText()).toRealPath();
                String file=executable.getFileName().toString().toLowerCase(Locale.ROOT);
                if(!java.nio.file.Files.isRegularFile(executable)||!java.nio.file.Files.isExecutable(executable)||!(file.equals("minecraftlauncher.exe")||file.equals("minecraft-launcher")||file.equals("minecraft.exe")))throw new IOException("Choose a locally installed Minecraft Launcher executable");
                launcher=()->new ProcessBuilder(executable.toString()).redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            }
            if(JOptionPane.showConfirmDialog(f,"Share the ENTIRE selected display with an authenticated local viewer?"+(input.isSelected()?"\nThe viewer can control this desktop.":"\nView only.")+(launcher!=null?"\nThe viewer can open your chosen installed Minecraft Launcher once per connection.":""),"Confirm display sharing",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
            int selectedPort=Integer.parseInt(port.getText());
            if(audio.isSelected()&&(selectedPort<1||selectedPort>=65535))throw new IOException("Audio requires ports 1–65534");
            if(audio.isSelected()&&JOptionPane.showConfirmDialog(f,"Share the selected AUDIO INPUT? Use only your system-loopback device; microphone inputs may capture your room.","Confirm audio sharing",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
            host[0]=new Host(selectedPort,new RobotDesktop(devices[display.getSelectedIndex()],ffmpegEnabled.isSelected()?ffmpegPath.getText():null,(Integer)captureFps.getSelectedItem()),p.toCharArray(),input.isSelected(),true,launcher,s->SwingUtilities.invokeLater(()->status.setText(s)));
            if(audio.isSelected())try{Host video=host[0];audioHost[0]=new PeraAudioHost(video.port()+1,p.toCharArray(),PeraAudioHost.factory((PeraAudioHost.Device)audioDevice.getSelectedItem()),video::viewerAuthorized);}catch(Exception ex){host[0].close();host[0]=null;throw ex;}
            start.setEnabled(false);stop.setEnabled(true);display.setEnabled(false);port.setEnabled(false);password.setEnabled(false);input.setEnabled(false);launchEnabled.setEnabled(false);chooseLauncher.setEnabled(false);ffmpegEnabled.setEnabled(false);ffmpegPath.setEnabled(false);browse.setEnabled(false);captureFps.setEnabled(false);audio.setEnabled(false);audioDevice.setEnabled(false);
        }catch(Exception ex){status.setText(Objects.toString(ex.getMessage(),"Unable to share"));}});
        Runnable end=()->{if(audioHost[0]!=null){audioHost[0].close();audioHost[0]=null;}if(host[0]!=null){host[0].close();host[0]=null;}start.setEnabled(true);stop.setEnabled(false);display.setEnabled(true);port.setEnabled(true);password.setEnabled(true);input.setEnabled(true);launchEnabled.setEnabled(true);chooseLauncher.setEnabled(true);ffmpegEnabled.setEnabled(true);ffmpegPath.setEnabled(true);browse.setEnabled(true);captureFps.setEnabled(true);audio.setEnabled(audioDevices.length>0);audioDevice.setEnabled(audioDevices.length>0);};
        stop.addActionListener(e->end.run());f.addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosed(java.awt.event.WindowEvent e){end.run();}});
        f.add(panel);f.pack();f.setLocationByPlatform(true);f.setVisible(true);
    }
}
