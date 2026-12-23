package com.cyberwatch;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

final class ActivityChart extends JPanel {
    private final int[][] counts = new int[7][26];
    private final LocalDate first;
    private int peak=1, hourly=1;

    ActivityChart(Overview data) {
        first=LocalDate.parse(data.generated().substring(0,10)).minusDays(6);
        for (var row:data.activity()) {
            int day=(int) ChronoUnit.DAYS.between(first,LocalDate.parse(row.get(0)));
            if (day<0 || day>6) continue;
            int hour=Integer.parseInt(row.get(1));
            int failed=Integer.parseInt(row.get(3));
            counts[day][hour]=failed;
            counts[day][24]+=Integer.parseInt(row.get(2));
            counts[day][25]+=failed;
            peak=Math.max(peak,Math.max(counts[day][24],counts[day][25]));
            hourly=Math.max(hourly,failed);
        }
        setPreferredSize(new Dimension(830,510));
        setBackground(Color.WHITE);
        setToolTipText("");
    }

    @Override public String getToolTipText(java.awt.event.MouseEvent e) {
        int day=Math.floorDiv(e.getY()-290,29), hour=Math.floorDiv(e.getX()-100,30);
        if (day<0 || day>6 || hour<0 || hour>23) return null;
        return first.plusDays(day)+"  "+hour+":00   "+counts[day][hour]+" failed";
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(0x42566c));
        g.drawString("Seven days   /   Teal: successful    Orange: failed",20,25);
        g.drawString("Failed logins by hour   /   Hover for counts",20,250);
        for(int h=0;h<24;h++) g.drawString(""+h,105+h*30,280);
        for(int d=0;d<7;d++) {
            g.setColor(new Color(0x42566c));
            g.drawString(first.plusDays(d).toString(),12,308+d*29);
            g.drawString(first.plusDays(d).toString(),55+d*110,216);
            for(int j=0;j<2;j++) {
                int n=counts[d][24+j],x=60+d*110+j*37,y=195-135*n/peak;
                g.setColor(new Color(j==0?0x108779:0xb34c36));
                g.fillRect(x,y,32,195-y);
                g.drawString(""+n,x+3,y-6);
            }
            for(int h=0;h<24;h++) {
                int n=counts[d][h];
                g.setColor(n==0?new Color(0xe9eef3):new Color(236-54*n/hourly,189-119*n/hourly,165-128*n/hourly));
                g.fillRect(100+h*30,290+d*29,27,26);
            }
        }
    }
}
