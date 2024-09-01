package Tools;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class batchMOPAC {
    private static final String program = "MOPAC.EXE";//MOPAC存储路径
    private static boolean process(String url) throws IOException {
        //启动MOPAC并输入给定的url,即文件路径
        ProcessBuilder processBuilder = new ProcessBuilder(program,url);
        processBuilder.inheritIO();
        Process process = processBuilder.start();
        return process.isAlive();
    }
    private static List<String> find(String url){
        //查找当前url路径下所有的.zmt文件,并将其路径添加到zmtFiles中
        List<String> zmtFiles = new ArrayList<>();
        File directory = new File(url);
        File[] files = directory.listFiles((_, name) -> name.toLowerCase().endsWith(".zmt"));

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    zmtFiles.add(file.getAbsolutePath());
                }
            }
        }
        return zmtFiles;
    }
    public static boolean batchProcess(String url) throws IOException {
        //先查找当前路径下的.zmt文件的路径存入paths中.然后遍历paths,先添加关键词,然后单个单个处理
        List<String> paths = find(url);
        if(paths.isEmpty()){
            return false;
        }
        for(String path : paths){
            addKeyWords.add(path);
            process(path);
        }
        return true;
    }

}
