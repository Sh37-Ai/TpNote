import java.util.PriorityQueue;
import java.util.Random;


public class Main {


    private double DateSimu;
    private int NbBus;
    private int NbBusRep;
    private double AireQc;
    private double AireQr;
    private double AireBr;
    private int Qc;
    private int Qr;
    private int Bc;
    private int Br;


    private PriorityQueue<Evenement> echeancier = new PriorityQueue<>();


    private Random random = new Random(1234567);



    private double genererExponentielle(double lambda) {
        double u = random.nextDouble();
        return -Math.log(1 - u) / lambda;
    }

    private double genererUniforme(double min, double max) {
        return min + random.nextDouble() * (max - min);
    }

    private boolean testProbabilite(double p) {
        return random.nextDouble() < p;
    }


    public void procedureArriveeBus() {
        NbBus++;

        echeancier.add(new Evenement("ArriveeBus", DateSimu + genererExponentielle(0.75)));

        echeancier.add(new Evenement("ArriveeFileC", DateSimu));
    }

    public void procedureArriveeFileC() {
        Qc++;
        if (Bc == 0) {
            echeancier.add(new Evenement("AccesControle", DateSimu));
        }
    }


    public void procedureAccesControle() {
        if (Qc > 0 && Bc == 0) {
            Qc--;
            Bc = 1;
            double duree = genererUniforme(0.25, 13.0 / 12.0);
            echeancier.add(new Evenement("DepartControle", DateSimu + duree));
        }
    }


    public void procedureDepartControle() {
        Bc = 0;
        if (Qc > 0) {
            echeancier.add(new Evenement("AccesControle", DateSimu));
        }


        if (testProbabilite(0.3)) {
            echeancier.add(new Evenement("ArriveeFileR", DateSimu));
        }
    }


    public void procedureArriveeFileR() {
        Qr++;
        NbBusRep++;
        if (Br < 2) {
            echeancier.add(new Evenement("AccesReparation", DateSimu));
        }
    }


    public void procedureAccesReparation() {
        if (Qr > 0 && Br < 2) {
            Qr--;
            Br++;
            double duree = genererUniforme(2.8, 5.5);
            echeancier.add(new Evenement("DepartReparation", DateSimu + duree));
        }
    }


    public void procedureDepartReparation() {
        Br--;
        if (Qr > 0) {
            echeancier.add(new Evenement("AccesReparation", DateSimu));
        }
    }



    public void debutSimulation() {
        DateSimu = 0.0;
        NbBus = 0;
        NbBusRep = 0;
        AireQc = 0;
        AireQr = 0;
        AireBr = 0;
        Qc = 0;
        Qr = 0;
        Bc = 0;
        Br = 0;

        echeancier.clear();
        echeancier.add(new Evenement("ArriveeBus", DateSimu + genererExponentielle(0.75)));
        echeancier.add(new Evenement("Fin", 240.0));
    }

    public void procedureFinSimulation() {
        echeancier.clear();

        double tempsMoyenAttenteControle = (NbBus > 0) ? AireQc / NbBus : 0;
        double tempsMoyenAttenteReparation = (NbBusRep > 0) ? AireQr / NbBusRep : 0;
        double tauxUtilisationReparation = AireBr / (2.0 * 160);

        System.out.println("========== Résultats de la simulation ==========");
        System.out.println("Temps moyen d'attente au contrôle : " + tempsMoyenAttenteControle*10);
        System.out.println("Temps moyen d'attente à la réparation : " + tempsMoyenAttenteReparation*10);
        System.out.println("Taux d'utilisation du centre de réparation : " + tauxUtilisationReparation*10);
        System.out.println("Bus Contollée " + NbBus );
    }



    public void miseAJourDesAires(double D1, double D2) {
        double deltaT = D2 - D1;
        AireQc += deltaT * Qc;
        AireQr += deltaT * Qr;
        AireBr += deltaT * Br;
    }



    public void simulateur() {
        debutSimulation();

        while (!echeancier.isEmpty()) {
            Evenement ev = echeancier.poll();
            double dateProchainEvt = ev.getDate();

            miseAJourDesAires(DateSimu, dateProchainEvt);
            DateSimu = dateProchainEvt;

            switch (ev.getType()) {
                case "ArriveeBus":
                    procedureArriveeBus();
                    break;
                case "ArriveeFileC":
                    procedureArriveeFileC();
                    break;
                case "AccesControle":
                    procedureAccesControle();
                    break;
                case "DepartControle":
                    procedureDepartControle();
                    break;
                case "ArriveeFileR":
                    procedureArriveeFileR();
                    break;
                case "AccesReparation":
                    procedureAccesReparation();
                    break;
                case "DepartReparation":
                    procedureDepartReparation();
                    break;
                case "Fin":
                    procedureFinSimulation();
                    return;
            }
        }
    }



    public static void main(String[] args) {
        System.out.println("Début de la simulation des bus...");
        Main simu = new Main();
        simu.simulateur();
        System.out.println("Simulation terminée !");
    }
}
