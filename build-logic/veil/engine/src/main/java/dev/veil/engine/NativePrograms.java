package dev.veil.engine;

import java.io.*;
import java.nio.*;
import java.util.*;

/** Independent binary VM pages. Program bytes never enter the text decoder or its String cache. */
final class NativePrograms {
    static final int PAGE_RECORDS=32;
    private final Map<Integer,List<byte[]>> programs=new LinkedHashMap<>();
    private final Random random;
    NativePrograms(Random random){this.random=random;}
    int add(byte[] metadata,int[][] records){
        int token;do{token=random.nextInt();}while(programs.containsKey(token));
        List<byte[]> pages=new ArrayList<>();pages.add(metadata);
        for(int i=0;i<records.length;i+=PAGE_RECORDS){
            ByteBuffer page=ByteBuffer.allocate(Math.min(PAGE_RECORDS,records.length-i)*32);
            for(int r=i;r<Math.min(records.length,i+PAGE_RECORDS);r++)for(int word:records[r])page.putInt(word);
            pages.add(page.array());
        }
        programs.put(token,pages);return token;
    }
    int size(){return programs.size();}
    String swift(String export){
        ByteArrayOutputStream payload=new ByteArrayOutputStream(),metadata=new ByteArrayOutputStream();ByteBuffer directory=ByteBuffer.allocate(programs.size()*12).order(ByteOrder.LITTLE_ENDIAN);int entry=0;
        for(var program:new TreeMap<>(programs).entrySet()){
            directory.putInt(program.getKey()).putInt(entry).putInt(program.getValue().size());
            for(byte[] bytes:program.getValue()){
                byte[] key=NativeCipher.random(32),nonce=NativeCipher.random(12);int offset=payload.size();payload.writeBytes(NativeCipher.encrypt(bytes,key,nonce));
                metadata.writeBytes(ByteBuffer.allocate(52).order(ByteOrder.LITTLE_ENDIAN).putInt(offset).putInt(bytes.length).put(key).put(nonce).array());entry++;
            }
        }
        return "private let programPayload=unhex(\""+HexFormat.of().formatHex(payload.toByteArray())+"\")\n"
            +"private let programDirectory=unhex(\""+HexFormat.of().formatHex(directory.array())+"\")\n"
            +"private let programMetadata=unhex(\""+HexFormat.of().formatHex(metadata.toByteArray())+"\")\n"+"""
            private func programBytes(_ token:Int32,_ page:Int32)->[UInt8]? {
                if page < -1 {return nil}
                var low=0;var high=programDirectory.count/12
                while low<high {let mid=(low+high)/2;let candidate=Int32(bitPattern:u32(programDirectory,mid*12));if candidate<token {low=mid+1}else {high=mid}}
                if low>=programDirectory.count/12 || Int32(bitPattern:u32(programDirectory,low*12)) != token {return nil}
                let index=Int(page)+1;let count=Int(u32(programDirectory,low*12+8));if index>=count {return nil}
                let at=(Int(u32(programDirectory,low*12+4))+index)*52
                return decipher(programPayload,Int(u32(programMetadata,at)),Int(u32(programMetadata,at+4)),Array(programMetadata[(at+8)..<(at+40)]),Array(programMetadata[(at+40)..<(at+52)]))
            }
            """
            +"@_cdecl(\""+export+"\")\n"+"""
            public func program0(_ env:UnsafeMutableRawPointer?,_ cls:UnsafeMutableRawPointer?,_ token:Int32,_ page:Int32)->UnsafeMutableRawPointer? {
                guard let env=env,let bytes=programBytes(token,page) else {if let env=env {raise(env,"java/lang/IllegalArgumentException","Unknown program page")};return nil}
                let table=env.load(as:UnsafePointer<UnsafeRawPointer?>.self)
                typealias NewArray = @convention(c) (UnsafeMutableRawPointer?,Int32)->UnsafeMutableRawPointer?
                typealias SetRegion = @convention(c) (UnsafeMutableRawPointer?,UnsafeMutableRawPointer?,Int32,Int32,UnsafePointer<UInt8>?)->Void
                let create=unsafeBitCast(table[JNI.NewByteArray]!,to:NewArray.self)
                let fill=unsafeBitCast(table[JNI.SetByteArrayRegion]!,to:SetRegion.self)
                guard let result=create(env,Int32(bytes.count)) else {return nil}
                bytes.withUnsafeBufferPointer {fill(env,result,0,Int32(bytes.count),$0.baseAddress)}
                return result
            }
            """;
    }
}
