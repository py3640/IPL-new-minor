import java.util.*;
import java.io.*;


public class IPLAuction {
    static Scanner sc = new Scanner(System.in);

    static class Team {
        String name;
        long purse;
        List<Player> squad = new ArrayList<>();

        Team(String name, long purse) {
            this.name = name;
            this.purse = purse;
        }

        void addPlayer(Player p, long price) {
            squad.add(p);
            purse -= price;
        }

        @Override
        public String toString() {
            return String.format("%s (Purse: ₹%,d, Squad: %d)", name, purse, squad.size());
        }
    }

    static class Player {
        String name;
        long basePrice;
        Team boughtBy = null;
        long soldPrice = 0;

        Player(String name, long basePrice) {
            this.name = name;
            this.basePrice = basePrice;
        }

        @Override
        public String toString() {
            if (boughtBy == null)
                return String.format("%s (Base: ₹%,d) - Unsold", name, basePrice);
            else
                return String.format("%s (Sold: ₹%,d to %s)", name, soldPrice, boughtBy.name);
        }
    }

    static List<Team> teams = new ArrayList<>();
    static List<Player> players = new ArrayList<>();

    public static void main(String[] args) {
        seedDefaultTeams();
        seedSamplePlayers(); 
        mainMenu();
    }

    static void seedDefaultTeams() {
        // Default purse Values in rupees.
        long defaultPurse = 20000000L; 
        String[] defaultTeamNames = {
            "Chennai Super Kings", "Mumbai Indians", "Kolkata Knight Riders", "Royal Challengers Bengaluru",
            "Rajasthan Royals", "Sunrisers Hyderabad", "Delhi Capitals", "Punjab Kings",
            "Gujarat Titans", "Lucknow Super Giants"
        };
        teams.clear();
        for (String t : defaultTeamNames) teams.add(new Team(t, defaultPurse));
    }

    static void seedSamplePlayers() {
        players.clear();
        players.add(new Player("Local Opener - A", 1500000)); // sample base prices
        players.add(new Player("Pacer - B", 1000000));
        players.add(new Player("Allrounder - C", 2000000));
        // Teacher can add more via menu
    }

    static void mainMenu() {
        while (true) {
            System.out.println("\n=== IPL Auction Simulator ===");
            System.out.println("1) Show teams");
            System.out.println("2) Set team purse");
            System.out.println("3) Show players");
            System.out.println("4) Add player");
            System.out.println("5) Remove player");
            System.out.println("6) Start auction for all players");
            System.out.println("7) Start auction for specific player");
            System.out.println("8) Show auction results");
            System.out.println("9) Export results to CSV");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": showTeams(); break;
                case "2": setTeamPurse(); break;
                case "3": showPlayers(); break;
                case "4": addPlayerMenu(); break;
                case "5": removePlayerMenu(); break;
                case "6": startAuctionAll(); break;
                case "7": startAuctionOne(); break;
                case "8": showResults(); break;
                case "9": exportCSV(); break;
                case "0": System.out.println("Bye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void showTeams() {
        System.out.println("\n--- Teams ---");
        for (int i = 0; i < teams.size(); i++) {
            Team t = teams.get(i);
            System.out.printf("%d) %s\n", i + 1, t);
            if (!t.squad.isEmpty()) {
                System.out.print("   Squad: ");
                for (Player p : t.squad) System.out.print(p.name + " (₹" + String.format("%,d", p.soldPrice) + "), ");
                System.out.println();
            }
        }
    }

    static void setTeamPurse() {
        showTeams();
        System.out.print("Select team number to set purse: ");
        int idx = readIntInRange(1, teams.size()) - 1;
        Team t = teams.get(idx);
        System.out.print("Enter new purse amount in rupees (no commas). Current: " + t.purse + " : ");
        long newPurse = readLong();
        t.purse = newPurse;
        System.out.println("Purse updated.");
    }

    static void showPlayers() {
        System.out.println("\n--- Players ---");
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            System.out.printf("%d) %s\n", i + 1, p);
        }
        if (players.isEmpty()) System.out.println("No players added yet.");
    }

    static void addPlayerMenu() {
        System.out.print("Enter player name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }
        System.out.print("Enter base price (in rupees): ");
        long base = readLong();
        players.add(new Player(name, base));
        System.out.println("Player added.");
    }

    static void removePlayerMenu() {
        showPlayers();
        if (players.isEmpty()) return;
        System.out.print("Enter player number to remove: ");
        int idx = readIntInRange(1, players.size()) - 1;
        players.remove(idx);
        System.out.println("Removed.");
    }

    static void startAuctionAll() {
        if (players.isEmpty()) {
            System.out.println("No players to auction.");
            return;
        }
        System.out.println("Starting auction for all players... (players will be processed in the current order)");
        for (Player p : new ArrayList<>(players)) {
            if (p.boughtBy == null) runAuctionForPlayer(p);
            else System.out.println(p.name + " already sold to " + p.boughtBy.name);
        }
        System.out.println("Auction for all players finished.");
    }

    static void startAuctionOne() {
        showPlayers();
        if (players.isEmpty()) return;
        System.out.print("Enter player number to auction: ");
        int idx = readIntInRange(1, players.size()) - 1;
        Player p = players.get(idx);
        if (p.boughtBy != null) {
            System.out.println("Player already sold to " + p.boughtBy.name);
            return;
        }
        runAuctionForPlayer(p);
    }

    
    static void runAuctionForPlayer(Player p) {
        System.out.println("\n----- Auctioning: " + p.name + " (Base: ₹" + String.format("%,d", p.basePrice) + ") -----");
        long currentBid = 0;
        Team currentWinner = null;

        System.out.print("Enter starting price (or 0 to use base price " + p.basePrice + "): ");
        long start = readLong();
        if (start <= 0) start = p.basePrice;
        currentBid = start;
        System.out.println("Starting price set to ₹" + String.format("%,d", currentBid) + ".");

        boolean someoneCanBid = true;
        int round = 1;
        while (someoneCanBid) {
            someoneCanBid = false;
            System.out.println("\n--- Round " + round + " (current highest: " +
                    (currentWinner == null ? "None" : currentWinner.name + " ₹" + String.format("%,d", currentBid)) + ") ---");
            for (int i = 0; i < teams.size(); i++) {
                Team t = teams.get(i);
                System.out.printf("%d) %s - Purse: ₹%,d\n", i + 1, t.name, t.purse);
            }
            System.out.println("Enter bids for this round. Format: <team-number> <bid-amount>  OR type 'pass' to skip a team.");
            System.out.println("Type 'endround' to finish this round early (useful if no more bids).");

  
            for (int i = 0; i < teams.size(); i++) {
                Team t = teams.get(i);
              
                long minAllowed = Math.max(currentBid + 10000, currentBid + 1);
                if (t.purse < minAllowed) {
                    System.out.println(t.name + " cannot afford min allowed (₹" + String.format("%,d", minAllowed) + "). Skipping.");
                    continue;
                }
                System.out.printf("Team %s turn. Enter bid or 'pass': ", t.name);
                String line = sc.nextLine().trim();
                if (line.equalsIgnoreCase("pass") || line.isEmpty()) {
                 
                    continue;
                }
                if (line.equalsIgnoreCase("endround")) {
                   
                    break;
                }
                
                long bidAmount = -1;
                String[] tokens = line.split("\\s+");
                if (tokens.length == 1) {
                    try { bidAmount = Long.parseLong(tokens[0]); }
                    catch (Exception e) { System.out.println("Invalid input, treated as pass."); continue; }
                    
                    if (bidAmount <= currentBid) {
                        System.out.println("Bid must be higher than current ₹" + String.format("%,d", currentBid));
                        continue;
                    }
                    if (bidAmount > t.purse) {
                        System.out.println("Team cannot afford that bid.");
                        continue;
                    }
                    currentBid = bidAmount;
                    currentWinner = t;
                    someoneCanBid = true;
                    System.out.println("New highest bid: ₹" + String.format("%,d", currentBid) + " by " + t.name);
                } else if (tokens.length >= 2) {
                    // team specified might be different - interpret as: <teamNumber> <bid>
                    int teamIndex = -1;
                    try { teamIndex = Integer.parseInt(tokens[0]) - 1; }
                    catch (Exception e) { System.out.println("Invalid team number."); continue; }
                    if (teamIndex < 0 || teamIndex >= teams.size()) { System.out.println("Invalid team number."); continue; }
                    Team bidderTeam = teams.get(teamIndex);
                    long offered = -1;
                    try { offered = Long.parseLong(tokens[1]); } catch (Exception e) { System.out.println("Invalid bid amount."); continue; }
                    if (offered <= currentBid) { System.out.println("Bid must be higher than current ₹" + String.format("%,d", currentBid)); continue; }
                    if (offered > bidderTeam.purse) { System.out.println("That team cannot afford this bid."); continue; }
                    currentBid = offered;
                    currentWinner = bidderTeam;
                    someoneCanBid = true;
                    System.out.println("New highest bid: ₹" + String.format("%,d", currentBid) + " by " + bidderTeam.name);
                } else {
                    System.out.println("Unrecognized input, pass.");
                }
            } 
            if (!someoneCanBid) {
                System.out.println("No new bids in round " + round + ". Auction ends for player.");
                break;
            } else {
             
                System.out.print("Continue to next round for this player? (y/n) [y]: ");
                String cont = sc.nextLine().trim();
                if (cont.equalsIgnoreCase("n")) {
                    break;
                }
            }
            round++;
        }

        if (currentWinner != null) {
           
            System.out.println("\nConfirm sale: " + p.name + " -> " + currentWinner.name + " for ₹" + String.format("%,d", currentBid) + " ? (y/n)");
            String conf = sc.nextLine().trim();
            if (conf.equalsIgnoreCase("y") || conf.isEmpty()) {
                
                currentWinner.addPlayer(p, currentBid);
                p.boughtBy = currentWinner;
                p.soldPrice = currentBid;
                System.out.println("Sold: " + p.name + " to " + currentWinner.name + " for ₹" + String.format("%,d", currentBid));
            } else {
                System.out.println("Sale cancelled. Player remains unsold.");
            }
        } else {
            System.out.println("Player unsold: " + p.name);
        }
    }

    static void showResults() {
        System.out.println("\n--- Auction Results ---");
        for (Player p : players) {
            System.out.println(p);
        }
        System.out.println("\n--- Team Summaries ---");
        for (Team t : teams) {
            System.out.println(t);
        }
    }

    static void exportCSV() {
        System.out.print("Enter filename to export results (e.g. results.csv): ");
        String fname = sc.nextLine().trim();
        if (fname.isEmpty()) fname = "results.csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fname))) {
            pw.println("Player,BasePrice,SoldPrice,Team");
            for (Player p : players) {
                pw.printf("\"%s\",%d,%d,\"%s\"\n", p.name.replace("\"","'"), p.basePrice, p.soldPrice, (p.boughtBy==null?"":p.boughtBy.name));
            }
            System.out.println("Exported to " + fname);
        } catch (IOException e) {
            System.out.println("Failed to export: " + e.getMessage());
        }
    }

    static long readLong() {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                return Long.parseLong(s);
            } catch (Exception e) {
                System.out.print("Enter valid number: ");
            }
        }
    }

    static int readIntInRange(int low, int high) {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < low || v > high) {
                    System.out.print("Enter number between " + low + " and " + high + ": ");
                    continue;
                }
                return v;
            } catch (Exception e) {
                System.out.print("Enter valid integer: ");
            }
        }
    }
}