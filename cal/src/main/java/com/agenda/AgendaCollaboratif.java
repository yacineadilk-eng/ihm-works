package com.agenda;

import com.agenda.view.AgendaView;
import javax.swing.SwingUtilities;

public class AgendaCollaboratif {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AgendaView());
    }
}