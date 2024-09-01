package tools;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import data.compound;
import data.descriptor;

import java.io.*;
import java.util.*;

public class dataProcess {
    public static void toCSV(String dataPath,String csvPath) throws IOException {
        List<compound> Compoundlist = new ArrayList<>();
        List<descriptor> Descriptorlist = new ArrayList<>();
        Map<String,Integer> Descriptors = new HashMap<>();
        File dataFile = new File(dataPath);
        BufferedReader br = new BufferedReader(new FileReader(dataFile));
        String line;

        while((line = br.readLine())!= null){
            String[] split = line.split("\"");
            compound tmp = new compound(split[1]);
            int count = Integer.parseInt(split[2].trim());
            for(int i = 0; i < count; i++){
                line = br.readLine();
                String[] sp = line.split(";");
                tmp.addDescriptor(sp[1],Double.parseDouble(sp[0]));
                if(!Descriptors.containsKey(sp[1])){
                    Descriptors.put(sp[1],1);
                }
                else{
                    Descriptors.put(sp[1],Descriptors.get(sp[1])+1);
                }
            }
            Compoundlist.add(tmp);
        }
        br.close();
        int size = Compoundlist.size();
        Descriptors.values().removeIf(value -> value!=size);
        CSVWriter writer = new CSVWriter(new FileWriter(csvPath));
        List<String>Headline = new ArrayList<>();
        Headline.add("");
        Headline.addAll(Descriptors.keySet());
        writer.writeNext(Headline.toArray(new String[0]));
        List<String[]> data = new ArrayList<>();
        for(compound compound:Compoundlist){
            List<String> tmp = new ArrayList<>();
            tmp.add(compound.getName());
            for(int i = 0; i < Descriptors.keySet().size(); i++){
                String descriptor = Descriptors.keySet().toArray()[i].toString();
                tmp.add(compound.get(descriptor));
            }
            data.add(tmp.toArray(new String[0]));
        }
        writer.writeAll(data);
        writer.flush();
        writer.close();

        CSVReader reader = new CSVReader(new FileReader(csvPath));
        String[] HeadLine;
        try {
            HeadLine = reader.readNext();
            for(int i = 1; i<HeadLine.length; i++){
                if(HeadLine[i].isEmpty() ||HeadLine[i]==null){
                    continue;
                }
                Descriptorlist.add(new descriptor(HeadLine[i]));
            }
            String[] nextLine;
            while(true){
                nextLine = reader.readNext();
                if(nextLine==null){
                    break;
                }
                for(int i = 1; i<nextLine.length; i++){
                    Descriptorlist.get(i-1).addCompound(nextLine[0], Double.valueOf(nextLine[i]));
                }
            }
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }
    }
    public static void main(String[] args) throws IOException {
        toCSV("E:\\RES.TXT","E:\\data.csv");
    }
}
