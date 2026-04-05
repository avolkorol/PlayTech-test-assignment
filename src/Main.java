
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;

public class Main {
    static Integer pointsTotal = 0;
    static Integer betsWon;
    static Integer credits;
    static String category;

    //Testing bs
    static Integer videosCount = 0;
    static Integer viewsSum = 0;    
    static Integer commentsSum = 0;
    static float vcCoefSum = 0.0f;

    public static void main(String[] args) throws Throwable {
        category = "Sports";
        System.out.println(category);
        credits = 10000000;
        if (args.length > 0) {
            credits = (int)(Integer.parseInt(args[0]));
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        HashMap<String, String> values = new HashMap<String, String>();
        while (credits > 0){
            values = getInput(reader);
            if (values == null) continue;
            Integer[] bid = calculateBid(values);
            getInput(reader);
        }
        System.err.println("Finished");
        System.err.println(String.format("Videos won: %d; Points recieved: %d", videosCount, pointsTotal));
    }

    private static HashMap<String, String> getInput(BufferedReader reader) throws Throwable{
            String inp = reader.readLine();
            if (inp == null) {
                return null;
            }
            if (inp.substring(0, 1).equals("S")){
                String[] summary = inp.substring(2).split(" ");
                handleSummary((int)Integer.parseInt(summary[0]), (int)Integer.parseInt(summary[1]));
                return null;
            }
            if (inp.substring(0, 1).equals("W")){
                String cost = inp.substring(2);
                credits -= (int)Integer.parseInt(cost);
                videosCount += 1;
                return null;
            }
            if (inp.substring(0, 1).equals("L")){
                return null;
            }
            HashMap<String, String> values = new HashMap<String, String>();
            String[] pairs = inp.split(",");
            for(String p : pairs) {
                String[] f = p.split("=");
                values.put(f[0], f[1]);
            }
            return values;
    }

    private static void handleSummary(int points, int credits){ // Figure out how coeficients will be adjusted. Maybe a hashmap that would 
        pointsTotal += points;
        System.err.println(String.format("%d; %d", points, credits));
        return;
    }

    private static Integer[] calculateBid(HashMap<String, String> values){
        Integer[] res = new Integer[2];
        res[0] = 0;
        res[1] = 1;
        if (values.get("viewer.age").equals("25-34")) res[1] = 2;
        System.out.println(String.format("%d %d", res[0], res[1]));
        return res;
    }
}