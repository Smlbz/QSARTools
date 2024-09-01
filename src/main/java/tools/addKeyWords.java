package tools;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class addKeyWords {
    private static String keywords = null;
    static private void hasPorS(boolean flag) {
        //判断是否存在P或S元素
        if(flag){
            keywords = "PM3 VECTORS BONDS PIPOLAR PRECISE ENPART NOMM";
        }
        else{
            keywords = "AM1 VECTORS BONDS PIPOLAR PRECISE ENPART NOMM";
        }
    }
    static public boolean add(String url) throws IOException {
        if(url == null){
            return false;
        }
        //先将源文件拷贝到all中
        BufferedReader br = new BufferedReader(new FileReader(url));
        int i = 0;
        boolean flag = false;
        String all = null;
        while(true){
            String line = br.readLine();
            i++;
            if(line == null){
                break;
            }
            //第一行如果不为空,可能之前已经添加了关键词,做去重判断
            if(i==1&&!line.isEmpty()){
                line = "";
            }
            //从第四行开始,对于每行第一个元素判断是否为P或S元素
            if(i>=4&&!flag&&!line.isEmpty()){
                if((line.charAt(0)=='S'||line.charAt(0)=='P')&&!Character.isLetter(line.charAt(1))){
                    flag = true;
                }
            }
            line = line.concat(System.lineSeparator());
            if (all != null) {
                all = all.concat(line);
            }
            else{
                all = line;
            }
        }
        br.close();
        hasPorS(flag);
        //拼接关键词后重新写入
        if (all != null) {
            keywords = keywords.concat(all);
        }
        FileWriter fw = new FileWriter(url,false);
        fw.write(keywords);
        fw.flush();
        fw.close();
        return true;
    }
}
