import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class Main {
    static Integer pointsTotal = 0;
    static Integer winsTotal = 0;
    static Integer winsBeforeSummary = 0;
    static Integer credits = 10000000;
    static String category = "Sports";
    static float value_creditsRatio = 6f; //Starting point TODO
    static Integer lastBid;
    static float lastAdj;

    //quick access to what matters most. Loses not in my category barely matter since others value them much more
    static boolean ourCategory = false;

    // Initially this was a HashMap of Hashmaps, but this was the only way to standardize it somehow
    static HashMap<String, float[]> coefs = new HashMap<>(Map.of(
        "video.viewCount", new float[] {3.29f,4.08f,7.87f,9.10f,2.65f,7.48f,0.03f},
        "video.category", new float[] {17.51f},
        "video.commentCount", new float[] {0.55f, 1.09f, 3.73f, 6.37f, 9.94f, 13.52f, 17.33f, 21.14f}, //Starts with 0.015, step 0.005
        "viewer.subscribed", new float[] {2.57f},
        "viewer.age", new float[]{1.24f, 1.17f, 1.26f, 0.25f, 0.45f},
        "viewer.gender", new float[] {1.11f},
        "viewer.interests", new float[] {2.49f, 1.67f, 1.55f}
    ));

    //This keeps how many of which attributes we meet until we get a summary. Will adjust coefs based on this  
    static HashMap<String, int[]> zeroedAttributes = new HashMap<>(Map.of(
        "video.viewCount", new int[] {0, 0, 0, 0, 0, 0, 0},
        "video.category", new int[] {0},
        "video.commentCount", new int[] {0, 0, 0, 0, 0, 0, 0, 0}, //Starts with 0.015, step 0.005
        "viewer.subscribed", new int[] {0},
        "viewer.age", new int[] {0, 0, 0, 0, 0},
        "viewer.gender", new int[]{0},
        "viewer.interests", new int[] {0, 0, 0}
    ));
    static HashMap <String, int[]> attributes = zeroedAttributes;
    // I will save the attributes' state to save time and apply it if I win the bid
    static HashMap <String, int[]> futureAttributes = zeroedAttributes;

    public static void main(String[] args) throws Throwable {
        System.out.println(category);
        if (args.length > 0) {
            credits = (int)(Integer.parseInt(args[0]));
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        HashMap<String, String> values;
        while (credits > 0){
            values = getInput(reader);
            if (values == null) continue;
            Integer[] bid = calculateBid(values);
            System.out.printf("%d %d\n", bid[0], bid[1]);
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
                Integer cost = (int)Integer.parseInt(inp.substring(2));
                credits -= cost;
                attributes = futureAttributes;
                winsBeforeSummary += 1;
                System.err.printf("Spent: %d\n", cost);
                adjustGreedy(cost);
                return null;
            }
            if (inp.substring(0, 1).equals("L")){
                if (ourCategory) System.err.println("Our category");
                adjustGreedy();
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

    //There has to be a better way to do this. That said I have no idea what it is and hope that amount of data will be big enough for this to work.
    private static void handleSummary(int points, int creditsSpent){
        if (winsBeforeSummary == 0 && creditsSpent == 0) {
            return;
        }
        if (pointsTotal == 0 && winsTotal == 0) {
            pointsTotal = points;
            winsTotal = winsBeforeSummary;
            winsBeforeSummary = 0;
            attributes = zeroedAttributes;
            futureAttributes = zeroedAttributes;
            return;
        }

        float diff = ((float)(points) / (float)(winsBeforeSummary)) - ((float)(pointsTotal) / (float)(winsTotal));
        float splitInto = 7.0f;
        HashMap <String, Integer> attributesSummed = new HashMap<>();
        for (String i : attributes.keySet()){
            int sum = 0;
            for (int j : attributes.get(i)){
                sum += j;       
            }
            attributesSummed.put(i, sum);
            if (sum == 0) splitInto -= 1f;
        }
        //Distribute gained points
        for (String i : attributes.keySet()){
            int sum = attributesSummed.get(i);
            if (sum == 0) continue; //if only useless attributes were in play
            for (int j=0; j < attributes.get(i).length; j++){
                coefs.get(i)[j] += diff / splitInto / (float) sum * (float)(j);
            }
        }
        pointsTotal += points;
        winsTotal += winsBeforeSummary;

        winsBeforeSummary = 0;
        attributes = zeroedAttributes;
        futureAttributes = zeroedAttributes;
        return;
    }

    private static Integer[] calculateBid(HashMap<String, String> values){
        Integer[] res = new Integer[2];
        res[0] = 0;
        res[1] = 1;
        Float points = 0f;
        futureAttributes = attributes;
        
        // video.viewCount
        Integer val = (int)(Integer.parseInt(values.get("video.viewCount")));
        if (val < 10000) {
            futureAttributes.get("video.viewCount")[0] += 1;
            points += ((float[]) coefs.get("video.viewCount"))[0];
        }
        else if (val < 100000) {
            futureAttributes.get("video.viewCount")[1] += 1;
            points += ((float[]) coefs.get("video.viewCount"))[1];
        }
        else if (val < 500000) {
            futureAttributes.get("video.viewCount")[2] += 1;
            points += ((float[]) coefs.get("video.viewCount"))[2];
        }
        else if (val < 2000000) {
            futureAttributes.get("video.viewCount")[3] += 1;
            points += ((float[]) coefs.get("video.viewCount"))[3];
        }
        else if (val < 8000000) ; // There should be a better way than to ignore the values that are 0 from initial data but I do not see it
        else if (val < 25000000) {
            futureAttributes.get("video.viewCount")[4] += 1;
            points += ((float[]) coefs.get("video.viewCount"))[4];
        }
        else if (val < 97000000) {
            futureAttributes.get("video.viewCount")[5] += 1;
            points += ((float[]) coefs.get("video.viewCount"))[5];
        }
        
        //video.category
        if (values.get("video.category").equals(category)) {
            ((int[]) (futureAttributes.get("video.category")))[0] += 1;
            points += coefs.get("video.category")[0];
            ourCategory = true;
        }

        //video.commentCount
        Float val2 = (float)(Integer.parseInt(values.get("video.commentCount")) / (float)(val));
        if (val2 < 0.01f) ;
        for (int i=0; i<=7; i++){
            if (val2 < 0.015f + 0.005*(float)(i)) {
                futureAttributes.get("video.commentCount")[i] += 1;
                points += ((float[]) coefs.get("video.commentCount"))[i];
                break;
            }
        }

        //viewer.subscribed
        if (values.get("viewer.subscribed").equals("Y")){
            futureAttributes.get("viewer.subscribed")[0] += 1;
            points += coefs.get("viewer.subscribed")[0];
        }

        //viewer.age
        Map<String, Integer> ageIndexes = Map.of(
            "13-17", 0, "18-24", 1, "25-34", 2,
            "35-44", 3, "45-54", 4
        );
        if (!values.get("viewer.age").equals("55+")){
            futureAttributes.get("viewer.age") [ageIndexes.get(values.get("viewer.age"))] += 1;
            points += coefs.get("viewer.age") [ageIndexes.get(values.get("viewer.age"))];
        }

        //viewer.gender
        if (values.get("viewer.gender").equals("F")){
            futureAttributes.get("viewer.gender")[0] += 1;
            points += coefs.get("viewer.gender")[0];
        }

        //viewer.interests
        String[] val3 = values.get("viewer.interests").split(";");
        for (int i=0; i<val3.length; i++){
          if (val3[i].equals(category)){
            futureAttributes.get("viewer.interests")[i] += 1;
            points += coefs.get("viewer.interests")[i];
          }
        }

        // I will leave it here on the off chance that we get a theoretically worst offer. And because during testing I noticed that putting 0 0 breaks input chain
        System.err.printf("points: %f; coef: %f\n", points, value_creditsRatio);
        res[1] = Math.max((int)Math.ceil( points / value_creditsRatio ), res[1]); 
        res[1] = Math.min(res[1], credits);
        lastBid = res[1];
        res[0] = res[1] / 5;
        return res;
    }

    // I nearly overspent :( Adjust greedy to between perfect win bet and what I had
    private static void adjustGreedy(Integer spent){
        value_creditsRatio = value_creditsRatio * (float)(lastBid) / ((float)(lastBid) / 2 + (float)(spent) / 2);
        System.err.printf("coef up: %f\n", value_creditsRatio);
    }

    //Initially I wanted to do something similar here but then I would be limited within boundaries
    private static void adjustGreedy(){
        if (ourCategory) value_creditsRatio *= 0.98f;
        System.err.printf("coef down: %f\n", value_creditsRatio);
    }
}