public class Evenement implements Comparable<Evenement> {
    private String type;
    private double date;

    public Evenement(String type, double date) {
        this.type = type;
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public double getDate() {
        return date;
    }

    @Override
    public int compareTo(Evenement autre) {
        // Tri croissant selon la date
        return Double.compare(this.date, autre.date);
    }

    @Override
    public String toString() {
        return "Evenement{" + "type='" + type + "', date=" + date + '}';
    }
}
