public class LabTests {
    private static int passed;
    private static int failed;

    private static void check(String label, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + label);
        } else {
            failed++;
            System.out.println("FAIL " + label);
        }
    }

    public static void main(String[] args) {
        Artist artist = new Artist("Қайрат Нұртас", "pop", 2008);
        check("artist name", artist.getName().equals("Қайрат Нұртас"));
        check("artist genre", artist.getGenre().equals("pop"));
        check("artist active after debut", artist.isActiveIn(2020));
        check("active at debut boundary", artist.isActiveIn(2008));
        check("inactive before debut", !artist.isActiveIn(2007));
        check("first valid year", new Artist("Қайрат Нұртас", "pop", 1900).getDebutYear() == 1900);
        check("last valid year", new Artist("Қайрат Нұртас", "pop", 2026).getDebutYear() == 2026);
        Artist unknown = new Artist(null, " ", 2027);
        check("unknown artist defaults", unknown.getName().equals("Unknown artist")
                && unknown.getGenre().equals("other") && unknown.getDebutYear() == 0);
        check("unknown year never active", !unknown.isActiveIn(2026));
        check("year below range", new Artist("Қайрат Нұртас", "pop", 1899).getDebutYear() == 0);

        Song song = new Song("Ауырмайды жүрек", artist, 185);
        check("song duration", song.duration().equals("3:05"));
        check("artist reference", song.getArtist() == artist);
        check("no initial rate", song.likeRate() == 0.0);
        check("cannot like before play", !song.like());
        song.play();
        song.play();
        check("like after play", song.like());
        check("rate uses double division", song.likeRate() == 0.5);
        check("second like after two plays", song.like());
        check("extra like rejected", !song.like() && song.getLikes() == 2);
        check("minimum duration", new Song("Арман", artist, 1).duration().equals("0:01"));
        check("maximum duration", new Song("Арман", artist, 3600).duration().equals("60:00"));
        Song invalid = new Song(" ", null, 3601);
        check("invalid song defaults", invalid.getTitle().equals("Untitled")
                && invalid.getArtist().getName().equals("Unknown artist")
                && invalid.duration().equals("-:--"));
        check("negative length unknown", new Song(null, artist, -1).getSeconds() == 0);

        Playlist list = new Playlist("Mix", 3);
        Song other = new Song("Арман", artist, 60);
        Song third = new Song("Алия", new Artist("Sadraddin", "pop", 2020), 30);
        check("empty playlist", list.getCount() == 0 && list.mostPlayed() == null);
        check("add first", list.add(song));
        check("duplicate reference rejected", !list.add(song));
        check("different object with same title allowed", list.add(new Song("Ауырмайды жүрек", artist, 185)));
        check("add third", list.add(other));
        check("full playlist rejects add", !list.add(third));
        check("null add rejected", !new Playlist(null, 1).add(null));
        check("capacity lower bound", new Playlist("", -1).getCapacity() == 1);
        check("capacity upper bound", new Playlist("", 101).getCapacity() == 100);
        check("invalid indexes", list.get(-1) == null && list.get(3) == null
                && list.remove(3) == null && !list.moveUp(0) && !list.moveUp(3));
        check("total seconds", list.totalSeconds() == 430);
        check("most played", list.mostPlayed() == song);
        check("move up", list.moveUp(2) && list.get(1) == other);
        check("remove shifts", list.remove(1) == other && list.getCount() == 2
                && list.get(1).getTitle().equals("Ауырмайды жүрек"));
        Song[] copy = list.getSongs();
        copy[0] = null;
        check("getSongs returns a copy", copy.length == 2 && list.get(0) == song);
        Playlist shared = new Playlist("Shared", 1);
        shared.add(song);
        shared.playAll();
        check("shared song sees same plays", list.get(0).getPlays() == 3
                && shared.get(0).getPlays() == 3);
        Playlist tie = new Playlist("Tie", 2);
        tie.add(other);
        tie.add(third);
        check("first wins a tie", tie.mostPlayed() == other);
        System.out.println("Passed: " + passed + ", Failed: " + failed);
    }
}
