package data;

import java.util.HashMap;
import java.util.Map;

public class compound {
    private final String name;
    private Map<String,Double> Descriptors;
    public compound(String name) {
        this.name = name;
    }
    public void addDescriptor(String descriptor,Double value) {
        if (Descriptors == null) {
            Descriptors = new HashMap<>();
        }
        Descriptors.put(descriptor, value);
    }
    public Double getValue(String descriptor) {
        if (Descriptors == null) {
            return null;
        }
        return Descriptors.get(descriptor);
    }
    public String get(String descriptor){
        if (Descriptors == null) {
            return null;
        }
        return Descriptors.get(descriptor).toString();
    }
    public String getName() {
        return name;
    }
}
