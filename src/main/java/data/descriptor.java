package data;

import java.util.HashMap;
import java.util.Map;

public class descriptor {
    private final String name;
    private Map<String,Double> Compounds;
    private double total;
    public descriptor(String name){
        this.name = name;
    }
    public void addCompound(String name,Double value){
        if(Compounds == null){
            Compounds = new HashMap<>();
            total = value;
        }
        Compounds.put(name,value);
        total = total + value;
    }
    public Double getAverage(){
        if(Compounds == null){
            return null;
        }
        return total/Compounds.size();
    }
    public Double getValue(String compound) {
        if (Compounds == null) {
            return null;
        }
        return Compounds.get(compound);
    }
    public String getName() {
        return name;
    }
}
