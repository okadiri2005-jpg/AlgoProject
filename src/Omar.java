public class Omar {
    class Point {
        String name;
        double x;
        double y;

        Point(String name, double x, double y) {
            this.name = name;
            this.x = x;
            this.y = y;
        }
    }

    class Request {
        String name;
        int amb;
        int fuel;
        int med;
        int food;
        int importance;
        int beneficiaries;

        Request(String name, int amb, int fuel, int med, int food,
                int importance, int beneficiaries) {
            this.name = name;
            this.amb = amb;
            this.fuel = fuel;
            this.med = med;
            this.food = food;
            this.importance = importance;
            this.beneficiaries = beneficiaries;
        }
    }

    class ReliefCenter {
        Point location;
        int amb;
        int fuel;
        int med;
        int food;
        boolean hasLocalDamage;

        ReliefCenter(Point location, int amb, int fuel, int med, int food,
                     boolean hasLocalDamage) {
            this.location = location;
            this.amb = amb;
            this.fuel = fuel;
            this.med = med;
            this.food = food;
            this.hasLocalDamage = hasLocalDamage;
        }
    }

    static double dist(Point a, Point b) {
        double dx = a.x - b.x;
        double dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // greedy Algorithm

    static boolean[] greedyAlloc(Request[] reqs, int cA, int cF, int cM, int cD) {
        int n = reqs.length;
        for (int k = 1; k < n; k++) {
            Request key = reqs[k];
            int i = k;
            while (i > 0 && reqs[i - 1].importance < key.importance) {
                reqs[i] = reqs[i - 1];
                i = i - 1;
            }
            reqs[i] = key;
        }

        boolean[] chosen = new boolean[n];
        int uA = 0, uF = 0, uM = 0, uD = 0;
        for (int i = 0; i < n; i++) {
            Request r = reqs[i];
            if (uA + r.amb <= cA && uF + r.fuel <= cF &&
                    uM + r.med <= cM && uD + r.food <= cD) {
                chosen[i] = true;
                uA += r.amb;
                uF += r.fuel;
                uM += r.med;
                uD += r.food;
            }
        }
        return chosen;
    }

     //Dp Algorithm

    static boolean[] dpAlloc(Request[] reqs, int A, int F, int M, int D) {
        int n = reqs.length;
        int[][][][][] dp = new int[n + 1][A + 1][F + 1][M + 1][D + 1];

        for (int i = 1; i <= n; i++) {
            Request r = reqs[i - 1];
            int val = r.importance * 100 + r.beneficiaries;
            for (int a = 0; a <= A; a++) {
                for (int f = 0; f <= F; f++) {
                    for (int m = 0; m <= M; m++) {
                        for (int d = 0; d <= D; d++) {
                            int best = dp[i - 1][a][f][m][d];
                            if (r.amb <= a && r.fuel <= f && r.med <= m && r.food <= d) {
                                int cand = val + dp[i - 1][a - r.amb][f - r.fuel][m - r.med][d - r.food];
                                if (cand > best) {
                                    best = cand;
                                }
                            }
                            dp[i][a][f][m][d] = best;
                        }
                    }
                }
            }
        }

        boolean[] chosen = new boolean[n];
        int a = A, f = F, m = M, d = D;
        for (int i = n; i >= 1; i--) {
            if (dp[i][a][f][m][d] != dp[i - 1][a][f][m][d]) {
                Request r = reqs[i - 1];
                chosen[i - 1] = true;
                a -= r.amb;
                f -= r.fuel;
                m -= r.med;
                d -= r.food;
            }
        }
        return chosen;
    }

    //four

    static void supplyFromRemoteCenters(ReliefCenter target, ReliefCenter[] allCenters,
                                        int needA, int needF, int needM, int needD) {
        int count = 0;
        for (int i = 0; i < allCenters.length; i++) {
            if (!allCenters[i].hasLocalDamage && allCenters[i] != target) {
                count++;
            }
        }

        ReliefCenter[] available = new ReliefCenter[count];
        double[] distances = new double[count];
        int idx = 0;
        for (int i = 0; i < allCenters.length; i++) {
            if (!allCenters[i].hasLocalDamage && allCenters[i] != target) {
                available[idx] = allCenters[i];
                distances[idx] = dist(allCenters[i].location, target.location);
                idx++;
            }
        }

        for (int k = 1; k < count; k++) {
            ReliefCenter keyCenter = available[k];
            double keyDist = distances[k];
            int i = k;
            while (i > 0 && distances[i - 1] > keyDist) {
                available[i] = available[i - 1];
                distances[i] = distances[i - 1];
                i = i - 1;
            }
            available[i] = keyCenter;
            distances[i] = keyDist;
        }

        for (int i = 0; i < count; i++) {
            if (needA == 0 && needF == 0 && needM == 0 && needD == 0) break;
            ReliefCenter c = available[i];
            int tA = Math.min(needA, c.amb);
            int tF = Math.min(needF, c.fuel);
            int tM = Math.min(needM, c.med);
            int tD = Math.min(needD, c.food);

            if (tA > 0 || tF > 0 || tM > 0 || tD > 0) {
                c.amb -= tA;   needA -= tA;
                c.fuel -= tF;  needF -= tF;
                c.med -= tM;   needM -= tM;
                c.food -= tD;  needD -= tD;
                System.out.println("Support from " + c.location.name
                        + " (dist=" + distances[i] + "): ["
                        + tA + ", " + tF + ", " + tM + ", " + tD + "]");
            }
        }
    }

}
