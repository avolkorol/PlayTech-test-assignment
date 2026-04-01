
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;


public class Main {
    public static void main(String[] args) throws IOException {
        String category = "Sports";
        System.out.println(category);
        int credits = 10000000;
        if (args.length > 0) {
            credits = (int)(Integer.parseInt(args[0]));
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        Map<String, String> values = new HashMap<String, String>();
        while (credits > 0){
            values = getInput(reader);
            if (values == null) break;
            
            
        }
    }

    private static HashMap<String, String> getInput(BufferedReader reader) throws IOException{
            String inp = reader.readLine();
            if (inp == null) {
                return null;
            }
            if (inp.substring(0, 1).equals("S")){
                String[] summary = inp.substring(2).split(" ");
                handleSummary((int)Integer.parseInt(summary[0]), (int)Integer.parseInt(summary[1]));
            }
            HashMap<String, String> values = new HashMap<String, String>();
            System.err.println(inp);
            String[] pairs = inp.split(",");
            for(String p : pairs) {
                String[] f = p.split("=");
                System.err.println(p);
                values.put(f[0], f[1]);
            }
            return values;
    }

    private static void handleSummary(int points, int credits){ // Figure out how coeficients will be adjusted. Maybe a hashmap that would 
        return;
    }

    private static void calculateBid(HashMap<String, String> values){
        return;
    }


}