package alexyzer.hexcc.mixincompanion;

import dan200.computercraft.api.turtle.TurtleCommand;

public interface FreeTurtleMoveCommand {

    void hexcc$setFree();

    static TurtleCommand wrapAsFree(TurtleCommand command) {
        if (command instanceof FreeTurtleMoveCommand freeCommand) freeCommand.hexcc$setFree();
        return command;
    }
}
