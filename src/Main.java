//TODO: handle summary and live bets adjusting.
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class Main {
    static Integer pointsTotal = 0;
    static Integer credits;
    static String category;
    static boolean ourCategory = false;
    static float valueCredits_ratio = 8f; //Target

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
        }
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
                return null;
            }
            if (inp.substring(0, 1).equals("L")){
                return null;
            }
            HashMap<String, String> values = new HashMap<>();
            String[] pairs = inp.split(",");
            for(String p : pairs) {
                String[] f = p.split("=");
                values.put(f[0], f[1]);
            }
            ourCategory = false; // This way ourCategory will keep its value untill new listing is handled.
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
        Float points = 8f;
        
        // video.viewCount
        Integer val = (int)(Integer.parseInt(values.get("video.viewCount")));
        if (val < 10000) points += 0.25f;
        else if (val < 100000) points += 1.04f;
        else if (val < 500000) points += 4.83f;
        else if (val < 2000000) points += 6.06f;
        else if (val < 8000000) points += -0.39f;
        else if (val < 25000000) points += 4.44f;
        else if (val < 97000000) points += -3.04f;
        
        //video.category
        if (values.get("video.category").equals(category)) {
            points += 15.58f;
            ourCategory = true;
        }
        else points += -1.93f;

        //video.commentCount
        Float val2 = (float)(val) / (float)(Integer.parseInt(values.get("video.commentCount")));
        if (val2 < 0.01f) points += -2.15f;
        else if (val2 < 0.02f) points += -1.06f;
        else if (val2 < 0.025f) points += 1.5f;
        else if (val2 < 0.03f) points += 4.22f;
        else if (val2 < 0.035f) points += 7.80f;
        else if (val2 < 0.04f) points += 11.36f;
        else if (val2 < 0.045f) points += 15.17f;
        else if (val2 < 0.05f) points += 18.98f;

        //viewer.subscribed
        if (values.get("viewer.subscribed").equals("Y")) points += 2.42f;
        else points += -0.15f;

        //viewer.age
        Map<String, Float> agePoints = Map.of(
            "13-17", 0.38f, "18-24", 0.32f, "25-34", 0.40f,
            "35-44", -0.60f, "45-54", -0.40f, "55+", -0.86f
        );
        points += agePoints.getOrDefault(values.get("viewer.age"), 0f);

        //viewer.gender
        if (values.get("viewer.gender").equals("F")) points += 0.56f;
        else points += -0.55f;

        //viewer.interests
        String[] val3 = values.get("viewer.interests").split(";");
        points += -0.36f; // Assume our category not in viewer.interests
        for (int i=0; i<val3.length; i++){
          if (val3[i].equals(category)){
            points +=  + 0.36f; // Reverse action 3 lines above
            switch (i){
                case 0:
                    points += 2.13f;
                    break;
                case 1:
                    points += 1.31f;
                    break;
                case 2:
                    points += 1.19f;
                    break;
            }
          }  
        }

        //Calculate our bid. For now assume res[0] to be 0. Overspending is not worth the chance of a tied bet. 
        res[1] = (int)Math.ceil( points / valueCredits_ratio );
        return res;
    }
}