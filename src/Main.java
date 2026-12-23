public class Main {
    public static void main(String[] args) {
        Artist kairat = new Artist("Қайрат Нұртас", "pop", 2008);
        Artist sadraddin = new Artist("Sadraddin", "pop", 2020);
        Artist moldanazar = new Artist("Moldanazar", "indie pop", 2013);
        Artist unknown = new Artist("  ", null, 1800);
        Song shared = new Song("Ауырмайды жүрек", kairat, 201);
        Song second = new Song("Арман", kairat, 266);
        Song third = new Song("Алия", sadraddin, 166);
        Song fourth = new Song("Ақпен бірге", moldanazar, 260);
        Song invalid = new Song(null, null, -5);

        System.out.println("Artists:");
        System.out.println(kairat);
        System.out.println(sadraddin);
        System.out.println(moldanazar);
        System.out.println("Invalid artist: " + unknown);
        System.out.println("Invalid song: " + invalid);

        Playlist morning = new Playlist("Morning", 5);
        Playlist evening = new Playlist("Evening", 4);
        morning.add(shared);
        morning.add(second);
        morning.add(third);
        evening.add(fourth);
        evening.add(shared);

        morning.playAll();
        morning.playAll();
        morning.playAll();
        evening.playAll();
        shared.like();
        shared.like();
        second.like();
        System.out.println("\nAfter playback:");
        morning.printReport();
        evening.printReport();
        System.out.println("Shared song plays: " + morning.get(0).getPlays()
                + " and " + evening.get(1).getPlays());
        System.out.println("Same object: " + (morning.get(0) == evening.get(1)));

        System.out.println("Move up: " + morning.moveUp(1));
        System.out.println("Removed: " + morning.remove(2).getTitle());
        System.out.println("Most played: " + morning.mostPlayed().getTitle());
        Song[] copy = morning.getSongs();
        copy[0] = null;
        System.out.println("Playlist unchanged after editing copy: " + (morning.get(0) != null));
        System.out.println("\nFinal morning playlist:");
        morning.printReport();
    }
}
