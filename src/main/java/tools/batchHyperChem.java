package tools;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class batchHyperChem {
    //SemiEmpirical和MolecularMechanics的参数选择
    private enum OptimizationAlgorithm {
        POLAKRIBIERE("PolakRibiere");
        private final String algorithm;
        OptimizationAlgorithm(String algorithm) {
            this.algorithm = algorithm;
        }
        public String getAlgorithm() {
            return algorithm;
        }
    }
    private static int MolecularMechanicsMaxCycles = 0;
    private static double MolecularMechanicsConvergence = 0;
    private enum MolecularMechanicsAlgorithm {
        MMPLUS("mm+");
        private final String algorithm;
        MolecularMechanicsAlgorithm(String algorithm) {
            this.algorithm = algorithm;
        }
        public String getAlgorithm() {
            return algorithm;
        }
    }
    private static int SemiEmpiricalMaxCycles = 0;
    private static double SemiEmpiricalConvergence = 0;
    private enum SemiEmpiricalAlgorithm {
        AM1("AM1"),
        PM3("PM3");
        private final String algorithm;
        SemiEmpiricalAlgorithm(String algorithm) {
            this.algorithm = algorithm;
        }
        public String getAlgorithm() {
            return algorithm;
        }
    }
    public static void setMolecularMechanics(int MaxCycles, double Convergence) {
        MolecularMechanicsMaxCycles = MaxCycles;
        MolecularMechanicsConvergence = Convergence;
    }
    public static void setSemiEmpirical(int MaxCycles, double Convergence) {
        SemiEmpiricalMaxCycles = MaxCycles;
        SemiEmpiricalConvergence = Convergence;
    }
    public static boolean isSetValue(){
        return MolecularMechanicsMaxCycles != 0 && MolecularMechanicsConvergence != 0
                && SemiEmpiricalMaxCycles != 0 && SemiEmpiricalConvergence != 0;
    }
    //这一步仅仅只是为了获取该化合物的元素中是否包含P或S,后续操作会将其重新覆写掉
    public static void toZMT(String url,String SavePath,String fSavePath){
        //url是待处理文件夹的路径,SavePath是想要将这些转化后文件保存的路径,fSavePath是生成HCL的脚本路径
        List<Path> skcPath = new ArrayList<>();
        File[] files = new File(url).listFiles();
        if(files != null){
            for(File file : files){
                if(file.isFile()){
                    if(file.getName().toLowerCase().endsWith(".skc")){
                        skcPath.add(Paths.get(file.getAbsolutePath()));
                    }
                }
            }
        }
        if(!skcPath.isEmpty()){
            try (BufferedWriter writer = Files.newBufferedWriter(Path.of(fSavePath.concat("/toZMTScript.scr")))) {
                for(Path path : skcPath){
                    String singleFile = "file-format skc\n"+"open-file "+path.toString()+"\n"
                            +"menu-build-add-hydrogens\n" + "menu-build-model-build\n"
                            +"file-format zmt\n"+"write-file "+SavePath+"/"
                            +path.getFileName().toString().substring(0,path.getFileName().toString().length()-4)
                            +".zmt\n";
                    writer.write(singleFile);
                }
                writer.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
    public static boolean createScript(String SavePath,String skcPath,String zmtPath,String fSavePath) throws IOException {
        //SavePath是想要将这些转化后文件保存的路径,skcPath是待处理的文件路径,zmtPath是上一步生成的zmt文件的路径,fSavePath是生成HCL的脚本路径
        Map<String,SemiEmpiricalAlgorithm>skcMap = new HashMap<>();
        File[] zmtFiles = new File(zmtPath).listFiles();
        File[] skcFile = new File(skcPath).listFiles();
        if(zmtFiles == null||skcFile == null){
            return false;
        }
        int zmtNum = 0;
        int skcNum = 0;
        for (File file : zmtFiles) {
            if (file.isFile()) {
                if (file.getName().toLowerCase().endsWith(".zmt")) {
                    zmtNum++;
                }
            }
        }
        for (File file : skcFile) {
            if (file.isFile()) {
                if (file.getName().toLowerCase().endsWith(".skc")) {
                    skcNum++;
                }
            }
        }
        if(zmtNum != skcNum){
            return false;
        }
        for (File file : zmtFiles) {
            if (file.isFile()) {
                if (file.getName().toLowerCase().endsWith(".zmt")) {
                    BufferedReader br = new BufferedReader(new FileReader(file.getAbsolutePath()));
                    int i = 0;
                    boolean flag = false;
                    while (true) {
                        String line = br.readLine();
                        i++;
                        if (line == null) {
                            break;
                        }
                        if (i >= 4 && !line.isEmpty()) {
                            if ((line.charAt(0) == 'S' || line.charAt(0) == 'P') && !Character.isLetter(line.charAt(1))) {
                                flag = true;
                                break;
                            }
                        }
                    }
                    if (flag) {
                        skcMap.put(file.getName().substring(0, file.getName().length() - 4) + ".skc", SemiEmpiricalAlgorithm.PM3);
                    } else {
                        skcMap.put(file.getName().substring(0, file.getName().length() - 4) + ".skc", SemiEmpiricalAlgorithm.AM1);
                    }
                    br.close();
                }
            }
        }
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(fSavePath.concat("/batchScript.scr")))) {
            for (File file : skcFile) {
                if (file.isFile()) {
                    if (file.getName().toLowerCase().endsWith(".skc")) {
                        String singleFile = "file-format skc\n" + "open-file " + file.getAbsolutePath() + "\n"
                                + "menu-build-add-hydrogens\n" + "menu-build-model-build\n"
                                + "calculation-method molecular-mechanics\n"
                                + "molecular-mechanics-method " + MolecularMechanicsAlgorithm.MMPLUS.getAlgorithm()
                                + "\noptim-max-cycles " + MolecularMechanicsMaxCycles
                                + "\noptim-convergence " + MolecularMechanicsConvergence
                                + "\noptim-algorithm " + OptimizationAlgorithm.POLAKRIBIERE.getAlgorithm()
                                + "\ndo-optimization\n" + "calculation-method=semiempirical\n"
                                + "semi-empirical-method=" + skcMap.get(file.getName()).getAlgorithm()
                                + "\noptim-max-cycles " + SemiEmpiricalMaxCycles
                                + "\noptim-convergence " + SemiEmpiricalConvergence
                                + "\noptim-algorithm " + OptimizationAlgorithm.POLAKRIBIERE.getAlgorithm()
                                + "\ndo-optimization\n" + "file-format hin\n"
                                + "write-file " + SavePath + "/"
                                + file.getName().substring(0, file.getName().length() - 4) + ".hin\n"
                                + "file-format zmt\n" + "write-file " + SavePath + "/"
                                + file.getName().substring(0, file.getName().length() - 4) + ".zmt\n";
                        writer.write(singleFile);
                    }
                }
            }
            writer.flush();
        }
        return true;
    }
    public static int createLotScripts(String SavePath,String skcPath,String zmtPath,String fSavePath,int number) throws IOException {
        //生成多个脚本,原理同理createScript,只是针对number值进行不同的返回,
        // 如number大于最大可能的情况,按最大数量算,并最后返回false,给Application层发出警告
        // 生成的文件名为batchScript_0.scr...batchScript_X.scr
        int flag = 0;
        int num = number;
        Map<String,SemiEmpiricalAlgorithm>skcMap = new HashMap<>();
        File[] zmtFiles = new File(zmtPath).listFiles();
        File[] skcFile = new File(skcPath).listFiles();
        if(zmtFiles == null||skcFile == null){
            flag = 1;
            return flag;
        }
        int zmtNum = 0;
        int skcNum = 0;
        for (File file : zmtFiles) {
            if (file.isFile()) {
                if (file.getName().toLowerCase().endsWith(".zmt")) {
                    zmtNum++;
                }
            }
        }
        for (File file : skcFile) {
            if (file.isFile()) {
                if (file.getName().toLowerCase().endsWith(".skc")) {
                    skcNum++;
                }
            }
        }
        if(zmtNum != skcNum){
            flag = 1;
            return flag;
        }
        if(zmtFiles.length < number){
            flag = 2;
            num = zmtFiles.length;
        }
        for (File file : zmtFiles) {
            if (file.isFile()) {
                if (file.getName().toLowerCase().endsWith(".zmt")) {
                    BufferedReader br = new BufferedReader(new FileReader(file.getAbsolutePath()));
                    int i = 0;
                    boolean b = false;
                    while (true) {
                        String line = br.readLine();
                        i++;
                        if (line == null) {
                            break;
                        }
                        if (i >= 4 && !line.isEmpty()) {
                            if ((line.charAt(0) == 'S' || line.charAt(0) == 'P') && !Character.isLetter(line.charAt(1))) {
                                b = true;
                                break;
                            }
                        }
                    }
                    if (b) {
                        skcMap.put(file.getName().substring(0, file.getName().length() - 4) + ".skc", SemiEmpiricalAlgorithm.PM3);
                    } else {
                        skcMap.put(file.getName().substring(0, file.getName().length() - 4) + ".skc", SemiEmpiricalAlgorithm.AM1);
                    }
                    br.close();
                }
            }
        }
        int t = (int) Math.ceil((double) skcNum /num);
        int index = 0;
        for (int i = 0 ; i < num ; i++){
            try (BufferedWriter writer = Files.newBufferedWriter(Path.of(fSavePath+"/batchScript_"+i+".scr"))) {
                int count = 0;
                for(int j = index; j < skcFile.length; j++,index++){
                    if(count == t){
                        break;
                    }
                    File file = skcFile[j];
                    if (file.isFile()) {
                        if (file.getName().toLowerCase().endsWith(".skc")) {
                            count++;
                            String singleFile = "file-format skc\n" + "open-file " + file.getAbsolutePath() + "\n"
                                    + "menu-build-add-hydrogens\n" + "menu-build-model-build\n"
                                    + "calculation-method molecular-mechanics\n"
                                    + "molecular-mechanics-method " + MolecularMechanicsAlgorithm.MMPLUS.getAlgorithm()
                                    + "\noptim-max-cycles " + MolecularMechanicsMaxCycles
                                    + "\noptim-convergence " + MolecularMechanicsConvergence
                                    + "\noptim-algorithm " + OptimizationAlgorithm.POLAKRIBIERE.getAlgorithm()
                                    + "\ndo-optimization\n" + "calculation-method=semiempirical\n"
                                    + "semi-empirical-method=" + skcMap.get(file.getName()).getAlgorithm()
                                    + "\noptim-max-cycles " + SemiEmpiricalMaxCycles
                                    + "\noptim-convergence " + SemiEmpiricalConvergence
                                    + "\noptim-algorithm " + OptimizationAlgorithm.POLAKRIBIERE.getAlgorithm()
                                    + "\ndo-optimization\n" + "file-format hin\n"
                                    + "write-file " + SavePath + "/"
                                    + file.getName().substring(0, file.getName().length() - 4) + ".hin\n"
                                    + "file-format zmt\n" + "write-file " + SavePath + "/"
                                    + file.getName().substring(0, file.getName().length() - 4) + ".zmt\n";
                            writer.write(singleFile);
                        }
                    }
                }
                writer.flush();
            }
        }

        return flag;
    }
}