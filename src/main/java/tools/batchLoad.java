package Tools;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class batchLoad {
    private static String stPath = "C:/";
    public static void changePath(String url){
        stPath = url;
    }
    public static boolean batchProcess(String url) throws IOException {
        Map<String,Double> map = new HashMap<>();//建立Map表,读入预先准备好的Load.txt文件,建立对应关系
        File loadFile = new File(url);
        BufferedReader br = new BufferedReader(new FileReader(loadFile));
        String line;
        while((line = br.readLine())!= null){
            String[] split = line.split(" ");
            if(split.length == 2){
                map.put(split[0],Double.parseDouble(split[1]));
            }
        }
        br.close();
        //读取.hin和.mno的文件名,重写Load.txt
        File currentDir = new File(loadFile.getParent());
        File[] files = currentDir.listFiles();
        FileWriter fw = new FileWriter(loadFile,false);
        line = "";
        if(files != null){
            for(File file : files){
                if(file.isFile()){
                    if(file.getName().toLowerCase().endsWith(".hin")){
                        line = line.concat(stPath+"/"+file.getName()+" ");
                    }
                    if(file.getName().toLowerCase().endsWith(".mno")){
                        line = line.concat(stPath+"/"+file.getName()+" ");
                        String name = file.getName().substring(0,file.getName().length()-4);
                        line = line.concat(map.get(name)+"\r"+"\n");
                        fw.write(line);
                        fw.flush();
                        line = "";
                    }
                }
            }
        }
        return true;
    }
}
