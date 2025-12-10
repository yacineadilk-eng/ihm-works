package com.agenda.view;

import com.agenda.controller.AgendaController;
import com.agenda.model.Agenda;

import javax.swing.*;
import java.awt.*;

public class AgendaView extends JFrame {
    private final AgendaController controller;
    private final AgendaPanel panelListe;
    private final HebdoPanelNew panelHebdo;
    private final MensuelPanel panelMensuel;
    private final javax.swing.JLabel statusLabel;
    private final java.util.Set<String> reminded = new java.util.HashSet<>();
    private final javax.swing.Timer reminderTimer;

    public AgendaView() {
        setTitle("🗓️ PlannerPro - Organisateur Personnel");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(245, 240, 235));

        controller = new AgendaController();
        panelListe = new AgendaPanel(controller.getEvenements());
        panelHebdo = new HebdoPanelNew(controller);
        panelMensuel = new MensuelPanel(controller);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(101, 67, 33));
        tabs.setForeground(new Color(255, 248, 220));
        tabs.setFont(new Font("Arial", Font.BOLD, 12));
        tabs.addTab("⚡ VUE RAPIDE", panelListe);
        tabs.addTab("📊 PLANNING 7J", panelHebdo);
        tabs.addTab("🗓️ CALENDRIER", panelMensuel);

        JButton ajouterBtn = new JButton("➕ NOUVEAU RENDEZ-VOUS");
        ajouterBtn.setBackground(new Color(101, 67, 33));
        ajouterBtn.setForeground(new Color(255, 248, 220));
        ajouterBtn.setFont(new Font("Arial", Font.BOLD, 13));
        ajouterBtn.setFocusPainted(false);
        ajouterBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(139, 69, 19), 3),
            BorderFactory.createEmptyBorder(12, 25, 12, 25)));
        ajouterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        ajouterBtn.addActionListener(e -> {
            AgendaForm form = new AgendaForm(this, controller);
            form.setVisible(true);
            if (form.estValide()) {
                Agenda evt = form.getEvenement();
                controller.ajouterEvenement(evt);
                actualiserToutesLesVues();
            }
        });

        JButton aideBtn = new JButton("📖 MANUEL");
        aideBtn.setBackground(new Color(139, 69, 19));
        aideBtn.setForeground(new Color(255, 248, 220));
        aideBtn.setFont(new Font("Arial", Font.BOLD, 13));
        aideBtn.setFocusPainted(false);
        aideBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(101, 67, 33), 3),
            BorderFactory.createEmptyBorder(12, 25, 12, 25)));
        aideBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        aideBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "📖 Guide d'utilisation - Gestionnaire d'Événements Pro\n\n" +
                "🎯 Créer un événement :\n" +
                "- Cliquez sur « ➕ Ajouter un événement ».\n" +
                "- Remplissez le formulaire et validez.\n\n" +
                "*️ Vue Mensuelle :\n" +
                "- Clic gauche : ajouter un événement.\n" +
                "- Clic droit : supprimer un événement.\n\n" +
                "* Vue Hebdomadaire :\n" +
                "- Clic gauche : ajouter un événement.\n" +
                "- Clic droit : supprimer un événement.\n\n" +
                "* Vue Liste :\n" +
                "- Affiche les événements du jour.\n\n" +
                "* Astuce :\n" +
                "- Les événements sont triés par heure.",
                "Aide", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel topPanel = new JPanel(new BorderLayout(20, 20));
        topPanel.setBackground(new Color(255, 253, 245));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setBackground(new Color(255, 253, 245));
        leftPanel.add(aideBtn);
        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(ajouterBtn, BorderLayout.EAST);

        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);

        // Barre de statut en bas
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(245, 240, 235));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220,220,220)));
        statusLabel = new JLabel("Prêt");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        statusBar.add(statusLabel, BorderLayout.WEST);
        getContentPane().add(statusBar, BorderLayout.SOUTH);

        // Raccourcis clavier
        registerShortcuts();

        // Timer de rappels (vérification chaque minute)
        reminderTimer = new javax.swing.Timer(60_000, e -> checkReminders());
        reminderTimer.setInitialDelay(5_000);
        reminderTimer.start();

        setVisible(true);
    }

    public void actualiserToutesLesVues() {
        panelListe.mettreAJour(controller.getEvenements());
        panelHebdo.actualiser();
        panelMensuel.actualiser();
    }
    
    public AgendaController getController() {
        return controller;
    }

    // Notifier une action (affiche message modal et met à jour la barre de statut)
    public void notifierAction(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message);
            setStatus("Dernière action : " + message);
        });
    }

    public void setStatus(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }

    private void registerShortcuts() {
        var pane = getRootPane();
        var im = pane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        var am = pane.getActionMap();

        // Ctrl+N -> nouveau
        im.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_N, java.awt.event.InputEvent.CTRL_DOWN_MASK), "nouveau");
        am.put("nouveau", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                AgendaForm form = new AgendaForm(AgendaView.this, controller);
                form.setVisible(true);
                if (form.estValide()) {
                    controller.ajouterEvenement(form.getEvenement());
                    actualiserToutesLesVues();
                    notifierAction("Nouvel événement ajouté avec succès.");
                }
            }
        });

        // Delete -> supprimer sélection
        im.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0), "supprimerSelection");
        am.put("supprimerSelection", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                Agenda sel = getSelectedEventFromActiveTab();
                // fallback: try each panel directly if nothing found on active tab
                if (sel == null) {
                    try {
                        Agenda a = panelListe.getSelectedEvent();
                        if (a != null) sel = a;
                    } catch (Exception ignored) {}
                    if (sel == null) {
                        try {
                            Agenda a = panelHebdo.getSelectedEvent();
                            if (a != null) sel = a;
                        } catch (Exception ignored) {}
                    }
                    if (sel == null) {
                        try {
                            Agenda a = panelMensuel.getSelectedEvent();
                            if (a != null) sel = a;
                        } catch (Exception ignored) {}
                    }
                }

                if (sel != null) {
                    int choix = JOptionPane.showConfirmDialog(AgendaView.this,
                            "Voulez-vous vraiment supprimer cet événement ?",
                            "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (choix == JOptionPane.YES_OPTION) {
                        controller.supprimerEvenement(sel.getDate(), sel.getTitre());
                        actualiserToutesLesVues();
                        notifierAction("Événement supprimé avec succès.");
                    }
                } else {
                    setStatus("Aucun événement sélectionné");
                }
            }
        });
    }

    // Retourne l'événement sélectionné selon l'onglet actif (ou null)
    public Agenda getSelectedEventFromActiveTab() {
        Component c = null;
        for (Component comp : getContentPane().getComponents()) {
            if (comp instanceof JTabbedPane) {
                c = ((JTabbedPane) comp).getSelectedComponent();
                break;
            }
        }
        if (c == null) return null;

        Agenda sel = null;
        if (c instanceof AgendaPanel) sel = ((AgendaPanel) c).getSelectedEvent();
        else if (c instanceof HebdoPanelNew) sel = ((HebdoPanelNew) c).getSelectedEvent();
        else if (c instanceof MensuelPanel) sel = ((MensuelPanel) c).getSelectedEvent();

        return sel;
    }

    private void checkReminders() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (Agenda evt : controller.getEvenements()) {
            try {
                if (evt.getDate() == null || evt.getHeure() == null) continue;
                java.time.LocalTime lt = java.time.LocalTime.parse(evt.getHeure());
                java.time.LocalDateTime when = java.time.LocalDateTime.of(evt.getDate(), lt);
                long minutes = java.time.Duration.between(now, when).toMinutes();
                String key = evt.getDate() + "|" + evt.getHeure() + "|" + evt.getTitre();
                if (minutes > 0 && minutes <= 60 && !reminded.contains(key)) {
                    reminded.add(key);
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(AgendaView.this,
                                "Rappel : L'événement '" + evt.getTitre() + "' commence dans " + minutes + " min.",
                                "Rappel", JOptionPane.INFORMATION_MESSAGE);
                        setStatus("Rappel : '" + evt.getTitre() + "' dans " + minutes + " min");
                    });
                }
            } catch (Exception ignored) {}
        }
    }
}