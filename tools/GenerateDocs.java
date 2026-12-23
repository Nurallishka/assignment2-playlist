import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

// Documentation generator. Run from the repository root after compiling src.
public class GenerateDocs {
    private static final Color INK = new Color(35, 49, 65);
    private static final Color LINE = new Color(83, 105, 124);
    private static final Color HEADER = new Color(220, 234, 245);
    private static final StringBuilder XML = new StringBuilder();
    private static int cellId = 2;

    private static final String[][] FIELDS = {
        {"- name: String {readOnly}", "- songs: Song[] {readOnly}", "- count: int"},
        {"- title: String {readOnly}", "- artist: Artist {readOnly}", "- seconds: int {readOnly}",
         "- plays: int", "- likes: int"},
        {"- name: String {readOnly}", "- genre: String {readOnly}", "- debutYear: int {readOnly}"}
    };
    private static final String[][] METHODS = {
        {"+ Playlist(name: String, capacity: int)", "+ getName(): String", "+ getCount(): int",
         "+ getCapacity(): int", "+ add(s: Song): boolean", "+ get(index: int): Song",
         "+ remove(index: int): Song", "+ moveUp(index: int): boolean", "+ playAll(): void",
         "+ totalSeconds(): int", "+ mostPlayed(): Song", "+ getSongs(): Song[]",
         "+ toString(): String", "+ printReport(): void"},
        {"+ Song(title: String, artist: Artist,", "       seconds: int)",
         "+ getTitle(): String", "+ getArtist(): Artist", "+ getSeconds(): int",
         "+ getPlays(): int", "+ getLikes(): int", "+ play(): void", "+ like(): boolean",
         "+ likeRate(): double", "+ duration(): String", "+ toString(): String"},
        {"+ Artist(name: String, genre: String,", "         debutYear: int)",
         "+ getName(): String", "+ getGenre(): String", "+ getDebutYear(): int",
         "+ isActiveIn(year: int): boolean", "+ toString(): String"}
    };
    private static final String[] NAMES = {"Playlist", "Song", "Artist"};
    private static final int[] X = {35, 565, 1090};
    private static final int[] WIDTH = {410, 415, 420};

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static void vertex(String value, String style, int x, int y, int w, int h) {
        XML.append("<mxCell id=\"").append(cellId++).append("\" value=\"")
                .append(escape(value)).append("\" style=\"").append(style)
                .append("\" vertex=\"1\" parent=\"1\"><mxGeometry x=\"").append(x)
                .append("\" y=\"").append(y).append("\" width=\"").append(w)
                .append("\" height=\"").append(h).append("\" as=\"geometry\"/></mxCell>");
    }

    private static void label(Graphics2D g, String text, int x, int y, int w, int size) {
        g.setColor(INK);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, size));
        g.drawString(text, x + 8, y + size + 2);
        vertex(text, "text;html=0;align=left;verticalAlign=middle;spacingLeft=8;"
                + "fontFamily=Monaco;fontSize=" + size + ";fontColor=#233141;", x, y, w, 24);
    }

    private static void box(Graphics2D g, int i) {
        int x = X[i], w = WIDTH[i], y = 100;
        int fieldHeight = FIELDS[i].length * 24 + 12;
        int methodHeight = METHODS[i].length * 24 + 12;
        int h = 44 + fieldHeight + methodHeight;
        g.setColor(Color.WHITE);
        g.fillRect(x, y, w, h);
        g.setColor(HEADER);
        g.fillRect(x, y, w, 44);
        vertex("", "rounded=0;whiteSpace=wrap;html=0;fillColor=#ffffff;strokeColor=#53697c;",
                x, y, w, h);
        g.setColor(LINE);
        g.drawRect(x, y, w, h);
        g.drawLine(x, y + 44, x + w, y + 44);
        g.drawLine(x, y + 44 + fieldHeight, x + w, y + 44 + fieldHeight);
        vertex("", "shape=rectangle;fillColor=#53697c;strokeColor=none;",
                x, y + 44 + fieldHeight, w, 1);
        g.setColor(HEADER);
        vertex(NAMES[i], "rounded=0;fillColor=#dceaf5;strokeColor=#53697c;"
                + "fontStyle=1;fontSize=19;fontColor=#233141;", x, y, w, 44);
        g.setColor(INK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
        g.drawString(NAMES[i], x + (w - g.getFontMetrics().stringWidth(NAMES[i])) / 2, y + 29);
        int lineY = y + 49;
        for (String field : FIELDS[i]) {
            label(g, field, x, lineY, w, 15);
            lineY += 24;
        }
        lineY = y + 44 + fieldHeight + 5;
        for (String method : METHODS[i]) {
            label(g, method, x, lineY, w, 15);
            lineY += 24;
        }
    }

    private static void relationship(Graphics2D g, int start, int end, boolean aggregation) {
        int y = 170;
        g.setColor(LINE);
        g.setStroke(new BasicStroke(2));
        g.drawLine(start, y, end, y);
        if (aggregation) {
            int[] xs = {start, start + 12, start + 24, start + 12};
            int[] ys = {y, y - 7, y, y + 7};
            g.setColor(Color.WHITE);
            g.fillPolygon(xs, ys, 4);
            g.setColor(LINE);
            g.drawPolygon(xs, ys, 4);
        }
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        g.setColor(INK);
        String left = "0..*", right = aggregation ? "0..*" : "1";
        g.drawString(left, start + 7, y - 12);
        g.drawString(right, end - 31, y - 12);
        // Draw.io uses an edge with fixed endpoints to match the PNG.
        XML.append("<mxCell id=\"").append(cellId++)
                .append("\" value=\"\" style=\"endArrow=none;startArrow=")
                .append(aggregation ? "diamondThin;startFill=0" : "none")
                .append(";strokeColor=#53697c;strokeWidth=2;\" edge=\"1\" parent=\"1\">")
                .append("<mxGeometry relative=\"1\" as=\"geometry\"><mxPoint x=\"")
                .append(start).append("\" y=\"").append(y)
                .append("\" as=\"sourcePoint\"/><mxPoint x=\"").append(end)
                .append("\" y=\"").append(y).append("\" as=\"targetPoint\"/></mxGeometry></mxCell>");
        vertex(left, "text;html=0;fontSize=15;align=left;", start + 5, y - 33, 40, 22);
        vertex(right, "text;html=0;fontSize=15;align=right;", end - 40, y - 33, 35, 22);
        g.setStroke(new BasicStroke(1));
    }

    private static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    private static void diagram() throws IOException {
        BufferedImage image = new BufferedImage(1545, 630, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        g.setColor(new Color(246, 249, 251));
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.setColor(INK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 27));
        g.drawString("Playlist class diagram", 35, 44);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        g.drawString("UML  |  Aggregation between Playlist and Song, association between Song and Artist", 35, 72);
        XML.append("<mxfile><diagram name=\"Classes\"><mxGraphModel><root>")
                .append("<mxCell id=\"0\"/><mxCell id=\"1\" parent=\"0\"/>");
        vertex("Playlist class diagram", "text;html=0;align=left;fontSize=27;fontStyle=1;", 35, 15, 500, 36);
        vertex("UML  |  Aggregation between Playlist and Song, association between Song and Artist",
                "text;html=0;align=left;fontSize=16;", 35, 50, 900, 24);
        for (int i = 0; i < NAMES.length; i++) {
            box(g, i);
        }
        relationship(g, X[0] + WIDTH[0], X[1], true);
        relationship(g, X[1] + WIDTH[1], X[2], false);
        g.dispose();
        XML.append("</root></mxGraphModel></diagram></mxfile>");
        ImageIO.write(image, "png", Path.of("docs/classes.png").toFile());
        Files.writeString(Path.of("docs/classes.drawio"), XML.toString());
    }

    private static void capture(String main, String filename) throws IOException, InterruptedException {
        Process process = new ProcessBuilder("java", "-cp", "out", main).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (process.waitFor() != 0) {
            throw new IOException("Could not run " + main);
        }
        String[] lines = output.split("\\R");
        int width = 1050, height = 100 + lines.length * 23;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(image);
        g.setColor(new Color(23, 30, 40));
        g.fillRect(0, 0, width, height);
        g.setColor(new Color(43, 53, 66));
        g.fillRect(0, 0, width, 48);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 17));
        g.setColor(new Color(163, 188, 211));
        g.drawString("$ java -cp out " + main, 22, 31);
        g.setColor(new Color(224, 232, 239));
        for (int i = 0; i < lines.length; i++) {
            g.drawString(lines[i], 22, 78 + i * 23);
        }
        g.dispose();
        ImageIO.write(image, "png", Path.of("docs/screenshots", filename).toFile());
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        System.setProperty("java.awt.headless", "true");
        Files.createDirectories(Path.of("docs/screenshots"));
        diagram();
        capture("Main", "main.png");
        capture("LabTests", "tests.png");
    }
}
