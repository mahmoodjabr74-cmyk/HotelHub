package ps.najah.hotelhub.command;

/** Command pattern: a receptionist action that can be executed, undone and executed again (redo). */
public interface Command {
    void execute();

    void undo();

    String description();
}
