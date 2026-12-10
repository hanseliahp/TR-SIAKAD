package siakad.view;

import siakad.model.UserSession;

public final class MainFrame extends AcademicMainFrame {
    public MainFrame(UserSession session, Runnable onLogout) {
        super(session, onLogout);
    }
}
