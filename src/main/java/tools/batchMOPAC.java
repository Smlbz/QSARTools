package tools;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class batchMOPAC {
    private static String program = "";//MOPAC存储路径
    public static void setURL(String url){
        if(url!=null && !url.isEmpty()){
            program = url;
        }
    }
    private static void process(String url) throws IOException {
        if(program == null || program.isEmpty()) {
            return;
        }
        //启动MOPAC并输入给定的url,即文件路径
        ProcessBuilder processBuilder = new ProcessBuilder(program,url);
        processBuilder.inheritIO();
        Process process = processBuilder.start();
        process.isAlive();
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
    public static void batchProcess(String url) {
        //先查找当前路径下的.zmt文件的路径存入paths中.然后遍历paths,先添加关键词,然后单个单个处理
        List<String> paths = find(url);
        if(paths.isEmpty()){
            return;
        }
        Thread thread = new Thread(()->{
            for(String path : paths){
                try {
                    addKeyWords.add(path);
                    process(path);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
