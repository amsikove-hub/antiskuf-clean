package com.antiskuf.app;

import java.io.*;
import java.util.*;
import java.util.zip.*;

final class MediaCopy {
    static String extract(InputStream stream, File stage) throws IOException {
        Set<String> exercises = new HashSet<>();
        int photos=0, files=0, entries=0;
        long remaining=512L*1024*1024;
        byte[] buffer=new byte[32768];
        try (ZipInputStream zip=new ZipInputStream(new BufferedInputStream(stream))) {
            for (ZipEntry e; (e=zip.getNextEntry())!=null;) {
                if (++entries>30000) throw new IOException();
                String path=e.getName().replaceFirst("^assets/","");
                boolean keep=path.matches("(personal|frames|smooth|approved_motion|photo_motion|verified_motion|original_smooth|motion|timing|food)/([a-zA-Z0-9_-]+/)?[a-zA-Z0-9_-]+[.](jpg|jpeg|png|webp|gif|txt)");
                File file=new File(stage,path);
                if(keep && (++files>5000 || file.exists() || (!file.getParentFile().isDirectory() && !file.getParentFile().mkdirs()))) throw new IOException();
                long length=0;
                try(OutputStream out=keep?new BufferedOutputStream(new FileOutputStream(file)):null){
                    for(int n;(n=zip.read(buffer))!=-1;){
                        remaining-=n;
                        length+=n;
                        if(remaining<0 || (keep && length>24*1024*1024))throw new IOException();
                        if(keep)out.write(buffer,0,n);
                    }
                }
                if(!keep)continue;
                if(length==0) throw new IOException();
                if(path.startsWith("personal/")&&!path.endsWith(".txt"))photos++;
                if(path.matches("(frames|smooth|approved_motion|photo_motion|verified_motion|original_smooth)/[^/]+/0.jpg"))exercises.add(path.split("/")[1]);
                if(path.matches("motion/[^/]+[.]gif"))exercises.add(path.substring(7,path.length()-4));
            }
        }
        if(photos==0 && exercises.isEmpty())throw new IOException();
        return "Личных изображений: "+photos+" • упражнений с анимацией: "+exercises.size();
    }
}
