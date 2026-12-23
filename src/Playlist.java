public final class Playlist {
    private final String name;
    private final Song[] songs;
    private int count;

    public Playlist(String name, int capacity) {
        this.name = name == null || name.isBlank() ? "New playlist" : name;
        this.songs = new Song[Math.max(1, Math.min(100, capacity))];
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }

    public int getCapacity() {
        return songs.length;
    }

    public boolean add(Song s) {
        if (s == null || count == songs.length) {
            return false;
        }
        for (int i = 0; i < count; i++) {
            if (songs[i] == s) {
                return false;
            }
        }
        songs[count++] = s;
        return true;
    }

    public Song get(int index) {
        return index >= 0 && index < count ? songs[index] : null;
    }

    public Song remove(int index) {
        if (index < 0 || index >= count) {
            return null;
        }
        Song removed = songs[index];
        for (int i = index; i < count - 1; i++) {
            songs[i] = songs[i + 1];
        }
        songs[--count] = null;
        return removed;
    }

    public boolean moveUp(int index) {
        if (index < 1 || index >= count) {
            return false;
        }
        Song previous = songs[index - 1];
        songs[index - 1] = songs[index];
        songs[index] = previous;
        return true;
    }

    public void playAll() {
        for (int i = 0; i < count; i++) {
            songs[i].play();
        }
    }

    public int totalSeconds() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            total += songs[i].getSeconds();
        }
        return total;
    }

    public Song mostPlayed() {
        if (count == 0) {
            return null;
        }
        Song best = songs[0];
        for (int i = 1; i < count; i++) {
            if (songs[i].getPlays() > best.getPlays()) {
                best = songs[i];
            }
        }
        return best;
    }

    public Song[] getSongs() {
        Song[] copy = new Song[count];
        for (int i = 0; i < count; i++) {
            copy[i] = songs[i];
        }
        return copy;
    }

    @Override
    public String toString() {
        int total = totalSeconds();
        return name + " | " + count + "/" + songs.length + " | "
                + String.format("%d:%02d", total / 60, total % 60);
    }

    public void printReport() {
        System.out.println(this);
        for (int i = 0; i < count; i++) {
            System.out.println((i + 1) + ". " + songs[i]);
        }
    }
}
