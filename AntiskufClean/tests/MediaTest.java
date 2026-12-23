package com.antiskuf.app;
import java.io.*;
import java.util.zip.*;
import java.nio.file.Files;
public class MediaTest {
 public static void main(String[] args)throws Exception{
  ByteArrayOutputStream data=new ByteArrayOutputStream();
  try(ZipOutputStream zip=new ZipOutputStream(data)){
   for(int i=-2;i<32;i++){
    String path=i==-2?"assets/personal/approved_hero.jpg":i==-1?"assets/personal/../escape.jpg":"assets/frames/id"+i+"/0.jpg";
    zip.putNextEntry(new ZipEntry(path));zip.write(42);zip.closeEntry();
   }
  }
  File root=Files.createTempDirectory("media").toFile();
  String report=MediaCopy.extract(new ByteArrayInputStream(data.toByteArray()),root);
  if(!report.endsWith("32")||new File(root,"escape.jpg").exists()||!new File(root,"personal/approved_hero.jpg").exists())throw new AssertionError(report);
  System.out.println(report);
 }
}
