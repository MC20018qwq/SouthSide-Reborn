package dev.southside.bridge;

import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.COM.COMUtils;
import com.sun.jna.platform.win32.COM.WbemcliUtil.WmiQuery;
import com.sun.jna.platform.win32.COM.WbemcliUtil.WmiResult;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.*;
import static dev.southside.wire.Wire.hash;

/** Hardware data is read through JNA, without shells, registry credentials or DPAPI. */
public final class HardwareId {
    private HardwareId() {}
    private enum Board { MANUFACTURER, PRODUCT, SERIALNUMBER }
    private enum Cpu { PROCESSORID, NAME }
    private enum SystemId { UUID }
    private enum Disk { INDEX, SERIALNUMBER }
    public static String collect()throws Exception {
        var result=new CompletableFuture<String>();
        Thread reader=new Thread(()->{try{result.complete(read());}catch(Throwable e){result.completeExceptionally(e);}},"southside-hardware");
        reader.setDaemon(true);reader.start();
        try{return result.get(6,TimeUnit.SECONDS);}
        catch(Exception e){throw new Link.Failure("HWID_UNAVAILABLE");}
    }
    private static String read()throws Exception {
        if(!System.getProperty("os.name","").toLowerCase(Locale.ROOT).contains("win"))throw new Link.Failure("HWID_UNAVAILABLE");
        var initialized=Ole32.INSTANCE.CoInitializeEx(null,Ole32.COINIT_MULTITHREADED);
        COMUtils.checkRC(initialized);
        try {
            Map<String,String> parts=new TreeMap<>();
            var board=new WmiQuery<>("Win32_BaseBoard",Board.class).execute(1000);
            if(board.getResultCount()>0) {
                parts.put("board.serial",value(board,Board.SERIALNUMBER,0));
                parts.put("board.vendor",value(board,Board.MANUFACTURER,0));
                parts.put("board.model",value(board,Board.PRODUCT,0));
            }
            var cpu=new WmiQuery<>("Win32_Processor",Cpu.class).execute(1000);
            List<String> processors=new ArrayList<>();
            for(int i=0;i<cpu.getResultCount();i++)processors.add(value(cpu,Cpu.PROCESSORID,i)+"/"+value(cpu,Cpu.NAME,i));
            Collections.sort(processors);parts.put("cpu",String.join(";",processors));
            var system=new WmiQuery<>("Win32_ComputerSystemProduct",SystemId.class).execute(1000);
            if(system.getResultCount()>0)parts.put("system.uuid",value(system,SystemId.UUID,0));
            var disks=new WmiQuery<>("Win32_DiskDrive WHERE InterfaceType <> 'USB'",Disk.class).execute(1000);
            long index=Long.MAX_VALUE;String serial="";
            for(int i=0;i<disks.getResultCount();i++) {
                Object raw=disks.getValue(Disk.INDEX,i);long next=raw instanceof Number n?n.longValue():Long.parseLong(String.valueOf(raw));
                if(next<index){index=next;serial=value(disks,Disk.SERIALNUMBER,i);}
            }
            parts.put("disk.serial",serial);return combine(parts);
        }finally{Ole32.INSTANCE.CoUninitialize();}
    }
    private static <T extends Enum<T>> String value(WmiResult<T> rows,T property,int row){
        Object value=rows.getValue(property,row);return value==null?"":String.valueOf(value);
    }
    static String normalize(String value){
        String s=Normalizer.normalize(value==null?"":value,Normalizer.Form.NFKC).strip().toLowerCase(Locale.ROOT).replaceAll("\\s+"," ");
        if(s.length()<4||Set.of("unknown","none","default string","to be filled by o.e.m.","system serial number").contains(s)||s.matches("[0f\\- ]+"))return "";
        return s;
    }
    static String combine(Map<String,String> input){
        Map<String,String> parts=new TreeMap<>();
        for(String field:List.of("board.serial","board.vendor","board.model","cpu","system.uuid","disk.serial"))parts.put(field,normalize(input.get(field)));
        long unique=List.of("board.serial","system.uuid","disk.serial").stream().filter(k->!parts.get(k).isEmpty()).count();
        if(parts.get("cpu").isEmpty()||unique<2)throw new Link.Failure("HWID_UNAVAILABLE");
        StringBuilder canonical=new StringBuilder("southside/hwid/v2/3a7bc19e\n");
        parts.forEach((key,value)->canonical.append(key).append(':').append(hash("southside/hwid/component/"+key+"/"+value)).append('\n'));
        return hash(canonical.toString());
    }
}
