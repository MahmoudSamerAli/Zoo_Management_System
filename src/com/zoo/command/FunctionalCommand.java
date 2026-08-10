// ============================================================
// PATTERN: Command (concrete functional command)
// ============================================================
package com.zoo.command;

public class FunctionalCommand implements Command {
    private final Runnable executeAction;
    private final Runnable undoAction;

    public FunctionalCommand(Runnable executeAction, Runnable undoAction) {
        this.executeAction = executeAction;
        this.undoAction = undoAction;
    }

    @Override
    public void execute() {
        executeAction.run();
    }

    @Override
    public void undo() {
        undoAction.run();
    }
}