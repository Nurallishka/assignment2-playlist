public class Main {
    public static void main(String[] args) {
        Artist nova = new Artist("Aru Nova", "pop", 2018);
        Artist steppe = new Artist("Steppe Echo", "indie", 2021);
        Artist unknown = new Artist("  ", null, 1800);
        Song shared = new Song("City Lights", nova, 185);
        Song second = new Song("Nurali", nova, 212);
        Song third = new Song("Open Sky", steppe, 240);
        Song fourth = new Song("Night Train", steppe, 198);
        Song invalid = new Song(null, null, -5);

        System.out.println("Artists: " + nova + " | " + steppe);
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
