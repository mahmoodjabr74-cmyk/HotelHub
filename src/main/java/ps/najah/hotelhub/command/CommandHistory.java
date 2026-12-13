package ps.najah.hotelhub.command;

import ps.najah.hotelhub.exception.HotelException;
import ps.najah.hotelhub.exception.NothingToUndoException;
import ps.najah.hotelhub.service.AuditLog;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Command pattern invoker with multi-level undo and redo. Every execute, undo, redo and refused undo
 * is written to the audit log. A new command clears the redo stack.
 */
public final class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void execute(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        auditLog.record("COMMAND", "Executed: " + command.description());
    }

    /** Undoes the latest command; if a business rule refuses, the command stays on the undo stack. */
    public Command undo() {
        Command command = latest(undoStack, "undo");
        try {
            command.undo();
        } catch (HotelException refused) {
            auditLog.record("COMMAND", "Undo refused: " + command.description() + " - " + refused.getMessage());
            throw refused;
        }
        undoStack.pop();
        redoStack.push(command);
        auditLog.record("COMMAND", "Undone: " + command.description());
        return command;
    }

    public Command redo() {
        Command command = latest(redoStack, "redo");
        try {
            command.execute();
        } catch (HotelException refused) {
            auditLog.record("COMMAND", "Redo refused: " + command.description() + " - " + refused.getMessage());
            throw refused;
        }
        redoStack.pop();
        undoStack.push(command);
        auditLog.record("COMMAND", "Redone: " + command.description());
        return command;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /** Most recent first. */
    public List<String> undoList() {
        return undoStack.stream().map(Command::description).toList();
    }

    public List<String> redoList() {
        return redoStack.stream().map(Command::description).toList();
    }

    private static Command latest(Deque<Command> stack, String action) {
        if (stack.isEmpty()) {
            throw new NothingToUndoException("Nothing to " + action + ".");
        }
        return stack.peek();
    }
}
