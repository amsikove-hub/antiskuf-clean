package com.antiskuf.app;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
public final class MotionTest {
    public static void main(String[] args) throws Exception {
        String catalog=Files.readString(Path.of(args[0]));
        Matcher m=Pattern.compile(" item\\(\"([^\"]+)").matcher(catalog);
        Set<String> ids=new HashSet<>();
        CoachMesh.Shape[] meshes=CoachMesh.build();
        for(CoachMesh.Shape mesh:meshes){
            for(float f:mesh.data)if(!Float.isFinite(f))throw new AssertionError("mesh");
            for(short ix:mesh.indices)if(ix<0||ix>=mesh.data.length/6)throw new AssertionError("index");
        }
        while(m.find()){
            String id=m.group(1);
            if(!ids.add(id))throw new AssertionError(id);
            CoachScene scene=new CoachScene(id);
            Set<Integer> poses=new HashSet<>();
            for(int i=0;i<120;i++){
                scene.pose(i/120.0);scene.project(1.16,.5);
                if(scene.overreach>.004)throw new AssertionError(id+" overreach "+scene.overreach);
                for(int j=0;j<scene.count*16;j++)if(!Float.isFinite(scene.matrices[j]))throw new AssertionError(id);
                for(float f:scene.camera)if(!Float.isFinite(f))throw new AssertionError(id);
                poses.add(Arrays.hashCode(scene.matrices));
            }
            if(poses.size()<16)throw new AssertionError(id+" static");
            scene.pose(0);int start=Arrays.hashCode(scene.matrices);scene.pose(1);
            if(Arrays.hashCode(scene.matrices)!=start)throw new AssertionError(id+" loop");
        }
        if(ids.size()<78)throw new AssertionError("catalog");
        System.out.println("PASS: "+ids.size()+" 3D entries, 120 samples each");
    }
}
