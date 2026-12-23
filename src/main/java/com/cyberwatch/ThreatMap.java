package com.cyberwatch;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.maxmind.geoip2.DatabaseReader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.InetAddress;
import java.nio.file.*;
import java.util.List;

final class ThreatMap {
    private static final Path FILE = Path.of(System.getenv().getOrDefault("CYBERWATCH_MMDB",
            System.getProperty("user.home") + "/CyberWatch/data/city.mmdb"));

    static BufferedImage render(List<List<String>> sources) throws IOException {
        BufferedImage image = new BufferedImage(1000,550,BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x101820));
        g.fillRect(0,0,1000,550);
        g.setColor(new Color(0x34495c));
        try (var stream = ThreatMap.class.getResourceAsStream("/land.json")) {
            for (var ring : new ObjectMapper().readValue(stream,double[][][].class)) {
                Polygon p = new Polygon();
                for (double[] point : ring) p.addPoint(x(point[0]),y(point[1]));
                g.fillPolygon(p);
            }
        }
        int unmapped = 0;
        try (DatabaseReader reader = Files.isReadable(FILE) ? new DatabaseReader.Builder(FILE.toFile()).build() : null) {
            for (var source : sources) {
                int count = Integer.parseInt(source.get(1));
                unmapped += count;
                var ip = source.getFirst();
                if (reader == null || !ip.matches("[0-9.]+|[0-9a-fA-F]*:[0-9a-fA-F:.]+")) continue;
                try {
                    var address = InetAddress.getByName(ip);
                    if (address.isLoopbackAddress() || address.isSiteLocalAddress() || address.isLinkLocalAddress()) continue;
                    var match = reader.tryCity(address);
                    if (match.isEmpty()) continue;
                    var location = match.get().getLocation();
                    if (location.getLongitude()==null || location.getLatitude()==null) continue;
                    int radius = (int)Math.min(22,5+Math.sqrt(count));
                    g.setColor(new Color(source.get(2).equals("0") ? 0x48daa2 : 0xff835c));
                    g.fillOval(x(location.getLongitude())-radius,y(location.getLatitude())-radius,2*radius,2*radius);
                    unmapped -= count;
                } catch (com.maxmind.geoip2.exception.GeoIp2Exception | java.net.UnknownHostException ignored) {
                    // Non-address and unknown network entries stay in the unmapped total.
                }
            }
            g.setFont(new Font("SansSerif",Font.PLAIN,16));
            g.setColor(Color.WHITE);
            g.drawString("24h    Green: success only    Orange: failures    Unmapped attempts: " + unmapped
                    + (reader == null ? "    City database missing" : ""),15,516);
            g.setFont(g.getFont().deriveFont(13f));
            g.drawString("Approximate locations · IP geolocation by DB-IP (db-ip.com) · Natural Earth",15,539);
        } finally { g.dispose(); }
        return image;
    }

    private static int x(double lon) { return (int)((lon+180)*1000/360); }
    private static int y(double lat) { return (int)((90-lat)*500/180); }
}
