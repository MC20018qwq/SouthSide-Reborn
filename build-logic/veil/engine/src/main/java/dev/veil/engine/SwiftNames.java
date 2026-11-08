package dev.veil.engine;

import java.util.*;

/** Rename generated identifiers without touching Swift literals or JNI export strings. */
final class SwiftNames {
    static String scramble(String source,long seed) {
        Random random=new Random(seed^0x56ab73a819L);Map<String,String> names=new HashMap<>();Set<String> used=new HashSet<>();
        List<String> identifiers=new ArrayList<>(List.of("k","raise","pending","field","unhex","u32","textUnits","nativeText","stringsMetadata","stringsPayload","vmPayload","vm","text0","dispatch","JNI"));
        identifiers.addAll(List.of("chachaBlock","quarter","rotate","decipher","keyShareA","keyShareB","stringKey","vmSecrets"));
        identifiers.addAll(List.of("programPayload","programBytes","program0","programDirectory","programMetadata"));
        identifiers.addAll(JniAbi.EXPECTED.keySet());
        for(String identifier:identifiers){String name;do{name="v"+Long.toUnsignedString(random.nextLong(),36);}while(!used.add(name));names.put(identifier,name);}
        StringBuilder out=new StringBuilder(source.length());
        // The encrypted payload can be megabytes long: scan iteratively, never with a recursive regex.
        for(int at=0;at<source.length();) {
            int start=at;char c=source.charAt(at++);
            if(c=='"') {
                while(at<source.length()){char next=source.charAt(at++);if(next=='\\'&&at<source.length())at++;else if(next=='"')break;}
            } else if(c=='/'&&at<source.length()&&source.charAt(at)=='/') {
                while(at<source.length()&&source.charAt(at)!='\n'&&source.charAt(at)!='\r')at++;
            } else if(c=='/'&&at<source.length()&&source.charAt(at)=='*') {
                at++;int depth=1;
                while(at<source.length()&&depth>0) {
                    if(at+1<source.length()&&source.startsWith("/*",at)){depth++;at+=2;}
                    else if(at+1<source.length()&&source.startsWith("*/",at)){depth--;at+=2;}
                    else at++;
                }
            } else if(Character.isLetter(c)||c=='_') {
                while(at<source.length()&&(Character.isLetterOrDigit(source.charAt(at))||source.charAt(at)=='_'))at++;
                String word=source.substring(start,at);out.append(names.getOrDefault(word,word));continue;
            }
            out.append(source,start,at);
        }
        return out.toString();
    }
}
