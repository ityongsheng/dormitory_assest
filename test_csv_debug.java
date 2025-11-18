import java.util.*;
import java.io.*;

public class test_csv_debug {
    public static void main(String[] args) {
        String line = "张三,2024001,110101199001011234,22大数据1班";
        String[] fields = parseCsvLine(line);
        
        System.out.println("Fields count: " + fields.length);
        for (int i = 0; i < fields.length; i++) {
            System.out.println("Field " + i + ": '" + fields[i] + "'");
        }
    }
    
    private static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        fields.add(currentField.toString());
        return fields.toArray(new String[0]);
    }
}
