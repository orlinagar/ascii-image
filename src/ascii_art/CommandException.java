package ascii_art;
/**
 * CommandException class
 *
 * This class represents a custom exception used for handling errors related to command execution
 * within the ASCII art application.If the command is not right then we will use this class
 *
 * It extends the Exception class, allowing for custom error messages when commands fail.
 */

public class CommandException extends Exception{

    /**
     * Constructs a new CommandException with the specified error message.
     *
     * @param commandExceptionMessage The error message associated with this exception.
     */

    public CommandException (String commandExceptionMessage){
        super(commandExceptionMessage);
    }
}
