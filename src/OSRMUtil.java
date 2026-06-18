import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OSRMUtil {

    public static class OSRMResult {

        public int distanceKm;
        public int durationMin;

        public OSRMResult(int distanceKm, int durationMin) {
            this.distanceKm = distanceKm;
            this.durationMin = durationMin;
        }
    }

    public static int getDistanceKm(
            String source,
            String destination) {

        OSRMResult result =
            getDistanceAndETA(
                source,
                destination
            );

        return result.distanceKm;
    }

    public static OSRMResult getDistanceAndETA(
            String source,
            String destination) {

        try {

            String urlString =
                "https://router.project-osrm.org/route/v1/driving/"
                + source + ";"
                + destination
                + "?overview=false";

            URL url = new URL(urlString);

            HttpURLConnection con =
                (HttpURLConnection) url.openConnection();

            con.setRequestMethod("GET");

            BufferedReader br =
                new BufferedReader(
                    new InputStreamReader(
                        con.getInputStream()));

            StringBuilder response =
                new StringBuilder();

            String line;

            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            br.close();

            String json =
                response.toString();

            Pattern distPattern =
                Pattern.compile("\"distance\":(\\d+\\.?\\d*)");

            Pattern durPattern =
                Pattern.compile("\"duration\":(\\d+\\.?\\d*)");

            Matcher distMatcher =
                distPattern.matcher(json);

            Matcher durMatcher =
                durPattern.matcher(json);

            if (distMatcher.find()
                    && durMatcher.find()) {

                double meters =
                    Double.parseDouble(
                        distMatcher.group(1));

                double seconds =
                    Double.parseDouble(
                        durMatcher.group(1));

                int km =
                    (int)Math.round(
                        meters / 1000.0);

                int minutes =
                    (int)Math.round(
                        seconds / 60.0);

                return new OSRMResult(
                    km,
                    minutes
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new OSRMResult(-1, -1);
    }

    public static void main(String[] args) {

        OSRMResult result =
            getDistanceAndETA(
                "77.2100,28.5672",
                "77.2837,28.5418"
            );

        System.out.println(
            "Distance = "
            + result.distanceKm
            + " km"
        );

        System.out.println(
            "ETA = "
            + result.durationMin
            + " min"
        );
    }
}
