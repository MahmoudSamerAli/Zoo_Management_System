// ============================================================
// PATTERN: Command (Command interface)
// ============================================================
package com.zoo.command;

public interface Command {
    void execute();
    void undo();
}