package com.cyberwatch;

import java.io.*;
import java.util.ArrayList;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;

final class SecurityReport {
    static void write(Overview data, OutputStream out) throws IOException {
        var lines = new ArrayList<String>();
        lines.add("Generated " + data.generated() + " (database time)");
        lines.add("Accounts: " + data.risks().size() + "    Incidents: " + data.incidents().size());
        lines.add("Last 7 calendar days: " + data.total(2) + " successful / " + data.total(3) + " failed logins");
        lines.add(data.recommendation());
        lines.add("");
        lines.add("ACCOUNT RISK  /  24 HOURS");
        for (var row : data.risks()) {
            lines.add("#" + row.get(0) + "  " + row.get(1) + "   " + row.get(2) + "/100   "
                    + row.get(3) + " failures   " + row.get(6));
        }
        lines.add("");
        lines.add("INCIDENTS  /  NEWEST FIRST");
        for (var row : data.incidents()) lines.add(String.join("   ",row.subList(0,7)));
        var wrapped = new ArrayList<String>();
        for (String line : lines) {
            line = line.replaceAll("[^ -~]","?");
            while (line.length()>90) {
                wrapped.add(line.substring(0,90));
                line=line.substring(90);
            }
            wrapped.add(line);
        }
        try (var pdf = new PDDocument()) {
            var font = new PDType1Font(Standard14Fonts.FontName.COURIER);
            for (int start=0; start<wrapped.size(); start+=43) {
                var page = new PDPage();
                pdf.addPage(page);
                try (var pen = new PDPageContentStream(pdf,page)) {
                    pen.beginText();
                    pen.setFont(font,16);
                    pen.newLineAtOffset(36,744);
                    pen.showText("CyberWatch  /  Security report    " + pdf.getNumberOfPages());
                    pen.setFont(font,10);
                    pen.setLeading(15);
                    pen.newLine();
                    for (var line : wrapped.subList(start,Math.min(start+43,wrapped.size()))) {
                        pen.newLine();
                        pen.showText(line);
                    }
                    pen.endText();
                }
            }
            pdf.save(out);
        }
    }
}
