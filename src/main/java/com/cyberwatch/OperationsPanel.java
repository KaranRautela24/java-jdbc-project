package com.cyberwatch;

import java.awt.*;
import java.io.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

final class OperationsPanel extends JPanel {
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel message = new JLabel("Loading…");
    private final int id;
    private final String token;
    private final boolean admin;
    private final Runnable end;
    private final Timer poll;
    private long latest;
    private long refreshVersion;
    private boolean polling;
    private boolean closed;
    private long lastActivity=System.currentTimeMillis();
    private final java.awt.event.AWTEventListener activity = event -> lastActivity=System.currentTimeMillis();

    OperationsPanel(User user, String token, Runnable end) {
        super(new BorderLayout(8,8));
        this.id=user.getUserId();
        this.token=token;
        this.admin="ADMIN".equals(user.getRole());
        this.end=end;
        setBorder(BorderFactory.createEmptyBorder(12,20,20,20));
        add(tabs);
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(button("Refresh",this::refresh));
        if(admin) {
            bar.add(button("New decoy",this::decoy));
            bar.add(button("Save PDF",this::pdf));
        }
        JPanel tools=new JPanel(new BorderLayout(12,0));
        tools.add(bar,BorderLayout.WEST);
        message.setForeground(new Color(0x42566c));
        tools.add(message,BorderLayout.CENTER);
        add(tools,BorderLayout.NORTH);
        poll=new Timer(10000,e->heartbeat());
        Toolkit.getDefaultToolkit().addAWTEventListener(activity,AWTEvent.KEY_EVENT_MASK|AWTEvent.MOUSE_EVENT_MASK);
        poll.start();
        refresh();
    }

    void stop() {
        closed=true;
        poll.stop();
        Toolkit.getDefaultToolkit().removeAWTEventListener(activity);
    }

    private void heartbeat() {
        if(System.currentTimeMillis()-lastActivity>=1_800_000L) {
            end.run();
            return;
        }
        if(polling) return;
        polling=true;
        task(()->admin ? Overview.alerts(latest) : List.<List<String>>of(),alerts->{
            if(!alerts.isEmpty()) {
                latest=Long.parseLong(alerts.getFirst().getFirst());
                message.setText("New incident #"+String.join(" · ",alerts.getFirst())+"  ·  Refresh to review");
            }
        },()->polling=false);
    }

    private <T> void task(Callable<T> work,Consumer<T> done,Runnable finish) {
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground() throws Exception {
                if(!Ops.valid(id,token) || !AccountManager.active(id,admin?"ADMIN":"USER"))
                    throw new SecurityException();
                return work.call();
            }
            @Override protected void done() {
                finish.run();
                if(closed) return;
                try { done.accept(get()); }
                catch(Exception e) {
                    if(e.getCause() instanceof SecurityException) end.run();
                    else message.setText("Operation failed. Check the input and database connection.");
                }
            }
        }.execute();
    }

    private <T> void task(Callable<T> work,Consumer<T> done) {
        task(work,done,()->{});
    }

    private JButton button(String title,Runnable run) {
        JButton button=new JButton(title);
        button.addActionListener(e->run.run());
        return button;
    }

    static JTable grid(String headers,List<List<String>> data, int... numericColumns) {
        var model=new DefaultTableModel(headers.split(","),0) {
            @Override public boolean isCellEditable(int r,int c) { return false; }
        };
        data.forEach(row->model.addRow(row.toArray()));
        JTable table=new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var sorter = new javax.swing.table.TableRowSorter<>(model);
        for (int column : numericColumns) {
            sorter.setComparator(column, java.util.Comparator.comparingLong(
                    (String value) -> "—".equals(value) ? Long.MIN_VALUE : Long.parseLong(value)));
        }
        table.setRowSorter(sorter);
        table.setRowHeight(38);
        table.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override protected void setValue(Object value) {
                putClientProperty("html.disable",Boolean.TRUE);
                super.setValue(value);
            }
        });
        return table;
    }

    private JPanel withButton(JTable table,JButton action) {
        JPanel panel=new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table));
        panel.add(action,BorderLayout.SOUTH);
        return panel;
    }

    private void refresh() {
        long version=++refreshVersion;
        task(()->{
            var devices=Ops.devices(id,token);
            var data=admin?Overview.load():null;
            var logins=admin?AdminMenu.loginHistory():List.<List<String>>of();
            return (Runnable)()->{
                if(version!=refreshVersion) return;
                int selected=tabs.getSelectedIndex();
                tabs.removeAll();
                if(admin) {
                    if(!data.incidents().isEmpty()) latest=Math.max(latest,Long.parseLong(data.incidents().getFirst().getFirst()));
                    tabs.addTab("Activity",new JScrollPane(new ActivityChart(data)));
                    tabs.addTab("Risk / 24h",new JScrollPane(grid("ID,Account,Score / 100,Failures,IPs,Last minute,State",data.risks(),0,2,3,4,5)));
                    JTable cases=grid("ID,Created,Account,Type,Severity,Status,IP,Description",data.incidents(),0);
                    tabs.addTab("Incidents",withButton(cases,button("Investigate selected incident",()->{
                        int row=cases.getSelectedRow();
                        if(row>=0) investigate(data.incidents().get(cases.convertRowIndexToModel(row)));
                    })));
                    tabs.addTab("Login history",new JScrollPane(grid("ID,User ID,Username,Status,Reason,IP,Time",logins,0,1)));
                    tabs.addTab("Sources",new JScrollPane(grid("IP,Attempts,Failures",data.sources(),1,2)));
                }
                JTable sessions=grid("ID,Session,Device,Address,Started,Last seen",devices,0);
                tabs.addTab("Devices",withButton(sessions,button("Sign out selected remote device",()->{
                    int row=sessions.getSelectedRow();
                    if(row<0 || !"Remote".equals(sessions.getValueAt(row,1))) return;
                    long remote=Long.parseLong(sessions.getValueAt(row,0).toString());
                    task(()->{Ops.revoke(id,remote);return true;},ok->refresh());
                })));
                if(selected>=0 && selected<tabs.getTabCount()) tabs.setSelectedIndex(selected);
                message.setText(admin ? data.recommendation() : "Select a remote session to sign it out.");
            };
        },Runnable::run);
    }

    private void investigate(List<String> incident) {
        int number=Integer.parseInt(incident.getFirst());
        task(()->Ops.timeline(number),events->{
            JTextArea history=new JTextArea(16,72);
            history.setEditable(false);
            history.setLineWrap(true);
            history.setWrapStyleWord(true);
            var lines=events.stream().map(r->String.join(" · ",r)+"\n").toList();
            lines.forEach(history::append);
            var replay=new Timer(650,null);
            replay.addActionListener(e->{
                int index=Integer.parseInt(replay.getActionCommand());
                history.append(lines.get(index));
                replay.setActionCommand(""+(index+1));
                if(index+1==lines.size()) replay.stop();
            });
            var status=new JComboBox<>(new String[]{"OPEN","INVESTIGATING","RESOLVED"});
            status.setSelectedItem(incident.get(5));
            var note=new JTextArea(3,60);
            note.setLineWrap(true);
            Object[] fields={new JScrollPane(history),button("Replay timeline",()->{
                if(lines.isEmpty()) return;
                history.setText("");
                replay.setActionCommand("0");
                replay.restart();
            }),status,"Findings or resolution",new JScrollPane(note)};
            int result=JOptionPane.showConfirmDialog(this,fields,"Incident #"+number,JOptionPane.OK_CANCEL_OPTION);
            replay.stop();
            if(result==JOptionPane.OK_OPTION) {
                String state=(String)status.getSelectedItem(), text=note.getText();
                task(()->{Ops.note(id,number,state,text);return true;},ok->refresh());
            }
        });
    }

    private void decoy() {
        String name=JOptionPane.showInputDialog(this,"Monitored username (3–50 characters)");
        if(name!=null) task(()->{Ops.decoy(name);return true;},ok->refresh());
    }

    private void pdf() {
        JFileChooser chooser=new JFileChooser();
        chooser.setSelectedFile(new File("CyberWatch.pdf"));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File file=chooser.getSelectedFile();
        if(file.exists() && JOptionPane.showConfirmDialog(this,"Replace existing file?",
                "Save PDF",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        task(()->{
            try(var out=new FileOutputStream(file)){ SecurityReport.write(Overview.load(),out); }
            return true;
        },ok->message.setText("Report saved."));
    }
}
